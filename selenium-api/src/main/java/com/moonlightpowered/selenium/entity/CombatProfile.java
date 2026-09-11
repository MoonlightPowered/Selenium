package com.moonlightpowered.selenium.entity;

import com.moonlightpowered.selenium.entity.combat.CombatType;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface CombatProfile <KB extends KnockbackProfile<?>, PJ extends ProjectileProfile<?>> {

    Key getKey();

    String getDisplayName();

    CombatType getCombatType();

    KB getKnockback();

    PJ getProjectile();

    /* TODO
    CooldownProfile getCooldownBehavior();
    PearlProfile getPearlBehavior();
     */

    boolean projectilesInheritVelocity();

    boolean interruptsSprintOnHit();

    boolean canAttributeSwap();

    boolean canRegenerateOnSaturation();

    boolean canSprintCrit();

    boolean canHearAttackSounds();

    boolean canUseOffhand();

    double getEntityInteractionRange();

    float getRegenerationExhaustion();

    float getCriticalMultiplier();

    float getKnockbackExtraMultiplier();

    int getInvulnerabilityTicks();

}
