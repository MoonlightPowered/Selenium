package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.configured.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.combat.knockback.ModernKnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.SourcedKnockbackProfile;
import com.moonlightpowered.selenium.configuration.profile.section.ModernKnockbackSection;
import com.moonlightpowered.selenium.configuration.profile.section.ModernKnockbackSettings;
import com.moonlightpowered.selenium.configuration.profile.section.ProjectileSettings;
import de.bsommerfeld.jshepherd.annotation.Section;
import me.biquaternions.jshepherd.annotation.Order;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ModernCombatProfileConfig extends CombatProfileConfig<ModernCombatProfileConfig> {

    @Order(11)
    @Section("knockback")
    public ModernKnockbackSection knockback = new ModernKnockbackSection();

    public ModernCombatProfileConfig() {
        this("Modern");
    }

    public ModernCombatProfileConfig(final String displayName) {
        super(displayName);

        this.general.allowSprintCriticalHits = false;
        this.general.extraKnockbackMultiplier = 0.5F;
        this.general.playAttackSounds = true;
        this.general.entityInteractionRange = 3.0D;
        this.general.ignoreZeroDamageHits = true;
        this.general.maxFireTicksPerContact = 3;

        this.general.movement.jumpResetsVerticalVelocity = false;
        this.general.movement.negligibleMovementThreshold = 0.003D;

        this.general.regeneration.saturationBoost = true;
        this.general.regeneration.exhaustion = 6.0F;

        this.general.items.allowOffhand = true;

        this.projectiles.inheritShooterVelocity = true;
        this.projectiles.fishingHook = new ProjectileSettings(1.5F, 0.03, 0.98F, 0.3F, 0.16F, 0.10000000149011612F, 1.0F);
    }

    @Override
    public CombatType getType() {
        return CombatType.MODERN;
    }

    @Override
    public ConfiguredCombatProfile<SourcedKnockbackProfile<ModernKnockbackSettings>> createProfile(final Key key) {
        return new ConfiguredCombatProfile<>(key, this, new SourcedKnockbackProfile<>(
            source -> this.knockback.get(source),
            ModernKnockbackFormula.INSTANCE
        ));
    }

}
