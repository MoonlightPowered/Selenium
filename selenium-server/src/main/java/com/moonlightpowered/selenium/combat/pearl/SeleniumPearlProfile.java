package com.moonlightpowered.selenium.combat.pearl;

import org.jspecify.annotations.NullMarked;
import java.util.Collection;
import java.util.List;

@NullMarked
public final class SeleniumPearlProfile implements PearlProfile {

    private final boolean spawnsEndermites;
    private final boolean allowsClippingIntoBlocks;
    private final boolean keepsVelocityAfterTeleport;
    private final float throwerDamage;
    private final float hitEntityDamage;
    private final int chainTeleportMaxDistance;
    private final ChainLanding chainTeleportLanding;
    private final List<PearlAssistedBlock> assistedBlocks;
    private final List<PearlAssistedBlock> assistedTags;

    private SeleniumPearlProfile(final Builder builder) {
        this.spawnsEndermites = builder.spawnsEndermites;
        this.allowsClippingIntoBlocks = builder.allowsClippingIntoBlocks;
        this.keepsVelocityAfterTeleport = builder.keepsVelocityAfterTeleport;
        this.throwerDamage = builder.throwerDamage;
        this.hitEntityDamage = builder.hitEntityDamage;
        this.chainTeleportMaxDistance = builder.chainTeleportMaxDistance;
        this.chainTeleportLanding = builder.chainTeleportLanding;
        this.assistedBlocks = List.copyOf(builder.assistedBlocks);
        this.assistedTags = List.copyOf(builder.assistedTags);
    }

    @Override
    public boolean spawnsEndermites() {
        return this.spawnsEndermites;
    }

    @Override
    public boolean allowsClippingIntoBlocks() {
        return this.allowsClippingIntoBlocks;
    }

    @Override
    public boolean keepsVelocityAfterTeleport() {
        return this.keepsVelocityAfterTeleport;
    }

    @Override
    public float throwerDamage() {
        return this.throwerDamage;
    }

    @Override
    public float hitEntityDamage() {
        return this.hitEntityDamage;
    }

    @Override
    public int chainTeleportMaxDistance() {
        return this.chainTeleportMaxDistance;
    }

    @Override
    public ChainLanding chainTeleportLanding() {
        return this.chainTeleportLanding;
    }

    @Override
    public List<PearlAssistedBlock> assistedBlocks() {
        return this.assistedBlocks;
    }

    @Override
    public List<PearlAssistedBlock> assistedTags() {
        return this.assistedTags;
    }

    public static final class Builder implements PearlProfile.Builder {

        private boolean spawnsEndermites = true;
        private boolean allowsClippingIntoBlocks = true;
        private boolean keepsVelocityAfterTeleport = false;
        private float throwerDamage = 5.0F;
        private float hitEntityDamage = 0.0F;
        private int chainTeleportMaxDistance = 0;
        private ChainLanding chainTeleportLanding = ChainLanding.BEYOND_BLOCK_UNOBSTRUCTED;
        private List<PearlAssistedBlock> assistedBlocks = List.of();
        private List<PearlAssistedBlock> assistedTags = List.of();

        public Builder() {
        }

        public Builder(final PearlProfile other) {
            this.spawnsEndermites = other.spawnsEndermites();
            this.allowsClippingIntoBlocks = other.allowsClippingIntoBlocks();
            this.keepsVelocityAfterTeleport = other.keepsVelocityAfterTeleport();
            this.throwerDamage = other.throwerDamage();
            this.hitEntityDamage = other.hitEntityDamage();
            this.chainTeleportMaxDistance = other.chainTeleportMaxDistance();
            this.chainTeleportLanding = other.chainTeleportLanding();
            this.assistedBlocks = List.copyOf(other.assistedBlocks());
            this.assistedTags = List.copyOf(other.assistedTags());
        }

        @Override
        public Builder spawnsEndermites(final boolean value) {
            this.spawnsEndermites = value;
            return this;
        }

        @Override
        public Builder allowsClippingIntoBlocks(final boolean value) {
            this.allowsClippingIntoBlocks = value;
            return this;
        }

        @Override
        public Builder keepsVelocityAfterTeleport(final boolean value) {
            this.keepsVelocityAfterTeleport = value;
            return this;
        }

        @Override
        public Builder throwerDamage(final float value) {
            this.throwerDamage = value;
            return this;
        }

        @Override
        public Builder hitEntityDamage(final float value) {
            this.hitEntityDamage = value;
            return this;
        }

        @Override
        public Builder chainTeleportMaxDistance(final int value) {
            this.chainTeleportMaxDistance = value;
            return this;
        }

        @Override
        public Builder chainTeleportLanding(final ChainLanding value) {
            this.chainTeleportLanding = value;
            return this;
        }

        @Override
        public Builder assistedBlocks(final Collection<PearlAssistedBlock> blocks) {
            this.assistedBlocks = List.copyOf(blocks);
            return this;
        }

        @Override
        public Builder assistedTags(final Collection<PearlAssistedBlock> tags) {
            this.assistedTags = List.copyOf(tags);
            return this;
        }

        public SeleniumPearlProfile build() {
            return new SeleniumPearlProfile(this);
        }

    }

}
