package com.moonlightpowered.selenium;

import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.PostInject;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import com.moonlightpowered.selenium.entity.CombatProfile;
import com.moonlightpowered.selenium.service.CombatProfileService;
import java.nio.file.Path;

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

        @Key("legacy-hitboxes")
        public boolean legacyHitboxes;

        @Key("push-players")
        public boolean pushPlayers;

    }

    @Section("entities")
    public Entities entities = new Entities();
    public static class Entities {

        @Key("fallback-knockback")
        public String fallbackCombatKeyString = net.kyori.adventure.key.Key.key("legacy").asString();
        public transient CombatProfile<?,?> fallbackCombat;

    }

    @PostInject
    private void validate() {
        CombatProfileService.getProfileGeneratorByKey(this.entities.fallbackCombatKeyString)
            .ifPresent(profileGenerator -> this.entities.fallbackCombat = profileGenerator.get());
    }

}
