package com.moonlightpowered.selenium.combat.impl.configuration.projectile;

import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.configuration.combat.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenium.configuration.IConfigReloadable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigProjectileProfile implements ProjectileProfile<ConfigProjectileProperties>, IConfigReloadable {

    private final ConfigLegacyCombatProfilePojo pojo;

    private ConfigProjectileProperties arrow;
    private ConfigProjectileProperties spectralArrow;
    private ConfigProjectileProperties trident;
    private ConfigProjectileProperties thrownPotion;
    private ConfigProjectileProperties snowball;
    private ConfigProjectileProperties egg;
    private ConfigProjectileProperties enderpearl;
    private ConfigProjectileProperties experienceBottle;

    public ConfigProjectileProfile(final ConfigLegacyCombatProfilePojo pojo) {
        this.pojo = pojo;

        this.arrow = new ConfigProjectileProperties(this.pojo.projectile.arrow);
        this.spectralArrow = new ConfigProjectileProperties(this.pojo.projectile.spectralArrow);
        this.trident = new ConfigProjectileProperties(this.pojo.projectile.trident);
        this.thrownPotion = new ConfigProjectileProperties(this.pojo.projectile.thrownPotion);
        this.snowball = new ConfigProjectileProperties(this.pojo.projectile.snowball);
        this.egg = new ConfigProjectileProperties(this.pojo.projectile.egg);
        this.enderpearl = new ConfigProjectileProperties(this.pojo.projectile.enderpearl);
        this.experienceBottle = new ConfigProjectileProperties(this.pojo.projectile.experienceBottle);
    }

    @Override
    public void reload() {
        this.arrow = new ConfigProjectileProperties(this.pojo.projectile.arrow);
        this.spectralArrow = new ConfigProjectileProperties(this.pojo.projectile.spectralArrow);
        this.trident = new ConfigProjectileProperties(this.pojo.projectile.trident);
        this.thrownPotion = new ConfigProjectileProperties(this.pojo.projectile.thrownPotion);
        this.snowball = new ConfigProjectileProperties(this.pojo.projectile.snowball);
        this.egg = new ConfigProjectileProperties(this.pojo.projectile.egg);
        this.enderpearl = new ConfigProjectileProperties(this.pojo.projectile.enderpearl);
        this.experienceBottle = new ConfigProjectileProperties(this.pojo.projectile.experienceBottle);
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

}
