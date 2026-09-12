package com.moonlightpowered.selenium.configuration.combat;

import de.bsommerfeld.jshepherd.annotation.Key;
import com.moonlightpowered.selenium.combat.CombatType;

public class CombatProfileProperties {

    @Key("display_name")
    private String displayName = "1.0";

    @Key("type")
    private CombatType type = CombatType.LEGACY;

    private CombatProfileProperties() {
    }

    public CombatProfileProperties(final String displayName, final CombatType type) {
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
