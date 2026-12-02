package com.moonlightpowered.selenium.command.subcommand;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.command.view.CombatProfileView;
import com.moonlightpowered.selenium.command.view.EntityProfileView;
import com.moonlightpowered.selenium.command.view.ProfileClickCommands;
import com.moonlightpowered.selenium.command.view.SeleniumComponents;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.EntitySelectorArgumentResolver;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@NullMarked
final class ProfileEntityCommands {
    private ProfileEntityCommands() {
        throw new IllegalStateException();
    }

    private static final String NO_LIVING_ENTITIES = "No living entities matched";

    static int get(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final CommandSender sender = context.getSource().getSender();
        final List<LivingEntity> targets = ProfileEntityCommands.living(ProfileEntityCommands.targets(context));
        if (targets.isEmpty()) {
            SeleniumComponents.sendError(sender, ProfileEntityCommands.NO_LIVING_ENTITIES);
            return 0;
        }
        if (targets.size() == 1) {
            SeleniumComponents.send(sender, EntityProfileView.single(targets.getFirst()));
        } else {
            SeleniumComponents.send(sender, EntityProfileView.grouped(targets));
        }
        return targets.size();
    }

    static int users(final CommandContext<CommandSourceStack> context) {
        final CommandSender sender = context.getSource().getSender();
        final Key key = context.getArgument(ProfileSubcommand.ARG_PROFILE, Key.class);
        final Optional<CombatProfile> profile = CombatProfileLifecycle.find(key);
        if (profile.isEmpty()) {
            SeleniumComponents.sendError(sender, "Combat profile " + key.asString() + " doesn't exist");
            return 0;
        }

        final List<LivingEntity> users = new ArrayList<>();
        for (final World world : Bukkit.getWorlds()) {
            for (final LivingEntity entity : world.getLivingEntities()) {
                if (entity.getCombatProfile().key().equals(key)) {
                    users.add(entity);
                }
            }
        }
        if (users.isEmpty()) {
            SeleniumComponents.send(sender, Component.text()
                .append(Component.text("No entities use ", SeleniumMessages.INFO))
                .append(SeleniumComponents.run(CombatProfileView.key(profile.get()), ProfileClickCommands.info(key), "Click to view"))
                .build());
            return 0;
        }
        SeleniumComponents.send(sender, EntityProfileView.users(profile.get(), users));
        return users.size();
    }

    static int assign(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final CommandSender sender = context.getSource().getSender();
        final List<Entity> targets = ProfileEntityCommands.targets(context);
        final List<LivingEntity> living = ProfileEntityCommands.living(targets);
        if (living.isEmpty()) {
            SeleniumComponents.sendError(sender, ProfileEntityCommands.NO_LIVING_ENTITIES);
            return 0;
        }

        final Key key = context.getArgument(ProfileSubcommand.ARG_PROFILE, Key.class);
        int already = 0;
        int refused = 0;
        for (final LivingEntity entity : living) {
            if (entity.getCombatProfile().key().equals(key)) {
                already++;
                continue;
            }
            entity.setCombatProfile(key);
            // The change event can be cancelled by plugins
            if (!entity.getCombatProfile().key().equals(key)) {
                refused++;
            }
        }

        final List<String> details = new ArrayList<>();
        if (already > 0) {
            details.add(already + " already had it");
        }
        if (refused > 0) {
            details.add(refused + " refused by plugins");
        }
        final int skipped = targets.size() - living.size();
        if (skipped > 0) {
            details.add(skipped + " non-living skipped");
        }
        final int assigned = living.size() - refused;
        SeleniumComponents.send(sender, Component.text()
            .append(Component.text("Assigned ", SeleniumMessages.SUCCESS))
            .append(SeleniumComponents.run(Component.text(key.asString(), SeleniumMessages.INFO), ProfileClickCommands.info(key), "Click to view"))
            .append(Component.text(" to " + assigned + (assigned == 1 ? " entity" : " entities"), SeleniumMessages.SUCCESS))
            .append(Component.text(details.isEmpty() ? "" : " (" + String.join(", ", details) + ")", SeleniumMessages.SECONDARY))
            .build());
        return assigned;
    }

    private static List<Entity> targets(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return context.getArgument(ProfileSubcommand.ARG_TARGETS, EntitySelectorArgumentResolver.class).resolve(context.getSource());
    }

    private static List<LivingEntity> living(final List<Entity> entities) {
        return entities.stream()
            .filter(LivingEntity.class::isInstance)
            .map(LivingEntity.class::cast)
            .toList();
    }

}
