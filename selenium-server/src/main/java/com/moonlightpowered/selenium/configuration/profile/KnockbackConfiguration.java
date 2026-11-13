package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@NullMarked
@ConfigSerializable
@SuppressWarnings({"FieldMayBeFinal", "FieldCanBeLocal"})
public class KnockbackConfiguration implements KnockbackAttributes {

    @Comment("Horizontal velocity added to the victim on every hit")
    public double horizontal = 0.4;

    @Comment("Vertical velocity added to the victim on every hit")
    public double vertical = 0.4;

    @Comment("Maximum vertical velocity the victim can reach")
    public double verticalLimit = 0.4;

    @Comment("""
        The victim's current horizontal velocity is divided by this before knockback is added
        2.0 keeps half of it, 1.0 keeps all of it""")
    public double horizontalFriction = 2.0;

    @Comment("""
        The victim's current vertical velocity is divided by this before knockback is added
        2.0 keeps half of it, 1.0 keeps all of it""")
    public double verticalFriction = 2.0;

    @Comment("Horizontal velocity added per point of extra knockback power, caused by sprinting or the Knockback enchantment")
    public double extraHorizontal = 0.5;

    @Comment("Vertical velocity added per point of extra knockback power, caused by sprinting or the Knockback enchantment")
    public double extraVertical = 0.1;

    protected KnockbackConfiguration() {
    }

    public KnockbackConfiguration(final KnockbackAttributes attributes) {
        this.horizontal = attributes.horizontal();
        this.vertical = attributes.vertical();
        this.verticalLimit = attributes.verticalLimit();
        this.horizontalFriction = attributes.horizontalFriction();
        this.verticalFriction = attributes.verticalFriction();
        this.extraHorizontal = attributes.extraHorizontal();
        this.extraVertical = attributes.extraVertical();
    }

    @Override
    public double horizontal() {
        return this.horizontal;
    }

    @Override
    public double vertical() {
        return this.vertical;
    }

    @Override
    public double verticalLimit() {
        return this.verticalLimit;
    }

    @Override
    public double horizontalFriction() {
        return this.horizontalFriction;
    }

    @Override
    public double verticalFriction() {
        return this.verticalFriction;
    }

    @Override
    public double extraHorizontal() {
        return this.extraHorizontal;
    }

    @Override
    public double extraVertical() {
        return this.extraVertical;
    }

}
