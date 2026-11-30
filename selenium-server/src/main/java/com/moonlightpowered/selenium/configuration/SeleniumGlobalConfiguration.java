package com.moonlightpowered.selenium.configuration;

import com.mojang.logging.LogUtils;
import com.moonlightpowered.selenium.combat.CombatProfileKeys;
import io.papermc.paper.configuration.Configuration;
import io.papermc.paper.configuration.ConfigurationPart;
import io.papermc.paper.configuration.type.number.IntOr;
import net.kyori.adventure.key.Key;
import org.slf4j.Logger;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.PostProcess;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@SuppressWarnings({"CanBeFinal", "FieldCanBeLocal", "FieldMayBeFinal", "NotNullFieldNotInitialized", "InnerClassMayBeStatic"})
public class SeleniumGlobalConfiguration extends ConfigurationPart {

    private static final Logger LOGGER = LogUtils.getLogger();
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
            Combat profile that entities spawn with when no profile has been assigned to them yet
            This does not apply to already existing entities""")
        public Key defaultProfile = CombatProfileKeys.LEGACY;

        @Comment("""
            Combat profile used when applying effects such as knockback when the damage source is not an entity
            For example: Arrows fired from a dispenser""")
        public Key fallbackProfile = CombatProfileKeys.LEGACY;

    }

    public Ticking ticking;

    public class Ticking extends ConfigurationPart {

        @Comment("""
            Modern Minecraft ticks players independently from their connection, 1.8 does it when the
            server receives a move packet. Might cause players to not tick under high ping.
            """)
        public IntOr.Disabled maxServerTicksWithoutClientTicks = IntOr.Disabled.DISABLED;

        @PostProcess
        private void postProcess() {
            if (this.maxServerTicksWithoutClientTicks.test(ticks -> ticks < 1)) {
                LOGGER.error("The config option 'ticking.max-server-ticks-without-client-ticks' is {}, but it must be at least 1. Disabling max ticks...", this.maxServerTicksWithoutClientTicks.intValue());
                this.maxServerTicksWithoutClientTicks = IntOr.Disabled.DISABLED;
            }
        }

    }

}
