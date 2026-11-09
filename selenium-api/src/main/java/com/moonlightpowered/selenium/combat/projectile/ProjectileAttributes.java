package com.moonlightpowered.selenium.combat.projectile;

import org.jspecify.annotations.NullMarked;

/**
 * Attributes that determine how a projectile is shot, and what physics will it have
 */
@NullMarked
public interface ProjectileAttributes {

    float power();
    double gravity();
    float airDrag();
    float waterDrag();
    float horizontalOffset();
    float verticalOffset();
    float uncertainty();

    static ProjectileAttributes of(final float power, final double gravity, final float airDrag, final float waterDrag, final float horizontalOffset, final float verticalOffset, final float uncertainty) {
        record Impl(float power, double gravity, float airDrag, float waterDrag, float horizontalOffset, float verticalOffset, float uncertainty) implements ProjectileAttributes {
        }
        return new Impl(power, gravity, airDrag, waterDrag, horizontalOffset, verticalOffset, uncertainty);
    }

}
