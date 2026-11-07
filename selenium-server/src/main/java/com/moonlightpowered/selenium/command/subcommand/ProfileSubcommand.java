package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatProfileRegistry;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.command.argument.CombatProfileArgument;
import com.moonlightpowered.selenium.command.argument.ConfiguredProfileArgument;
import com.moonlightpowered.selenium.command.argument.EnumArgument;
import com.moonlightpowered.selenium.command.argument.ProfileNameArgument;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileStore;
import com.moonlightpowered.selenium.configuration.profile.StoredProfile;
import com.moonlightpowered.selenium.key.SeleniumKey;
import com.moonlightpowered.selenium.permissions.SeleniumPermission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Combat Profiles subcommand
 *
 * <pre>
 * /selenium profile list
 * /selenium profile info &lt;profile&gt;
 * /selenium profile create &lt;type&gt; &lt;name&gt;
 * /selenium profile copy &lt;configured-profile&gt; &lt;name&gt;
 * /selenium profile delete &lt;configured-profile&gt;
 * /selenium profile reload [&lt;configured-profile&gt;]
 * /selenium profile assign &lt;entities&gt; &lt;profile&gt;
 * /selenium profile get &lt;entities&gt;
 * </pre>
 */
@NullMarked
public final class ProfileSubcommand {
    private ProfileSubcommand() {
        throw new IllegalStateException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileSubcommand.class);

    private static final String ARG_PROFILE = "profile";
    private static final String ARG_TYPE = "type";
    private static final String ARG_NAME = "name";
    private static final String ARG_TARGETS = "targets";

    public static LiteralArgumentBuilder<CommandSourceStack> create() {
        return Commands.literal("profile")
            .then(Commands.literal("list")
                .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_PROFILE_VIEW))
                .executes(ProfileSubcommand::list)
            )
            .then(Commands.literal("info")
                .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_PROFILE_VIEW))
                .then(Commands.argument(ARG_PROFILE, new CombatProfileArgument())
                    .executes(ProfileSubcommand::info)
                )
            )
            .then(Commands.literal("create")
                .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(Commands.argument(ARG_TYPE, new EnumArgument<>(CombatType.class))
                    .then(Commands.argument(ARG_NAME, new ProfileNameArgument())
                        .executes(ProfileSubcommand::create)
                    )
                )
            )
            .then(Commands.literal("copy")
                .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(Commands.argument(ARG_PROFILE, new ConfiguredProfileArgument())
                    .then(Commands.argument(ARG_NAME, new ProfileNameArgument())
                        .executes(ProfileSubcommand::copy)
                    )
                )
            )
            .then(Commands.literal("delete")
                .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(Commands.argument(ARG_PROFILE, new ConfiguredProfileArgument())
                    .executes(ProfileSubcommand::delete)
                )
            )
            .then(Commands.literal("reload")
                .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .executes(ProfileSubcommand::reloadAll)
                .then(Commands.argument(ARG_PROFILE, new ConfiguredProfileArgument())
                    .executes(ProfileSubcommand::reload)
                )
            )
            .then(Commands.literal("assign")
                .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_PROFILE_ASSIGN))
                .then(Commands.argument(ARG_TARGETS, ArgumentTypes.entities())
                    .then(Commands.argument(ARG_PROFILE, new CombatProfileArgument())
                        .executes(ProfileSubcommand::assign)
                    )
                )
            )
            .then(Commands.literal("get")
                .requires(source -> source.getSender().hasPermission(SeleniumPermission.COMMAND_PROFILE_VIEW))
                .then(Commands.argument(ARG_TARGETS, ArgumentTypes.entities())
                    .executes(ProfileSubcommand::get)
                )
            );
    }

    private static int list(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final List<Key> keys = CombatProfileRegistry.keys().stream()
            .sorted(Comparator.comparing(Key::asString))
            .toList();

        sender.sendMessage(SeleniumMessages.prefixedInfo("<count> combat profiles are registered:", Placeholder.unparsed("count", String.valueOf(keys.size()))));
        for (final Key key : keys) {
            sender.sendMessage(SeleniumMessages.info(
                "<gray>-</gray> <profile> <gray>(<origin>)</gray>",
                Placeholder.unparsed("profile", key.asString()),
                Placeholder.unparsed("origin", ProfileSubcommand.describeOrigin(key))
            ));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int info(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final Key key = context.getArgument(ARG_PROFILE, Key.class);
        final Optional<CombatProfile<?,?,?>> profile = CombatProfileRegistry.findFactory(key).map(Supplier::get);
        if (profile.isEmpty()) {
            sender.sendMessage(SeleniumMessages.prefixedError("Combat profile <profile> doesn't exist", Placeholder.unparsed("profile", key.asString())));
            return 0;
        }

        sender.sendMessage(SeleniumMessages.prefixedInfo("Combat profile <profile>:", Placeholder.unparsed("profile", key.asString())));
        sender.sendMessage(SeleniumMessages.info("<gray>-</gray> Display name: <name>", Placeholder.component("name", profile.get().getDisplayName())));
        sender.sendMessage(SeleniumMessages.info("<gray>-</gray> Origin: <origin>", Placeholder.unparsed("origin", ProfileSubcommand.describeOrigin(key))));
        CombatProfileStore.find(key).ifPresent(stored ->
            sender.sendMessage(SeleniumMessages.info("<gray>-</gray> File: <file>", Placeholder.unparsed("file", stored.file().toString())))
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int create(final CommandContext<CommandSourceStack> context) {
        final CombatType type = context.getArgument(ARG_TYPE, CombatType.class);
        final String name = context.getArgument(ARG_NAME, String.class);
        final CombatProfileStore.Result result = CombatProfileStore.create(type, name);
        ProfileSubcommand.sendResult(context.getSource().getSender(), result, name, "Created " + type.id() + " combat profile <profile>");
        return Command.SINGLE_SUCCESS;
    }

    private static int copy(final CommandContext<CommandSourceStack> context) {
        final StoredProfile source = context.getArgument(ARG_PROFILE, StoredProfile.class);
        final String name = context.getArgument(ARG_NAME, String.class);
        final CombatProfileStore.Result result = CombatProfileStore.copy(source, name);
        ProfileSubcommand.sendResult(context.getSource().getSender(), result, name, "Copied " + source.key().asString() + " into combat profile <profile>");
        return Command.SINGLE_SUCCESS;
    }

    private static int delete(final CommandContext<CommandSourceStack> context) {
        final StoredProfile stored = context.getArgument(ARG_PROFILE, StoredProfile.class);
        final CombatProfileStore.Result result = CombatProfileStore.delete(stored.key());
        ProfileSubcommand.sendResult(context.getSource().getSender(), result, stored.key().value(), "Deleted combat profile <profile>");
        return Command.SINGLE_SUCCESS;
    }

    private static int reloadAll(final CommandContext<CommandSourceStack> context) {
        CombatProfileStore.reloadAll();
        CombatProfileRegistry.resolveDefaults();
        ReloadSubcommand.refreshEntities(_ -> true);
        context.getSource().getSender().sendMessage(SeleniumMessages.info("Reloaded <count> configured combat profiles", Placeholder.unparsed("count", String.valueOf(CombatProfileStore.keys().size()))));
        return Command.SINGLE_SUCCESS;
    }

    private static int reload(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final StoredProfile stored = context.getArgument(ARG_PROFILE, StoredProfile.class);
        try {
            stored.config().reload();
            stored.config().save();
        } catch (Exception e) {
            LOGGER.error("Failed to reload combat profile '{}'", stored.key().asString(), e);
            sender.sendMessage(SeleniumMessages.prefixedError("Failed to reload combat profile <profile>, check the console for details", Placeholder.unparsed("profile", stored.key().asString())));
            return 0;
        }
        ReloadSubcommand.refreshEntities(entity -> entity.getCombatProfile().getKey().equals(stored.key()));
        sender.sendMessage(SeleniumMessages.prefixedInfo("Reloaded combat profile <profile>", Placeholder.unparsed("profile", stored.key().asString())));
        return Command.SINGLE_SUCCESS;
    }

    private static int assign(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final List<LivingEntity> targets = ProfileSubcommand.resolveLivingTargets(context);
        final Key key = context.getArgument(ARG_PROFILE, Key.class);
        for (final LivingEntity target : targets) {
            target.setCombatProfileByKey(key);
        }
        context.getSource().getSender().sendMessage(SeleniumMessages.prefixedSuccess(
            "Assigned combat profile <profile> to <count> entities",
            Placeholder.unparsed("profile", key.asString()),
            Placeholder.unparsed("count", String.valueOf(targets.size()))
        ));
        return Command.SINGLE_SUCCESS;
    }

    private static int get(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final CommandSender sender = context.getSource().getSender();
        final List<LivingEntity> targets = ProfileSubcommand.resolveLivingTargets(context);
        if (targets.isEmpty()) {
            SeleniumMessages.prefixedError("No entities found that match this criteria");
            return 0;
        }

        SeleniumMessages.prefixedInfo("Profile results:");
        for (final LivingEntity target : targets) {
            sender.sendMessage(SeleniumMessages.info(
                "<entity> is using combat profile <profile>",
                Placeholder.component("entity", target.name()),
                Placeholder.unparsed("profile", target.getCombatProfile().getKey().asString())
            ));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static List<LivingEntity> resolveLivingTargets(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final List<Entity> entities = context.getArgument(ARG_TARGETS, EntitySelectorArgumentResolver.class).resolve(context.getSource());
        return entities.stream()
            .filter(LivingEntity.class::isInstance)
            .map(LivingEntity.class::cast)
            .toList();
    }

    private static String describeOrigin(final Key key) {
        if (key.namespace().equals(Key.MINECRAFT_NAMESPACE)) {
            return "built-in";
        }
        if (SeleniumKey.is(key)) {
            return CombatProfileStore.find(key)
                .map(stored -> "configured, " + stored.type().id())
                .orElse("configured");
        }
        return "plugin";
    }

    private static void sendResult(final CommandSender sender, final CombatProfileStore.Result result, final String name, final String successMessage) {
        final String profile = SeleniumKey.tryParse(name).map(Key::asString).orElse(name);
        sender.sendMessage(switch (result) {
            case SUCCESS -> SeleniumMessages.prefixedSuccess(successMessage, Placeholder.unparsed("profile", profile));
            case INVALID_NAME -> SeleniumMessages.prefixedError("<profile> is not a valid name, only lowercase letters, numbers, '.', '-', '_' and '/' are allowed", Placeholder.unparsed("profile", name));
            case ALREADY_EXISTS -> SeleniumMessages.prefixedError("Combat profile <profile> already exists", Placeholder.unparsed("profile", profile));
            case NOT_FOUND -> SeleniumMessages.prefixedError("Combat profile <profile> doesn't exist", Placeholder.unparsed("profile", profile));
            case FAILED -> SeleniumMessages.prefixedError("Something went wrong with combat profile <profile>, check the console for details", Placeholder.unparsed("profile", profile));
        });
    }

}
