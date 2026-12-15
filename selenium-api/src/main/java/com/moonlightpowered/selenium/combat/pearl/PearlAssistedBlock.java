package com.moonlightpowered.selenium.combat.pearl;

import net.kyori.adventure.key.Key;
import org.bukkit.entity.EnderPearl;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Block or tag, that assists the teleport of a player when an {@link EnderPearl} that hits it
 */
@NullMarked
@ApiStatus.Experimental
public interface PearlAssistedBlock {

    /**
     * Key of the block or tag
     *
     * @return key
     */
    Key key();

    /**
     * Can the block be interacted with while holding a pearl
     *
     * @return boolean
     */
    boolean allowsInteraction();

    /**
     * Can the block pass the teleport destination to its opposite side when hit
     *
     * @return boolean
     */
    boolean allowsChainTeleport();

    /**
     * Should the block be excluded from clipping prevention when teleporting diagonally
     * <p>
     * This only applies when the player is besides the block to clip into
     *
     * @return boolean
     */
    boolean allowsClipDiagonally();

    /**
     * Creates an assisted block
     *
     * @param key block or tag key
     * @param allowsInteraction can the block be interacted with while holding a pearl
     * @param allowsChainTeleport can the block transfer the teleport to its opposite side
     * @param allowsClipDiagonally is the block excluded from diagonal clipping prevention
     *
     * @return assisted block
     */
    @Contract(value = "_, _, _, _ -> new", pure = true)
    static PearlAssistedBlock of(final Key key, final boolean allowsInteraction, final boolean allowsChainTeleport, final boolean allowsClipDiagonally) {
        record Impl(Key key, boolean allowsInteraction, boolean allowsChainTeleport, boolean allowsClipDiagonally) implements PearlAssistedBlock {
        }
        return new Impl(key, allowsInteraction, allowsChainTeleport, allowsClipDiagonally);
    }

}
