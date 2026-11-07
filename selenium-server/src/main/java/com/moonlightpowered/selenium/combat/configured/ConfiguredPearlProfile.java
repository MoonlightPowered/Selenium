package com.moonlightpowered.selenium.combat.configured;

import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfig;
import com.moonlightpowered.selenium.configuration.profile.section.PearlSection;
import org.jspecify.annotations.NullMarked;
import java.util.List;

/**
 * Pearl profile reading from the pearls section of a {@link CombatProfileConfig}
 */
@NullMarked
public class ConfiguredPearlProfile implements PearlProfile {

    private final CombatProfileConfig<?> config;

    public ConfiguredPearlProfile(final CombatProfileConfig<?> config) {
        this.config = config;
    }

    private PearlSection pearls() {
        return this.config.pearls;
    }

    @Override
    public boolean spawnsEndermites() {
        return this.pearls().spawnEndermites;
    }

    @Override
    public boolean allowsClippingIntoBlocks() {
        return this.pearls().allowClippingIntoBlocks;
    }

    @Override
    public boolean keepsVelocityAfterTeleport() {
        return this.pearls().keepVelocityAfterTeleport;
    }

    @Override
    public float getOwnerDamage() {
        return this.pearls().throwerDamage;
    }

    @Override
    public float getTargetDamage() {
        return this.pearls().hitEntityDamage;
    }

    @Override
    public int getChainTeleportMaxDistance() {
        return this.pearls().chainTeleportMaxDistance;
    }

    @Override
    public List<PearlAssistedBlock> getAssistedBlocks() {
        return this.pearls().getResolvedBlocks();
    }

    @Override
    public List<PearlAssistedBlock> getAssistedTags() {
        return this.pearls().getResolvedTags();
    }

}
