package com.moonlightpowered.selenite.entity;

import com.moonlightpowered.selenite.configuration.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenite.configuration.IConfigReloadable;
import com.moonlightpowered.selenite.entity.knockback.ConfigLegacyKnockbackProperties;
import com.moonlightpowered.selenite.entity.knockback.VanillaLegacyKnockbackProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigLegacyKnockbackProfile extends AbstractLegacyKnockbackProfile<ConfigLegacyKnockbackProperties> implements IConfigReloadable {

    private final ConfigLegacyCombatProfilePojo pojo;

    private ConfigLegacyKnockbackProperties melee;
    private ConfigLegacyKnockbackProperties fishingHook;
    private ConfigLegacyKnockbackProperties snowball;
    private ConfigLegacyKnockbackProperties egg;
    private ConfigLegacyKnockbackProperties enderpearl;
    private ConfigLegacyKnockbackProperties arrow;
    private ConfigLegacyKnockbackProperties spectralArrow;
    private ConfigLegacyKnockbackProperties trident;
    private ConfigLegacyKnockbackProperties fallback;

    public ConfigLegacyKnockbackProfile(final ConfigLegacyCombatProfilePojo pojo) {
        this.pojo = pojo;

        this.melee = new ConfigLegacyKnockbackProperties(this.pojo.knockback.melee);
        this.fishingHook = new ConfigLegacyKnockbackProperties(this.pojo.knockback.fishingHook);
        this.snowball = new ConfigLegacyKnockbackProperties(this.pojo.knockback.snowball);
        this.egg = new ConfigLegacyKnockbackProperties(this.pojo.knockback.egg);
        this.enderpearl = new ConfigLegacyKnockbackProperties(this.pojo.knockback.enderpearl);
        this.arrow = new ConfigLegacyKnockbackProperties(this.pojo.knockback.arrow);
        this.spectralArrow = new ConfigLegacyKnockbackProperties(this.pojo.knockback.spectralArrow);
        this.trident = new ConfigLegacyKnockbackProperties(this.pojo.knockback.trident);
        this.fallback = new ConfigLegacyKnockbackProperties(this.pojo.knockback.fallback);
    }

    @Override
    public void reload() {
        this.melee = new ConfigLegacyKnockbackProperties(this.pojo.knockback.melee);
        this.fishingHook = new ConfigLegacyKnockbackProperties(this.pojo.knockback.fishingHook);
        this.snowball = new ConfigLegacyKnockbackProperties(this.pojo.knockback.snowball);
        this.egg = new ConfigLegacyKnockbackProperties(this.pojo.knockback.egg);
        this.enderpearl = new ConfigLegacyKnockbackProperties(this.pojo.knockback.enderpearl);
        this.arrow = new ConfigLegacyKnockbackProperties(this.pojo.knockback.arrow);
        this.spectralArrow = new ConfigLegacyKnockbackProperties(this.pojo.knockback.spectralArrow);
        this.trident = new ConfigLegacyKnockbackProperties(this.pojo.knockback.trident);
        this.fallback = new ConfigLegacyKnockbackProperties(this.pojo.knockback.fallback);
    }

    @Override
    public ConfigLegacyKnockbackProperties getMelee() {
        return this.melee;
    }

    @Override
    public ConfigLegacyKnockbackProperties getFishingHook() {
        return this.fishingHook;
    }

    @Override
    public ConfigLegacyKnockbackProperties getSnowball() {
        return this.snowball;
    }

    @Override
    public ConfigLegacyKnockbackProperties getEgg() {
        return this.egg;
    }

    @Override
    public ConfigLegacyKnockbackProperties getEnderpearl() {
        return this.enderpearl;
    }

    @Override
    public ConfigLegacyKnockbackProperties getArrow() {
        return this.arrow;
    }

    @Override
    public ConfigLegacyKnockbackProperties getSpectralArrow() {
        return this.spectralArrow;
    }

    @Override
    public ConfigLegacyKnockbackProperties getTrident() {
        return this.trident;
    }

    @Override
    public ConfigLegacyKnockbackProperties getFallback() {
        return this.fallback;
    }

}
