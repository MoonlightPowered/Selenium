package com.moonlightpowered.selenium.configuration.profile.section;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NullMarked;

/**
 * Modern knockback for a single source
 */
@NullMarked
public class ModernKnockbackSettings {

    @Comment("Knockback applied to every hit")
    @Section("base")
    public Values base = new Values();

    @Comment("Knockback applied separately when sprinting or using the Knockback enchantment")
    @Section("bonus")
    public Values bonus = new Values();

    public static class Values {

        @Comment("Multiplier applied to the attack's knockback power horizontally")
        @Key("horizontal-multiplier")
        public double horizontalMultiplier = 1.0;

        @Comment("Multiplier applied to the attack's knockback power vertically")
        @Key("vertical-multiplier")
        public double verticalMultiplier = 1.0;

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

    }

}
