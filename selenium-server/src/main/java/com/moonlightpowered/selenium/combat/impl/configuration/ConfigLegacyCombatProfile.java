package com.moonlightpowered.selenium.combat.impl.configuration;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.configuration.combat.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenium.configuration.IConfigReloadable;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.impl.configuration.knockback.ConfigLegacyKnockbackProfile;
import com.moonlightpowered.selenium.combat.impl.configuration.pearl.ConfigPearlProfile;
import com.moonlightpowered.selenium.combat.impl.configuration.projectile.ConfigProjectileProfile;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigLegacyCombatProfile implements CombatProfile<ConfigLegacyKnockbackProfile, ConfigProjectileProfile, ConfigPearlProfile>, IConfigReloadable {

    private final ConfigLegacyCombatProfilePojo pojo;
    private final ConfigLegacyKnockbackProfile knockback;
    private final ConfigProjectileProfile projectile;
    private final ConfigPearlProfile pearl;

    private final Key key;

    public ConfigLegacyCombatProfile(final Key key, final ConfigLegacyCombatProfilePojo pojo) {
        this.key = key;
        this.pojo = pojo;

        this.knockback = new ConfigLegacyKnockbackProfile(this.pojo);
        this.projectile = new ConfigProjectileProfile(this.pojo);
        this.pearl = new ConfigPearlProfile(this.pojo);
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
    public String getDisplayName() {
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
    public ConfigProjectileProfile getProjectile() {
        return this.projectile;
    }

    @Override
    public ConfigPearlProfile getPearl() {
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
    public double getEntityInteractionRange() {
        return this.pojo.global.entityInteractionRange;
    }

    @Override
    public double getSprintHitSpeedMultiplier() {
        return this.pojo.global.sprintHitSpeedMultiplier;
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

}
