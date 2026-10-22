package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.NullMarked;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class EnumTypeArgument<T extends Enum<T>> implements CustomArgumentType.Converted<T, String> {

    private static final DynamicCommandExceptionType ERROR_INVALID_ARGUMENT = new DynamicCommandExceptionType(type ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a valid argument", type), NamedTextColor.RED))
    );

    private final Class<T> clazz;

    public EnumTypeArgument(final Class<T> clazz) {
        this.clazz = clazz;
    }

    @Override
    public T convert(final String nativeType) throws CommandSyntaxException {
        try {
            return T.valueOf(this.clazz, nativeType.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            throw ERROR_INVALID_ARGUMENT.create(nativeType);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        for (T entry : this.clazz.getEnumConstants()) {
            String name = entry.toString();
            if (name.startsWith(builder.getRemainingLowerCase())) {
                builder.suggest(entry.toString());
            }
        }
        return builder.buildFuture();
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

}
