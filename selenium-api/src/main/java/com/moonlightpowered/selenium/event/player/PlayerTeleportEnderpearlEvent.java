package com.moonlightpowered.selenium.event.player;

import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import java.util.Set;

/**
 * Holds information for teleport events caused by an enderpearl
 */
@NullMarked
public class PlayerTeleportEnderpearlEvent extends PlayerTeleportEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Location originalDestination;
    private final ChainResult chainResult;
    private final CorrectionResult correctionResult;

    @ApiStatus.Internal
    public PlayerTeleportEnderpearlEvent(final Player player, final Location from, final Location to, final Location originalDestination, final ChainResult chainResult, final CorrectionResult correctionResult, final Set<TeleportFlag.Relative> teleportFlags) {
        super(player, from, to, TeleportCause.ENDER_PEARL, teleportFlags);
        this.originalDestination = originalDestination;
        this.chainResult = chainResult;
        this.correctionResult = correctionResult;
    }

    /**
     * Gets the original teleport destination previous to corrections or assistance
     *
     * @return original destination
     */
    public Location getOriginalDestination() {
        return this.originalDestination;
    }

    /**
     * Gets the teleport chaining result
     *
     * @return chaining result
     */
    public ChainResult getChainResult() {
        return this.chainResult;
    }

    /**
     * Gets the destination correction result
     *
     * @return correction result
     */
    public CorrectionResult getCorrectionResult() {
        return this.correctionResult;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    /**
     * Pearl chain teleportation result
     */
    public enum ChainResult {
        /**
         * No chain teleportation done
         */
        NONE,
        /**
         * Successful chain teleportation
         */
        SUCCESSFUL,
        /**
         * Successful chain teleportation, but the player doesn't fit at the destination
         */
        CLIPPED,
        /**
         * Chain teleportation attempted but blocked by a non-chainable block
         */
        BLOCKED,
        /**
         * Chain teleportation attempted but was too long
         */
        OUT_OF_REACH,
        /**
         * Chain teleportation attempted but the thrower was too far
         */
        TOO_FAR,
        /**
         * Chain teleportation attempted but the player doesn't fit at the destination
         */
        OBSTRUCTED,
        /**
         * Chain teleportation attempted but the destination has no floor
         */
        NO_FLOOR,
    }

    /**
     * Pearl destination correction result
     */
    public enum CorrectionResult {
        /**
         * No correction needed
         */
        NONE,
        /**
         * The player destination was corrected to prevent them from clipping
         */
        ADJUSTED,
        /**
         * No place was found to teleport the player without clipping
         */
        UNSAFE,
        /**
         * The player was let through a corner diagonally
         */
        DIAGONAL,
    }

}
