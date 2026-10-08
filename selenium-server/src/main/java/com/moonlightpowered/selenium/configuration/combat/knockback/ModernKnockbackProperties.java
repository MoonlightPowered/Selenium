package com.moonlightpowered.selenium.configuration.combat.knockback;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;

public class ModernKnockbackProperties {

    @Comment("Horizontal multiplier to the base knockback power")
    @Key("horizontal-multiplier")
    private double horizontalMultiplier;

    @Comment("Vertical multiplier to the base knockback power")
    @Key("vertical-multiplier")
    private double verticalMultiplier;

    @Comment("Vertical velocity limit")
    @Key("vertical-limit")
    private double verticalLimit;

    @Comment("Horizontal movement resistance, applied before multipliers")
    @Key("horizontal-friction")
    private double horizontalFriction;

    @Comment("Vertical movement resistance, applied before multipliers")
    @Key("vertical-friction")
    private double verticalFriction;



    @Comment("Extra horizontal multiplier while sprinting")
    @Key("horizontal-multiplier-extra")
    private double horizontalMultiplierExtra;

    @Comment("Extra vertical multiplier while sprinting")
    @Key("vertical-multiplier-extra")
    private double verticalMultiplierExtra;

    @Comment("Vertical velocity limit")
    @Key("vertical-limit-extra")
    private double verticalLimitExtra;

    @Comment("Horizontal movement resistance, applied before multipliers")
    @Key("horizontal-friction-extra")
    private double horizontalFrictionExtra;

    @Comment("Vertical movement resistance, applied before multipliers")
    @Key("vertical-friction-extra")
    private double verticalFrictionExtra;

    private ModernKnockbackProperties() {
    }

    public ModernKnockbackProperties(
        final double horizontalMultiplier,
        final double verticalMultiplier,
        final double verticalLimit,
        final double horizontalFriction,
        final double verticalFriction,

        final double horizontalMultiplierExtra,
        final double verticalMultiplierExtra,
        final double verticalLimitExtra,
        final double horizontalFrictionExtra,
        final double verticalFrictionExtra
    ) {
        this.horizontalMultiplier = horizontalMultiplier;
        this.verticalMultiplier = verticalMultiplier;
        this.verticalLimit = verticalLimit;
        this.horizontalFriction = horizontalFriction;
        this.verticalFriction = verticalFriction;
        this.horizontalMultiplierExtra = horizontalMultiplierExtra;
        this.verticalMultiplierExtra = verticalMultiplierExtra;
        this.verticalLimitExtra = verticalLimitExtra;
        this.horizontalFrictionExtra = horizontalFrictionExtra;
        this.verticalFrictionExtra = verticalFrictionExtra;
    }

    public double getHorizontalMultiplier() {
        return this.horizontalMultiplier;
    }

    public double getVerticalMultiplier() {
        return this.verticalMultiplier;
    }

    public double getVerticalLimit() {
        return this.verticalLimit;
    }

    public double getHorizontalFriction() {
        return this.horizontalFriction;
    }

    public double getVerticalFriction() {
        return this.verticalFriction;
    }

    public double getHorizontalMultiplierExtra() {
        return this.horizontalMultiplierExtra;
    }

    public double getVerticalMultiplierExtra() {
        return this.verticalMultiplierExtra;
    }

    public double getVerticalLimitExtra() {
        return this.verticalLimitExtra;
    }

    public double getHorizontalFrictionExtra() {
        return this.horizontalFrictionExtra;
    }

    public double getVerticalFrictionExtra() {
        return this.verticalFrictionExtra;
    }

}
