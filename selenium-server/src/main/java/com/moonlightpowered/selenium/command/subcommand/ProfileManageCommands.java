package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.command.view.ButtonLabel;
import com.moonlightpowered.selenium.command.view.CombatProfileFeedback;
import com.moonlightpowered.selenium.command.view.ProfileClickCommands;
import com.moonlightpowered.selenium.command.view.SeleniumComponents;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileLoader;
import com.moonlightpowered.selenium.key.SeleniumKey;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@NullMarked
final class ProfileManageCommands {
    private ProfileManageCommands() {
        throw new IllegalStateException();
    }

    private static final String DISPLAY_NAME_PATH = "details.display-name";

    // Failed profiles named by a reload before the rest are counted
    private static final int FAILED_NAMED = 3;

    static int create(final CommandContext<CommandSourceStack> context) {
        return ProfileManageCommands.create(context, null);
    }

    static int createNamed(final CommandContext<CommandSourceStack> context) {
        return ProfileManageCommands.create(context, context.getArgument(ProfileSubcommand.ARG_DISPLAY_NAME, String.class));
    }

    private static int create(final CommandContext<CommandSourceStack> context, final @Nullable String displayName) {
        final CommandSender sender = context.getSource().getSender();
        final CombatType<?> type = context.getArgument(ProfileSubcommand.ARG_TYPE, CombatType.class);
        final String name = context.getArgument(ProfileSubcommand.ARG_NAME, String.class);
        final CombatProfileLoader.Result result = CombatProfileLoader.create(type, name);
        final String success = "Created " + type.id() + " combat profile ";
        final Optional<ConfiguredCombatProfile> stored = SeleniumKey.tryParse(name).flatMap(CombatProfileLoader::find);
        if (result != CombatProfileLoader.Result.SUCCESS || displayName == null || stored.isEmpty()) {
            ProfileManageCommands.sendResult(sender, result, name, success);
            return result == CombatProfileLoader.Result.SUCCESS ? Command.SINGLE_SUCCESS : 0;
        }

        // The profile exists either way, only its display name may be missing
        final CombatProfileEditor.Result named = CombatProfileEditor.set(stored.get(), ProfileManageCommands.DISPLAY_NAME_PATH, displayName);
        final Component detail = named instanceof final CombatProfileEditor.Result.Rejected rejected
            ? Component.text(", but its display name could not be set: " + rejected.reason(), SeleniumMessages.ERROR)
            : Component.text().append(Component.text(" named ", SeleniumMessages.SUCCESS)).append(stored.get().displayName()).build();
        ProfileManageCommands.sendCreated(sender, stored.get().key(), Component.text()
            .append(Component.text(success + stored.get().key().asString(), SeleniumMessages.SUCCESS))
            .append(detail)
            .build());
        return Command.SINGLE_SUCCESS;
    }

    static int copy(final CommandContext<CommandSourceStack> context) {
        final ConfiguredCombatProfile source = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final String name = context.getArgument(ProfileSubcommand.ARG_NAME, String.class);
        final CombatProfileLoader.Result result = CombatProfileLoader.copy(source, name);
        ProfileManageCommands.sendResult(context.getSource().getSender(), result, name, "Copied " + source.key().asString() + " into combat profile ");
        return result == CombatProfileLoader.Result.SUCCESS ? Command.SINGLE_SUCCESS : 0;
    }

    static int delete(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        // Counted before, deleting moves them to the default profile
        final int users = CombatProfileLifecycle.countEntities().getOrDefault(stored.key(), CombatProfileLifecycle.EntityCount.NONE).total();
        final CombatProfileLoader.Result result = CombatProfileLoader.delete(stored.key());
        if (result != CombatProfileLoader.Result.SUCCESS) {
            ProfileManageCommands.sendResult(sender, result, stored.key().value(), "");
            return 0;
        }
        // Once gone, so ending the sessions doesn't send a view of the deleted profile
        ProfileEditInput.endAll(stored.key());
        final String moved = users == 0 ? "" : ", " + users + (users == 1 ? " entity" : " entities") + " moved to " + CombatProfileLifecycle.defaultProfile().key().asString();
        SeleniumComponents.send(sender, Component.text("Deleted " + stored.key().asString() + moved, SeleniumMessages.SUCCESS));
        return Command.SINGLE_SUCCESS;
    }

    static int reload(final CommandContext<CommandSourceStack> context) {
        final ConfiguredCombatProfile stored = context.getArgument(ProfileSubcommand.ARG_PROFILE, ConfiguredCombatProfile.class);
        final CombatProfileEditor.Result result = CombatProfileEditor.reload(stored);
        SeleniumComponents.send(context.getSource().getSender(), CombatProfileFeedback.reloaded(stored, result));
        return result instanceof CombatProfileEditor.Result.Rejected ? 0 : Command.SINGLE_SUCCESS;
    }

    static int reloadAll(final CommandContext<CommandSourceStack> context) {
        final Set<Key> before = Set.copyOf(CombatProfileLoader.keys());
        final List<Key> failed = CombatProfileLoader.reloadAll();
        CombatProfileLifecycle.resolveConfigured();
        ReloadSubcommand.refreshAll();
        final Set<Key> after = Set.copyOf(CombatProfileLoader.keys());

        final Set<Key> added = new HashSet<>(after);
        added.removeAll(before);
        final Set<Key> removed = new HashSet<>(before);
        removed.removeAll(after);

        final List<String> details = new ArrayList<>();
        if (!added.isEmpty()) {
            details.add(added.size() + " added");
        }
        if (!removed.isEmpty()) {
            details.add(removed.size() + " removed");
        }
        if (!failed.isEmpty()) {
            details.add(ProfileManageCommands.failed(failed));
        }
        SeleniumComponents.send(context.getSource().getSender(), Component.text(
            "Reloaded " + after.size() + " configured profiles" + (details.isEmpty() ? "" : " (" + String.join(", ", details) + ")"),
            failed.isEmpty() ? SeleniumMessages.SUCCESS : SeleniumMessages.ERROR
        ));
        return failed.isEmpty() ? Command.SINGLE_SUCCESS : 0;
    }

    /**
     * Describes profiles that failed to reload, like {@code 1 failed: selenium:hcf, see console}
     *
     * @param failed keys of the profiles
     * @return description
     */
    static String failed(final List<Key> failed) {
        final List<String> named = failed.subList(0, Math.min(failed.size(), ProfileManageCommands.FAILED_NAMED)).stream().map(Key::asString).toList();
        final String more = failed.size() > ProfileManageCommands.FAILED_NAMED ? " and " + (failed.size() - ProfileManageCommands.FAILED_NAMED) + " more" : "";
        return failed.size() + " failed: " + String.join(", ", named) + more + ", see console";
    }

    /**
     * Sends the confirmation of a new profile, with a button to open it for players
     */
    private static void sendCreated(final CommandSender sender, final Key key, final Component message) {
        if (!(sender instanceof Player)) {
            SeleniumComponents.send(sender, message);
            return;
        }
        SeleniumComponents.send(sender, Component.text()
            .append(message)
            .append(Component.space())
            .append(SeleniumComponents.button(ButtonLabel.EDIT, ProfileClickCommands.info(key), "View and edit " + key.asString()))
            .build());
    }

    private static void sendResult(final CommandSender sender, final CombatProfileLoader.Result result, final String name, final String success) {
        final String profile = SeleniumKey.tryParse(name).map(Key::asString).orElse(name);
        switch (result) {
            case SUCCESS -> {
                final Component line = Component.text(success + profile, SeleniumMessages.SUCCESS);
                SeleniumKey.tryParse(name).ifPresentOrElse(
                    key -> ProfileManageCommands.sendCreated(sender, key, line),
                    () -> SeleniumComponents.send(sender, line)
                );
            }
            case INVALID_NAME -> SeleniumComponents.sendError(sender, name + " is not a valid name, only lowercase letters, numbers, '.', '-', '_' and '/' are allowed");
            case ALREADY_EXISTS -> SeleniumComponents.sendError(sender, "Combat profile " + profile + " already exists");
            case NOT_FOUND -> SeleniumComponents.sendError(sender, "Combat profile " + profile + " doesn't exist");
            case FAILED -> SeleniumComponents.sendError(sender, "Something went wrong with combat profile " + profile + ", check the console for details");
        }
    }

}
