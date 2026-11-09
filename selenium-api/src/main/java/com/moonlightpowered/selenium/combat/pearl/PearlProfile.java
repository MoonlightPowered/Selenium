package com.moonlightpowered.selenium.combat.pearl;

import org.jspecify.annotations.NullMarked;
import java.util.List;

/**
 * Defines how pearls will behave on impact
 */
@NullMarked
public interface PearlProfile {

    boolean spawnsEndermites();

    boolean allowsClippingIntoBlocks();

    boolean keepsVelocityAfterTeleport();

    float ownerDamage();

    float targetDamage();

    int chainTeleportMaxDistance();

    List<PearlAssistedBlock> assistedBlocks();

    List<PearlAssistedBlock> assistedTags();

}
