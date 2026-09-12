package com.moonlightpowered.selenium.configuration.combat.projectile;

import de.bsommerfeld.jshepherd.annotation.Key;

public class ProjectileProperties {

    @Key("power")
    public float power;

    @Key("gravity")
    public double gravity;

    @Key("air-drag")
    public float airDrag;

    @Key("water-drag")
    public float waterDrag;

    @Key("horizontal-offset")
    public float horizontalOffset;

    @Key("vertical-offset")
    public float verticalOffset;

    @Key("uncertainty")
    public float uncertainty;

    private ProjectileProperties() {
    }

    public ProjectileProperties(
        final float power,
        final double gravity,
        final float airDrag,
        final float waterDrag,
        final float horizontalOffset,
        final float verticalOffset,
        final float uncertainty
    ) {
        this.power = power;
        this.gravity = gravity;
        this.airDrag = airDrag;
        this.waterDrag = waterDrag;
        this.horizontalOffset = horizontalOffset;
        this.verticalOffset = verticalOffset;
        this.uncertainty = uncertainty;
    }

    public float getPower() {
        return this.power;
    }

    public double getGravity() {
        return this.gravity;
    }

    public float getAirDrag() {
        return this.airDrag;
    }

    public float getWaterDrag() {
        return this.waterDrag;
    }

    public float getHorizontalOffset() {
        return this.horizontalOffset;
    }

    public float getVerticalOffset() {
        return this.verticalOffset;
    }

    public float getUncertainty() {
        return this.uncertainty;
    }

}
