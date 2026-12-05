package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.command.SeleniumMessages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.jspecify.annotations.NullMarked;
import java.util.Locale;
import java.util.Optional;

@NullMarked
public enum ProfileSection {
    DETAILS("details", MiniMessage.miniMessage().deserialize("<gradient:#F05AF0:#F8ADF8:#F05AF0>Details</gradient>"), SeleniumMessages.SECTION_DETAILS),
    GENERAL("general", MiniMessage.miniMessage().deserialize("<gradient:#FFA500:#FFD280:#FFA500>General</gradient>"), SeleniumMessages.SECTION_GENERAL),
    KNOCKBACK("knockback", MiniMessage.miniMessage().deserialize("<gradient:#FF5A5A:#FFADAD:#FF5A5A>Knockback</gradient>"), SeleniumMessages.SECTION_KNOCKBACK),
    IMPACT("impact", MiniMessage.miniMessage().deserialize("<gradient:#FFF050:#FFF8A8:#FFF050>Impact</gradient>"), SeleniumMessages.SECTION_IMPACT),
    PROJECTILES("projectiles", MiniMessage.miniMessage().deserialize("<gradient:#50F060:#A8F8B0:#50F060>Projectiles</gradient>"), SeleniumMessages.SECTION_PROJECTILES),
    PEARLS("pearls", MiniMessage.miniMessage().deserialize("<gradient:#50E6F0:#A8F3F8:#50E6F0>Pearls</gradient>"), SeleniumMessages.SECTION_PEARLS),
    EXHAUSTION("exhaustion", MiniMessage.miniMessage().deserialize("<gradient:#5A5AFF:#ADADFF:#5A5AFF>Exhaustion</gradient>"), SeleniumMessages.SECTION_EXHAUSTION);

    private final String key;
    private final Component label;
    private final TextColor color;

    ProfileSection(final String key, final Component label, final TextColor color) {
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

    /**
     * Button label of the section, a gradient of its color
     *
     * @return label
     */
    public Component label() {
        return this.label;
    }

    /**
     * Plain color of the section, used by its sub-sections and the title trail
     *
     * @return color
     */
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
     * @return label, the capitalized key in {@link SeleniumMessages#PRIMARY} for sections unknown here
     */
    public static Component labelOf(final String key) {
        return ProfileSection.byKey(key)
            .map(ProfileSection::label)
            .orElseGet(() -> Component.text(ProfileSection.capitalize(key), SeleniumMessages.PRIMARY));
    }

    static String capitalize(final String name) {
        return name.isEmpty() ? name : name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }

}
