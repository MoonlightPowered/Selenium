package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackComponents;
import com.moonlightpowered.selenium.combat.knockback.KnockbackSource;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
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
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Resolves knockback attributes from the attacker's combat profile and runs its knockback formula
 * <p>
 * The attacker decides how the victim gets knocked back, the fallback profile is used when there's no attacker
 */
@NullMarked
public final class KnockbackApplier {
    private KnockbackApplier() {
        throw new IllegalStateException();
    }

    /**
     * Knockback profile of the attacker, or of the fallback profile if the attacker isn't a living entity
     *
     * @param attacker attacker
     * @return knockback profile
     */
    public static KnockbackProfile profile(final @Nullable Entity attacker) {
        final CombatProfile profile = attacker instanceof LivingEntity living
            ? living.getBukkitEntity().getCombatProfile()
            : CombatProfileRegistry.fallbackProfile();
        return profile.getKnockback();
    }

    /**
     * Resolves which knockback source a damage source belongs to, based on its direct entity
     *
     * @param source damage source
     * @return knockback source, {@link KnockbackSource#OTHER} when it can't be determined
     */
    public static KnockbackSource source(final DamageSource source) {
        return switch (source.getDirectEntity()) {
            case Player _ -> KnockbackSource.MELEE;
            case FishingHook _ -> KnockbackSource.FISHING_HOOK;
            case Snowball _ -> KnockbackSource.SNOWBALL;
            case ThrownEgg _ -> KnockbackSource.EGG;
            case ThrownEnderpearl _ -> KnockbackSource.ENDERPEARL;
            case Arrow _ -> KnockbackSource.ARROW;
            case SpectralArrow _ -> KnockbackSource.SPECTRAL_ARROW;
            case ThrownTrident _ -> KnockbackSource.TRIDENT;
            case null, default -> KnockbackSource.OTHER;
        };
    }

    /**
     * Knockback settings the attacker uses for the given damage source
     *
     * @param attacker attacker
     * @param source damage source
     * @return knockback settings
     */
    public static KnockbackComponents settings(final @Nullable Entity attacker, final DamageSource source) {
        return KnockbackApplier.profile(attacker).getComponents(KnockbackApplier.source(source));
    }

    /**
     * Base knockback power, applied to every hit
     *
     * @param attacker attacker
     * @param source damage source
     * @return horizontal and vertical power
     */
    public static KnockbackAttributes base(final @Nullable Entity attacker, final DamageSource source) {
        return KnockbackApplier.settings(attacker, source).getBase();
    }

    /**
     * Extra knockback power, the vanilla power scaled by the extra knockback attributes
     *
     * @param attacker attacker
     * @param source damage source
     * @param power vanilla extra knockback power, like the Knockback enchantment level plus the sprint extra knockback
     * @return horizontal and vertical power
     */
    public static KnockbackAttributes extra(final @Nullable Entity attacker, final DamageSource source, final double power) {
        final KnockbackAttributes extra = KnockbackApplier.settings(attacker, source).getExtra();
        return KnockbackAttributes.of(power * extra.getHorizontal(), power * extra.getVertical(), extra.getVerticalLimit(), extra.getHorizontalFriction(), extra.getVerticalFriction());
    }

    /**
     * Calculates the base knockback using the attacker's formula
     *
     * @return resulting velocity of the victim
     */
    public static Vector calculate(
        final LivingEntity victim,
        final @Nullable Entity attacker,
        final double horizontalPower,
        final double verticalPower,
        final double directionX,
        final double directionZ,
        final DamageSource source,
        final float damage,
        final boolean comesFromEffect
    ) {
        final KnockbackProfile knockback = KnockbackApplier.profile(attacker);
        return knockback.getFormula().calculateKnockback(
            victim.getBukkitEntity(),
            attacker == null ? null : attacker.getBukkitEntity(),
            knockback.getComponents(KnockbackApplier.source(source)),
            horizontalPower,
            verticalPower,
            directionX,
            directionZ,
            new CraftDamageSource(source),
            damage,
            comesFromEffect
        );
    }

    /**
     * Applies the extra knockback using the attacker's formula
     */
    public static void applyExtra(
        final Entity victim,
        final LivingEntity attacker,
        final double horizontalPower,
        final double verticalPower,
        final Vec3 oldMovement,
        final DamageSource source,
        final float damage,
        final boolean comesFromEffect
    ) {
        final KnockbackProfile knockback = KnockbackApplier.profile(attacker);
        knockback.getFormula().applyExtraKnockback(
            victim.getBukkitEntity(),
            attacker.getBukkitEntity(),
            knockback.getComponents(KnockbackApplier.source(source)),
            horizontalPower,
            verticalPower,
            CraftVector.toBukkit(oldMovement),
            new CraftDamageSource(source),
            damage,
            comesFromEffect
        );
    }

}
