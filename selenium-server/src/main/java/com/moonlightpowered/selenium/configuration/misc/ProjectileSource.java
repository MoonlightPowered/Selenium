package com.moonlightpowered.selenium.configuration.misc;

import net.kyori.adventure.text.Component;

public enum ProjectileSource {
    ARROW(Component.text("Arrow Projectile")),
    SPECTRAL_ARROW(Component.text("Spectral Arrow Projectile")),
    TRIDENT(Component.text("Trident Projectile")),
    THROWN_POTION(Component.text("Thrown Potion Projectile")),
    SNOWBALL(Component.text("Snowball Projectile")),
    EGG(Component.text("Egg Projectile")),
    ENDERPEARL(Component.text("Enderpearl Projectile")),
    EXPERIENCE_BOTTLE(Component.text("Experience Bottle Projectile")),
    FISHING_HOOK(Component.text("Fishing Hook Projectile")),
    ;

    private final Component display;

    ProjectileSource(final Component display) {
        this.display = display;
    }

    public Component getDisplay() {
        return this.display;
    }

}
