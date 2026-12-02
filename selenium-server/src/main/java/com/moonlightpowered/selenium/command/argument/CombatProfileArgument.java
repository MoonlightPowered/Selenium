package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.key.SeleniumKey;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class CombatProfileArgument implements CustomArgumentType.Converted<Key, Key> {

    private static final DynamicCommandExceptionType ERROR_INVALID_COMBAT_PROFILE = new DynamicCommandExceptionType(key ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a valid combat profile", key), SeleniumMessages.ERROR))
    );

    @Override
    @SuppressWarnings("PatternValidation")
    public Key convert(final Key nativeType) throws CommandSyntaxException {
        if (CombatProfileLifecycle.contains(nativeType)) {
            return nativeType;
        }
        // Keys typed without a namespace are parsed as minecraft:<value>, allow omitting the namespace of configured profiles
        if (nativeType.namespace().equals(Key.MINECRAFT_NAMESPACE)) {
            final Key seleniumKey = SeleniumKey.key(nativeType.value());
            if (CombatProfileLifecycle.contains(seleniumKey)) {
                return seleniumKey;
            }
        }
        throw ERROR_INVALID_COMBAT_PROFILE.create(nativeType.asString());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        for (final Key key : CombatProfileLifecycle.keys()) {
            final String keyString = key.asString();
            if (keyString.startsWith(builder.getRemainingLowerCase()) || key.value().startsWith(builder.getRemainingLowerCase())) {
                builder.suggest(keyString);
            }
        }
        return builder.buildFuture();
    }

    @Override
    public ArgumentType<Key> getNativeType() {
        return ArgumentTypes.key();
    }

}
