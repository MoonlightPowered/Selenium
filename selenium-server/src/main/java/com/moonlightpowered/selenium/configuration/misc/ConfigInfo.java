package com.moonlightpowered.selenium.configuration.misc;

import de.bsommerfeld.jshepherd.annotation.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ConfigInfo {

    @Key("version")
    private String version = "1.0";

    private ConfigInfo() {
    }

    public ConfigInfo(final String version) {
        this.version = version;
    }

    public String getVersion() {
        return this.version;
    }

}
