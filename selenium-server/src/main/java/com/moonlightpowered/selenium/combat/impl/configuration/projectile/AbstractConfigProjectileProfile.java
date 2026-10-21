package com.moonlightpowered.selenium.combat.impl.configuration.projectile;

import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.configuration.IConfigReloadable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class AbstractConfigProjectileProfile implements ProjectileProfile<ConfigProjectileProperties>, IConfigReloadable {

    private ConfigProjectileProperties arrow;
    private ConfigProjectileProperties spectralArrow;
    private ConfigProjectileProperties trident;
    private ConfigProjectileProperties thrownPotion;
    private ConfigProjectileProperties snowball;
    private ConfigProjectileProperties egg;
    private ConfigProjectileProperties enderpearl;
    private ConfigProjectileProperties experienceBottle;
    private ConfigProjectileProperties fishingHook;

    public AbstractConfigProjectileProfile(
        final ConfigProjectileProperties arrow,
        final ConfigProjectileProperties spectralArrow,
        final ConfigProjectileProperties trident,
        final ConfigProjectileProperties thrownPotion,
        final ConfigProjectileProperties snowball,
        final ConfigProjectileProperties egg,
        final ConfigProjectileProperties enderpearl,
        final ConfigProjectileProperties experienceBottle,
        final ConfigProjectileProperties fishingHook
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
    public ConfigProjectileProperties getArrow() {
        return this.arrow;
    }

    @Override
    public ConfigProjectileProperties getSpectralArrow() {
        return this.spectralArrow;
    }

    @Override
    public ConfigProjectileProperties getTrident() {
        return this.trident;
    }

    @Override
    public ConfigProjectileProperties getThrownPotion() {
        return this.thrownPotion;
    }

    @Override
    public ConfigProjectileProperties getSnowball() {
        return this.snowball;
    }

    @Override
    public ConfigProjectileProperties getEgg() {
        return this.egg;
    }

    @Override
    public ConfigProjectileProperties getEnderpearl() {
        return this.enderpearl;
    }

    @Override
    public ConfigProjectileProperties getExperienceBottle() {
        return this.experienceBottle;
    }

    @Override
    public ConfigProjectileProperties getFishingHook() {
        return this.fishingHook;
    }

    protected final void setArrow(final ConfigProjectileProperties arrow) {
        this.arrow = arrow;
    }

    protected final void setSpectralArrow(final ConfigProjectileProperties spectralArrow) {
        this.spectralArrow = spectralArrow;
    }

    protected final void setTrident(final ConfigProjectileProperties trident) {
        this.trident = trident;
    }

    protected final void setThrownPotion(final ConfigProjectileProperties thrownPotion) {
        this.thrownPotion = thrownPotion;
    }

    protected final void setSnowball(final ConfigProjectileProperties snowball) {
        this.snowball = snowball;
    }

    protected final void setEgg(final ConfigProjectileProperties egg) {
        this.egg = egg;
    }

    protected final void setEnderpearl(final ConfigProjectileProperties enderpearl) {
        this.enderpearl = enderpearl;
    }

    protected final void setExperienceBottle(final ConfigProjectileProperties experienceBottle) {
        this.experienceBottle = experienceBottle;
    }

    protected final void setFishingHook(final ConfigProjectileProperties fishingHook) {
        this.fishingHook = fishingHook;
    }

}
