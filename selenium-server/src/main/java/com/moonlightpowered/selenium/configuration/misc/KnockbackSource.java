package com.moonlightpowered.selenium.configuration.misc;

import net.kyori.adventure.text.Component;

public enum KnockbackSource {
    MELEE(Component.text("Melee Knockback")),
    FISHING_HOOK(Component.text("Fishing Hook Knockback")),
    SNOWBALL(Component.text("Snowball Knockback")),
    EGG(Component.text("Egg Knockback")),
    ENDERPEARL(Component.text("Enderpearl Knockback")),
    ARROW(Component.text("Arrow Knockback")),
    SPECTRAL_ARROW(Component.text("Spectral Arrow Knockback")),
    TRIDENT(Component.text("Trident Knockback")),
    FALLBACK(Component.text("Fallback Knockback")),
    ;

    private final Component display;

    KnockbackSource(final Component display) {
        this.display = display;
    }

    public Component getDisplay() {
        return this.display;
    }

}
