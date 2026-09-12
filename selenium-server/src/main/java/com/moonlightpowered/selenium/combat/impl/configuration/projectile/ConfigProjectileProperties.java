package com.moonlightpowered.selenium.combat.impl.configuration.projectile;

import com.moonlightpowered.selenium.combat.projectile.VanillaProjectileProperties;
import com.moonlightpowered.selenium.configuration.combat.projectile.ProjectileProperties;

public class ConfigProjectileProperties extends VanillaProjectileProperties {

    public ConfigProjectileProperties(final ProjectileProperties properties) {
        super(
            properties.getPower(),
            properties.getGravity(),
            properties.getAirDrag(),
            properties.getWaterDrag(),
            properties.getHorizontalOffset(),
            properties.getVerticalOffset(),
            properties.getUncertainty()
        );
    }

}
