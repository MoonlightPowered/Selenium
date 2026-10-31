package com.moonlightpowered.selenium.util;

import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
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
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@NullMarked
public final class PearlUtil {
    private PearlUtil() {
        throw new RuntimeException();
    }

    private static final double CLIPPING_SETBACK = 0.5D;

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
        final List<ResourceKey<Block>> assisted = profile.getAssistedBlocks()
            .stream()
            .map(block -> ResourceKey.create(Registries.BLOCK, PaperAdventure.asVanilla(block.key())))
            .toList();
        final Direction direction = hitResult.getDirection();
        final BlockPos hitBlockPos = hitResult.getBlockPos();
        final BlockState hitBlockState = level.getBlockState(hitBlockPos);
        final boolean isHitBlockStateAssisted = PearlUtil.isAny(hitBlockState, assisted);

        Vec3 teleportPos = originalTeleport;
        if (direction.get3DDataValue() <= 1) { // Only UP (0) and DOWN (1)
            // Check adjacent only if the hit block is not assisted (imagine hitting a slab on the top)
            if (isHitBlockStateAssisted) {
                teleportPos = PearlUtil.applyLeniency(assisted, level, hitBlockPos, pearl.getDirection(), profile.getTeleportLeniency())
                    .orElse(teleportPos);
            } else {
                final BlockPos adjacentBlockPos = new BlockPos(
                    hitBlockPos.getX(),
                    hitBlockPos.getY() + direction.getStepY(),
                    hitBlockPos.getZ()
                );
                final BlockState adjacentBlockState = level.getBlockState(adjacentBlockPos);
                if (PearlUtil.isAny(adjacentBlockState, assisted)) {
                    teleportPos = PearlUtil.applyLeniency(assisted, level, hitBlockPos, pearl.getDirection(), profile.getTeleportLeniency())
                        .orElse(teleportPos);
                }
            }
        } else if (isHitBlockStateAssisted){
            teleportPos = PearlUtil.applyLeniency(assisted, level, hitBlockPos, direction.getOpposite(), profile.getTeleportLeniency())
                .orElse(teleportPos);
        }

        return teleportPos;
    }

    private static Optional<Vec3> applyLeniency(final List<ResourceKey<Block>> assistedBlocks, final ServerLevel level, final BlockPos position, final Direction direction, final int leniency) {
        BlockPos pos = position;
        for (int i = 0; i < leniency; ++i) {
            pos = pos.relative(direction);
            final BlockState state = level.getBlockState(pos);
            if (PearlUtil.isAny(state, assistedBlocks)) {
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

    private static boolean isAny(final BlockState state, final Collection<ResourceKey<Block>> resourceKeys) {
        for (final ResourceKey<Block> resourceKey : resourceKeys) {
            if (state.is(resourceKey)) {
                return true;
            }
        }
        return false;
    }

    public static boolean canInteractWithBlockState(final PearlProfile profile, final BlockState state) {
        for (final PearlAssistedBlock assisted : profile.getAssistedBlocks()) {
            final ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, PaperAdventure.asVanilla(assisted.key()));
            if (state.is(key)) {
                return assisted.canInteract();
            }
        }
        return true;
    }

}
