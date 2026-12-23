package com.moonlightpowered.selenium.combat.pearl;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NullMarked;
import java.util.Collection;
import java.util.List;
import java.util.OptionalInt;

@NullMarked
public final class SeleniumPearlProfile implements PearlProfile {

    private static final int REQUIRES_FLOOR = -1;

    private final boolean spawnsEndermites;
    private final boolean allowsClippingIntoBlocks;
    private final boolean keepsVelocityAfterTeleport;
    private final float throwerDamage;
    private final float hitEntityDamage;
    private final boolean allowsChainTeleport;
    private final int chainTeleportMaxDistance;
    private final int chainTeleportMaxDrop;
    private final ChainLanding chainTeleportLanding;
    private final List<PearlAssistedBlock> assistedBlocks;
    private final List<PearlAssistedBlock> assistedTags;

    private SeleniumPearlProfile(final Builder builder) {
        this.spawnsEndermites = builder.spawnsEndermites;
        this.allowsClippingIntoBlocks = builder.allowsClippingIntoBlocks;
        this.keepsVelocityAfterTeleport = builder.keepsVelocityAfterTeleport;
        this.throwerDamage = builder.throwerDamage;
        this.hitEntityDamage = builder.hitEntityDamage;
        this.allowsChainTeleport = builder.allowsChainTeleport;
        this.chainTeleportMaxDistance = builder.chainTeleportMaxDistance;
        this.chainTeleportMaxDrop = builder.chainTeleportMaxDrop;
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
    public boolean allowsChainTeleport() {
        return this.allowsChainTeleport;
    }

    @Override
    public int chainTeleportMaxDistance() {
        return this.chainTeleportMaxDistance;
    }

    @Override
    public OptionalInt chainTeleportMaxDrop() {
        return this.chainTeleportMaxDrop == REQUIRES_FLOOR ? OptionalInt.empty() : OptionalInt.of(this.chainTeleportMaxDrop);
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
        private boolean allowsChainTeleport = false;
        private int chainTeleportMaxDistance = 3;
        private int chainTeleportMaxDrop = 0;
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
            this.allowsChainTeleport = other.allowsChainTeleport();
            this.chainTeleportMaxDistance = other.chainTeleportMaxDistance();
            this.chainTeleportMaxDrop = other.chainTeleportMaxDrop().orElse(REQUIRES_FLOOR);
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
        public Builder allowsChainTeleport(final boolean value) {
            this.allowsChainTeleport = value;
            return this;
        }

        @Override
        public Builder chainTeleportMaxDistance(final int value) {
            this.chainTeleportMaxDistance = value;
            return this;
        }

        @Override
        public Builder chainTeleportMaxDrop(final int value) {
            Preconditions.checkArgument(value >= 0, "The max drop cannot be negative: %s", value);
            this.chainTeleportMaxDrop = value;
            return this;
        }

        @Override
        public Builder chainTeleportRequiresFloor() {
            this.chainTeleportMaxDrop = REQUIRES_FLOOR;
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
