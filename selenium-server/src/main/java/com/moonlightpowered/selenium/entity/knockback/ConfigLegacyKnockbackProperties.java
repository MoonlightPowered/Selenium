package com.moonlightpowered.selenium.entity.knockback;

import com.moonlightpowered.selenium.configuration.combat.LegacyKnockbackProperties;

public class ConfigLegacyKnockbackProperties extends VanillaLegacyKnockbackProperties {

    public ConfigLegacyKnockbackProperties(final LegacyKnockbackProperties properties) {
        super(
            properties.getHorizontal(),
            properties.getVertical(),
            properties.getVerticalLimit(),
            properties.getHorizontalExtra(),
            properties.getVerticalExtra(),
            properties.getHorizontalFriction(),
            properties.getVerticalFriction()
        );
    }

}
