package com.moonlightpowered.selenium.combat.impl.configuration;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.configuration.combat.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenium.configuration.IConfigReloadable;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.impl.configuration.knockback.ConfigLegacyKnockbackProfile;
import com.moonlightpowered.selenium.combat.impl.configuration.pearl.ConfigLegacyPearlProfile;
import com.moonlightpowered.selenium.combat.impl.configuration.projectile.ConfigLegacyProjectileProfile;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigLegacyCombatProfile implements CombatProfile<ConfigLegacyKnockbackProfile, ConfigLegacyProjectileProfile, ConfigLegacyPearlProfile>, IConfigReloadable {

    private final ConfigLegacyCombatProfilePojo pojo;
    private final ConfigLegacyKnockbackProfile knockback;
    private final ConfigLegacyProjectileProfile projectile;
    private final ConfigLegacyPearlProfile pearl;

    private final Key key;

    public ConfigLegacyCombatProfile(final Key key, final ConfigLegacyCombatProfilePojo pojo) {
        this.key = key;
        this.pojo = pojo;

        this.knockback = new ConfigLegacyKnockbackProfile(this.pojo);
        this.projectile = new ConfigLegacyProjectileProfile(this.pojo);
        this.pearl = new ConfigLegacyPearlProfile(this.pojo);
    }

    @Override
    public void reload() {
        this.knockback.reload();
        this.projectile.reload();
        this.pearl.reload();
    }

    @Override
    public Key getKey() {
        return this.key;
    }

    @Override
    public Component getDisplayName() {
        return this.pojo.details.getDisplayName();
    }

    @Override
    public CombatType getCombatType() {
        return this.pojo.details.getType();
    }

    @Override
    public ConfigLegacyKnockbackProfile getKnockback() {
        return this.knockback;
    }

    @Override
    public ConfigLegacyProjectileProfile getProjectile() {
        return this.projectile;
    }

    @Override
    public ConfigLegacyPearlProfile getPearl() {
        return this.pearl;
    }

    @Override
    public boolean projectilesInheritVelocity() {
        return this.pojo.global.projectilesInheritVelocity;
    }

    @Override
    public boolean interruptsSprintOnHit() {
        return this.pojo.global.interruptsSprintOnHit;
    }

    @Override
    public boolean canAttributeSwap() {
        return this.pojo.global.canAttributeSwap;
    }

    @Override
    public boolean canRegenerateOnSaturation() {
        return this.pojo.global.canRegenerateOnSaturation;
    }

    @Override
    public boolean canSprintCrit() {
        return this.pojo.global.canSprintCrit;
    }

    @Override
    public boolean canEmitAttackSounds() {
        return this.pojo.global.canEmitAttackSounds;
    }

    @Override
    public boolean canUseOffhand() {
        return this.pojo.global.canUseOffhand;
    }

    @Override
    public boolean canIgnoreZeroDamage() {
        return this.pojo.global.canIgnoreZeroDamage;
    }

    @Override
    public boolean canJumpTrimMovement() {
        return this.pojo.global.canJumpTrimMovement;
    }

    @Override
    public double getEntityInteractionRange() {
        return this.pojo.global.entityInteractionRange;
    }

    @Override
    public double getSprintHitSpeedMultiplier() {
        return this.pojo.global.sprintHitSpeedMultiplier;
    }

    @Override
    public double getMovementSensitivity() {
        return this.pojo.global.movementSensitivity;
    }

    @Override
    public float getRegenerationExhaustion() {
        return this.pojo.global.regenerationExhaustion;
    }

    @Override
    public float getCriticalMultiplier() {
        return this.pojo.global.criticalMultiplier;
    }

    @Override
    public float getKnockbackExtraMultiplier() {
        return this.pojo.global.knockbackExtraMultiplier;
    }

    @Override
    public int getInvulnerabilityTicks() {
        return this.pojo.global.invulnerabilityTicks;
    }

    @Override
    public int getFireTicksIncrement() {
        return this.pojo.global.fireTicksIncrement;
    }

}
