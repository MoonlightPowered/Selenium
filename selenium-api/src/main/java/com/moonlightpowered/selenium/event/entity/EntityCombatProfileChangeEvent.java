package com.moonlightpowered.selenium.event.entity;

import net.kyori.adventure.key.Key;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class EntityCombatProfileChangeEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Key combatProfileKey;
    private boolean cancelled;

    @ApiStatus.Internal
    public EntityCombatProfileChangeEvent(final Entity entity, final Key combatProfileKey) {
        super(entity);
        this.combatProfileKey = combatProfileKey;
    }

    /**
     * Gets the {@link Key} associated with the combat profile
     *
     * @return combat profile key
     */
    public Key getCombatProfileKey() {
        return this.combatProfileKey;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

}
