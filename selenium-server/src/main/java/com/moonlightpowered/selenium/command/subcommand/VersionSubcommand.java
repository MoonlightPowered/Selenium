package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.permissions.SeleniumPermission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class VersionSubcommand {
    private VersionSubcommand() {
        throw new IllegalStateException();
    }

    public static LiteralArgumentBuilder<CommandSourceStack> create() {
        return Commands.literal("version")
            .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_VERSION))
            .executes(VersionSubcommand::version);
    }

    private static int version(final CommandContext<CommandSourceStack> context) {
        context.getSource().getSender().sendMessage(SeleniumMessages.prefixedInfo(
            "This server is running <name> version <version> (Implementing API version <api>)",
            Placeholder.unparsed("name", Bukkit.getName()),
            Placeholder.unparsed("version", Bukkit.getVersion()),
            Placeholder.unparsed("api", Bukkit.getBukkitVersion())
        ));
        return Command.SINGLE_SUCCESS;
    }

}
