package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record SeleniumKnockbackContext(
    LivingEntity victim,
    @Nullable Entity attacker,
    KnockbackSource source,
    DamageSource damageSource,
    float damage,
    boolean fromEffect,
    double horizontalPower,
    double verticalPower,
    Vector direction
) implements KnockbackContext {
}
