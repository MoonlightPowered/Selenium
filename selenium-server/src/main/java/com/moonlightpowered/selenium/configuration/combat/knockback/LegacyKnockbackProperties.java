package com.moonlightpowered.selenium.configuration.combat.knockback;

import de.bsommerfeld.jshepherd.annotation.Key;

public class LegacyKnockbackProperties {

    @Key("horizontal")
    private double horizontal;

    @Key("vertical")
    private double vertical;

    @Key("vertical-limit")
    private double verticalLimit;

    @Key("horizontal-extra")
    private double horizontalExtra;

    @Key("vertical-extra")
    private double verticalExtra;

    @Key("horizontal-friction")
    private double horizontalFriction;

    @Key("vertical-friction")
    private double verticalFriction;

    private LegacyKnockbackProperties() {
    }

    public LegacyKnockbackProperties(
        final double horizontal,
        final double vertical,
        final double verticalLimit,
        final double horizontalExtra,
        final double verticalExtra,
        final double horizontalFriction,
        final double verticalFriction
    ) {
        this.horizontal = horizontal;
        this.vertical = vertical;
        this.verticalLimit = verticalLimit;
        this.horizontalExtra = horizontalExtra;
        this.verticalExtra = verticalExtra;
        this.horizontalFriction = horizontalFriction;
        this.verticalFriction = verticalFriction;
    }

    public double getHorizontal() {
        return this.horizontal;
    }

    public double getVertical() {
        return this.vertical;
    }

    public double getVerticalLimit() {
        return this.verticalLimit;
    }

    public double getHorizontalExtra() {
        return this.horizontalExtra;
    }

    public double getVerticalExtra() {
        return this.verticalExtra;
    }

    public double getHorizontalFriction() {
        return this.horizontalFriction;
    }

    public double getVerticalFriction() {
        return this.verticalFriction;
    }

}
