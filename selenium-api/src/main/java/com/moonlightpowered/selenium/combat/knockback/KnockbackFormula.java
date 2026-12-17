package com.moonlightpowered.selenium.combat.knockback;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * How knockback is calculated.
 * <p>
 * A formula declares the attributes it will work with. Formulas that only
 * need the common values use {@link KnockbackAttributes} directly.
 *
 * @param <A> attributes the formula works with
 */
@NullMarked
@ApiStatus.Experimental
public interface KnockbackFormula<A extends KnockbackAttributes> {

    /**
     * Calculates the base knockback of a hit
     * <p>
     * It's called once for every hit that knocks the victim back.
     * It must not change the entities, return the result instead
     *
     * @param context hit information
     * @param attributes attributes configured for the source of the hit
     * @return result of the knockback, empty to leave the velocity of the victim as it was.
     *         {@link EntityKnockbackEvent} is called in both cases
     */
    Optional<KnockbackResult> calculateBase(BaseKnockbackContext context, A attributes);

    /**
     * Calculates the extra knockback of a hit, caused by sprinting or the knockback enchantment
     * <p>
     * It's called for every successful melee hit, including those with no power.
     * It must not change the entities, return the result instead
     *
     * @param context hit information
     * @param attributes attributes configured for the source of the hit
     * @return result of the knockback, empty to leave the velocity of the victim as it was.
     *         The attacker doesn't slow down or stop sprinting in that case
     */
    Optional<ExtraKnockbackResult> calculateExtra(ExtraKnockbackContext context, A attributes);

}
