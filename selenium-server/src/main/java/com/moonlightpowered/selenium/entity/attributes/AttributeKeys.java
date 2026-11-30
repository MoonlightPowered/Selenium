package com.moonlightpowered.selenium.entity.attributes;

import net.minecraft.resources.Identifier;

public final class AttributeKeys {
    private AttributeKeys() {
        throw new IllegalStateException();
    }

    private static final String NAMESPACE = "selenium";

    public static final Identifier ATTACK_SPEED = Identifier.fromNamespaceAndPath(NAMESPACE, "attack_speed");

}
