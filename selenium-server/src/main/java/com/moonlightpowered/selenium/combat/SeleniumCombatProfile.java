package com.moonlightpowered.selenium.combat;

import com.google.common.base.Preconditions;
import com.moonlightpowered.selenium.combat.exhaustion.ExhaustionProfile;
import com.moonlightpowered.selenium.combat.exhaustion.SeleniumExhaustionProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.SeleniumKnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.pearl.SeleniumPearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileAttributes;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileType;
import com.moonlightpowered.selenium.combat.projectile.SeleniumProjectileProfile;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

@NullMarked
public final class SeleniumCombatProfile implements CombatProfile {

    private final Key key;
    private final Component displayName;
    private final KnockbackProfile<?> knockback;
    private final ProjectileProfile projectile;
    private final PearlProfile pearl;
    private final ExhaustionProfile exhaustion;
    private final boolean allowsAttributeSwapping;
    private final boolean hasSaturationBoost;
    private final boolean allowsSprintCriticalHits;
    private final boolean playsAttackSounds;
    private final boolean allowsOffhand;
    private final boolean ignoresZeroDamageHits;
    private final boolean jumpResetsVerticalVelocity;
    private final boolean ascentResetsFallDistance;
    private final double negligibleMovementThreshold;
    private final float regenerationExhaustion;
    private final float criticalDamageMultiplier;
    private final int invulnerabilityTicks;
    private final int maxFireTicksPerContact;

    private SeleniumCombatProfile(final Builder builder) {
        this.key = builder.key;
        this.displayName = builder.displayName;
        this.knockback = Preconditions.checkNotNull(builder.knockback, "No knockback profile has been set");
        this.projectile = SeleniumProjectileProfile.of(builder.projectiles, builder.inheritShooterVelocity);
        this.pearl = Preconditions.checkNotNull(builder.pearl, "No pearl profile has been set");
        this.exhaustion = Preconditions.checkNotNull(builder.exhaustion, "No exhaustion profile has been set");
        this.allowsAttributeSwapping = builder.allowsAttributeSwapping;
        this.hasSaturationBoost = builder.hasSaturationBoost;
        this.allowsSprintCriticalHits = builder.allowsSprintCriticalHits;
        this.playsAttackSounds = builder.playsAttackSounds;
        this.allowsOffhand = builder.allowsOffhand;
        this.ignoresZeroDamageHits = builder.ignoresZeroDamageHits;
        this.jumpResetsVerticalVelocity = builder.jumpResetsVerticalVelocity;
        this.ascentResetsFallDistance = builder.ascentResetsFallDistance;
        this.negligibleMovementThreshold = builder.negligibleMovementThreshold;
        this.regenerationExhaustion = builder.regenerationExhaustion;
        this.criticalDamageMultiplier = builder.criticalDamageMultiplier;
        this.invulnerabilityTicks = builder.invulnerabilityTicks;
        this.maxFireTicksPerContact = builder.maxFireTicksPerContact;
    }

    @Override
    public Key key() {
        return this.key;
    }

    @Override
    public Component displayName() {
        return this.displayName;
    }

    @Override
    public KnockbackProfile<?> knockback() {
        return this.knockback;
    }

    @Override
    public ProjectileProfile projectile() {
        return this.projectile;
    }

    @Override
    public PearlProfile pearl() {
        return this.pearl;
    }

    @Override
    public ExhaustionProfile exhaustion() {
        return this.exhaustion;
    }

    @Override
    public boolean allowsAttributeSwapping() {
        return this.allowsAttributeSwapping;
    }

    @Override
    public boolean hasSaturationBoost() {
        return this.hasSaturationBoost;
    }

    @Override
    public boolean allowsSprintCriticalHits() {
        return this.allowsSprintCriticalHits;
    }

    @Override
    public boolean playsAttackSounds() {
        return this.playsAttackSounds;
    }

    @Override
    public boolean allowsOffhand() {
        return this.allowsOffhand;
    }

    @Override
    public boolean ignoresZeroDamageHits() {
        return this.ignoresZeroDamageHits;
    }

    @Override
    public boolean jumpResetsVerticalVelocity() {
        return this.jumpResetsVerticalVelocity;
    }

    @Override
    public boolean ascentResetsFallDistance() {
        return this.ascentResetsFallDistance;
    }

    @Override
    public double negligibleMovementThreshold() {
        return this.negligibleMovementThreshold;
    }

    @Override
    public float regenerationExhaustion() {
        return this.regenerationExhaustion;
    }

    @Override
    public float criticalDamageMultiplier() {
        return this.criticalDamageMultiplier;
    }

    @Override
    public int invulnerabilityTicks() {
        return this.invulnerabilityTicks;
    }

    @Override
    public int maxFireTicksPerContact() {
        return this.maxFireTicksPerContact;
    }

    // Builder with the 1.8 values as defaults
    public static final class Builder implements CombatProfile.Builder {

        private final Key key;
        private Component displayName;
        private @Nullable KnockbackProfile<?> knockback;
        private Map<ProjectileType, ProjectileAttributes> projectiles = new EnumMap<>(ProjectileType.class);
        private boolean inheritShooterVelocity = false;
        private @Nullable PearlProfile pearl;
        private @Nullable ExhaustionProfile exhaustion;
        private boolean allowsAttributeSwapping = true;
        private boolean hasSaturationBoost = false;
        private boolean allowsSprintCriticalHits = true;
        private boolean playsAttackSounds = false;
        private boolean allowsOffhand = false;
        private boolean ignoresZeroDamageHits = false;
        private boolean jumpResetsVerticalVelocity = true;
        private boolean ascentResetsFallDistance = false;
        private double negligibleMovementThreshold = 0.005;
        private float regenerationExhaustion = 3.0F;
        private float criticalDamageMultiplier = 1.5F;
        private int invulnerabilityTicks = 20;
        private int maxFireTicksPerContact = 1;

        public Builder(final Key key) {
            this(key, BuiltinCombatProfiles.LEGACY);
        }

        Builder(final Key key, final @Nullable CombatProfile seed) {
            this.key = key;
            this.displayName = Component.text(key.asString());
            if (seed != null) {
                this.copyOf(seed);
            }
        }

        @Override
        public Builder copyOf(final Key key) {
            final CombatProfile profile = CombatProfileLifecycle.find(key)
                .orElseThrow(() -> new IllegalArgumentException("No combat profile is registered under '" + key.asString() + "'"));
            return this.copyOf(profile);
        }

        public Builder copyOf(final CombatProfile other) {
            this.displayName = other.displayName();
            this.knockback = other.knockback();
            this.projectile(other.projectile());
            this.pearl = other.pearl();
            this.exhaustion = other.exhaustion();
            this.allowsAttributeSwapping = other.allowsAttributeSwapping();
            this.hasSaturationBoost = other.hasSaturationBoost();
            this.allowsSprintCriticalHits = other.allowsSprintCriticalHits();
            this.playsAttackSounds = other.playsAttackSounds();
            this.allowsOffhand = other.allowsOffhand();
            this.ignoresZeroDamageHits = other.ignoresZeroDamageHits();
            this.jumpResetsVerticalVelocity = other.jumpResetsVerticalVelocity();
            this.ascentResetsFallDistance = other.ascentResetsFallDistance();
            this.negligibleMovementThreshold = other.negligibleMovementThreshold();
            this.regenerationExhaustion = other.regenerationExhaustion();
            this.criticalDamageMultiplier = other.criticalDamageMultiplier();
            this.invulnerabilityTicks = other.invulnerabilityTicks();
            this.maxFireTicksPerContact = other.maxFireTicksPerContact();
            return this;
        }

        @Override
        public Builder displayName(final Component displayName) {
            this.displayName = displayName;
            return this;
        }

        @Override
        public <A extends KnockbackAttributes> Builder knockback(final KnockbackFormula<A> formula, final Consumer<KnockbackProfile.Builder<A>> knockback) {
            final SeleniumKnockbackProfile.Builder<A> builder = new SeleniumKnockbackProfile.Builder<>(formula);
            if (this.knockback != null) {
                builder.rules(this.knockback);
            }
            knockback.accept(builder);
            this.knockback = builder.build();
            return this;
        }

        @Override
        public Builder knockback(final KnockbackProfile<?> knockback) {
            this.knockback = knockback;
            return this;
        }

        @Override
        public Builder projectile(final ProjectileType type, final ProjectileAttributes attributes) {
            this.projectiles.put(type, attributes);
            return this;
        }

        @Override
        public Builder inheritShooterVelocity(final boolean value) {
            this.inheritShooterVelocity = value;
            return this;
        }

        @Override
        public Builder projectile(final ProjectileProfile projectile) {
            this.projectiles = SeleniumProjectileProfile.copyOf(projectile).attributes();
            this.inheritShooterVelocity = projectile.inheritShooterVelocity();
            return this;
        }

        @Override
        public Builder pearl(final Consumer<PearlProfile.Builder> pearl) {
            final SeleniumPearlProfile.Builder builder = this.pearl == null ? new SeleniumPearlProfile.Builder() : new SeleniumPearlProfile.Builder(this.pearl);
            pearl.accept(builder);
            this.pearl = builder.build();
            return this;
        }

        @Override
        public Builder pearl(final PearlProfile pearl) {
            this.pearl = pearl;
            return this;
        }

        @Override
        public Builder exhaustion(final Consumer<ExhaustionProfile.Builder> exhaustion) {
            final SeleniumExhaustionProfile.Builder builder = this.exhaustion == null ? new SeleniumExhaustionProfile.Builder() : new SeleniumExhaustionProfile.Builder(this.exhaustion);
            exhaustion.accept(builder);
            this.exhaustion = builder.build();
            return this;
        }

        @Override
        public Builder exhaustion(final ExhaustionProfile exhaustion) {
            this.exhaustion = exhaustion;
            return this;
        }

        @Override
        public Builder allowsAttributeSwapping(final boolean value) {
            this.allowsAttributeSwapping = value;
            return this;
        }

        @Override
        public Builder hasSaturationBoost(final boolean value) {
            this.hasSaturationBoost = value;
            return this;
        }

        @Override
        public Builder allowsSprintCriticalHits(final boolean value) {
            this.allowsSprintCriticalHits = value;
            return this;
        }

        @Override
        public Builder playsAttackSounds(final boolean value) {
            this.playsAttackSounds = value;
            return this;
        }

        @Override
        public Builder allowsOffhand(final boolean value) {
            this.allowsOffhand = value;
            return this;
        }

        @Override
        public Builder ignoresZeroDamageHits(final boolean value) {
            this.ignoresZeroDamageHits = value;
            return this;
        }

        @Override
        public Builder jumpResetsVerticalVelocity(final boolean value) {
            this.jumpResetsVerticalVelocity = value;
            return this;
        }

        @Override
        public Builder ascentResetsFallDistance(final boolean value) {
            this.ascentResetsFallDistance = value;
            return this;
        }

        @Override
        public Builder negligibleMovementThreshold(final double value) {
            this.negligibleMovementThreshold = value;
            return this;
        }

        @Override
        public Builder regenerationExhaustion(final float value) {
            this.regenerationExhaustion = value;
            return this;
        }

        @Override
        public Builder criticalDamageMultiplier(final float value) {
            this.criticalDamageMultiplier = value;
            return this;
        }

        @Override
        public Builder invulnerabilityTicks(final int value) {
            this.invulnerabilityTicks = value;
            return this;
        }

        @Override
        public Builder maxFireTicksPerContact(final int value) {
            this.maxFireTicksPerContact = value;
            return this;
        }

        @Override
        public SeleniumCombatProfile build() {
            return new SeleniumCombatProfile(this);
        }

    }

}
