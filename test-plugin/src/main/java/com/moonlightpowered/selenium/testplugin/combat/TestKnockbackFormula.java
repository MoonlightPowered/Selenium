package com.moonlightpowered.selenium.testplugin.combat;

import com.moonlightpowered.selenium.combat.knockback.ExtraKnockbackContext;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackContext;
import com.moonlightpowered.selenium.combat.knockback.KnockbackFormula;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import java.util.concurrent.ThreadLocalRandom;

@NullMarked
public final class TestKnockbackFormula implements KnockbackFormula<KnockbackAttributes> {

    @Override
    public Vector calculate(final KnockbackContext context, final KnockbackAttributes attributes) {
        final LivingEntity victim = context.victim();
        final Vector velocity = victim.getVelocity();

        final AttributeInstance resistance = victim.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        final double resistanceChance = resistance == null ? 0.0 : Math.clamp(resistance.getValue(), 0.0, 1.0);
        if (ThreadLocalRandom.current().nextDouble() < resistanceChance) {
            return velocity;
        }

        final Vector direction = context.direction();
        final double magnitude = Math.sqrt(direction.getX() * direction.getX() + direction.getZ() * direction.getZ());

        final Vector result = new Vector(
            velocity.getX() / attributes.horizontalFriction() - direction.getX() / magnitude * context.horizontalPower(),
            velocity.getY() / attributes.verticalFriction() + context.verticalPower(),
            velocity.getZ() / attributes.horizontalFriction() - direction.getZ() / magnitude * context.horizontalPower()
        );
        if (result.getY() > attributes.verticalLimit()) {
            result.setY(attributes.verticalLimit());
        }
        return result;
    }

    @Override
    public void applyExtra(final ExtraKnockbackContext context, final KnockbackAttributes attributes) {
        final Entity victim = context.victim();
        final double yaw = Math.toRadians(context.attacker().getYaw());
        victim.setVelocity(victim.getVelocity().add(new Vector(
            -Math.sin(yaw) * context.horizontalPower(),
            attributes.extraVertical(),
            Math.cos(yaw) * context.horizontalPower()
        )));
    }

}
