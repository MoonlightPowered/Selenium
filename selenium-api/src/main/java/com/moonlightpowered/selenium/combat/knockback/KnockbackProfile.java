package com.moonlightpowered.selenium.combat.knockback;

import org.jspecify.annotations.NullMarked;

/**
 * Knockback formula and components per form of attack
 */
@NullMarked
public interface KnockbackProfile {

    /**
     * Formula used to calculate and apply knockback
     *
     * @return formula
     */
    KnockbackFormula getFormula();

    /**
     * Knockback components of the given source
     *
     * @param source knockback source
     * @return components
     */
    KnockbackComponents getComponents(KnockbackSource source);

}
