package com.moonlightpowered.selenite.key;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;

public class SeleniteKey {

    private static final String SELENITE_NAMESPACE = "selenite";

    public static Key key(@KeyPattern.Value final String string) {
        return Key.key(SELENITE_NAMESPACE, string);
    }

}
