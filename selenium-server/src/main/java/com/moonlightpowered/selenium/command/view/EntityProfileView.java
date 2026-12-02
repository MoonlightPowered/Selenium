package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@NullMarked
public final class EntityProfileView {
    private EntityProfileView() {
        throw new IllegalStateException();
    }

    // Entity types listed by users before the rest are moved into a hover
    private static final int TYPE_LINES = 8;

    /**
     * {@code /selenium profile get} for a single entity
     *
     * @param entity entity
     * @return line
     */
    public static Component single(final LivingEntity entity) {
        final CombatProfile profile = entity.getCombatProfile();
        return Component.text()
            .append(EntityProfileView.name(entity))
            .append(Component.text(" uses ", SeleniumMessages.SECONDARY))
            .append(EntityProfileView.profile(profile))
            .build();
    }

    /**
     * {@code /selenium profile get} for many entities, grouped by profile
     *
     * @param entities entities
     * @return lines
     */
    public static List<Component> grouped(final List<LivingEntity> entities) {
        final Map<Key, List<LivingEntity>> byProfile = new LinkedHashMap<>();
        final Map<Key, CombatProfile> profiles = new LinkedHashMap<>();
        for (final LivingEntity entity : entities) {
            final CombatProfile profile = entity.getCombatProfile();
            profiles.putIfAbsent(profile.key(), profile);
            byProfile.computeIfAbsent(profile.key(), _ -> new ArrayList<>()).add(entity);
        }

        final List<Component> lines = new ArrayList<>();
        lines.add(Component.text("Profiles of " + entities.size() + " entities:", SeleniumMessages.INFO));
        byProfile.entrySet().stream()
            .sorted(Comparator.comparingInt((Map.Entry<Key, List<LivingEntity>> entry) -> entry.getValue().size()).reversed())
            .forEach(entry -> lines.add(SeleniumComponents.line(Component.text()
                .append(EntityProfileView.profile(profiles.get(entry.getKey())))
                .append(Component.text(": ", SeleniumMessages.SECONDARY))
                .append(Component.text(entry.getValue().size(), SeleniumMessages.PRIMARY)
                    .hoverEvent(SeleniumComponents.hover(SeleniumComponents.capped(EntityProfileView.names(entry.getValue())))))
                .build())));
        return lines;
    }

    /**
     * {@code /selenium profile users}
     *
     * @param profile profile
     * @param entities entities using it, not empty
     * @return lines
     */
    public static List<Component> users(final CombatProfile profile, final List<LivingEntity> entities) {
        final List<Component> lines = new ArrayList<>();
        lines.add(Component.text()
            .append(Component.text(entities.size() + (entities.size() == 1 ? " entity uses " : " entities use "), SeleniumMessages.INFO))
            .append(EntityProfileView.profile(profile))
            .append(Component.text(":", SeleniumMessages.INFO))
            .build());

        final List<LivingEntity> players = entities.stream().filter(Player.class::isInstance).toList();
        if (!players.isEmpty()) {
            final String label = "Players (" + players.size() + "): ";
            lines.add(SeleniumComponents.line(Component.text()
                .append(Component.text(label, SeleniumMessages.SECONDARY))
                .append(SeleniumComponents.joinFitting(EntityProfileView.names(players), SeleniumComponents.LINE_WIDTH - label.length() - 1))
                .build()));
        }

        final Map<EntityType, Integer> types = new LinkedHashMap<>();
        for (final LivingEntity entity : entities) {
            if (!(entity instanceof Player)) {
                types.merge(entity.getType(), 1, Integer::sum);
            }
        }
        final List<Component> typeLines = types.entrySet().stream()
            .sorted(Map.Entry.<EntityType, Integer>comparingByValue().reversed())
            .map(entry -> (Component) Component.text()
                .append(Component.text(EntityProfileView.typeName(entry.getKey()) + ": ", SeleniumMessages.SECONDARY))
                .append(Component.text(entry.getValue(), SeleniumMessages.INFO))
                .build())
            .toList();
        typeLines.subList(0, Math.min(typeLines.size(), EntityProfileView.TYPE_LINES)).forEach(line -> lines.add(SeleniumComponents.line(line)));
        if (typeLines.size() > EntityProfileView.TYPE_LINES) {
            final List<Component> hidden = typeLines.subList(EntityProfileView.TYPE_LINES, typeLines.size());
            lines.add(SeleniumComponents.line(SeleniumComponents.more(hidden, SeleniumMessages.PRIMARY).append(Component.text(" more types", SeleniumMessages.SECONDARY))));
        }
        return lines;
    }

    private static Component profile(final CombatProfile profile) {
        return SeleniumComponents.run(CombatProfileView.key(profile), ProfileClickCommands.info(profile.key()), "Click to view");
    }

    private static List<Component> names(final List<LivingEntity> entities) {
        return entities.stream().map(EntityProfileView::name).toList();
    }

    // Plain names, translatable mob names don't resolve on 1.8 clients
    private static Component name(final LivingEntity entity) {
        return Component.text(entity.getName(), SeleniumMessages.INFO);
    }

    private static String typeName(final EntityType type) {
        final StringBuilder name = new StringBuilder();
        for (final String word : type.getKey().getKey().split("_")) {
            if (!name.isEmpty()) {
                name.append(' ');
            }
            name.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return name.toString();
    }

}
