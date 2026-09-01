package com.moonlightpowered.selenite.entity;

import com.moonlightpowered.selenite.entity.combat.CombatType;
import com.moonlightpowered.selenite.entity.knockback.KnockbackProperties;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class CombatProfile <KB extends KnockbackProfile<?>> {

    public abstract Key getKey();

    public abstract String getDisplayName();

    public abstract CombatType getCombatType();

    public abstract KB getKnockback();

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
