package com.moonlightpowered.selenite.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import com.moonlightpowered.selenite.entity.knockback.KnockbackVelocitySummary;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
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
public abstract class KnockbackProfile<T> {

    /**
     * Knockback when attacking melee: with the player hands or holding an item
     *
     * @return Knockback properties
     */
    protected abstract T getMelee();

    /**
     * Knockback hitting another player with a {@link FishHook}
     *
     * @return Knockback properties
     */
    protected abstract T getFishingHook();

    /**
     * Knockback hitting another player with a {@link Snowball}
     *
     * @return Knockback properties
     */
    protected abstract T getSnowball();

    /**
     * Knockback hitting another player with an {@link Egg}
     *
     * @return Knockback properties
     */
    protected abstract T getEgg();

    /**
     * Knockback hitting another player with an {@link EnderPearl}
     *
     * @return Knockback properties
     */
    protected abstract T getEnderpearl();

    /**
     * Knockback hitting another player with an {@link Arrow}
     *
     * @return Knockback properties
     */
    protected abstract T getArrow();

    /**
     * Knockback hitting another player with a {@link SpectralArrow}
     *
     * @return Knockback properties
     */
    protected abstract T getSpectralArrow();

    /**
     * Knockback hitting another player with a {@link Trident}
     *
     * @return Knockback properties
     */
    protected abstract T getTrident();

    /**
     * Knockback hitting another player with via an unknown source
     *
     * @return Knockback properties
     */
    protected abstract T getFallback();

    public abstract KnockbackVelocitySummary handleKnockback(final LivingEntity victim, double power, final double xd, final double zd, final DamageSource source0, final float damage, final boolean comesFromEffect, final @Nullable Entity attacker, final EntityKnockbackEvent.Cause eventCause);

    public abstract void handleExtraKnockback(final LivingEntity attacker, final Entity victim, final float knockbackAmount, final Vector oldMovement, final DamageSource damageSource, final float damage, final boolean comesFromEffect);

    /**
     * Gets the appropriate knockback property depending on the direct source of damage
     *
     * @return Knockback properties
     */
    protected final T getPropertiesFromDamageSource(final DamageSource source) {
        return switch (source.getDirectEntity()) {
            case Player _ -> this.getMelee();
            case FishHook _ -> this.getFishingHook();
            case Snowball _ -> this.getSnowball();
            case Egg _ -> this.getEgg();
            case EnderPearl _ -> this.getEnderpearl();
            case Arrow _ -> this.getArrow();
            case SpectralArrow _ -> this.getSpectralArrow();
            case Trident _ -> this.getTrident();
            case null, default -> this.getFallback();
        };
    }

}
