package me.biquaternions.nitrogen;

import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.PostInject;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import me.biquaternions.nitrogen.entity.CombatProfile;
import me.biquaternions.nitrogen.service.CombatProfileService;
import java.nio.file.Path;

@SuppressWarnings({"unused", "FieldMayBeFinal", "FieldCanBeLocal"})
public class NitrogenConfig extends ConfigurablePojo<NitrogenConfig> {
    private NitrogenConfig() {
    }

    @SuppressWarnings("NullAway.Init")
    private static NitrogenConfig INSTANCE;
    public static NitrogenConfig getInstance() {
        return INSTANCE;
    }

    private static boolean INITIALIZED = false;
    public static void init() {
        if (INITIALIZED) {
            return;
        }

        INSTANCE = ConfigurationLoader.from(Path.of("nitrogen.yml"))
            .withComments()
            .load(NitrogenConfig::new);
        INITIALIZED = true;
    }
    public static void init(final Path configPath) {
        if (INITIALIZED) {
            return;
        }

        INSTANCE = ConfigurationLoader.from(configPath.resolve("nitrogen-global.yml"))
            .withComments()
            .load(NitrogenConfig::new);
        INITIALIZED = true;
    }

    @Section("info")
    public Info info = new Info();
    public static class Info {

        @Key("version")
        public String version = "1.0";

    }

    @Section("entities")
    public Entities entities = new Entities();
    public static class Entities {

        @Key("fallback-knockback")
        public String fallbackCombatKeyString = net.kyori.adventure.key.Key.key("legacy").asString();
        public transient CombatProfile<?> fallbackCombat;

    }

    @PostInject
    private void validate() {
        CombatProfileService.getProfileGeneratorByKey(this.entities.fallbackCombatKeyString)
            .ifPresent(profileGenerator -> this.entities.fallbackCombat = profileGenerator.get());
    }

}
