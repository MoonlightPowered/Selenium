package com.moonlightpowered.selenium.configuration.combat.knockback;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;

public class LegacyKnockbackProperties {

    @Comment("Horizontal multiplier")
    @Key("horizontal")
    private double horizontal;

    @Comment("Vertical multiplier")
    @Key("vertical")
    private double vertical;

    @Comment("Vertical velocity limit")
    @Key("vertical-limit")
    private double verticalLimit;

    @Comment("Extra horizontal multiplier while sprinting")
    @Key("horizontal-extra")
    private double horizontalExtra;

    @Comment("Extra vertical multiplier while sprinting")
    @Key("vertical-extra")
    private double verticalExtra;

    @Comment("Horizontal movement resistance, applied before multipliers")
    @Key("horizontal-friction")
    private double horizontalFriction;

    @Comment("Vertical movement resistance, applied before multipliers")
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
