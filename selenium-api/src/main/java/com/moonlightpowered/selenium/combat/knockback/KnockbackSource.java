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
 * Supported knockback sources for combat
 */
@NullMarked
public enum KnockbackSource {

    /**
     * Attacking with hands or tools
     */
    MELEE,

    /**
     * {@link FishHook}
     */
    FISHING_HOOK,

    /**
     * {@link Snowball}
     */
    SNOWBALL,

    /**
     * {@link Egg}
     */
    EGG,

    /**
     * {@link EnderPearl}
     */
    ENDERPEARL,

    /**
     * {@link Arrow}
     */
    ARROW,

    /**
     * {@link SpectralArrow}
     */
    SPECTRAL_ARROW,

    /**
     * {@link Trident}
     */
    TRIDENT,

    /**
     * Any other source
     */
    OTHER,

}
