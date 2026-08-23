package me.biquaternions.nitrogen.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import me.biquaternions.nitrogen.entity.knockback.KnockbackVelocitySummary;
import me.biquaternions.nitrogen.entity.knockback.VanillaModernKnockbackProperties;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class VanillaModernKnockbackProfile extends KnockbackProfile {

    private final VanillaModernKnockbackProperties melee;
    private final VanillaModernKnockbackProperties fishingHook;
    private final VanillaModernKnockbackProperties snowball;
    private final VanillaModernKnockbackProperties egg;
    private final VanillaModernKnockbackProperties enderpearl;
    private final VanillaModernKnockbackProperties arrow;
    private final VanillaModernKnockbackProperties spectralArrow;
    private final VanillaModernKnockbackProperties trident;
    private final VanillaModernKnockbackProperties fallback;

    public VanillaModernKnockbackProfile() {
        this(new VanillaModernKnockbackProperties());
    }

    protected VanillaModernKnockbackProfile(final VanillaModernKnockbackProperties global) {
        this(global, global, global, global, global, global, global, global, global);
    }

    protected VanillaModernKnockbackProfile(
        final VanillaModernKnockbackProperties melee,
        final VanillaModernKnockbackProperties fishingHook,
        final VanillaModernKnockbackProperties snowball,
        final VanillaModernKnockbackProperties egg,
        final VanillaModernKnockbackProperties enderpearl,
        final VanillaModernKnockbackProperties arrow,
        final VanillaModernKnockbackProperties spectralArrow,
        final VanillaModernKnockbackProperties trident,
        final VanillaModernKnockbackProperties fallback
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
    public VanillaModernKnockbackProperties getMelee() {
        return this.melee;
    }

    @Override
    public VanillaModernKnockbackProperties getFishingHook() {
        return this.fishingHook;
    }

    @Override
    public VanillaModernKnockbackProperties getSnowball() {
        return this.snowball;
    }

    @Override
    public VanillaModernKnockbackProperties getEgg() {
        return this.egg;
    }

    @Override
    public VanillaModernKnockbackProperties getEnderpearl() {
        return this.enderpearl;
    }

    @Override
    public VanillaModernKnockbackProperties getArrow() {
        return this.arrow;
    }

    @Override
    public VanillaModernKnockbackProperties getSpectralArrow() {
        return this.spectralArrow;
    }

    @Override
    public VanillaModernKnockbackProperties getTrident() {
        return this.trident;
    }

    @Override
    public VanillaModernKnockbackProperties getFallback() {
        return this.fallback;
    }

    @Override
    public KnockbackVelocitySummary handleKnockback(final org.bukkit.entity.LivingEntity self, double power, double xd, double zd, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect, final org.bukkit.entity.@Nullable Entity attacker0, final EntityKnockbackEvent.Cause eventCause) {
        LivingEntity thiz = ((CraftLivingEntity) self).getHandle();
        VanillaModernKnockbackProperties properties = (VanillaModernKnockbackProperties) this.getPropertiesFromDamageSource(source);

        power *= 1.0 - thiz.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        Vec3 deltaMovement = thiz.getDeltaMovement();

        while (xd * xd + zd * zd < 1.0E-5F) {
            xd = (thiz.getRandom().nextDouble() - thiz.getRandom().nextDouble()) * 0.01;
            zd = (thiz.getRandom().nextDouble() - thiz.getRandom().nextDouble()) * 0.01;
        }

        Vec3 deltaVector = new Vec3(xd, 0.0, zd).normalize().scale(power);
        Vec3 targetMovement = new Vec3( // Paper - knockback events
            deltaMovement.x / 2.0 - deltaVector.x,
            thiz.onGround() ? Math.min(0.4, deltaMovement.y / 2.0 + power) : deltaMovement.y,
            deltaMovement.z / 2.0 - deltaVector.z
        );

        return new KnockbackVelocitySummary(CraftVector.toBukkit(deltaMovement), CraftVector.toBukkit(targetMovement));
    }

    @Override
    public void handleExtraKnockback(final org.bukkit.entity.LivingEntity self, final org.bukkit.entity.Entity entity0, final float knockbackAmount, final Vector oldMovement, final org.bukkit.damage.DamageSource damageSource0, final float damage, final boolean comesFromEffect) {
        LivingEntity thiz = ((CraftLivingEntity) self).getHandle();
        Entity entity = ((CraftEntity) entity0).getHandle();
        DamageSource damageSource = ((CraftDamageSource) damageSource0).getHandle();
        VanillaModernKnockbackProperties properties = (VanillaModernKnockbackProperties) this.getPropertiesFromDamageSource(damageSource0);

        if (entity instanceof LivingEntity livingTarget) {
            livingTarget.knockback(
                knockbackAmount, Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD), damageSource, damage, comesFromEffect, thiz, io.papermc.paper.event.entity.EntityKnockbackEvent.Cause.ENTITY_ATTACK // Paper - knockback events
            );
        } else {
            entity.push(-Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD) * knockbackAmount, 0.1, Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD) * knockbackAmount, thiz); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        }

        thiz.setDeltaMovement(thiz.getDeltaMovement().multiply(0.6, 1.0, 0.6));
    }

}
