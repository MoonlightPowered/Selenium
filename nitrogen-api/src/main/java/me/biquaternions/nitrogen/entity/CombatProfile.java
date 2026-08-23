package me.biquaternions.nitrogen.entity;

import me.biquaternions.nitrogen.entity.combat.CombatType;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class CombatProfile {

    public abstract String getName();

    public abstract CombatType getCombatType();

    public abstract KnockbackProfile getKnockback();

    /* TODO
    CooldownProfile getCooldownBehavior();
    PearlProfile getPearlBehavior();
     */

    public abstract boolean projectilesInheritVelocity();

    public abstract boolean interruptsSprintOnHit();

    public abstract boolean canAttributeSwap();

    public abstract boolean canRegenerateOnSaturation();

    public abstract float getRegenerationExhaustion();

    public abstract float getCriticalMultiplier();

    public abstract float getKnockbackExtraMultiplier();

}
