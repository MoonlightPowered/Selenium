package com.moonlightpowered.selenium;

import com.moonlightpowered.selenium.combat.CombatProfileRegistry;
import com.moonlightpowered.selenium.configuration.SeleniumGlobalConfig;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileStore;
import org.jspecify.annotations.NullMarked;
import java.nio.file.Path;

@NullMarked
public final class SeleniumLifecycle {
    private SeleniumLifecycle() {
        throw new IllegalStateException();
    }

    public static void bootstrap() {
        CombatProfileRegistry.bootstrap();
    }

    public static void initializeConfigs(final Path configDirectory) {
        SeleniumGlobalConfig.init(configDirectory);
        CombatProfileStore.setDirectory(configDirectory);
    }

    public static void loadCombatProfiles() {
        CombatProfileStore.loadAll();
    }

    public static void resolveDefaultCombatProfiles() {
        CombatProfileRegistry.resolveDefaults();
    }

}
