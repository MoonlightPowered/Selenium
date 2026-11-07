package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatProfileRegistry;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.configured.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.key.SeleniumKey;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

/**
 * Combat profiles stored as configuration files.
 * <p>
 * Files live in {@code combat-profiles/<type>/<name>.yml}, the folder decides the combat type and
 * the path relative to it decides the key, e.g. {@code combat-profiles/legacy/pvp/practice.yml} becomes
 * {@code selenium:pvp/practice}.
 */
@NullMarked
public final class CombatProfileStore {
    private CombatProfileStore() {
        throw new IllegalStateException();
    }

    public enum Result {
        SUCCESS,
        INVALID_NAME,
        ALREADY_EXISTS,
        NOT_FOUND,
        FAILED,
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileStore.class);

    public static final String DIRECTORY_NAME = "combat-profiles";
    private static final String EXTENSION = ".yml";

    private static final ConcurrentMap<Key, StoredProfile> PROFILES = new ConcurrentHashMap<>();
    private static @Nullable Path directory = null;

    public static void setDirectory(final Path configDirectory) {
        directory = configDirectory.resolve(DIRECTORY_NAME);
    }

    private static Path directory() {
        final Path path = directory;
        if (path == null) {
            throw new IllegalStateException("Combat profiles directory not initialized");
        }
        return path;
    }

    private static Path folder(final CombatType type) {
        return CombatProfileStore.directory().resolve(type.id());
    }

    public static Set<Key> keys() {
        return PROFILES.keySet();
    }

    public static Collection<StoredProfile> all() {
        return PROFILES.values();
    }

    public static Optional<StoredProfile> find(final Key key) {
        return Optional.ofNullable(PROFILES.get(key));
    }

    /**
     * Loads every profile file that is not loaded yet
     */
    public static void loadAll() {
        for (final CombatType type : CombatType.values()) {
            final Map<Key, Path> files;
            try {
                files = CombatProfileStore.scan(type);
            } catch (IOException e) {
                LOGGER.error("Failed to read the {} combat profiles folder", type, e);
                continue;
            }

            files.forEach((key, file) -> {
                final StoredProfile existing = PROFILES.get(key);
                if (existing != null) {
                    if (!existing.file().equals(file)) {
                        LOGGER.warn("Two combat profiles exist under the same name at '{}' and '{}', skipping...", file, existing.file());
                    }
                    return;
                }
                CombatProfileStore.load(key, type, file);
            });
        }
    }

    public static void reloadAll() {
        for (final StoredProfile stored : List.copyOf(PROFILES.values())) {
            if (!Files.isRegularFile(stored.file())) {
                LOGGER.info("Combat profile file '{}' no longer exists, removing '{}'", stored.file(), stored.key().asString());
                CombatProfileStore.remove(stored.key());
                continue;
            }
            try {
                stored.config().reload();
                stored.config().save();
            } catch (Exception e) {
                LOGGER.error("Failed to reload combat profile '{}'", stored.key().asString(), e);
            }
        }
        CombatProfileStore.loadAll();
    }

    /**
     * Creates a new profile file filled with the defaults of its combat type
     *
     * @param type combat type
     * @param name profile name, becomes the key value under the {@code selenium} namespace
     * @return result
     */
    public static Result create(final CombatType type, final String name) {
        return CombatProfileStore.create(type, name, null);
    }

    /**
     * Creates a new profile file as a copy of another configured profile, keeping its combat type
     *
     * @param source profile to copy
     * @param name profile name, becomes the key value under the {@code selenium} namespace
     * @return result
     */
    public static Result copy(final StoredProfile source, final String name) {
        return CombatProfileStore.create(source.type(), name, source.file());
    }

    private static Result create(final CombatType type, final String name, final @Nullable Path copyFrom) {
        final Optional<Key> keyOptional = SeleniumKey.tryParse(name);
        if (keyOptional.isEmpty()) {
            return Result.INVALID_NAME;
        }

        final Key key = keyOptional.get();
        final Path file = CombatProfileStore.folder(type).resolve(name + EXTENSION);
        if (PROFILES.containsKey(key) || Files.exists(file)) {
            return Result.ALREADY_EXISTS;
        }

        try {
            Files.createDirectories(file.getParent());
            if (copyFrom != null) {
                Files.copy(copyFrom, file);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to create combat profile file '{}'", file, e);
            return Result.FAILED;
        }

        return CombatProfileStore.load(key, type, file) ? Result.SUCCESS : Result.FAILED;
    }

    /**
     * Deletes a profile and its file. Entities using it get the default profile assigned.
     *
     * @param key profile key
     * @return result
     */
    public static Result delete(final Key key) {
        final StoredProfile stored = PROFILES.get(key);
        if (stored == null) {
            return Result.NOT_FOUND;
        }

        try {
            Files.deleteIfExists(stored.file());
        } catch (IOException e) {
            LOGGER.error("Failed to delete combat profile file '{}'", stored.file(), e);
            return Result.FAILED;
        }

        CombatProfileStore.remove(key);
        return Result.SUCCESS;
    }

    private static boolean load(final Key key, final CombatType type, final Path file) {
        try {
            final CombatProfileConfig<?> config = type.loadConfig(file, key.value());
            final ConfiguredCombatProfile<?> profile = config.createProfile(key);
            PROFILES.put(key, new StoredProfile(key, type, file, config, profile));
            CombatProfileRegistry.register(key, () -> profile);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to load combat profile '{}' from '{}'", key.asString(), file, e);
            return false;
        }
    }

    private static void remove(final Key key) {
        PROFILES.remove(key);
        CombatProfileRegistry.unregister(key);
        CombatProfileRegistry.resolveDefaults();
        CombatProfileRegistry.reassignEntitiesUsing(key);
    }

    private static Map<Key, Path> scan(final CombatType type) throws IOException {
        final Path folder = CombatProfileStore.folder(type);
        Files.createDirectories(folder);

        final Map<Key, Path> files = new LinkedHashMap<>();
        try (final Stream<Path> paths = Files.walk(folder)) {
            for (final Path file : paths.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(EXTENSION)).toList()) {
                final String relative = folder.relativize(file).toString().replace(file.getFileSystem().getSeparator(), "/");
                final String name = relative.substring(0, relative.length() - EXTENSION.length());

                SeleniumKey.tryParse(name).ifPresentOrElse(
                    key -> files.put(key, file),
                    () -> LOGGER.warn("Invalid file name for combat profile '{}', only lowercase letters, numbers, '.', '-', '_' and '/' are allowed, skipping...", relative)
                );
            }
        }
        return files;
    }

}
