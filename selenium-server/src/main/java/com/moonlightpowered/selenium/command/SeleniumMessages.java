package com.moonlightpowered.selenium.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class SeleniumMessages {
    private SeleniumMessages() {
        throw new IllegalStateException();
    }

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    public static final TextColor PRIMARY = TextColor.color(0x75FFEC);
    public static final TextColor SECONDARY = TextColor.color(0xA8A8A8);
    public static final TextColor INFO = TextColor.color(0xFFFFFF);
    public static final TextColor SUCCESS = TextColor.color(0x7CFC9A);
    public static final TextColor ERROR = TextColor.color(0xFF6B6B);
    public static final TextColor FROZEN = TextColor.color(0x8A8F98);
    public static final TextColor DEFAULT_VALUE = TextColor.color(0x5C6370);
    public static final TextColor CHANGED = TextColor.color(0xFFD479);
    public static final TextColor WHITE = TextColor.color(0xFFFFFF);

    public static final TextColor SECTION_DETAILS = TextColor.color(0xF05AF0); // light purple
    public static final TextColor SECTION_GENERAL = TextColor.color(0xFFA500); // gold
    public static final TextColor SECTION_KNOCKBACK = TextColor.color(0xFF5A5A); // red
    public static final TextColor SECTION_IMPACT = TextColor.color(0xFFF050); // yellow
    public static final TextColor SECTION_PROJECTILES = TextColor.color(0x50F060); // green
    public static final TextColor SECTION_PEARLS = TextColor.color(0x50E6F0); // aqua
    public static final TextColor SECTION_EXHAUSTION = TextColor.color(0x5A5AFF); // blue

    public static final Component PREFIX = MINI_MESSAGE.deserialize("<white><gradient:#75FFEC:#A8A8A8:#75FFEC>Selenium</gradient> <color:#A8A8A8>" + SeleniumGlyphs.ARROW + "</color> </white>");

    public static Component prefix(final Component message) {
        return PREFIX.append(message);
    }

    public static Component prefixedInfo(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.prefixed(message, SeleniumMessages.INFO, resolvers);
    }

    public static Component prefixedSuccess(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.prefixed(message, SeleniumMessages.SUCCESS, resolvers);
    }

    public static Component prefixedError(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.prefixed(message, SeleniumMessages.ERROR, resolvers);
    }

    public static Component info(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.unprefixed(message, SeleniumMessages.INFO, resolvers);
    }

    public static Component success(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.unprefixed(message, SeleniumMessages.SUCCESS, resolvers);
    }

    public static Component error(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.unprefixed(message, SeleniumMessages.ERROR, resolvers);
    }

    private static Component prefixed(final String message, final TextColor color, final TagResolver... resolvers) {
        return PREFIX.append(MINI_MESSAGE.deserialize(message, resolvers).color(color));
    }

    private static Component unprefixed(final String message, final TextColor color, final TagResolver... resolvers) {
        return MINI_MESSAGE.deserialize(message, resolvers).color(color);
    }

}
