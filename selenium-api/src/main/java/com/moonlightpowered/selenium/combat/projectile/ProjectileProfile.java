package com.moonlightpowered.selenium.combat.projectile;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ProjectileProfile<T extends VanillaProjectileProperties> {

    T getArrow();

    T getSpectralArrow();

    T getTrident();

    T getThrownPotion();

    T getSnowball();

    T getEgg();

    T getEnderpearl();

    T getExperienceBottle();

    T getFishingHook();

}
