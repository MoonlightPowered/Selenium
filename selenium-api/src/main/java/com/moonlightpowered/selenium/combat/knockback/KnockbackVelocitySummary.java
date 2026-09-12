package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record KnockbackVelocitySummary(Vector originalVelocity, Vector resultingVelocity, boolean shouldKnockback) {
}
