package com.moonlightpowered.selenium.key;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;

public class SeleniumKey {

    private static final String SELENIUM_NAMESPACE = "selenium";

    public static Key key(@KeyPattern.Value final String string) {
        return Key.key(SELENIUM_NAMESPACE, string);
    }

}
