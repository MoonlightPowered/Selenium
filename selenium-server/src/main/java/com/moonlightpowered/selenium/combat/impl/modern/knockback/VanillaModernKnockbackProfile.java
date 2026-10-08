package com.moonlightpowered.selenium.combat.impl.modern.knockback;

import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackVelocitySummary;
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
public class VanillaModernKnockbackProfile implements KnockbackProfile<VanillaModernKnockbackProperties> {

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
    public KnockbackVelocitySummary handleKnockback(final org.bukkit.entity.LivingEntity victim, final org.bukkit.entity.@Nullable Entity attacker, VanillaModernKnockbackProperties properties, double power, double xd, double zd, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        LivingEntity thiz = ((CraftLivingEntity) victim).getHandle();

        power *= 1.0 - thiz.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        Vec3 deltaMovement = thiz.getDeltaMovement();

        while (xd * xd + zd * zd < 1.0E-5F) {
            xd = (thiz.getRandom().nextDouble() - thiz.getRandom().nextDouble()) * 0.01;
            zd = (thiz.getRandom().nextDouble() - thiz.getRandom().nextDouble()) * 0.01;
        }

        Vec3 deltaVector = new Vec3(xd, 0.0, zd).normalize().multiply(
            power * properties.getHorizontalMultiplier(),
            power * properties.getVerticalMultiplier(),
            power * properties.getHorizontalMultiplier()
        );
        Vec3 targetMovement = new Vec3( // Paper - knockback events
            deltaMovement.x / properties.getHorizontalFriction() - deltaVector.x,
            thiz.onGround() ? Math.min(properties.getVerticalLimit(), deltaMovement.y / properties.getVerticalFriction() + power) : deltaMovement.y,
            deltaMovement.z / properties.getHorizontalFriction() - deltaVector.z
        );

        return new KnockbackVelocitySummary(CraftVector.toBukkit(deltaMovement), CraftVector.toBukkit(targetMovement), true);
    }

    @Override
    public void handleExtraKnockback(final org.bukkit.entity.Entity victim, final org.bukkit.entity.LivingEntity attacker, VanillaModernKnockbackProperties properties, final float knockbackAmount, final Vector oldMovement, final org.bukkit.damage.DamageSource damageSource0, final float damage, final boolean comesFromEffect) {
        LivingEntity thiz = ((CraftLivingEntity) attacker).getHandle();
        Entity entity = ((CraftEntity) victim).getHandle();

        if (entity instanceof LivingEntity livingTarget) {
            // Copied from LivingEntity#knockback
            double xd = Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD);
            double zd = -Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD);
            double power = knockbackAmount * (1.0 - livingTarget.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            Vec3 deltaMovement = livingTarget.getDeltaMovement();

            while (xd * xd + zd * zd < 1.0E-5F) {
                xd = (livingTarget.getRandom().nextDouble() - livingTarget.getRandom().nextDouble()) * 0.01;
                zd = (livingTarget.getRandom().nextDouble() - livingTarget.getRandom().nextDouble()) * 0.01;
            }

            Vec3 deltaVector = new Vec3(xd, 0.0, zd).normalize().multiply(
                power * properties.getHorizontalMultiplierExtra(),
                power * properties.getVerticalMultiplierExtra(),
                power * properties.getHorizontalMultiplierExtra()
            );
            Vec3 targetMovement = new Vec3(
                deltaMovement.x / properties.getHorizontalFrictionExtra() - deltaVector.x,
                livingTarget.onGround() ? Math.min(properties.getVerticalLimitExtra(), deltaMovement.y / properties.getVerticalFrictionExtra() + power) : deltaMovement.y,
                deltaMovement.z / properties.getHorizontalFrictionExtra() - deltaVector.z
            );
            livingTarget.needsSync = true;
            livingTarget.setDeltaMovement(targetMovement);
        } else {
            entity.push(-Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD) * knockbackAmount, 0.1, Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD) * knockbackAmount, thiz);
        }

        thiz.setDeltaMovement(thiz.getDeltaMovement().multiply(0.6, 1.0, 0.6));
    }

}
