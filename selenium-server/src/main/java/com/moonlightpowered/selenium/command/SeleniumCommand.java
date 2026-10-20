package com.moonlightpowered.selenium.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.moonlightpowered.selenium.command.argument.CombatProfileArgument;
import com.moonlightpowered.selenium.command.argument.CombatProfileConfigArgument;
import com.moonlightpowered.selenium.configuration.IDialogEditable;
import com.moonlightpowered.selenium.configuration.SeleniumGlobalConfig;
import com.moonlightpowered.selenium.configuration.misc.LocatableConfigContainer;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.PaperCommands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import com.moonlightpowered.selenium.command.argument.CombatTypeArgument;
import com.moonlightpowered.selenium.configuration.IConfigReloadable;
import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.key.SeleniumKey;
import com.moonlightpowered.selenium.service.CombatProfileService;
import com.moonlightpowered.selenium.service.ConfigHandlerService;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SeleniumCommand {

    private static final Component PREFIX = MiniMessage.miniMessage().deserialize("<white><gradient:#75FFEC:#A8A8A8:#75FFEC>Selenium</gradient> <color:#A8A8A8>⮞</color> </white>");
    private static final Component FEEDBACK_RELOAD_CONFIG_SUCCESS = PREFIX.append(Component.text("Selenium configurations have been reloaded.", NamedTextColor.WHITE));
    private static final Component FEEDBACK_RELOAD_CONFIG_FAILED = PREFIX.append(Component.text("Failed to reload configurations.", NamedTextColor.RED));
    private static final Component FEEDBACK_RELOAD_PROFILE_SUCCESS = PREFIX.append(Component.text("Selected entities combat profiles have been reloaded.", NamedTextColor.WHITE));
    private static final Component FEEDBACK_RELOAD_PROFILE_FAILED = PREFIX.append(Component.text("Failed to reload combat profiles.", NamedTextColor.RED));
    private static Component FEEDBACK_CURRENT_VERSION = null;

    public static void init() {

        LiteralCommandNode<CommandSourceStack> command = Commands.literal("selenium")
            .requires(s -> s.getSender().hasPermission("bukkit.command.selenium"))
            .then(Commands.literal("reload")
                .then(Commands.literal("configs")
                    .executes(ctx -> {
                        final CommandSender sender = ctx.getSource().getSender();
                        final MinecraftServer console = MinecraftServer.getServer();
                        try {
                            SeleniumGlobalConfig.getInstance().reload();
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
                                    ((CraftEntity) entity).getHandle().selenium$refreshDetails();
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
                                if (ConfigHandlerService.createCombatProfile(SeleniumKey.key(name), type)) {
                                    sender.sendMessage(PREFIX.append(Component.text("Created combat profile", NamedTextColor.GREEN)));
                                    return Command.SINGLE_SUCCESS;
                                }

                                sender.sendMessage(PREFIX.append(Component.text("Failed to create combat profile", NamedTextColor.RED)));
                                return Command.SINGLE_SUCCESS;
                            })
                        )
                    )
                )
                .then(Commands.literal("edit")
                    .requires(s -> s.getSender() instanceof Player)
                    .then(Commands.argument("profile", new CombatProfileConfigArgument())
                        .executes(ctx -> {
                            final Player player = (Player) ctx.getSource().getSender();
                            final LocatableConfigContainer<?> container = ctx.getArgument("profile", LocatableConfigContainer.class);
                            if (!(container.config() instanceof IDialogEditable editable)) {
                                throw new IllegalStateException("Configs should be editable via dialogs");
                            }

                            player.showDialog(
                                Dialog.create(builder -> builder.empty().base(editable.getEditDialogPrompt()).type(
                                    DialogType.confirmation(
                                        ActionButton.builder(Component.text("Confirm", TextColor.color(0x34C75A)))
                                            .tooltip(Component.text("The profile will be saved"))
                                            .action(DialogAction.customClick(editable.getEditDialogConfirmationKey(), null))
                                            .build(),
                                        ActionButton.builder(Component.text("Cancel", TextColor.color(0xFF5252)))
                                            .tooltip(Component.text("No changes will be made"))
                                            .action(DialogAction.customClick(editable.getEditDialogCancellationKey(), null))
                                            .build()
                                    )
                                ))
                            );

                            return Command.SINGLE_SUCCESS;
                        })
                    )
                )
                .then(Commands.literal("delete")
                    .then(Commands.argument("key", new CombatProfileArgument())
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
                .then(Commands.literal("player")
                    .then(Commands.argument("players", ArgumentTypes.players())
                        .then(Commands.literal("set")
                            .then(Commands.argument("key", new CombatProfileArgument())
                                .executes(ctx -> {
                                    final PlayerSelectorArgumentResolver resolver = ctx.getArgument("players", PlayerSelectorArgumentResolver.class);
                                    final List<Player> players = resolver.resolve(ctx.getSource());
                                    final Key key = ctx.getArgument("key", Key.class);
                                    final CommandSender sender = ctx.getSource().getSender();

                                    Optional<Supplier<CombatProfile<?,?,?>>> generatorOptional = CombatProfileService.getProfileGeneratorByKey(key);
                                    if (generatorOptional.isEmpty()) {
                                        sender.sendMessage(PREFIX.append(Component.text("Combat profile doesn't exist", NamedTextColor.RED)));
                                        return Command.SINGLE_SUCCESS;
                                    }

                                    for (Player player : players) {
                                        player.setCombatProfileByKey(key);
                                    }

                                    sender.sendMessage(PREFIX.append(Component.text(String.format("Combat profile assigned to %d players", players.size()), NamedTextColor.GREEN)));
                                    return Command.SINGLE_SUCCESS;
                                })
                            )
                        )
                        .then(Commands.literal("view")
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
                )
            )
            .build();

        PaperCommands.INSTANCE.registerWithFlagsInternal(null, "pufferfish", "Selenium", command, "Selenium related commands", List.of(), Set.of());

    }

}
