package com.moonlightpowered.selenium.configuration.combat;

import de.bsommerfeld.jshepherd.annotation.Key;
import com.moonlightpowered.selenium.entity.combat.CombatType;

public class ProfileDetails {

    @Key("display_name")
    private String displayName = "1.0";

    @Key("type")
    private CombatType type = CombatType.LEGACY;

    private ProfileDetails() {
    }

    public ProfileDetails(final String displayName, final CombatType type) {
        this.displayName = displayName;
        this.type = type;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public CombatType getType() {
        return this.type;
    }

}
