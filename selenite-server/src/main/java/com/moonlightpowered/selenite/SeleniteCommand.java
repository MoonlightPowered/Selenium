package com.moonlightpowered.selenite;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.PaperCommands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import com.moonlightpowered.selenite.command.argument.CombatTypeArgument;
import com.moonlightpowered.selenite.configuration.IConfigReloadable;
import com.moonlightpowered.selenite.entity.CombatProfile;
import com.moonlightpowered.selenite.entity.combat.CombatType;
import com.moonlightpowered.selenite.key.SeleniteKey;
import com.moonlightpowered.selenite.service.CombatProfileService;
import com.moonlightpowered.selenite.service.ConfigHandlerService;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SeleniteCommand {

    private static final Component PREFIX = MiniMessage.miniMessage().deserialize("<white><gradient:#A8A8A8:#75FFEC:#00DBB9>Selenite</gradient> <color:#A8A8A8>⮞</color> </white>");
    private static final Component FEEDBACK_RELOAD_CONFIG_SUCCESS = PREFIX.append(Component.text("Selenite configurations have been reloaded.", NamedTextColor.WHITE));
    private static final Component FEEDBACK_RELOAD_CONFIG_FAILED = PREFIX.append(Component.text("Failed to reload configurations.", NamedTextColor.RED));
    private static final Component FEEDBACK_RELOAD_PROFILE_SUCCESS = PREFIX.append(Component.text("Selected entities combat profiles have been reloaded.", NamedTextColor.WHITE));
    private static final Component FEEDBACK_RELOAD_PROFILE_FAILED = PREFIX.append(Component.text("Failed to reload combat profiles.", NamedTextColor.RED));
    private static Component FEEDBACK_CURRENT_VERSION = null;

    public static void init() {

        LiteralCommandNode<CommandSourceStack> command = Commands.literal("selenite")
            .requires(s -> s.getSender().hasPermission("bukkit.command.selenite"))
            .then(Commands.literal("reload")
                .then(Commands.literal("configs")
                    .executes(ctx -> {
                        final CommandSender sender = ctx.getSource().getSender();
                        final MinecraftServer console = MinecraftServer.getServer();
                        try {
                            SeleniteConfig.getInstance().reload();
                            ConfigHandlerService.reloadAllConfigs();
                        } catch (Exception e) {
                            sender.sendMessage(FEEDBACK_RELOAD_CONFIG_FAILED);
                            console.server.getLogger().severe(e.getMessage());
                            return Command.SINGLE_SUCCESS;
                        }
                        console.server.reloadCount++;
                        sender.sendMessage(FEEDBACK_RELOAD_CONFIG_SUCCESS);
                        return Command.SINGLE_SUCCESS;
                    })
                )
                .then(Commands.literal("profiles")
                    .then(Commands.argument("targets", ArgumentTypes.entities())
                        .executes(ctx -> {
                            final EntitySelectorArgumentResolver resolver = ctx.getArgument("targets", EntitySelectorArgumentResolver.class);
                            final List<Entity> entities = resolver.resolve(ctx.getSource());
                            final CommandSender sender = ctx.getSource().getSender();
                            final MinecraftServer console = MinecraftServer.getServer();
                            try {
                                for (Entity entity : entities) {
                                    if (entity instanceof LivingEntity living && living.getCombatProfile() instanceof IConfigReloadable reloadable) {
                                        reloadable.reload();
                                    }
                                    ((CraftEntity) entity).getHandle().selenite$refreshDetails();
                                }
                            } catch (Exception e) {
                                sender.sendMessage(FEEDBACK_RELOAD_PROFILE_FAILED);
                                console.server.getLogger().severe(e.getMessage());
                                return Command.SINGLE_SUCCESS;
                            }
                            console.server.reloadCount++;
                            sender.sendMessage(FEEDBACK_RELOAD_PROFILE_SUCCESS);
                            return Command.SINGLE_SUCCESS;
                        })
                    )
                )
            )
            .then(Commands.literal("version")
                .executes(ctx -> {
                    if (FEEDBACK_CURRENT_VERSION == null) {
                        FEEDBACK_CURRENT_VERSION = PREFIX.append(Component.text("This server is running " + Bukkit.getName() + " version " + Bukkit.getVersion() + " (Implementing API version " + Bukkit.getBukkitVersion() + ")", NamedTextColor.WHITE));
                    }
                    ctx.getSource().getSender().sendMessage(FEEDBACK_CURRENT_VERSION);
                    return Command.SINGLE_SUCCESS;
                })
            )
            .then(Commands.literal("player")
                    .then(Commands.argument("players", ArgumentTypes.players())
                        .then(Commands.literal("set-profile")
                            .then(Commands.argument("key", ArgumentTypes.key())
                                .suggests((ctx, builder) -> {
                                    for (Key key : CombatProfileService.getCombatProfileKeys()) {
                                        builder.suggest(key.asString());
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    final PlayerSelectorArgumentResolver resolver = ctx.getArgument("players", PlayerSelectorArgumentResolver.class);
                                    final List<Player> players = resolver.resolve(ctx.getSource());
                                    final Key key = ctx.getArgument("key", Key.class);
                                    final CommandSender sender = ctx.getSource().getSender();

                                    Optional<Supplier<CombatProfile<?,?>>> generatorOptional = CombatProfileService.getProfileGeneratorByKey(key);
                                    if (generatorOptional.isEmpty()) {
                                        sender.sendMessage(PREFIX.append(Component.text("Combat profile doesn't exist", NamedTextColor.RED)));
                                        return Command.SINGLE_SUCCESS;
                                    }

                                    Supplier<CombatProfile<?,?>> generator = generatorOptional.get();
                                    for (Player player : players) {
                                        player.setCombatProfile(generator.get());
                                        ((CraftPlayer) player).getHandle().selenite$refreshDetails();
                                    }

                                    sender.sendMessage(PREFIX.append(Component.text(String.format("Combat profile assigned to %d players", players.size()), NamedTextColor.GREEN)));
                                    return Command.SINGLE_SUCCESS;
                                })
                            )
                        )
                        .then(Commands.literal("view-profile")
                            .executes(ctx -> {
                                final PlayerSelectorArgumentResolver resolver = ctx.getArgument("players", PlayerSelectorArgumentResolver.class);
                                final List<Player> players = resolver.resolve(ctx.getSource());
                                final CommandSender sender = ctx.getSource().getSender();

                                for (Player player : players) {
                                    sender.sendMessage(PREFIX.append(Component.text(String.format("%s is using %s combat profile", player.getName(), player.getCombatProfile().getKey().asString()))));
                                }

                                return Command.SINGLE_SUCCESS;
                            })
                        )
                    )
                // TODO: Implement command to assign combat profiles
            )
            .then(Commands.literal("combat-profile")
                .then(Commands.literal("create")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .then(Commands.argument("type", new CombatTypeArgument())
                            .executes(ctx -> {
                                //noinspection PatternValidation
                                final String name = ctx.getArgument("name", String.class);
                                final CombatType type = ctx.getArgument("type", CombatType.class);
                                final CommandSender sender = ctx.getSource().getSender();

                                final Pattern pattern = Pattern.compile(KeyPattern.VALUE_PATTERN);
                                final Matcher matcher = pattern.matcher(name);
                                if (!matcher.matches()) {
                                    sender.sendMessage(PREFIX.append(Component.text("Invalid keys in name, only alphanumeric characters allowed", NamedTextColor.RED)));
                                    return Command.SINGLE_SUCCESS;
                                }

                                //noinspection PatternValidation
                                if (ConfigHandlerService.createCombatProfile(SeleniteKey.key(name), type)) {
                                    sender.sendMessage(PREFIX.append(Component.text("Created combat profile", NamedTextColor.GREEN)));
                                    return Command.SINGLE_SUCCESS;
                                }

                                sender.sendMessage(PREFIX.append(Component.text("Combat profile already exists", NamedTextColor.RED)));
                                return Command.SINGLE_SUCCESS;
                            })
                        )
                    )
                )
                .then(Commands.literal("edit")
                    // TODO: Implement command to edit combat profiles via dialogs
                )
                .then(Commands.literal("delete")
                    .then(Commands.argument("key", ArgumentTypes.key())
                        .suggests((ctx, builder) -> {
                            for (Key key : ConfigHandlerService.getCombatProfileKeys()) {
                                builder.suggest(key.asString());
                            }
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            final Key key = ctx.getArgument("key", Key.class);
                            final CommandSender sender = ctx.getSource().getSender();

                            if (ConfigHandlerService.deleteCombatProfile(key)) {
                                sender.sendMessage(PREFIX.append(Component.text("Deleted combat profile", NamedTextColor.GREEN)));
                                return Command.SINGLE_SUCCESS;
                            }

                            sender.sendMessage(PREFIX.append(Component.text("Combat profile doesn't exist", NamedTextColor.RED)));
                            return Command.SINGLE_SUCCESS;
                        })
                    )
                )
            )
            .build();

        PaperCommands.INSTANCE.registerWithFlagsInternal(null, "pufferfish", "Selenite", command, "Selenite related commands", List.of(), Set.of());

    }

}
