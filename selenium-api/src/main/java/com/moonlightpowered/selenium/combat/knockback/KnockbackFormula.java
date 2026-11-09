package com.moonlightpowered.selenium.combat.knockback;

import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * How knockback is calculated and applied
 */
@NullMarked
public interface KnockbackFormula {

    /**
     * Calculates the base knockback, applied to every hit
     *
     * @param victim entity that will be knocked back
     * @param attacker entity that caused the knockback
     * @param settings knockback settings of the source
     * @param horizontalPower horizontal power
     * @param verticalPower vertical power
     * @param directionX x component of the knockback direction
     * @param directionZ z component of the knockback direction
     * @param source damage source
     * @param damage damage
     * @param comesFromEffect if the knockback was caused by an effect
     * @return the resulting velocity of the victim
     */
    Vector calculateKnockback(LivingEntity victim, @Nullable Entity attacker, KnockbackComponents settings, double horizontalPower, double verticalPower, double directionX, double directionZ, DamageSource source, float damage, boolean comesFromEffect);

    /**
     * Applies the extra knockback, caused by sprinting or the {@link EnchantmentKeys#KNOCKBACK} enchantment
     *
     * @param victim entity that will be knocked back
     * @param attacker entity that caused the knockback
     * @param settings knockback settings of the source
     * @param horizontalPower extra horizontal power
     * @param verticalPower extra vertical power
     * @param oldMovement velocity before knockback
     * @param source damage source
     * @param damage damage
     * @param comesFromEffect if the knockback was caused by an effect
     */
    void applyExtraKnockback(Entity victim, LivingEntity attacker, KnockbackComponents settings, double horizontalPower, double verticalPower, Vector oldMovement, DamageSource source, float damage, boolean comesFromEffect);

}
