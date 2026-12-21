package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.command.view.AssistedBlocks;
import com.moonlightpowered.selenium.command.view.CombatProfileFeedback;
import com.moonlightpowered.selenium.command.view.CombatProfileView;
import com.moonlightpowered.selenium.command.view.ProfileClickCommands;
import com.moonlightpowered.selenium.command.view.SeleniumComponents;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@NullMarked
final class ProfileEditCommands {
    private ProfileEditCommands() {
        throw new IllegalStateException();
    }

    static int set(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final String path = context.getArgument(ProfileSubcommand.ARG_PATH, String.class);
        final String value = context.getArgument(ProfileSubcommand.ARG_VALUE, String.class);
        final CombatProfileEditor.Result result = CombatProfileEditor.set(stored, path, value);
        return ProfileEditCommands.reply(sender, stored, CombatProfileView.parentOrNull(path), result, CombatProfileFeedback.set(stored, path, value, result), false);
    }

    static int reset(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final String path = context.getArgument(ProfileSubcommand.ARG_PATH, String.class);
        final CombatProfileEditor.Result result = CombatProfileEditor.reset(stored, path);
        final CombatProfileFeedback.Reply reply = new CombatProfileFeedback.Reply(CombatProfileFeedback.reset(stored, path, result), null, null);
        return ProfileEditCommands.reply(sender, stored, CombatProfileFeedback.sectionOf(stored, path), result, reply, false);
    }

    static int addBlock(final CommandContext<CommandSourceStack> context) {
        return ProfileEditCommands.addBlock(context, false);
    }

    static int removeBlock(final CommandContext<CommandSourceStack> context) {
        return ProfileEditCommands.removeBlock(context, false);
    }

    static int setBlockFlag(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final String block = context.getArgument(ProfileSubcommand.ARG_BLOCK, String.class);
        final CombatProfileEditor.AssistedFlag flag = context.getArgument(ProfileSubcommand.ARG_FLAG, CombatProfileEditor.AssistedFlag.class);
        final boolean enabled = context.getArgument(ProfileSubcommand.ARG_ENABLED, Boolean.class);
        return ProfileEditCommands.setBlockFlag(sender, stored, block, flag, enabled, false);
    }

    // Editor menu, every form is players only and quiet

    /**
     * Lets a player type the value of a path into the chat, booleans are toggled right away
     */
    static int edit(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final String path = context.getArgument(ProfileSubcommand.ARG_PATH, String.class);
        if (!(sender instanceof final Player player)) {
            SeleniumComponents.sendError(sender, "Only players can edit in chat, use /selenium profile set " + ProfileClickCommands.profile(stored.key()) + " " + path + " <value>");
            return 0;
        }

        final Optional<CombatProfileEditor.ValueKind> kind = CombatProfileEditor.kind(stored, path);
        if (kind.isEmpty()) {
            SeleniumComponents.send(sender, CombatProfileFeedback.notAValue(stored, path));
            return 0;
        }
        if (kind.get() == CombatProfileEditor.ValueKind.BOOLEAN) {
            final boolean current = Boolean.parseBoolean(CombatProfileEditor.value(CombatProfileEditor.tree(stored), path).orElse("false"));
            final String value = String.valueOf(!current);
            final CombatProfileEditor.Result result = CombatProfileEditor.set(stored, path, value);
            return ProfileEditCommands.reply(sender, stored, CombatProfileView.parentOrNull(path), result, CombatProfileFeedback.set(stored, path, value, result), true);
        }

        ProfileEditInput.begin(player, stored, path);
        ProfileViewCommands.sendSection(player, stored, CombatProfileView.parentOrNull(path));
        return Command.SINGLE_SUCCESS;
    }

    static int editAddBlock(final CommandContext<CommandSourceStack> context) {
        if (!ProfileEditCommands.checkPlayer(context, "add")) {
            return 0;
        }
        return ProfileEditCommands.addBlock(context, true);
    }

    static int editRemoveBlock(final CommandContext<CommandSourceStack> context) {
        if (!ProfileEditCommands.checkPlayer(context, "remove")) {
            return 0;
        }
        return ProfileEditCommands.removeBlock(context, true);
    }

    /**
     * Toggles a flag of an assisted block
     */
    static int editBlockFlag(final CommandContext<CommandSourceStack> context) {
        if (!ProfileEditCommands.checkPlayer(context, "flag")) {
            return 0;
        }
        final CommandSender sender = context.getSource().getSender();
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final String block = context.getArgument(ProfileSubcommand.ARG_BLOCK, String.class);
        final CombatProfileEditor.AssistedFlag flag = context.getArgument(ProfileSubcommand.ARG_FLAG, CombatProfileEditor.AssistedFlag.class);

        final String canonical = AssistedBlocks.canonical(block);
        final Optional<CombatProfileEditor.AssistedEntry> entry = CombatProfileEditor.assistedBlocks(CombatProfileEditor.tree(stored)).stream()
            .filter(candidate -> AssistedBlocks.canonical(candidate.block()).equals(canonical))
            .findFirst();
        if (entry.isEmpty()) {
            final CombatProfileEditor.Result rejected = new CombatProfileEditor.Result.Rejected("is not an assisted block");
            return ProfileEditCommands.reply(sender, stored, CombatProfileView.ASSISTED_BLOCKS_SECTION, rejected, CombatProfileFeedback.flagSet(stored, block, flag, true, rejected), true);
        }
        return ProfileEditCommands.setBlockFlag(sender, stored, block, flag, !entry.get().flag(flag), true);
    }

    // Shared

    private static int addBlock(final CommandContext<CommandSourceStack> context, final boolean quiet) {
        final CommandSender sender = context.getSource().getSender();
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final String block = context.getArgument(ProfileSubcommand.ARG_BLOCK, String.class);
        final CombatProfileEditor.Result result = CombatProfileEditor.addAssistedBlock(stored, block);
        return ProfileEditCommands.reply(sender, stored, CombatProfileView.ASSISTED_BLOCKS_SECTION, result, CombatProfileFeedback.blockAdded(stored, block, result), quiet);
    }

    private static int removeBlock(final CommandContext<CommandSourceStack> context, final boolean quiet) {
        final CommandSender sender = context.getSource().getSender();
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final String block = context.getArgument(ProfileSubcommand.ARG_BLOCK, String.class);
        final CombatProfileEditor.Result result = CombatProfileEditor.removeAssistedBlock(stored, block);
        return ProfileEditCommands.reply(sender, stored, CombatProfileView.ASSISTED_BLOCKS_SECTION, result, CombatProfileFeedback.blockRemoved(stored, block, result), quiet);
    }

    private static int setBlockFlag(final CommandSender sender, final ConfiguredCombatProfile stored, final String block, final CombatProfileEditor.AssistedFlag flag, final boolean enabled, final boolean quiet) {
        final CombatProfileEditor.Result result = CombatProfileEditor.setAssistedFlag(stored, block, flag, enabled);
        return ProfileEditCommands.reply(sender, stored, CombatProfileView.ASSISTED_BLOCKS_SECTION, result, CombatProfileFeedback.flagSet(stored, block, flag, enabled, result), quiet);
    }

    /**
     * Rejects the editor forms of {@code blocks} when run by the console, pointing at the typed command
     *
     * @param context context
     * @param action blocks subcommand to point at
     * @return true for players
     */
    private static boolean checkPlayer(final CommandContext<CommandSourceStack> context, final String action) {
        final CommandSender sender = context.getSource().getSender();
        if (sender instanceof Player) {
            return true;
        }
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        SeleniumComponents.sendError(sender, "Only players can use the editor, use /selenium profile blocks " + action + " " + ProfileClickCommands.profile(stored.key()) + " ...");
        return false;
    }

    /**
     * Suggests the current and default value of a path, and both booleans for toggles
     */
    static CompletableFuture<Suggestions> suggestValue(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final ConfiguredCombatProfile stored;
        final String path;
        try {
            stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
            path = context.getArgument(ProfileSubcommand.ARG_PATH, String.class);
        } catch (final IllegalArgumentException e) {
            return builder.buildFuture();
        }
        final Optional<CombatProfileEditor.ValueKind> kind = CombatProfileEditor.kind(stored, path);
        if (kind.isEmpty()) {
            return builder.buildFuture();
        }

        final List<String> values = new ArrayList<>();
        CombatProfileEditor.value(CombatProfileEditor.tree(stored), path).ifPresent(values::add);
        CombatProfileEditor.value(CombatProfileEditor.defaults(stored), path).ifPresent(values::add);
        if (kind.get() == CombatProfileEditor.ValueKind.BOOLEAN) {
            values.addAll(List.of("true", "false"));
        }
        values.stream().distinct().filter(value -> value.startsWith(builder.getRemaining())).forEach(builder::suggest);
        return builder.buildFuture();
    }

    /**
     * Replies to an edit. Rejected edits only get the error. Otherwise players are put back in the
     * menu they edited from; typed commands follow it with the confirmation, the editor (quiet) only
     * with the changes picked up from the file, and puts the trace on the action bar.
     *
     * @param sender sender
     * @param stored edited profile
     * @param section section holding the edited path, null for the summary
     * @param result result of the edit
     * @param reply reply
     * @param quiet whether the edit comes from the editor, only for players
     * @return command result
     */
    private static int reply(final CommandSender sender, final ConfiguredCombatProfile stored, final @Nullable String section, final CombatProfileEditor.Result result, final CombatProfileFeedback.Reply reply, final boolean quiet) {
        if (result instanceof CombatProfileEditor.Result.Rejected) {
            SeleniumComponents.send(sender, reply.confirmation());
            return 0;
        }
        if (!(sender instanceof final Player player)) {
            SeleniumComponents.send(sender, reply.confirmation());
            return Command.SINGLE_SUCCESS;
        }
        ProfileViewCommands.sendSection(player, stored, section);
        if (!quiet) {
            SeleniumComponents.send(player, reply.confirmation());
            return Command.SINGLE_SUCCESS;
        }
        final @Nullable Component alsoApplied = reply.alsoApplied();
        if (alsoApplied != null) {
            SeleniumComponents.send(player, alsoApplied);
        }
        final @Nullable Component trace = reply.trace();
        if (trace != null) {
            player.sendActionBar(trace);
        }
        return Command.SINGLE_SUCCESS;
    }

}
