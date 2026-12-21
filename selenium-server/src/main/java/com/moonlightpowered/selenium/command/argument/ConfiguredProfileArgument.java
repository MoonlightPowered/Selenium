package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileLoader;
import com.moonlightpowered.selenium.key.SeleniumKey;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class ConfiguredProfileArgument implements CustomArgumentType.Converted<ConfiguredCombatProfile, Key> {

    private static final DynamicCommandExceptionType ERROR_INVALID_COMBAT_PROFILE = new DynamicCommandExceptionType(key ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a configured combat profile", key), SeleniumMessages.ERROR))
    );

    @Override
    @SuppressWarnings("PatternValidation")
    public ConfiguredCombatProfile convert(final Key nativeType) throws CommandSyntaxException {
        // Keys typed without a namespace are parsed as minecraft:<value>, allow omitting the namespace
        final Key key = nativeType.namespace().equals(Key.MINECRAFT_NAMESPACE) ? SeleniumKey.key(nativeType.value()) : nativeType;
        return CombatProfileLoader.find(key)
            .orElseThrow(() -> ERROR_INVALID_COMBAT_PROFILE.create(nativeType.asString()));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        for (final Key key : CombatProfileLoader.keys()) {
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
