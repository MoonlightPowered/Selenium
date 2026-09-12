package com.moonlightpowered.selenium.service;

import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import it.unimi.dsi.fastutil.Pair;
import com.moonlightpowered.selenium.configuration.SeleniumGlobalConfig;
import com.moonlightpowered.selenium.configuration.combat.ConfigLegacyCombatProfilePojo;
import com.moonlightpowered.selenium.combat.impl.configuration.ConfigLegacyCombatProfile;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.key.SeleniumKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@NullMarked
public class ConfigHandlerService {
    private ConfigHandlerService() {
        throw new RuntimeException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigHandlerService.class);

    private static final String COMBAT_PROFILES_DIR_STRING = "combat-profiles";
    private static final ConcurrentMap<Key, Pair<Path, ConfigurablePojo<?>>> CONFIGS = new ConcurrentHashMap<>();

    private static final String KEY_NAMESPACE_SEPARATOR = ":";
    private static final String FILE_NAMESPACE_SEPARATOR = "$";

    private static @Nullable Path COMBAT_PROFILES_DIR = null;

    @SuppressWarnings("PatternValidation")
    public static void initialize(final Path configDir) {
        Path combatProfilesDir = configDir.resolve(COMBAT_PROFILES_DIR_STRING);
        COMBAT_PROFILES_DIR = combatProfilesDir;
        try {

            Files.createDirectories(combatProfilesDir);
            try (Stream<Path> paths = Files.walk(combatProfilesDir)) {
                List<Path> profilesPaths = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".yml"))
                    .toList();

                for (Path profilePath : profilesPaths) {
                    try (final Reader reader = Files.newBufferedReader(profilePath)) {
                        // Easiest way to get the type field, sadly this means it will read the file twice
                        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(reader);
                        String configType = (String) yaml.get("details.type", "NONE");
                        if (configType.equalsIgnoreCase("NONE")) {
                            continue;
                        }

                        CombatType type = CombatType.valueOf(configType);
                        if (type == CombatType.LEGACY) {
                            // Get the key back from the file name
                            String relativePathString = combatProfilesDir.relativize(profilePath).toString();
                            String name = relativePathString.substring(0, relativePathString.lastIndexOf("."));

                            final Pattern pattern = Pattern.compile(KeyPattern.VALUE_PATTERN);
                            final Matcher matcher = pattern.matcher(name);
                            if (!matcher.matches()) {
                                LOGGER.warn("Invalid filename for '{}' combat profile, skipping...", relativePathString);
                                continue;
                            }

                            Key key = SeleniumKey.key(name);
                            ConfigLegacyCombatProfilePojo pojo = ConfigurationLoader.from(profilePath)
                                .withComments()
                                .load(ConfigLegacyCombatProfilePojo::new);
                            pojo.save();

                            CombatProfileService.registerProfileGenerator(key, () -> new ConfigLegacyCombatProfile(key, pojo));
                            CONFIGS.put(key, Pair.of(profilePath, pojo));
                        }

                    } catch (IllegalArgumentException | ClassCastException e) {
                        LOGGER.error("Invalid file format", e);
                    }

                }
            }
            SeleniumGlobalConfig.init(configDir);

        } catch (IOException e) {
            LOGGER.error("Failed to initialize combat profile configurations", e);
        }

    }

    public static Set<Key> getCombatProfileKeys() {
        return CONFIGS.keySet();
    }

    public static void reloadAllConfigs() {
        CONFIGS.values().forEach(pair -> pair.second().reload());
    }

    public static boolean createCombatProfile(final Key key, final CombatType type) {
        if (CONFIGS.containsKey(key)) {
            return false;
        }

        final Path combatProfilesDir = COMBAT_PROFILES_DIR;
        if (combatProfilesDir == null) {
            throw new IllegalStateException("Combat profile dir not initialized");
        }

        final Path profilePath = combatProfilesDir.resolve(String.format("%s.yml", key.value()));
        if (type == CombatType.LEGACY) {
            ConfigLegacyCombatProfilePojo pojo = ConfigurationLoader.from(profilePath)
                .withComments()
                .load(ConfigLegacyCombatProfilePojo::new);
            CombatProfileService.registerProfileGenerator(key, () -> new ConfigLegacyCombatProfile(key, pojo));
            CONFIGS.put(key, Pair.of(profilePath, pojo));
            return true;
        }

        return false;
    }

    public static boolean deleteCombatProfile(final Key key) {
        final Pair<Path, ConfigurablePojo<?>> pojo = CONFIGS.remove(key);
        if (pojo == null) {
            return false;
        }

        final Path combatProfilesDir = COMBAT_PROFILES_DIR;
        if (combatProfilesDir == null) {
            throw new IllegalStateException("Combat profile dir not initialized");
        }

        try {
            Files.deleteIfExists(pojo.first());
        } catch (IOException e) {
            LOGGER.error("Failed to delete combat profile {}", key, e);
        }

        return CombatProfileService.unregisterProfileGenerator(key);
    }

}
