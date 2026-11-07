package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.configured.ConfiguredCombatProfile;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import java.nio.file.Path;

/**
 * A combat profile loaded from a configuration file
 *
 * @param key profile key, always under the Selenium namespace
 * @param type combat type, given by the folder the file is in
 * @param file configuration file
 * @param config loaded configuration
 * @param profile profile shared by every entity using it
 */
@NullMarked
public record StoredProfile(
    Key key,
    CombatType type,
    Path file,
    CombatProfileConfig<?> config,
    ConfiguredCombatProfile<?> profile
) {
}
