package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NullMarked;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

@NullMarked
public final class AssistedBlockArgument implements CustomArgumentType<String, Key> {

    private static final SimpleCommandExceptionType ERROR_EXPECTED_BLOCK = new SimpleCommandExceptionType(
        MessageComponentSerializer.message().serialize(Component.text("Expected a block or #tag", SeleniumMessages.ERROR))
    );

    public enum Suggest {
        REGISTRY,
        ENTRIES,
    }

    private final String profileArgument;
    private final Suggest suggest;

    public AssistedBlockArgument(final String profileArgument, final Suggest suggest) {
        this.profileArgument = profileArgument;
        this.suggest = suggest;
    }

    @Override
    public String parse(final StringReader reader) throws CommandSyntaxException {
        final int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }
        if (reader.getCursor() == start) {
            throw ERROR_EXPECTED_BLOCK.createWithContext(reader);
        }
        return reader.getString().substring(start, reader.getCursor()).toLowerCase(Locale.ROOT);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        final String remaining = builder.getRemainingLowerCase();
        if (this.suggest == Suggest.ENTRIES) {
            final CombatProfile profile = ProfilePathArgument.profile(context, this.profileArgument);
            if (profile != null) {
                for (final CombatProfileEditor.AssistedEntry entry : CombatProfileEditor.assistedBlocks(CombatProfileEditor.tree(profile))) {
                    if (entry.block().startsWith(remaining)) {
                        builder.suggest(entry.block());
                    }
                }
            }
            return builder.buildFuture();
        }

        if (remaining.isEmpty() || remaining.startsWith("#")) {
            final String tag = remaining.isEmpty() ? "" : remaining.substring(1);
            BuiltInRegistries.BLOCK.listTagIds().forEach(key -> AssistedBlockArgument.suggest(builder, "#", key.location(), tag));
        }
        if (!remaining.startsWith("#")) {
            for (final Identifier identifier : BuiltInRegistries.BLOCK.keySet()) {
                AssistedBlockArgument.suggest(builder, "", identifier, remaining);
            }
        }
        return builder.buildFuture();
    }

    private static void suggest(final SuggestionsBuilder builder, final String prefix, final Identifier identifier, final String remaining) {
        if (identifier.toString().startsWith(remaining) || (identifier.getNamespace().equals(Key.MINECRAFT_NAMESPACE) && identifier.getPath().startsWith(remaining))) {
            builder.suggest(prefix + identifier);
        }
    }

    @Override
    public ArgumentType<Key> getNativeType() {
        return ArgumentTypes.key();
    }

}
