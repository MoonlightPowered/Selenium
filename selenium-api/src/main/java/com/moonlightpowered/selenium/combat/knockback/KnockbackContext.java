package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Context gathered when inflicting knockback to an entity
 */
@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface KnockbackContext {

    /**
     * Entity that will be knocked back
     *
     * @return victim
     */
    LivingEntity victim();

    /**
     * Entity that caused the knockback, if any
     *
     * @return attacker
     */
    @Nullable Entity attacker();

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
     * Horizontal power of the hit
     *
     * @return horizontal power
     */
    double horizontalPower();

    /**
     * Vertical power of the hit
     *
     * @return vertical power
     */
    double verticalPower();

    /**
     * Horizontal vector the knockback points away from
     * <p>
     * This vector is not normalized and has no vertical component
     *
     * @return direction
     */
    Vector direction();

}
