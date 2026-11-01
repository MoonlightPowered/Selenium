package com.moonlightpowered.selenium.combat.pearl;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface PearlAssistedBlock {

    Key key();

    boolean canInteract();

    boolean canChainTeleport();

    boolean canClipDiagonally();

    @Contract(value = "_, _, _, _ -> new", pure = true)
    static PearlAssistedBlock of(final Key key, final boolean canInteract, final boolean canChainTeleport, final boolean canClipDiagonally) {
        record Impl(Key key, boolean canInteract, boolean canChainTeleport, boolean canClipDiagonally) implements PearlAssistedBlock {
        }
        return new Impl(key, canInteract, canChainTeleport, canClipDiagonally);
    }

}
