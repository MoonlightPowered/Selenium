package com.moonlightpowered.selenium.event.player;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Holds information for teleport events caused by an enderpearl
 */
@NullMarked
public class PlayerTeleportEnderpearlEvent extends PlayerTeleportEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Location originalDestination;
    private final Assistance assistance;
    private final Clipping clipping;

    @ApiStatus.Internal
    public PlayerTeleportEnderpearlEvent(final Player player, final Location from, final Location to, final Location originalDestination, final Assistance assistance, final Clipping clipping) {
        super(player, from, to, TeleportCause.ENDER_PEARL);
        this.originalDestination = originalDestination;
        this.assistance = assistance;
        this.clipping = clipping;
    }

    /**
     * Gets the original teleport destinations previous to corrections or assistance
     *
     * @return original destination
     */
    public Location getOriginalDestination() {
        return this.originalDestination;
    }

    /**
     * Gets the teleport assistance result
     *
     * @return assistance result
     */
    public Assistance getAssistance() {
        return this.assistance;
    }

    /**
     * Gets the block clipping result
     *
     * @return clipping result
     */
    public Clipping getClipping() {
        return this.clipping;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public enum Assistance {
        NONE,
        SUCCESSFUL,
        FAILED,
    }

    public enum Clipping {
        ALLOWED,
        PREVENTED,
        DIAGONAL,
    }

}
