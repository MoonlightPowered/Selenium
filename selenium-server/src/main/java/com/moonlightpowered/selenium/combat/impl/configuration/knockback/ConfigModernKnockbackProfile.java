package com.moonlightpowered.selenium.combat.impl.configuration.knockback;

import com.moonlightpowered.selenium.combat.impl.AbstractModernKnockbackProfile;
import com.moonlightpowered.selenium.configuration.IConfigReloadable;
import com.moonlightpowered.selenium.configuration.combat.ConfigModernCombatProfilePojo;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigModernKnockbackProfile extends AbstractModernKnockbackProfile<ConfigModernKnockbackProperties> implements IConfigReloadable {

    private final ConfigModernCombatProfilePojo pojo;

    private ConfigModernKnockbackProperties melee;
    private ConfigModernKnockbackProperties fishingHook;
    private ConfigModernKnockbackProperties snowball;
    private ConfigModernKnockbackProperties egg;
    private ConfigModernKnockbackProperties enderpearl;
    private ConfigModernKnockbackProperties arrow;
    private ConfigModernKnockbackProperties spectralArrow;
    private ConfigModernKnockbackProperties trident;
    private ConfigModernKnockbackProperties fallback;

    public ConfigModernKnockbackProfile(final ConfigModernCombatProfilePojo pojo) {
        this.pojo = pojo;

        this.melee = new ConfigModernKnockbackProperties(this.pojo.knockback.melee);
        this.fishingHook = new ConfigModernKnockbackProperties(this.pojo.knockback.fishingHook);
        this.snowball = new ConfigModernKnockbackProperties(this.pojo.knockback.snowball);
        this.egg = new ConfigModernKnockbackProperties(this.pojo.knockback.egg);
        this.enderpearl = new ConfigModernKnockbackProperties(this.pojo.knockback.enderpearl);
        this.arrow = new ConfigModernKnockbackProperties(this.pojo.knockback.arrow);
        this.spectralArrow = new ConfigModernKnockbackProperties(this.pojo.knockback.spectralArrow);
        this.trident = new ConfigModernKnockbackProperties(this.pojo.knockback.trident);
        this.fallback = new ConfigModernKnockbackProperties(this.pojo.knockback.fallback);
    }

    @Override
    public void reload() {
        this.melee = new ConfigModernKnockbackProperties(this.pojo.knockback.melee);
        this.fishingHook = new ConfigModernKnockbackProperties(this.pojo.knockback.fishingHook);
        this.snowball = new ConfigModernKnockbackProperties(this.pojo.knockback.snowball);
        this.egg = new ConfigModernKnockbackProperties(this.pojo.knockback.egg);
        this.enderpearl = new ConfigModernKnockbackProperties(this.pojo.knockback.enderpearl);
        this.arrow = new ConfigModernKnockbackProperties(this.pojo.knockback.arrow);
        this.spectralArrow = new ConfigModernKnockbackProperties(this.pojo.knockback.spectralArrow);
        this.trident = new ConfigModernKnockbackProperties(this.pojo.knockback.trident);
        this.fallback = new ConfigModernKnockbackProperties(this.pojo.knockback.fallback);
    }

    @Override
    public ConfigModernKnockbackProperties getMelee() {
        return this.melee;
    }

    @Override
    public ConfigModernKnockbackProperties getFishingHook() {
        return this.fishingHook;
    }

    @Override
    public ConfigModernKnockbackProperties getSnowball() {
        return this.snowball;
    }

    @Override
    public ConfigModernKnockbackProperties getEgg() {
        return this.egg;
    }

    @Override
    public ConfigModernKnockbackProperties getEnderpearl() {
        return this.enderpearl;
    }

    @Override
    public ConfigModernKnockbackProperties getArrow() {
        return this.arrow;
    }

    @Override
    public ConfigModernKnockbackProperties getSpectralArrow() {
        return this.spectralArrow;
    }

    @Override
    public ConfigModernKnockbackProperties getTrident() {
        return this.trident;
    }

    @Override
    public ConfigModernKnockbackProperties getFallback() {
        return this.fallback;
    }

}
