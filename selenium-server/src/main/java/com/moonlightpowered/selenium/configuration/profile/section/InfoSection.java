package com.moonlightpowered.selenium.configuration.profile.section;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class InfoSection {

    public static final String CURRENT_VERSION = "1.0";

    @Comment("Version of this file's format, do not change it")
    @Key("version")
    public String version = CURRENT_VERSION;

}
