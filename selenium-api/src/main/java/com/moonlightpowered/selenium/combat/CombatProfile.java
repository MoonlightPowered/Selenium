package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

/**
 * Defines the combat behavior for a {@link org.bukkit.entity.LivingEntity}.
 * <p>
 * Contains behaviors on how the entity behaves during combat, how they inflict knockback to another
 * entity, how their projectiles behave when thrown and how their pearls behave on impact.
 */
@NullMarked
public interface CombatProfile {

    /**
     * Unique key that identifies this combat profile
     *
     * @return key
     */
    Key key();

    /**
     * Display name of this combat profile, used for UI elements
     *
     * @return display name
     */
    Component getDisplayName();

    /**
     * Knockback behavior associated with this profile
     *
     * @return knockback profile
     */
    KnockbackProfile getKnockback();

    /**
     * Projectile behavior associated with this profile
     *
     * @return projectile profile
     */
    ProjectileProfile getProjectile();

    /**
     * Enderpearl behavior associated with this profile
     *
     * @return pearl profile
     */
    PearlProfile getPearl();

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
    boolean stopsSprintingOnHit();

    /**
     * Should the owner be able to swap attributes between items
     * <p>
     * Hitting right after switching items uses the attributes of the previous item (MC-28289)
     *
     * @return boolean
     */
    boolean allowsAttributeSwapping();

    /**
     * Should the owner regenerate health faster while their hunger bar is full and they have saturation
     *
     * @return boolean
     */
    boolean hasSaturationBoost();

    /**
     * Should the owner be able to land critical hits while sprinting
     *
     * @return boolean
     */
    boolean allowsSprintCriticalHits();

    /**
     * Should attacks play the sweep, crit, strong and weak attack sounds
     *
     * @return boolean
     */
    boolean playsAttackSounds();

    /**
     * Should the owner be able to use their offhand
     *
     * @return boolean
     */
    boolean allowsOffhand();

    /**
     * Should hits that deal no damage be ignored completely, without hurt animation or knockback
     *
     * @return boolean
     */
    boolean ignoresZeroDamageHits();

    /**
     * Should jumping set the vertical velocity to the jump velocity, even if it was higher before
     * <p>
     * When disabled, jumping right after being knocked back keeps the higher velocity
     *
     * @return boolean
     */
    boolean jumpResetsVerticalVelocity();

    /**
     * Distance from which the owner can hit and interact with other entities
     *
     * @return interaction range
     */
    double getEntityInteractionRange();

    /**
     * Multiplier applied to the attacker's horizontal velocity after landing a hit while sprinting
     *
     * @return multiplier
     */
    double getSprintHitAttackerVelocityMultiplier();

    /**
     * Velocity per axis below which movement is considered negligible and gets reset to 0
     *
     * @return threshold
     */
    double getNegligibleMovementThreshold();

    /**
     * Exhaustion caused by naturally regenerating health
     *
     * @return exhaustion
     */
    float getRegenerationExhaustion();

    /**
     * Damage multiplier applied when landing a critical hit
     *
     * @return multiplier
     */
    float getCriticalDamageMultiplier();

    /**
     * Extra knockback power added when landing a hit while sprinting
     * <p>
     * It's added on top of the extra knockback power of the Knockback enchantment
     *
     * @return extra knockback power
     */
    float getSprintExtraKnockback();

    /**
     * Friction applied when landing a hit with a tool enchanted with {@link EnchantmentKeys#KNOCKBACK}
     * <p>
     * It's added on top of the extra knockback power of the Knockback enchantment
     *
     * @return extra knockback power
     */
    float getEnchantmentKnockbackFriction();

    /**
     * Ticks an entity can't be damaged again after being hit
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
    int getMaxFireTicksPerContact();

}
