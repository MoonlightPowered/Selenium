package com.moonlightpowered.selenium.combat.knockback;

import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;

/**
 * How knockback is calculated and applied.
 * <p>
 * A formula declares the attributes it works with through its type parameter. Formulas that only
 * need the common values use {@link KnockbackAttributes} directly, formulas with more settings
 * extend that interface and receive their own type, no casts involved:
 * <pre>{@code
 * public interface DetailedKnockbackAttributes extends KnockbackAttributes {
 *     double groundHorizontal();
 * }
 *
 * public final class DetailedKnockbackFormula implements KnockbackFormula<DetailedKnockbackAttributes> {
 *     @Override
 *     public Vector calculate(KnockbackContext context, DetailedKnockbackAttributes attributes) {
 *         // ...
 *     }
 * }
 * }</pre>
 *
 * @param <A> attributes the formula works with
 */
@NullMarked
public interface KnockbackFormula<A extends KnockbackAttributes> {

    /**
     * Calculates the velocity the victim will have after being knocked back by a hit
     *
     * @param context hit information
     * @param attributes attributes configured for the source of the hit
     * @return resulting velocity of the victim
     */
    Vector calculate(KnockbackContext context, A attributes);

    /**
     * Applies the extra knockback caused by sprinting or the {@link EnchantmentKeys#KNOCKBACK} enchantment
     *
     * @param context hit information
     * @param attributes attributes configured for the source of the hit
     */
    void applyExtra(ExtraKnockbackContext context, A attributes);

}
