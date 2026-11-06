package com.moonlightpowered.selenium.configuration.combat;

import de.bsommerfeld.jshepherd.annotation.Key;
import com.moonlightpowered.selenium.combat.CombatType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class CombatProfileProperties {

    @Key("display_name")
    private String displayNameString = "1.0";
    private Component displayName;

    private CombatProfileProperties() {
    }

    public CombatProfileProperties(final String displayNameString) {
        this.displayNameString = displayNameString;
    }

    public String getDisplayNameString() {
        return this.displayNameString;
    }

    public Component getDisplayName() {
        return this.displayName;
    }

    public void convert() {
        this.displayName = MiniMessage.miniMessage().deserialize(this.displayNameString);
    }

}
