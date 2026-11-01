package com.moonlightpowered.selenium.combat.impl.configuration.pearl;

import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.configuration.combat.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenium.configuration.IConfigReloadable;
import org.jspecify.annotations.NullMarked;
import java.util.List;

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
    public boolean canClipInsideBlocks() {
        return this.pojo.pearl.canClipInsideBlocks;
    }

    @Override
    public boolean canPreserveVelocity() {
        return this.pojo.pearl.canPreserveVelocity;
    }

    @Override
    public float getOwnerDamage() {
        return this.pojo.pearl.ownerDamage;
    }

    @Override
    public float getTargetDamage() {
        return this.pojo.pearl.targetDamage;
    }

    @Override
    public int getTeleportLeniency() {
        return this.pojo.pearl.teleportLeniency;
    }

    @Override
    public List<PearlAssistedBlock> getAssistedBlocks() {
        return this.pojo.pearl.assistedBlocks;
    }

    @Override
    public List<PearlAssistedBlock> getAssistedTags() {
        return this.pojo.pearl.assistedTags;
    }

    @Override
    public List<PearlAssistedBlock> getDiagonalClipAssistedBlocks() {
        return this.pojo.pearl.diagonalClipAssistedBlocks;
    }

}
