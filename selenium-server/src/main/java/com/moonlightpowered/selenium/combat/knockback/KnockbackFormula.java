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
     * Base knockback, applied to every hit
     *
     * @return resulting velocity of the victim
     */
    Vector apply(LivingEntity victim, @Nullable Entity attacker, P properties, double power, double xd, double zd, DamageSource source, float damage, boolean comesFromEffect);

    /**
     * Extra knockback, applied when sprinting
     */
    void applyExtra(Entity victim, LivingEntity attacker, P properties, float knockbackAmount, Vector oldMovement, DamageSource source, float damage, boolean comesFromEffect);

}
