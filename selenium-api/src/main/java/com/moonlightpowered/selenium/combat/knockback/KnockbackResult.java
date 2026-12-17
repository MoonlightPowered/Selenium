package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Result of a knockback formula
 */
@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface KnockbackResult {

    /**
     * Complete resulting velocity of the victim
     *
     * @return the velocity
     */
    Vector velocity();

    /**
     * Creates a result
     *
     * @param velocity complete resulting velocity of the victim
     * @return result
     */
    @Contract(value = "_ -> new", pure = true)
    static KnockbackResult of(final Vector velocity) {
        record Impl(Vector velocity) implements KnockbackResult {

            Impl {
                velocity = velocity.clone();
            }

            @Override
            public Vector velocity() {
                return this.velocity.clone();
            }

        }
        return new Impl(velocity);
    }

}
