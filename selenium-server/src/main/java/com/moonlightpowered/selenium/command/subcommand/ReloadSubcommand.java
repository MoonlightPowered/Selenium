package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.configuration.SeleniumConfigurations;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileLoader;
import com.moonlightpowered.selenium.permissions.SeleniumPermission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.function.Predicate;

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
        final MinecraftServer server = MinecraftServer.getServer();
        try {
            SeleniumConfigurations.get().reloadConfigs(server);
            CombatProfileLoader.reloadAll(server);
            CombatProfileLifecycle.resolveConfigured(server);
            ReloadSubcommand.refreshEntities(_ -> true);
        } catch (final Exception e) {
            LOGGER.error("Failed to reload Selenium configurations", e);
            context.getSource().getSender().sendMessage(SeleniumMessages.error("Failed to reload configurations, check the console for details."));
            return 0;
        }
        server.server.reloadCount++;
        context.getSource().getSender().sendMessage(SeleniumMessages.info("Selenium configurations have been reloaded."));
        return Command.SINGLE_SUCCESS;
    }

    static void refreshEntities(final Predicate<LivingEntity> filter) {
        for (final World world : Bukkit.getWorlds()) {
            for (final LivingEntity entity : world.getLivingEntities()) {
                if (filter.test(entity)) {
                    ReloadSubcommand.refresh(entity);
                }
            }
        }
    }

    static void refresh(final Entity entity) {
        ((CraftEntity) entity).getHandle().selenium$refreshDetails();
    }

}
