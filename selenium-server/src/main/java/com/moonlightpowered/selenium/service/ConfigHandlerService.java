package com.moonlightpowered.selenium.service;

import com.moonlightpowered.selenium.combat.impl.configuration.ConfigModernCombatProfile;
import com.moonlightpowered.selenium.configuration.combat.ConfigModernCombatProfilePojo;
import com.moonlightpowered.selenium.configuration.misc.LocatableConfigContainer;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import com.moonlightpowered.selenium.configuration.SeleniumGlobalConfig;
import com.moonlightpowered.selenium.configuration.combat.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenium.combat.impl.configuration.ConfigLegacyCombatProfile;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.key.SeleniumKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@NullMarked
public final class ConfigHandlerService {
    private ConfigHandlerService() {
        throw new RuntimeException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigHandlerService.class);

    private static final String COMBAT_PROFILES_DIR_STRING = "combat-profiles";
    private static final ConcurrentMap<Key, LocatableConfigContainer<?>> CONFIGS = new ConcurrentHashMap<>();

    private static @Nullable Path COMBAT_PROFILES_DIR = null;

    public static void initialize(final Path configDir) {
        COMBAT_PROFILES_DIR = configDir.resolve(COMBAT_PROFILES_DIR_STRING);
        SeleniumGlobalConfig.init(configDir);
    }

    @SuppressWarnings("PatternValidation")
    public static void initializeProfiles() {
        final Path combatProfilesDir = COMBAT_PROFILES_DIR;
        if (combatProfilesDir == null) {
            throw new IllegalStateException("Combat Profiles Directory not initialized");
        }

        try {
            Files.createDirectories(combatProfilesDir);
            for (final CombatType type : CombatType.values()) {
                final Path folder = combatProfilesDir.resolve(type.name().toLowerCase(Locale.ROOT));
                Files.createDirectories(folder);

                try (final Stream<Path> paths = Files.walk(folder)) {
                    final List<Path> profilesPaths = paths
                        .filter(Files::isRegularFile)
                        .filter(path -> path.toString().endsWith(".yml"))
                        .toList();

                    for (Path profilePath : profilesPaths) {
                        // Get the key back from the file name
                        final String relativePathString = folder.relativize(profilePath).toString();
                        final String name = relativePathString.substring(0, relativePathString.lastIndexOf("."));

                        final Pattern pattern = Pattern.compile(KeyPattern.VALUE_PATTERN);
                        final Matcher matcher = pattern.matcher(name);
                        if (!matcher.matches()) {
                            LOGGER.warn("Invalid filename for '{}' combat profile, skipping...", relativePathString);
                            continue;
                        }

                        final Key key = SeleniumKey.key(name);
                        final LocatableConfigContainer<?> container = CONFIGS.get(key);
                        if (container != null) {
                            LOGGER.warn("Two configs exist under the same name at '{}' and '{}', skipping...", profilePath, container.location());
                            continue;
                        }

                        switch (type) {
                            case LEGACY -> {
                                final ConfigLegacyCombatProfilePojo pojo = ConfigurationLoader.from(profilePath)
                                    .withComments()
                                    .load(ConfigLegacyCombatProfilePojo::new);
                                pojo.save();
                                CombatProfileService.registerProfileGenerator(key, () -> new ConfigLegacyCombatProfile(key, pojo));
                                CONFIGS.put(key, new LocatableConfigContainer<>(profilePath, pojo));
                            }
                            case MODERN -> {
                                final ConfigModernCombatProfilePojo pojo = ConfigurationLoader.from(profilePath)
                                    .withComments()
                                    .load(ConfigModernCombatProfilePojo::new);
                                pojo.save();
                                CombatProfileService.registerProfileGenerator(key, () -> new ConfigModernCombatProfile(key, pojo));
                                CONFIGS.put(key, new LocatableConfigContainer<>(profilePath, pojo));
                            }
                            default -> LOGGER.error("Config '{}' of type '{}' is not supported", key, type);
                        }
                    }
                }
            }

        } catch (IOException e) {
            LOGGER.error("Failed to initialize combat profile configurations", e);
        }

    }

    public static Set<Key> getCombatProfileKeys() {
        return CONFIGS.keySet();
    }

    public static void reloadAllConfigs() {
        CONFIGS.values().forEach(container -> {
            container.config().reload();
            container.config().save();
        });
    }

    public static boolean createCombatProfile(final Key key, final CombatType type) {
        if (CONFIGS.containsKey(key)) {
            return false;
        }

        final Path combatProfilesDir = COMBAT_PROFILES_DIR;
        if (combatProfilesDir == null) {
            throw new IllegalStateException("Combat profile dir not initialized");
        }

        final Path profilePath = combatProfilesDir.resolve(type.name().toLowerCase(Locale.ROOT), String.format("%s.yml", key.value()));
        switch (type) {
            case LEGACY -> {
                ConfigLegacyCombatProfilePojo pojo = ConfigurationLoader.from(profilePath)
                    .withComments()
                    .load(ConfigLegacyCombatProfilePojo::new);
                CombatProfileService.registerProfileGenerator(key, () -> new ConfigLegacyCombatProfile(key, pojo));
                CONFIGS.put(key, new LocatableConfigContainer<>(profilePath, pojo));
                return true;
            }
            case MODERN -> {
                ConfigModernCombatProfilePojo pojo = ConfigurationLoader.from(profilePath)
                    .withComments()
                    .load(ConfigModernCombatProfilePojo::new);
                CombatProfileService.registerProfileGenerator(key, () -> new ConfigModernCombatProfile(key, pojo));
                CONFIGS.put(key, new LocatableConfigContainer<>(profilePath, pojo));
                return true;
            }
            default -> {}
        }

        return false;
    }

    public static Optional<LocatableConfigContainer<?>> getCombatProfile(final Key key) {
        return Optional.ofNullable(CONFIGS.get(key));
    }

    public static boolean deleteCombatProfile(final Key key) {
        final LocatableConfigContainer<?> container = CONFIGS.remove(key);
        if (container == null) {
            return false;
        }

        final Path combatProfilesDir = COMBAT_PROFILES_DIR;
        if (combatProfilesDir == null) {
            throw new IllegalStateException("Combat profile dir not initialized");
        }

        try {
            Files.deleteIfExists(container.location());
        } catch (IOException e) {
            LOGGER.error("Failed to delete combat profile {}", key, e);
        }

        return CombatProfileService.unregisterProfileGenerator(key);
    }

}
