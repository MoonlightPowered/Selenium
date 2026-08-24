package me.biquaternions.nitrogen.entity;

import me.biquaternions.nitrogen.entity.combat.CombatType;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class CombatProfile {

    public abstract Key getKey();

    public abstract String getDisplayName();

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
