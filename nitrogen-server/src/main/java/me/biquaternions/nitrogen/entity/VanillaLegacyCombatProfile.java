package me.biquaternions.nitrogen.entity;

import me.biquaternions.nitrogen.entity.combat.CombatType;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class VanillaLegacyCombatProfile extends CombatProfile {

    private final String name;

    private final KnockbackProfile knockback;

    private final boolean projectilesInheritVelocity;
    private final boolean interruptsSprintOnHit;
    private final boolean canAttributeSwap;
    private final boolean canRegenerateOnSaturation;

    private final float regenerationExhaustion;
    private final float criticalMultiplier;
    private final float knockbackExtraMultiplier;

    public VanillaLegacyCombatProfile() {
        this("legacy", new VanillaLegacyKnockbackProfile(), false, true, true, false, 0.3F, 1.5F, 1.0F);
    }

    protected VanillaLegacyCombatProfile(
        final String name,
        final KnockbackProfile knockback,
        final boolean projectilesInheritVelocity,
        final boolean interruptsSprintOnHit,
        final boolean canAttributeSwap,
        final boolean canRegenerateOnSaturation,
        final float regenerationExhaustion,
        final float criticalMultiplier,
        final float knockbackExtraMultiplier
    ) {
        this.name = name;
        this.knockback = knockback;
        this.projectilesInheritVelocity = projectilesInheritVelocity;
        this.interruptsSprintOnHit = interruptsSprintOnHit;
        this.canAttributeSwap = canAttributeSwap;
        this.canRegenerateOnSaturation = canRegenerateOnSaturation;
        this.regenerationExhaustion = regenerationExhaustion;
        this.criticalMultiplier = criticalMultiplier;
        this.knockbackExtraMultiplier = knockbackExtraMultiplier;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public CombatType getCombatType() {
        return CombatType.LEGACY;
    }

    @Override
    public KnockbackProfile getKnockback() {
        return this.knockback;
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

}
