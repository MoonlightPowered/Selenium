package com.moonlightpowered.selenium.combat;

import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import java.util.function.Supplier;

/**
 * The registrar for custom combat profiles. The event for this registrar is called
 * while initializing the combat profile service. This means that combat profiles
 * registered via this event will be usable in Selenium configuration files.
 * <p>
 * An example of a plugin registering a combat profile:
 * <pre>{@code
 * public class YourPluginBootstrap implements PluginBootstrap {
 *     @Override
 *     public void bootstrap(BootstrapContext context) {
 *         final LifecycleEventManager<BootstrapContext> manager = context.getLifecycleManager();
 *         manager.registerEventHandler(LifecycleEvents.COMBAT_PROFILES, event -> {
 *             CombatProfiles registrar = event.registrar();
 *             registrar.registerFactory(Key.key("yourplugin", "your_profile"), YourPluginCombatProfile::new);
 *         });
 *     }
 * }
 * }</pre>
 *
 * @see io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents#COMBAT_PROFILES
 */
@NullMarked
@ApiStatus.NonExtendable
public interface CombatProfiles extends Registrar {

    /**
     * Registers a combat profile factory
     *
     * @param key unique key
     * @param factory factory that creates a new combat profile instance
     */
    void registerFactory(Key key, Supplier<CombatProfile<?,?,?>> factory);

}
