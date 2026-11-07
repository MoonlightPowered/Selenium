package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class KnockbackApplier {
    private KnockbackApplier() {
        throw new IllegalStateException();
    }

    public static <T> Vector calculate(
        final LivingEntity victim,
        final @Nullable Entity attacker,
        final KnockbackProfile<T> knockback,
        final double power,
        final double directionX,
        final double directionZ,
        final DamageSource source,
        final float damage,
        final boolean comesFromEffect
    ) {
        return knockback.calculateKnockback(
            victim.getBukkitEntity(),
            attacker == null ? null : attacker.getBukkitEntity(),
            KnockbackApplier.properties(knockback, KnockbackSource.of(source)),
            power,
            directionX,
            directionZ,
            new CraftDamageSource(source),
            damage,
            comesFromEffect
        );
    }

    public static <T> void applyExtra(
        final Entity victim,
        final LivingEntity attacker,
        final KnockbackProfile<T> knockback,
        final float power,
        final Vec3 oldMovement,
        final DamageSource source,
        final float damage,
        final boolean comesFromEffect
    ) {
        knockback.applyExtraKnockback(
            victim.getBukkitEntity(),
            attacker.getBukkitEntity(),
            KnockbackApplier.properties(knockback, KnockbackSource.of(source)),
            power,
            CraftVector.toBukkit(oldMovement),
            new CraftDamageSource(source),
            damage,
            comesFromEffect
        );
    }

    public static <T> T properties(final KnockbackProfile<T> knockback, final KnockbackSource source) {
        return switch (source) {
            case MELEE -> knockback.getMelee();
            case FISHING_HOOK -> knockback.getFishingHook();
            case SNOWBALL -> knockback.getSnowball();
            case EGG -> knockback.getEgg();
            case ENDERPEARL -> knockback.getEnderpearl();
            case ARROW -> knockback.getArrow();
            case SPECTRAL_ARROW -> knockback.getSpectralArrow();
            case TRIDENT -> knockback.getTrident();
            case OTHER -> knockback.getOther();
        };
    }

}
