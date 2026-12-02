package com.moonlightpowered.selenium.command.input;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ChatInputSession {
    private final Player player;
    private final Component prompt;
    private final Object token;
    private final ChatInputHandler handler;
    int ticksUntilTimeout = ChatInputSessions.TIMEOUT_TICKS;
    int ticksUntilRefresh = 0;

    ChatInputSession(final Player player, final Component prompt, final Object token, final ChatInputHandler handler) {
        this.player = player;
        this.prompt = prompt;
        this.token = token;
        this.handler = handler;
    }

    public Player player() {
        return this.player;
    }

    public Component prompt() {
        return this.prompt;
    }

    public Object token() {
        return this.token;
    }

    ChatInputHandler handler() {
        return this.handler;
    }

}
