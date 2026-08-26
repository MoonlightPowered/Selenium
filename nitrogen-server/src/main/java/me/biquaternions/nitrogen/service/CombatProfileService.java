package me.biquaternions.nitrogen.service;

import me.biquaternions.nitrogen.entity.CombatProfile;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

@NullMarked
public class CombatProfileService {

    private static final ConcurrentMap<Key, CombatProfile<?>> PROFILES = new ConcurrentHashMap<>();

    @SuppressWarnings("PatternValidation")
    public static Optional<CombatProfile<?>> getProfileByKey(final String key) {
        return CombatProfileService.getProfileByKey(Key.key(key));
    }

    public static Optional<CombatProfile<?>> getProfileByKey(final Key key) {
        return Optional.ofNullable(PROFILES.get(key));
    }

}
