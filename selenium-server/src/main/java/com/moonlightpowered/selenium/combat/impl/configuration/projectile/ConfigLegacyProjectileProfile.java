package com.moonlightpowered.selenium.combat.impl.configuration.projectile;

import com.moonlightpowered.selenium.configuration.combat.ConfigLegacyCombatProfilePojo;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigLegacyProjectileProfile extends AbstractConfigProjectileProfile {

    private final ConfigLegacyCombatProfilePojo pojo;

    public ConfigLegacyProjectileProfile(final ConfigLegacyCombatProfilePojo pojo) {
        super(
            new ConfigProjectileProperties(pojo.projectile.arrow),
            new ConfigProjectileProperties(pojo.projectile.spectralArrow),
            new ConfigProjectileProperties(pojo.projectile.trident),
            new ConfigProjectileProperties(pojo.projectile.thrownPotion),
            new ConfigProjectileProperties(pojo.projectile.snowball),
            new ConfigProjectileProperties(pojo.projectile.egg),
            new ConfigProjectileProperties(pojo.projectile.enderpearl),
            new ConfigProjectileProperties(pojo.projectile.experienceBottle),
            new ConfigProjectileProperties(pojo.projectile.fishingHook)
        );
        this.pojo = pojo;
    }

    @Override
    public void reload() {
        this.setArrow(new ConfigProjectileProperties(this.pojo.projectile.arrow));
        this.setSpectralArrow(new ConfigProjectileProperties(this.pojo.projectile.spectralArrow));
        this.setTrident(new ConfigProjectileProperties(this.pojo.projectile.trident));
        this.setThrownPotion(new ConfigProjectileProperties(this.pojo.projectile.thrownPotion));
        this.setSnowball(new ConfigProjectileProperties(this.pojo.projectile.snowball));
        this.setEgg(new ConfigProjectileProperties(this.pojo.projectile.egg));
        this.setEnderpearl(new ConfigProjectileProperties(this.pojo.projectile.enderpearl));
        this.setExperienceBottle(new ConfigProjectileProperties(this.pojo.projectile.experienceBottle));
        this.setFishingHook(new ConfigProjectileProperties(this.pojo.projectile.fishingHook));
    }

}
