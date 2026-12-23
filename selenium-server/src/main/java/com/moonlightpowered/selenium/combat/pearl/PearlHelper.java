package com.moonlightpowered.selenium.combat.pearl;

import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import com.moonlightpowered.selenium.event.player.PlayerTeleportEnderpearlEvent.ChainResult;
import com.moonlightpowered.selenium.event.player.PlayerTeleportEnderpearlEvent.CorrectionResult;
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
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Predicate;

@NullMarked
public final class PearlHelper {
    private PearlHelper() {
        throw new IllegalStateException();
    }

    private static final double FEET_PROBE_HEIGHT = 0.01D;

    private static final double DIAGONAL_TOLERANCE = 15.0;
    private static final double DIAGONAL_MIN_RATIO = Math.tan(Math.toRadians(45.0 - DIAGONAL_TOLERANCE));

    public static PearlLanding resolveLanding(final ThrownEnderpearl pearl, final ServerPlayer owner, final PearlProfile profile, final ServerLevel level, final Vec3 originalTeleport, final HitResult hitResult) {
        Vec3 teleportPos = originalTeleport;
        ChainResult chain = ChainResult.NONE;
        CorrectionResult correction = CorrectionResult.NONE;

        if (!profile.allowsClippingIntoBlocks()) {
            final PearlLanding prevention = PearlHelper.performClippingPrevention(pearl, owner, profile, level, teleportPos, hitResult.getLocation());
            teleportPos = prevention.position();
            correction = prevention.correction();
        }
        if (!(hitResult instanceof BlockHitResult blockHitResult)) {
            return new PearlLanding(teleportPos, chain, correction);
        }
        if (profile.allowsChainTeleport()) {
            ChainOutcome outcome = PearlHelper.performAssistance(pearl, owner, profile, level, blockHitResult);
            final Optional<Vec3> obstructed = outcome.position().filter(position -> !PearlHelper.fits(level, owner, PearlHelper.landingBox(owner, profile, position)));
            if (obstructed.isPresent()) {
                outcome = profile.chainTeleportLanding() == PearlProfile.ChainLanding.BEYOND_BLOCK_UNOBSTRUCTED ? ChainOutcome.OBSTRUCTED : ChainOutcome.clipped(obstructed.get());
            }
            chain = outcome.result();
            if (outcome.position().isPresent()) {
                teleportPos = outcome.position().get();
                correction = CorrectionResult.NONE;
            }
        }
        if (chain != ChainResult.SUCCESSFUL && chain != ChainResult.CLIPPED) {
            final Optional<Vec3> diagonal = PearlHelper.performDiagonalClipping(pearl, owner, profile, level, blockHitResult);
            if (diagonal.isPresent()) {
                teleportPos = diagonal.get();
                correction = CorrectionResult.DIAGONAL;
            }
        }

        return new PearlLanding(teleportPos, chain, correction);
    }

    private static PearlLanding performClippingPrevention(final ThrownEnderpearl pearl, final ServerPlayer owner, final PearlProfile profile, final ServerLevel level, final Vec3 originalTeleport, final Vec3 hitLocation) {
        final Optional<Vec3> fitting = Optional.ofNullable(pearl.selenium$lastFittingPosition)
            .or(() -> PearlHelper.fittingPosition(level, owner, profile, originalTeleport));
        if (fitting.isEmpty()) {
            return new PearlLanding(owner.position(), ChainResult.NONE, CorrectionResult.UNSAFE);
        }
        final Vec3 start = fitting.get();
        final Vec3 path = hitLocation.subtract(start);
        final Vec3 travelled = PearlHelper.sweep(level, owner, PearlHelper.landingBox(owner, profile, start), path);
        return new PearlLanding(start.add(travelled), ChainResult.NONE, travelled.equals(path) ? CorrectionResult.NONE : CorrectionResult.ADJUSTED);
    }

    public static void trackFittingPosition(final ThrownEnderpearl pearl, final @Nullable Entity owner) {
        if (!(owner instanceof ServerPlayer player) || !(pearl.level() instanceof ServerLevel level)) {
            return;
        }
        final PearlProfile profile = player.getBukkitEntity().getCombatProfile().pearl();
        if (profile.allowsClippingIntoBlocks()) {
            return;
        }
        PearlHelper.fittingPosition(level, player, profile, pearl.position())
            .ifPresent(fitting -> pearl.selenium$lastFittingPosition = fitting);
    }

    private static Optional<Vec3> fittingPosition(final ServerLevel level, final ServerPlayer owner, final PearlProfile profile, final Vec3 pearlPosition) {
        final AABB box = PearlHelper.landingBox(owner, profile, pearlPosition);
        if (PearlHelper.fits(level, owner, box)) {
            return Optional.of(pearlPosition);
        }
        final AABB feet = box.setMaxY(box.minY + FEET_PROBE_HEIGHT);
        if (!PearlHelper.fits(level, owner, feet)) {
            return Optional.empty();
        }
        final Vec3 lowered = pearlPosition.add(PearlHelper.sweep(level, owner, feet, new Vec3(0.0D, -box.getYsize(), 0.0D)));
        return PearlHelper.fits(level, owner, PearlHelper.landingBox(owner, profile, lowered)) ? Optional.of(lowered) : Optional.empty();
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

    private static AABB landingBox(final ServerPlayer owner, final PearlProfile profile, final Vec3 feet) {
        return owner.getDimensions(profile.allowsCrawlLandings() ? Pose.SWIMMING : Pose.STANDING).makeBoundingBox(feet);
    }

    private static ChainOutcome performAssistance(final ThrownEnderpearl pearl, final ServerPlayer owner, final PearlProfile profile, final ServerLevel level, final BlockHitResult hitResult) {
        final AssistedKeys assisted = AssistedKeys.of(profile, PearlAssistedBlock::allowsChainTeleport);
        final Direction direction = hitResult.getDirection();
        final BlockPos hitBlockPos = hitResult.getBlockPos();
        final BlockState hitBlockState = level.getBlockState(hitBlockPos);
        final Direction chainDirection = direction.getAxis().isVertical() ? PearlHelper.travelDirection(pearl.getDeltaMovement()) : direction.getOpposite();
        final boolean isHitBlockStateAssisted = PearlHelper.isTraversable(assisted, level, hitBlockPos, hitBlockState, chainDirection);

        if (direction.get3DDataValue() <= 1) { // Only UP (0) and DOWN (1)
            // Check adjacent only if the hit block is not assisted (imagine hitting a slab on the top)
            if (isHitBlockStateAssisted) {
                return PearlHelper.applyChainTeleport(assisted, owner, level, hitBlockPos, chainDirection, profile);
            }
            final BlockPos adjacentBlockPos = new BlockPos(
                hitBlockPos.getX(),
                hitBlockPos.getY() + direction.getStepY(),
                hitBlockPos.getZ()
            );
            final BlockState adjacentBlockState = level.getBlockState(adjacentBlockPos);
            if (PearlHelper.isTraversable(assisted, level, adjacentBlockPos, adjacentBlockState, chainDirection)) {
                return PearlHelper.applyChainTeleport(assisted, owner, level, adjacentBlockPos, chainDirection, profile);
            }
        } else if (isHitBlockStateAssisted) {
            return PearlHelper.applyChainTeleport(assisted, owner, level, hitBlockPos, chainDirection, profile);
        }

        return ChainOutcome.NONE;
    }

    // Projectiles store their yaw mirrored, which swaps east and west, cannot use Entity#getDirection
    private static Direction travelDirection(final Vec3 velocity) {
        if (Math.abs(velocity.x()) > Math.abs(velocity.z())) {
            return velocity.x() > 0.0D ? Direction.EAST : Direction.WEST;
        }
        return velocity.z() > 0.0D ? Direction.SOUTH : Direction.NORTH;
    }

    private static Optional<Vec3> performDiagonalClipping(final ThrownEnderpearl pearl, final ServerPlayer owner, final PearlProfile profile, final ServerLevel level, final BlockHitResult hitResult) {
        final Vec3 ownerPosition = owner.position();
        final BlockPos ownerBlockPos = BlockPos.containing(ownerPosition);
        if (hitResult.getBlockPos().distManhattan(new Vec3i(ownerBlockPos.getX(), ownerBlockPos.getY(), ownerBlockPos.getZ())) > 1) { // Only lower adjacent blocks can trigger this
            return Optional.empty();
        }

        final Vec3 pearlVelocity = pearl.getDeltaMovement();
        if (!PearlHelper.isDiagonal(pearlVelocity)) {
            return Optional.empty();
        }

        final BlockPos adjacentX = ownerBlockPos.offset(Mth.sign(pearlVelocity.x()), 0, 0);
        final BlockPos adjacentZ = ownerBlockPos.offset(0, 0, Mth.sign(pearlVelocity.z()));
        final AssistedKeys allowed = AssistedKeys.of(profile, PearlAssistedBlock::allowsClipDiagonally);
        final AssistedKeys listed = AssistedKeys.of(profile, _ -> true);

        final BlockState adjacentXBlockState = level.getBlockState(adjacentX);
        final BlockState adjacentZBlockState = level.getBlockState(adjacentZ);
        final boolean isAdjacentXAllowed = allowed.matches(adjacentXBlockState);
        final boolean isAdjacentZAllowed = allowed.matches(adjacentZBlockState);
        if (!isAdjacentXAllowed && !isAdjacentZAllowed) { // Only one now
            return Optional.empty();
        }
        if ((!isAdjacentXAllowed && listed.matches(adjacentXBlockState)) || (!isAdjacentZAllowed && listed.matches(adjacentZBlockState))) {
            return Optional.empty();
        }

        final BlockPos diagonal = ownerBlockPos.offset(Mth.sign(pearlVelocity.x()), 0, Mth.sign(pearlVelocity.z()));
        if (!PearlHelper.collisionShape(level, diagonal).isEmpty() && !allowed.matches(level.getBlockState(diagonal))) {
            return Optional.empty();
        }

        final double cornerX = ownerBlockPos.getX() + (pearlVelocity.x() > 0.0D ? 1.0D : 0.0D);
        final double cornerZ = ownerBlockPos.getZ() + (pearlVelocity.z() > 0.0D ? 1.0D : 0.0D);
        return Optional.of(new Vec3(cornerX, ownerPosition.y(), cornerZ));
    }

    private static boolean isDiagonal(final Vec3 velocity) {
        final double x = Math.abs(velocity.x());
        final double z = Math.abs(velocity.z());
        final double larger = Math.max(x, z);
        return larger > 0.0D && Math.min(x, z) / larger >= DIAGONAL_MIN_RATIO;
    }

    private static ChainOutcome applyChainTeleport(final AssistedKeys assisted, final ServerPlayer owner, final ServerLevel level, final BlockPos position, final Direction direction, final PearlProfile profile) {
        final OptionalDouble maxThrowerDistance = profile.chainTeleportMaxThrowerDistance();
        if (maxThrowerDistance.isPresent() && Vec3.atBottomCenterOf(position).distanceToSqr(owner.position()) > Mth.square(maxThrowerDistance.getAsDouble())) {
            return ChainOutcome.TOO_FAR;
        }
        final int leniency = profile.chainTeleportMaxDistance();
        BlockPos pos = position;
        BlockPos lastAssisted = position;
        for (int i = 0; i < leniency; ++i) {
            pos = pos.relative(direction);
            final BlockState state = level.getBlockState(pos);
            if (PearlHelper.isTraversable(assisted, level, pos, state, direction)) {
                lastAssisted = pos;
                continue;
            }
            if (!PearlHelper.collisionShape(level, pos).isEmpty()) {
                return ChainOutcome.BLOCKED;
            }
            if (profile.chainTeleportLanding() == PearlProfile.ChainLanding.INSIDE_BLOCK) {
                return ChainOutcome.successful(Vec3.atBottomCenterOf(lastAssisted));
            }
            final OptionalInt maxDrop = profile.chainTeleportMaxDrop();
            final Optional<BlockPos> floor = PearlHelper.locateFloor(level, pos, maxDrop.orElse(0));
            if (floor.isEmpty() && maxDrop.isEmpty()) {
                return ChainOutcome.NO_FLOOR;
            }
            return ChainOutcome.successful(Vec3.atBottomCenterOf(floor.orElse(pos)));
        }
        return ChainOutcome.OUT_OF_REACH;
    }

    // A full face on the travel axis is a wall, like a double slab or the back of a stair
    private static boolean isTraversable(final AssistedKeys assisted, final ServerLevel level, final BlockPos pos, final BlockState state, final Direction direction) {
        final VoxelShape shape = PearlHelper.collisionShape(level, pos);
        return assisted.matches(state) && !Block.isFaceFull(shape, direction) && !Block.isFaceFull(shape, direction.getOpposite());
    }

    private static Optional<BlockPos> locateFloor(final ServerLevel level, final BlockPos position, final int maxDrop) {
        BlockPos pos = position;
        for (int i = 0; i <= maxDrop; ++i) {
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

    private record ChainOutcome(ChainResult result, @Nullable Vec3 positionOrNull) {

        static final ChainOutcome NONE = new ChainOutcome(ChainResult.NONE, null);
        static final ChainOutcome BLOCKED = new ChainOutcome(ChainResult.BLOCKED, null);
        static final ChainOutcome OUT_OF_REACH = new ChainOutcome(ChainResult.OUT_OF_REACH, null);
        static final ChainOutcome TOO_FAR = new ChainOutcome(ChainResult.TOO_FAR, null);
        static final ChainOutcome OBSTRUCTED = new ChainOutcome(ChainResult.OBSTRUCTED, null);
        static final ChainOutcome NO_FLOOR = new ChainOutcome(ChainResult.NO_FLOOR, null);

        static ChainOutcome clipped(final Vec3 position) {
            return new ChainOutcome(ChainResult.CLIPPED, position);
        }

        static ChainOutcome successful(final Vec3 position) {
            return new ChainOutcome(ChainResult.SUCCESSFUL, position);
        }

        public Optional<Vec3> position() {
            return Optional.ofNullable(this.positionOrNull);
        }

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
