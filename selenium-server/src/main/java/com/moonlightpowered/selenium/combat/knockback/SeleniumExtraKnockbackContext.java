package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record SeleniumExtraKnockbackContext(
    Entity victim,
    LivingEntity attacker,
    KnockbackSource source,
    DamageSource damageSource,
    float damage,
    boolean fromEffect,
    double horizontalPower,
    double verticalPower,
    Vector previousVelocity
) implements ExtraKnockbackContext {
}
