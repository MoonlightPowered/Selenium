package com.moonlightpowered.selenium.combat;

import com.google.common.base.Preconditions;
import com.moonlightpowered.selenium.configuration.SeleniumGlobalConfiguration;
import com.moonlightpowered.selenium.key.SeleniumKey;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@NullMarked
public final class CombatProfileLifecycle {
    private CombatProfileLifecycle() {
        throw new IllegalStateException();
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileLifecycle.class);
    private static final ConcurrentMap<Key, CombatProfile> PROFILES = new ConcurrentHashMap<>();

    private static volatile CombatProfile defaultProfile = BuiltinCombatProfiles.LEGACY;
    private static volatile CombatProfile fallbackProfile = BuiltinCombatProfiles.LEGACY;

    static {
        PROFILES.put(BuiltinCombatProfiles.LEGACY.key(), BuiltinCombatProfiles.LEGACY);
        PROFILES.put(BuiltinCombatProfiles.DETAILED.key(), BuiltinCombatProfiles.DETAILED);
        PROFILES.put(BuiltinCombatProfiles.MODERN.key(), BuiltinCombatProfiles.MODERN);
    }

    /**
     * Calls the {@code COMBAT_PROFILES} lifecycle event for bootstrappers, before any configuration is read
     */
    public static void bootstrap() {
        LifecycleEventRunner.INSTANCE.callStaticRegistrarEvent(LifecycleEvents.COMBAT_PROFILES, new SeleniumCombatProfileRegistrar(), BootstrapContext.class);
    }

    /**
     * Calls the {@code COMBAT_PROFILES} lifecycle event for plugins, once all of them are enabled
     */
    public static void callPluginEvent() {
        LifecycleEventRunner.INSTANCE.callStaticRegistrarEvent(LifecycleEvents.COMBAT_PROFILES, new SeleniumCombatProfileRegistrar(), Plugin.class);
    }

    public static CombatProfile.Builder builder(final Key key) {
        CombatProfileLifecycle.checkPluginNamespace(key);
        return new SeleniumCombatProfile.Builder(key);
    }

    public static void registerPlugin(final CombatProfile profile) {
        final Key key = profile.key();
        CombatProfileLifecycle.checkPluginNamespace(key);
        Preconditions.checkArgument(PROFILES.putIfAbsent(key, profile) == null, "A combat profile is already registered under '%s'", key.asString());
    }

    /**
     * Rebuilds a profile registered with a builder and refreshes the entities using it. Any other
     * profile only gets its entities refreshed.
     *
     * @param key profile key
     * @return entities that got refreshed
     */
    public static EntityCount reload(final Key key) {
        final CombatProfile profile = PROFILES.get(key);
        Preconditions.checkArgument(profile != null, "No combat profile is registered under '%s'", key.asString());
        if (profile instanceof final RebuildableCombatProfile rebuildable) {
            rebuildable.rebuild();
        }
        return CombatProfileLifecycle.refreshEntitiesUsing(key);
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
     * Resolves the default and fallback profiles from the global configuration. Must be called once
     * every profile has been registered, and again after any reload.
     */
    public static void resolveConfigured() {
        defaultProfile = CombatProfileLifecycle.resolveConfigured(SeleniumGlobalConfiguration.get().combat.defaultProfile, "default");
        fallbackProfile = CombatProfileLifecycle.resolveConfigured(SeleniumGlobalConfiguration.get().combat.fallbackProfile, "fallback");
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
     * Profile entities spawn with when no profile has been assigned to them yet, as set in the global configuration
     *
     * @return default profile
     */
    public static CombatProfile defaultProfile() {
        return defaultProfile;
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
     * Assigns the default profile to every loaded entity currently using the given profile.
     * Used when a profile stops existing, so entities don't keep a stale copy of it.
     * <p>
     * Might cause a lag spike, I'll might revisit this in the future if it's too noticeable
     *
     * @param key profile key
     * @return entities that got reassigned
     */
    public static EntityCount reassignEntitiesUsing(final Key key) {
        final Key defaultKey = defaultProfile.key();
        final List<LivingEntity> entities = CombatProfileLifecycle.entitiesUsing(key);
        for (final LivingEntity entity : entities) {
            entity.setCombatProfile(defaultKey);
        }
        return EntityCount.of(entities);
    }

    /**
     * Refreshes every loaded entity currently using the given profile, so changes to the profile's
     * values reach them
     *
     * @param key profile key
     * @return entities that got refreshed
     */
    public static EntityCount refreshEntitiesUsing(final Key key) {
        final List<LivingEntity> entities = CombatProfileLifecycle.entitiesUsing(key);
        for (final LivingEntity entity : entities) {
            CombatProfileLifecycle.refresh(entity);
        }
        return EntityCount.of(entities);
    }

    /**
     * Refreshes a single entity, so it picks up the current values of its profile
     *
     * @param entity entity
     */
    public static void refresh(final LivingEntity entity) {
        ((CraftEntity) entity).getHandle().selenium$refreshDetails();
    }

    private static List<LivingEntity> entitiesUsing(final Key key) {
        final List<LivingEntity> entities = new ArrayList<>();
        for (final World world : Bukkit.getWorlds()) {
            for (final LivingEntity entity : world.getLivingEntities()) {
                if (entity.getCombatProfile().key().equals(key)) {
                    entities.add(entity);
                }
            }
        }
        return entities;
    }

    /**
     * Counts the loaded entities using each profile in a single pass
     *
     * @return counts by profile key, profiles no entity uses are absent
     */
    public static Map<Key, EntityCount> countEntities() {
        final Map<Key, EntityCount> counts = new HashMap<>();
        for (final World world : Bukkit.getWorlds()) {
            for (final LivingEntity entity : world.getLivingEntities()) {
                counts.merge(entity.getCombatProfile().key(), EntityCount.of(entity), EntityCount::plus);
            }
        }
        return counts;
    }

    /**
     * Number of living entities, split into players and every other entity
     *
     * @param players players
     * @param others living entities that aren't players
     */
    public record EntityCount(int players, int others) {

        public static final EntityCount NONE = new EntityCount(0, 0);
        private static final EntityCount PLAYER = new EntityCount(1, 0);
        private static final EntityCount OTHER = new EntityCount(0, 1);

        static EntityCount of(final LivingEntity entity) {
            return entity instanceof Player ? EntityCount.PLAYER : EntityCount.OTHER;
        }

        static EntityCount of(final Collection<? extends LivingEntity> entities) {
            final int players = (int) entities.stream().filter(Player.class::isInstance).count();
            return new EntityCount(players, entities.size() - players);
        }

        public int total() {
            return this.players + this.others;
        }

        public EntityCount plus(final EntityCount other) {
            return new EntityCount(this.players + other.players, this.others + other.others);
        }

    }

}
