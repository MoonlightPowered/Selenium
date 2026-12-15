package com.moonlightpowered.selenium.combat.knockback;

import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Context gathered when inflicting knockback to an entity while sprinting
 * or using a tool with the {@link EnchantmentKeys#KNOCKBACK} enchantment
 */
@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ExtraKnockbackContext {

    /**
     * Entity that will be knocked back
     *
     * @return victim
     */
    Entity victim();

    /**
     * Entity that inflicts the knockback
     *
     * @return attacker
     */
    LivingEntity attacker();

    /**
     * Source that caused the knockback
     *
     * @return source
     */
    KnockbackSource source();

    /**
     * Damage source of the hit
     *
     * @return damage source
     */
    DamageSource damageSource();

    /**
     * Damage dealt by the hit
     *
     * @return damage
     */
    float damage();

    /**
     * Whether the knockback was caused by an effect rather than a direct hit
     *
     * @return if it comes from an effect
     */
    boolean fromEffect();

    /**
     * Extra horizontal power
     *
     * @return horizontal power
     */
    double horizontalPower();

    /**
     * Extra vertical power
     *
     * @return vertical power
     */
    double verticalPower();

    /**
     * Velocity of the victim before the hit landed
     *
     * @return previous velocity
     */
    Vector previousVelocity();

}
