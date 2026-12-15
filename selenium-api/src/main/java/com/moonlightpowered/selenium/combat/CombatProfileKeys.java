package com.moonlightpowered.selenium.combat;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Keys of the combat profiles Selenium always registers
 */
@NullMarked
@ApiStatus.Experimental
public final class CombatProfileKeys {
    private CombatProfileKeys() {
        throw new IllegalStateException();
    }

    /**
     * Combat profile for 1.8 combat
     */
    public static final Key LEGACY = Key.key(Key.MINECRAFT_NAMESPACE, "legacy");

    /**
     * Combat profile for the current version of the game
     */
    public static final Key MODERN = Key.key(Key.MINECRAFT_NAMESPACE, "modern");

    /**
     * Combat profile for 1.8 combat with extra knockback multipliers while the victim is on the
     * ground and while the attacker is sprinting
     */
    public static final Key DETAILED = Key.key(Key.MINECRAFT_NAMESPACE, "detailed");

}
