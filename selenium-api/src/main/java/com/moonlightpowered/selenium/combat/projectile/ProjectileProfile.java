package com.moonlightpowered.selenium.combat.projectile;

import org.jspecify.annotations.NullMarked;

/**
 * How projectiles behave, per type of projectile
 */
@NullMarked
public interface ProjectileProfile {

    /**
     * Attributes of the given projectile type
     *
     * @param type projectile type
     * @return attributes
     */
    ProjectileAttributes attributes(ProjectileType type);

    /**
     * Should projectiles add the shooter's velocity to their own
     *
     * @return boolean
     */
    boolean inheritShooterVelocity();

}
