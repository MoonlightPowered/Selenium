package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.knockback.DetailedKnockbackAttributes;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@NullMarked
@ConfigSerializable
@SuppressWarnings({"FieldMayBeFinal", "FieldCanBeLocal"})
public class DetailedKnockbackConfiguration extends KnockbackConfiguration implements DetailedKnockbackAttributes {

    @Comment("Multiplier applied to the horizontal velocity of every hit while the victim is on the ground")
    public double groundHorizontal = 1.0;

    @Comment("Multiplier applied to the vertical velocity of every hit while the victim is on the ground")
    public double groundVertical = 1.0;

    @Comment("Multiplier applied to the extra horizontal velocity while the attacker is sprinting")
    public double sprintHorizontal = 1.0;

    @Comment("Multiplier applied to the extra vertical velocity while the attacker is sprinting")
    public double sprintVertical = 1.0;

    protected DetailedKnockbackConfiguration() {
    }

    public DetailedKnockbackConfiguration(final DetailedKnockbackAttributes attributes) {
        super(attributes);
        this.groundHorizontal = attributes.groundHorizontal();
        this.groundVertical = attributes.groundVertical();
        this.sprintHorizontal = attributes.sprintHorizontal();
        this.sprintVertical = attributes.sprintVertical();
    }

    @Override
    public double groundHorizontal() {
        return this.groundHorizontal;
    }

    @Override
    public double groundVertical() {
        return this.groundVertical;
    }

    @Override
    public double sprintHorizontal() {
        return this.sprintHorizontal;
    }

    @Override
    public double sprintVertical() {
        return this.sprintVertical;
    }

}
