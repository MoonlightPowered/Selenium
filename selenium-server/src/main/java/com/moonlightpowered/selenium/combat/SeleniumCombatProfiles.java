package com.moonlightpowered.selenium.combat;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

@NullMarked
public final class SeleniumCombatProfiles implements CombatProfiles, PaperRegistrar<BootstrapContext> {

    private final Map<Key, CombatProfile> profiles = new LinkedHashMap<>();
    private @Nullable BootstrapContext owner;

    @Override
    public void setCurrentContext(final @Nullable BootstrapContext owner) {
        this.owner = owner;
    }

    @Override
    public CombatProfile.Builder builder(final Key key) {
        CombatProfileRegistry.checkPluginNamespace(key);
        return new SeleniumCombatProfile.Builder(key);
    }

    @Override
    public void register(final CombatProfile profile) {
        CombatProfileRegistry.checkPluginNamespace(profile.key());
        this.profiles.put(profile.key(), profile);
    }

    public Map<Key, CombatProfile> profiles() {
        return this.profiles;
    }

}
