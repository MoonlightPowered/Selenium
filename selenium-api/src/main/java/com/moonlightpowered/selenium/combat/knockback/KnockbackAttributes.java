package com.moonlightpowered.selenium.combat.knockback;

import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Knockback common attributes
 */
@NullMarked
@ApiStatus.Experimental
public interface KnockbackAttributes {

    /**
     * Horizontal knockback strength
     *
     * @return horizontal strength
     */
    double horizontal();

    /**
     * Vertical knockback strength
     *
     * @return vertical strength
     */
    double vertical();

    /**
     * Maximum vertical velocity the victim can reach
     *
     * @return vertical limit
     */
    double verticalLimit();

    /**
     * The victim's current horizontal velocity is divided by this before knockback is added
     *
     * @return horizontal friction
     */
    double horizontalFriction();

    /**
     * The victim's current vertical velocity is divided by this before knockback is added
     *
     * @return vertical friction
     */
    double verticalFriction();

    /**
     * Horizontal knockback added per point of extra knockback power, caused by sprinting or
     * the {@link EnchantmentKeys#KNOCKBACK} enchantment
     *
     * @return extra horizontal strength
     */
    double extraHorizontal();

    /**
     * Vertical knockback added per point of extra knockback power, caused by sprinting or
     * the {@link EnchantmentKeys#KNOCKBACK} enchantment
     *
     * @return extra vertical strength
     */
    double extraVertical();

    /**
     * Creates knockback attributes
     *
     * @param horizontal horizontal strength
     * @param vertical vertical strength
     * @param verticalLimit maximum vertical velocity the victim can reach
     * @param horizontalFriction divisor applied to the victim's horizontal velocity
     * @param verticalFriction divisor applied to the victim's vertical velocity
     * @param extraHorizontal horizontal strength per point of extra knockback power
     * @param extraVertical vertical strength per point of extra knockback power
     * @return attributes
     */
    @Contract(value = "_, _, _, _, _, _, _ -> new", pure = true)
    static KnockbackAttributes of(
        final double horizontal,
        final double vertical,
        final double verticalLimit,
        final double horizontalFriction,
        final double verticalFriction,
        final double extraHorizontal,
        final double extraVertical
    ) {
        record Impl(
            double horizontal,
            double vertical,
            double verticalLimit,
            double horizontalFriction,
            double verticalFriction,
            double extraHorizontal,
            double extraVertical
        ) implements KnockbackAttributes {
        }
        return new Impl(horizontal, vertical, verticalLimit, horizontalFriction, verticalFriction, extraHorizontal, extraVertical);
    }

}
