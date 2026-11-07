package com.moonlightpowered.selenium.combat;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@NullMarked
public class PluginProfileRegistrar implements PaperRegistrar<BootstrapContext>, CombatProfiles {

    private final Map<Key, Supplier<CombatProfile<?,?,?>>> factories = new HashMap<>();
    private @Nullable BootstrapContext owner;

    @Override
    public void setCurrentContext(final @Nullable BootstrapContext owner) {
        this.owner = owner;
    }

    @Override
    public void registerCombatProfileGenerator(final Key key, final Supplier<CombatProfile<?,?,?>> generator) {
        CombatProfileRegistry.checkPluginNamespace(key);
        this.factories.put(key, generator);
    }

    public Map<Key, Supplier<CombatProfile<?,?,?>>> getFactories() {
        return this.factories;
    }

}
