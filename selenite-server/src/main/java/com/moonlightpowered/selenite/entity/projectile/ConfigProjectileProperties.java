package com.moonlightpowered.selenite.entity.projectile;

import com.moonlightpowered.selenite.configuration.combat.ProjectileProperties;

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
