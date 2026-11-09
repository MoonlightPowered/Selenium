package com.moonlightpowered.selenium.combat.configured;

import com.moonlightpowered.selenium.combat.ProjectileSource;
import com.moonlightpowered.selenium.combat.projectile.ProjectileAttributes;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfig;
import org.jspecify.annotations.NullMarked;

/**
 * Projectile profile reading from the projectiles section of a {@link CombatProfileConfig}
 */
@NullMarked
public class ConfiguredProjectileProfile implements ProjectileProfile {

    private final CombatProfileConfig<?> config;

    public ConfiguredProjectileProfile(final CombatProfileConfig<?> config) {
        this.config = config;
    }

    public ProjectileAttributes get(final ProjectileSource source) {
        return this.config.projectiles.get(source).getAttributes();
    }

    @Override
    public ProjectileAttributes arrow() {
        return this.get(ProjectileSource.ARROW);
    }

    @Override
    public ProjectileAttributes spectralArrow() {
        return this.get(ProjectileSource.SPECTRAL_ARROW);
    }

    @Override
    public ProjectileAttributes trident() {
        return this.get(ProjectileSource.TRIDENT);
    }

    @Override
    public ProjectileAttributes thrownPotion() {
        return this.get(ProjectileSource.THROWN_POTION);
    }

    @Override
    public ProjectileAttributes snowball() {
        return this.get(ProjectileSource.SNOWBALL);
    }

    @Override
    public ProjectileAttributes egg() {
        return this.get(ProjectileSource.EGG);
    }

    @Override
    public ProjectileAttributes enderpearl() {
        return this.get(ProjectileSource.ENDERPEARL);
    }

    @Override
    public ProjectileAttributes experienceBottle() {
        return this.get(ProjectileSource.EXPERIENCE_BOTTLE);
    }

    @Override
    public ProjectileAttributes fishingHook() {
        return this.get(ProjectileSource.FISHING_HOOK);
    }

}
