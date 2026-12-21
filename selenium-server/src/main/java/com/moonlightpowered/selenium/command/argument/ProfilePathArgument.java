package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Path inside a combat profile, like {@code knockback.horizontal}. Paths only contain characters a
 * single word allows, they are checked by the command since what exists depends on the profile.
 * Suggestions complete one segment at a time.
 */
@NullMarked
public final class ProfilePathArgument implements CustomArgumentType.Converted<String, String> {

    public enum Kind {
        /**
         * Single values, accepted by {@code set} and {@code edit}
         */
        VALUE,
        /**
         * Single values, sections and lists, accepted by {@code reset}
         */
        RESETTABLE,
        /**
         * Sections, accepted by {@code info}
         */
        SECTION,
    }

    private final String profileArgument;
    private final Kind kind;

    /**
     * @param profileArgument name of the argument holding the profile, either a {@link Key} or a {@link CombatProfile}
     * @param kind paths to suggest
     */
    public ProfilePathArgument(final String profileArgument, final Kind kind) {
        this.profileArgument = profileArgument;
        this.kind = kind;
    }

    @Override
    public String convert(final String nativeType) {
        return nativeType.toLowerCase(Locale.ROOT);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        final @Nullable CombatProfile profile = ProfilePathArgument.profile(context, this.profileArgument);
        if (profile == null) {
            return builder.buildFuture();
        }
        ProfilePathArgument.suggest(builder, this.candidates(profile));
        return builder.buildFuture();
    }

    private Collection<String> candidates(final CombatProfile profile) {
        if (this.kind == Kind.SECTION) {
            return CombatProfileEditor.sections(CombatProfileEditor.tree(profile));
        }
        if (!(profile instanceof final ConfiguredCombatProfile stored)) {
            return List.of();
        }
        final List<String> paths = new ArrayList<>(CombatProfileEditor.editablePaths(stored));
        if (this.kind == Kind.RESETTABLE) {
            paths.addAll(CombatProfileEditor.sections(CombatProfileEditor.defaults(stored)));
            paths.add(CombatProfileEditor.ASSISTED_BLOCKS_PATH);
        }
        return paths;
    }

    /**
     * Profile given to an earlier argument
     *
     * @param context context
     * @param name name of the argument
     * @return profile, null if the argument is missing or the profile no longer exists
     */
    static @Nullable CombatProfile profile(final CommandContext<?> context, final String name) {
        final Object argument;
        try {
            argument = context.getArgument(name, Object.class);
        } catch (final IllegalArgumentException e) {
            return null;
        }
        if (argument instanceof final CombatProfile profile) {
            return profile;
        }
        if (argument instanceof final Key key) {
            return CombatProfileLifecycle.find(key).orElse(null);
        }
        return null;
    }

    /**
     * Suggests the paths starting with the input, cut after the segment being typed, so
     * {@code kn} suggests {@code knockback.} rather than every path under it
     */
    private static void suggest(final SuggestionsBuilder builder, final Collection<String> paths) {
        final String remaining = builder.getRemainingLowerCase();
        final int depth = (int) remaining.chars().filter(character -> character == '.').count();
        final Set<String> suggestions = new LinkedHashSet<>();
        for (final String path : paths) {
            if (!path.startsWith(remaining)) {
                continue;
            }
            int cut = -1;
            for (int i = 0; i <= depth; i++) {
                cut = path.indexOf('.', cut + 1);
                if (cut < 0) {
                    break;
                }
            }
            suggestions.add(cut < 0 ? path : path.substring(0, cut + 1));
        }
        suggestions.forEach(builder::suggest);
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.word();
    }

}
