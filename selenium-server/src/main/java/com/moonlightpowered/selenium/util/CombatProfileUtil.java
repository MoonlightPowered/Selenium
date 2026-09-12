package com.moonlightpowered.selenium.util;

import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackVelocitySummary;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.util.CraftVector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class CombatProfileUtil {
    private CombatProfileUtil() {
        throw new IllegalStateException();
    }

    public static <T> KnockbackVelocitySummary handleKnockbackProfile(
        final LivingEntity victim,
        final @Nullable Entity attacker,
        final KnockbackProfile<T> knockback,
        final double power,
        final double xd,
        final double zd,
        final DamageSource source,
        final float damage,
        final boolean comesFromEffect
        ) {
        final T properties = CombatProfileUtil.getPropertiesFromSource(knockback, source);
        return knockback.handleKnockback(
            victim.getBukkitLivingEntity(),
            attacker == null ? null : attacker.getBukkitEntity(),
            properties,
            power,
            xd,
            zd,
            new org.bukkit.craftbukkit.damage.CraftDamageSource(source),
            damage,
            comesFromEffect
        );
    }

    public static <T> void handleKnockbackExtraProfile(
        final Entity victim,
        final LivingEntity attacker,
        final KnockbackProfile<T> knockback,
        final float knockbackAmount,
        final Vec3 oldMovement,
        final DamageSource source,
        final float damage,
        final boolean comesFromEffect
        ) {
        final T properties = CombatProfileUtil.getPropertiesFromSource(knockback, source);
        knockback.handleExtraKnockback(
            victim.getBukkitEntity(),
            attacker.getBukkitLivingEntity(),
            properties,
            knockbackAmount,
            CraftVector.toBukkit(oldMovement),
            new org.bukkit.craftbukkit.damage.CraftDamageSource(source),
            damage,
            comesFromEffect
        );
    }

    private static <T> T getPropertiesFromSource(final KnockbackProfile<T> knockback, final DamageSource source) {
        return switch (source.getDirectEntity()) {
            case Player _ -> knockback.getMelee();
            case FishingHook _ -> knockback.getFishingHook();
            case Snowball _ -> knockback.getSnowball();
            case ThrownEgg _ -> knockback.getEgg();
            case ThrownEnderpearl _ -> knockback.getEnderpearl();
            case Arrow _ -> knockback.getArrow();
            case SpectralArrow _ -> knockback.getSpectralArrow();
            case ThrownTrident _ -> knockback.getTrident();
            case null, default -> knockback.getFallback();
        };
    }

}
