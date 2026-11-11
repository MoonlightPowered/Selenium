package com.moonlightpowered.selenium.combat.knockback;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface DetailedKnockbackAttributes extends KnockbackAttributes {

    /**
     * Multiplier applied to the base horizontal power while the victim is on the ground
     *
     * @return ground horizontal multiplier
     */
    double groundHorizontal();

    /**
     * Multiplier applied to the base vertical power while the victim is on the ground
     *
     * @return ground vertical multiplier
     */
    double groundVertical();

    /**
     * Multiplier applied to the extra horizontal power while the attacker is sprinting
     *
     * @return sprint horizontal multiplier
     */
    double sprintHorizontal();

    /**
     * Multiplier applied to the extra vertical power while the attacker is sprinting
     *
     * @return sprint vertical multiplier
     */
    double sprintVertical();

    /**
     * Creates detailed knockback attributes
     *
     * @param horizontal horizontal strength
     * @param vertical vertical strength
     * @param verticalLimit maximum vertical velocity the victim can reach
     * @param horizontalFriction divisor applied to the victim's horizontal velocity
     * @param verticalFriction divisor applied to the victim's vertical velocity
     * @param extraHorizontal horizontal strength per point of extra knockback power
     * @param extraVertical vertical strength per point of extra knockback power
     * @param groundHorizontal base horizontal multiplier while the victim is on the ground
     * @param groundVertical base vertical multiplier while the victim is on the ground
     * @param sprintHorizontal extra horizontal multiplier while the attacker is sprinting
     * @param sprintVertical extra vertical multiplier while the attacker is sprinting
     * @return attributes
     */
    @Contract(value = "_, _, _, _, _, _, _, _, _, _, _ -> new", pure = true)
    static DetailedKnockbackAttributes of(
        final double horizontal,
        final double vertical,
        final double verticalLimit,
        final double horizontalFriction,
        final double verticalFriction,
        final double extraHorizontal,
        final double extraVertical,
        final double groundHorizontal,
        final double groundVertical,
        final double sprintHorizontal,
        final double sprintVertical
    ) {
        record Impl(
            double horizontal,
            double vertical,
            double verticalLimit,
            double horizontalFriction,
            double verticalFriction,
            double extraHorizontal,
            double extraVertical,
            double groundHorizontal,
            double groundVertical,
            double sprintHorizontal,
            double sprintVertical
        ) implements DetailedKnockbackAttributes {
        }
        return new Impl(horizontal, vertical, verticalLimit, horizontalFriction, verticalFriction, extraHorizontal, extraVertical, groundHorizontal, groundVertical, sprintHorizontal, sprintVertical);
    }

}
