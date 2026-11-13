package com.moonlightpowered.selenium;

import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.configuration.SeleniumConfigurations;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileLoader;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.ConfigurateException;
import java.nio.file.Path;

/**
 * Entry points the server calls while starting up, in this order
 */
@NullMarked
public final class SeleniumBootstrap {
    private SeleniumBootstrap() {
        throw new IllegalStateException();
    }

    /**
     * Runs the lifecycle events plugins register combat profiles with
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
     * Reads the global and world defaults files, once the registries exist
     *
     * @param registryAccess registry access
     */
    public static void initializeConfigurations(final RegistryAccess registryAccess) {
        try {
            SeleniumConfigurations.get().initializeGlobalConfiguration(registryAccess);
            SeleniumConfigurations.get().initializeWorldDefaultsConfiguration(registryAccess);
        } catch (final ConfigurateException e) {
            throw new RuntimeException("Could not load the Selenium configuration files", e);
        }
    }

    /**
     * Loads the profiles stored in the combat folder and resolves the configured profiles
     *
     * @param server server
     */
    public static void loadCombatProfiles(final MinecraftServer server) {
        CombatProfileLoader.loadAll();
        CombatProfileLifecycle.resolveConfigured(server);
    }

}
