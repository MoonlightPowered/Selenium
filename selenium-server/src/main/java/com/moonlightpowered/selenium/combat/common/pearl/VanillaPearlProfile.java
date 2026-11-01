package com.moonlightpowered.selenium.combat.common.pearl;

import com.google.common.collect.ImmutableList;
import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import java.util.List;

public class VanillaPearlProfile implements PearlProfile {

    private final boolean canSpawnEndermite;
    private final boolean canClipInsideBlocks;
    private final boolean canPreserveVelocity;
    private final float ownerDamage;
    private final float targetDamage;
    private final int teleportLeniency;
    private final List<PearlAssistedBlock> assistedBlocks;
    private final List<PearlAssistedBlock> assistedTags;
    private final List<PearlAssistedBlock> diagonalClipAssistedBlocks;

    public VanillaPearlProfile() {
        this(
            true,
            true,
            false,
            5.0F,
            0.0F,
            0,
            List.of(),
            List.of(),
            List.of()
        );
    }

    protected VanillaPearlProfile(
        final boolean canSpawnEndermite,
        final boolean canClipInsideBlocks,
        final boolean canPreserveVelocity,
        final float ownerDamage,
        final float targetDamage,
        final int teleportLeniency,
        final List<PearlAssistedBlock> assistedBlocks,
        final List<PearlAssistedBlock> assistedTags,
        final List<PearlAssistedBlock> diagonalClipAssistedBlocks
    ) {
        this.canSpawnEndermite = canSpawnEndermite;
        this.canClipInsideBlocks = canClipInsideBlocks;
        this.canPreserveVelocity = canPreserveVelocity;
        this.ownerDamage = ownerDamage;
        this.targetDamage = targetDamage;
        this.teleportLeniency = teleportLeniency;
        this.assistedBlocks = ImmutableList.copyOf(assistedBlocks);
        this.assistedTags = ImmutableList.copyOf(assistedTags);
        this.diagonalClipAssistedBlocks = ImmutableList.copyOf(diagonalClipAssistedBlocks);
    }

    @Override
    public boolean canSpawnEndermite() {
        return this.canSpawnEndermite;
    }

    @Override
    public boolean canClipInsideBlocks() {
        return this.canClipInsideBlocks;
    }

    @Override
    public boolean canPreserveVelocity() {
        return this.canPreserveVelocity;
    }

    @Override
    public float getOwnerDamage() {
        return this.ownerDamage;
    }

    @Override
    public float getTargetDamage() {
        return this.targetDamage;
    }

    @Override
    public int getTeleportLeniency() {
        return this.teleportLeniency;
    }

    @Override
    public List<PearlAssistedBlock> getAssistedBlocks() {
        return this.assistedBlocks;
    }

    @Override
    public List<PearlAssistedBlock> getAssistedTags() {
        return this.assistedTags;
    }

    @Override
    public List<PearlAssistedBlock> getDiagonalClipAssistedBlocks() {
        return this.diagonalClipAssistedBlocks;
    }

}
