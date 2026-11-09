package com.moonlightpowered.selenium.combat.pearl;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Block that executes some teleportation assistance when hit by an {@link org.bukkit.entity.EnderPearl}
 */
@NullMarked
public interface PearlAssistedBlock {

    Key key();

    boolean allowsInteraction();

    boolean allowsChainTeleport();

    boolean allowsClipDiagonally();

    @Contract(value = "_, _, _, _ -> new", pure = true)
    static PearlAssistedBlock of(final Key key, final boolean allowsInteract, final boolean allowsChainTeleport, final boolean allowsClipDiagonally) {
        record Impl(Key key, boolean allowsInteraction, boolean allowsChainTeleport, boolean allowsClipDiagonally) implements PearlAssistedBlock {
        }
        return new Impl(key, allowsInteract, allowsChainTeleport, allowsClipDiagonally);
    }

}
