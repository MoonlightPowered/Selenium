package com.moonlightpowered.selenite.service;

import com.moonlightpowered.selenite.entity.CombatProfile;
import com.moonlightpowered.selenite.entity.VanillaLegacyCombatProfile;
import com.moonlightpowered.selenite.entity.VanillaModernCombatProfile;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

@NullMarked
public class CombatProfileService {

    private static final ConcurrentMap<Key, Supplier<CombatProfile<?,?>>> PROFILES = new ConcurrentHashMap<>();

    static {
        PROFILES.put(VanillaLegacyCombatProfile.DEFAULT_KEY, VanillaLegacyCombatProfile::new);
        PROFILES.put(VanillaModernCombatProfile.DEFAULT_KEY, VanillaModernCombatProfile::new);
    }

    public static Set<Key> getCombatProfileKeys() {
        return PROFILES.keySet();
    }

    @SuppressWarnings("PatternValidation")
    public static Optional<Supplier<CombatProfile<?,?>>> getProfileGeneratorByKey(final String key) {
        return CombatProfileService.getProfileGeneratorByKey(Key.key(key));
    }

    public static Optional<Supplier<CombatProfile<?,?>>> getProfileGeneratorByKey(final Key key) {
        return Optional.ofNullable(PROFILES.get(key));
    }

    public static boolean registerProfileGenerator(final Key key, final Supplier<CombatProfile<?,?>> generator) {
        return PROFILES.put(key, generator) == null;
    }

    public static boolean unregisterProfileGenerator(final Key key) {
        return PROFILES.remove(key) != null;
    }

}
