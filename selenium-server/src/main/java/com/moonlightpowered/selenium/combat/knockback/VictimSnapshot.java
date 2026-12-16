package com.moonlightpowered.selenium.combat.knockback;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;

/**
 * State of the victim right before the damage of a hit is dealt
 *
 * @param velocity velocity of the victim
 * @param invulnerabilityTicks invulnerability ticks of the victim, 0 if it's not a living entity
 */
@NullMarked
public record VictimSnapshot(Vec3 velocity, int invulnerabilityTicks) {

    /**
     * Takes a snapshot of the victim
     *
     * @param victim victim
     * @return snapshot
     */
    public static VictimSnapshot of(final Entity victim) {
        // Same value as Bukkit's LivingEntity#getNoDamageTicks
        final int invulnerabilityTicks = victim instanceof final LivingEntity living ? living.damageCooldownTime : 0;
        return new VictimSnapshot(victim.getDeltaMovement(), invulnerabilityTicks);
    }

}
