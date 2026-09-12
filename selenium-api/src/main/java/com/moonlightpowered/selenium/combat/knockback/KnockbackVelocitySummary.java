package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.util.Vector;

public record KnockbackVelocitySummary(Vector originalVelocity, Vector resultingVelocity, boolean shouldKnockback) {
}
