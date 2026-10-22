package com.moonlightpowered.selenium.configuration.combat.knockback;

import com.moonlightpowered.selenium.configuration.misc.KnockbackSource;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NonNull;

public class KnockbackConfiguration<T> {

    @Section("melee")
    public T melee;

    @Section("fishing-hook")
    public T fishingHook;

    @Section("snowball")
    public T snowball;

    @Section("egg")
    public T egg;

    @Section("enderpearl")
    public T enderpearl;

    @Section("arrow")
    public T arrow;

    @Section("spectral-arrow")
    public T spectralArrow;

    @Section("trident")
    public T trident;

    @Section("fallback")
    public T fallback;

    private KnockbackConfiguration() {
    }

    public KnockbackConfiguration(final T melee, final T fishingHook, final T snowball, final T egg, final T enderpearl, final T arrow, final T spectralArrow, final T trident, final T fallback) {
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

    public T fromSource(final @NonNull KnockbackSource source) {
        return switch (source) {
            case MELEE -> this.melee;
            case FISHING_HOOK -> this.fishingHook;
            case SNOWBALL -> this.snowball;
            case EGG -> this.egg;
            case ENDERPEARL -> this.enderpearl;
            case ARROW -> this.arrow;
            case SPECTRAL_ARROW -> this.spectralArrow;
            case TRIDENT -> this.trident;
            case FALLBACK -> this.fallback;
        };
    }

}
