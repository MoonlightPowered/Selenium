package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Context gathered when inflicting knockback to a living entity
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
     * Entity responsible for the hit, if any
     * <p>
     * For projectiles this is the shooter, the projectile itself is
     * the direct entity of the {@link #damageSource()}
     *
     * @return attacker
     */
    @Nullable LivingEntity attacker();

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
     * Final horizontal power of the hit, attributes already applied
     *
     * @return horizontal power
     */
    double horizontalPower();

    /**
     * Final vertical power of the hit, attributes already applied
     *
     * @return vertical power
     */
    double verticalPower();

}
