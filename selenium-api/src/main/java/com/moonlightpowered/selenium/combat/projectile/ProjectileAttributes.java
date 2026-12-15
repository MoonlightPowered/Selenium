package com.moonlightpowered.selenium.combat.projectile;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Attributes for a projectile launch and physics
 */
@NullMarked
@ApiStatus.Experimental
public interface ProjectileAttributes {

    /**
     * Launch speed, bows multiply it by how far the bow was drawn
     *
     * @return launch speed
     */
    float launchSpeed();

    /**
     * Downward velocity
     *
     * @return gravity
     */
    double gravity();

    /**
     * Velocity multiplier applied while in the air
     *
     * @return air inertia
     */
    float airInertia();

    /**
     * Velocity multiplier applied while in water
     *
     * @return water inertia
     */
    float waterInertia();

    /**
     * Horizontal offset applied when launching
     *
     * @return horizontal offset
     */
    float horizontalOffset();

    /**
     * Vertical offset applied when launching
     *
     * @return vertical offset
     */
    float verticalOffset();

    /**
     * Random spread applied when launching, {@code 0.0F} is perfectly accurate
     *
     * @return uncertainty
     */
    float uncertainty();

    /**
     * Creates projectile attributes
     *
     * @param launchSpeed launch speed
     * @param gravity gravity
     * @param airInertia velocity multiplier while in the air
     * @param waterInertia velocity multiplier while in water
     * @param horizontalOffset horizontal launch offset
     * @param verticalOffset vertical launch offset
     * @param uncertainty randomness
     *
     * @return attributes
     */
    @Contract(value = "_, _, _, _, _, _, _ -> new", pure = true)
    static ProjectileAttributes of(
        final float launchSpeed,
        final double gravity,
        final float airInertia,
        final float waterInertia,
        final float horizontalOffset,
        final float verticalOffset,
        final float uncertainty
    ) {
        record Impl(
            float launchSpeed,
            double gravity,
            float airInertia,
            float waterInertia,
            float horizontalOffset,
            float verticalOffset,
            float uncertainty
        ) implements ProjectileAttributes {
        }
        return new Impl(launchSpeed, gravity, airInertia, waterInertia, horizontalOffset, verticalOffset, uncertainty);
    }

}
