package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.command.SeleniumGlyphs;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Views of combat profiles: the list, the summary of a profile and its sections, which double as
 * the in-chat editor of configured profiles
 */
@NullMarked
public final class CombatProfileView {
    private CombatProfileView() {
        throw new IllegalStateException();
    }

    // Width left to the entries of a list once indented
    private static final int LIST_WIDTH = SeleniumComponents.LINE_WIDTH - SeleniumComponents.listIndentWidth();

    /**
     * Section holding the assisted blocks, its view lists them
     */
    public static final String ASSISTED_BLOCKS_SECTION = Objects.requireNonNull(CombatProfileView.parentOrNull(CombatProfileEditor.ASSISTED_BLOCKS_PATH));

    /**
     * Profile as shown to a viewer
     *
     * @param profile profile
     * @param tree values of the profile
     * @param stored the profile when the viewer can edit it, empty otherwise
     * @param defaults values of a fresh file of its type when editable, empty otherwise
     * @param marked path the viewer is typing a value for, empty if none
     */
    private record Shown(CombatProfile profile, ConfigurationNode tree, Optional<ConfiguredCombatProfile> stored, Optional<ConfigurationNode> defaults, Optional<String> marked) {

        static Shown of(final CombatProfile profile, final boolean editable, final @Nullable String marked) {
            if (editable && profile instanceof final ConfiguredCombatProfile stored) {
                return new Shown(profile, CombatProfileEditor.tree(profile), Optional.of(stored), Optional.of(CombatProfileEditor.defaults(stored)), Optional.ofNullable(marked));
            }
            return new Shown(profile, CombatProfileEditor.tree(profile), Optional.empty(), Optional.empty(), Optional.empty());
        }

        Key key() {
            return this.profile.key();
        }

        String value(final String path) {
            return CombatProfileEditor.value(this.tree, path).orElse("?");
        }

        @Nullable String defaultValue(final String path) {
            return this.defaults.flatMap(defaults -> CombatProfileEditor.value(defaults, path)).orElse(null);
        }

    }

    // List

    /**
     * Rows of {@code /selenium profile list}
     *
     * @param profiles profiles, in the order to show
     * @param counts entities using each profile
     * @return rows
     */
    public static List<Component> list(final List<CombatProfile> profiles, final Map<Key, CombatProfileLifecycle.EntityCount> counts) {
        final List<Component> rows = new ArrayList<>();
        for (final CombatProfile profile : profiles) {
            final CombatProfileLifecycle.EntityCount count = counts.getOrDefault(profile.key(), CombatProfileLifecycle.EntityCount.NONE);
            final List<Component> hover = new ArrayList<>(CombatProfileView.describe(profile, null));
            hover.add(Component.text("Click to view", SeleniumMessages.SECONDARY));
            final Component row = Component.text()
                .append(CombatProfileView.key(profile).hoverEvent(SeleniumComponents.hover(hover)))
                .append(Component.text("  "))
                .append(CombatProfileView.counts(count))
                .build();
            rows.add(SeleniumComponents.line(SeleniumComponents.run(row, ProfileClickCommands.info(profile.key()), "Click to view")));
        }
        return rows;
    }

    /**
     * Key of a profile, editable profiles stand out from read-only ones
     *
     * @param profile profile
     * @return key
     */
    public static TextComponent key(final CombatProfile profile) {
        return Component.text(profile.key().asString(), profile instanceof ConfiguredCombatProfile ? SeleniumMessages.INFO : SeleniumMessages.FROZEN);
    }

    /**
     * Entity counts as {@code 2p · 10e}, spelled out on hover
     *
     * @param count count
     * @return counts
     */
    public static Component counts(final CombatProfileLifecycle.EntityCount count) {
        return Component.text(count.players() + "p " + SeleniumGlyphs.SEPARATOR + " " + count.others() + "e", SeleniumMessages.SECONDARY)
            .hoverEvent(SeleniumComponents.hover(CombatProfileView.spellCounts(count)));
    }

    private static String spellCounts(final CombatProfileLifecycle.EntityCount count) {
        return count.players() + (count.players() == 1 ? " player, " : " players, ")
            + count.others() + (count.others() == 1 ? " other entity" : " other entities");
    }

    /**
     * Hover lines describing where a profile comes from
     *
     * @param profile profile
     * @param count entities using it, null to leave them out
     * @return lines
     */
    public static List<Component> describe(final CombatProfile profile, final CombatProfileLifecycle.@Nullable EntityCount count) {
        final List<Component> lines = new ArrayList<>();
        lines.add(Component.text(CombatProfileView.origin(profile), SeleniumMessages.INFO));
        if (CombatProfileLifecycle.defaultProfile().key().equals(profile.key())) {
            lines.add(Component.text("Default profile", SeleniumMessages.PRIMARY));
        }
        if (CombatProfileLifecycle.fallbackProfile().key().equals(profile.key())) {
            lines.add(Component.text("Fallback profile", SeleniumMessages.PRIMARY));
        }
        if (profile instanceof final ConfiguredCombatProfile stored) {
            lines.add(Component.text("File: " + stored.file(), SeleniumMessages.SECONDARY));
        } else {
            lines.add(Component.text("Read-only", SeleniumMessages.FROZEN));
        }
        if (count != null) {
            lines.add(Component.text("Used by " + CombatProfileView.spellCounts(count), SeleniumMessages.SECONDARY));
        }
        return lines;
    }

    private static String origin(final CombatProfile profile) {
        if (profile instanceof final ConfiguredCombatProfile stored) {
            return "Configured, " + stored.type().id();
        }
        if (profile.key().namespace().equals(Key.MINECRAFT_NAMESPACE)) {
            return "Built-in";
        }
        return "Plugin";
    }

    // Summary

    /**
     * {@code /selenium profile info <profile>}
     *
     * @param profile profile
     * @param editable whether the viewer can edit it
     * @param count entities using it
     * @return lines
     */
    public static List<Component> summary(final CombatProfile profile, final boolean editable, final CombatProfileLifecycle.EntityCount count) {
        final Shown shown = Shown.of(profile, editable, null);
        final List<Component> lines = new ArrayList<>();

        final TextComponent.Builder title = Component.text().append(Component.text()
            .append(profile.displayName())
            .append(Component.text(" (" + profile.key().asString() + ")", SeleniumMessages.SECONDARY))
            .hoverEvent(SeleniumComponents.hover(CombatProfileView.describe(profile, count))));
        if (!(profile instanceof ConfiguredCombatProfile)) {
            title.append(Component.space()).append(SeleniumComponents.bracketed(ButtonLabel.READ_ONLY, SeleniumMessages.FROZEN).hoverEvent(SeleniumComponents.hover(List.of(
                Component.text("Built-in and plugin profiles can't be edited", SeleniumMessages.SECONDARY),
                Component.text("Make an editable one with", SeleniumMessages.SECONDARY),
                Component.text(ProfileClickCommands.create() + "<type> <name>", SeleniumMessages.INFO)
            ))));
        }
        lines.add(title.build());

        lines.add(Component.empty());
        lines.add(SeleniumComponents.line(Component.text()
            .append(Component.text("Type: ", SeleniumMessages.SECONDARY))
            .append(Component.text(CombatProfileView.type(profile), profile instanceof ConfiguredCombatProfile ? SeleniumMessages.INFO : SeleniumMessages.FROZEN))
            .build()));

        final List<String> sections = CombatProfileView.children(CombatProfileEditor.sections(shown.tree), null);
        // Known sections come in their declared order, others follow in file order
        final List<String> tabs = new ArrayList<>();
        for (final ProfileSection section : ProfileSection.values()) {
            if (sections.contains(section.key())) {
                tabs.add(section.key());
            }
        }
        for (final String section : sections) {
            if (!tabs.contains(section)) {
                tabs.add(section);
            }
        }
        final List<Component> buttons = SeleniumComponents.wrap(tabs.stream()
            .map(section -> SeleniumComponents.sectionButton(ProfileSection.labelOf(section), ProfileClickCommands.info(profile.key(), section), "View " + section))
            .toList());
        return SeleniumComponents.page(lines, buttons);
    }

    /**
     * Combat type of a profile, the one owning its knockback formula
     *
     * @param profile profile
     * @return type id, {@code custom} for formulas of no combat type, like the ones of plugins
     */
    private static String type(final CombatProfile profile) {
        if (profile instanceof final ConfiguredCombatProfile stored) {
            return stored.type().id();
        }
        return CombatType.byFormula(profile.knockback().formula()).map(CombatType::id).orElse("custom");
    }

    // Sections

    /**
     * Whether a path is a section of a profile, like {@code knockback} or {@code impact.arrow}
     *
     * @param profile profile
     * @param path path
     * @return true for sections
     */
    public static boolean isSection(final CombatProfile profile, final String path) {
        return CombatProfileEditor.sections(CombatProfileEditor.tree(profile)).contains(path);
    }

    /**
     * {@code /selenium profile info <profile> <section>}, rows of editable profiles edit their value when clicked
     *
     * @param profile profile
     * @param section section path, must exist
     * @param editable whether the viewer can edit it
     * @param marked path the viewer is typing a value for, marked in the view
     * @return lines
     */
    public static List<Component> section(final CombatProfile profile, final String section, final boolean editable, final @Nullable String marked) {
        final Shown shown = Shown.of(profile, editable, marked);
        final List<Component> lines = new ArrayList<>();

        final TextComponent.Builder title = Component.text().append(profile.displayName());
        final TextColor color = ProfileSection.colorOf(section);
        for (final String segment : section.split("\\.")) {
            title.append(Component.text(" " + SeleniumGlyphs.ARROW + " ", SeleniumMessages.SECONDARY)).append(Component.text(segment, color));
        }
        lines.add(SeleniumComponents.run(title.build(), ProfileClickCommands.info(profile.key()), "Click to view the summary"));

        for (final String path : CombatProfileView.children(CombatProfileEditor.paths(shown.tree), section)) {
            lines.add(CombatProfileView.row(shown, path));
        }
        if (section.equals(CombatProfileView.ASSISTED_BLOCKS_SECTION)) {
            lines.addAll(CombatProfileView.assistedBlocks(shown));
        }

        final List<Component> children = new ArrayList<>();
        for (final String child : CombatProfileView.children(CombatProfileEditor.sections(shown.tree), section)) {
            children.add(SeleniumComponents.sectionButton(Component.text(ProfileSection.capitalize(CombatProfileView.name(child)), color), ProfileClickCommands.info(profile.key(), child), "View " + child));
        }
        final List<Component> buttons = new ArrayList<>(SeleniumComponents.wrap(children));

        final @Nullable String parent = CombatProfileView.parentOrNull(section);
        buttons.add(SeleniumComponents.line(SeleniumComponents.button(ButtonLabel.BACK, ProfileClickCommands.info(profile.key(), parent), parent == null ? "Back to the summary" : "Back to " + parent)));
        return SeleniumComponents.page(lines, buttons);
    }

    private static Component row(final Shown shown, final String path) {
        final boolean marked = shown.marked.filter(path::equals).isPresent();
        final TextComponent.Builder row = Component.text();
        if (marked) {
            row.append(Component.text(SeleniumGlyphs.ARROW + " ", SeleniumMessages.PRIMARY));
        }
        row.append(Component.text(CombatProfileView.name(path) + ": ", marked ? SeleniumMessages.PRIMARY : SeleniumMessages.SECONDARY));
        row.append(CombatProfileView.value(shown, path));
        if (marked) {
            row.append(Component.text(" type a value", SeleniumMessages.SECONDARY));
        }

        if (shown.stored.isEmpty()) {
            return SeleniumComponents.line(row.build());
        }
        final ConfiguredCombatProfile stored = shown.stored.get();
        final boolean toggle = CombatProfileEditor.kind(stored, path).orElse(null) == CombatProfileEditor.ValueKind.BOOLEAN;
        // Booleans are toggled by edit right away, other values start listening for one
        return SeleniumComponents.line(SeleniumComponents.runEdit(row.build(), ProfileClickCommands.edit(shown.key(), path), toggle ? "Click to toggle" : "Click to edit"));
    }

    private static Component value(final Shown shown, final String path) {
        final String value = shown.value(path);
        if (shown.stored.isEmpty()) {
            return Component.text(value, SeleniumMessages.FROZEN);
        }
        final @Nullable String defaultValue = shown.defaultValue(path);
        if (defaultValue == null || defaultValue.equals(value)) {
            return Component.text(value, SeleniumMessages.INFO);
        }
        return Component.text()
            .append(Component.text(value, SeleniumMessages.CHANGED))
            .append(Component.space())
            .append(Component.text(defaultValue, SeleniumMessages.DEFAULT_VALUE).hoverEvent(SeleniumComponents.hover("Default value")))
            .build();
    }

    private static List<Component> assistedBlocks(final Shown shown) {
        final List<CombatProfileEditor.AssistedEntry> entries = CombatProfileEditor.assistedBlocks(shown.tree);
        final List<Component> lines = new ArrayList<>();
        lines.add(SeleniumComponents.line(Component.text(CombatProfileView.name(CombatProfileEditor.ASSISTED_BLOCKS_PATH) + ": " + (entries.isEmpty() ? "none" : entries.size()), SeleniumMessages.SECONDARY)));

        final boolean editable = shown.stored.isPresent();
        for (final CombatProfileEditor.AssistedEntry entry : entries) {
            if (!editable) {
                final List<String> flags = new ArrayList<>();
                for (final CombatProfileEditor.AssistedFlag flag : CombatProfileEditor.AssistedFlag.values()) {
                    if (entry.flag(flag)) {
                        flags.add(AssistedBlocks.flagId(flag));
                    }
                }
                final String text = entry.block() + ": " + (flags.isEmpty() ? "no flags" : String.join(", ", flags));
                lines.add(SeleniumComponents.listLine(Component.text(CombatProfileView.fit(text, CombatProfileView.LIST_WIDTH), SeleniumMessages.FROZEN)
                    .hoverEvent(SeleniumComponents.hover(text))));
                continue;
            }

            final TextComponent.Builder buttons = Component.text();
            for (final CombatProfileEditor.AssistedFlag flag : CombatProfileEditor.AssistedFlag.values()) {
                final boolean value = entry.flag(flag);
                final String command = ProfileClickCommands.editBlockFlag(shown.key(), entry.block(), flag);
                final Component button = SeleniumComponents.bracketed(AssistedBlocks.flagLabel(flag), value ? SeleniumMessages.SUCCESS : SeleniumMessages.SECONDARY);
                buttons.append(Component.space()).append(SeleniumComponents.runEdit(button, command, List.of(
                    Component.text(AssistedBlocks.flagDescription(flag), SeleniumMessages.INFO),
                    Component.text(value ? "On" : "Off", value ? SeleniumMessages.SUCCESS : SeleniumMessages.SECONDARY),
                    Component.text("Click to toggle", SeleniumMessages.SECONDARY)
                )));
            }
            buttons.append(Component.space()).append(SeleniumComponents.editButton(ButtonLabel.REMOVE, ProfileClickCommands.editBlockRemove(shown.key(), entry.block()), "Click to remove"));
            final Component built = buttons.build();
            // Without the minecraft namespace and cut to what the buttons leave, the full id is on hover
            final String block = CombatProfileView.fit(AssistedBlocks.shortForm(entry.block()), CombatProfileView.LIST_WIDTH - SeleniumComponents.width(built));
            lines.add(SeleniumComponents.listLine(Component.text()
                .append(Component.text(block, SeleniumMessages.INFO).hoverEvent(SeleniumComponents.hover(entry.block())))
                .append(built)
                .build()));
        }

        if (editable) {
            lines.add(SeleniumComponents.listLine(SeleniumComponents.suggestButton(ButtonLabel.ADD_BLOCK, ProfileClickCommands.editBlockAdd(shown.key()), "Click to add a block or #tag")));
        }
        return lines;
    }

    /**
     * Cuts text to a width, ending it with an ellipsis when cut
     *
     * @param text text
     * @param width width available
     * @return text within the width
     */
    private static String fit(final String text, final int width) {
        if (text.length() <= width) {
            return text;
        }
        final int kept = Math.max(1, width - SeleniumGlyphs.ELLIPSIS.length());
        return text.substring(0, Math.min(text.length(), kept)) + SeleniumGlyphs.ELLIPSIS;
    }

    // Paths

    /**
     * Direct children of a section among paths
     *
     * @param paths paths
     * @param section section, null for the top level
     * @return children, in the order of the paths
     */
    private static List<String> children(final List<String> paths, final @Nullable String section) {
        return paths.stream().filter(path -> Objects.equals(CombatProfileView.parentOrNull(path), section)).toList();
    }

    /**
     * Section holding a path
     *
     * @param path path
     * @return parent section, null for top level paths
     */
    public static @Nullable String parentOrNull(final String path) {
        final int dot = path.lastIndexOf('.');
        return dot < 0 ? null : path.substring(0, dot);
    }

    /**
     * Last segment of a path
     *
     * @param path path
     * @return name
     */
    public static String name(final String path) {
        return path.substring(path.lastIndexOf('.') + 1);
    }

}
