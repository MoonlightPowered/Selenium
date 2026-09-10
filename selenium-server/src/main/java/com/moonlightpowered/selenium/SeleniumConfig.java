package com.moonlightpowered.selenium;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.PostInject;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import com.moonlightpowered.selenium.entity.CombatProfile;
import com.moonlightpowered.selenium.service.CombatProfileService;
import java.nio.file.Path;
import java.util.function.Supplier;

@SuppressWarnings({"unused", "FieldMayBeFinal", "FieldCanBeLocal"})
public class SeleniumConfig extends ConfigurablePojo<SeleniumConfig> {
    private SeleniumConfig() {
    }

    @SuppressWarnings("NullAway.Init")
    private static SeleniumConfig INSTANCE;
    public static SeleniumConfig getInstance() {
        return INSTANCE;
    }

    private static boolean INITIALIZED = false;
    public static void init(final Path configPath) {
        if (INITIALIZED) {
            return;
        }

        INSTANCE = ConfigurationLoader.from(configPath.resolve("selenium-global.yml"))
            .withComments()
            .load(SeleniumConfig::new);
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
        private String defaultCombatKeyString = net.kyori.adventure.key.Key.key("legacy").asString();
        public transient Supplier<CombatProfile<?,?>> defaultCombatGenerator;

        @Key("fallback-profile")
        @Comment({
            "Combat profile that will be used when applying effects such as knockback",
            "when the damage source is not an entity",
            "For example: Arrows fired from a dispenser"
        })
        private String fallbackCombatKeyString = net.kyori.adventure.key.Key.key("legacy").asString();
        public transient CombatProfile<?,?> fallbackCombat;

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

    @PostInject
    private void validate() {
        CombatProfileService.getProfileGeneratorByKey(this.combat.defaultCombatKeyString)
            .ifPresent(profileGenerator -> this.combat.defaultCombatGenerator = profileGenerator);
        CombatProfileService.getProfileGeneratorByKey(this.combat.fallbackCombatKeyString)
            .ifPresent(profileGenerator -> this.combat.fallbackCombat = profileGenerator.get());
    }

}
