package com.moonlightpowered.selenium.combat.impl.configuration.knockback;

import com.moonlightpowered.selenium.combat.impl.legacy.knockback.VanillaLegacyKnockbackProperties;
import com.moonlightpowered.selenium.configuration.combat.knockback.LegacyKnockbackProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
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
