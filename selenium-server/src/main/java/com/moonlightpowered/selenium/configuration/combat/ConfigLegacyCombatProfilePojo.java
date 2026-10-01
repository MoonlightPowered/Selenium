package com.moonlightpowered.selenium.configuration.combat;

import com.moonlightpowered.selenium.configuration.combat.knockback.LegacyKnockbackProperties;
import com.moonlightpowered.selenium.configuration.combat.projectile.ProjectileProperties;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import com.moonlightpowered.selenium.configuration.misc.ConfigInfo;
import com.moonlightpowered.selenium.combat.CombatType;

public class ConfigLegacyCombatProfilePojo extends ConfigurablePojo<ConfigLegacyCombatProfilePojo> {

    @Section("info")
    public ConfigInfo info = new ConfigInfo("1.0");

    @Section("details")
    public CombatProfileProperties details = new CombatProfileProperties("Vanilla", CombatType.LEGACY);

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

        @Key("can-sprint-crit")
        public boolean canSprintCrit = true;

        @Key("can-emit-attack-sounds")
        public boolean canEmitAttackSounds = false;

        @Key("can-use-offhand")
        public boolean canUseOffhand = false;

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

    @Section("projectile")
    public Projectile projectile = new Projectile();
    public static class Projectile {

        @Section("arrow")
        public ProjectileProperties arrow = new ProjectileProperties(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F);

        @Section("spectral-arrow")
        public ProjectileProperties spectralArrow = new ProjectileProperties(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F);

        @Section("trident")
        public ProjectileProperties trident = new ProjectileProperties(3.0F, 0.05, 0.99F, 0.99F, 0.0F, 0.0F, 1.0F);

        @Section("thrown-potion")
        public ProjectileProperties thrownPotion = new ProjectileProperties(0.5F, 0.05, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F);

        @Section("snowball")
        public ProjectileProperties snowball = new ProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F);

        @Section("egg")
        public ProjectileProperties egg = new ProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F);

        @Section("enderpearl")
        public ProjectileProperties enderpearl = new ProjectileProperties(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F);

        @Section("experience-bottle")
        public ProjectileProperties experienceBottle = new ProjectileProperties(0.7F, 0.07, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F);

    }

    @Section("pearl")
    public Pearl pearl = new Pearl();
    public static class Pearl {

        @Key("can-spawn-endermite")
        public boolean canSpawnEndermite = true;

        @Key("owner-damage")
        public float ownerDamage = 5.0F;

        @Key("target-damage")
        public float targetDamage = 0.0F;

    }




}
