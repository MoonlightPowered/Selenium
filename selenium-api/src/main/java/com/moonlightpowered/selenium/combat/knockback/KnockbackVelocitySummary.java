package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record KnockbackVelocitySummary(Vector resultingVelocity, boolean shouldKnockback) {
}
