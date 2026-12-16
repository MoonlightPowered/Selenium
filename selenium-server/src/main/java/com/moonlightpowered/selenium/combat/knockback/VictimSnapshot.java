package com.moonlightpowered.selenium.combat.knockback;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;

/**
 * State of the victim right before the damage of a hit is dealt, for what the damage itself changes
 *
 * @param velocity velocity of the victim
 * @param vulnerable whether the victim can take the full damage of the hit, always false if it's not a living entity
 */
@NullMarked
public record VictimSnapshot(Vec3 velocity, boolean vulnerable) {

    /**
     * Takes a snapshot of the victim
     *
     * @param victim victim
     * @param source damage source of the hit
     * @return snapshot
     */
    public static VictimSnapshot of(final Entity victim, final DamageSource source) {
        final boolean vulnerable = victim instanceof final LivingEntity living && !living.selenium$isInDamageCooldown(source);
        return new VictimSnapshot(victim.getDeltaMovement(), vulnerable);
    }

}
