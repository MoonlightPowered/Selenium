package com.moonlightpowered.selenium.entity;

import com.moonlightpowered.selenium.entity.knockback.KnockbackVelocitySummary;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.Trident;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Knockback behavior and properties per form of attack
 *
 * @param <T> Object containing knockback properties
 */
@NullMarked
public interface KnockbackProfile<T> {

    /**
     * Knockback when attacking melee: with the player hands or holding an item
     *
     * @return Knockback properties
     */
    T getMelee();

    /**
     * Knockback hitting another player with a {@link FishHook}
     *
     * @return Knockback properties
     */
    T getFishingHook();

    /**
     * Knockback hitting another player with a {@link Snowball}
     *
     * @return Knockback properties
     */
    T getSnowball();

    /**
     * Knockback hitting another player with an {@link Egg}
     *
     * @return Knockback properties
     */
    T getEgg();

    /**
     * Knockback hitting another player with an {@link EnderPearl}
     *
     * @return Knockback properties
     */
    T getEnderpearl();

    /**
     * Knockback hitting another player with an {@link Arrow}
     *
     * @return Knockback properties
     */
    T getArrow();

    /**
     * Knockback hitting another player with a {@link SpectralArrow}
     *
     * @return Knockback properties
     */
    T getSpectralArrow();

    /**
     * Knockback hitting another player with a {@link Trident}
     *
     * @return Knockback properties
     */
    T getTrident();

    /**
     * Knockback hitting another player with via an unknown source
     *
     * @return Knockback properties
     */
    T getFallback();

    /**
     * How the knockback will be handled.
     *
     * @param victim entity that will be knocked back
     * @param attacker entity that caused the knockback
     * @param properties knockback properties to apply
     * @param power knockback power
     * @param xd x angle
     * @param zd z angle
     * @param source damage source
     * @param damage damage
     * @param comesFromEffect if the knockback was caused by an effect
     * @return A summary of the changes in velocity caused by the knockback
     */
    KnockbackVelocitySummary handleKnockback(final LivingEntity victim, final @Nullable Entity attacker, final T properties, double power, final double xd, final double zd, final DamageSource source, final float damage, final boolean comesFromEffect);

    /**
     * How the extra knockback or sprint knockback will be handled
     *
     * @param victim entity that will be knocked back
     * @param attacker entity that caused the knockback
     * @param properties knockback properties to apply
     * @param knockbackAmount how much it will be knocked back
     * @param oldMovement velocity before knockback
     * @param source damage source
     * @param damage damage
     * @param comesFromEffect if the knockback was caused by an effect
     */
    void handleExtraKnockback(final Entity victim, final LivingEntity attacker, final T properties, final float knockbackAmount, final Vector oldMovement, final DamageSource source, final float damage, final boolean comesFromEffect);

}
