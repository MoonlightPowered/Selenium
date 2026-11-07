package com.moonlightpowered.selenium.key;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;
import java.util.regex.Pattern;

@NullMarked
public final class SeleniumKey {
    private SeleniumKey() {
        throw new IllegalStateException();
    }

    public static final String NAMESPACE = "selenium";

    private static final Pattern VALUE_PATTERN = Pattern.compile(KeyPattern.VALUE_PATTERN);

    public static Key key(final @KeyPattern.Value String string) {
        return Key.key(NAMESPACE, string);
    }

    /**
     * Creates a key under the Selenium namespace from user input
     *
     * @param value key value
     * @return key, or empty if the value isn't a valid key value
     */
    @SuppressWarnings("PatternValidation")
    public static Optional<Key> tryParse(final String value) {
        if (!VALUE_PATTERN.matcher(value).matches()) {
            return Optional.empty();
        }
        return Optional.of(Key.key(NAMESPACE, value));
    }

    public static boolean is(final Key key) {
        return key.namespace().equals(NAMESPACE);
    }

    public static boolean is(final Identifier identifier) {
        return identifier.getNamespace().equals(NAMESPACE);
    }

}
