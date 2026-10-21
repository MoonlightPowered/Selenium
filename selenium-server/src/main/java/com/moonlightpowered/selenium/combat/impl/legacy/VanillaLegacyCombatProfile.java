package com.moonlightpowered.selenium.combat.impl.legacy;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.impl.legacy.knockback.VanillaLegacyKnockbackProfile;
import com.moonlightpowered.selenium.combat.common.pearl.VanillaPearlProfile;
import com.moonlightpowered.selenium.combat.common.projectile.VanillaProjectileProfile;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class VanillaLegacyCombatProfile implements CombatProfile<VanillaLegacyKnockbackProfile, VanillaProjectileProfile, VanillaPearlProfile> {

    public static final Key DEFAULT_KEY = Key.key("legacy");

    private final Key key;
    private final Component displayName;

    private final VanillaLegacyKnockbackProfile knockback;
    private final VanillaProjectileProfile projectile;
    private final VanillaPearlProfile pearl;

    private final boolean projectilesInheritVelocity;
    private final boolean interruptsSprintOnHit;
    private final boolean canAttributeSwap;
    private final boolean canRegenerateOnSaturation;
    private final boolean canSprintCrit;
    private final boolean canEmitAttackSounds;
    private final boolean canUseOffhand;
    private final boolean canIgnoreZeroDamage;
    private final boolean canJumpTrimMovement;

    private final double entityInteractionRange;
    private final double sprintHitSpeedMultiplier;
    private final double movementSensitivity;

    private final float regenerationExhaustion;
    private final float criticalMultiplier;
    private final float knockbackExtraMultiplier;

    private final int invulnerabilityTicks;
    private final int fireTicksIncrement;

    public VanillaLegacyCombatProfile() {
        this(
            DEFAULT_KEY,
            Component.text("Vanilla Legacy"),
            new VanillaLegacyKnockbackProfile(),
            new VanillaProjectileProfile(),
            new VanillaPearlProfile(),
            false,
            true,
            true,
            false,
            true,
            false,
            false,
            false,
            true,
            3.1D,
            0.6D,
            0.005D,
            3.0F,
            1.5F,
            1.0F,
            20,
            1
        );
    }

    protected VanillaLegacyCombatProfile(
        final Key key,
        final Component displayName,
        final VanillaLegacyKnockbackProfile knockback,
        final VanillaProjectileProfile projectile,
        final VanillaPearlProfile pearl,
        final boolean projectilesInheritVelocity,
        final boolean interruptsSprintOnHit,
        final boolean canAttributeSwap,
        final boolean canRegenerateOnSaturation,
        final boolean canSprintCrit,
        final boolean canEmitAttackSounds,
        final boolean canUseOffhand,
        final boolean canIgnoreZeroDamage,
        final boolean canJumpTrimMovement,
        final double entityInteractionRange,
        final double sprintHitSpeedMultiplier,
        final double movementSensitivity,
        final float regenerationExhaustion,
        final float criticalMultiplier,
        final float knockbackExtraMultiplier,
        final int invulnerabilityTicks,
        final int fireTicksIncrement
    ) {
        this.key = key;
        this.displayName = displayName;
        this.knockback = knockback;
        this.projectile = projectile;
        this.pearl = pearl;
        this.projectilesInheritVelocity = projectilesInheritVelocity;
        this.interruptsSprintOnHit = interruptsSprintOnHit;
        this.canAttributeSwap = canAttributeSwap;
        this.canRegenerateOnSaturation = canRegenerateOnSaturation;
        this.canSprintCrit = canSprintCrit;
        this.canEmitAttackSounds = canEmitAttackSounds;
        this.canUseOffhand = canUseOffhand;
        this.canIgnoreZeroDamage = canIgnoreZeroDamage;
        this.canJumpTrimMovement = canJumpTrimMovement;
        this.entityInteractionRange = entityInteractionRange;
        this.sprintHitSpeedMultiplier = sprintHitSpeedMultiplier;
        this.movementSensitivity = movementSensitivity;
        this.regenerationExhaustion = regenerationExhaustion;
        this.criticalMultiplier = criticalMultiplier;
        this.knockbackExtraMultiplier = knockbackExtraMultiplier;
        this.invulnerabilityTicks = invulnerabilityTicks;
        this.fireTicksIncrement = fireTicksIncrement;
    }

    @Override
    public Key getKey() {
        return this.key;
    }

    @Override
    public Component getDisplayName() {
        return this.displayName;
    }

    @Override
    public CombatType getCombatType() {
        return CombatType.LEGACY;
    }

    @Override
    public VanillaLegacyKnockbackProfile getKnockback() {
        return this.knockback;
    }

    @Override
    public VanillaProjectileProfile getProjectile() {
        return this.projectile;
    }

    @Override
    public VanillaPearlProfile getPearl() {
        return this.pearl;
    }

    @Override
    public boolean projectilesInheritVelocity() {
        return this.projectilesInheritVelocity;
    }

    @Override
    public boolean interruptsSprintOnHit() {
        return this.interruptsSprintOnHit;
    }

    @Override
    public boolean canAttributeSwap() {
        return this.canAttributeSwap;
    }

    @Override
    public boolean canRegenerateOnSaturation() {
        return this.canRegenerateOnSaturation;
    }

    @Override
    public boolean canSprintCrit() {
        return this.canSprintCrit;
    }

    @Override
    public boolean canEmitAttackSounds() {
        return this.canEmitAttackSounds;
    }

    @Override
    public boolean canUseOffhand() {
        return this.canUseOffhand;
    }

    @Override
    public boolean canIgnoreZeroDamage() {
        return this.canIgnoreZeroDamage;
    }

    @Override
    public boolean canJumpTrimMovement() {
        return this.canJumpTrimMovement;
    }

    @Override
    public double getEntityInteractionRange() {
        return this.entityInteractionRange;
    }

    @Override
    public double getSprintHitSpeedMultiplier() {
        return this.sprintHitSpeedMultiplier;
    }

    @Override
    public double getMovementSensitivity() {
        return this.movementSensitivity;
    }

    @Override
    public float getRegenerationExhaustion() {
        return this.regenerationExhaustion;
    }

    @Override
    public float getCriticalMultiplier() {
        return this.criticalMultiplier;
    }

    @Override
    public float getKnockbackExtraMultiplier() {
        return this.knockbackExtraMultiplier;
    }

    @Override
    public int getInvulnerabilityTicks() {
        return this.invulnerabilityTicks;
    }

    @Override
    public int getFireTicksIncrement() {
        return this.fireTicksIncrement;
    }

}
