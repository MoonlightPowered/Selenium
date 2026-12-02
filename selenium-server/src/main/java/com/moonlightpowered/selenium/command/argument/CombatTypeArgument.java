package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class CombatTypeArgument implements CustomArgumentType.Converted<CombatType<?>, String> {

    private static final DynamicCommandExceptionType ERROR_INVALID_TYPE = new DynamicCommandExceptionType(value ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a valid combat type", value), SeleniumMessages.ERROR))
    );

    @Override
    public CombatType<?> convert(final String nativeType) throws CommandSyntaxException {
        return CombatType.byId(nativeType.toLowerCase(Locale.ROOT))
            .orElseThrow(() -> ERROR_INVALID_TYPE.create(nativeType));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        for (final CombatType<?> type : CombatType.values()) {
            if (type.id().startsWith(builder.getRemainingLowerCase())) {
                builder.suggest(type.id());
            }
        }
        return builder.buildFuture();
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

}
