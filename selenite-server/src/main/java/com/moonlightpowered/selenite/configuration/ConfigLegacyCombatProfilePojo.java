package com.moonlightpowered.selenite.configuration;

import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import com.moonlightpowered.selenite.configuration.combat.LegacyKnockbackProperties;
import com.moonlightpowered.selenite.configuration.combat.ProfileDetails;
import com.moonlightpowered.selenite.configuration.misc.ConfigInfo;
import com.moonlightpowered.selenite.entity.combat.CombatType;

public class ConfigLegacyCombatProfilePojo extends ConfigurablePojo<ConfigLegacyCombatProfilePojo> {

    @Section("info")
    public ConfigInfo info = new ConfigInfo("1.0");

    @Section("details")
    public ProfileDetails details = new ProfileDetails("Vanilla", CombatType.LEGACY);

    @Section("global")
    public Global global = new Global();
    public static class Global {

        @Key("projectiles-inherit-velocity")
        public boolean projectilesInheritVelocity = false;

        @Key("interrupts-sprint-on-hit")
        public boolean interruptsSprintOnHit = true;

        @Key("can-attribute-swap")
        public boolean canAttributeSwap = true;

        @Key("can-regenerate-on-saturation")
        public boolean canRegenerateOnSaturation = false;

        @Key("can-push-entities")
        public boolean canPushEntities = false;

        @Key("entity-interaction-range")
        public double entityInteractionRange = 3.0D;

        @Key("regeneration-exhaustion")
        public float regenerationExhaustion = 3.0F;

        @Key("critical-multiplier")
        public float criticalMultiplier = 1.5F;

        @Key("knockback-extra-multiplier")
        public float knockbackExtraMultiplier = 1.0F;

        @Key("invulnerability-ticks")
        public int invulnerabilityTicks = 20;

    }

    @Section("knockback")
    public Knockback knockback = new Knockback();
    public static class Knockback {

        @Section("melee")
        public LegacyKnockbackProperties melee = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

        @Section("fishing-hook")
        public LegacyKnockbackProperties fishingHook = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

        @Section("snowball")
        public LegacyKnockbackProperties snowball = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

        @Section("egg")
        public LegacyKnockbackProperties egg = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

        @Section("enderpearl")
        public LegacyKnockbackProperties enderpearl = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

        @Section("arrow")
        public LegacyKnockbackProperties arrow = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

        @Section("spectral-arrow")
        public LegacyKnockbackProperties spectralArrow = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

        @Section("trident")
        public LegacyKnockbackProperties trident = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

        @Section("fallback")
        public LegacyKnockbackProperties fallback = new LegacyKnockbackProperties(0.4, 0.4, 0.4000000059604645, 0.5, 0.1, 2.0, 2.0);

    }




}
