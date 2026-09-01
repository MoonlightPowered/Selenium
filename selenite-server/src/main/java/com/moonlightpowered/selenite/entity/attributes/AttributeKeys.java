package com.moonlightpowered.selenite.entity.attributes;

import net.minecraft.resources.Identifier;

public class AttributeKeys {
    private AttributeKeys() {
        throw new IllegalStateException();
    }

    private static final String NAMESPACE = "selenite";

    public static final Identifier ENTITY_INTERACTION_RANGE = Identifier.fromNamespaceAndPath(NAMESPACE, "entity_attack_range");

}
