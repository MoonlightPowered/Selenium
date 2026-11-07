package com.moonlightpowered.selenium.combat.builtin;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfig;
import com.moonlightpowered.selenium.configuration.profile.LegacyCombatProfileConfig;
import com.moonlightpowered.selenium.configuration.profile.ModernCombatProfileConfig;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import java.util.List;

@NullMarked
public final class BuiltinCombatProfiles {
    private BuiltinCombatProfiles() {
        throw new IllegalStateException();
    }

    public static final Key LEGACY_KEY = Key.key(Key.MINECRAFT_NAMESPACE, "legacy");
    public static final Key MODERN_KEY = Key.key(Key.MINECRAFT_NAMESPACE, "modern");

    private static final CombatProfile<?,?,?> LEGACY = BuiltinCombatProfiles.create(new LegacyCombatProfileConfig()).createProfile(LEGACY_KEY);
    private static final CombatProfile<?,?,?> MODERN = BuiltinCombatProfiles.create(new ModernCombatProfileConfig()).createProfile(MODERN_KEY);

    private static <C extends CombatProfileConfig<C>> C create(final C config) {
        config.pearls.assistedBlocks = List.of();
        config.resolve();
        return config;
    }

    public static CombatProfile<?,?,?> legacy() {
        return LEGACY;
    }

    public static CombatProfile<?,?,?> modern() {
        return MODERN;
    }

}
