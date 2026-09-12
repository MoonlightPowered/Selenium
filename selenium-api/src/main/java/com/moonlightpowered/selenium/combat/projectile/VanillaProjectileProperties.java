package com.moonlightpowered.selenium.combat.projectile;

public class VanillaProjectileProperties {

    private final float power;
    private final double gravity;
    private final float airDrag;
    private final float waterDrag;
    private final float horizontalOffset;
    private final float verticalOffset;
    private final float uncertainty;

    public VanillaProjectileProperties(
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
        return uncertainty;
    }

}
