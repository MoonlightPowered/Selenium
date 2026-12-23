package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.exhaustion.SeleniumExhaustionProfile;
import com.moonlightpowered.selenium.combat.knockback.DetailedKnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.DetailedKnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.LegacyKnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.ModernKnockbackFormula;
import com.moonlightpowered.selenium.combat.pearl.SeleniumPearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileAttributes;
import com.moonlightpowered.selenium.combat.projectile.ProjectileType;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class BuiltinCombatProfiles {
    private BuiltinCombatProfiles() {
        throw new IllegalStateException();
    }

    public static final SeleniumCombatProfile LEGACY = new SeleniumCombatProfile.Builder(CombatProfileKeys.LEGACY, null)
        .displayName(Component.text("Legacy"))
        .knockback(LegacyKnockbackFormula.INSTANCE, knockback -> knockback
            .attributes(KnockbackAttributes.of(0.4, 0.4, 0.4000000059604645, 2.0, 2.0, 0.5, 0.1))
            .resetsSprint(true)
            .attackSlowdown(0.6)
            .sprintExtraPower(1.0)
            .enchantmentFriction(1.0)
        )
        .projectile(ProjectileType.ARROW, ProjectileAttributes.of(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.SPECTRAL_ARROW, ProjectileAttributes.of(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.TRIDENT, ProjectileAttributes.of(3.0F, 0.05, 0.99F, 0.99F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.THROWN_POTION, ProjectileAttributes.of(0.5F, 0.05, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F))
        .projectile(ProjectileType.SNOWBALL, ProjectileAttributes.of(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.EGG, ProjectileAttributes.of(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.ENDERPEARL, ProjectileAttributes.of(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.EXPERIENCE_BOTTLE, ProjectileAttributes.of(0.7F, 0.07, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F))
        .projectile(ProjectileType.FISHING_HOOK, ProjectileAttributes.of(1.5F, 0.04, 0.98F, 0.3F, 0.16F, 0.10000000149011612F, 1.0F))
        .inheritShooterVelocity(false)
        .pearl(new SeleniumPearlProfile.Builder()
                .build()
        )
        .exhaustion(new SeleniumExhaustionProfile.Builder()
            .build()
        )
        .allowsAttributeSwapping(true)
        .hasSaturationBoost(false)
        .allowsSprintCriticalHits(true)
        .playsAttackSounds(false)
        .allowsOffhand(false)
        .ignoresZeroDamageHits(false)
        .jumpResetsVerticalVelocity(true)
        .ascentResetsFallDistance(false)
        .negligibleMovementThreshold(0.005)
        .regenerationExhaustion(3.0F)
        .criticalDamageMultiplier(1.5F)
        .invulnerabilityTicks(20)
        .maxFireTicksPerContact(1)
        .build();

    public static final SeleniumCombatProfile DETAILED = new SeleniumCombatProfile.Builder(CombatProfileKeys.DETAILED, LEGACY)
        .displayName(Component.text("Detailed"))
        .knockback(DetailedKnockbackFormula.INSTANCE, knockback -> knockback
            .attributes(DetailedKnockbackAttributes.of(0.4, 0.4, 0.4000000059604645, 2.0, 2.0, 0.5, 0.1, 1.0, 1.0, 1.0, 1.0))
            .resetsSprint(true)
            .attackSlowdown(0.6)
            .sprintExtraPower(1.0)
            .enchantmentFriction(1.0)
        )
        .projectile(ProjectileType.ARROW, ProjectileAttributes.of(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.SPECTRAL_ARROW, ProjectileAttributes.of(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.TRIDENT, ProjectileAttributes.of(3.0F, 0.05, 0.99F, 0.99F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.THROWN_POTION, ProjectileAttributes.of(0.5F, 0.05, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F))
        .projectile(ProjectileType.SNOWBALL, ProjectileAttributes.of(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.EGG, ProjectileAttributes.of(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.ENDERPEARL, ProjectileAttributes.of(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F))
        .projectile(ProjectileType.EXPERIENCE_BOTTLE, ProjectileAttributes.of(0.7F, 0.07, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F))
        .projectile(ProjectileType.FISHING_HOOK, ProjectileAttributes.of(1.5F, 0.04, 0.98F, 0.3F, 0.16F, 0.10000000149011612F, 1.0F))
        .inheritShooterVelocity(false)
        .pearl(new SeleniumPearlProfile.Builder()
            .build()
        )
        .exhaustion(new SeleniumExhaustionProfile.Builder()
            .build()
        )
        .allowsAttributeSwapping(true)
        .hasSaturationBoost(false)
        .allowsSprintCriticalHits(true)
        .playsAttackSounds(false)
        .allowsOffhand(false)
        .ignoresZeroDamageHits(false)
        .jumpResetsVerticalVelocity(true)
        .ascentResetsFallDistance(false)
        .negligibleMovementThreshold(0.005)
        .regenerationExhaustion(3.0F)
        .criticalDamageMultiplier(1.5F)
        .invulnerabilityTicks(20)
        .maxFireTicksPerContact(1)
        .build();

    public static final SeleniumCombatProfile MODERN = new SeleniumCombatProfile.Builder(CombatProfileKeys.MODERN, LEGACY)
        .displayName(Component.text("Modern"))
        .knockback(ModernKnockbackFormula.INSTANCE, knockback -> knockback
            .attributes(KnockbackAttributes.of(0.4, 0.4, 0.4, 2.0, 2.0, 1.0, 1.0))
            .sprintExtraPower(0.5)
            .enchantmentFriction(2.0))
        .projectile(ProjectileType.FISHING_HOOK, ProjectileAttributes.of(1.5F, 0.03, 0.98F, 0.3F, 0.16F, 0.10000000149011612F, 1.0F))
        .inheritShooterVelocity(true)
        .pearl(new SeleniumPearlProfile.Builder()
            .allowsCrawlLandings(true)
            .keepsVelocityAfterTeleport(false)
            .build()
        )
        .exhaustion(new SeleniumExhaustionProfile.Builder()
            .attack(0.1F)
            .damage(1.0F)
            .jump(0.05F)
            .sprintJump(0.2F)
            .walk(0.0F)
            .sprint(0.1F)
            .swim(0.01F)
            .hunger(0.005F)
            .build()
        )
        .hasSaturationBoost(true)
        .allowsSprintCriticalHits(false)
        .playsAttackSounds(true)
        .allowsOffhand(true)
        .ignoresZeroDamageHits(true)
        .jumpResetsVerticalVelocity(false)
        .ascentResetsFallDistance(true)
        .negligibleMovementThreshold(0.003)
        .regenerationExhaustion(6.0F)
        .maxFireTicksPerContact(3)
        .build();

}
