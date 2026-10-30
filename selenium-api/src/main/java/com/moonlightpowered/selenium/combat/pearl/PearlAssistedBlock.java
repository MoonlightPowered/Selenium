package com.moonlightpowered.selenium.combat.pearl;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface PearlAssistedBlock {

    Key key();

    boolean canInteract();

    @Contract(value = "_, _ -> new", pure = true)
    static PearlAssistedBlock of(final Key key, final boolean canInteract) {
        record Impl(Key key, boolean canInteract) implements PearlAssistedBlock {
        }
        return new Impl(key, canInteract);
    }

}
