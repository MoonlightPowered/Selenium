package com.moonlightpowered.selenium.combat.pearl;

import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Endermite;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import java.util.Collection;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * How an {@link EnderPearl} behaves on impact
 */
@NullMarked
@ApiStatus.Experimental
public interface PearlProfile {

    /**
     * Should pearls be able to spawn an {@link Endermite} when landing
     *
     * @return boolean
     */
    boolean spawnsEndermites();

    /**
     * Should pearls be able to clip players through blocks
     *
     * @return boolean
     */
    boolean allowsClippingIntoBlocks();

    /**
     * Should pearls be able to teleport players into spaces where they only fit crouching or crawling
     *
     * @return boolean
     */
    boolean allowsCrawlLandings();

    /**
     * Should players keep their velocity after being teleported
     *
     * @return boolean
     */
    boolean keepsVelocityAfterTeleport();

    /**
     * Damage dealt to the thrower when the pearl lands
     *
     * @return damage
     */
    float throwerDamage();

    /**
     * Damage dealt to the entity hit by the pearl
     *
     * @return damage
     */
    float hitEntityDamage();

    /**
     * Should teleports be chained when hitting an assisted block
     *
     * @return boolean
     */
    boolean allowsChainTeleport();

    /**
     * Maximum distance a teleport can be chained when hitting an assisted block
     *
     * @return distance in blocks
     */
    int chainTeleportMaxDistance();

    /**
     * Maximum distance a chained teleport is lowered to reach a floor, when empty requires a floor
     *
     * @return distance in blocks
     */
    OptionalInt chainTeleportMaxDrop();

    /**
     * Maximum distance between the thrower and the assisted block for a teleport to be chained, when empty ignores the distance
     *
     * @return distance in blocks
     */
    OptionalDouble chainTeleportMaxThrowerDistance();

    /**
     * Where a chained teleport places the player
     *
     * @return landing
     */
    ChainLanding chainTeleportLanding();

    /**
     * Blocks that receive teleport assistance
     *
     * @return assisted blocks
     */
    List<PearlAssistedBlock> assistedBlocks();

    /**
     * Block tags that receive teleport assistance
     *
     * @return assisted block tags
     */
    List<PearlAssistedBlock> assistedTags();

    /**
     * Where a chained teleport places the player
     */
    enum ChainLanding {
        /**
         * Inside the last assisted block of the chain, clipping into blocks
         */
        INSIDE_BLOCK,
        /**
         * Past the last assisted block of the chain, clipping into blocks
         */
        BEYOND_BLOCK,
        /**
         * Past the last assisted block of the chain, only if the player fits there
         */
        BEYOND_BLOCK_UNOBSTRUCTED
    }

    /**
     * A builder for a pearl profile
     */
    @ApiStatus.NonExtendable
    interface Builder {

        /**
         * @see PearlProfile#spawnsEndermites()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder spawnsEndermites(boolean value);

        /**
         * @see PearlProfile#allowsClippingIntoBlocks()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder allowsClippingIntoBlocks(boolean value);

        /**
         * @see PearlProfile#allowsCrawlLandings()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder allowsCrawlLandings(boolean value);

        /**
         * @see PearlProfile#keepsVelocityAfterTeleport()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder keepsVelocityAfterTeleport(boolean value);

        /**
         * @see PearlProfile#throwerDamage()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder throwerDamage(float value);

        /**
         * @see PearlProfile#hitEntityDamage()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder hitEntityDamage(float value);

        /**
         * @see PearlProfile#allowsChainTeleport()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder allowsChainTeleport(boolean value);

        /**
         * @see PearlProfile#chainTeleportMaxDistance()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder chainTeleportMaxDistance(int value);

        /**
         * @see PearlProfile#chainTeleportMaxDrop()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder chainTeleportMaxDrop(int value);

        /**
         * Makes chained teleports require a floor, leaving {@link PearlProfile#chainTeleportMaxDrop()} empty
         */
        @Contract(value = "-> this", mutates = "this")
        Builder chainTeleportRequiresFloor();

        /**
         * @see PearlProfile#chainTeleportMaxThrowerDistance()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder chainTeleportMaxThrowerDistance(double value);

        /**
         * Makes chained teleports ignore the thrower distance, leaving {@link PearlProfile#chainTeleportMaxThrowerDistance()} empty
         */
        @Contract(value = "-> this", mutates = "this")
        Builder chainTeleportIgnoresThrowerDistance();

        /**
         * @see PearlProfile#chainTeleportLanding()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder chainTeleportLanding(ChainLanding value);

        /**
         * Sets the assisted blocks
         *
         * @see PearlProfile#assistedBlocks()
         * @param blocks assisted blocks
         *
         * @return this builder
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder assistedBlocks(Collection<PearlAssistedBlock> blocks);

        /**
         * Sets the assisted block tags
         *
         * @see PearlProfile#assistedTags()
         * @param tags assisted block tags
         *
         * @return this builder
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder assistedTags(Collection<PearlAssistedBlock> tags);

    }

}
