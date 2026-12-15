package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.exhaustion.ExhaustionProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileAttributes;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import java.util.function.Consumer;

/**
 * Defines the combat behavior of a {@link org.bukkit.entity.LivingEntity}.
 * <p>
 * Contains how the entity behaves during combat, how it inflicts knockback to other
 * entities, how its projectiles behave when launched and how its pearls behave on impact.
 * <p>
 * Profiles are immutable, plugins that need to change values at runtime, for example after
 * reloading their own configuration, implement this interface and delegate to a replaceable snapshot.
 */
@NullMarked
@ApiStatus.Experimental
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
    Component displayName();

    /**
     * Knockback behavior associated with this profile
     *
     * @return knockback profile
     */
    KnockbackProfile<?> knockback();

    /**
     * Projectile behavior associated with this profile
     *
     * @return projectile profile
     */
    ProjectileProfile projectile();

    /**
     * Enderpearl behavior associated with this profile
     *
     * @return pearl profile
     */
    PearlProfile pearl();

    /**
     * Exhaustion associated with this profile
     *
     * @return exhaustion profile
     */
    ExhaustionProfile exhaustion();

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
     * Should moving upwards reset the fall distance
     * <p>
     * When disabled, fall damage counts from the highest point reached, even after being lifted back up mid-fall
     *
     * @return boolean
     */
    boolean ascentResetsFallDistance();

    /**
     * Velocity per axis below which movement is considered negligible and gets reset to 0
     *
     * @return threshold
     */
    double negligibleMovementThreshold();

    /**
     * Exhaustion caused by naturally regenerating health
     *
     * @return exhaustion
     */
    float regenerationExhaustion();

    /**
     * Damage multiplier applied when landing a critical hit
     *
     * @return multiplier
     */
    float criticalDamageMultiplier();

    /**
     * Ticks an entity can't be damaged again after being hit
     *
     * @return ticks
     */
    int invulnerabilityTicks();

    /**
     * Maximum number of fire ticks to add when in contact with fire
     * <br>
     * The number of ticks will be a random number between 1 and the return value of this method
     *
     * @return ticks
     */
    int maxFireTicksPerContact();

    /**
     * Builds an immutable combat profile. Builders are obtained from {@link CombatProfiles} and start
     * with the values of {@link CombatProfileKeys#LEGACY}, so only what differs has to be set.
     */
    @ApiStatus.NonExtendable
    interface Builder {

        /**
         * Copies every value of an already registered profile, including the built-in ones
         *
         * @param key key of the profile to copy
         * @return this builder
         * @throws IllegalArgumentException if no profile is registered under the key
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder copyOf(Key key);

        /**
         * @see CombatProfile#displayName()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder displayName(Component displayName);

        /**
         * Sets the knockback profile, built around the given formula. The attributes the builder
         * accepts are the ones the formula declares.
         *
         * @param formula knockback formula
         * @param knockback configures the knockback profile
         * @param <A> attributes the formula works with
         * @return this builder
         * @see CombatProfile#knockback()
         */
        @Contract(value = "_, _ -> this", mutates = "this")
        <A extends KnockbackAttributes> Builder knockback(KnockbackFormula<A> formula, Consumer<KnockbackProfile.Builder<A>> knockback);

        /**
         * Sets an already built knockback profile
         *
         * @param knockback knockback profile
         * @return this builder
         * @see CombatProfile#knockback()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder knockback(KnockbackProfile<?> knockback);

        /**
         * Sets the attributes of a single projectile type
         *
         * @param type projectile type
         * @param attributes attributes
         * @return this builder
         * @see ProjectileProfile#attributes(ProjectileType)
         */
        @Contract(value = "_, _ -> this", mutates = "this")
        Builder projectile(ProjectileType type, ProjectileAttributes attributes);

        /**
         * @see ProjectileProfile#inheritShooterVelocity()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder inheritShooterVelocity(boolean value);

        /**
         * Sets an already built projectile profile
         *
         * @param projectile projectile profile
         * @return this builder
         * @see CombatProfile#projectile()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder projectile(ProjectileProfile projectile);

        /**
         * Configures the pearl profile, starting from the current values
         *
         * @param pearl configures the pearl profile
         * @return this builder
         * @see CombatProfile#pearl()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder pearl(Consumer<PearlProfile.Builder> pearl);

        /**
         * Sets an already built pearl profile
         *
         * @param pearl pearl profile
         * @return this builder
         * @see CombatProfile#pearl()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder pearl(PearlProfile pearl);

        /**
         * Configures the exhaustion profile, starting from the current values
         *
         * @param exhaustion configures the exhaustion profile
         * @return this builder
         * @see CombatProfile#exhaustion()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder exhaustion(Consumer<ExhaustionProfile.Builder> exhaustion);

        /**
         * Sets an already built exhaustion profile
         *
         * @param exhaustion exhaustion profile
         * @return this builder
         * @see CombatProfile#exhaustion()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder exhaustion(ExhaustionProfile exhaustion);

        /**
         * @see CombatProfile#allowsAttributeSwapping()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder allowsAttributeSwapping(boolean value);

        /**
         * @see CombatProfile#hasSaturationBoost()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder hasSaturationBoost(boolean value);

        /**
         * @see CombatProfile#allowsSprintCriticalHits()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder allowsSprintCriticalHits(boolean value);

        /**
         * @see CombatProfile#playsAttackSounds()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder playsAttackSounds(boolean value);

        /**
         * @see CombatProfile#allowsOffhand()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder allowsOffhand(boolean value);

        /**
         * @see CombatProfile#ignoresZeroDamageHits()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder ignoresZeroDamageHits(boolean value);

        /**
         * @see CombatProfile#jumpResetsVerticalVelocity()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder jumpResetsVerticalVelocity(boolean value);

        /**
         * @see CombatProfile#ascentResetsFallDistance()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder ascentResetsFallDistance(boolean value);

        /**
         * @see CombatProfile#negligibleMovementThreshold()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder negligibleMovementThreshold(double value);

        /**
         * @see CombatProfile#regenerationExhaustion()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder regenerationExhaustion(float value);

        /**
         * @see CombatProfile#criticalDamageMultiplier()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder criticalDamageMultiplier(float value);

        /**
         * @see CombatProfile#invulnerabilityTicks()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder invulnerabilityTicks(int value);

        /**
         * @see CombatProfile#maxFireTicksPerContact()
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder maxFireTicksPerContact(int value);

        /**
         * Builds the profile
         *
         * @return combat profile
         */
        @Contract(value = "-> new", pure = true)
        CombatProfile build();

    }

}
