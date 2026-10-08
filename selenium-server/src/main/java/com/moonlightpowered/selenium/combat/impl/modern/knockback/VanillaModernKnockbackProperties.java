package com.moonlightpowered.selenium.combat.impl.modern.knockback;

public class VanillaModernKnockbackProperties {

    private final double horizontalMultiplier;
    private final double verticalMultiplier;
    private final double verticalLimit;
    private final double horizontalFriction;
    private final double verticalFriction;

    private final double horizontalMultiplierExtra;
    private final double verticalMultiplierExtra;
    private final double verticalLimitExtra;
    private final double horizontalFrictionExtra;
    private final double verticalFrictionExtra;

    public VanillaModernKnockbackProperties() {
        this(1.0, 1.0, 0.4, 2.0, 2.0, 1.0, 1.0, 0.4, 2.0, 2.0);
    }

    protected VanillaModernKnockbackProperties(final double horizontalMultiplier, final double verticalMultiplier, final double verticalLimit, final double horizontalFriction, final double verticalFriction, final double horizontalMultiplierExtra, final double verticalMultiplierExtra, final double verticalLimitExtra, final double horizontalFrictionExtra, final double verticalFrictionExtra) {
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
