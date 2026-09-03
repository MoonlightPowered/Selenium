package com.moonlightpowered.selenite;

import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.PostInject;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import com.moonlightpowered.selenite.entity.CombatProfile;
import com.moonlightpowered.selenite.service.CombatProfileService;
import java.nio.file.Path;

@SuppressWarnings({"unused", "FieldMayBeFinal", "FieldCanBeLocal"})
public class SeleniteConfig extends ConfigurablePojo<SeleniteConfig> {
    private SeleniteConfig() {
    }

    @SuppressWarnings("NullAway.Init")
    private static SeleniteConfig INSTANCE;
    public static SeleniteConfig getInstance() {
        return INSTANCE;
    }

    private static boolean INITIALIZED = false;
    public static void init(final Path configPath) {
        if (INITIALIZED) {
            return;
        }

        INSTANCE = ConfigurationLoader.from(configPath.resolve("selenite-global.yml"))
            .withComments()
            .load(SeleniteConfig::new);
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
        public transient CombatProfile<?> fallbackCombat;


        // TODO: Probably create a projectile profile and set an owner like enderpearls do
        @Key("thrown-potions")
        public ThrownPotion thrownPotion = new ThrownPotion();
        public static class ThrownPotion {

            @Key("speed")
            public double speed;

            @Key("gravity")
            public double gravity;

            @Key("air-drag")
            public double airDrag;

            @Key("vertical-offset")
            public double verticalOffset;

            @Key("horizontal-offset")
            public double horizontalOffset;

        }

    }

    @PostInject
    private void validate() {
        CombatProfileService.getProfileGeneratorByKey(this.entities.fallbackCombatKeyString)
            .ifPresent(profileGenerator -> this.entities.fallbackCombat = profileGenerator.get());
    }

}
