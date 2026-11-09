package com.moonlightpowered.selenium.combat.knockback;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Knockback common attributes
 */
@NullMarked
public interface KnockbackAttributes {

    /**
     * Horizontal knockback strength
     *
     * @return strength
     */
    double getHorizontal();

    /**
     * Vertical knockback strength
     *
     * @return strength
     */
    double getVertical();

    /**
     * Maximum vertical velocity the victim can reach
     *
     * @return vertical limit
     */
    default double getVerticalLimit() {
        return 0.4;
    }

    /**
     * The victim's current horizontal velocity is divided by this before knockback is added
     *
     * @return horizontal friction
     */
    default double getHorizontalFriction() {
        return 2.0;
    }

    /**
     * The victim's current vertical velocity is divided by this before knockback is added
     *
     * @return vertical friction
     */
    default double getVerticalFriction() {
        return 2.0;
    }

    /**
     * Creates knockback attributes using the vanilla vertical limit and frictions
     *
     * @param horizontal horizontal strength
     * @param vertical vertical strength
     * @return attributes
     */
    @Contract(value = "_, _ -> new", pure = true)
    static KnockbackAttributes of(final double horizontal, final double vertical) {
        return KnockbackAttributes.of(horizontal, vertical, 0.4, 2.0, 2.0);
    }

    /**
     * Creates knockback attributes
     *
     * @param horizontal horizontal strength
     * @param vertical vertical strength
     * @param verticalLimit maximum vertical velocity the victim can reach
     * @param horizontalFriction divisor applied to the victim's horizontal velocity
     * @param verticalFriction divisor applied to the victim's vertical velocity
     * @return attributes
     */
    @Contract(value = "_, _, _, _, _ -> new", pure = true)
    static KnockbackAttributes of(final double horizontal, final double vertical, final double verticalLimit, final double horizontalFriction, final double verticalFriction) {
        record Impl(double getHorizontal, double getVertical, double getVerticalLimit, double getHorizontalFriction, double getVerticalFriction) implements KnockbackAttributes {
        }
        return new Impl(horizontal, vertical, verticalLimit, horizontalFriction, verticalFriction);
    }

}
