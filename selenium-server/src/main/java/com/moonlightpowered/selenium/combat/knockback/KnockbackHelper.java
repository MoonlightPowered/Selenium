package com.moonlightpowered.selenium.combat.knockback;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import java.util.Optional;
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
public final class KnockbackHelper {
    private KnockbackHelper() {
        throw new IllegalStateException();
    }

    /**
     * Knockback profile of the attacker, or of the fallback profile if the attacker isn't a living entity
     *
     * @param attacker attacker
     * @return knockback profile
     */
    public static KnockbackProfile<?> profile(final @Nullable Entity attacker) {
        final CombatProfile profile = attacker instanceof final LivingEntity living
            ? living.getBukkitEntity().getCombatProfile()
            : CombatProfileLifecycle.fallbackProfile();
        return profile.knockback();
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
     * Knockback attributes the attacker uses for the given damage source
     *
     * @param attacker attacker
     * @param source damage source
     * @return knockback attributes
     */
    public static KnockbackAttributes attributes(final @Nullable Entity attacker, final DamageSource source) {
        return KnockbackHelper.profile(attacker).attributes(KnockbackHelper.source(source));
    }

    /**
     * Base knockback power, applied to every hit
     *
     * @param attacker attacker
     * @param source damage source
     * @return horizontal and vertical power
     */
    public static KnockbackPower base(final @Nullable Entity attacker, final DamageSource source) {
        final KnockbackAttributes attributes = KnockbackHelper.attributes(attacker, source);
        return new KnockbackPower(attributes.horizontal(), attributes.vertical());
    }

    /**
     * Extra knockback power, the vanilla power scaled by the extra knockback attributes
     *
     * @param attacker attacker
     * @param source damage source
     * @param power vanilla extra knockback power, like the Knockback enchantment level plus the sprint extra knockback
     * @return horizontal and vertical power
     */
    public static KnockbackPower extra(final @Nullable Entity attacker, final DamageSource source, final double power) {
        final KnockbackAttributes attributes = KnockbackHelper.attributes(attacker, source);
        return new KnockbackPower(power * attributes.extraHorizontal(), power * attributes.extraVertical());
    }

    /**
     * Extra knockback power of a melee hit, keeping the raw enchantment and sprint parts
     *
     * @param attacker attacker
     * @param source damage source
     * @param enchantment vanilla knockback power, the Knockback enchantment level plus the attack knockback attribute
     * @param sprint sprint extra knockback power, 0 if it's not a sprint hit
     * @return horizontal, vertical, enchantment and sprint power
     */
    public static KnockbackPower extra(final @Nullable Entity attacker, final DamageSource source, final float enchantment, final float sprint) {
        final KnockbackPower total = KnockbackHelper.extra(attacker, source, enchantment + sprint);
        return new KnockbackPower(total.horizontal(), total.vertical(), enchantment, sprint);
    }

    /**
     * Calculates the base knockback using the formula of the entity responsible for the damage
     *
     * @return resulting velocity of the victim
     */
    public static Vec3 calculateBase(
        final LivingEntity victim,
        final double horizontalPower,
        final double verticalPower,
        final double directionX,
        final double directionZ,
        final DamageSource source,
        final float damage,
        final boolean fromEffect
    ) {
        final Entity attacker = source.getEntity();
        final Optional<KnockbackResult> result = KnockbackHelper.profile(attacker).calculateBase(new SeleniumBaseKnockbackContext(
            victim.getBukkitEntity(),
            attacker instanceof final LivingEntity living ? living.getBukkitEntity() : null,
            KnockbackHelper.source(source),
            new CraftDamageSource(source),
            damage,
            fromEffect,
            horizontalPower,
            verticalPower,
            new Vector(directionX, 0.0, directionZ)
        ));
        return result.map(KnockbackResult::velocity)
            .map(CraftVector::toVec3)
            .orElseGet(victim::getDeltaMovement);
    }

    /**
     * Calculates the extra knockback using the attacker's formula and applies it to the victim
     *
     * @return result of the formula
     */
    public static Optional<ExtraKnockbackResult> applyExtra(
        final LivingEntity victim,
        final LivingEntity attacker,
        final KnockbackPower power,
        final VictimSnapshot snapshot,
        final boolean wasHurt,
        final DamageSource source,
        final float damage,
        final boolean fromEffect
    ) {
        final Optional<ExtraKnockbackResult> result = KnockbackHelper.profile(attacker).calculateExtra(new SeleniumExtraKnockbackContext(
            victim.getBukkitEntity(),
            attacker.getBukkitEntity(),
            KnockbackHelper.source(source),
            new CraftDamageSource(source),
            damage,
            fromEffect,
            power.horizontal(),
            power.vertical(),
            power.enchantment(),
            power.sprint(),
            CraftVector.toBukkit(snapshot.velocity()),
            wasHurt && snapshot.vulnerable()
        ));
        result.map(KnockbackResult::velocity)
            .map(CraftVector::toVec3)
            .filter(Vec3::isFinite)
            .ifPresent(movement -> {
                victim.setDeltaMovement(movement);
                victim.needsSync = true;
            });
        return result;
    }

    /**
     * Slows down the attacker and stops its sprint, as configured in its knockback profile
     *
     * @param attacker attacker, only players stop sprinting
     */
    public static void slowAttacker(final LivingEntity attacker) {
        final KnockbackProfile<?> profile = KnockbackHelper.profile(attacker);
        final double slowdown = profile.attackSlowdown();
        attacker.setDeltaMovement(attacker.getDeltaMovement().multiply(slowdown, 1.0, slowdown));
        if (attacker instanceof Player && profile.resetsSprint()) {
            attacker.setSprinting(false);
        }
    }

    /**
     * Velocity the victim has on the server after its knockback is sent
     *
     * @param snapshot state of the victim before the damage
     * @param result result of the extra knockback
     * @return velocity of the result, or the one before the damage if it has none or isn't finite
     */
    public static Vec3 velocityAfterSync(final VictimSnapshot snapshot, final @Nullable ExtraKnockbackResult result) {
        return Optional.ofNullable(result)
            .flatMap(ExtraKnockbackResult::velocityAfterSync)
            .map(CraftVector::toVec3)
            .filter(Vec3::isFinite)
            .orElse(snapshot.velocity());
    }

}
