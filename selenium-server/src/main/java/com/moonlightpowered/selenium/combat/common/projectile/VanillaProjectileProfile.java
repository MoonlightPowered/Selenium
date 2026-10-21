package com.moonlightpowered.selenium.combat.common.projectile;

import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.combat.projectile.VanillaProjectileProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class VanillaProjectileProfile implements ProjectileProfile<VanillaProjectileProperties> {

    private final VanillaProjectileProperties arrow;
    private final VanillaProjectileProperties spectralArrow;
    private final VanillaProjectileProperties trident;
    private final VanillaProjectileProperties thrownPotion;
    private final VanillaProjectileProperties snowball;
    private final VanillaProjectileProperties egg;
    private final VanillaProjectileProperties enderpearl;
    private final VanillaProjectileProperties experienceBottle;
    private final VanillaProjectileProperties fishingHook;

    public VanillaProjectileProfile() {
        this(
            new VanillaProjectileProperties(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(3.0F, 0.05, 0.99F, 0.99F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(0.5F, 0.05, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F),
            new VanillaProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F),
            new VanillaProjectileProperties(0.7F, 0.07, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F),
            new VanillaProjectileProperties(1.5F, 0.04, 0.98F, 0.3F, 0.16F, 0.10000000149011612F, 1.0F)
        );
    }

    private VanillaProjectileProfile(
        final VanillaProjectileProperties arrow,
        final VanillaProjectileProperties spectralArrow,
        final VanillaProjectileProperties trident,
        final VanillaProjectileProperties thrownPotion,
        final VanillaProjectileProperties snowball,
        final VanillaProjectileProperties egg,
        final VanillaProjectileProperties enderpearl,
        final VanillaProjectileProperties experienceBottle,
        final VanillaProjectileProperties fishingHook
    ) {
        this.arrow = arrow;
        this.spectralArrow = spectralArrow;
        this.trident = trident;
        this.thrownPotion = thrownPotion;
        this.snowball = snowball;
        this.egg = egg;
        this.enderpearl = enderpearl;
        this.experienceBottle = experienceBottle;
        this.fishingHook = fishingHook;
    }

    @Override
    public VanillaProjectileProperties getArrow() {
        return this.arrow;
    }

    @Override
    public VanillaProjectileProperties getSpectralArrow() {
        return this.spectralArrow;
    }

    @Override
    public VanillaProjectileProperties getTrident() {
        return this.trident;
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

    @Override
    public VanillaProjectileProperties getFishingHook() {
        return this.fishingHook;
    }

}
