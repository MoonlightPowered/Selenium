package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.exhaustion.ExhaustionProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import java.util.function.Consumer;

/**
 * A profile registered with a builder, which can be run again to pick up new values. Entities hold
 * the profile itself, so the values are swapped in place.
 */
@NullMarked
public final class RebuildableCombatProfile implements CombatProfile {

    private final Key key;
    private final Consumer<CombatProfile.Builder> source;
    private volatile CombatProfile snapshot;

    RebuildableCombatProfile(final Key key, final Consumer<CombatProfile.Builder> source) {
        this.key = key;
        this.source = source;
        this.snapshot = this.build();
    }

    /**
     * Runs the builder again. The current values are kept if it throws.
     */
    void rebuild() {
        this.snapshot = this.build();
    }

    private CombatProfile build() {
        final CombatProfile.Builder builder = CombatProfileLifecycle.builder(this.key);
        this.source.accept(builder);
        return builder.build();
    }

    @Override
    public Key key() {
        return this.key;
    }

    @Override
    public Component displayName() {
        return this.snapshot.displayName();
    }

    @Override
    public KnockbackProfile<?> knockback() {
        return this.snapshot.knockback();
    }

    @Override
    public ProjectileProfile projectile() {
        return this.snapshot.projectile();
    }

    @Override
    public PearlProfile pearl() {
        return this.snapshot.pearl();
    }

    @Override
    public ExhaustionProfile exhaustion() {
        return this.snapshot.exhaustion();
    }

    @Override
    public boolean allowsAttributeSwapping() {
        return this.snapshot.allowsAttributeSwapping();
    }

    @Override
    public boolean hasSaturationBoost() {
        return this.snapshot.hasSaturationBoost();
    }

    @Override
    public boolean allowsSprintCriticalHits() {
        return this.snapshot.allowsSprintCriticalHits();
    }

    @Override
    public boolean playsAttackSounds() {
        return this.snapshot.playsAttackSounds();
    }

    @Override
    public boolean allowsOffhand() {
        return this.snapshot.allowsOffhand();
    }

    @Override
    public boolean ignoresZeroDamageHits() {
        return this.snapshot.ignoresZeroDamageHits();
    }

    @Override
    public boolean jumpResetsVerticalVelocity() {
        return this.snapshot.jumpResetsVerticalVelocity();
    }

    @Override
    public boolean ascentResetsFallDistance() {
        return this.snapshot.ascentResetsFallDistance();
    }

    @Override
    public double negligibleMovementThreshold() {
        return this.snapshot.negligibleMovementThreshold();
    }

    @Override
    public float regenerationExhaustion() {
        return this.snapshot.regenerationExhaustion();
    }

    @Override
    public float criticalDamageMultiplier() {
        return this.snapshot.criticalDamageMultiplier();
    }

    @Override
    public int invulnerabilityTicks() {
        return this.snapshot.invulnerabilityTicks();
    }

    @Override
    public int maxFireTicksPerContact() {
        return this.snapshot.maxFireTicksPerContact();
    }

}
