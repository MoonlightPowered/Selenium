package com.moonlightpowered.selenium.combat.pearl;

import java.util.List;

public interface PearlProfile {

    boolean canSpawnEndermite();

    boolean canClipInsideBlocks();

    boolean canPreserveVelocity();

    float getOwnerDamage();

    float getTargetDamage();

    int getTeleportLeniency();

    List<PearlAssistedBlock> getAssistedBlocks();

    List<PearlAssistedBlock> getAssistedTags();

    List<PearlAssistedBlock> getDiagonalClipAssistedBlocks();

}
