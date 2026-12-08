package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.command.view.SeleniumComponents;
import com.moonlightpowered.selenium.configuration.SeleniumConfigurations;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileLoader;
import com.moonlightpowered.selenium.permissions.SeleniumPermission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

@NullMarked
public final class ReloadSubcommand {
    private ReloadSubcommand() {
        throw new IllegalStateException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(ReloadSubcommand.class);

    public static LiteralArgumentBuilder<CommandSourceStack> create() {
        return Commands.literal("reload")
            .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_RELOAD))
            .executes(ReloadSubcommand::reload);
    }

    private static int reload(final CommandContext<CommandSourceStack> context) {
        final DedicatedServer server = (DedicatedServer) MinecraftServer.getServer();
        final List<Key> failed;
        try {
            SeleniumConfigurations.get().reloadConfigs(server);
            failed = CombatProfileLoader.reloadAll();
            CombatProfileLifecycle.resolveConfigured();
            ReloadSubcommand.refreshAll();
        } catch (final Exception e) {
            LOGGER.error("Failed to reload Selenium configurations", e);
            SeleniumComponents.sendError(context.getSource().getSender(), "Failed to reload configurations, check the console for details");
            return 0;
        }
        server.server.reloadCount++;

        final int worlds = Bukkit.getWorlds().size();
        final int profiles = CombatProfileLoader.keys().size();
        SeleniumComponents.send(context.getSource().getSender(), Component.text(
            "Reloaded global config, " + worlds + (worlds == 1 ? " world config" : " world configs") + " and " + profiles + (profiles == 1 ? " combat profile" : " combat profiles")
                + (failed.isEmpty() ? "" : " (" + ProfileManageCommands.failed(failed) + ")"),
            failed.isEmpty() ? SeleniumMessages.SUCCESS : SeleniumMessages.ERROR
        ));
        return Command.SINGLE_SUCCESS;
    }

    static void refreshAll() {
        for (final World world : Bukkit.getWorlds()) {
            for (final LivingEntity entity : world.getLivingEntities()) {
                CombatProfileLifecycle.refresh(entity);
            }
        }
    }

}
