package com.moonlightpowered.selenium.util;

import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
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
import java.util.List;
import java.util.Optional;

@NullMarked
public final class PearlUtil {
    private PearlUtil() {
        throw new RuntimeException();
    }

    private static final double CLIPPING_SETBACK = 0.5D;

    private static final double ANGLE_45 = 45.0;
    private static final double ANGLE_135 = 135.0;
    private static final double ANGLE_225 = 225.0;
    private static final double ANGLE_315 = 315.0;

    private static final double ANGLE_TOLERANCE = 15.0;

    public static Vec3 performClippingPrevention(final ServerLevel level, final Vec3 originalTeleport, final BlockHitResult hitResult) {
        final Direction direction = hitResult.getDirection();
        final BlockPos hitBlockPos = hitResult.getBlockPos();

        Vec3 teleportPos;
        if (direction.get3DDataValue() <= 1) { // Only UP (0) and DOWN (1)
            final BlockPos adjacentBlockPos = new BlockPos(
                hitBlockPos.getX(),
                hitBlockPos.getY() + direction.getStepY(),
                hitBlockPos.getZ()
            );
            final BlockState adjacentBlockState = level.getBlockState(adjacentBlockPos);
            final VoxelShape shape = ClipContext.Block.COLLIDER.get(adjacentBlockState, level, hitBlockPos, CollisionContext.empty());
            teleportPos = new Vec3(Math.floor(originalTeleport.x()) + 0.5, originalTeleport.y(), Math.floor(originalTeleport.z()) + 0.5); // Center
            if (!shape.isEmpty() && !shape.moonrise$isFullBlock()) {
                final AABB aabb = shape.bounds();

                final double minX = (double) adjacentBlockPos.getX() + aabb.minX;
                final double maxX = (double) adjacentBlockPos.getX() + aabb.maxX;
                final double minZ = (double) adjacentBlockPos.getZ() + aabb.minZ;
                final double maxZ = (double) adjacentBlockPos.getZ() + aabb.maxZ;

                final double east = originalTeleport.x() - minX;
                final double west = maxX - originalTeleport.x();
                final double north = originalTeleport.z() - minZ;
                final double south = maxZ - originalTeleport.z();

                final double minimum = Math.min(Math.min(east, west), Math.min(north, south));
                if (minimum == east) {
                    teleportPos = new Vec3(originalTeleport.x() - CLIPPING_SETBACK, originalTeleport.y(), originalTeleport.z());
                } else if (minimum == west) {
                    teleportPos = new Vec3(originalTeleport.x() + CLIPPING_SETBACK, originalTeleport.y(), originalTeleport.z());
                } else if (minimum == north) {
                    teleportPos = new Vec3(originalTeleport.x(), originalTeleport.y(), originalTeleport.z() - CLIPPING_SETBACK);
                } else {
                    teleportPos = new Vec3(originalTeleport.x(), originalTeleport.y(), originalTeleport.z() + CLIPPING_SETBACK);
                }
            }
        } else {
            teleportPos = new Vec3(
                originalTeleport.x() + ((double) direction.getStepX() * CLIPPING_SETBACK),
                originalTeleport.y(),
                originalTeleport.z() + ((double) direction.getStepZ() * CLIPPING_SETBACK)
            );
        }
        return teleportPos;
    }

    public static Vec3 performAssistance(final ThrownEnderpearl pearl, final PearlProfile profile, final ServerLevel level, final Vec3 originalTeleport, final BlockHitResult hitResult) {
        final List<ResourceKey<Block>> assistedBlocks = profile.getAssistedBlocks()
            .stream()
            .filter(PearlAssistedBlock::allowsChainTeleport)
            .map(block -> ResourceKey.create(Registries.BLOCK, PaperAdventure.asVanilla(block.key())))
            .toList();
        final List<TagKey<Block>> assistedTags = profile.getAssistedTags()
            .stream()
            .filter(PearlAssistedBlock::allowsChainTeleport)
            .map(tag -> TagKey.create(Registries.BLOCK, PaperAdventure.asVanilla(tag.key())))
            .toList();
        final Direction direction = hitResult.getDirection();
        final BlockPos hitBlockPos = hitResult.getBlockPos();
        final BlockState hitBlockState = level.getBlockState(hitBlockPos);
        final boolean isHitBlockStateAssisted = hitBlockState.selenium$isAny(assistedBlocks, assistedTags);

        Vec3 teleportPos = originalTeleport;
        if (direction.get3DDataValue() <= 1) { // Only UP (0) and DOWN (1)
            // Check adjacent only if the hit block is not assisted (imagine hitting a slab on the top)
            if (isHitBlockStateAssisted) {
                teleportPos = PearlUtil.applyChainTeleport(assistedBlocks, assistedTags, level, hitBlockPos, pearl.getDirection(), profile.getChainTeleportMaxDistance())
                    .orElse(teleportPos);
            } else {
                final BlockPos adjacentBlockPos = new BlockPos(
                    hitBlockPos.getX(),
                    hitBlockPos.getY() + direction.getStepY(),
                    hitBlockPos.getZ()
                );
                final BlockState adjacentBlockState = level.getBlockState(adjacentBlockPos);
                if (adjacentBlockState.selenium$isAny(assistedBlocks, assistedTags)) {
                    teleportPos = PearlUtil.applyChainTeleport(assistedBlocks, assistedTags, level, hitBlockPos, pearl.getDirection(), profile.getChainTeleportMaxDistance())
                        .orElse(teleportPos);
                }
            }
        } else if (isHitBlockStateAssisted){
            teleportPos = PearlUtil.applyChainTeleport(assistedBlocks, assistedTags, level, hitBlockPos, direction.getOpposite(), profile.getChainTeleportMaxDistance())
                .orElse(teleportPos);
        }

        return teleportPos;
    }

    public static Vec3 performDiagonalClipping(final ThrownEnderpearl pearl, final ServerPlayer owner, final PearlProfile profile, final ServerLevel level, final Vec3 originalTeleport, final BlockHitResult hitResult) {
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
        final List<ResourceKey<Block>> assistedBlocks = profile.getAssistedBlocks()
            .stream()
            .filter(PearlAssistedBlock::allowsClipDiagonally)
            .map(block -> ResourceKey.create(Registries.BLOCK, PaperAdventure.asVanilla(block.key())))
            .toList();
        final List<TagKey<Block>> assistedTags = profile.getAssistedTags()
            .stream()
            .filter(PearlAssistedBlock::allowsClipDiagonally)
            .map(block -> TagKey.create(Registries.BLOCK, PaperAdventure.asVanilla(block.key())))
            .toList();

        final BlockState adjacentXBlockState = level.getBlockState(adjacentX);
        final BlockState adjacentZBlockState = level.getBlockState(adjacentZ);
        if (!adjacentXBlockState.selenium$isAny(assistedBlocks, assistedTags) || !adjacentZBlockState.selenium$isAny(assistedBlocks, assistedTags)) {
            return originalTeleport;
        }

        return pearl.position();
    }

    private static Optional<Vec3> applyChainTeleport(final List<ResourceKey<Block>> assistedBlocks, final List<TagKey<Block>> assistedTags, final ServerLevel level, final BlockPos position, final Direction direction, final int leniency) {
        BlockPos pos = position;
        for (int i = 0; i < leniency; ++i) {
            pos = pos.relative(direction);
            final BlockState state = level.getBlockState(pos);
            if (state.selenium$isAny(assistedBlocks, assistedTags)) {
                continue;
            }
            if (ClipContext.Block.COLLIDER.get(state, level, pos, CollisionContext.empty()).isEmpty()) {
                pos = PearlUtil.locateBelowStandingBlock(level, pos, leniency, i)
                    .orElse(pos);
                return Optional.of(new Vec3((double) pos.getX() + 0.5, pos.getY(), (double) pos.getZ() + 0.5));
            }
        }
        return Optional.empty();
    }

    private static Optional<BlockPos> locateBelowStandingBlock(final ServerLevel level, final BlockPos position, final int leniency, final int used) {
        BlockPos pos = position;
        for (int i = used; i < leniency; ++i) {
            final BlockPos below = pos.below();
            final BlockState state = level.getBlockState(below);
            if (!ClipContext.Block.COLLIDER.get(state, level, below, CollisionContext.empty()).isEmpty()) {
                return Optional.of(pos);
            }
            pos = below;
        }
        return Optional.empty();
    }

    public static boolean canInteractWithBlockState(final PearlProfile profile, final BlockState state) {
        for (final PearlAssistedBlock assisted : profile.getAssistedBlocks()) {
            final ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, PaperAdventure.asVanilla(assisted.key()));
            if (state.is(key)) {
                return assisted.allowsInteraction();
            }
        }
        for (final PearlAssistedBlock assisted : profile.getAssistedTags()) {
            final TagKey<Block> key = TagKey.create(Registries.BLOCK, PaperAdventure.asVanilla(assisted.key()));
            if (state.is(key)) {
                return assisted.allowsInteraction();
            }
        }
        return true;
    }

}
