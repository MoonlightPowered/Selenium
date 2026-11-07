package com.moonlightpowered.selenium.command;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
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

    public static final Component PREFIX = MINI_MESSAGE.deserialize("<white><gradient:#75FFEC:#A8A8A8:#75FFEC>Selenium</gradient> <color:#A8A8A8>⮞</color> </white>");

    public static Component prefixedInfo(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.prefixed(message, NamedTextColor.WHITE, resolvers);
    }

    public static Component prefixedSuccess(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.prefixed(message, NamedTextColor.GREEN, resolvers);
    }

    public static Component prefixedError(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.prefixed(message, NamedTextColor.RED, resolvers);
    }

    public static Component info(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.unprefixed(message, NamedTextColor.WHITE, resolvers);
    }

    public static Component success(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.unprefixed(message, NamedTextColor.GREEN, resolvers);
    }

    public static Component error(final String message, final TagResolver... resolvers) {
        return SeleniumMessages.unprefixed(message, NamedTextColor.RED, resolvers);
    }

    private static Component prefixed(final String message, final TextColor color, final TagResolver... resolvers) {
        return PREFIX.append(MINI_MESSAGE.deserialize(message, resolvers).color(color));
    }

    private static Component unprefixed(final String message, final TextColor color, final TagResolver... resolvers) {
        return MINI_MESSAGE.deserialize(message, resolvers).color(color);
    }

}
