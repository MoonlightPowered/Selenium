package com.moonlightpowered.selenite.entity;

import com.moonlightpowered.selenite.entity.combat.CombatType;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class VanillaLegacyCombatProfile extends CombatProfile<VanillaLegacyKnockbackProfile> {

    public static final Key DEFAULT_KEY = Key.key("legacy");

    private final Key key;
    private final String displayName;

    private final VanillaLegacyKnockbackProfile knockback;

    private final boolean projectilesInheritVelocity;
    private final boolean interruptsSprintOnHit;
    private final boolean canAttributeSwap;
    private final boolean canRegenerateOnSaturation;

    private final float regenerationExhaustion;
    private final float criticalMultiplier;
    private final float knockbackExtraMultiplier;

    public VanillaLegacyCombatProfile() {
        this(DEFAULT_KEY, "Vanilla Legacy", new VanillaLegacyKnockbackProfile(), false, true, true, false, 0.3F, 1.5F, 1.0F);
    }

    protected VanillaLegacyCombatProfile(
        final Key key,
        final String displayName,
        final VanillaLegacyKnockbackProfile knockback,
        final boolean projectilesInheritVelocity,
        final boolean interruptsSprintOnHit,
        final boolean canAttributeSwap,
        final boolean canRegenerateOnSaturation,
        final float regenerationExhaustion,
        final float criticalMultiplier,
        final float knockbackExtraMultiplier
    ) {
        this.key = key;
        this.displayName = displayName;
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
    public Key getKey() {
        return this.key;
    }

    @Override
    public String getDisplayName() {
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
