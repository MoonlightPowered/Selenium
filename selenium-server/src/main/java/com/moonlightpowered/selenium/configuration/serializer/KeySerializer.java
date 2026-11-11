package com.moonlightpowered.selenium.configuration.serializer;

import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.Type;
import java.util.function.Predicate;

@NullMarked
public final class KeySerializer extends ScalarSerializer<Key> {

    public static final KeySerializer INSTANCE = new KeySerializer();

    private KeySerializer() {
        super(Key.class);
    }

    @Override
    @SuppressWarnings("PatternValidation")
    public Key deserialize(final Type type, final Object obj) throws SerializationException {
        try {
            return Key.key(obj.toString());
        } catch (final InvalidKeyException e) {
            throw new SerializationException(type, "'" + obj + "' is not a valid key, use '<namespace>:<value>'", e);
        }
    }

    @Override
    protected Object serialize(final Key item, final Predicate<Class<?>> typeSupported) {
        return item.asString();
    }

}
