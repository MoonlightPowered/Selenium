package com.moonlightpowered.selenium.configuration.profile.section;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NullMarked;

/**
 * 1.8 knockback for a single source
 */
@NullMarked
public class LegacyKnockbackSettings {

    @Comment("Knockback applied to every hit")
    @Section("base")
    public Base base = new Base();
    public static class Base {

        @Comment("Horizontal velocity added to the victim")
        @Key("horizontal")
        public double horizontal = 0.4;

        @Comment("Vertical velocity added to the victim")
        @Key("vertical")
        public double vertical = 0.4;

        @Comment("Maximum vertical velocity the victim can reach")
        @Key("vertical-limit")
        public double verticalLimit = 0.4000000059604645;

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

    }

    @Comment("Knockback added on top of the base knockback when sprinting or using the Knockback enchantment")
    @Section("extra")
    public Extra extra = new Extra();
    public static class Extra {

        @Comment("Horizontal velocity added per extra knockback level")
        @Key("horizontal")
        public double horizontal = 0.5;

        @Comment("Vertical velocity added")
        @Key("vertical")
        public double vertical = 0.1;

    }

}
