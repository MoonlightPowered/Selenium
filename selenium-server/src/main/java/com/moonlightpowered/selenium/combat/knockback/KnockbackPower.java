package com.moonlightpowered.selenium.combat.knockback;

import org.jspecify.annotations.NullMarked;

/**
 * Power of a hit, resolved from the attacker's knockback attributes
 *
 * @param horizontal final horizontal power
 * @param vertical final vertical power
 * @param enchantment raw extra power of the enchantment and the attack knockback attribute
 * @param sprint raw extra power of sprinting
 */
@NullMarked
public record KnockbackPower(double horizontal, double vertical, double enchantment, double sprint) {

    public KnockbackPower(final double horizontal, final double vertical) {
        this(horizontal, vertical, 0.0, 0.0);
    }

    /**
     * Whether any part of the power is above 0
     *
     * @return if there's power
     */
    public boolean isPresent() {
        return this.horizontal > 0.0 || this.vertical > 0.0 || this.enchantment > 0.0 || this.sprint > 0.0;
    }

}
