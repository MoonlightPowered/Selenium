package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.configuration.SeleniumConfigurations;
import com.moonlightpowered.selenium.key.SeleniumKey;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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
 * Files live in {@code config/combat/<type>/<name>.yml}, the folder decides the combat type and
 * the path relative to it decides the key, e.g. {@code combat/legacy/pvp/practice.yml} becomes
 * {@code selenium:pvp/practice}.
 */
@NullMarked
public final class CombatProfileLoader {
    private CombatProfileLoader() {
        throw new IllegalStateException();
    }

    public enum Result {
        SUCCESS,
        INVALID_NAME,
        ALREADY_EXISTS,
        NOT_FOUND,
        FAILED,
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileLoader.class);

    public static final String DIRECTORY_NAME = "combat";
    private static final String EXTENSION = ".yml";

    private static final ConcurrentMap<Key, ConfiguredCombatProfile> PROFILES = new ConcurrentHashMap<>();

    private static Path directory() {
        return SeleniumConfigurations.get().configDir().resolve(DIRECTORY_NAME);
    }

    private static Path folder(final CombatType<?> type) {
        return CombatProfileLoader.directory().resolve(type.id());
    }

    public static Set<Key> keys() {
        return PROFILES.keySet();
    }

    public static Collection<ConfiguredCombatProfile> all() {
        return PROFILES.values();
    }

    public static Optional<ConfiguredCombatProfile> find(final Key key) {
        return Optional.ofNullable(PROFILES.get(key));
    }

    public static void loadAll() {
        CombatProfileLoader.loadAll(new ArrayList<>());
    }

    private static void loadAll(final List<Key> failed) {
        for (final CombatType<?> type : CombatType.values()) {
            final Map<Key, Path> files;
            try {
                files = CombatProfileLoader.scan(type);
            } catch (final IOException e) {
                LOGGER.error("Failed to read the {} combat profiles folder", type, e);
                continue;
            }

            files.forEach((key, file) -> {
                final ConfiguredCombatProfile existing = PROFILES.get(key);
                if (existing != null) {
                    if (!existing.file().equals(file)) {
                        LOGGER.warn("Two combat profiles exist under the same name at '{}' and '{}', skipping...", file, existing.file());
                    }
                    return;
                }
                if (!CombatProfileLoader.load(key, type, file)) {
                    failed.add(key);
                }
            });
        }
    }

    public static List<Key> reloadAll() {
        final List<Key> failed = new ArrayList<>();
        for (final ConfiguredCombatProfile stored : List.copyOf(PROFILES.values())) {
            if (!Files.isRegularFile(stored.file())) {
                LOGGER.info("Combat profile file '{}' no longer exists, removing '{}'", stored.file(), stored.key().asString());
                CombatProfileLoader.remove(stored.key());
                continue;
            }
            if (!CombatProfileLoader.reload(stored)) {
                failed.add(stored.key());
            }
        }
        CombatProfileLoader.loadAll(failed);
        return failed;
    }

    public static boolean reload(final ConfiguredCombatProfile stored) {
        try {
            stored.reload();
            return true;
        } catch (final Exception e) {
            LOGGER.error("Failed to reload combat profile '{}'", stored.key().asString(), e);
            return false;
        }
    }

    public static Result create(final CombatType<?> type, final String name) {
        return CombatProfileLoader.create(type, name, null);
    }

    public static Result copy(final ConfiguredCombatProfile source, final String name) {
        return CombatProfileLoader.create(source.type(), name, source.file());
    }

    private static Result create(final CombatType<?> type, final String name, final @Nullable Path copyFrom) {
        final Optional<Key> keyOptional = SeleniumKey.tryParse(name);
        if (keyOptional.isEmpty()) {
            return Result.INVALID_NAME;
        }

        final Key key = keyOptional.get();
        final Path file = CombatProfileLoader.folder(type).resolve(name + EXTENSION);
        if (PROFILES.containsKey(key) || Files.exists(file)) {
            return Result.ALREADY_EXISTS;
        }

        try {
            Files.createDirectories(file.getParent());
            if (copyFrom != null) {
                Files.copy(copyFrom, file);
            }
        } catch (final IOException e) {
            LOGGER.error("Failed to create combat profile file '{}'", file, e);
            return Result.FAILED;
        }

        return CombatProfileLoader.load(key, type, file) ? Result.SUCCESS : Result.FAILED;
    }

    public static Result delete(final Key key) {
        final ConfiguredCombatProfile stored = PROFILES.get(key);
        if (stored == null) {
            return Result.NOT_FOUND;
        }

        try {
            Files.deleteIfExists(stored.file());
        } catch (final IOException e) {
            LOGGER.error("Failed to delete combat profile file '{}'", stored.file(), e);
            return Result.FAILED;
        }

        CombatProfileLoader.remove(key);
        return Result.SUCCESS;
    }

    private static boolean load(final Key key, final CombatType<?> type, final Path file) {
        try {
            final ConfiguredCombatProfile profile = ConfiguredCombatProfile.load(key, type, file);
            PROFILES.put(key, profile);
            CombatProfileLifecycle.register(profile);
            return true;
        } catch (final Exception e) {
            LOGGER.error("Failed to load combat profile '{}' from '{}'", key.asString(), file, e);
            return false;
        }
    }

    private static void remove(final Key key) {
        PROFILES.remove(key);
        CombatProfileLifecycle.unregister(key);
        CombatProfileLifecycle.resolveConfigured();
        CombatProfileLifecycle.reassignEntitiesUsing(key);
    }

    private static Map<Key, Path> scan(final CombatType<?> type) throws IOException {
        final Path folder = CombatProfileLoader.folder(type);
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
