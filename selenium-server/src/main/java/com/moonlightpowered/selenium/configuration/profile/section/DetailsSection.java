package com.moonlightpowered.selenium.configuration.profile.section;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class DetailsSection {

    @Comment("Name shown in menus and commands, supports MiniMessage formatting")
    @Key("display-name")
    public String displayName = "Unnamed";

    private transient Component resolvedDisplayName = Component.text(this.displayName);

    @SuppressWarnings("unused")
    private DetailsSection() {
    }

    public DetailsSection(final String displayName) {
        this.displayName = displayName;
    }

    public Component getDisplayName() {
        return this.resolvedDisplayName;
    }

    public void resolve() {
        this.resolvedDisplayName = MiniMessage.miniMessage().deserialize(this.displayName);
    }

}
