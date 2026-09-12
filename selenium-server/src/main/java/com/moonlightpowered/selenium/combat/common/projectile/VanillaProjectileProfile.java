package com.moonlightpowered.selenium.combat.common.projectile;

import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.combat.projectile.VanillaProjectileProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class VanillaProjectileProfile implements ProjectileProfile<VanillaProjectileProperties> {

    private final VanillaProjectileProperties thrownPotion;
    private final VanillaProjectileProperties snowball;
    private final VanillaProjectileProperties egg;
    private final VanillaProjectileProperties enderpearl;
    private final VanillaProjectileProperties experienceBottle;

    public VanillaProjectileProfile() {
        this(
            new VanillaProjectileProperties(0.5F, 0.05, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F),
            new VanillaProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(0.7F, 0.07, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F)
        );
    }

    private VanillaProjectileProfile(
        final VanillaProjectileProperties thrownPotion,
        final VanillaProjectileProperties snowball,
        final VanillaProjectileProperties egg,
        final VanillaProjectileProperties enderpearl,
        final VanillaProjectileProperties experienceBottle
    ) {
        this.thrownPotion = thrownPotion;
        this.snowball = snowball;
        this.egg = egg;
        this.enderpearl = enderpearl;
        this.experienceBottle = experienceBottle;
    }

    @Override
    public VanillaProjectileProperties getThrownPotion() {
        return this.thrownPotion;
    }

    @Override
    public VanillaProjectileProperties getSnowball() {
        return this.snowball;
    }

    @Override
    public VanillaProjectileProperties getEgg() {
        return this.egg;
    }

    @Override
    public VanillaProjectileProperties getEnderpearl() {
        return this.enderpearl;
    }

    @Override
    public VanillaProjectileProperties getExperienceBottle() {
        return this.experienceBottle;
    }

}
