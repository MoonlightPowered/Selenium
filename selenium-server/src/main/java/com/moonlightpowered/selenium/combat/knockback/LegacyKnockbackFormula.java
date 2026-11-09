package com.moonlightpowered.selenium.combat.knockback;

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
public final class LegacyKnockbackFormula implements KnockbackFormula {

    public static final LegacyKnockbackFormula INSTANCE = new LegacyKnockbackFormula();

    private LegacyKnockbackFormula() {
    }

    @Override
    public Vector calculateKnockback(final org.bukkit.entity.LivingEntity victim, final org.bukkit.entity.@Nullable Entity attacker, final KnockbackComponents settings, final double horizontalPower, final double verticalPower, final double directionX, final double directionZ, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        final LivingEntity thiz = ((CraftLivingEntity) victim).getHandle();
        final KnockbackAttributes base = settings.getBase();

        final Vec3 deltaMovement = thiz.getDeltaMovement();
        final double resistanceChance = Math.clamp(thiz.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0);
        if (thiz.getRandom().nextDouble() < resistanceChance) {
            return CraftVector.toBukkit(deltaMovement);
        }

        final double magnitude = Math.sqrt(directionX * directionX + directionZ * directionZ);

        Vec3 targetMovement = deltaMovement
            .divide(base.getHorizontalFriction(), base.getVerticalFriction(), base.getHorizontalFriction())
            .add(
                -(directionX / magnitude * horizontalPower),
                verticalPower,
                -(directionZ / magnitude * horizontalPower)
            );
        if (targetMovement.y() > base.getVerticalLimit()) {
            targetMovement = new Vec3(targetMovement.x(), base.getVerticalLimit(), targetMovement.z());
        }

        return CraftVector.toBukkit(targetMovement);
    }

    @Override
    public void applyExtraKnockback(final org.bukkit.entity.Entity victim, final org.bukkit.entity.LivingEntity attacker, final KnockbackComponents settings, final double horizontalPower, final double verticalPower, final Vector oldMovement, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        final LivingEntity thiz = ((CraftLivingEntity) attacker).getHandle();
        final Entity entity = ((CraftEntity) victim).getHandle();

        final Vec3 motion = new Vec3(
            -(Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD) * horizontalPower),
            settings.getExtra().getVertical(),
            Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD) * horizontalPower
        );

        entity.addDeltaMovement(motion);
    }

}
