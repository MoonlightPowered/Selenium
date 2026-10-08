package com.moonlightpowered.selenium.combat.impl.configuration.pearl;

import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.configuration.combat.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenium.configuration.IConfigReloadable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigLegacyPearlProfile implements PearlProfile, IConfigReloadable {

    private final ConfigLegacyCombatProfilePojo pojo;

    public ConfigLegacyPearlProfile(final ConfigLegacyCombatProfilePojo pojo) {
        this.pojo = pojo;
    }

    @Override
    public void reload() {
    }

    @Override
    public boolean canSpawnEndermite() {
        return this.pojo.pearl.canSpawnEndermite;
    }

    @Override
    public float getOwnerDamage() {
        return this.pojo.pearl.ownerDamage;
    }

    @Override
    public float getTargetDamage() {
        return this.pojo.pearl.targetDamage;
    }

}
