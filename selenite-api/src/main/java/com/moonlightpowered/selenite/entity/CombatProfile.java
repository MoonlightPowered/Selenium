package com.moonlightpowered.selenite.entity;

import com.moonlightpowered.selenite.entity.combat.CombatType;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface CombatProfile <KB extends KnockbackProfile<?>> {

    Key getKey();

    String getDisplayName();

    CombatType getCombatType();

    KB getKnockback();

    /* TODO
    CooldownProfile getCooldownBehavior();
    PearlProfile getPearlBehavior();
     */

    boolean projectilesInheritVelocity();

    boolean interruptsSprintOnHit();

    boolean canAttributeSwap();

    boolean canRegenerateOnSaturation();

    boolean canPushEntities();

    double getEntityInteractionRange();

    float getRegenerationExhaustion();

    float getCriticalMultiplier();

    float getKnockbackExtraMultiplier();

    int getInvulnerabilityTicks();

}
