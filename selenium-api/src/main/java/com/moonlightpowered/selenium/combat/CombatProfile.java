package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

/**
 * Combat behaviors
 *
 * @param <KB> knockback profile
 * @param <PJ> projectile profile
 * @param <PR> pearl profile
 */
@NullMarked
public interface CombatProfile <KB extends KnockbackProfile<?>, PJ extends ProjectileProfile<?>, PR extends PearlProfile> {

    /**
     * Unique key that identifies this combat profile
     *
     * @return key
     */
    Key getKey();

    /**
     * Display name of this combat profile, used for UI elements
     *
     * @return display name
     */
    Component getDisplayName();

    /**
     * Type of combat
     *
     * @return type
     */
    CombatType getCombatType();

    /**
     * Knockback behavior associated with this profile
     *
     * @return knockback profile
     */
    KB getKnockback();

    /**
     * Projectile behavior associated with this profile
     *
     * @return projectile profile
     */
    PJ getProjectile();

    /**
     * Enderpearl behavior associated with this profile
     *
     * @return pearl profile
     */
    PR getPearl();

    /**
     * Should projectiles inherit the thrower's velocity
     * <p>
     * This makes it easier to bow boost
     *
     * @return boolean
     */
    boolean projectilesInheritVelocity();

    /**
     * Should the owner stop sprinting after landing a hit
     *
     * @return boolean
     */
    boolean interruptsSprintOnHit();

    /**
     * Should the owner be able to perform MC-28289
     *
     * @return boolean
     */
    boolean canAttributeSwap();

    /**
     * Should the owner be able to regenerate health after eating
     *
     * @return boolean
     */
    boolean canRegenerateOnSaturation();

    /**
     * Should the owner be able to land critical hits while sprinting
     *
     * @return boolean
     */
    boolean canSprintCrit();

    /**
     * Should the owner emit attack sounds
     *
     * @return boolean
     */
    boolean canEmitAttackSounds();

    /**
     * Should the owner be able to use their offhand
     *
     * @return boolean
     */
    boolean canUseOffhand();

    /**
     * Should the owner be able to receive zero damage
     *
     * @return boolean
     */
    boolean canIgnoreZeroDamage();

    /**
     * Should jumping from the ground be able to trim vertical movement
     *
     * @return boolean
     */
    boolean canJumpTrimMovement();

    /**
     * Entity interaction range
     *
     * @return interaction range
     */
    double getEntityInteractionRange();

    /**
     * Multiplier to apply to an entity's speed when it lands a hit while sprinting
     *
     * @return multiplier
     */
    double getSprintHitSpeedMultiplier();

    /**
     * Delta movement per-axis below which movement will be considered negligible
     *
     * @return sensitivity
     */
    double getMovementSensitivity();

    /**
     * Exhaustion caused by regenerating health
     *
     * @return exhaustion
     */
    float getRegenerationExhaustion();

    /**
     * Damage multiplier when landing a critical hit
     *
     * @return multiplier
     */
    float getCriticalMultiplier();

    /**
     * Knockback multiplier when landing a hit while sprinting
     *
     * @return multiplier
     */
    float getKnockbackExtraMultiplier();

    /**
     * Invulnerability ticks
     *
     * @return ticks
     */
    int getInvulnerabilityTicks();

    /**
     * Maximum number of fire ticks to add when in contact with fire
     * <br>
     * The number of ticks will be a random number between 1 and the return value of this method
     *
     * @return ticks
     */
    int getFireTicksIncrement();

}
