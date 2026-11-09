package com.moonlightpowered.selenium.combat.projectile;

import org.jspecify.annotations.NullMarked;

/**
 * Defines how profiles behave, per type of projectile
 *
 */
@NullMarked
public interface ProjectileProfile {

    ProjectileAttributes arrow();

    ProjectileAttributes spectralArrow();

    ProjectileAttributes trident();

    ProjectileAttributes thrownPotion();

    ProjectileAttributes snowball();

    ProjectileAttributes egg();

    ProjectileAttributes enderpearl();

    ProjectileAttributes experienceBottle();

    ProjectileAttributes fishingHook();

}
