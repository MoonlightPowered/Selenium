package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.command.view.CombatProfileView;
import com.moonlightpowered.selenium.command.view.SeleniumComponents;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileLoader;
import com.moonlightpowered.selenium.permissions.SeleniumPermission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@NullMarked
final class ProfileViewCommands {
    private ProfileViewCommands() {
        throw new IllegalStateException();
    }

    static int list(final CommandContext<CommandSourceStack> context) {
        final List<CombatProfile> profiles = CombatProfileLifecycle.all().stream()
            .sorted(Comparator.comparing(profile -> profile.key().asString()))
            .toList();
        ProfileViewCommands.sendList(context.getSource().getSender(), profiles, profiles.size() + " combat profiles:", "No combat profiles exist");
        return Command.SINGLE_SUCCESS;
    }

    static int listType(final CommandContext<CommandSourceStack> context) {
        final CombatType<?> type = context.getArgument(ProfileSubcommand.ARG_TYPE, CombatType.class);
        final List<CombatProfile> profiles = CombatProfileLoader.all().stream()
            .filter(stored -> stored.type() == type)
            .sorted(Comparator.comparing(stored -> stored.key().asString()))
            .map(CombatProfile.class::cast)
            .toList();
        ProfileViewCommands.sendList(context.getSource().getSender(), profiles, profiles.size() + " configured " + type.id() + " profiles:", "No configured " + type.id() + " profiles exist");
        return Command.SINGLE_SUCCESS;
    }

    private static void sendList(final CommandSender sender, final List<CombatProfile> profiles, final String header, final String empty) {
        if (profiles.isEmpty()) {
            SeleniumComponents.send(sender, Component.text(empty, SeleniumMessages.INFO));
            return;
        }
        final List<Component> lines = new ArrayList<>();
        lines.add(Component.text(header, SeleniumMessages.INFO));
        lines.addAll(CombatProfileView.list(profiles, CombatProfileLifecycle.countEntities()));
        SeleniumComponents.send(sender, lines);
    }

    static int info(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final Optional<CombatProfile> profile = ProfileViewCommands.profile(context);
        if (profile.isEmpty()) {
            return 0;
        }
        ProfileViewCommands.sendSection(sender, profile.get(), null);
        return Command.SINGLE_SUCCESS;
    }

    static int infoSection(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final Optional<CombatProfile> profile = ProfileViewCommands.profile(context);
        if (profile.isEmpty()) {
            return 0;
        }
        final String path = context.getArgument(ProfileSubcommand.ARG_PATH, String.class);
        if (CombatProfileView.isSection(profile.get(), path)) {
            ProfileViewCommands.sendSection(sender, profile.get(), path);
            return Command.SINGLE_SUCCESS;
        }
        // Single values show the section holding them
        if (CombatProfileEditor.paths(CombatProfileEditor.tree(profile.get())).contains(path)) {
            ProfileViewCommands.sendSection(sender, profile.get(), CombatProfileView.parent(path).orElse(null));
            return Command.SINGLE_SUCCESS;
        }
        SeleniumComponents.sendError(sender, "'" + path + "' is not a section of this profile");
        return 0;
    }

    private static Optional<CombatProfile> profile(final CommandContext<CommandSourceStack> context) {
        final Key key = context.getArgument(ProfileSubcommand.ARG_PROFILE, Key.class);
        final Optional<CombatProfile> profile = CombatProfileLifecycle.find(key);
        if (profile.isEmpty()) {
            SeleniumComponents.sendError(context.getSource().getSender(), "Combat profile " + key.asString() + " doesn't exist");
        }
        return profile;
    }

    /**
     * Sends the view of a section, marking the value the viewer is typing
     *
     * @param sender viewer
     * @param profile profile
     * @param section section, null for the summary
     */
    static void sendSection(final CommandSender sender, final CombatProfile profile, final @Nullable String section) {
        final String marked = sender instanceof final Player player ? ProfileEditInput.editing(player, profile.key()).orElse(null) : null;
        ProfileViewCommands.sendSection(sender, profile, section, marked);
    }

    /**
     * Sends the view of a section without marking anything, used to put players back in the menu
     * once an edit is over
     *
     * @param sender viewer
     * @param profile profile
     * @param section section, null for the summary
     */
    static void sendMenu(final CommandSender sender, final CombatProfile profile, final @Nullable String section) {
        ProfileViewCommands.sendSection(sender, profile, section, null);
    }

    private static void sendSection(final CommandSender sender, final CombatProfile profile, final @Nullable String section, final @Nullable String marked) {
        final boolean editable = sender.hasPermission(SeleniumPermission.COMMAND_PROFILE_MANAGE);
        if (section == null) {
            final CombatProfileLifecycle.EntityCount count = CombatProfileLifecycle.countEntities().getOrDefault(profile.key(), CombatProfileLifecycle.EntityCount.NONE);
            SeleniumComponents.sendPage(sender, CombatProfileView.summary(profile, editable, count));
            return;
        }
        SeleniumComponents.sendPage(sender, CombatProfileView.section(profile, section, editable, marked));
    }

}
