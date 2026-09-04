package com.moonlightpowered.selenite.entity;

import com.moonlightpowered.selenite.entity.projectile.VanillaProjectileProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ProjectileProfile<T extends VanillaProjectileProperties> {

    T getThrownPotion();

    T getSnowball();

    T getEgg();

    T getEnderpearl();

    T getExperienceBottle();

}
