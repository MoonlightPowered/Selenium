package com.moonlightpowered.selenium.combat.knockback;

import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Context gathered when inflicting the base knockback of a hit to a living entity
 */
@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface BaseKnockbackContext extends KnockbackContext {

    /**
     * Horizontal vector the knockback points away from
     * <p>
     * This vector is not normalized and has no vertical component
     *
     * @return direction
     */
    Vector direction();

}
