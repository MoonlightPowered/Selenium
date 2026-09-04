package com.moonlightpowered.selenite.entity;

import com.moonlightpowered.selenite.configuration.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenite.configuration.IConfigReloadable;
import com.moonlightpowered.selenite.entity.projectile.ConfigProjectileProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigProjectileProfile implements ProjectileProfile<ConfigProjectileProperties>, IConfigReloadable {

    private final ConfigLegacyCombatProfilePojo pojo;

    private ConfigProjectileProperties thrownPotion;
    private ConfigProjectileProperties snowball;
    private ConfigProjectileProperties egg;
    private ConfigProjectileProperties enderpearl;
    private ConfigProjectileProperties experienceBottle;

    public ConfigProjectileProfile(final ConfigLegacyCombatProfilePojo pojo) {
        this.pojo = pojo;

        this.thrownPotion = new ConfigProjectileProperties(this.pojo.projectile.thrownPotion);
        this.snowball = new ConfigProjectileProperties(this.pojo.projectile.snowball);
        this.egg = new ConfigProjectileProperties(this.pojo.projectile.egg);
        this.enderpearl = new ConfigProjectileProperties(this.pojo.projectile.enderpearl);
        this.experienceBottle = new ConfigProjectileProperties(this.pojo.projectile.experienceBottle);
    }

    @Override
    public void reload() {
        this.thrownPotion = new ConfigProjectileProperties(this.pojo.projectile.thrownPotion);
        this.snowball = new ConfigProjectileProperties(this.pojo.projectile.snowball);
        this.egg = new ConfigProjectileProperties(this.pojo.projectile.egg);
        this.enderpearl = new ConfigProjectileProperties(this.pojo.projectile.enderpearl);
        this.experienceBottle = new ConfigProjectileProperties(this.pojo.projectile.experienceBottle);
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
