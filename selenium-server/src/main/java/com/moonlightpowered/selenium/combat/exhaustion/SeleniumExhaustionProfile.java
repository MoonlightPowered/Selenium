package com.moonlightpowered.selenium.combat.exhaustion;

import org.jspecify.annotations.NullMarked;

@NullMarked
public final class SeleniumExhaustionProfile implements ExhaustionProfile {

    private final float attack;
    private final float damage;
    private final float jump;
    private final float sprintJump;
    private final float sprint;
    private final float walk;
    private final float swim;
    private final float hunger;

    private SeleniumExhaustionProfile(final Builder builder) {
        this.attack = builder.attack;
        this.damage = builder.damage;
        this.jump = builder.jump;
        this.sprintJump = builder.sprintJump;
        this.sprint = builder.sprint;
        this.walk = builder.walk;
        this.swim = builder.swim;
        this.hunger = builder.hunger;
    }

    @Override
    public float attack() {
        return this.attack;
    }

    @Override
    public float damage() {
        return this.damage;
    }

    @Override
    public float jump() {
        return this.jump;
    }

    @Override
    public float sprintJump() {
        return this.sprintJump;
    }

    @Override
    public float sprint() {
        return this.sprint;
    }

    @Override
    public float walk() {
        return this.walk;
    }

    @Override
    public float swim() {
        return this.swim;
    }

    @Override
    public float hunger() {
        return this.hunger;
    }

    public static final class Builder implements ExhaustionProfile.Builder {

        private float attack = 0.3F;
        private float damage = 3.0F;
        private float jump = 0.2F;
        private float sprintJump = 0.8F;
        private float sprint = 0.099999994F;
        private float walk = 0.01F;
        private float swim = 0.015F;
        private float hunger = 0.025F;

        public Builder() {
        }

        public Builder(final ExhaustionProfile other) {
            this.attack = other.attack();
            this.damage = other.damage();
            this.jump = other.jump();
            this.sprintJump = other.sprintJump();
            this.sprint = other.sprint();
            this.walk = other.walk();
            this.swim = other.swim();
            this.hunger = other.hunger();
        }

        @Override
        public Builder attack(final float value) {
            this.attack = value;
            return this;
        }

        @Override
        public Builder damage(final float value) {
            this.damage = value;
            return this;
        }

        @Override
        public Builder jump(final float value) {
            this.jump = value;
            return this;
        }

        @Override
        public Builder sprintJump(final float value) {
            this.sprintJump = value;
            return this;
        }

        @Override
        public Builder sprint(final float value) {
            this.sprint = value;
            return this;
        }

        @Override
        public Builder walk(final float value) {
            this.walk = value;
            return this;
        }

        @Override
        public Builder swim(final float value) {
            this.swim = value;
            return this;
        }

        @Override
        public Builder hunger(final float value) {
            this.hunger = value;
            return this;
        }

        public SeleniumExhaustionProfile build() {
            return new SeleniumExhaustionProfile(this);
        }

    }

}
