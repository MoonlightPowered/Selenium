package com.moonlightpowered.selenium.combat.configured;

import com.moonlightpowered.selenium.combat.ProjectileSource;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.combat.projectile.VanillaProjectileProperties;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfig;
import org.jspecify.annotations.NullMarked;

/**
 * Projectile profile reading from the projectiles section of a {@link CombatProfileConfig}
 */
@NullMarked
public class ConfiguredProjectileProfile implements ProjectileProfile<VanillaProjectileProperties> {

    private final CombatProfileConfig<?> config;

    public ConfiguredProjectileProfile(final CombatProfileConfig<?> config) {
        this.config = config;
    }

    public VanillaProjectileProperties get(final ProjectileSource source) {
        return this.config.projectiles.get(source).getProperties();
    }

    @Override
    public VanillaProjectileProperties getArrow() {
        return this.get(ProjectileSource.ARROW);
    }

    @Override
    public VanillaProjectileProperties getSpectralArrow() {
        return this.get(ProjectileSource.SPECTRAL_ARROW);
    }

    @Override
    public VanillaProjectileProperties getTrident() {
        return this.get(ProjectileSource.TRIDENT);
    }

    @Override
    public VanillaProjectileProperties getThrownPotion() {
        return this.get(ProjectileSource.THROWN_POTION);
    }

    @Override
    public VanillaProjectileProperties getSnowball() {
        return this.get(ProjectileSource.SNOWBALL);
    }

    @Override
    public VanillaProjectileProperties getEgg() {
        return this.get(ProjectileSource.EGG);
    }

    @Override
    public VanillaProjectileProperties getEnderpearl() {
        return this.get(ProjectileSource.ENDERPEARL);
    }

    @Override
    public VanillaProjectileProperties getExperienceBottle() {
        return this.get(ProjectileSource.EXPERIENCE_BOTTLE);
    }

    @Override
    public VanillaProjectileProperties getFishingHook() {
        return this.get(ProjectileSource.FISHING_HOOK);
    }

}
