package com.moonlightpowered.selenium.combat.pearl;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NullMarked;
import java.util.Collection;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

@NullMarked
public final class SeleniumPearlProfile implements PearlProfile {

    private final boolean spawnsEndermites;
    private final boolean allowsClippingIntoBlocks;
    private final boolean allowsCrawlLandings;
    private final boolean keepsVelocityAfterTeleport;
    private final float throwerDamage;
    private final float hitEntityDamage;
    private final boolean allowsChainTeleport;
    private final int chainTeleportMaxDistance;
    private final int chainTeleportMaxDrop;
    private final boolean chainTeleportRequiresFloor;
    private final double chainTeleportMaxThrowerDistance;
    private final boolean chainTeleportIgnoresThrowerDistance;
    private final ChainLanding chainTeleportLanding;
    private final List<PearlAssistedBlock> assistedBlocks;
    private final List<PearlAssistedBlock> assistedTags;

    private SeleniumPearlProfile(final Builder builder) {
        this.spawnsEndermites = builder.spawnsEndermites;
        this.allowsClippingIntoBlocks = builder.allowsClippingIntoBlocks;
        this.allowsCrawlLandings = builder.allowsCrawlLandings;
        this.keepsVelocityAfterTeleport = builder.keepsVelocityAfterTeleport;
        this.throwerDamage = builder.throwerDamage;
        this.hitEntityDamage = builder.hitEntityDamage;
        this.allowsChainTeleport = builder.allowsChainTeleport;
        this.chainTeleportMaxDistance = builder.chainTeleportMaxDistance;
        this.chainTeleportMaxDrop = builder.chainTeleportMaxDrop;
        this.chainTeleportRequiresFloor = builder.chainTeleportRequiresFloor;
        this.chainTeleportMaxThrowerDistance = builder.chainTeleportMaxThrowerDistance;
        this.chainTeleportIgnoresThrowerDistance = builder.chainTeleportIgnoresThrowerDistance;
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
    public boolean allowsCrawlLandings() {
        return this.allowsCrawlLandings;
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
        return this.chainTeleportRequiresFloor ? OptionalInt.empty() : OptionalInt.of(this.chainTeleportMaxDrop);
    }

    @Override
    public OptionalDouble chainTeleportMaxThrowerDistance() {
        return this.chainTeleportIgnoresThrowerDistance ? OptionalDouble.empty() : OptionalDouble.of(this.chainTeleportMaxThrowerDistance);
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
        private boolean allowsCrawlLandings = false;
        private boolean keepsVelocityAfterTeleport = false;
        private float throwerDamage = 5.0F;
        private float hitEntityDamage = 0.0F;
        private boolean allowsChainTeleport = false;
        private int chainTeleportMaxDistance = 3;
        private int chainTeleportMaxDrop = 0;
        private boolean chainTeleportRequiresFloor = true;
        private double chainTeleportMaxThrowerDistance = 5.0;
        private boolean chainTeleportIgnoresThrowerDistance = true;
        private ChainLanding chainTeleportLanding = ChainLanding.BEYOND_BLOCK_UNOBSTRUCTED;
        private List<PearlAssistedBlock> assistedBlocks = List.of();
        private List<PearlAssistedBlock> assistedTags = List.of();

        public Builder() {
        }

        public Builder(final PearlProfile other) {
            this.spawnsEndermites = other.spawnsEndermites();
            this.allowsClippingIntoBlocks = other.allowsClippingIntoBlocks();
            this.allowsCrawlLandings = other.allowsCrawlLandings();
            this.keepsVelocityAfterTeleport = other.keepsVelocityAfterTeleport();
            this.throwerDamage = other.throwerDamage();
            this.hitEntityDamage = other.hitEntityDamage();
            this.allowsChainTeleport = other.allowsChainTeleport();
            this.chainTeleportMaxDistance = other.chainTeleportMaxDistance();
            this.chainTeleportMaxDrop = other.chainTeleportMaxDrop().orElse(0);
            this.chainTeleportRequiresFloor = other.chainTeleportMaxDrop().isEmpty();
            this.chainTeleportMaxThrowerDistance = other.chainTeleportMaxThrowerDistance().orElse(6.0);
            this.chainTeleportIgnoresThrowerDistance = other.chainTeleportMaxThrowerDistance().isEmpty();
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
        public Builder allowsCrawlLandings(final boolean value) {
            this.allowsCrawlLandings = value;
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
            this.chainTeleportRequiresFloor = false;
            return this;
        }

        @Override
        public Builder chainTeleportRequiresFloor() {
            this.chainTeleportRequiresFloor = true;
            return this;
        }

        @Override
        public Builder chainTeleportMaxThrowerDistance(final double value) {
            Preconditions.checkArgument(value >= 0.0, "The max thrower distance cannot be negative: %s", value);
            this.chainTeleportMaxThrowerDistance = value;
            this.chainTeleportIgnoresThrowerDistance = false;
            return this;
        }

        @Override
        public Builder chainTeleportIgnoresThrowerDistance() {
            this.chainTeleportIgnoresThrowerDistance = true;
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
