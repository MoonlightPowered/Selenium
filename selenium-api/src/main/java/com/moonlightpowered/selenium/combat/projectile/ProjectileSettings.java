package com.moonlightpowered.selenium.combat.projectile;

public interface ProjectileSettings {

    float power();
    double gravity();
    float airDrag();
    float waterDrag();
    float horizontalOffset();
    float verticalOffset();
    float uncertainty();

    static ProjectileSettings of(final float power, final double gravity, final float airDrag, final float waterDrag, final float horizontalOffset, final float verticalOffset, final float uncertainty) {
        record Impl(float power, double gravity, float airDrag, float waterDrag, float horizontalOffset, float verticalOffset, float uncertainty) implements ProjectileSettings {
        }
        return new Impl(power, gravity, airDrag, waterDrag, horizontalOffset, verticalOffset, uncertainty);
    }

}
