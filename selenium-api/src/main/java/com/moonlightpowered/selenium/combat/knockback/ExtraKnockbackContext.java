package com.moonlightpowered.selenium.combat.knockback;

import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Context gathered when inflicting the extra knockback of a hit, caused by sprinting
 * or using a tool with the {@link EnchantmentKeys#KNOCKBACK} enchantment
 * <p>
 * It's calculated for every successful melee hit on a living entity, including those with no power
 */
@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface ExtraKnockbackContext extends KnockbackContext {

    /**
     * Entity responsible for the hit
     *
     * @return attacker
     */
    @Override
    LivingEntity attacker();

    /**
     * Raw extra power of the {@link EnchantmentKeys#KNOCKBACK} enchantment plus the attack knockback attribute,
     * after the enchantment friction and before the knockback attributes are applied
     * <p>
     * Power from other origins, like the charge of a mob or the thrust of a spear,
     * is only part of {@link #horizontalPower()} and {@link #verticalPower()}
     *
     * @return enchantment power
     */
    double enchantmentPower();

    /**
     * Raw extra power of sprinting, 0 if it's not a sprint hit
     * <p>
     * Power from other origins, like the charge of a mob or the thrust of a spear,
     * is only part of {@link #horizontalPower()} and {@link #verticalPower()}
     *
     * @return sprint power
     */
    double sprintPower();

    /**
     * Velocity of the victim before the damage was dealt
     *
     * @return previous velocity
     */
    Vector previousVelocity();

    /**
     * Invulnerability ticks of the victim before the damage was dealt
     * <p>
     * The base knockback is skipped when this is above half of {@link LivingEntity#getMaximumNoDamageTicks()},
     * unless the damage bypasses the cooldown, as the hit only upgrades the damage of the previous one
     *
     * @return previous invulnerability ticks
     */
    int previousInvulnerabilityTicks();

}
