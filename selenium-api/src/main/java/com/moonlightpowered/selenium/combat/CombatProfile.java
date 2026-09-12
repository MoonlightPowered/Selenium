package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface CombatProfile <KB extends KnockbackProfile<?>, PJ extends ProjectileProfile<?>, PR extends PearlProfile> {

    Key getKey();

    String getDisplayName();

    CombatType getCombatType();

    KB getKnockback();

    PJ getProjectile();

    PR getPearl();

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
