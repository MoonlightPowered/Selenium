package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.entity.Arrow;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.Trident;
import org.jspecify.annotations.NullMarked;

/**
 * Forms of attack that can cause knockback
 */
@NullMarked
public enum KnockbackSource {

    /**
     * Attacking with hands or tools
     */
    MELEE,

    /**
     * Hitting with a {@link FishHook}
     */
    FISHING_HOOK,

    /**
     * Hitting with a {@link Snowball}
     */
    SNOWBALL,

    /**
     * Hitting with an {@link Egg}
     */
    EGG,

    /**
     * Hitting with an {@link EnderPearl}
     */
    ENDERPEARL,

    /**
     * Hitting with an {@link Arrow}
     */
    ARROW,

    /**
     * Hitting with a {@link SpectralArrow}
     */
    SPECTRAL_ARROW,

    /**
     * Hitting with a {@link Trident}
     */
    TRIDENT,

    /**
     * Any other source
     */
    OTHER,

}
