package com.moonlightpowered.selenium.testplugin.combat;

import com.moonlightpowered.selenium.combat.knockback.BaseKnockbackContext;
import com.moonlightpowered.selenium.combat.knockback.ExtraKnockbackContext;
import com.moonlightpowered.selenium.combat.knockback.ExtraKnockbackResult;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackResult;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@NullMarked
public final class TestKnockbackFormula implements KnockbackFormula<KnockbackAttributes> {

    @Override
    public Optional<KnockbackResult> calculateBase(final BaseKnockbackContext context, final KnockbackAttributes attributes) {
        final LivingEntity victim = context.victim();
        final Vector velocity = victim.getVelocity();

        final AttributeInstance resistance = victim.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        final double resistanceChance = resistance == null ? 0.0 : Math.clamp(resistance.getValue(), 0.0, 1.0);
        if (ThreadLocalRandom.current().nextDouble() < resistanceChance) {
            return Optional.empty();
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
        return Optional.of(KnockbackResult.of(result));
    }

    @Override
    public Optional<ExtraKnockbackResult> calculateExtra(final ExtraKnockbackContext context, final KnockbackAttributes attributes) {
        if (context.horizontalPower() <= 0.0 && context.verticalPower() <= 0.0) {
            return Optional.empty();
        }

        final LivingEntity attacker = context.attacker();
        final KnockbackProfile<?> profile = attacker.getCombatProfile().knockback();
        final double slowdown = profile.attackSlowdown();
        attacker.setVelocity(attacker.getVelocity().multiply(new Vector(slowdown, 1.0, slowdown)), false);
        if (attacker instanceof final Player player && profile.resetsSprint()) {
            player.setSprinting(false);
        }

        final double yaw = Math.toRadians(attacker.getYaw());
        return Optional.of(ExtraKnockbackResult.of(context.victim().getVelocity().add(new Vector(
            -Math.sin(yaw) * context.horizontalPower(),
            attributes.extraVertical(),
            Math.cos(yaw) * context.horizontalPower()
        ))));
    }

}
