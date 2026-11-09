package com.moonlightpowered.selenium.combat.projectile;

import org.jspecify.annotations.NullMarked;

/**
 * Defines how profiles behave, per type of projectile
 *
 */
@NullMarked
public interface ProjectileProfile {

    ProjectileAttributes getArrow();

    ProjectileAttributes getSpectralArrow();

    ProjectileAttributes getTrident();

    ProjectileAttributes getThrownPotion();

    ProjectileAttributes getSnowball();

    ProjectileAttributes getEgg();

    ProjectileAttributes getEnderpearl();

    ProjectileAttributes getExperienceBottle();

    ProjectileAttributes getFishingHook();

}
