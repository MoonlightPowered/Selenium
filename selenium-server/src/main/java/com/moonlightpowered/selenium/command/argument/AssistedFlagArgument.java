package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.command.view.AssistedBlocks;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

@NullMarked
public final class AssistedFlagArgument implements CustomArgumentType.Converted<CombatProfileEditor.AssistedFlag, String> {

    private static final DynamicCommandExceptionType ERROR_INVALID_FLAG = new DynamicCommandExceptionType(value ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a flag, use interact, chain or clip", value), SeleniumMessages.ERROR))
    );

    @Override
    public CombatProfileEditor.AssistedFlag convert(final String nativeType) throws CommandSyntaxException {
        return AssistedBlocks.flagById(nativeType.toLowerCase(Locale.ROOT))
            .orElseThrow(() -> ERROR_INVALID_FLAG.create(nativeType));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        for (final CombatProfileEditor.AssistedFlag flag : CombatProfileEditor.AssistedFlag.values()) {
            if (AssistedBlocks.flagId(flag).startsWith(builder.getRemainingLowerCase())) {
                builder.suggest(AssistedBlocks.flagId(flag));
            }
        }
        return builder.buildFuture();
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

}
