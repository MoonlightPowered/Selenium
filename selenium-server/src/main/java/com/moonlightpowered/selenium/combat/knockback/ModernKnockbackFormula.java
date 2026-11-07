package com.moonlightpowered.selenium.combat.knockback;

import com.moonlightpowered.selenium.configuration.profile.section.ModernKnockbackSettings;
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
public final class ModernKnockbackFormula implements KnockbackFormula<ModernKnockbackSettings> {

    public static final ModernKnockbackFormula INSTANCE = new ModernKnockbackFormula();

    private ModernKnockbackFormula() {
    }

    @Override
    public Vector calculate(final org.bukkit.entity.LivingEntity victim, final org.bukkit.entity.@Nullable Entity attacker, final ModernKnockbackSettings properties, double power, final double directionX, final double directionZ, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        final LivingEntity thiz = ((CraftLivingEntity) victim).getHandle();
        power *= 1.0 - thiz.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        return CraftVector.toBukkit(ModernKnockbackFormula.computeVelocity(thiz, properties.base, power, directionX, directionZ));
    }

    @Override
    public void applyExtra(final org.bukkit.entity.Entity victim, final org.bukkit.entity.LivingEntity attacker, final ModernKnockbackSettings properties, final float extraPower, final Vector oldMovement, final org.bukkit.damage.DamageSource source, final float damage, final boolean comesFromEffect) {
        final LivingEntity thiz = ((CraftLivingEntity) attacker).getHandle();
        final Entity entity = ((CraftEntity) victim).getHandle();

        if (entity instanceof LivingEntity livingTarget) {
            // Copied from LivingEntity#knockback
            final double directionX = Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD);
            final double directionZ = -Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD);
            final double power = extraPower * (1.0 - livingTarget.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            livingTarget.needsSync = true;
            livingTarget.setDeltaMovement(ModernKnockbackFormula.computeVelocity(livingTarget, properties.extra, power, directionX, directionZ));
        } else {
            entity.push(-Mth.sin(thiz.getYRot() * Mth.DEG_TO_RAD) * extraPower, 0.1, Mth.cos(thiz.getYRot() * Mth.DEG_TO_RAD) * extraPower, thiz);
        }
    }

    private static Vec3 computeVelocity(final LivingEntity target, final ModernKnockbackSettings.Values component, final double power, double directionX, double directionZ) {
        final Vec3 deltaMovement = target.getDeltaMovement();

        while (directionX * directionX + directionZ * directionZ < 1.0E-5F) {
            directionX = (target.getRandom().nextDouble() - target.getRandom().nextDouble()) * 0.01;
            directionZ = (target.getRandom().nextDouble() - target.getRandom().nextDouble()) * 0.01;
        }

        // FIXME: deltaVector.y is never used so verticalMultiplier has no effect
        final Vec3 deltaVector = new Vec3(directionX, 0.0, directionZ).normalize().multiply(
            power * component.horizontalMultiplier,
            power * component.verticalMultiplier,
            power * component.horizontalMultiplier
        );
        return new Vec3( // Paper - knockback events
            deltaMovement.x / component.horizontalFriction - deltaVector.x,
            target.onGround() ? Math.min(component.verticalLimit, deltaMovement.y / component.verticalFriction + power) : deltaMovement.y,
            deltaMovement.z / component.horizontalFriction - deltaVector.z
        );
    }

}
