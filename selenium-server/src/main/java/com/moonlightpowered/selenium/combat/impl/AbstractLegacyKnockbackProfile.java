package com.moonlightpowered.selenium.combat.impl;

import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackVelocitySummary;
import com.moonlightpowered.selenium.combat.impl.legacy.knockback.VanillaLegacyKnockbackProperties;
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
public abstract class AbstractLegacyKnockbackProfile<T extends VanillaLegacyKnockbackProperties> implements KnockbackProfile<T> {

    @Override
    public KnockbackVelocitySummary handleKnockback(final org.bukkit.entity.LivingEntity victim, final org.bukkit.entity.@Nullable Entity attacker, final T properties, double power, final double xd, final double zd, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        LivingEntity thiz = ((CraftLivingEntity) victim).getHandle();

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
    public void handleExtraKnockback(final org.bukkit.entity.Entity victim, final org.bukkit.entity.LivingEntity attacker, final T properties, final float knockbackAmount, final Vector oldMovement, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        LivingEntity thiz = ((CraftLivingEntity) attacker).getHandle();
        Entity entity = ((CraftEntity) victim).getHandle();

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
