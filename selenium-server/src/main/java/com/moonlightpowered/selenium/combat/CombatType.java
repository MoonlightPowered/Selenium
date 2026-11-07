package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfig;
import com.moonlightpowered.selenium.configuration.profile.LegacyCombatProfileConfig;
import com.moonlightpowered.selenium.configuration.profile.ModernCombatProfileConfig;
import org.jspecify.annotations.NullMarked;
import java.nio.file.Path;
import java.util.function.BiFunction;

@NullMarked
public enum CombatType {
    LEGACY("legacy", (file, displayName) -> CombatProfileConfig.load(file, () -> new LegacyCombatProfileConfig(displayName))),
    MODERN("modern", (file, displayName) -> CombatProfileConfig.load(file, () -> new ModernCombatProfileConfig(displayName))),
    ;

    private final String id;
    private final BiFunction<Path, String, CombatProfileConfig<?>> loader;

    CombatType(final String id, final BiFunction<Path, String, CombatProfileConfig<?>> loader) {
        this.id = id;
        this.loader = loader;
    }

    /**
     * Lowercase identifier, used for folder names and command arguments
     *
     * @return identifier
     */
    public String id() {
        return this.id;
    }

    /**
     * Loads the configuration at the given file, creating it with defaults if it doesn't exist yet
     *
     * @param file configuration file
     * @param defaultDisplayName display name to use when the file doesn't exist yet
     * @return loaded configuration
     */
    public CombatProfileConfig<?> loadConfig(final Path file, final String defaultDisplayName) {
        return this.loader.apply(file, defaultDisplayName);
    }

    @Override
    public String toString() {
        return this.id;
    }

}
