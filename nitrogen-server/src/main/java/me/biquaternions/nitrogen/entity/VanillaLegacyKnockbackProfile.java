package me.biquaternions.nitrogen.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import me.biquaternions.nitrogen.entity.knockback.KnockbackVelocitySummary;
import me.biquaternions.nitrogen.entity.knockback.VanillaLegacyKnockbackProperties;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class VanillaLegacyKnockbackProfile extends KnockbackProfile {

    private final VanillaLegacyKnockbackProperties melee;
    private final VanillaLegacyKnockbackProperties fishingHook;
    private final VanillaLegacyKnockbackProperties snowball;
    private final VanillaLegacyKnockbackProperties egg;
    private final VanillaLegacyKnockbackProperties enderpearl;
    private final VanillaLegacyKnockbackProperties arrow;
    private final VanillaLegacyKnockbackProperties spectralArrow;
    private final VanillaLegacyKnockbackProperties trident;
    private final VanillaLegacyKnockbackProperties fallback;

    public VanillaLegacyKnockbackProfile() {
        this(new VanillaLegacyKnockbackProperties());
    }

    protected VanillaLegacyKnockbackProfile(final VanillaLegacyKnockbackProperties global) {
        this(global, global, global, global, global, global, global, global, global);
    }

    protected VanillaLegacyKnockbackProfile(
        final VanillaLegacyKnockbackProperties melee,
        final VanillaLegacyKnockbackProperties fishingHook,
        final VanillaLegacyKnockbackProperties snowball,
        final VanillaLegacyKnockbackProperties egg,
        final VanillaLegacyKnockbackProperties enderpearl,
        final VanillaLegacyKnockbackProperties arrow,
        final VanillaLegacyKnockbackProperties spectralArrow,
        final VanillaLegacyKnockbackProperties trident,
        final VanillaLegacyKnockbackProperties fallback
    ) {
        this.melee = melee;
        this.fishingHook = fishingHook;
        this.snowball = snowball;
        this.egg = egg;
        this.enderpearl = enderpearl;
        this.arrow = arrow;
        this.spectralArrow = spectralArrow;
        this.trident = trident;
        this.fallback = fallback;
    }

    @Override
    public VanillaLegacyKnockbackProperties getMelee() {
        return this.melee;
    }

    @Override
    public VanillaLegacyKnockbackProperties getFishingHook() {
        return this.fishingHook;
    }

    @Override
    public VanillaLegacyKnockbackProperties getSnowball() {
        return this.snowball;
    }

    @Override
    public VanillaLegacyKnockbackProperties getEgg() {
        return this.egg;
    }

    @Override
    public VanillaLegacyKnockbackProperties getEnderpearl() {
        return this.enderpearl;
    }

    @Override
    public VanillaLegacyKnockbackProperties getArrow() {
        return this.arrow;
    }

    @Override
    public VanillaLegacyKnockbackProperties getSpectralArrow() {
        return this.spectralArrow;
    }

    @Override
    public VanillaLegacyKnockbackProperties getTrident() {
        return this.trident;
    }

    @Override
    public VanillaLegacyKnockbackProperties getFallback() {
        return this.fallback;
    }

    @Override
    public KnockbackVelocitySummary handleKnockback(final org.bukkit.entity.LivingEntity self, double power, final double xd, final double zd, final org.bukkit.damage.DamageSource source0, final float damage, final boolean comesFromEffect, final org.bukkit.entity.@Nullable Entity attacker0, final EntityKnockbackEvent.Cause eventCause) {
        LivingEntity thiz = ((CraftLivingEntity) self).getHandle();
        VanillaLegacyKnockbackProperties properties = (VanillaLegacyKnockbackProperties) this.getPropertiesFromDamageSource(source0);

        Vec3 deltaMovement = thiz.getDeltaMovement();
        double magnitude = Math.sqrt(xd * xd + zd * zd);
        Vec3 targetMovement = deltaMovement
            .divide(properties.getHorizontalFriction(), properties.getVerticalFriction(), properties.getHorizontalFriction())
            .add(
                -(xd / magnitude * properties.getHorizontal()),
                properties.getVertical(),
                -(zd / magnitude * properties.getHorizontal())
            );
        if (targetMovement.y() > properties.getVerticalLimit()) {
            targetMovement = new Vec3(targetMovement.x(), properties.getVerticalLimit(), targetMovement.z());
        }

        return new KnockbackVelocitySummary(CraftVector.toBukkit(deltaMovement), CraftVector.toBukkit(targetMovement));
    }

    @Override
    public void handleExtraKnockback(final org.bukkit.entity.LivingEntity self, final org.bukkit.entity.Entity entity0, final float knockbackAmount, final Vector oldMovement, final org.bukkit.damage.DamageSource damageSource0, final float damage, final boolean comesFromEffect) {
        LivingEntity thiz = ((CraftLivingEntity) self).getHandle();
        Entity entity = ((CraftEntity) entity0).getHandle();
        VanillaLegacyKnockbackProperties properties = (VanillaLegacyKnockbackProperties) this.getPropertiesFromDamageSource(damageSource0);

        Vec3 motion = new Vec3(
            -(Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD) * knockbackAmount * properties.getHorizontalExtra()),
            properties.getVerticalExtra(),
            Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD) * knockbackAmount * properties.getHorizontalExtra()
        );

        entity.needsSync = true;
        entity.addDeltaMovement(motion);
        thiz.setDeltaMovement(thiz.getDeltaMovement().multiply(0.6, 1.0, 0.6));
    }

}
