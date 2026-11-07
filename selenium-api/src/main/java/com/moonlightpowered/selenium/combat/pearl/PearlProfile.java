package com.moonlightpowered.selenium.combat.pearl;

import org.jspecify.annotations.NullMarked;
import java.util.List;

@NullMarked
public interface PearlProfile {

    boolean spawnsEndermites();

    boolean allowsClippingIntoBlocks();

    boolean keepsVelocityAfterTeleport();

    float getOwnerDamage();

    float getTargetDamage();

    int getChainTeleportMaxDistance();

    List<PearlAssistedBlock> getAssistedBlocks();

    List<PearlAssistedBlock> getAssistedTags();

}
