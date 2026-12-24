package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import io.papermc.paper.configuration.Configuration;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Reads combat profiles as node trees with the layout of their files, and edits the values of
 * configured profiles.
 * <p>
 * Paths are the YAML keys joined with dots, like {@code knockback.horizontal} or
 * {@code impact.arrow.enabled}. Edits read the file fresh from disk, so changes made by hand since the
 * last reload are kept, and are validated by mapping the result before anything is written. Once
 * written the profile is reloaded and the entities using it are refreshed. Must be used from the main
 * thread.
 */
@NullMarked
public final class CombatProfileEditor {
    private CombatProfileEditor() {
        throw new IllegalStateException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileEditor.class);

    public static final String ASSISTED_BLOCKS_PATH = "pearls.assisted-blocks";

    private static final String ASSISTED_BLOCK_KEY = "block";
    private static final Map<String, Integer> MINIMUMS = Map.of(
        "general.max-fire-ticks-per-contact", 1,
        "pearls.chain-teleport.max-distance", 1
    );
    private static final ConcurrentMap<CombatType<?>, CommentedConfigurationNode> DEFAULTS = new ConcurrentHashMap<>();

    /**
     * Kind of value stored under a path, taken from its default. Input that doesn't parse as the kind
     * is still offered to the field's serializer, so types accepting a number or a keyword work.
     */
    public enum ValueKind {
        BOOLEAN,
        INTEGER,
        DECIMAL,
        TEXT,
    }

    /**
     * Flags of an entry in {@value CombatProfileEditor#ASSISTED_BLOCKS_PATH}
     */
    public enum AssistedFlag {
        INTERACTABLE_WHILE_HOLDING_PEARL("interactable-while-holding-pearl"),
        CHAIN_TELEPORT("chain-teleport"),
        ALLOW_DIAGONAL_CLIPPING("allow-diagonal-clipping");

        private final String key;

        AssistedFlag(final String key) {
            this.key = key;
        }

        /**
         * Key of the flag inside an entry
         *
         * @return key
         */
        public String key() {
            return this.key;
        }

        public static Optional<AssistedFlag> byKey(final String key) {
            for (final AssistedFlag flag : AssistedFlag.values()) {
                if (flag.key.equals(key)) {
                    return Optional.of(flag);
                }
            }
            return Optional.empty();
        }
    }

    /**
     * Entry of {@value CombatProfileEditor#ASSISTED_BLOCKS_PATH}
     *
     * @param block block as {@code <namespace>:<block>} or tag as {@code #<namespace>:<tag>}
     */
    public record AssistedEntry(String block, boolean interactableWhileHoldingPearl, boolean chainTeleport, boolean allowDiagonalClipping) {

        public boolean flag(final AssistedFlag flag) {
            return switch (flag) {
                case INTERACTABLE_WHILE_HOLDING_PEARL -> this.interactableWhileHoldingPearl;
                case CHAIN_TELEPORT -> this.chainTeleport;
                case ALLOW_DIAGONAL_CLIPPING -> this.allowDiagonalClipping;
            };
        }

    }

    /**
     * Value that changed between two trees. List entries use {@code <list>[<id>]} as path, where the
     * id is the entry's {@code block}, and the id as the value when the whole entry was added or removed.
     *
     * @param path path of the value
     * @param oldValue display value before, empty if it didn't exist
     * @param newValue display value after, empty if it no longer exists
     */
    public record Change(String path, Optional<String> oldValue, Optional<String> newValue) {
    }

    /**
     * Outcome of an edit or reload
     */
    public sealed interface Result {

        /**
         * Values changed, the profile was reloaded and the entities using it refreshed
         *
         * @param changes every value that changed in memory, including changes made by hand to the file
         * @param refreshed entities that got refreshed
         */
        record Applied(List<Change> changes, CombatProfileLifecycle.EntityCount refreshed) implements Result {

            public Applied {
                changes = List.copyOf(changes);
            }

            public Optional<Change> change(final String path) {
                return this.changes.stream().filter(change -> change.path().equals(path)).findFirst();
            }

        }

        /**
         * Nothing would change, nothing was written
         */
        record Unchanged() implements Result {
        }

        /**
         * Nothing was written and nothing changed in memory
         *
         * @param reason short reason, like {@code must be at least 1}
         */
        record Rejected(String reason) implements Result {
        }

    }

    /**
     * Values of a profile with the layout of a profile file, without the version field. Configured
     * profiles return the values last loaded, other profiles are described from their getters.
     *
     * @param profile profile
     * @return new tree, free to modify
     * @see CombatProfileConfiguration#of(CombatProfile)
     */
    public static CommentedConfigurationNode tree(final CombatProfile profile) {
        if (profile instanceof final ConfiguredCombatProfile stored) {
            final CommentedConfigurationNode node = stored.node();
            node.removeChild(Configuration.VERSION_FIELD);
            return node;
        }
        try {
            return CombatProfileConfiguration.of(profile).save();
        } catch (final SerializationException e) {
            throw new IllegalStateException("Could not describe combat profile '" + profile.key().asString() + "'", e);
        }
    }

    /**
     * Values a fresh file of the profile's combat type would have
     *
     * @param stored configured profile
     * @return new tree, free to modify
     */
    public static CommentedConfigurationNode defaults(final ConfiguredCombatProfile stored) {
        final CommentedConfigurationNode node = CombatProfileEditor.DEFAULTS.computeIfAbsent(stored.type(), CombatProfileEditor::createDefaults).copy();
        node.node("details", "display-name").raw(stored.key().value());
        return node;
    }

    private static CommentedConfigurationNode createDefaults(final CombatType<?> type) {
        try {
            return CombatProfileConfiguration.defaults(type, "").save();
        } catch (final SerializationException e) {
            throw new IllegalStateException("Could not save the defaults of combat type '" + type.id() + "'", e);
        }
    }

    /**
     * Paths of every single value in a tree, in file order. Lists are not included.
     *
     * @param tree tree
     * @return paths
     */
    public static List<String> paths(final ConfigurationNode tree) {
        final List<String> leaves = new ArrayList<>();
        CombatProfileEditor.walk("", tree, leaves, new ArrayList<>());
        return leaves;
    }

    /**
     * Paths of every section in a tree, in file order, like {@code knockback} or {@code projectiles.arrow}
     *
     * @param tree tree
     * @return paths
     */
    public static List<String> sections(final ConfigurationNode tree) {
        final List<String> sections = new ArrayList<>();
        CombatProfileEditor.walk("", tree, new ArrayList<>(), sections);
        return sections;
    }

    /**
     * Paths {@link #set(ConfiguredCombatProfile, String, String)} accepts for a configured profile
     *
     * @param stored configured profile
     * @return paths
     */
    public static List<String> editablePaths(final ConfiguredCombatProfile stored) {
        return CombatProfileEditor.paths(CombatProfileEditor.defaults(stored));
    }

    /**
     * Display value of a single value in a tree, decimals are written without widening noise
     *
     * @param tree tree
     * @param path path
     * @return value, empty if the path doesn't exist or isn't a single value
     */
    public static Optional<String> value(final ConfigurationNode tree, final String path) {
        if (!CombatProfileEditor.isWellFormed(path)) {
            return Optional.empty();
        }
        final ConfigurationNode node = CombatProfileEditor.node(tree, path);
        return CombatProfileEditor.isScalar(node) ? CombatProfileEditor.display(node.raw()) : Optional.empty();
    }

    /**
     * Kind of the value under a path of a configured profile
     *
     * @param stored configured profile
     * @param path path
     * @return kind, empty if the path doesn't exist or isn't a single value
     */
    public static Optional<ValueKind> kind(final ConfiguredCombatProfile stored, final String path) {
        if (!CombatProfileEditor.isWellFormed(path)) {
            return Optional.empty();
        }
        final ConfigurationNode node = CombatProfileEditor.node(CombatProfileEditor.defaults(stored), path);
        if (!CombatProfileEditor.isScalar(node)) {
            return Optional.empty();
        }
        final Object raw = node.raw();
        if (raw instanceof Boolean) {
            return Optional.of(ValueKind.BOOLEAN);
        }
        if (raw instanceof Integer || raw instanceof Long || raw instanceof Short || raw instanceof Byte) {
            return Optional.of(ValueKind.INTEGER);
        }
        if (raw instanceof Number) {
            return Optional.of(ValueKind.DECIMAL);
        }
        return Optional.of(ValueKind.TEXT);
    }

    /**
     * Entries of {@value #ASSISTED_BLOCKS_PATH} in a tree
     *
     * @param tree tree
     * @return entries in file order
     */
    public static List<AssistedEntry> assistedBlocks(final ConfigurationNode tree) {
        final List<AssistedEntry> entries = new ArrayList<>();
        for (final ConfigurationNode entry : CombatProfileEditor.node(tree, ASSISTED_BLOCKS_PATH).childrenList()) {
            entries.add(new AssistedEntry(
                entry.node(ASSISTED_BLOCK_KEY).getString(""),
                entry.node(AssistedFlag.INTERACTABLE_WHILE_HOLDING_PEARL.key()).getBoolean(),
                entry.node(AssistedFlag.CHAIN_TELEPORT.key()).getBoolean(),
                entry.node(AssistedFlag.ALLOW_DIAGONAL_CLIPPING.key()).getBoolean()
            ));
        }
        return entries;
    }

    /**
     * Values that differ between two trees, in the order of the trees. The version field is ignored.
     *
     * @param before tree before
     * @param after tree after
     * @return changes
     */
    public static List<Change> diff(final ConfigurationNode before, final ConfigurationNode after) {
        final List<Change> changes = new ArrayList<>();
        CombatProfileEditor.diff("", before, after, changes);
        return changes;
    }

    /**
     * Sets a single value of a configured profile
     *
     * @param stored configured profile
     * @param path path of the value
     * @param rawValue input, parsed by the {@link ValueKind} of the path
     * @return result, {@link Result.Unchanged} if the profile already uses this value
     */
    public static Result set(final ConfiguredCombatProfile stored, final String path, final String rawValue) {
        final Optional<ValueKind> kind = CombatProfileEditor.kind(stored, path);
        if (kind.isEmpty()) {
            return new Result.Rejected(CombatProfileEditor.unknownPathReason(stored, path));
        }

        final Input input;
        try {
            input = CombatProfileEditor.parse(kind.get(), path, rawValue);
        } catch (final Rejection rejection) {
            return rejection.result();
        }

        final List<Mutation> attempts = new ArrayList<>();
        for (final Object candidate : input.candidates()) {
            attempts.add((root, expected) -> {
                CombatProfileEditor.node(root, path).raw(candidate);
                expected.put(path, candidate);
            });
        }
        return CombatProfileEditor.edit(stored, attempts, input.reason().orElse(null));
    }

    /**
     * Resets a value of a configured profile to the value of a fresh file of its type. Sections reset
     * every single value under them, lists are only reset when given as the path.
     *
     * @param stored configured profile
     * @param path path of a value, section or list
     * @return result, {@link Result.Unchanged} if everything already uses the default
     */
    public static Result reset(final ConfiguredCombatProfile stored, final String path) {
        if (!CombatProfileEditor.isWellFormed(path)) {
            return new Result.Rejected("does not exist");
        }
        final ConfigurationNode defaults = CombatProfileEditor.defaults(stored);
        final ConfigurationNode node = CombatProfileEditor.node(defaults, path);
        if (node.virtual()) {
            return new Result.Rejected("does not exist");
        }

        if (node.isList()) {
            return CombatProfileEditor.edit(stored, (root, expected) -> CombatProfileEditor.node(root, path).from(node));
        }

        final List<String> leaves = new ArrayList<>();
        if (node.isMap()) {
            CombatProfileEditor.walk(path, node, leaves, new ArrayList<>());
        } else {
            leaves.add(path);
        }
        return CombatProfileEditor.edit(stored, (root, expected) -> {
            for (final String leaf : leaves) {
                final Object value = Objects.requireNonNull(CombatProfileEditor.node(defaults, leaf).raw());
                CombatProfileEditor.node(root, leaf).raw(value);
                expected.put(leaf, value);
            }
        });
    }

    /**
     * Adds an entry to {@value #ASSISTED_BLOCKS_PATH} with every flag disabled
     *
     * @param stored configured profile
     * @param blockOrTag {@code <namespace>:<block>} or {@code #<namespace>:<tag>}, the namespace defaults to minecraft
     * @return result
     */
    public static Result addAssistedBlock(final ConfiguredCombatProfile stored, final String blockOrTag) {
        final String block;
        try {
            block = CombatProfileEditor.parseAssisted(blockOrTag);
        } catch (final Rejection rejection) {
            return rejection.result();
        }

        return CombatProfileEditor.edit(stored, (root, expected) -> {
            final ConfigurationNode list = CombatProfileEditor.node(root, ASSISTED_BLOCKS_PATH);
            if (CombatProfileEditor.indexOf(list, block) >= 0) {
                throw new Rejection("is already an assisted block");
            }
            final ConfigurationNode entry = list.appendListNode();
            entry.node(ASSISTED_BLOCK_KEY).raw(block);
            for (final AssistedFlag flag : AssistedFlag.values()) {
                entry.node(flag.key()).raw(false);
            }
        });
    }

    /**
     * Removes an entry from {@value #ASSISTED_BLOCKS_PATH}, entries of blocks that no longer exist can be removed too
     *
     * @param stored configured profile
     * @param blockOrTag block or tag of the entry
     * @return result
     */
    public static Result removeAssistedBlock(final ConfiguredCombatProfile stored, final String blockOrTag) {
        final String block = CombatProfileEditor.canonicalAssisted(blockOrTag);
        return CombatProfileEditor.edit(stored, (root, expected) -> {
            final ConfigurationNode list = CombatProfileEditor.node(root, ASSISTED_BLOCKS_PATH);
            final int index = CombatProfileEditor.indexOf(list, block);
            if (index < 0) {
                throw new Rejection("is not an assisted block");
            }
            list.removeChild(index);
        });
    }

    /**
     * Sets a flag of an entry in {@value #ASSISTED_BLOCKS_PATH}
     *
     * @param stored configured profile
     * @param blockOrTag block or tag of the entry
     * @param flag flag
     * @param value new value
     * @return result, {@link Result.Unchanged} if the flag already has this value
     */
    public static Result setAssistedFlag(final ConfiguredCombatProfile stored, final String blockOrTag, final AssistedFlag flag, final boolean value) {
        final String block = CombatProfileEditor.canonicalAssisted(blockOrTag);
        return CombatProfileEditor.edit(stored, (root, expected) -> {
            final ConfigurationNode list = CombatProfileEditor.node(root, ASSISTED_BLOCKS_PATH);
            final int index = CombatProfileEditor.indexOf(list, block);
            if (index < 0) {
                throw new Rejection("is not an assisted block");
            }
            list.childrenList().get(index).node(flag.key()).raw(value);
        });
    }

    /**
     * Reloads a configured profile from its file and refreshes the entities using it if anything changed
     *
     * @param stored configured profile
     * @return result, {@link Result.Unchanged} if the file has the values already in use
     */
    public static Result reload(final ConfiguredCombatProfile stored) {
        try {
            return CombatProfileEditor.reloadAndRefresh(stored, CombatProfileEditor.tree(stored));
        } catch (final Rejection rejection) {
            return rejection.result();
        }
    }

    private static Result edit(final ConfiguredCombatProfile stored, final Mutation mutation) {
        return CombatProfileEditor.edit(stored, List.of(mutation), null);
    }

    private static Result edit(final ConfiguredCombatProfile stored, final List<Mutation> attempts, final @Nullable String reason) {
        try {
            return CombatProfileEditor.edit(stored, stored.type(), attempts, reason);
        } catch (final Rejection rejection) {
            return rejection.result();
        }
    }

    // Applies the first attempt that maps and keeps its values, otherwise rejects with the first attempt's reason
    private static <A extends KnockbackAttributes> Result edit(final ConfiguredCombatProfile stored, final CombatType<A> type, final List<Mutation> attempts, final @Nullable String reason) throws Rejection {
        if (!Files.isRegularFile(stored.file())) {
            throw new Rejection("the file no longer exists, reload the profiles");
        }

        final CommentedConfigurationNode original;
        try {
            original = CombatProfileConfiguration.read(stored.file());
        } catch (final ConfigurateException e) {
            LOGGER.error("Failed to read combat profile file '{}'", stored.file(), e);
            throw new Rejection("the file could not be read, check the console");
        }

        final List<Rejection> rejections = new ArrayList<>();
        for (final Mutation attempt : attempts) {
            final CommentedConfigurationNode root = original.copy();
            final Map<String, Object> expected = new LinkedHashMap<>();
            attempt.apply(root, expected);
            try {
                CombatProfileEditor.validate(stored, type, original, root, expected, reason);
            } catch (final Rejection rejection) {
                rejections.add(rejection);
                continue;
            }
            return CombatProfileEditor.commit(stored, root);
        }
        throw rejections.getFirst();
    }

    private static <A extends KnockbackAttributes> void validate(final ConfiguredCombatProfile stored, final CombatType<A> type, final ConfigurationNode original, final ConfigurationNode root, final Map<String, Object> expected, final @Nullable String reason) throws Rejection {
        final CombatProfileConfiguration<A> configuration;
        try {
            configuration = CombatProfileConfiguration.fromNode(type, stored.key(), root);
        } catch (final SerializationException | RuntimeException e) {
            if (CombatProfileEditor.maps(stored, type, original.copy())) {
                throw new Rejection(Objects.requireNonNullElse(reason, "is not a valid value"));
            }
            LOGGER.error("Combat profile '{}' can't be edited, its file has an invalid value", stored.key().asString(), e);
            throw new Rejection("the file has an invalid value, check the console");
        }

        for (final Map.Entry<String, Object> entry : expected.entrySet()) {
            final Object loaded = CombatProfileEditor.node(root, entry.getKey()).raw();
            if (CombatProfileEditor.sameValue(entry.getValue(), loaded)) {
                continue;
            }
            if (reason != null) {
                throw new Rejection(reason);
            }
            if (loaded instanceof final Number number && !Double.isFinite(number.doubleValue())) {
                throw new Rejection("is out of range");
            }
            throw new Rejection("is not allowed, it would load as " + CombatProfileEditor.display(loaded).orElse("nothing"));
        }

        try {
            configuration.toProfile(stored.key());
        } catch (final RuntimeException e) {
            LOGGER.error("Combat profile '{}' can't be edited, it can't be built with the new values", stored.key().asString(), e);
            throw new Rejection("the profile could not be built, check the console");
        }
    }

    private static <A extends KnockbackAttributes> boolean maps(final ConfiguredCombatProfile stored, final CombatType<A> type, final ConfigurationNode root) {
        try {
            CombatProfileConfiguration.fromNode(type, stored.key(), root);
            return true;
        } catch (final SerializationException | RuntimeException e) {
            return false;
        }
    }

    private static Result commit(final ConfiguredCombatProfile stored, final ConfigurationNode root) throws Rejection {
        final ConfigurationNode before = CombatProfileEditor.tree(stored);
        if (CombatProfileEditor.diff(before, root).isEmpty()) {
            return new Result.Unchanged();
        }

        try {
            CombatProfileConfiguration.write(root, stored.file());
        } catch (final ConfigurateException e) {
            LOGGER.error("Failed to write combat profile file '{}'", stored.file(), e);
            throw new Rejection("the file could not be written, check the console");
        }
        return CombatProfileEditor.reloadAndRefresh(stored, before);
    }

    private static Result reloadAndRefresh(final ConfiguredCombatProfile stored, final ConfigurationNode before) throws Rejection {
        if (!CombatProfileLoader.reload(stored)) {
            throw new Rejection("the profile could not be reloaded, check the console");
        }
        final List<Change> changes = CombatProfileEditor.diff(before, CombatProfileEditor.tree(stored));
        if (changes.isEmpty()) {
            return new Result.Unchanged();
        }
        return new Result.Applied(changes, CombatProfileLifecycle.refreshEntitiesUsing(stored.key()));
    }

    // Strictly parsed input is tried as is. Input that doesn't parse as its kind falls back to a lenient
    // scalar for the field's serializer, rejected with the strict reason if that fails too.
    private static Input parse(final ValueKind kind, final String path, final String input) throws Rejection {
        final String trimmed = input.trim();
        return switch (kind) {
            case BOOLEAN -> {
                if (trimmed.equalsIgnoreCase("true") || trimmed.equalsIgnoreCase("false")) {
                    yield new Input(List.of(Boolean.parseBoolean(trimmed)), Optional.empty());
                }
                yield new Input(List.of(CombatProfileEditor.lenient(input)), Optional.of("must be true or false"));
            }
            case INTEGER -> {
                final OptionalInt value = CombatProfileEditor.parseInteger(trimmed);
                if (value.isEmpty()) {
                    yield new Input(List.of(CombatProfileEditor.lenient(input)), Optional.of("must be a whole number"));
                }
                final Integer minimum = MINIMUMS.get(path);
                if (minimum != null && value.getAsInt() < minimum) {
                    throw new Rejection("must be at least " + minimum);
                }
                yield new Input(List.of(value.getAsInt()), Optional.empty());
            }
            case DECIMAL -> {
                final OptionalDouble value = CombatProfileEditor.parseDecimal(trimmed);
                if (value.isEmpty()) {
                    yield new Input(List.of(CombatProfileEditor.lenient(input)), Optional.of("must be a number"));
                }
                yield new Input(List.of(value.getAsDouble()), Optional.empty());
            }
            case TEXT -> {
                final Object lenient = CombatProfileEditor.lenient(input);
                yield new Input(lenient.equals(input) ? List.of(input) : List.of(input, lenient), Optional.empty());
            }
        };
    }

    private static Object lenient(final String input) {
        final String trimmed = input.trim();
        final OptionalInt integer = CombatProfileEditor.parseInteger(trimmed);
        if (integer.isPresent()) {
            return integer.getAsInt();
        }
        final OptionalDouble decimal = CombatProfileEditor.parseDecimal(trimmed);
        if (decimal.isPresent()) {
            return decimal.getAsDouble();
        }
        if (trimmed.equalsIgnoreCase("true") || trimmed.equalsIgnoreCase("false")) {
            return Boolean.parseBoolean(trimmed);
        }
        return input;
    }

    private static OptionalInt parseInteger(final String input) {
        try {
            return OptionalInt.of(Integer.parseInt(input));
        } catch (final NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    private static OptionalDouble parseDecimal(final String input) {
        try {
            final double value = Double.parseDouble(input);
            return Double.isFinite(value) ? OptionalDouble.of(value) : OptionalDouble.empty();
        } catch (final NumberFormatException e) {
            return OptionalDouble.empty();
        }
    }

    private static String unknownPathReason(final ConfiguredCombatProfile stored, final String path) {
        if (CombatProfileEditor.isWellFormed(path) && !CombatProfileEditor.node(CombatProfileEditor.defaults(stored), path).virtual()) {
            return "is not a single value";
        }
        return "does not exist";
    }

    private static String parseAssisted(final String input) throws Rejection {
        final boolean tag = CombatProfileConfiguration.AssistedBlock.isTag(input);
        final Identifier identifier = CombatProfileConfiguration.AssistedBlock.identifier(input)
            .orElseThrow(() -> new Rejection("must be <namespace>:<block> or #<namespace>:<tag>"));
        if (!CombatProfileConfiguration.AssistedBlock.exists(identifier, tag)) {
            throw new Rejection(tag ? "is not a block tag" : "is not a block");
        }
        return (tag ? "#" : "") + identifier;
    }

    private static String canonicalAssisted(final String input) {
        return CombatProfileConfiguration.AssistedBlock.identifier(input)
            .map(identifier -> (CombatProfileConfiguration.AssistedBlock.isTag(input) ? "#" : "") + identifier)
            .orElse(input);
    }

    private static int indexOf(final ConfigurationNode list, final String block) {
        final List<? extends ConfigurationNode> entries = list.childrenList();
        for (int i = 0; i < entries.size(); i++) {
            final String existing = entries.get(i).node(ASSISTED_BLOCK_KEY).getString("");
            if (CombatProfileEditor.canonicalAssisted(existing).equals(block)) {
                return i;
            }
        }
        return -1;
    }

    // Numbers compare by value, as written or as text, the rest by display value ignoring case
    private static boolean sameValue(final Object expected, final @Nullable Object loaded) {
        if (loaded == null) {
            return false;
        }
        final OptionalDouble loadedNumber = CombatProfileEditor.number(loaded);
        if (loadedNumber.isPresent() && !Double.isFinite(loadedNumber.getAsDouble())) {
            return false;
        }
        final OptionalDouble expectedNumber = CombatProfileEditor.number(expected);
        if (expectedNumber.isPresent() && loadedNumber.isPresent()) {
            return Double.compare(expectedNumber.getAsDouble(), loadedNumber.getAsDouble()) == 0
                || Float.compare((float) expectedNumber.getAsDouble(), (float) loadedNumber.getAsDouble()) == 0;
        }
        return CombatProfileEditor.displayValue(expected).equalsIgnoreCase(CombatProfileEditor.displayValue(loaded));
    }

    private static OptionalDouble number(final Object value) {
        if (value instanceof final Number number) {
            return OptionalDouble.of(number.doubleValue());
        }
        return value instanceof final String string ? CombatProfileEditor.parseDecimal(string.trim()) : OptionalDouble.empty();
    }

    private static boolean isWellFormed(final String path) {
        if (path.isEmpty()) {
            return false;
        }
        for (final String segment : path.split("\\.", -1)) {
            if (segment.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static ConfigurationNode node(final ConfigurationNode tree, final String path) {
        return tree.node((Object[]) path.split("\\.", -1));
    }

    private static boolean isScalar(final ConfigurationNode node) {
        return !node.virtual() && !node.isMap() && !node.isList() && node.raw() != null;
    }

    private static String join(final String path, final Object key) {
        return path.isEmpty() ? String.valueOf(key) : path + "." + key;
    }

    private static void walk(final String path, final ConfigurationNode node, final List<String> leaves, final List<String> sections) {
        for (final Map.Entry<Object, ? extends ConfigurationNode> entry : node.childrenMap().entrySet()) {
            if (path.isEmpty() && Configuration.VERSION_FIELD.equals(entry.getKey())) {
                continue;
            }
            final String childPath = CombatProfileEditor.join(path, entry.getKey());
            final ConfigurationNode child = entry.getValue();
            if (child.isMap()) {
                sections.add(childPath);
                CombatProfileEditor.walk(childPath, child, leaves, sections);
            } else if (CombatProfileEditor.isScalar(child)) {
                leaves.add(childPath);
            }
        }
    }

    private static void diff(final String path, final ConfigurationNode before, final ConfigurationNode after, final List<Change> changes) {
        if (before.isMap() || after.isMap()) {
            final Set<Object> keys = new LinkedHashSet<>(before.childrenMap().keySet());
            keys.addAll(after.childrenMap().keySet());
            for (final Object key : keys) {
                if (path.isEmpty() && Configuration.VERSION_FIELD.equals(key)) {
                    continue;
                }
                CombatProfileEditor.diff(CombatProfileEditor.join(path, key), before.node(key), after.node(key), changes);
            }
            return;
        }

        if (before.isList() || after.isList()) {
            final Map<String, ConfigurationNode> beforeEntries = CombatProfileEditor.listEntries(before);
            final Map<String, ConfigurationNode> afterEntries = CombatProfileEditor.listEntries(after);
            for (final Map.Entry<String, ConfigurationNode> entry : beforeEntries.entrySet()) {
                final String entryPath = path + "[" + entry.getKey() + "]";
                final ConfigurationNode afterEntry = afterEntries.get(entry.getKey());
                if (afterEntry == null) {
                    changes.add(new Change(entryPath, Optional.of(entry.getKey()), Optional.empty()));
                } else {
                    CombatProfileEditor.diff(entryPath, entry.getValue(), afterEntry, changes);
                }
            }
            for (final String id : afterEntries.keySet()) {
                if (!beforeEntries.containsKey(id)) {
                    changes.add(new Change(path + "[" + id + "]", Optional.empty(), Optional.of(id)));
                }
            }
            return;
        }

        final Optional<String> oldValue = CombatProfileEditor.display(before.raw());
        final Optional<String> newValue = CombatProfileEditor.display(after.raw());
        if (!oldValue.equals(newValue)) {
            changes.add(new Change(path, oldValue, newValue));
        }
    }

    private static Map<String, ConfigurationNode> listEntries(final ConfigurationNode list) {
        final Map<String, ConfigurationNode> entries = new LinkedHashMap<>();
        final List<? extends ConfigurationNode> children = list.childrenList();
        for (int i = 0; i < children.size(); i++) {
            final ConfigurationNode child = children.get(i);
            final Optional<String> block = child.isMap() ? Optional.ofNullable(child.node(ASSISTED_BLOCK_KEY).getString()) : Optional.empty();
            final Optional<String> scalar = CombatProfileEditor.isScalar(child) ? CombatProfileEditor.display(child.raw()) : Optional.empty();
            final String id = block.or(() -> scalar).orElse(String.valueOf(i));
            entries.putIfAbsent(id, child);
        }
        return entries;
    }

    private static Optional<String> display(final @Nullable Object raw) {
        return Optional.ofNullable(raw).map(CombatProfileEditor::displayValue);
    }

    private static String displayValue(final Object raw) {
        if (raw instanceof Double || raw instanceof Float) {
            final String value = raw.toString();
            return value.indexOf('E') >= 0 ? new BigDecimal(value).stripTrailingZeros().toPlainString() : value;
        }
        if (raw instanceof final String string) {
            return string;
        }
        return String.valueOf(raw);
    }

    /**
     * Values to try for an input, in order
     *
     * @param candidates values to try
     * @param reason rejection reason when none is accepted, empty to describe what the value would load as
     */
    private record Input(List<Object> candidates, Optional<String> reason) {
    }

    @FunctionalInterface
    private interface Mutation {

        /**
         * Applies the change to a root node read fresh from the file
         *
         * @param root root node
         * @param expected receives every single value set and the value it was set to, edits are
         *                 rejected if one of them changes once mapped
         * @throws Rejection if the change can't be applied
         */
        void apply(ConfigurationNode root, Map<String, Object> expected) throws Rejection;

    }

    private static final class Rejection extends Exception {

        private final String reason;

        Rejection(final String reason) {
            super(reason, null, false, false);
            this.reason = reason;
        }

        Result.Rejected result() {
            return new Result.Rejected(this.reason);
        }

    }

}
