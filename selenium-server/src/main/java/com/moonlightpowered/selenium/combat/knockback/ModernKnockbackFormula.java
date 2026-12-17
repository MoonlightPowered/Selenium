package com.moonlightpowered.selenium.combat.knockback;

import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ModernKnockbackFormula implements KnockbackFormula<KnockbackAttributes> {

    public static final ModernKnockbackFormula INSTANCE = new ModernKnockbackFormula();

    private ModernKnockbackFormula() {
    }

    @Override
    public Optional<KnockbackResult> calculateBase(final BaseKnockbackContext context, final KnockbackAttributes attributes) {
        final LivingEntity victim = ((CraftLivingEntity) context.victim()).getHandle();
        final double resistance = 1.0 - victim.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        final Vector direction = context.direction();
        return Optional.of(KnockbackResult.of(CraftVector.toBukkit(ModernKnockbackFormula.computeVelocity(
            victim,
            attributes,
            context.horizontalPower() * resistance,
            context.verticalPower() * resistance,
            direction.getX(),
            direction.getZ()
        ))));
    }

    @Override
    public Optional<ExtraKnockbackResult> calculateExtra(final ExtraKnockbackContext context, final KnockbackAttributes attributes) {
        if (context.horizontalPower() <= 0.0 && context.verticalPower() <= 0.0) {
            return Optional.empty();
        }

        final LivingEntity attacker = ((CraftLivingEntity) context.attacker()).getHandle();
        final LivingEntity victim = ((CraftLivingEntity) context.victim()).getHandle();

        // Copied from LivingEntity#knockback
        final double directionX = Mth.sin(attacker.getYRot() * Mth.DEG_TO_RAD);
        final double directionZ = -Mth.cos(attacker.getYRot() * Mth.DEG_TO_RAD);
        final double resistance = 1.0 - victim.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        KnockbackHelper.slowAttacker(attacker);
        return Optional.of(ExtraKnockbackResult.of(CraftVector.toBukkit(ModernKnockbackFormula.computeVelocity(
            victim,
            attributes,
            context.horizontalPower() * resistance,
            context.verticalPower() * resistance,
            directionX,
            directionZ
        ))));
    }

    private static Vec3 computeVelocity(final LivingEntity target, final KnockbackAttributes attributes, final double horizontalPower, final double verticalPower, final double directionX, final double directionZ) {
        final Vec3 deltaMovement = target.getDeltaMovement();
        /* Kept for reference only, this is being handled with the legacy 1.0E-4F in LivingEntity
        while (directionX * directionX + directionZ * directionZ < 1.0E-5F) {
            directionX = (target.getRandom().nextDouble() - target.getRandom().nextDouble()) * 0.01;
            directionZ = (target.getRandom().nextDouble() - target.getRandom().nextDouble()) * 0.01;
        }
         */
        final Vec3 deltaVector = new Vec3(directionX, 0.0, directionZ).normalize().scale(horizontalPower);
        return new Vec3( // Paper - knockback events
            deltaMovement.x / attributes.horizontalFriction() - deltaVector.x,
            target.onGround() ? Math.min(attributes.verticalLimit(), deltaMovement.y / attributes.verticalFriction() + verticalPower) : deltaMovement.y,
            deltaMovement.z / attributes.horizontalFriction() - deltaVector.z
        );
    }

}
