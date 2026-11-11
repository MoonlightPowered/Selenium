package com.moonlightpowered.selenium.combat;

import com.google.common.base.Preconditions;
import com.moonlightpowered.selenium.configuration.SeleniumGlobalConfiguration;
import com.moonlightpowered.selenium.key.SeleniumKey;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.key.Key;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Every combat profile the server knows about: the built-in ones, the ones plugins registered
 * during bootstrap and the ones loaded from the combat directory
 */
@NullMarked
public final class CombatProfileLifecycle {
    private CombatProfileLifecycle() {
        throw new IllegalStateException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileLifecycle.class);
    private static final ConcurrentMap<Key, CombatProfile> PROFILES = new ConcurrentHashMap<>();

    private static volatile CombatProfile fallbackProfile = BuiltinCombatProfiles.LEGACY;

    static {
        PROFILES.put(BuiltinCombatProfiles.LEGACY.key(), BuiltinCombatProfiles.LEGACY);
        PROFILES.put(BuiltinCombatProfiles.MODERN.key(), BuiltinCombatProfiles.MODERN);
    }

    /**
     * Calls the {@code COMBAT_PROFILES} lifecycle event so plugins can register their profiles
     */
    public static void bootstrap() {
        final SeleniumCombatProfileRegistrar registrar = new SeleniumCombatProfileRegistrar();
        LifecycleEventRunner.INSTANCE.callStaticRegistrarEvent(LifecycleEvents.COMBAT_PROFILES, registrar, BootstrapContext.class);
        PROFILES.putAll(registrar.profiles());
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
        return PROFILES.containsKey(key);
    }

    public static Set<Key> keys() {
        return PROFILES.keySet();
    }

    public static Collection<CombatProfile> all() {
        return PROFILES.values();
    }

    public static Optional<CombatProfile> find(final Key key) {
        return Optional.ofNullable(PROFILES.get(key));
    }

    /**
     * Registers a profile loaded from the combat directory, replacing any previous profile with the same key
     *
     * @param profile profile
     * @return true if no profile was previously registered under its key
     */
    public static boolean register(final StoredCombatProfile profile) {
        return PROFILES.put(profile.key(), profile) == null;
    }

    /**
     * Unregisters a profile loaded from the combat directory
     *
     * @param key profile key
     * @return true if a profile was registered under this key
     */
    public static boolean unregister(final Key key) {
        Preconditions.checkArgument(SeleniumKey.is(key), "Only profiles loaded from the combat directory can be unregistered");
        return PROFILES.remove(key) != null;
    }

    /**
     * Resolves the fallback profile from the global configuration and checks that the default
     * profile of every loaded world exists. Must be called once every profile has been registered,
     * and again after any reload.
     *
     * @param server server
     */
    public static void resolveConfigured(final MinecraftServer server) {
        fallbackProfile = CombatProfileLifecycle.resolveConfigured(SeleniumGlobalConfiguration.get().combat.fallbackProfile, "fallback");
        for (final ServerLevel level : server.getAllLevels()) {
            CombatProfileLifecycle.resolveConfigured(level.seleniumConfig().combat.defaultProfile, "default (" + level.dimension().identifier() + ")");
        }
    }

    private static CombatProfile resolveConfigured(final Key key, final String purpose) {
        final CombatProfile profile = PROFILES.get(key);
        if (profile != null) {
            return profile;
        }
        LOGGER.warn("Cannot use '{}' as the {} combat profile, make sure this profile exists", key.asString(), purpose);
        LOGGER.warn("Using '{}' as the {} combat profile instead...", CombatProfileKeys.LEGACY.asString(), purpose);
        return BuiltinCombatProfiles.LEGACY;
    }

    /**
     * Profile entities spawn with in the given world, as set in its world configuration
     *
     * @param level world
     * @return default profile
     */
    public static CombatProfile defaultProfile(final Level level) {
        return PROFILES.getOrDefault(level.seleniumConfig().combat.defaultProfile, BuiltinCombatProfiles.LEGACY);
    }

    /**
     * Profile used when the source of an effect isn't an entity, like arrows fired from a dispenser
     *
     * @return fallback profile
     */
    public static CombatProfile fallbackProfile() {
        return fallbackProfile;
    }

    /**
     * Assigns the default profile of their world to every loaded entity currently using the given profile.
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
            final Key defaultKey = world.getDefaultCombatProfile().key();
            for (final LivingEntity entity : world.getLivingEntities()) {
                if (entity.getCombatProfile().key().equals(key)) {
                    entity.setCombatProfile(defaultKey);
                    count++;
                }
            }
        }
        return count;
    }

}
