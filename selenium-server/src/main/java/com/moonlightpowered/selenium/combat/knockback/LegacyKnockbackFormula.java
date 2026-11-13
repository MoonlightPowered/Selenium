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

@NullMarked
public final class LegacyKnockbackFormula implements KnockbackFormula<KnockbackAttributes> {

    public static final LegacyKnockbackFormula INSTANCE = new LegacyKnockbackFormula();

    private LegacyKnockbackFormula() {
    }

    @Override
    public Vector calculate(final KnockbackContext context, final KnockbackAttributes attributes) {
        final LivingEntity victim = ((CraftLivingEntity) context.victim()).getHandle();

        final Vec3 deltaMovement = victim.getDeltaMovement();
        final double resistanceChance = Math.clamp(victim.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0);
        if (victim.getRandom().nextDouble() < resistanceChance) {
            return CraftVector.toBukkit(deltaMovement);
        }

        final Vector direction = context.direction();
        final double magnitude = Math.sqrt(direction.getX() * direction.getX() + direction.getZ() * direction.getZ());

        Vec3 targetMovement = deltaMovement
            .divide(attributes.horizontalFriction(), attributes.verticalFriction(), attributes.horizontalFriction())
            .add(
                -(direction.getX() / magnitude * context.horizontalPower()),
                context.verticalPower(),
                -(direction.getZ() / magnitude * context.horizontalPower())
            );
        if (targetMovement.y() > attributes.verticalLimit()) {
            targetMovement = new Vec3(targetMovement.x(), attributes.verticalLimit(), targetMovement.z());
        }

        return CraftVector.toBukkit(targetMovement);
    }

    @Override
    public void applyExtra(final ExtraKnockbackContext context, final KnockbackAttributes attributes) {
        final LivingEntity attacker = ((CraftLivingEntity) context.attacker()).getHandle();
        final Entity victim = ((CraftEntity) context.victim()).getHandle();

        final Vec3 motion = new Vec3(
            -(Mth.sin(attacker.getYRot() * Mth.DEG_TO_RAD) * context.horizontalPower()),
            attributes.extraVertical(),
            Mth.cos(attacker.getYRot() * Mth.DEG_TO_RAD) * context.horizontalPower()
        );

        victim.addDeltaMovement(motion);
    }

}
