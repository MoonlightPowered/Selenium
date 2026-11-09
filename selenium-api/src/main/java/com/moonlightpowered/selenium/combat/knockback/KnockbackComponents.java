package com.moonlightpowered.selenium.combat.knockback;

import org.jspecify.annotations.NullMarked;

/**
 * Knockback settings per {@link KnockbackSource}
 */
@NullMarked
public interface KnockbackComponents {

    /**
     * Knockback applied to every hit
     *
     * @return base knockback attributes
     */
    KnockbackAttributes getBase();

    /**
     * Knockback applied on top of the base knockback when sprinting or using the Knockback enchantment
     *
     * @return extra knockback attributes
     */
    KnockbackAttributes getExtra();

}
