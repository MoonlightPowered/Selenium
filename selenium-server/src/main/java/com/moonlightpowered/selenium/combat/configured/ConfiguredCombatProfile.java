package com.moonlightpowered.selenium.combat.configured;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfig;
import com.moonlightpowered.selenium.configuration.profile.section.GeneralSection;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfiguredCombatProfile implements CombatProfile {

    private final Key key;
    private final CombatProfileConfig<?> config;
    private final KnockbackProfile knockback;
    private final ConfiguredProjectileProfile projectile;
    private final ConfiguredPearlProfile pearl;

    public ConfiguredCombatProfile(final Key key, final CombatProfileConfig<?> config, final KnockbackProfile knockback) {
        this.key = key;
        this.config = config;
        this.knockback = knockback;
        this.projectile = new ConfiguredProjectileProfile(config);
        this.pearl = new ConfiguredPearlProfile(config);
    }

    public CombatProfileConfig<?> getConfig() {
        return this.config;
    }

    private GeneralSection general() {
        return this.config.general;
    }

    @Override
    public Key key() {
        return this.key;
    }

    @Override
    public Component getDisplayName() {
        final Component name = this.config.details.getDisplayName();
        return name == Component.empty() ? Component.text(key.asString()) : name;
    }

    @Override
    public KnockbackProfile getKnockback() {
        return this.knockback;
    }

    @Override
    public ConfiguredProjectileProfile getProjectile() {
        return this.projectile;
    }

    @Override
    public ConfiguredPearlProfile getPearl() {
        return this.pearl;
    }

    @Override
    public boolean projectilesInheritVelocity() {
        return this.config.projectiles.inheritShooterVelocity;
    }

    @Override
    public boolean stopsSprintingOnHit() {
        return this.general().stopSprintingOnHit;
    }

    @Override
    public boolean allowsAttributeSwapping() {
        return this.general().items.allowAttributeSwapping;
    }

    @Override
    public boolean hasSaturationBoost() {
        return this.general().regeneration.saturationBoost;
    }

    @Override
    public boolean allowsSprintCriticalHits() {
        return this.general().allowSprintCriticalHits;
    }

    @Override
    public boolean playsAttackSounds() {
        return this.general().playAttackSounds;
    }

    @Override
    public boolean allowsOffhand() {
        return this.general().items.allowOffhand;
    }

    @Override
    public boolean ignoresZeroDamageHits() {
        return this.general().ignoreZeroDamageHits;
    }

    @Override
    public boolean jumpResetsVerticalVelocity() {
        return this.general().movement.jumpResetsVerticalVelocity;
    }

    @Override
    public double getEntityInteractionRange() {
        return this.general().entityInteractionRange;
    }

    @Override
    public double getSprintHitAttackerVelocityMultiplier() {
        return this.general().sprintHitAttackerVelocityMultiplier;
    }

    @Override
    public double getNegligibleMovementThreshold() {
        return this.general().movement.negligibleMovementThreshold;
    }

    @Override
    public float getRegenerationExhaustion() {
        return this.general().regeneration.exhaustion;
    }

    @Override
    public float getCriticalDamageMultiplier() {
        return this.general().criticalDamageMultiplier;
    }

    @Override
    public float getSprintExtraKnockback() {
        return this.general().sprintExtraKnockback;
    }

    @Override
    public float getEnchantmentKnockbackFriction() {
        return this.general().enchantmentKnockbackFriction;
    }

    @Override
    public int getInvulnerabilityTicks() {
        return this.general().invulnerabilityTicks;
    }

    @Override
    public int getMaxFireTicksPerContact() {
        return this.general().maxFireTicksPerContact;
    }

}
