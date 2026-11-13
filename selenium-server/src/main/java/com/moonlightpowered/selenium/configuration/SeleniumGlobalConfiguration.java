package com.moonlightpowered.selenium.configuration;

import com.moonlightpowered.selenium.combat.CombatProfileKeys;
import io.papermc.paper.configuration.Configuration;
import io.papermc.paper.configuration.ConfigurationPart;
import net.kyori.adventure.key.Key;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@SuppressWarnings({"CanBeFinal", "FieldCanBeLocal", "FieldMayBeFinal", "NotNullFieldNotInitialized", "InnerClassMayBeStatic"})
public class SeleniumGlobalConfiguration extends ConfigurationPart {

    static final int CURRENT_VERSION = 1;
    private static SeleniumGlobalConfiguration instance;
    public static SeleniumGlobalConfiguration get() {
        return instance;
    }

    static void set(final SeleniumGlobalConfiguration instance) {
        SeleniumGlobalConfiguration.instance = instance;
    }

    @Setting(Configuration.VERSION_FIELD)
    public int version = CURRENT_VERSION;

    public Client client;

    public class Client extends ConfigurationPart {

        @Comment("Enables the use of the Selenium client mod in this server")
        public boolean enabled = true;

        @Comment("Restores 1.7 hit registration by skipping the hit penalty when missing a hit")
        public boolean skipMissHitPenalty = false;

    }

    public Combat combat;

    public class Combat extends ConfigurationPart {

        @Comment("""
            Combat profile used when applying effects such as knockback when the damage source is not an entity
            For example: Arrows fired from a dispenser""")
        public Key fallbackProfile = CombatProfileKeys.LEGACY;

    }

}
