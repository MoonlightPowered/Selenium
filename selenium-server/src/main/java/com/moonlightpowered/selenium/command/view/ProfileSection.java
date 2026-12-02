package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.command.SeleniumMessages;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.NullMarked;
import java.util.Locale;
import java.util.Optional;

@NullMarked
public enum ProfileSection {
    DETAILS("details", "Details", SeleniumMessages.SECTION_DETAILS),
    GENERAL("general", "General", SeleniumMessages.SECTION_GENERAL),
    KNOCKBACK("knockback", "Knockback", SeleniumMessages.SECTION_KNOCKBACK),
    IMPACT("impact", "Impact", SeleniumMessages.SECTION_IMPACT),
    PROJECTILES("projectiles", "Projectiles", SeleniumMessages.SECTION_PROJECTILES),
    PEARLS("pearls", "Pearls", SeleniumMessages.SECTION_PEARLS),
    EXHAUSTION("exhaustion", "Exhaustion", SeleniumMessages.SECTION_EXHAUSTION);

    private final String key;
    private final String label;
    private final TextColor color;

    ProfileSection(final String key, final String label, final TextColor color) {
        this.key = key;
        this.label = label;
        this.color = color;
    }

    /**
     * YAML key of the section
     *
     * @return key
     */
    public String key() {
        return this.key;
    }

    public String label() {
        return this.label;
    }

    public TextColor color() {
        return this.color;
    }

    public static Optional<ProfileSection> byKey(final String key) {
        for (final ProfileSection section : ProfileSection.values()) {
            if (section.key.equals(key)) {
                return Optional.of(section);
            }
        }
        return Optional.empty();
    }

    /**
     * Color of the top level section holding a path, sections unknown here use {@link SeleniumMessages#PRIMARY}
     *
     * @param path path, like {@code general.movement}
     * @return color
     */
    public static TextColor colorOf(final String path) {
        final int dot = path.indexOf('.');
        return ProfileSection.byKey(dot < 0 ? path : path.substring(0, dot))
            .map(ProfileSection::color)
            .orElse(SeleniumMessages.PRIMARY);
    }

    /**
     * Button label of a top level section
     *
     * @param key YAML key
     * @return label, the capitalized key for sections unknown here
     */
    public static String labelOf(final String key) {
        return ProfileSection.byKey(key)
            .map(ProfileSection::label)
            .orElseGet(() -> ProfileSection.capitalize(key));
    }

    static String capitalize(final String name) {
        return name.isEmpty() ? name : name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }

}
