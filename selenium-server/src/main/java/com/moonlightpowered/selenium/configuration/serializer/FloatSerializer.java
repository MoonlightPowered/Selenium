package com.moonlightpowered.selenium.configuration.serializer;

import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.Type;
import java.util.function.Predicate;

@NullMarked
public final class FloatSerializer extends ScalarSerializer<Float> {

    public static final FloatSerializer INSTANCE = new FloatSerializer();

    private FloatSerializer() {
        super(Float.class);
    }

    @Override
    public Float deserialize(final Type type, final Object obj) throws SerializationException {
        if (obj instanceof final Number number) {
            return number.floatValue();
        }
        try {
            return Float.parseFloat(obj.toString());
        } catch (final NumberFormatException e) {
            throw new SerializationException(type, "'" + obj + "' is not a valid number", e);
        }
    }

    @Override
    protected Object serialize(final Float item, final Predicate<Class<?>> typeSupported) {
        return Double.valueOf(item.toString());
    }

}
