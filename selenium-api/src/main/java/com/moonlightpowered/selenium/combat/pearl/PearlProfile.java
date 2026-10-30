package com.moonlightpowered.selenium.combat.pearl;

import org.bukkit.block.BlockType;
import java.util.List;

public interface PearlProfile {

    boolean canSpawnEndermite();

    boolean canClipInsideBlocks();

    boolean canPreserveVelocity();

    // Can diagonal pearls clip

    float getOwnerDamage();

    float getTargetDamage();

    int getTeleportLeniency();

    List<PearlAssistedBlock> getAssistedBlocks();

}
