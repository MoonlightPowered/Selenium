package com.moonlightpowered.selenium.combat.common.pearl;

import com.moonlightpowered.selenium.combat.pearl.PearlProfile;

public class VanillaPearlProfile implements PearlProfile {

    private final boolean canSpawnEndermite;
    private final float ownerDamage;
    private final float targetDamage;

    public VanillaPearlProfile() {
        this(true, 5.0F, 0.0F);
    }

    protected VanillaPearlProfile(
        final boolean canSpawnEndermite,
        final float ownerDamage,
        final float targetDamage
    ) {
        this.canSpawnEndermite = canSpawnEndermite;
        this.ownerDamage = ownerDamage;
        this.targetDamage = targetDamage;
    }

    @Override
    public boolean canSpawnEndermite() {
        return this.canSpawnEndermite;
    }

    @Override
    public float getOwnerDamage() {
        return this.ownerDamage;
    }

    @Override
    public float getTargetDamage() {
        return this.targetDamage;
    }

}
