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
public class ConfiguredProjectileProfile implements ProjectileProfile<ProjectileAttributes> {

    private final CombatProfileConfig<?> config;

    public ConfiguredProjectileProfile(final CombatProfileConfig<?> config) {
        this.config = config;
    }

    public ProjectileAttributes get(final ProjectileSource source) {
        return this.config.projectiles.get(source).getAttributes();
    }

    @Override
    public ProjectileAttributes getArrow() {
        return this.get(ProjectileSource.ARROW);
    }

    @Override
    public ProjectileAttributes getSpectralArrow() {
        return this.get(ProjectileSource.SPECTRAL_ARROW);
    }

    @Override
    public ProjectileAttributes getTrident() {
        return this.get(ProjectileSource.TRIDENT);
    }

    @Override
    public ProjectileAttributes getThrownPotion() {
        return this.get(ProjectileSource.THROWN_POTION);
    }

    @Override
    public ProjectileAttributes getSnowball() {
        return this.get(ProjectileSource.SNOWBALL);
    }

    @Override
    public ProjectileAttributes getEgg() {
        return this.get(ProjectileSource.EGG);
    }

    @Override
    public ProjectileAttributes getEnderpearl() {
        return this.get(ProjectileSource.ENDERPEARL);
    }

    @Override
    public ProjectileAttributes getExperienceBottle() {
        return this.get(ProjectileSource.EXPERIENCE_BOTTLE);
    }

    @Override
    public ProjectileAttributes getFishingHook() {
        return this.get(ProjectileSource.FISHING_HOOK);
    }

}
