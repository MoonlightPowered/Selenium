package com.moonlightpowered.selenium.testplugin;

import com.moonlightpowered.selenium.combat.CombatProfileKeys;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.testplugin.combat.TestKnockbackFormula;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class TestPluginBootstrap implements PluginBootstrap {

    @Override
    public void bootstrap(final BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMBAT_PROFILES, event -> event.registrar()
            .register(Key.key("testplugin", "test"), builder -> builder
                .copyOf(CombatProfileKeys.LEGACY)
                .displayName(Component.text("Test Profile", NamedTextColor.AQUA))
                .knockback(new TestKnockbackFormula(), knockback -> knockback
                    .attributes(KnockbackAttributes.of(0.4, 0.4, 0.4000000059604645, 2.0, 2.0, 0.5, 0.1)))));
    }

}
