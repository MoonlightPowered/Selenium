package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record SeleniumBaseKnockbackContext(
    LivingEntity victim,
    @Nullable LivingEntity attacker,
    KnockbackSource source,
    DamageSource damageSource,
    float damage,
    boolean fromEffect,
    double horizontalPower,
    double verticalPower,
    Vector direction
) implements BaseKnockbackContext {

    @Override
    public Vector direction() {
        return this.direction.clone();
    }

}
