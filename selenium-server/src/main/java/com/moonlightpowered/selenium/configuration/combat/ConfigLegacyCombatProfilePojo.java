package com.moonlightpowered.selenium.configuration.combat;

import com.moonlightpowered.selenium.configuration.IDialogEditable;
import com.moonlightpowered.selenium.configuration.combat.knockback.LegacyKnockbackProperties;
import com.moonlightpowered.selenium.configuration.combat.projectile.ProjectileProperties;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import com.moonlightpowered.selenium.configuration.misc.ConfigInfo;
import com.moonlightpowered.selenium.combat.CombatType;
import io.papermc.paper.registry.data.dialog.DialogBase;
import net.kyori.adventure.text.Component;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.NullMarked;
import java.util.List;

@NullMarked
public class ConfigLegacyCombatProfilePojo extends ConfigurablePojo<ConfigLegacyCombatProfilePojo> implements IDialogEditable {

    @Section("info")
    public ConfigInfo info = new ConfigInfo("1.0");

    @Section("details")
    public CombatProfileProperties details = new CombatProfileProperties("Vanilla", CombatType.LEGACY);

    @Section("global")
    public Global global = new Global();
    public static class Global {

        @Comment("Should the player velocity be added to the projectile's velocity")
        @Key("projectiles-inherit-velocity")
        public boolean projectilesInheritVelocity = false;

        @Comment("Should the player stop sprinting after landing a hit")
        @Key("interrupts-sprint-on-hit")
        public boolean interruptsSprintOnHit = true;

        @Comment("Should the player be able to exploit MC-28289")
        @Key("can-attribute-swap")
        public boolean canAttributeSwap = true;

        @Comment("Should the player get a regeneration bonus when gaining saturation")
        @Key("can-regenerate-on-saturation")
        public boolean canRegenerateOnSaturation = false;

        @Comment("Should the player be able to land critical hits while sprinting")
        @Key("can-sprint-crit")
        public boolean canSprintCrit = true;

        @Comment("Should the player be able to emit sounds when attacking")
        @Key("can-emit-attack-sounds")
        public boolean canEmitAttackSounds = false;

        @Comment("Should the player be able to use their offhand")
        @Key("can-use-offhand")
        public boolean canUseOffhand = false;

        @Comment("Should the player be able to ignore zero damage")
        @Key("can-ignore-zero-damage")
        public boolean canIgnoreZeroDamage = false;

        @Comment("Should jumping be able to trim vertical movement")
        @Key("can-jump-trim-movement")
        public boolean canJumpTrimMovement = true;

        @Comment("Distance the player should be able to interact with other entities")
        @Key("entity-interaction-range")
        public double entityInteractionRange = 3.1D;

        @Comment("Multiplier to apply to an entity's speed when it lands a hit while sprinting")
        @Key("sprint-hit-speed-multiplier")
        public double sprintHitSpeedMultiplier = 0.6D;

        @Comment("Per axis movement below which it will be considered negligible")
        @Key("movement-sensitivity")
        public double movementSensitivity = 0.005D;

        @Comment("Exhaustion the player should experience when naturally regenerating health")
        @Key("regeneration-exhaustion")
        public float regenerationExhaustion = 3.0F;

        @Comment("Damage multiplier to apply when landing a critical hit")
        @Key("critical-multiplier")
        public float criticalMultiplier = 1.5F;

        @Comment("Knockback multiplier to apply when landing a hit while sprinting")
        @Key("knockback-extra-multiplier")
        public float knockbackExtraMultiplier = 1.0F;

        @Comment("Ticks the player should be invulnerable after being hit")
        @Key("invulnerability-ticks")
        public int invulnerabilityTicks = 20;

        @Comment("Fire ticks that will be added when in contact with fire, randomly between 1 and this value")
        @Key("fire-ticks-increment")
        public int fireTicksIncrement = 1;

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

        @Comment("Should pearls spawn endermites when landing")
        @Key("can-spawn-endermite")
        public boolean canSpawnEndermite = true;

        @Comment("Damage to deal to the owner when landing")
        @Key("owner-damage")
        public float ownerDamage = 5.0F;

        @Comment("Damage to deal to the entity it hits")
        @Key("target-damage")
        public float targetDamage = 0.0F;

    }




    @Override
    public DialogBase getEditDialogPrompt() {
        return DialogBase.builder(Component.text(""))
            .body(List.of())
            .inputs(List.of())
            .canCloseWithEscape(true)
            .build();
    }

    @Override
    public void setFromEditDialogPayload(final CompoundTag tag) {
    }

    @Override
    public net.kyori.adventure.key.Key getEditDialogConfirmationKey() {
        return net.kyori.adventure.key.Key.key("moonlight", "profile_legacy/edit/confirm");
    }

    @Override
    public net.kyori.adventure.key.Key getEditDialogCancellationKey() {
        return net.kyori.adventure.key.Key.key("moonlight", "profile_legacy/edit/cancel");
    }


}
