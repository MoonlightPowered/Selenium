package com.moonlightpowered.selenium.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import com.moonlightpowered.selenium.command.subcommand.ProfileSubcommand;
import com.moonlightpowered.selenium.command.subcommand.ReloadSubcommand;
import com.moonlightpowered.selenium.command.subcommand.VersionSubcommand;
import com.moonlightpowered.selenium.permissions.SeleniumPermission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.PaperCommands;
import org.jspecify.annotations.NullMarked;
import java.util.List;
import java.util.Set;

/**
 * Root {@code /selenium} command, each subcommand lives in its own class
 */
@NullMarked
public final class SeleniumCommand {
    private SeleniumCommand() {
        throw new IllegalStateException();
    }

    public static void init() {
        final LiteralCommandNode<CommandSourceStack> command = Commands.literal("selenium")
            .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_BASE))
            .then(VersionSubcommand.create())
            .then(ReloadSubcommand.create())
            .then(ProfileSubcommand.create())
            .build();

        PaperCommands.INSTANCE.registerWithFlagsInternal(null, "moonlight", "Selenium", command, "Selenium related commands", List.of(), Set.of());
    }

}
