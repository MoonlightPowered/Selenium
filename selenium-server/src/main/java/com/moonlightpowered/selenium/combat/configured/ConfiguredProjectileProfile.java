package com.moonlightpowered.selenium.combat.configured;

import com.moonlightpowered.selenium.combat.ProjectileSource;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileSettings;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfig;
import org.jspecify.annotations.NullMarked;

/**
 * Projectile profile reading from the projectiles section of a {@link CombatProfileConfig}
 */
@NullMarked
public class ConfiguredProjectileProfile implements ProjectileProfile<ProjectileSettings> {

    private final CombatProfileConfig<?> config;

    public ConfiguredProjectileProfile(final CombatProfileConfig<?> config) {
        this.config = config;
    }

    public ProjectileSettings get(final ProjectileSource source) {
        return this.config.projectiles.get(source).getSettings();
    }

    @Override
    public ProjectileSettings getArrow() {
        return this.get(ProjectileSource.ARROW);
    }

    @Override
    public ProjectileSettings getSpectralArrow() {
        return this.get(ProjectileSource.SPECTRAL_ARROW);
    }

    @Override
    public ProjectileSettings getTrident() {
        return this.get(ProjectileSource.TRIDENT);
    }

    @Override
    public ProjectileSettings getThrownPotion() {
        return this.get(ProjectileSource.THROWN_POTION);
    }

    @Override
    public ProjectileSettings getSnowball() {
        return this.get(ProjectileSource.SNOWBALL);
    }

    @Override
    public ProjectileSettings getEgg() {
        return this.get(ProjectileSource.EGG);
    }

    @Override
    public ProjectileSettings getEnderpearl() {
        return this.get(ProjectileSource.ENDERPEARL);
    }

    @Override
    public ProjectileSettings getExperienceBottle() {
        return this.get(ProjectileSource.EXPERIENCE_BOTTLE);
    }

    @Override
    public ProjectileSettings getFishingHook() {
        return this.get(ProjectileSource.FISHING_HOOK);
    }

}
