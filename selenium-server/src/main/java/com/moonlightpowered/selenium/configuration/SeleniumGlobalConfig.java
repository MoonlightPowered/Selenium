package com.moonlightpowered.selenium.configuration;

import com.moonlightpowered.selenium.combat.impl.legacy.VanillaLegacyCombatProfile;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.PostInject;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.service.CombatProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Path;
import java.util.function.Supplier;

@SuppressWarnings({"unused", "FieldMayBeFinal", "FieldCanBeLocal"})
public class SeleniumGlobalConfig extends ConfigurablePojo<SeleniumGlobalConfig> {
    private SeleniumGlobalConfig() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(SeleniumGlobalConfig.class);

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
        private String defaultCombatKeyString = net.kyori.adventure.key.Key.key("legacy").asString();
        public transient net.kyori.adventure.key.Key defaultCombatKey;
        public transient Supplier<CombatProfile<?,?,?>> defaultCombatGenerator;

        @Key("fallback-profile")
        @Comment({
            "Combat profile that will be used when applying effects such as knockback",
            "when the damage source is not an entity",
            "For example: Arrows fired from a dispenser"
        })
        private String fallbackCombatKeyString = net.kyori.adventure.key.Key.key("legacy").asString();
        public transient net.kyori.adventure.key.Key fallbackCombatKey;
        public transient CombatProfile<?,?,?> fallbackCombat;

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

    private transient boolean hasLoadedResources = false;

    @PostInject
    private void convert() {
        if (this.hasLoadedResources) {
            SeleniumGlobalConfig.delayedInit(INSTANCE);
        }
    }

    public static void delayedInit() {
        final SeleniumGlobalConfig instance = INSTANCE;
        instance.hasLoadedResources = true;
        SeleniumGlobalConfig.delayedInit(instance);
    }

    @SuppressWarnings("PatternValidation")
    private static void delayedInit(final SeleniumGlobalConfig config) {
        config.combat.defaultCombatKey = net.kyori.adventure.key.Key.key(config.combat.defaultCombatKeyString);
        CombatProfileService.getProfileGeneratorByKey(config.combat.defaultCombatKey)
            .ifPresentOrElse(profileGenerator -> config.combat.defaultCombatGenerator = profileGenerator, () -> {
                LOGGER.warn("Cannot use key '{}' for default profiles, make sure this profile exists", config.combat.defaultCombatKeyString);
                LOGGER.warn("Using 'minecraft:legacy' for default profiles instead...");
                config.combat.defaultCombatGenerator = VanillaLegacyCombatProfile::new;
            });
        config.combat.fallbackCombatKey = net.kyori.adventure.key.Key.key(config.combat.fallbackCombatKeyString);
        CombatProfileService.getProfileGeneratorByKey(config.combat.fallbackCombatKey)
            .ifPresentOrElse(profileGenerator -> config.combat.fallbackCombat = profileGenerator.get(), () -> {
                LOGGER.warn("Cannot use key '{}' for the fallback profile, make sure this profile exists", config.combat.fallbackCombatKeyString);
                LOGGER.warn("Using 'minecraft:legacy' for the fallback profile instead...");
                config.combat.fallbackCombat = new VanillaLegacyCombatProfile();
            });
    }

}
