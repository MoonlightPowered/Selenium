package com.moonlightpowered.selenium.combat.knockback;

import com.moonlightpowered.selenium.configuration.profile.section.LegacyKnockbackSettings;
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
public final class LegacyKnockbackFormula implements KnockbackFormula<LegacyKnockbackSettings> {

    public static final LegacyKnockbackFormula INSTANCE = new LegacyKnockbackFormula();

    private LegacyKnockbackFormula() {
    }

    @Override
    public Vector calculate(final org.bukkit.entity.LivingEntity victim, final org.bukkit.entity.@Nullable Entity attacker, final LegacyKnockbackSettings properties, final double power, final double directionX, final double directionZ, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        final LivingEntity thiz = ((CraftLivingEntity) victim).getHandle();
        final LegacyKnockbackSettings.Base base = properties.base;

        final Vec3 deltaMovement = thiz.getDeltaMovement();
        final double resistanceChance = Math.clamp(thiz.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0);
        if (thiz.getRandom().nextDouble() < resistanceChance) {
            return CraftVector.toBukkit(deltaMovement);
        }

        final double magnitude = Math.sqrt(directionX * directionX + directionZ * directionZ);

        Vec3 targetMovement = deltaMovement
            .divide(base.horizontalFriction, base.verticalFriction, base.horizontalFriction)
            .add(
                -(directionX / magnitude * base.horizontal),
                base.vertical,
                -(directionZ / magnitude * base.horizontal)
            );
        if (targetMovement.y() > base.verticalLimit) {
            targetMovement = new Vec3(targetMovement.x(), base.verticalLimit, targetMovement.z());
        }

        return CraftVector.toBukkit(targetMovement);
    }

    @Override
    public void applyExtra(final org.bukkit.entity.Entity victim, final org.bukkit.entity.LivingEntity attacker, final LegacyKnockbackSettings properties, final float power, final Vector oldMovement, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        final LivingEntity thiz = ((CraftLivingEntity) attacker).getHandle();
        final Entity entity = ((CraftEntity) victim).getHandle();
        final LegacyKnockbackSettings.Extra extra = properties.extra;

        final Vec3 motion = new Vec3(
            -(Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD) * power * extra.horizontal),
            extra.vertical,
            Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD) * power * extra.horizontal
        );

        entity.addDeltaMovement(motion);
    }

}
