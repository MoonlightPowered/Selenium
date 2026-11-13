package com.moonlightpowered.selenium.combat.knockback;

import org.jspecify.annotations.NullMarked;

/**
 * Horizontal and vertical power of a hit, resolved from the attacker's knockback attributes
 *
 * @param horizontal horizontal power
 * @param vertical vertical power
 */
@NullMarked
public record KnockbackPower(double horizontal, double vertical) {
}
