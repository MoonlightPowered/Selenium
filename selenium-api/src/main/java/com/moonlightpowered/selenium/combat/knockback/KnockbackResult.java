package com.moonlightpowered.selenium.combat.knockback;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Result of a knockback formula
 * <p>
 * A velocity is the complete resulting velocity of the victim, not something added to it.
 * Unchanged leaves the velocity of the victim as it was, the base knockback still calls
 * {@link EntityKnockbackEvent} in that case
 */
@NullMarked
@ApiStatus.Experimental
public sealed interface KnockbackResult {

    /**
     * Leaves the velocity of the victim as it was
     *
     * @return unchanged result
     */
    @Contract(pure = true)
    static KnockbackResult unchanged() {
        return new Unchanged();
    }

    /**
     * Sets the velocity of the victim
     *
     * @param velocity complete resulting velocity of the victim
     * @return velocity result
     */
    @Contract(pure = true)
    static KnockbackResult velocity(final Vector velocity) {
        return new Velocity(velocity);
    }

    /**
     * Leaves the velocity of the victim as it was
     */
    record Unchanged() implements KnockbackResult {
    }

    /**
     * Sets the velocity of the victim
     *
     * @param velocity complete resulting velocity of the victim
     */
    record Velocity(Vector velocity) implements KnockbackResult {

        /**
         * Creates a velocity result, the vector is copied
         *
         * @param velocity complete resulting velocity of the victim
         */
        public Velocity {
            velocity = velocity.clone();
        }

        /**
         * Complete resulting velocity of the victim
         *
         * @return copy of the velocity
         */
        @Override
        public Vector velocity() {
            return this.velocity.clone();
        }

    }

}
