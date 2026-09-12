package com.moonlightpowered.selenium.combat.impl.modern;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.impl.modern.knockback.VanillaModernKnockbackProfile;
import com.moonlightpowered.selenium.combat.common.pearl.VanillaPearlProfile;
import com.moonlightpowered.selenium.combat.common.projectile.VanillaProjectileProfile;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class VanillaModernCombatProfile implements CombatProfile<VanillaModernKnockbackProfile, VanillaProjectileProfile, VanillaPearlProfile> {

    public static final Key DEFAULT_KEY = Key.key("modern");

    private final Key key;
    private final String displayName;

    private final VanillaModernKnockbackProfile knockback;
    private final VanillaProjectileProfile projectile;
    private final VanillaPearlProfile pearl;

    private final boolean projectilesInheritVelocity;
    private final boolean interruptsSprintOnHit;
    private final boolean canAttributeSwap;
    private final boolean canRegenerateOnSaturation;
    private final boolean canSprintCrit;
    private final boolean canHearAttackSounds;
    private final boolean canUseOffhand;

    private final double entityInteractionRange;
    private final float regenerationExhaustion;
    private final float criticalMultiplier;
    private final float knockbackExtraMultiplier;
    private final int invulnerabilityTicks;

    public VanillaModernCombatProfile() {
        this(
            DEFAULT_KEY,
            "Vanilla Modern",
            new VanillaModernKnockbackProfile(),
            new VanillaProjectileProfile(),
            new VanillaPearlProfile(),
            true,
            true,
            true,
            true,
            false,
            true,
            true,
            3.0D,
            6.0F,
            1.5F,
            0.5F,
            20
        );
    }

    protected VanillaModernCombatProfile(
        final Key key,
        final String displayName,
        final VanillaModernKnockbackProfile knockback,
        final VanillaProjectileProfile projectile,
        final VanillaPearlProfile pearl,
        final boolean projectilesInheritVelocity,
        final boolean interruptsSprintOnHit,
        final boolean canAttributeSwap,
        final boolean canRegenerateOnSaturation,
        final boolean canSprintCrit,
        final boolean canHearAttackSounds,
        final boolean canUseOffhand,
        final double entityInteractionRange,
        final float regenerationExhaustion,
        final float criticalMultiplier,
        final float knockbackExtraMultiplier,
        final int invulnerabilityTicks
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
        this.canHearAttackSounds = canHearAttackSounds;
        this.canUseOffhand = canUseOffhand;
        this.entityInteractionRange = entityInteractionRange;
        this.regenerationExhaustion = regenerationExhaustion;
        this.criticalMultiplier = criticalMultiplier;
        this.knockbackExtraMultiplier = knockbackExtraMultiplier;
        this.invulnerabilityTicks = invulnerabilityTicks;
    }

    @Override
    public Key getKey() {
        return this.key;
    }

    @Override
    public String getDisplayName() {
        return this.displayName;
    }

    @Override
    public CombatType getCombatType() {
        return CombatType.MODERN;
    }

    @Override
    public VanillaModernKnockbackProfile getKnockback() {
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
    public boolean canHearAttackSounds() {
        return this.canHearAttackSounds;
    }

    @Override
    public boolean canUseOffhand() {
        return this.canUseOffhand;
    }

    @Override
    public double getEntityInteractionRange() {
        return this.entityInteractionRange;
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

}
