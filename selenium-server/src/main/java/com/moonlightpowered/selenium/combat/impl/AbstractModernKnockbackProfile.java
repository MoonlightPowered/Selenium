package com.moonlightpowered.selenium.combat.impl;

import com.moonlightpowered.selenium.combat.impl.modern.knockback.VanillaModernKnockbackProperties;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackVelocitySummary;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public abstract class AbstractModernKnockbackProfile<T extends VanillaModernKnockbackProperties> implements KnockbackProfile<T> {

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

    }

}
