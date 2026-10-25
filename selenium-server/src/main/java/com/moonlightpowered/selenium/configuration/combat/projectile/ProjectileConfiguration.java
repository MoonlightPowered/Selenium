package com.moonlightpowered.selenium.configuration.combat.projectile;

import de.bsommerfeld.jshepherd.annotation.Section;

public class ProjectileConfiguration {

    @Section("arrow")
    public ProjectileProperties arrow;

    @Section("spectral-arrow")
    public ProjectileProperties spectralArrow;

    @Section("trident")
    public ProjectileProperties trident;

    @Section("thrown-potion")
    public ProjectileProperties thrownPotion;

    @Section("snowball")
    public ProjectileProperties snowball;

    @Section("egg")
    public ProjectileProperties egg;

    @Section("enderpearl")
    public ProjectileProperties enderpearl;

    @Section("experience-bottle")
    public ProjectileProperties experienceBottle;

    @Section("fishing-hook")
    public ProjectileProperties fishingHook;

    private ProjectileConfiguration() {
    }

    public ProjectileConfiguration(final ProjectileProperties arrow, final ProjectileProperties spectralArrow, final ProjectileProperties trident, final ProjectileProperties thrownPotion, final ProjectileProperties snowball, final ProjectileProperties egg, final ProjectileProperties enderpearl, final ProjectileProperties experienceBottle, final ProjectileProperties fishingHook) {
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

}
