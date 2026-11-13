package com.moonlightpowered.selenium.combat.knockback;

import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * How inflicting knockback behaves on the attacker and the victim
 *
 * @param <A> attributes the formula works with
 */
@NullMarked
public interface KnockbackProfile<A extends KnockbackAttributes> {

    /**
     * Formula used to calculate and apply knockback
     *
     * @return formula
     */
    KnockbackFormula<A> formula();

    /**
     * Attributes used for the given source
     *
     * @param source knockback source
     * @return attributes
     */
    A attributes(KnockbackSource source);

    /**
     * Should the attacker stop sprinting after landing a hit
     *
     * @return boolean
     */
    boolean resetsSprint();

    /**
     * Multiplier applied to the attacker's horizontal velocity after landing a hit while sprinting
     *
     * @return multiplier
     */
    double attackerSlowdown();

    /**
     * Extra knockback power added when landing a hit while sprinting
     * <p>
     * It's added on top of the extra knockback power of the Knockback enchantment
     *
     * @return extra knockback power
     */
    double sprintExtraPower();

    /**
     * Divisor applied to the extra knockback power of the {@link EnchantmentKeys#KNOCKBACK} enchantment
     *
     * @return friction
     */
    double enchantmentFriction();

    /**
     * Calculates the knockback of a hit with this profile's formula and attributes
     *
     * @param context hit information
     * @return resulting velocity of the victim
     */
    default Vector calculate(final KnockbackContext context) {
        return this.formula().calculate(context, this.attributes(context.source()));
    }

    /**
     * Applies the extra knockback of a hit with this profile's formula and attributes
     *
     * @param context hit information
     */
    default void applyExtra(final ExtraKnockbackContext context) {
        this.formula().applyExtra(context, this.attributes(context.source()));
    }

    /**
     * Builds a knockback profile around a formula, every source starts with the same attributes
     *
     * @param <A> attributes the formula works with
     */
    @ApiStatus.NonExtendable
    interface Builder<A extends KnockbackAttributes> {

        /**
         * Attributes used by every source that has no attributes of its own
         *
         * @param attributes attributes
         * @return this builder
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder<A> attributes(A attributes);

        /**
         * Attributes used by a single source
         *
         * @param source source
         * @param attributes attributes
         * @return this builder
         */
        @Contract(value = "_, _ -> this", mutates = "this")
        Builder<A> attributes(KnockbackSource source, A attributes);

        /**
         * @see KnockbackProfile#resetsSprint()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder<A> resetsSprint(boolean value);

        /**
         * @see KnockbackProfile#attackerSlowdown()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder<A> attackerSlowdown(double value);

        /**
         * @see KnockbackProfile#sprintExtraPower()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder<A> sprintExtraPower(double value);

        /**
         * @see KnockbackProfile#enchantmentFriction()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder<A> enchantmentFriction(double value);

    }

}
