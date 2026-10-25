package com.moonlightpowered.selenium.configuration.combat.knockback;

import de.bsommerfeld.jshepherd.annotation.Section;

public class LegacyKnockbackConfiguration {

    @Section("melee")
    public LegacyKnockbackProperties melee;

    @Section("fishing-hook")
    public LegacyKnockbackProperties fishingHook;

    @Section("snowball")
    public LegacyKnockbackProperties snowball;

    @Section("egg")
    public LegacyKnockbackProperties egg;

    @Section("enderpearl")
    public LegacyKnockbackProperties enderpearl;

    @Section("arrow")
    public LegacyKnockbackProperties arrow;

    @Section("spectral-arrow")
    public LegacyKnockbackProperties spectralArrow;

    @Section("trident")
    public LegacyKnockbackProperties trident;

    @Section("fallback")
    public LegacyKnockbackProperties fallback;

    private LegacyKnockbackConfiguration() {
    }

    public LegacyKnockbackConfiguration(final LegacyKnockbackProperties melee, final LegacyKnockbackProperties fishingHook, final LegacyKnockbackProperties snowball, final LegacyKnockbackProperties egg, final LegacyKnockbackProperties enderpearl, final LegacyKnockbackProperties arrow, final LegacyKnockbackProperties spectralArrow, final LegacyKnockbackProperties trident, final LegacyKnockbackProperties fallback) {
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
