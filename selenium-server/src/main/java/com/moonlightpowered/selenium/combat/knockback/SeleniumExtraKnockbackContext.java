package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record SeleniumExtraKnockbackContext(
    LivingEntity victim,
    LivingEntity attacker,
    KnockbackSource source,
    DamageSource damageSource,
    float damage,
    boolean fromEffect,
    double horizontalPower,
    double verticalPower,
    double enchantmentPower,
    double sprintPower,
    Vector previousVelocity,
    int previousInvulnerabilityTicks
) implements ExtraKnockbackContext {

    @Override
    public Vector previousVelocity() {
        return this.previousVelocity.clone();
    }

}
