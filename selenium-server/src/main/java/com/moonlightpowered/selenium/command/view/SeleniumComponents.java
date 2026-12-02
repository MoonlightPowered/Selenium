package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.command.SeleniumMessages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import java.util.ArrayList;
import java.util.List;

@NullMarked
public final class SeleniumComponents {
    private SeleniumComponents() {
        throw new IllegalStateException();
    }

    /**
     * Longest command a 1.8 client can send
     */
    public static final int MAX_COMMAND_LENGTH = 100;
    /**
     * Width lines are kept within, a bit under what the 1.8 chat box fits
     */
    public static final int LINE_WIDTH = 50;
    /**
     * Entries listed in a hover before the rest are summarized
     */
    public static final int HOVER_LIMIT = 15;
    /**
     * Lines an editor page is padded to, what the open chat box shows by default
     */
    public static final int PAGE_HEIGHT = 20;
    /**
     * Lines an editor page takes at least, short pages are padded between their content and their buttons
     */
    public static final int MIN_PAGE_HEIGHT = 9;

    /**
     * How far gradients lighten a color toward white, low enough that 1.8 clients map every
     * character to the same legacy color
     */
    private static final float GRADIENT_LIGHTEN = 0.12F;

    private static final String INDENT = " ";
    // Entries of a list sit two spaces deeper than the rows holding them, one space is barely visible
    private static final String LIST_INDENT = SeleniumComponents.INDENT.repeat(3);
    private static final Component TOO_LONG = Component.text("Too long to run from chat, use the console or edit the file", SeleniumMessages.SECONDARY);
    private static final Component LEGACY_TOO_LONG = Component.text("Too long for 1.8 clients, use the console or the file", SeleniumMessages.SECONDARY);

    /**
     * Indents a line that follows the first one of a reply
     *
     * @param content line content
     * @return indented line
     */
    public static Component line(final Component content) {
        return Component.text().content(SeleniumComponents.INDENT).append(content).build();
    }

    /**
     * Indents an entry of a list shown under a row, one level deeper than {@link #line(Component)}
     *
     * @param content entry content
     * @return indented entry
     */
    public static Component listLine(final Component content) {
        return Component.text().content(SeleniumComponents.LIST_INDENT).append(content).build();
    }

    /**
     * Width taken by the indent of {@link #listLine(Component)}, for entries that must fit {@link #LINE_WIDTH}
     *
     * @return width
     */
    public static int listIndentWidth() {
        return SeleniumComponents.LIST_INDENT.length();
    }

    /**
     * Lays out an editor page of at least {@link #MIN_PAGE_HEIGHT} lines, short pages get blank
     * lines between the content and the buttons so the content stays at the top and the buttons
     * at the bottom
     *
     * @param content title and values
     * @param buttons rows of buttons at the bottom
     * @return page
     */
    public static List<Component> page(final List<? extends Component> content, final List<? extends Component> buttons) {
        final List<Component> page = new ArrayList<>(content);
        for (int i = content.size() + buttons.size(); i < SeleniumComponents.MIN_PAGE_HEIGHT; i++) {
            page.add(Component.empty());
        }
        page.addAll(buttons);
        return page;
    }

    private static Component lines(final List<? extends Component> lines) {
        return Component.join(JoinConfiguration.newlines(), lines);
    }

    public static HoverEvent<Component> hover(final String text) {
        return HoverEvent.showText(Component.text(text, SeleniumMessages.SECONDARY));
    }

    public static HoverEvent<Component> hover(final List<? extends Component> lines) {
        return HoverEvent.showText(SeleniumComponents.lines(lines));
    }

    public static boolean fits(final String command) {
        return command.length() <= SeleniumComponents.MAX_COMMAND_LENGTH;
    }

    /**
     * Makes a component run a command that only views something when clicked. Commands over
     * {@link #MAX_COMMAND_LENGTH} keep the click for modern clients, the hover tells 1.8 clients
     * they can't send it.
     *
     * @param content component
     * @param command command, with the leading slash
     * @param hover hover
     * @return clickable component
     */
    public static Component run(final Component content, final String command, final String hover) {
        return SeleniumComponents.run(content, command, List.of(Component.text(hover, SeleniumMessages.SECONDARY)));
    }

    public static Component run(final Component content, final String command, final List<? extends Component> hover) {
        return content.clickEvent(ClickEvent.runCommand(command)).hoverEvent(SeleniumComponents.hover(SeleniumComponents.withLegacyNote(hover, command)));
    }

    /**
     * Makes a component run a command that changes something when clicked. 1.8 clients cut what
     * they send at {@link #MAX_COMMAND_LENGTH}, which could change another path, entry or profile
     * than the one meant, so commands over it get no click and a hover explaining so instead.
     *
     * @param content component
     * @param command command, with the leading slash
     * @param hover hover shown when the command fits
     * @return clickable component
     */
    public static Component runEdit(final Component content, final String command, final String hover) {
        return SeleniumComponents.runEdit(content, command, List.of(Component.text(hover, SeleniumMessages.SECONDARY)));
    }

    public static Component runEdit(final Component content, final String command, final List<? extends Component> hover) {
        if (!SeleniumComponents.fits(command)) {
            return content.hoverEvent(HoverEvent.showText(SeleniumComponents.TOO_LONG));
        }
        return content.clickEvent(ClickEvent.runCommand(command)).hoverEvent(SeleniumComponents.hover(hover));
    }

    /**
     * Button running a command that only views something, see {@link #run(Component, String, String)}
     *
     * @param label label
     * @param command command, with the leading slash
     * @param hover hover
     * @return button
     */
    public static Component button(final ButtonLabel label, final String command, final String hover) {
        return SeleniumComponents.run(SeleniumComponents.bracketed(label, SeleniumMessages.PRIMARY), command, hover);
    }

    /**
     * Button running a command that changes something, see {@link #runEdit(Component, String, String)}
     *
     * @param label label
     * @param command command, with the leading slash
     * @param hover hover
     * @return button
     */
    public static Component editButton(final ButtonLabel label, final String command, final String hover) {
        return SeleniumComponents.runEdit(SeleniumComponents.bracketed(label, SeleniumMessages.PRIMARY), command, hover);
    }

    /**
     * Button putting a command into the chat box, so the player can finish it with tab completion.
     * The player sees what lands in the chat box, so long commands keep the click.
     *
     * @param label label
     * @param command command, with the leading slash
     * @param hover hover
     * @return button
     */
    public static Component suggestButton(final ButtonLabel label, final String command, final String hover) {
        return SeleniumComponents.bracketed(label, SeleniumMessages.PRIMARY)
            .clickEvent(ClickEvent.suggestCommand(command))
            .hoverEvent(SeleniumComponents.hover(SeleniumComponents.withLegacyNote(List.of(Component.text(hover, SeleniumMessages.SECONDARY)), command)));
    }

    private static List<? extends Component> withLegacyNote(final List<? extends Component> hover, final String command) {
        if (SeleniumComponents.fits(command)) {
            return hover;
        }
        final List<Component> lines = new ArrayList<>(hover);
        lines.add(SeleniumComponents.LEGACY_TOO_LONG);
        return lines;
    }

    /**
     * Button of a profile section, the label is a gradient of the section's color and the brackets use the color itself
     *
     * @param label label, without brackets
     * @param color color of the top level section
     * @param command command, with the leading slash
     * @param hover hover
     * @return button
     */
    public static Component sectionButton(final String label, final TextColor color, final String command, final String hover) {
        final Component button = Component.text()
            .append(Component.text("[", color))
            .append(SeleniumComponents.gradient(label, color))
            .append(Component.text("]", color))
            .build();
        return SeleniumComponents.run(button, command, hover);
    }

    public static TextComponent bracketed(final ButtonLabel label, final TextColor color) {
        return Component.text("[" + label.text() + "]", color);
    }

    /**
     * Text going from a color to a lighter tone of it in the middle and back
     *
     * @param text text
     * @param color base color
     * @return gradient
     */
    public static Component gradient(final String text, final TextColor color) {
        final TextColor light = TextColor.lerp(SeleniumComponents.GRADIENT_LIGHTEN, color, SeleniumMessages.WHITE);
        final int length = text.length();
        final TextComponent.Builder gradient = Component.text();
        for (int i = 0; i < length; i++) {
            final float position = length == 1 ? 0.0F : (float) i / (length - 1);
            // 0 at both ends, 1 in the middle
            final float weight = 1.0F - Math.abs(2.0F * position - 1.0F);
            gradient.append(Component.text(text.charAt(i), TextColor.lerp(weight, color, light)));
        }
        return gradient.build();
    }

    /**
     * Lays out components separated by spaces into indented lines within {@link #LINE_WIDTH}
     *
     * @param items components
     * @return lines, empty if there are no components
     */
    public static List<Component> wrap(final List<? extends Component> items) {
        final List<Component> lines = new ArrayList<>();
        TextComponent.Builder current = Component.text();
        int width = 0;
        for (final Component item : items) {
            final int itemWidth = SeleniumComponents.width(item);
            if (width > 0 && width + 1 + itemWidth > SeleniumComponents.LINE_WIDTH) {
                lines.add(SeleniumComponents.line(current.build()));
                current = Component.text();
                width = 0;
            }
            if (width > 0) {
                current.append(Component.space());
                width++;
            }
            current.append(item);
            width += itemWidth;
        }
        if (width > 0) {
            lines.add(SeleniumComponents.line(current.build()));
        }
        return lines;
    }

    /**
     * Joins components with commas while they fit, the rest summarized with {@link #more(List, TextColor)}
     *
     * @param items components, at least the first one is always shown
     * @param available characters available
     * @return joined components
     */
    public static Component joinFitting(final List<? extends Component> items, final int available) {
        final TextComponent.Builder joined = Component.text();
        int width = 0;
        int shown = 0;
        for (final Component item : items) {
            final int itemWidth = SeleniumComponents.width(item) + (shown > 0 ? 2 : 0);
            final int left = items.size() - shown - 1;
            final int reserved = left > 0 ? 2 + 1 + String.valueOf(left).length() : 0;
            if (shown > 0 && width + itemWidth + reserved > available) {
                break;
            }
            if (shown > 0) {
                joined.append(Component.text(", ", SeleniumMessages.SECONDARY));
            }
            joined.append(item);
            width += itemWidth;
            shown++;
        }
        if (shown < items.size()) {
            joined.append(Component.text(", ", SeleniumMessages.SECONDARY)).append(SeleniumComponents.more(items.subList(shown, items.size()), SeleniumMessages.PRIMARY));
        }
        return joined.build();
    }

    public static int width(final Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component).length();
    }

    /**
     * Hover lines listing entries, the ones past {@link #HOVER_LIMIT} summarized as {@code +N more}
     *
     * @param entries entries
     * @return lines
     */
    public static List<Component> capped(final List<? extends Component> entries) {
        final List<Component> lines = new ArrayList<>(entries.subList(0, Math.min(entries.size(), SeleniumComponents.HOVER_LIMIT)));
        if (entries.size() > SeleniumComponents.HOVER_LIMIT) {
            lines.add(Component.text("+" + (entries.size() - SeleniumComponents.HOVER_LIMIT) + " more", SeleniumMessages.SECONDARY));
        }
        return lines;
    }

    /**
     * {@code +N} summarizing entries that didn't fit a line, listing them on hover
     *
     * @param hidden entries left out
     * @param color color
     * @return component
     */
    public static Component more(final List<? extends Component> hidden, final TextColor color) {
        return Component.text("+" + hidden.size(), color).hoverEvent(SeleniumComponents.hover(SeleniumComponents.capped(hidden)));
    }

    /**
     * Sends a reply, only the first line carries the Selenium prefix
     *
     * @param sender receiver
     * @param lines lines, the ones after the first are expected to be indented with {@link #line(Component)}
     */
    public static void send(final CommandSender sender, final List<? extends Component> lines) {
        for (int i = 0; i < lines.size(); i++) {
            sender.sendMessage(i == 0 ? SeleniumMessages.prefix(lines.get(i)) : lines.get(i));
        }
    }

    /**
     * Sends an editor page. Players get blank lines first, enough to push what was in the chat out
     * of view so pages don't pile up on each other. There is no way to clear a player's chat.
     *
     * @param sender receiver
     * @param lines lines of the page
     */
    public static void sendPage(final CommandSender sender, final List<? extends Component> lines) {
        if (sender instanceof Player) {
            for (int i = lines.size(); i < SeleniumComponents.PAGE_HEIGHT; i++) {
                sender.sendMessage(Component.empty());
            }
        }
        SeleniumComponents.send(sender, lines);
    }

    public static void send(final CommandSender sender, final Component line) {
        sender.sendMessage(SeleniumMessages.prefix(line));
    }

    public static void sendError(final CommandSender sender, final String message) {
        sender.sendMessage(SeleniumMessages.prefix(Component.text(message, SeleniumMessages.ERROR)));
    }

}
