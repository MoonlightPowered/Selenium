package com.moonlightpowered.selenium;

import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.configuration.SeleniumConfigurations;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileLoader;
import net.minecraft.server.dedicated.DedicatedServer;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.ConfigurateException;
import java.nio.file.Path;

/**
 * Entry points the server calls while starting up, in this order
 */
@NullMarked
public final class SeleniumLifecycle {
    private SeleniumLifecycle() {
        throw new IllegalStateException();
    }

    /**
     * Runs the lifecycle events bootstrappers register combat profiles with
     */
    public static void bootstrap() {
        CombatProfileLifecycle.bootstrap();
    }

    /**
     * Prepares the configuration folder, right after Paper prepares its own
     *
     * @param configDirectory Paper's configuration folder
     */
    public static void setupConfigurations(final Path configDirectory) {
        SeleniumConfigurations.setup(configDirectory);
    }

    /**
     * Reads the global and world defaults files, right after Paper reads its own
     *
     * @param server the server
     */
    public static void initializeConfigurations(final DedicatedServer server) {
        try {
            SeleniumConfigurations.get().initializeGlobalConfiguration(server);
            SeleniumConfigurations.get().initializeWorldDefaultsConfiguration(server.registryAccess());
        } catch (final ConfigurateException e) {
            throw new RuntimeException("Could not load the Selenium configuration files", e);
        }
    }

    /**
     * Loads the profiles stored in the combat folder and resolves the configured profiles
     */
    public static void loadCombatProfiles() {
        CombatProfileLoader.loadAll();
        CombatProfileLifecycle.resolveConfigured();
    }

    /**
     * Runs the lifecycle events plugins register combat profiles with, once they are enabled
     */
    public static void registerPluginCombatProfiles() {
        CombatProfileLifecycle.callPluginEvent();
    }

}
