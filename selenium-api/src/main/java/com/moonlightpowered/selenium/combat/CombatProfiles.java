package com.moonlightpowered.selenium.combat;

import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import java.util.function.Consumer;

/**
 * The registrar for combat profiles. The event for this registrar is called while bootstrapping
 * the server, before any configuration is read, so profiles registered through it can be
 * referenced from Selenium's configuration files and commands.
 * <p>
 * Profiles registered with a builder can be rebuilt with {@link org.bukkit.Server#reloadCombatProfile(Key)},
 * which runs the builder again. Plugins that make their profiles configurable manage their own
 * configuration and read it from the builder.
 * <p>
 * An example of a plugin registering a combat profile that only changes the knockback:
 * <pre>{@code
 * public class YourPluginBootstrap implements PluginBootstrap {
 *     @Override
 *     public void bootstrap(BootstrapContext context) {
 *         context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMBAT_PROFILES, event -> {
 *             event.registrar().register(Key.key("yourplugin", "your_profile"), builder -> builder
 *                 .copyOf(CombatProfileKeys.LEGACY)
 *                 .displayName(Component.text("Your profile"))
 *                 .knockback(new YourKnockbackFormula(), knockback -> knockback
 *                     .attributes(new YourKnockbackAttributes(...))
 *                     .resetsSprint(true)));
 *         });
 *     }
 * }
 * }</pre>
 * <p>
 * You can also register profiles in {@link org.bukkit.plugin.java.JavaPlugin#onEnable()} by getting the
 * {@link io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager} from the plugin. Those are registered
 * once every plugin is enabled, so they can't be referenced from Selenium's configuration files and entities
 * loaded before that don't keep them.
 *
 * @see io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents#COMBAT_PROFILES
 */
@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface CombatProfiles extends Registrar {

    /**
     * Creates a builder for a new profile, seeded with the values of {@link CombatProfileKeys#LEGACY}
     *
     * @param key unique key of the profile, cannot be under the {@code minecraft} or {@code selenium} namespaces
     * @return builder
     */
    @Contract(value = "_ -> new", pure = true)
    CombatProfile.Builder builder(Key key);

    /**
     * Registers a combat profile under its {@link CombatProfile#key()}
     *
     * @param profile profile
     * @throws IllegalArgumentException if the key is under the {@code minecraft} or {@code selenium} namespaces,
     * or is already registered
     */
    void register(CombatProfile profile);

    /**
     * Builds and registers a combat profile. The builder is kept and runs again every time the
     * profile is reloaded.
     *
     * @param key unique key of the profile
     * @param builder configures the profile, seeded with the values of {@link CombatProfileKeys#LEGACY}
     * @throws IllegalArgumentException if the key is under the {@code minecraft} or {@code selenium} namespaces,
     * or is already registered
     * @see org.bukkit.Server#reloadCombatProfile(Key)
     */
    void register(Key key, Consumer<CombatProfile.Builder> builder);

}
