package com.moonlightpowered.selenium.entity.projectile;

import com.moonlightpowered.selenium.configuration.combat.ProjectileProperties;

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
