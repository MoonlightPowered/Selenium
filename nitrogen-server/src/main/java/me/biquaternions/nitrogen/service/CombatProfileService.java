package me.biquaternions.nitrogen.service;

import me.biquaternions.nitrogen.entity.CombatProfile;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

@NullMarked
public class CombatProfileService {

    private static final ConcurrentMap<String, CombatProfile> PROFILES = new ConcurrentHashMap<>();

    public static CombatProfile getProfileByNameOrElse(final String name, final Supplier<CombatProfile> profileSupplier) {
        CombatProfile profile = PROFILES.get(name);
        if (profile != null) {
            return profile;
        }
        return profileSupplier.get();
    }

    public static Optional<CombatProfile> getProfileByName(final String name) {
        return Optional.ofNullable(PROFILES.get(name));
    }

}
