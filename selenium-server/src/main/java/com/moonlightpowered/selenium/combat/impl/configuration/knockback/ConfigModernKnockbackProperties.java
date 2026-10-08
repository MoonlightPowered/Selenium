package com.moonlightpowered.selenium.combat.impl.configuration.knockback;

import com.moonlightpowered.selenium.combat.impl.modern.knockback.VanillaModernKnockbackProperties;
import com.moonlightpowered.selenium.configuration.combat.knockback.ModernKnockbackProperties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigModernKnockbackProperties extends VanillaModernKnockbackProperties {

    public ConfigModernKnockbackProperties(final ModernKnockbackProperties properties) {
        super(
            properties.getHorizontalMultiplier(),
            properties.getVerticalMultiplier(),
            properties.getVerticalLimit(),
            properties.getHorizontalFriction(),
            properties.getVerticalFriction(),
            properties.getHorizontalMultiplierExtra(),
            properties.getVerticalMultiplierExtra(),
            properties.getVerticalLimitExtra(),
            properties.getHorizontalFrictionExtra(),
            properties.getVerticalFrictionExtra()
        );
    }

}
