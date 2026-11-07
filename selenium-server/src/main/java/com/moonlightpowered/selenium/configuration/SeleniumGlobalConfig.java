package com.moonlightpowered.selenium.configuration;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import java.nio.file.Path;

@SuppressWarnings({"unused", "FieldMayBeFinal", "FieldCanBeLocal"})
public class SeleniumGlobalConfig extends ConfigurablePojo<SeleniumGlobalConfig> {
    private SeleniumGlobalConfig() {
    }

    @SuppressWarnings("NullAway.Init")
    private static SeleniumGlobalConfig INSTANCE;
    public static SeleniumGlobalConfig getInstance() {
        return INSTANCE;
    }

    private static boolean INITIALIZED = false;
    public static void init(final Path configPath) {
        if (INITIALIZED) {
            return;
        }

        INSTANCE = ConfigurationLoader.from(configPath.resolve("selenium-global.yml"))
            .withComments()
            .load(SeleniumGlobalConfig::new);
        INSTANCE.save();
        INITIALIZED = true;
    }

    @Section("info")
    public Info info = new Info();
    public static class Info {

        @Key("version")
        public String version = "1.0";

    }

    @Section("client")
    public Client client = new Client();
    public static class Client {

        @Key("enabled")
        @Comment("Enables the use of the Selenium client mod in this server")
        public boolean enabled = true;

        @Key("skip-miss-hit-penalty")
        @Comment("Restores 1.7 hit registration by skipping the hit penalty when missing a hit")
        public boolean skipMissHitPenalty = false;

    }

    @Section("combat")
    public Combat combat = new Combat();
    public static class Combat {

        @Key("default-profile")
        @Comment({
            "Combat profile that all entities will spawn with when no profile has yet been assigned to them",
            "This does not apply to already existing entities"
        })
        public String defaultProfile = "minecraft:legacy";

        @Key("fallback-profile")
        @Comment({
            "Combat profile that will be used when applying effects such as knockback",
            "when the damage source is not an entity",
            "For example: Arrows fired from a dispenser"
        })
        public String fallbackProfile = "minecraft:legacy";

    }

    @Section("entities")
    public Entities entities = new Entities();
    public static class Entities {

        @Key("can-items-float-in-water")
        @Comment("Should items float in water (introduced in 1.13)")
        public boolean canItemsFloatInWater = true;

        @Key("can-items-float-in-lava")
        @Comment("Should items float in lava (introduced in 1.16)")
        public boolean canItemsFloatInLava = true;

    }

}
