package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.moonlightpowered.selenium.service.CombatProfileService;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.NullMarked;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class CombatProfileArgument implements CustomArgumentType.Converted<Key, Key> {

    private static final DynamicCommandExceptionType ERROR_INVALID_COMBAT_PROFILE = new DynamicCommandExceptionType(type ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a valid combat profile", type), NamedTextColor.RED))
    );

    @Override
    public Key convert(final Key nativeType) throws CommandSyntaxException {
        return CombatProfileService.getCombatProfileKeys()
            .stream()
            .filter(i -> i.equals(nativeType))
            .findFirst()
            .orElseThrow(() -> ERROR_INVALID_COMBAT_PROFILE.create(nativeType));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        for (Key key : CombatProfileService.getCombatProfileKeys()) {
            String keyString = key.asString();
            if (keyString.startsWith(builder.getRemainingLowerCase())) {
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
