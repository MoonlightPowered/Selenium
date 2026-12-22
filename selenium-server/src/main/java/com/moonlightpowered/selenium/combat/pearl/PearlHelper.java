package com.moonlightpowered.selenium.combat.pearl;

import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import com.moonlightpowered.selenium.event.player.PlayerTeleportEnderpearlEvent.ChainResult;
import com.moonlightpowered.selenium.event.player.PlayerTeleportEnderpearlEvent.ClipResult;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

@NullMarked
public final class PearlHelper {
    private PearlHelper() {
        throw new IllegalStateException();
    }

    private static final double FEET_PROBE_HEIGHT = 0.01D;

    private static final double ANGLE_45 = 45.0;
    private static final double ANGLE_135 = 135.0;
    private static final double ANGLE_225 = 225.0;
    private static final double ANGLE_315 = 315.0;

    private static final double ANGLE_TOLERANCE = 15.0;

    public static PearlLanding resolveLanding(final ThrownEnderpearl pearl, final ServerPlayer owner, final PearlProfile profile, final ServerLevel level, final Vec3 originalTeleport, final BlockHitResult hitResult) {
        Vec3 teleportPos = originalTeleport;
        ChainResult chain = ChainResult.NONE;
        ClipResult clip = ClipResult.ALLOWED;

        if (!profile.allowsClippingIntoBlocks()) {
            teleportPos = PearlHelper.performClippingPrevention(pearl, owner, level, teleportPos, hitResult);
            clip = ClipResult.PREVENTED;
        }
        if (profile.chainTeleportMaxDistance() > 0) {
            final Vec3 preAssistance = teleportPos;
            teleportPos = PearlHelper.performAssistance(pearl, profile, level, preAssistance, hitResult);
            chain = teleportPos == preAssistance ? ChainResult.FAILED : ChainResult.SUCCESSFUL;
        }
        if (chain != ChainResult.SUCCESSFUL) {
            final Vec3 preAssistance = teleportPos;
            teleportPos = PearlHelper.performDiagonalClipping(pearl, owner, profile, level, preAssistance, hitResult);
            if (teleportPos != preAssistance) {
                clip = ClipResult.DIAGONAL;
            }
        }

        return new PearlLanding(teleportPos, chain, clip);
    }

    private static Vec3 performClippingPrevention(final ThrownEnderpearl pearl, final ServerPlayer owner, final ServerLevel level, final Vec3 originalTeleport, final BlockHitResult hitResult) {
        Vec3 start = pearl.selenium$lastFittingPosition;
        if (start == null) {
            start = PearlHelper.fittingPosition(level, owner, originalTeleport);
        }
        if (start == null) {
            return owner.position();
        }
        final Vec3 path = hitResult.getLocation().subtract(start);
        return start.add(PearlHelper.sweep(level, owner, PearlHelper.standingBox(owner, start), path));
    }

    public static void trackFittingPosition(final ThrownEnderpearl pearl, final @Nullable Entity owner) {
        if (!(owner instanceof ServerPlayer player) || !(pearl.level() instanceof ServerLevel level)) {
            return;
        }
        if (player.getBukkitEntity().getCombatProfile().pearl().allowsClippingIntoBlocks()) {
            return;
        }
        final Vec3 fitting = PearlHelper.fittingPosition(level, player, pearl.position());
        if (fitting != null) {
            pearl.selenium$lastFittingPosition = fitting;
        }
    }

    private static @Nullable Vec3 fittingPosition(final ServerLevel level, final ServerPlayer owner, final Vec3 pearlPosition) {
        final AABB box = PearlHelper.standingBox(owner, pearlPosition);
        if (PearlHelper.fits(level, owner, box)) {
            return pearlPosition;
        }
        final AABB feet = box.setMaxY(box.minY + FEET_PROBE_HEIGHT);
        if (!PearlHelper.fits(level, owner, feet)) {
            return null;
        }
        final Vec3 lowered = pearlPosition.add(PearlHelper.sweep(level, owner, feet, new Vec3(0.0D, -box.getYsize(), 0.0D)));
        return PearlHelper.fits(level, owner, PearlHelper.standingBox(owner, lowered)) ? lowered : null;
    }

    private static boolean fits(final ServerLevel level, final ServerPlayer owner, final AABB box) {
        return level.noCollision(owner, box.deflate(1.0E-7));
    }

    // See Entity#collide
    private static Vec3 sweep(final ServerLevel level, final ServerPlayer owner, final AABB box, final Vec3 movement) {
        final List<VoxelShape> voxels = new ArrayList<>();
        final List<AABB> boxes = new ArrayList<>();
        CollisionUtil.getCollisionsForBlocksOrWorldBorder(level, owner, box.expandTowards(movement), voxels, boxes, CollisionUtil.COLLISION_FLAG_CHECK_BORDER, null);
        return CollisionUtil.performCollisions(movement, box, voxels, boxes);
    }

    // TODO: Maybe only force standing on legacy profiles?
    private static AABB standingBox(final ServerPlayer owner, final Vec3 feet) {
        return owner.getDimensions(Pose.STANDING).makeBoundingBox(feet);
    }

    private static Vec3 performAssistance(final ThrownEnderpearl pearl, final PearlProfile profile, final ServerLevel level, final Vec3 originalTeleport, final BlockHitResult hitResult) {
        final AssistedKeys assisted = AssistedKeys.of(profile, PearlAssistedBlock::allowsChainTeleport);
        final Direction direction = hitResult.getDirection();
        final BlockPos hitBlockPos = hitResult.getBlockPos();
        final BlockState hitBlockState = level.getBlockState(hitBlockPos);
        final boolean isHitBlockStateAssisted = PearlHelper.isTraversable(assisted, level, hitBlockPos, hitBlockState);

        Vec3 teleportPos = originalTeleport;
        if (direction.get3DDataValue() <= 1) { // Only UP (0) and DOWN (1)
            // Check adjacent only if the hit block is not assisted (imagine hitting a slab on the top)
            if (isHitBlockStateAssisted) {
                teleportPos = PearlHelper.applyChainTeleport(assisted, level, hitBlockPos, PearlHelper.travelDirection(pearl.getDeltaMovement()), profile.chainTeleportMaxDistance())
                    .orElse(teleportPos);
            } else {
                final BlockPos adjacentBlockPos = new BlockPos(
                    hitBlockPos.getX(),
                    hitBlockPos.getY() + direction.getStepY(),
                    hitBlockPos.getZ()
                );
                final BlockState adjacentBlockState = level.getBlockState(adjacentBlockPos);
                if (PearlHelper.isTraversable(assisted, level, adjacentBlockPos, adjacentBlockState)) {
                    teleportPos = PearlHelper.applyChainTeleport(assisted, level, adjacentBlockPos, PearlHelper.travelDirection(pearl.getDeltaMovement()), profile.chainTeleportMaxDistance())
                        .orElse(teleportPos);
                }
            }
        } else if (isHitBlockStateAssisted) {
            teleportPos = PearlHelper.applyChainTeleport(assisted, level, hitBlockPos, direction.getOpposite(), profile.chainTeleportMaxDistance())
                .orElse(teleportPos);
        }

        return teleportPos;
    }

    // Projectiles store their yaw mirrored, which swaps east and west, cannot use Entity#getDirection
    private static Direction travelDirection(final Vec3 velocity) {
        if (Math.abs(velocity.x()) > Math.abs(velocity.z())) {
            return velocity.x() > 0.0D ? Direction.EAST : Direction.WEST;
        }
        return velocity.z() > 0.0D ? Direction.SOUTH : Direction.NORTH;
    }

    private static Vec3 performDiagonalClipping(final ThrownEnderpearl pearl, final ServerPlayer owner, final PearlProfile profile, final ServerLevel level, final Vec3 originalTeleport, final BlockHitResult hitResult) {
        final Vec3 ownerPosition = owner.position();
        final BlockPos ownerBlockPos = BlockPos.containing(ownerPosition);
        if (hitResult.getBlockPos().distManhattan(new Vec3i(ownerBlockPos.getX(), ownerBlockPos.getY(), ownerBlockPos.getZ())) > 1) { // Only lower adjacent blocks can trigger this
            return originalTeleport;
        }

        final Vec3 pearlVelocity = pearl.getDeltaMovement();
        double angle = Math.abs(Mth.wrapDegrees(Mth.atan2(pearlVelocity.z(), pearlVelocity.x()) * Mth.RAD_TO_DEG));
        if ((ANGLE_45 - ANGLE_TOLERANCE > angle || angle > ANGLE_45 + ANGLE_TOLERANCE)
            && (ANGLE_135 - ANGLE_TOLERANCE > angle || angle > ANGLE_135 + ANGLE_TOLERANCE)
            && (ANGLE_225 - ANGLE_TOLERANCE > angle || angle > ANGLE_225 + ANGLE_TOLERANCE)
            && (ANGLE_315 - ANGLE_TOLERANCE > angle || angle > ANGLE_315 + ANGLE_TOLERANCE)
        ) {
            return originalTeleport;
        }

        final Vec3 pearlUnitVelocity = pearlVelocity.normalize();
        final int data3DX = (int) (pearlUnitVelocity.x() > 0 ? Math.ceil(pearlUnitVelocity.x()) : Math.floor(pearlUnitVelocity.x()));
        final int data3DZ = (int) (pearlUnitVelocity.z() > 0 ? Math.ceil(pearlUnitVelocity.z()) : Math.floor(pearlUnitVelocity.z()));
        final BlockPos adjacentX = ownerBlockPos.offset(data3DX, 0 , 0);
        final BlockPos adjacentZ = ownerBlockPos.offset(0, 0 , data3DZ);
        final AssistedKeys assisted = AssistedKeys.of(profile, PearlAssistedBlock::allowsClipDiagonally);

        final BlockState adjacentXBlockState = level.getBlockState(adjacentX);
        final BlockState adjacentZBlockState = level.getBlockState(adjacentZ);
        if (!assisted.matches(adjacentXBlockState) || !assisted.matches(adjacentZBlockState)) {
            return originalTeleport;
        }

        return pearl.position();
    }

    private static Optional<Vec3> applyChainTeleport(final AssistedKeys assisted, final ServerLevel level, final BlockPos position, final Direction direction, final int leniency) {
        BlockPos pos = position;
        for (int i = 0; i < leniency; ++i) {
            pos = pos.relative(direction);
            final BlockState state = level.getBlockState(pos);
            if (PearlHelper.isTraversable(assisted, level, pos, state)) {
                continue;
            }
            if (PearlHelper.collisionShape(level, pos).isEmpty()) {
                pos = PearlHelper.locateBelowStandingBlock(level, pos, leniency, i)
                    .orElse(pos);
                return Optional.of(new Vec3((double) pos.getX() + 0.5, pos.getY(), (double) pos.getZ() + 0.5));
            }
            return Optional.empty();
        }
        return Optional.empty();
    }

    // Exclude full blocks, prevents double slabs from being traversable
    private static boolean isTraversable(final AssistedKeys assisted, final ServerLevel level, final BlockPos pos, final BlockState state) {
        return assisted.matches(state) && !PearlHelper.collisionShape(level, pos).moonrise$isFullBlock();
    }

    private static Optional<BlockPos> locateBelowStandingBlock(final ServerLevel level, final BlockPos position, final int leniency, final int used) {
        BlockPos pos = position;
        for (int i = used; i < leniency; ++i) {
            final BlockPos below = pos.below();
            if (!PearlHelper.collisionShape(level, below).isEmpty()) {
                return Optional.of(pos);
            }
            pos = below;
        }
        return Optional.empty();
    }

    private static VoxelShape collisionShape(final ServerLevel level, final BlockPos pos) {
        return ClipContext.Block.COLLIDER.get(level.getBlockState(pos), level, pos, CollisionContext.empty());
    }

    public static boolean canInteractWithBlockState(final PearlProfile profile, final BlockState state) {
        for (final PearlAssistedBlock assisted : profile.assistedBlocks()) {
            final ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, PaperAdventure.asVanilla(assisted.key()));
            if (state.is(key)) {
                return assisted.allowsInteraction();
            }
        }
        for (final PearlAssistedBlock assisted : profile.assistedTags()) {
            final TagKey<Block> key = TagKey.create(Registries.BLOCK, PaperAdventure.asVanilla(assisted.key()));
            if (state.is(key)) {
                return assisted.allowsInteraction();
            }
        }
        return true;
    }

    private record AssistedKeys(List<ResourceKey<Block>> blocks, List<TagKey<Block>> tags) {

        static AssistedKeys of(final PearlProfile profile, final Predicate<PearlAssistedBlock> filter) {
            final List<ResourceKey<Block>> blocks = profile.assistedBlocks()
                .stream()
                .filter(filter)
                .map(block -> ResourceKey.create(Registries.BLOCK, PaperAdventure.asVanilla(block.key())))
                .toList();
            final List<TagKey<Block>> tags = profile.assistedTags()
                .stream()
                .filter(filter)
                .map(tag -> TagKey.create(Registries.BLOCK, PaperAdventure.asVanilla(tag.key())))
                .toList();
            return new AssistedKeys(blocks, tags);
        }

        boolean matches(final BlockState state) {
            return state.selenium$isAny(this.blocks, this.tags);
        }

    }

}
