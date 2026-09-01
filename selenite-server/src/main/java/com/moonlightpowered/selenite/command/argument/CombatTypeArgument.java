package com.moonlightpowered.selenite.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import com.moonlightpowered.selenite.entity.combat.CombatType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.NullMarked;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class CombatTypeArgument implements CustomArgumentType.Converted<CombatType, String> {

    private static final DynamicCommandExceptionType ERROR_INVALID_COMBAT_PROFILE = new DynamicCommandExceptionType(type ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a valid profile combat type", type), NamedTextColor.RED))
    );

    @Override
    public CombatType convert(String nativeType) throws CommandSyntaxException {
        try {
            return CombatType.valueOf(nativeType.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            throw ERROR_INVALID_COMBAT_PROFILE.create(nativeType);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        for (CombatType flavor : CombatType.values()) {
            String name = flavor.toString();
            if (name.startsWith(builder.getRemainingLowerCase())) {
                builder.suggest(flavor.toString());
            }
        }
        return builder.buildFuture();
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

}
