package com.moonlightpowered.selenium.configuration.profile.section;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NullMarked;

/**
 * Combat settings that don't belong to knockback, projectiles or pearls.
 * <p>
 * Field defaults are the 1.8 values, modern profiles override them in their constructor.
 */
@NullMarked
public class GeneralSection {

    @Comment("Damage multiplier applied when landing a critical hit")
    @Key("critical-damage-multiplier")
    public float criticalDamageMultiplier = 1.5F;

    @Comment("Should players be able to land critical hits while sprinting")
    @Key("allow-sprint-critical-hits")
    public boolean allowSprintCriticalHits = true;

    @Comment("Should players stop sprinting after landing a hit")
    @Key("stop-sprinting-on-hit")
    public boolean stopSprintingOnHit = true;

    @Comment("Should the extra vertical multiply the existent power or be a constant")
    @Key("constant-extra-vertical")
    public boolean constantExtraVertical = true;

    @Comment("Multiplier applied to the attacker's horizontal velocity after landing a hit while sprinting")
    @Key("sprint-hit-attacker-velocity-multiplier")
    public double sprintHitAttackerVelocityMultiplier = 0.6D;

    @Comment("Extra knockback power added when landing a hit while sprinting")
    @Key("sprint-extra-knockback")
    public float sprintExtraKnockback = 1.0F;

    @Comment("Friction applied when ")
    @Key("enchantment-knockback-friction")
    public float enchantmentKnockbackFriction = 1.0F;

    @Comment("Should attacks play the sweep, crit, strong and weak attack sounds")
    @Key("play-attack-sounds")
    public boolean playAttackSounds = false;

    @Comment("Distance from which players can hit and interact with other entities")
    @Key("entity-interaction-range")
    public double entityInteractionRange = 3.1D;

    @Comment("Ticks an entity can't be damaged again after being hit")
    @Key("invulnerability-ticks")
    public int invulnerabilityTicks = 20;

    @Comment("Should hits that deal no damage be ignored completely, without hurt animation or knockback")
    @Key("ignore-zero-damage-hits")
    public boolean ignoreZeroDamageHits = false;

    @Comment("Fire ticks added when in contact with fire, randomly between 1 and this value")
    @Key("max-fire-ticks-per-contact")
    public int maxFireTicksPerContact = 1;

    @Section("movement")
    public Movement movement = new Movement();
    public static class Movement {

        @Comment({
            "Should jumping set the vertical velocity to the jump velocity, even if it was higher before",
            "When disabled, jumping right after being knocked back keeps the higher velocity"
        })
        @Key("jump-resets-vertical-velocity")
        public boolean jumpResetsVerticalVelocity = true;

        @Comment("Velocity per axis below which movement is considered negligible and gets reset to 0")
        @Key("negligible-movement-threshold")
        public double negligibleMovementThreshold = 0.005D;

    }

    @Section("regeneration")
    public Regeneration regeneration = new Regeneration();
    public static class Regeneration {

        @Comment("Should players regenerate health faster while their hunger bar is full and they have saturation")
        @Key("saturation-boost")
        public boolean saturationBoost = false;

        @Comment("Exhaustion players get when naturally regenerating health")
        @Key("exhaustion")
        public float exhaustion = 3.0F;

    }

    @Section("items")
    public Items items = new Items();
    public static class Items {

        @Comment("Should players be able to use their offhand")
        @Key("allow-offhand")
        public boolean allowOffhand = false;

        @Comment({
            "Should players be able to swap attributes between items",
            "Hitting right after switching items uses the attributes of the previous item (MC-28289)"
        })
        @Key("allow-attribute-swapping")
        public boolean allowAttributeSwapping = true;

    }

}
