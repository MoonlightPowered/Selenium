package com.moonlightpowered.selenium.configuration.combat.knockback;

import de.bsommerfeld.jshepherd.annotation.Section;

public class ModernKnockbackConfiguration {

    @Section("melee")
    public ModernKnockbackProperties melee;

    @Section("fishing-hook")
    public ModernKnockbackProperties fishingHook;

    @Section("snowball")
    public ModernKnockbackProperties snowball;

    @Section("egg")
    public ModernKnockbackProperties egg;

    @Section("enderpearl")
    public ModernKnockbackProperties enderpearl;

    @Section("arrow")
    public ModernKnockbackProperties arrow;

    @Section("spectral-arrow")
    public ModernKnockbackProperties spectralArrow;

    @Section("trident")
    public ModernKnockbackProperties trident;

    @Section("fallback")
    public ModernKnockbackProperties fallback;

    private ModernKnockbackConfiguration() {
    }

    public ModernKnockbackConfiguration(final ModernKnockbackProperties melee, final ModernKnockbackProperties fishingHook, final ModernKnockbackProperties snowball, final ModernKnockbackProperties egg, final ModernKnockbackProperties enderpearl, final ModernKnockbackProperties arrow, final ModernKnockbackProperties spectralArrow, final ModernKnockbackProperties trident, final ModernKnockbackProperties fallback) {
        this.melee = melee;
        this.fishingHook = fishingHook;
        this.snowball = snowball;
        this.egg = egg;
        this.enderpearl = enderpearl;
        this.arrow = arrow;
        this.spectralArrow = spectralArrow;
        this.trident = trident;
        this.fallback = fallback;
    }

}
