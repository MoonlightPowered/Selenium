package com.moonlightpowered.selenium.combat;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.function.Consumer;

@NullMarked
public final class SeleniumCombatProfileRegistrar implements CombatProfiles, PaperRegistrar<LifecycleEventOwner> {

    private @Nullable LifecycleEventOwner owner;

    @Override
    public void setCurrentContext(final @Nullable LifecycleEventOwner owner) {
        this.owner = owner;
    }

    @Override
    public CombatProfile.Builder builder(final Key key) {
        return CombatProfileLifecycle.builder(key);
    }

    @Override
    public void register(final CombatProfile profile) {
        CombatProfileLifecycle.registerPlugin(profile);
    }

    @Override
    public void register(final Key key, final Consumer<CombatProfile.Builder> builder) {
        CombatProfileLifecycle.registerPlugin(new RebuildableCombatProfile(key, builder));
    }

}
