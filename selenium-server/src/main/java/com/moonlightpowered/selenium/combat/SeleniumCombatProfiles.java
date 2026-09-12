package com.moonlightpowered.selenium.combat;

import com.google.common.base.Preconditions;
import com.moonlightpowered.selenium.entity.CombatProfile;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@NullMarked
public class SeleniumCombatProfiles implements PaperRegistrar<BootstrapContext>, CombatProfiles {

    public final Map<Key, Supplier<CombatProfile<?,?,?>>> profileGenerators = new HashMap<>();
    private @Nullable BootstrapContext owner;

    @Override
    public void setCurrentContext(final @Nullable BootstrapContext owner) {
        this.owner = owner;
    }

    @Override
    public void registerCombatProfileGenerator(final Key key, final Supplier<CombatProfile<?,?,?>> generator) {
        Preconditions.checkArgument(!key.namespace().equalsIgnoreCase("minecraft"), "Cannot register profiles under the Minecraft namespace");
        Preconditions.checkArgument(!key.namespace().equalsIgnoreCase("selenium"), "Cannot register profiles under the Selenium namespace");
        this.profileGenerators.put(key, generator);
    }

}
