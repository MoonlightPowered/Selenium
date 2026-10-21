package com.moonlightpowered.selenium.service;

import com.google.common.base.Preconditions;
import com.moonlightpowered.selenium.combat.SeleniumCombatProfiles;
import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.impl.legacy.VanillaLegacyCombatProfile;
import com.moonlightpowered.selenium.combat.impl.modern.VanillaModernCombatProfile;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

@NullMarked
public final class CombatProfileService {
    private CombatProfileService() {
        throw new RuntimeException();
    }

    private static final ConcurrentMap<Key, Supplier<CombatProfile<?,?,?>>> PROFILES = new ConcurrentHashMap<>();

    static {
        PROFILES.put(VanillaLegacyCombatProfile.DEFAULT_KEY, VanillaLegacyCombatProfile::new);
        PROFILES.put(VanillaModernCombatProfile.DEFAULT_KEY, VanillaModernCombatProfile::new);
    }

    public static void bootstrap() {
        final SeleniumCombatProfiles registrar = new SeleniumCombatProfiles();
        LifecycleEventRunner.INSTANCE.callStaticRegistrarEvent(LifecycleEvents.COMBAT_PROFILES,
            registrar,
            BootstrapContext.class
        );
        PROFILES.putAll(registrar.profileGenerators);
    }

    public static boolean combatProfileExistsByKey(final Key key) {
        return PROFILES.containsKey(key);
    }

    public static Set<Key> getCombatProfileKeys() {
        return PROFILES.keySet();
    }

    @SuppressWarnings("PatternValidation")
    public static Optional<Supplier<CombatProfile<?,?,?>>> getProfileGeneratorByKey(final String key) {
        return CombatProfileService.getProfileGeneratorByKey(Key.key(key));
    }

    public static Optional<Supplier<CombatProfile<?,?,?>>> getProfileGeneratorByKey(final Key key) {
        return Optional.ofNullable(PROFILES.get(key));
    }

    public static boolean registerProfileGenerator(final Key key, final Supplier<CombatProfile<?,?,?>> generator) {
        Preconditions.checkArgument(!key.namespace().equalsIgnoreCase("minecraft"), "Cannot register profiles under the Minecraft namespace");
        return PROFILES.put(key, generator) == null;
    }

    public static boolean unregisterProfileGenerator(final Key key) {
        Preconditions.checkArgument(!key.namespace().equalsIgnoreCase("minecraft"), "Cannot unregister profiles under the Minecraft namespace");
        return PROFILES.remove(key) != null;
    }

}
