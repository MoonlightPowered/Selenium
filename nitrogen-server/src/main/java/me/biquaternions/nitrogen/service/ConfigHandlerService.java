package me.biquaternions.nitrogen.service;

import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import me.biquaternions.nitrogen.NitrogenConfig;
import me.biquaternions.nitrogen.configuration.ConfigLegacyCombatProfilePojo;
import me.biquaternions.nitrogen.entity.combat.CombatType;
import net.kyori.adventure.key.Key;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.NullMarked;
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
import java.util.stream.Stream;

@NullMarked
public class ConfigHandlerService {
    private ConfigHandlerService() {
        throw new RuntimeException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigHandlerService.class);

    private static final String COMBAT_PROFILES_DIR = "combat-profiles";
    private static final ConcurrentMap<Key, ConfigurablePojo<?>> CONFIGS = new ConcurrentHashMap<>();

    public static void initialize(final Path configDir) {
        NitrogenConfig.init(configDir);

        Path combatProfilesDir = configDir.resolve(COMBAT_PROFILES_DIR);
        try {

            try (Stream<Path> paths = Files.walk(combatProfilesDir)) {
                List<Path> profilesPaths = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".yml"))
                    .toList();

                for (Path profilePath : profilesPaths) {

                    // TODO: Find the type field to infer the type of combat to read
                    try (final Reader reader = Files.newBufferedReader(profilePath)) {
                        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(reader);
                        String configType = (String) yaml.get("details.type", "NONE");
                        if (configType.equalsIgnoreCase("NONE")) {
                            continue;
                        }

                        CombatType type = CombatType.valueOf(configType);
                        if (type == CombatType.LEGACY) {
                            ConfigLegacyCombatProfilePojo profile = ConfigurationLoader.from(profilePath)
                                .withComments()
                                .load(() -> new ConfigLegacyCombatProfilePojo(combatProfilesDir, profilePath));
                            CONFIGS.put(profile.key, profile);
                        }

                    } catch (IllegalArgumentException | ClassCastException e) {
                        LOGGER.error("Invalid file format", e);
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

    public static void createCombatProfile(final Key key, final CombatType type) {
    }

}
