package com.moonlightpowered.selenium.entity;

import com.moonlightpowered.selenium.entity.projectile.VanillaProjectileProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ProjectileProfile<T extends VanillaProjectileProperties> {

    T getThrownPotion();

    T getSnowball();

    T getEgg();

    T getEnderpearl();

    T getExperienceBottle();

}
