package com.moonlightpowered.selenite.entity.knockback;

public class VanillaLegacyKnockbackProperties implements KnockbackProperties {

    private final double horizontal;
    private final double vertical;
    private final double verticalLimit;

    private final double horizontalExtra;
    private final double verticalExtra;

    private final double horizontalFriction;
    private final double verticalFriction;

    public VanillaLegacyKnockbackProperties() {
        this(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);
    }

    protected VanillaLegacyKnockbackProperties(final double horizontal, final double vertical, final double verticalLimit, final double horizontalExtra, final double verticalExtra, final double horizontalFriction, final double verticalFriction) {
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
