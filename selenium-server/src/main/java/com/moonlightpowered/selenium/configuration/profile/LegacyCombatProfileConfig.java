package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.configured.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.combat.knockback.LegacyKnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.SourcedKnockbackProfile;
import com.moonlightpowered.selenium.configuration.profile.section.LegacyKnockbackSection;
import com.moonlightpowered.selenium.configuration.profile.section.LegacyKnockbackSettings;
import de.bsommerfeld.jshepherd.annotation.Section;
import me.biquaternions.jshepherd.annotation.Order;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class LegacyCombatProfileConfig extends CombatProfileConfig<LegacyCombatProfileConfig> {

    @Order(11)
    @Section("knockback")
    public LegacyKnockbackSection knockback = new LegacyKnockbackSection();

    public LegacyCombatProfileConfig() {
        this("Legacy");
    }

    public LegacyCombatProfileConfig(final String displayName) {
        super(displayName);
    }

    @Override
    public CombatType getType() {
        return CombatType.LEGACY;
    }

    @Override
    public ConfiguredCombatProfile<SourcedKnockbackProfile<LegacyKnockbackSettings>> createProfile(final Key key) {
        return new ConfiguredCombatProfile<>(key, this, new SourcedKnockbackProfile<>(
            source -> this.knockback.get(source),
            LegacyKnockbackFormula.INSTANCE
        ));
    }

}
