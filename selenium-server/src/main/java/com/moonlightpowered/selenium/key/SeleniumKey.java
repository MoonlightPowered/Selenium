package com.moonlightpowered.selenium.key;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import net.minecraft.resources.Identifier;

public class SeleniumKey {

    private static final String SELENIUM_NAMESPACE = "selenium";

    public static Key key(final @KeyPattern.Value String string) {
        return Key.key(SELENIUM_NAMESPACE, string);
    }

    public static boolean is(final Key key) {
        return key.namespace().equals(SELENIUM_NAMESPACE);
    }

    public static boolean is(final Identifier identifier) {
        return identifier.getNamespace().equals(SELENIUM_NAMESPACE);
    }

}
