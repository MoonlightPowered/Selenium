package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.command.SeleniumGlyphs;
import org.jspecify.annotations.NullMarked;

@NullMarked
public enum ButtonLabel {
    BACK(SeleniumGlyphs.BACK + " Back"),
    EDIT("Edit"),
    ADD_BLOCK("+ Block"),
    READ_ONLY("read-only"),
    REMOVE(SeleniumGlyphs.TIMES),
    INTERACT("interact"),
    CHAIN("chain"),
    CLIP("clip");

    private final String text;

    ButtonLabel(final String text) {
        this.text = text;
    }

    public String text() {
        return this.text;
    }

}
