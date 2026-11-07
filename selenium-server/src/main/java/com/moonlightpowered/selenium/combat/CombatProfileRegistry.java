package com.moonlightpowered.selenium.combat;

import com.google.common.base.Preconditions;
import com.moonlightpowered.selenium.combat.builtin.BuiltinCombatProfiles;
import com.moonlightpowered.selenium.configuration.SeleniumGlobalConfig;
import com.moonlightpowered.selenium.key.SeleniumKey;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

@NullMarked
public final class CombatProfileRegistry {
    private CombatProfileRegistry() {
        throw new IllegalStateException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileRegistry.class);
    private static final ConcurrentMap<Key, Supplier<CombatProfile<?,?,?>>> FACTORIES = new ConcurrentHashMap<>();

    private static volatile Key defaultProfileKey = BuiltinCombatProfiles.LEGACY_KEY;
    private static volatile Supplier<CombatProfile<?,?,?>> defaultProfileFactory = BuiltinCombatProfiles::legacy;
    private static volatile Key fallbackProfileKey = BuiltinCombatProfiles.LEGACY_KEY;
    private static volatile CombatProfile<?,?,?> fallbackProfile = BuiltinCombatProfiles.legacy();

    static {
        FACTORIES.put(BuiltinCombatProfiles.LEGACY_KEY, BuiltinCombatProfiles::legacy);
        FACTORIES.put(BuiltinCombatProfiles.MODERN_KEY, BuiltinCombatProfiles::modern);
    }

    public static void bootstrap() {
        final PluginProfileRegistrar registrar = new PluginProfileRegistrar();
        LifecycleEventRunner.INSTANCE.callStaticRegistrarEvent(LifecycleEvents.COMBAT_PROFILES,
            registrar,
            BootstrapContext.class
        );
        FACTORIES.putAll(registrar.getFactories());
    }

    /**
     * Throws if the key uses a namespace plugins are not allowed to register under
     *
     * @param key key to check
     */
    public static void checkPluginNamespace(final Key key) {
        Preconditions.checkArgument(!key.namespace().equals(Key.MINECRAFT_NAMESPACE), "Cannot register profiles under the Minecraft namespace");
        Preconditions.checkArgument(!SeleniumKey.is(key), "Cannot register profiles under the Selenium namespace");
    }

    public static boolean contains(final Key key) {
        return FACTORIES.containsKey(key);
    }

    public static Set<Key> keys() {
        return FACTORIES.keySet();
    }

    public static Optional<Supplier<CombatProfile<?,?,?>>> findFactory(final Key key) {
        return Optional.ofNullable(FACTORIES.get(key));
    }

    /**
     * Registers a combat profile factory, replacing any previous factory with the same key
     *
     * @param key unique key, cannot be under the Minecraft namespace
     * @param factory factory
     * @return true if no profile was previously registered under this key
     */
    public static boolean register(final Key key, final Supplier<CombatProfile<?,?,?>> factory) {
        Preconditions.checkArgument(!key.namespace().equals(Key.MINECRAFT_NAMESPACE), "Cannot register profiles under the Minecraft namespace");
        return FACTORIES.put(key, factory) == null;
    }

    /**
     * Unregisters a combat profile factory
     *
     * @param key unique key, cannot be under the Minecraft namespace
     * @return true if a profile was registered under this key
     */
    public static boolean unregister(final Key key) {
        Preconditions.checkArgument(!key.namespace().equals(Key.MINECRAFT_NAMESPACE), "Cannot unregister profiles under the Minecraft namespace");
        return FACTORIES.remove(key) != null;
    }

    /**
     * Resolves the default and fallback profiles set in the global configuration.
     * Must be called once every profile has been registered, and again after any reload.
     */
    public static void resolveDefaults() {
        final SeleniumGlobalConfig.Combat config = SeleniumGlobalConfig.getInstance().combat;

        final Key defaultKey = CombatProfileRegistry.resolveConfiguredKey(config.defaultProfile, "default");
        defaultProfileKey = defaultKey;
        defaultProfileFactory = FACTORIES.getOrDefault(defaultKey, BuiltinCombatProfiles::legacy);

        final Key fallbackKey = CombatProfileRegistry.resolveConfiguredKey(config.fallbackProfile, "fallback");
        fallbackProfileKey = fallbackKey;
        fallbackProfile = FACTORIES.getOrDefault(fallbackKey, BuiltinCombatProfiles::legacy).get();
    }

    @SuppressWarnings("PatternValidation")
    private static Key resolveConfiguredKey(final String value, final String purpose) {
        if (Key.parseable(value)) {
            final Key key = Key.key(value);
            if (FACTORIES.containsKey(key)) {
                return key;
            }
        }
        LOGGER.warn("Cannot use '{}' as the {} combat profile, make sure this profile exists", value, purpose);
        LOGGER.warn("Using '{}' as the {} combat profile instead...", BuiltinCombatProfiles.LEGACY_KEY.asString(), purpose);
        return BuiltinCombatProfiles.LEGACY_KEY;
    }

    public static Key defaultProfileKey() {
        return defaultProfileKey;
    }

    /**
     * Creates a new instance of the default profile
     *
     * @return profile
     */
    public static CombatProfile<?,?,?> createDefaultProfile() {
        return defaultProfileFactory.get();
    }

    public static Key fallbackProfileKey() {
        return fallbackProfileKey;
    }

    /**
     * Profile used when the source of an effect isn't an entity, like arrows fired from a dispenser
     *
     * @return fallback profile
     */
    public static CombatProfile<?,?,?> fallbackProfile() {
        return fallbackProfile;
    }

    /**
     * Assigns the default profile to every loaded entity currently using the given profile.
     * Used when a profile stops existing, so entities don't keep a stale copy of it.
     * <p>
     * Might cause a lag spike, I'll might revisit this in the future if it's too noticeable
     *
     * @param key profile key
     * @return number of entities that got reassigned
     */
    public static int reassignEntitiesUsing(final Key key) {
        int count = 0;
        for (final World world : Bukkit.getWorlds()) {
            for (final LivingEntity entity : world.getLivingEntities()) {
                if (entity.getCombatProfile().getKey().equals(key)) {
                    entity.setCombatProfileByKey(defaultProfileKey);
                    count++;
                }
            }
        }
        return count;
    }

}
