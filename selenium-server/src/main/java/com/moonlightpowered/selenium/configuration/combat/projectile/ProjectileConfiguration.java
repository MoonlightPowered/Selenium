package com.moonlightpowered.selenium.configuration.combat.projectile;

import com.moonlightpowered.selenium.configuration.misc.ProjectileSource;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NonNull;

public class ProjectileConfiguration<T> {

    @Section("arrow")
    public T arrow;

    @Section("spectral-arrow")
    public T spectralArrow;

    @Section("trident")
    public T trident;

    @Section("thrown-potion")
    public T thrownPotion;

    @Section("snowball")
    public T snowball;

    @Section("egg")
    public T egg;

    @Section("enderpearl")
    public T enderpearl;

    @Section("experience-bottle")
    public T experienceBottle;

    @Section("fishing-hook")
    public T fishingHook;

    private ProjectileConfiguration() {
    }

    public ProjectileConfiguration(final T arrow, final T spectralArrow, final T trident, final T thrownPotion, final T snowball, final T egg, final T enderpearl, final T experienceBottle, final T fishingHook) {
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

    public T fromSource(final @NonNull ProjectileSource source) {
        return switch (source) {
            case ARROW -> this.arrow;
            case SPECTRAL_ARROW -> this.spectralArrow;
            case TRIDENT -> this.trident;
            case THROWN_POTION -> this.thrownPotion;
            case SNOWBALL -> this.snowball;
            case EGG -> this.egg;
            case ENDERPEARL -> this.enderpearl;
            case EXPERIENCE_BOTTLE -> this.experienceBottle;
            case FISHING_HOOK -> this.fishingHook;
        };
    }

}
