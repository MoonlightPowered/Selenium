package com.moonlightpowered.selenium.combat.knockback;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.EnumMap;
import java.util.Map;

@NullMarked
public final class SeleniumKnockbackProfile<A extends KnockbackAttributes> implements KnockbackProfile<A> {

    private final KnockbackFormula<A> formula;
    private final Map<KnockbackSource, A> attributes;
    private final boolean resetsSprint;
    private final double attackerSlowdown;
    private final double sprintExtraPower;
    private final double enchantmentFriction;

    private SeleniumKnockbackProfile(final Builder<A> builder) {
        this.formula = builder.formula;
        this.attributes = new EnumMap<>(KnockbackSource.class);
        for (final KnockbackSource source : KnockbackSource.values()) {
            this.attributes.put(source, builder.attributes.getOrDefault(source, Preconditions.checkNotNull(builder.defaultAttributes, "No knockback attributes have been set")));
        }
        this.resetsSprint = builder.resetsSprint;
        this.attackerSlowdown = builder.attackerSlowdown;
        this.sprintExtraPower = builder.sprintExtraPower;
        this.enchantmentFriction = builder.enchantmentFriction;
    }

    @Override
    public KnockbackFormula<A> formula() {
        return this.formula;
    }

    @Override
    public A attributes(final KnockbackSource source) {
        return this.attributes.get(source);
    }

    @Override
    public boolean resetsSprint() {
        return this.resetsSprint;
    }

    @Override
    public double attackerSlowdown() {
        return this.attackerSlowdown;
    }

    @Override
    public double sprintExtraPower() {
        return this.sprintExtraPower;
    }

    @Override
    public double enchantmentFriction() {
        return this.enchantmentFriction;
    }

    public static final class Builder<A extends KnockbackAttributes> implements KnockbackProfile.Builder<A> {

        private final KnockbackFormula<A> formula;
        private final Map<KnockbackSource, A> attributes = new EnumMap<>(KnockbackSource.class);
        private @Nullable A defaultAttributes;
        private boolean resetsSprint = true;
        private double attackerSlowdown = 0.6;
        private double sprintExtraPower = 1.0;
        private double enchantmentFriction = 1.0;

        public Builder(final KnockbackFormula<A> formula) {
            this.formula = formula;
        }

        public Builder<A> rules(final KnockbackProfile<?> other) {
            this.resetsSprint = other.resetsSprint();
            this.attackerSlowdown = other.attackerSlowdown();
            this.sprintExtraPower = other.sprintExtraPower();
            this.enchantmentFriction = other.enchantmentFriction();
            return this;
        }

        @Override
        public Builder<A> attributes(final A attributes) {
            this.defaultAttributes = attributes;
            return this;
        }

        @Override
        public Builder<A> attributes(final KnockbackSource source, final A attributes) {
            this.attributes.put(source, attributes);
            return this;
        }

        @Override
        public Builder<A> resetsSprint(final boolean value) {
            this.resetsSprint = value;
            return this;
        }

        @Override
        public Builder<A> attackerSlowdown(final double value) {
            this.attackerSlowdown = value;
            return this;
        }

        @Override
        public Builder<A> sprintExtraPower(final double value) {
            this.sprintExtraPower = value;
            return this;
        }

        @Override
        public Builder<A> enchantmentFriction(final double value) {
            this.enchantmentFriction = value;
            return this;
        }

        public SeleniumKnockbackProfile<A> build() {
            return new SeleniumKnockbackProfile<>(this);
        }

    }

}
