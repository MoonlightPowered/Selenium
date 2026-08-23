package me.biquaternions.nitrogen.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import me.biquaternions.nitrogen.entity.knockback.KnockbackProperties;
import me.biquaternions.nitrogen.entity.knockback.KnockbackVelocitySummary;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.Trident;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public abstract class KnockbackProfile {

    // Melee
    protected abstract KnockbackProperties getMelee();

    // Projectiles according to ThrowableItemProjectile (except potions)
    protected abstract KnockbackProperties getFishingHook();
    protected abstract KnockbackProperties getSnowball();
    protected abstract KnockbackProperties getEgg();
    protected abstract KnockbackProperties getEnderpearl();

    // Projectiles according to AbstractArrow
    protected abstract KnockbackProperties getArrow();
    protected abstract KnockbackProperties getSpectralArrow();
    protected abstract KnockbackProperties getTrident();

    // Fallback
    protected abstract KnockbackProperties getFallback();

    public abstract KnockbackVelocitySummary handleKnockback(final org.bukkit.entity.LivingEntity self, double power, final double xd, final double zd, final org.bukkit.damage.DamageSource source0, final float damage, final boolean comesFromEffect, final org.bukkit.entity.@Nullable Entity attacker0, final EntityKnockbackEvent.Cause eventCause);
    public abstract void handleExtraKnockback(final org.bukkit.entity.LivingEntity self, final org.bukkit.entity.Entity entity0, final float knockbackAmount, final Vector oldMovement, final org.bukkit.damage.DamageSource damageSource0, final float damage, final boolean comesFromEffect);

    protected final KnockbackProperties getPropertiesFromDamageSource(final DamageSource source) {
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
