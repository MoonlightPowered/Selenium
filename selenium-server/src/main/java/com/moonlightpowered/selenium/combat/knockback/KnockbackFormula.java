package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface KnockbackFormula<P> {

    /**
     * Calculates the base knockback, applied to every hit
     *
     * @return resulting velocity of the victim
     */
    Vector calculate(LivingEntity victim, @Nullable Entity attacker, P properties, double power, double directionX, double directionZ, DamageSource source, float damage, boolean comesFromEffect);

    /**
     * Applies the extra knockback, caused by landing a hit while sprinting
     */
    void applyExtra(Entity victim, LivingEntity attacker, P properties, float power, Vector oldMovement, DamageSource source, float damage, boolean comesFromEffect);

}
