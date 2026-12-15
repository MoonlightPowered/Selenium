package com.moonlightpowered.selenium.combat.projectile;

import org.bukkit.entity.Arrow;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.Trident;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Supported projectiles for combat
 */
@NullMarked
@ApiStatus.Experimental
public enum ProjectileType {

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
     * {@link ThrownPotion}
     */
    THROWN_POTION,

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
     * {@link ThrownExpBottle}
     */
    EXPERIENCE_BOTTLE,

    /**
     * {@link FishHook}
     */
    FISHING_HOOK,

}
