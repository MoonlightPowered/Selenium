package com.moonlightpowered.selenium.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Fired when an Entity is knocked back by the hit of another Entity. The acceleration
 * vector can be modified. If this event is cancelled, the entity is not knocked back.
 */
@NullMarked
public class EntityKnockbackByEntityEvent extends com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent {

    private final double horizontalStrength;
    private final double verticalStrength;

    @ApiStatus.Internal
    public EntityKnockbackByEntityEvent(final LivingEntity entity, final Entity hitBy, final Cause cause, final double horizontalStrength, final double verticalStrength, final Vector knockback) {
        super(entity, hitBy, cause, (float) (horizontalStrength + verticalStrength) / 2.0F, knockback);
        this.horizontalStrength = horizontalStrength;
        this.verticalStrength = verticalStrength;
    }

    /**
     * Horizontal strength used to perform the knockback
     *
     * @return horizontal strength
     */
    public double getHorizontalStrength() {
        return this.horizontalStrength;
    }

    /**
     * Vertical strength used to perform the knockback
     *
     * @return vertical strength
     */
    public double getVerticalStrength() {
        return this.verticalStrength;
    }

}
