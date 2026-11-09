package com.moonlightpowered.selenium.configuration.profile.section;

import com.moonlightpowered.selenium.combat.knockback.KnockbackComponents;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NullMarked;

/**
 * Modern knockback for a single source
 */
@NullMarked
public class ModernKnockbackSettings implements KnockbackComponents {

    @Comment({
        "Knockback applied to every hit",
        "The horizontal and vertical values are the knockback power of the hit"
    })
    @Section("base")
    public Attributes base = new Attributes(0.4, 0.4);

    @Comment({
        "Knockback applied separately when sprinting or using the Knockback enchantment",
        "The horizontal and vertical values are multiplied by the extra knockback power of the attack"
    })
    @Section("extra")
    public Attributes extra = new Attributes(1.0, 1.0);

    public static class Attributes implements KnockbackAttributes {

        @Comment("Horizontal knockback power")
        @Key("horizontal")
        public double horizontal;

        @Comment("Vertical knockback power, only applied while the victim is on the ground")
        @Key("vertical")
        public double vertical;

        @Comment("Maximum vertical velocity the victim can reach")
        @Key("vertical-limit")
        public double verticalLimit = 0.4;

        @Comment({
            "The victim's current horizontal velocity is divided by this before knockback is added",
            "2.0 keeps half of it, 1.0 keeps all of it"
        })
        @Key("horizontal-friction")
        public double horizontalFriction = 2.0;

        @Comment({
            "The victim's current vertical velocity is divided by this before knockback is added",
            "2.0 keeps half of it, 1.0 keeps all of it"
        })
        @Key("vertical-friction")
        public double verticalFriction = 2.0;

        @SuppressWarnings("unused")
        private Attributes() {
        }

        public Attributes(final double horizontal, final double vertical) {
            this.horizontal = horizontal;
            this.vertical = vertical;
        }

        @Override
        public double getHorizontal() {
            return this.horizontal;
        }

        @Override
        public double getVertical() {
            return this.vertical;
        }

        @Override
        public double getVerticalLimit() {
            return this.verticalLimit;
        }

        @Override
        public double getHorizontalFriction() {
            return this.horizontalFriction;
        }

        @Override
        public double getVerticalFriction() {
            return this.verticalFriction;
        }

    }

    @Override
    public KnockbackAttributes getBase() {
        return this.base;
    }

    @Override
    public KnockbackAttributes getExtra() {
        return this.extra;
    }

}
