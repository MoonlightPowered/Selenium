package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.configured.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.configuration.profile.section.DetailsSection;
import com.moonlightpowered.selenium.configuration.profile.section.GeneralSection;
import com.moonlightpowered.selenium.configuration.profile.section.InfoSection;
import com.moonlightpowered.selenium.configuration.profile.section.PearlSection;
import com.moonlightpowered.selenium.configuration.profile.section.ProjectileSection;
import de.bsommerfeld.jshepherd.annotation.PostInject;
import de.bsommerfeld.jshepherd.annotation.Section;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import de.bsommerfeld.jshepherd.core.ConfigurationLoader;
import me.biquaternions.jshepherd.annotation.Order;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Path;
import java.util.function.Supplier;

@NullMarked
public abstract class CombatProfileConfig<SELF extends CombatProfileConfig<SELF>> extends ConfigurablePojo<SELF> {

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileConfig.class);

    @Order(1)
    @Section("info")
    public InfoSection info = new InfoSection();

    @Order(2)
    @Section("details")
    public DetailsSection details;

    @Order(3)
    @Section("general")
    public GeneralSection general = new GeneralSection();

    @Order(21) // Just to be sure
    @Section("projectiles")
    public ProjectileSection projectiles = new ProjectileSection();

    @Order(22)
    @Section("pearls")
    public PearlSection pearls = new PearlSection();

    protected CombatProfileConfig(final String displayName) {
        this.details = new DetailsSection(displayName);
    }

    public abstract CombatType getType();

    /**
     * Creates a profile that reads its values from this configuration, so it stays up to date after reloads
     *
     * @param key profile key
     * @return profile
     */
    public abstract ConfiguredCombatProfile<?> createProfile(Key key);

    /**
     * Computes values derived from the raw settings, like parsed display names or resolved block keys.
     * Called automatically after every load and reload.
     */
    @PostInject
    public final void resolve() {
        if (!InfoSection.CURRENT_VERSION.equals(this.info.version)) {
            LOGGER.warn("Combat profile '{}' uses format version '{}', but the current version is '{}'", this.details.displayName, this.info.version, InfoSection.CURRENT_VERSION);
        }
        this.details.resolve();
        this.projectiles.resolve();
        this.pearls.resolve();
    }

    /**
     * Loads a configuration file, creating it from the defaults if it doesn't exist, and writes back any missing entries
     *
     * @param file configuration file
     * @param defaults default configuration
     * @return loaded configuration
     * @param <C> configuration type
     */
    public static <C extends CombatProfileConfig<C>> C load(final Path file, final Supplier<C> defaults) {
        final C config = ConfigurationLoader.from(file)
            .withComments()
            .load(defaults);
        config.save();
        return config;
    }

}
