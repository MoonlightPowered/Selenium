package com.moonlightpowered.selenium.combat.knockback;

import java.util.Optional;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

/**
 * Result of the extra knockback of a hit
 */
@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ExtraKnockbackResult extends KnockbackResult {

    /**
     * Velocity the victim has on the server after the knockback is sent to its client,
     * the next knockback starts from it
     * <p>
     * It's only used when the hit of a player sends the knockback right away, which requires a player victim
     * that took the full damage. It's ignored if {@link PlayerVelocityEvent} is cancelled
     *
     * @return copy of the velocity after the sync
     */
    Optional<Vector> velocityAfterSync();

    /**
     * Creates a copy of this result with another velocity after the sync
     *
     * @param velocityAfterSync velocity the victim has on the server after the knockback is sent
     * @return new result
     * @see #velocityAfterSync()
     */
    @Contract(value = "_ -> new", pure = true)
    ExtraKnockbackResult withVelocityAfterSync(Vector velocityAfterSync);

    /**
     * Creates a result that goes back to the velocity before the hit after the sync
     *
     * @param velocity complete resulting velocity of the victim
     * @return result
     */
    @Contract(value = "_ -> new", pure = true)
    static ExtraKnockbackResult of(final Vector velocity) {
        record Impl(Vector velocity, Optional<Vector> velocityAfterSync) implements ExtraKnockbackResult {

            Impl {
                velocity = velocity.clone();
                velocityAfterSync = velocityAfterSync.map(Vector::clone);
            }

            @Override
            public Vector velocity() {
                return this.velocity.clone();
            }

            @Override
            public Optional<Vector> velocityAfterSync() {
                return this.velocityAfterSync.map(Vector::clone);
            }

            @Override
            public ExtraKnockbackResult withVelocityAfterSync(final Vector velocityAfterSync) {
                return new Impl(this.velocity, Optional.of(velocityAfterSync));
            }

        }
        return new Impl(velocity, Optional.empty());
    }

}
