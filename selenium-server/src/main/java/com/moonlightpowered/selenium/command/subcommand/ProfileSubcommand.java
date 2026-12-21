package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.command.argument.AssistedBlockArgument;
import com.moonlightpowered.selenium.command.argument.AssistedFlagArgument;
import com.moonlightpowered.selenium.command.argument.CombatProfileArgument;
import com.moonlightpowered.selenium.command.argument.CombatTypeArgument;
import com.moonlightpowered.selenium.command.argument.ConfiguredProfileArgument;
import com.moonlightpowered.selenium.command.argument.ProfileNameArgument;
import com.moonlightpowered.selenium.command.argument.ProfilePathArgument;
import com.moonlightpowered.selenium.permissions.SeleniumPermission;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import org.bukkit.permissions.Permission;
import org.jspecify.annotations.NullMarked;
import java.util.function.Predicate;

/**
 * Combat Profiles subcommand, the executors live in the {@code Profile*Commands} classes.
 * <p>
 * The editor menu only runs {@code edit}, which answers quietly: the menu again and a trace on the
 * action bar. The typed {@code set}, {@code reset} and {@code blocks} confirm in chat.
 *
 * <pre>
 * /selenium profile list [&lt;type&gt;]
 * /selenium profile info &lt;profile&gt; [&lt;section&gt;]
 * /selenium profile get &lt;targets&gt;
 * /selenium profile users &lt;profile&gt;
 * /selenium profile assign &lt;targets&gt; &lt;profile&gt;
 * /selenium profile create &lt;type&gt; &lt;name&gt; [&lt;display-name&gt;]
 * /selenium profile copy &lt;configured-profile&gt; &lt;name&gt;
 * /selenium profile delete &lt;configured-profile&gt;
 * /selenium profile reload [&lt;configured-profile&gt;]
 * /selenium profile set &lt;configured-profile&gt; &lt;path&gt; &lt;value&gt;
 * /selenium profile reset &lt;configured-profile&gt; &lt;path&gt;
 * /selenium profile edit &lt;configured-profile&gt; &lt;path&gt;
 * /selenium profile edit &lt;configured-profile&gt; blocks add &lt;block-or-tag&gt;
 * /selenium profile edit &lt;configured-profile&gt; blocks &lt;block-or-tag&gt; &lt;flag&gt;
 * /selenium profile edit &lt;configured-profile&gt; blocks &lt;block-or-tag&gt; remove
 * /selenium profile blocks add &lt;configured-profile&gt; &lt;block-or-tag&gt;
 * /selenium profile blocks remove &lt;configured-profile&gt; &lt;block-or-tag&gt;
 * /selenium profile blocks flag &lt;configured-profile&gt; &lt;block-or-tag&gt; &lt;flag&gt; &lt;true|false&gt;
 * </pre>
 */
@NullMarked
public final class ProfileSubcommand {
    private ProfileSubcommand() {
        throw new IllegalStateException();
    }

    static final String ARG_PROFILE = "profile";
    static final String ARG_TYPE = "type";
    static final String ARG_NAME = "name";
    static final String ARG_DISPLAY_NAME = "display-name";
    static final String ARG_TARGETS = "targets";
    static final String ARG_PATH = "path";
    static final String ARG_VALUE = "value";
    static final String ARG_BLOCK = "block";
    static final String ARG_FLAG = "flag";
    static final String ARG_ENABLED = "enabled";

    public static LiteralArgumentBuilder<CommandSourceStack> create() {
        return Commands.literal("profile")
            .then(Commands.literal("list")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_VIEW))
                .executes(ProfileViewCommands::list)
                .then(Commands.argument(ARG_TYPE, new CombatTypeArgument())
                    .executes(ProfileViewCommands::listType)
                )
            )
            .then(Commands.literal("info")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_VIEW))
                .then(Commands.argument(ARG_PROFILE, new CombatProfileArgument())
                    .executes(ProfileViewCommands::info)
                    .then(Commands.argument(ARG_PATH, new ProfilePathArgument(ARG_PROFILE, ProfilePathArgument.Kind.SECTION))
                        .executes(ProfileViewCommands::infoSection)
                    )
                )
            )
            .then(Commands.literal("get")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_VIEW))
                .then(Commands.argument(ARG_TARGETS, ArgumentTypes.entities())
                    .executes(ProfileEntityCommands::get)
                )
            )
            .then(Commands.literal("users")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_VIEW))
                .then(Commands.argument(ARG_PROFILE, new CombatProfileArgument())
                    .executes(ProfileEntityCommands::users)
                )
            )
            .then(Commands.literal("assign")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_ASSIGN))
                .then(Commands.argument(ARG_TARGETS, ArgumentTypes.entities())
                    .then(Commands.argument(ARG_PROFILE, new CombatProfileArgument())
                        .executes(ProfileEntityCommands::assign)
                    )
                )
            )
            .then(Commands.literal("create")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(Commands.argument(ARG_TYPE, new CombatTypeArgument())
                    .then(Commands.argument(ARG_NAME, new ProfileNameArgument())
                        .executes(ProfileManageCommands::create)
                        .then(Commands.argument(ARG_DISPLAY_NAME, StringArgumentType.greedyString())
                            .executes(ProfileManageCommands::createNamed)
                        )
                    )
                )
            )
            .then(Commands.literal("copy")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(ProfileSubcommand.configuredProfile()
                    .then(Commands.argument(ARG_NAME, new ProfileNameArgument())
                        .executes(ProfileManageCommands::copy)
                    )
                )
            )
            .then(Commands.literal("delete")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(ProfileSubcommand.configuredProfile()
                    .executes(ProfileManageCommands::delete)
                )
            )
            .then(Commands.literal("reload")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .executes(ProfileManageCommands::reloadAll)
                .then(ProfileSubcommand.configuredProfile()
                    .executes(ProfileManageCommands::reload)
                )
            )
            .then(Commands.literal("set")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(ProfileSubcommand.configuredProfile()
                    .then(Commands.argument(ARG_PATH, new ProfilePathArgument(ARG_PROFILE, ProfilePathArgument.Kind.VALUE))
                        .then(Commands.argument(ARG_VALUE, StringArgumentType.greedyString())
                            .suggests(ProfileEditCommands::suggestValue)
                            .executes(ProfileEditCommands::set)
                        )
                    )
                )
            )
            .then(Commands.literal("reset")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(ProfileSubcommand.configuredProfile()
                    .then(Commands.argument(ARG_PATH, new ProfilePathArgument(ARG_PROFILE, ProfilePathArgument.Kind.RESETTABLE))
                        .executes(ProfileEditCommands::reset)
                    )
                )
            )
            .then(Commands.literal("edit")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(ProfileSubcommand.configuredProfile()
                    // Literals are tried before arguments, no path is called blocks
                    .then(Commands.literal("blocks")
                        .then(Commands.literal("add")
                            .then(Commands.argument(ARG_BLOCK, new AssistedBlockArgument(ARG_PROFILE, AssistedBlockArgument.Suggest.REGISTRY))
                                .executes(ProfileEditCommands::editAddBlock)
                            )
                        )
                        .then(Commands.argument(ARG_BLOCK, new AssistedBlockArgument(ARG_PROFILE, AssistedBlockArgument.Suggest.ENTRIES))
                            .then(Commands.literal("remove")
                                .executes(ProfileEditCommands::editRemoveBlock)
                            )
                            .then(Commands.argument(ARG_FLAG, new AssistedFlagArgument())
                                .executes(ProfileEditCommands::editBlockFlag)
                            )
                        )
                    )
                    .then(Commands.argument(ARG_PATH, new ProfilePathArgument(ARG_PROFILE, ProfilePathArgument.Kind.VALUE))
                        .executes(ProfileEditCommands::edit)
                    )
                )
            )
            .then(Commands.literal("blocks")
                .requires(ProfileSubcommand.permission(SeleniumPermission.COMMAND_PROFILE_MANAGE))
                .then(Commands.literal("add")
                    .then(ProfileSubcommand.configuredProfile()
                        .then(Commands.argument(ARG_BLOCK, new AssistedBlockArgument(ARG_PROFILE, AssistedBlockArgument.Suggest.REGISTRY))
                            .executes(ProfileEditCommands::addBlock)
                        )
                    )
                )
                .then(Commands.literal("remove")
                    .then(ProfileSubcommand.configuredProfile()
                        .then(Commands.argument(ARG_BLOCK, new AssistedBlockArgument(ARG_PROFILE, AssistedBlockArgument.Suggest.ENTRIES))
                            .executes(ProfileEditCommands::removeBlock)
                        )
                    )
                )
                .then(Commands.literal("flag")
                    .then(ProfileSubcommand.configuredProfile()
                        .then(Commands.argument(ARG_BLOCK, new AssistedBlockArgument(ARG_PROFILE, AssistedBlockArgument.Suggest.ENTRIES))
                            .then(Commands.argument(ARG_FLAG, new AssistedFlagArgument())
                                .then(Commands.argument(ARG_ENABLED, BoolArgumentType.bool())
                                    .executes(ProfileEditCommands::setBlockFlag)
                                )
                            )
                        )
                    )
                )
            );
    }

    private static RequiredArgumentBuilder<CommandSourceStack, ConfiguredCombatProfile> configuredProfile() {
        return Commands.argument(ARG_PROFILE, new ConfiguredProfileArgument());
    }

    private static Predicate<CommandSourceStack> permission(final Permission permission) {
        return source -> source.getSender().hasPermission(permission);
    }

}
