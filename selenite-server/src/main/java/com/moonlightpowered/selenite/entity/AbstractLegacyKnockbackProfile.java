package com.moonlightpowered.selenite.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import com.moonlightpowered.selenite.entity.knockback.KnockbackVelocitySummary;
import com.moonlightpowered.selenite.entity.knockback.VanillaLegacyKnockbackProperties;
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
public abstract class AbstractLegacyKnockbackProfile extends KnockbackProfile<VanillaLegacyKnockbackProperties> {

    @Override
    public KnockbackVelocitySummary handleKnockback(final org.bukkit.entity.LivingEntity self, double power, final double xd, final double zd, final org.bukkit.damage.DamageSource source0, final float damage, final boolean comesFromEffect, final org.bukkit.entity.@Nullable Entity attacker0, final EntityKnockbackEvent.Cause eventCause) {
        LivingEntity thiz = ((CraftLivingEntity) self).getHandle();
        VanillaLegacyKnockbackProperties properties = this.getPropertiesFromDamageSource(source0);

        double resistanceChance = Math.clamp(thiz.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0);
        double magnitude = Math.sqrt(xd * xd + zd * zd);

        Vec3 deltaMovement = thiz.getDeltaMovement();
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

        return new KnockbackVelocitySummary(CraftVector.toBukkit(deltaMovement), CraftVector.toBukkit(targetMovement), thiz.getRandom().nextDouble() >= resistanceChance);
    }

    @Override
    public void handleExtraKnockback(final org.bukkit.entity.LivingEntity self, final org.bukkit.entity.Entity entity0, final float knockbackAmount, final Vector oldMovement, final org.bukkit.damage.DamageSource damageSource0, final float damage, final boolean comesFromEffect) {
        LivingEntity thiz = ((CraftLivingEntity) self).getHandle();
        Entity entity = ((CraftEntity) entity0).getHandle();
        VanillaLegacyKnockbackProperties properties = this.getPropertiesFromDamageSource(damageSource0);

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
