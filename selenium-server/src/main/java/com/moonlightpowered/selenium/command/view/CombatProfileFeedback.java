package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.command.SeleniumGlyphs;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

@NullMarked
public final class CombatProfileFeedback {
    private CombatProfileFeedback() {
        throw new IllegalStateException();
    }

    private static final int CHANGE_LINES = 8;
    private static final String DOES_NOT_EXIST = "does not exist";
    private static final String NOT_A_SINGLE_VALUE = "is not a single value";

    /**
     * Reply to an edit, in the two forms it can be given in. Typed commands send the
     * {@code confirmation}; the editor menu re-sends the menu, then {@code alsoApplied} in chat and
     * the {@code trace} on the action bar.
     *
     * @param confirmation lines of the typed command, also the error when rejected
     * @param trace short trace of what changed, without the profile, empty when nothing changed
     * @param alsoApplied line about changes made in the file that got applied along, empty if none
     */
    public record Reply(List<Component> confirmation, Optional<Component> trace, Optional<Component> alsoApplied) {

        public Reply {
            confirmation = List.copyOf(confirmation);
        }

        static Reply of(final Component line) {
            return new Reply(List.of(line), Optional.empty(), Optional.empty());
        }

        static Reply of(final Component line, final @Nullable Component trace, final @Nullable Component alsoApplied) {
            return new Reply(alsoApplied == null ? List.of(line) : List.of(line, SeleniumComponents.line(alsoApplied)), Optional.ofNullable(trace), Optional.ofNullable(alsoApplied));
        }

    }

    /**
     * Reply to setting a single value
     *
     * @param stored edited profile
     * @param path path of the value
     * @param input value given
     * @param result result of the edit
     * @return reply
     */
    public static Reply set(final ConfiguredCombatProfile stored, final String path, final String input, final CombatProfileEditor.Result result) {
        return switch (result) {
            case final CombatProfileEditor.Result.Rejected rejected -> Reply.of(CombatProfileFeedback.rejectedValue(stored, path, input, rejected.reason()));
            case CombatProfileEditor.Result.Unchanged _ -> Reply.of(CombatProfileFeedback.already(stored, path));
            case final CombatProfileEditor.Result.Applied applied -> {
                final Component alsoApplied = CombatProfileFeedback.alsoApplied(applied, other -> !other.path().equals(path));
                final CombatProfileEditor.Change change = applied.change(path).orElse(null);
                if (change == null) {
                    // The value was already in use, only changes made in the file got applied
                    yield Reply.of(CombatProfileFeedback.already(stored, path), null, alsoApplied);
                }
                final Component trace = CombatProfileFeedback.change(change, "");
                yield Reply.of(CombatProfileFeedback.confirmation(stored, trace, applied), trace, alsoApplied);
            }
        };
    }

    /**
     * Reply to {@code /selenium profile reset}
     *
     * @param stored edited profile
     * @param path path of the value, section or list
     * @param result result of the edit
     * @return lines
     */
    public static List<Component> reset(final ConfiguredCombatProfile stored, final String path, final CombatProfileEditor.Result result) {
        final boolean single = CombatProfileEditor.kind(stored, path).isPresent();
        return switch (result) {
            case final CombatProfileEditor.Result.Rejected rejected -> List.of(CombatProfileFeedback.rejectedPath(stored, path, rejected.reason()));
            case CombatProfileEditor.Result.Unchanged _ -> List.of(single
                ? CombatProfileFeedback.already(stored, path)
                : Component.text().append(CombatProfileFeedback.label(stored)).append(Component.text(path + " already uses the defaults", SeleniumMessages.INFO)).build()
            );
            case final CombatProfileEditor.Result.Applied applied -> {
                final List<Component> lines = new ArrayList<>();
                final CombatProfileEditor.Change change = single ? applied.change(path).orElse(null) : null;
                if (single && change == null) {
                    lines.add(CombatProfileFeedback.already(stored, path));
                } else if (change != null) {
                    lines.add(Component.text()
                        .append(CombatProfileFeedback.label(stored))
                        .append(Component.text(path + " reset to ", SeleniumMessages.SUCCESS))
                        .append(Component.text(Objects.requireNonNullElse(change.newValue(), "nothing"), SeleniumMessages.INFO))
                        .append(Component.text(" (was " + Objects.requireNonNullElse(change.oldValue(), "nothing") + ")", SeleniumMessages.SECONDARY))
                        .build());
                } else {
                    final List<CombatProfileEditor.Change> own = applied.changes().stream().filter(other -> CombatProfileFeedback.isUnder(other.path(), path)).toList();
                    lines.add(Component.text()
                        .append(CombatProfileFeedback.label(stored))
                        .append(Component.text("reset " + own.size() + (own.size() == 1 ? " value of " : " values of ") + path, SeleniumMessages.SUCCESS))
                        .append(CombatProfileFeedback.refreshed(applied.refreshed()))
                        .build());
                    final List<Component> changes = own.stream().map(other -> CombatProfileFeedback.change(other, path)).toList();
                    lines.addAll(changes.subList(0, Math.min(changes.size(), CombatProfileFeedback.CHANGE_LINES)).stream().map(SeleniumComponents::line).toList());
                    if (changes.size() > CombatProfileFeedback.CHANGE_LINES) {
                        lines.add(SeleniumComponents.line(SeleniumComponents.more(changes.subList(CombatProfileFeedback.CHANGE_LINES, changes.size()), SeleniumMessages.PRIMARY)
                            .append(Component.text(" more", SeleniumMessages.SECONDARY))));
                    }
                }
                final Component alsoApplied = CombatProfileFeedback.alsoApplied(applied, other -> !CombatProfileFeedback.isUnder(other.path(), path));
                if (alsoApplied != null) {
                    lines.add(SeleniumComponents.line(alsoApplied));
                }
                yield lines;
            }
        };
    }

    /**
     * Reply to adding an assisted block
     *
     * @param stored edited profile
     * @param input block or tag given
     * @param result result of the edit
     * @return reply
     */
    public static Reply blockAdded(final ConfiguredCombatProfile stored, final String input, final CombatProfileEditor.Result result) {
        return CombatProfileFeedback.block(stored, input, result, Component.text()
            .append(Component.text("Added ", SeleniumMessages.SUCCESS))
            .append(Component.text(AssistedBlocks.shortForm(input), SeleniumMessages.INFO))
            .build());
    }

    /**
     * Reply to removing an assisted block
     *
     * @param stored edited profile
     * @param input block or tag given
     * @param result result of the edit
     * @return reply
     */
    public static Reply blockRemoved(final ConfiguredCombatProfile stored, final String input, final CombatProfileEditor.Result result) {
        return CombatProfileFeedback.block(stored, input, result, Component.text()
            .append(Component.text("Removed ", SeleniumMessages.SUCCESS))
            .append(Component.text(AssistedBlocks.shortForm(input), SeleniumMessages.INFO))
            .build());
    }

    /**
     * Reply to setting a flag of an assisted block
     *
     * @param stored edited profile
     * @param input block or tag given
     * @param flag flag
     * @param value value given
     * @param result result of the edit
     * @return reply
     */
    public static Reply flagSet(final ConfiguredCombatProfile stored, final String input, final CombatProfileEditor.AssistedFlag flag, final boolean value, final CombatProfileEditor.Result result) {
        final Component trace = Component.text()
            .append(Component.text(AssistedBlocks.shortForm(input) + ": ", SeleniumMessages.INFO))
            .append(Component.text(AssistedBlocks.flagId(flag) + " ", SeleniumMessages.SECONDARY))
            .append(Component.text(CombatProfileFeedback.onOff(value), value ? SeleniumMessages.SUCCESS : SeleniumMessages.SECONDARY))
            .build();
        if (result instanceof CombatProfileEditor.Result.Unchanged) {
            return Reply.of(Component.text()
                .append(CombatProfileFeedback.label(stored))
                .append(trace)
                .append(Component.text(" (unchanged)", SeleniumMessages.SECONDARY))
                .build());
        }
        return CombatProfileFeedback.block(stored, input, result, trace);
    }

    private static Reply block(final ConfiguredCombatProfile stored, final String input, final CombatProfileEditor.Result result, final Component trace) {
        return switch (result) {
            case final CombatProfileEditor.Result.Rejected rejected -> Reply.of(CombatProfileFeedback.rejected(stored, "'" + input + "' " + rejected.reason(), rejected.reason()));
            case CombatProfileEditor.Result.Unchanged _ -> Reply.of(Component.text()
                .append(CombatProfileFeedback.label(stored))
                .append(Component.text("nothing changed", SeleniumMessages.INFO))
                .build());
            case final CombatProfileEditor.Result.Applied applied -> {
                final String block = AssistedBlocks.canonical(input);
                final Component alsoApplied = CombatProfileFeedback.alsoApplied(applied, change -> !CombatProfileFeedback.isEntry(change.path(), block));
                yield Reply.of(CombatProfileFeedback.confirmation(stored, trace, applied), trace, alsoApplied);
            }
        };
    }

    /**
     * Reply to {@code /selenium profile reload <profile>}
     *
     * @param stored reloaded profile
     * @param result result of the reload
     * @return line
     */
    public static Component reloaded(final ConfiguredCombatProfile stored, final CombatProfileEditor.Result result) {
        final String key = stored.key().asString();
        return switch (result) {
            case final CombatProfileEditor.Result.Rejected rejected -> Component.text("Failed to reload " + key + ": " + rejected.reason(), SeleniumMessages.ERROR);
            case CombatProfileEditor.Result.Unchanged _ -> Component.text("Reloaded " + key + ", no changes", SeleniumMessages.SUCCESS);
            case final CombatProfileEditor.Result.Applied applied -> {
                final int size = applied.changes().size();
                final TextComponent.Builder line = Component.text()
                    .append(Component.text("Reloaded " + key + ", ", SeleniumMessages.SUCCESS))
                    .append(Component.text(size + (size == 1 ? " value changed" : " values changed"), SeleniumMessages.PRIMARY)
                        .hoverEvent(SeleniumComponents.hover(CombatProfileFeedback.changeList(applied.changes()))));
                final int refreshed = applied.refreshed().total();
                if (refreshed > 0) {
                    line.append(Component.text(", " + CombatProfileFeedback.entities(refreshed) + " refreshed", SeleniumMessages.SUCCESS));
                }
                yield line.build();
            }
        };
    }

    /**
     * Section whose view holds a path, shown again to players after editing it
     *
     * @param stored configured profile
     * @param path path of a value, section or list
     * @return section, null for the summary
     */
    public static @Nullable String sectionOf(final ConfiguredCombatProfile stored, final String path) {
        if (CombatProfileEditor.kind(stored, path).isPresent() || path.equals(CombatProfileEditor.ASSISTED_BLOCKS_PATH)) {
            return CombatProfileView.parentOrNull(path);
        }
        return CombatProfileEditor.sections(CombatProfileEditor.defaults(stored)).contains(path) ? path : CombatProfileView.parentOrNull(path);
    }

    // Parts

    private static Component label(final ConfiguredCombatProfile stored) {
        return Component.text(ProfileClickCommands.profile(stored.key()) + ": ", SeleniumMessages.SECONDARY);
    }

    private static Component already(final ConfiguredCombatProfile stored, final String path) {
        final String value = CombatProfileEditor.value(CombatProfileEditor.tree(stored), path).orElse("?");
        return Component.text()
            .append(CombatProfileFeedback.label(stored))
            .append(Component.text(path + " is already " + value, SeleniumMessages.INFO))
            .build();
    }

    private static Component transition(final @Nullable String oldValue, final @Nullable String newValue) {
        return Component.text()
            .append(Component.text(Objects.requireNonNullElse(oldValue, "nothing"), SeleniumMessages.SECONDARY))
            .append(Component.text(" " + SeleniumGlyphs.TO + " ", SeleniumMessages.SECONDARY))
            .append(Component.text(Objects.requireNonNullElse(newValue, "nothing"), SeleniumMessages.SUCCESS))
            .build();
    }

    private static Component refreshed(final CombatProfileLifecycle.EntityCount refreshed) {
        if (refreshed.total() == 0) {
            return Component.empty();
        }
        return Component.text(" (" + CombatProfileFeedback.entities(refreshed.total()) + " refreshed)", SeleniumMessages.SECONDARY);
    }

    private static String entities(final int count) {
        return count + (count == 1 ? " entity" : " entities");
    }

    private static String onOff(final boolean value) {
        return value ? "on" : "off";
    }

    private static Component change(final CombatProfileEditor.Change change, final String relativeTo) {
        final String path = change.path().startsWith(relativeTo + ".") ? change.path().substring(relativeTo.length() + 1) : change.path();
        return Component.text()
            .append(Component.text(path + " ", SeleniumMessages.INFO))
            .append(CombatProfileFeedback.transition(change.oldValue(), change.newValue()))
            .build();
    }

    private static List<Component> changeList(final List<CombatProfileEditor.Change> changes) {
        return SeleniumComponents.capped(changes.stream().map(change -> CombatProfileFeedback.change(change, "")).toList());
    }

    /**
     * Line for the changes made in the file by hand that got applied along with the edit
     *
     * @param applied result of the edit
     * @param other matches the changes the edit didn't make itself
     * @return line, null if there are none
     */
    private static @Nullable Component alsoApplied(final CombatProfileEditor.Result.Applied applied, final Predicate<CombatProfileEditor.Change> other) {
        final List<CombatProfileEditor.Change> others = applied.changes().stream().filter(other).toList();
        if (others.isEmpty()) {
            return null;
        }
        return Component.text("Also applied " + others.size() + (others.size() == 1 ? " change" : " changes") + " made in the file", SeleniumMessages.SECONDARY)
            .hoverEvent(SeleniumComponents.hover(CombatProfileFeedback.changeList(others)));
    }

    /**
     * Confirmation of a typed edit: the trace of the menu, preceded by the profile and followed by the refreshed entities
     */
    private static Component confirmation(final ConfiguredCombatProfile stored, final Component trace, final CombatProfileEditor.Result.Applied applied) {
        return Component.text()
            .append(CombatProfileFeedback.label(stored))
            .append(trace)
            .append(CombatProfileFeedback.refreshed(applied.refreshed()))
            .build();
    }

    private static boolean isUnder(final String path, final String parent) {
        return path.equals(parent) || path.startsWith(parent + ".") || path.startsWith(parent + "[");
    }

    // Change paths of list entries look like pearls.assisted-blocks[minecraft:chest].chain-teleport
    private static boolean isEntry(final String path, final String block) {
        final String prefix = CombatProfileEditor.ASSISTED_BLOCKS_PATH + "[";
        if (!path.startsWith(prefix)) {
            return false;
        }
        final int end = path.indexOf(']', prefix.length());
        return end >= 0 && AssistedBlocks.canonical(path.substring(prefix.length(), end)).equals(block);
    }

    // Errors

    private static Component rejectedValue(final ConfiguredCombatProfile stored, final String path, final String input, final String reason) {
        if (reason.equals(CombatProfileFeedback.DOES_NOT_EXIST) || reason.equals(CombatProfileFeedback.NOT_A_SINGLE_VALUE)) {
            return CombatProfileFeedback.rejectedPath(stored, path, reason);
        }
        return CombatProfileFeedback.rejected(stored, path + ": '" + input + "' " + reason, reason);
    }

    private static Component rejectedPath(final ConfiguredCombatProfile stored, final String path, final String reason) {
        if (reason.equals(CombatProfileFeedback.NOT_A_SINGLE_VALUE)) {
            return CombatProfileFeedback.section(path);
        }
        if (reason.equals(CombatProfileFeedback.DOES_NOT_EXIST)) {
            return CombatProfileFeedback.unknownPath(path);
        }
        return CombatProfileFeedback.rejected(stored, path + " " + reason, reason);
    }

    /**
     * Error for a path that isn't a single value of a configured profile
     *
     * @param stored configured profile
     * @param path path
     * @return error
     */
    public static Component notAValue(final ConfiguredCombatProfile stored, final String path) {
        final boolean section = path.equals(CombatProfileEditor.ASSISTED_BLOCKS_PATH) || CombatProfileEditor.sections(CombatProfileEditor.defaults(stored)).contains(path);
        return section ? CombatProfileFeedback.section(path) : CombatProfileFeedback.unknownPath(path);
    }

    private static Component section(final String path) {
        return Component.text("'" + path + "' is a section, not a single value", SeleniumMessages.ERROR);
    }

    private static Component unknownPath(final String path) {
        return Component.text("'" + path + "' is not an option of this profile", SeleniumMessages.ERROR);
    }

    // Reasons about the file rather than the input, like "the file could not be read", read better on their own
    private static Component rejected(final ConfiguredCombatProfile stored, final String message, final String reason) {
        if (reason.startsWith("the ")) {
            return Component.text("Can't edit " + ProfileClickCommands.profile(stored.key()) + ", " + reason, SeleniumMessages.ERROR);
        }
        return Component.text(message, SeleniumMessages.ERROR);
    }

}
