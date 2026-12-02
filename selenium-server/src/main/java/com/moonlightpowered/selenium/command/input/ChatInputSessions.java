package com.moonlightpowered.selenium.command.input;

import net.kyori.adventure.text.Component;
import net.minecraft.server.MinecraftServer;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@NullMarked
public final class ChatInputSessions {
    private ChatInputSessions() {
        throw new IllegalStateException();
    }

    public static final int TIMEOUT_TICKS = 60 * 20;
    private static final int PROMPT_REFRESH_TICKS = 20;
    private static final String CANCEL = "cancel";

    private static final Map<UUID, ChatInputSession> SESSIONS = new ConcurrentHashMap<>();

    public static void begin(final Player player, final Component prompt, final Object token, final ChatInputHandler handler) {
        final ChatInputSession session = new ChatInputSession(player, prompt, token, handler);
        final ChatInputSession previous = ChatInputSessions.SESSIONS.put(player.getUniqueId(), session);
        if (previous != null) {
            previous.handler().onEnd(player, ChatInputEndReason.REPLACED);
        }
        ChatInputSessions.sendPrompt(session);
    }

    public static Optional<ChatInputSession> current(final Player player) {
        return Optional.ofNullable(ChatInputSessions.SESSIONS.get(player.getUniqueId()));
    }

    public static boolean end(final Player player) {
        return ChatInputSessions.end(player, ChatInputEndReason.CANCELLED);
    }

    public static boolean intercept(final Player player, final String message) {
        final UUID id = player.getUniqueId();
        if (ChatInputSessions.SESSIONS.isEmpty() || !ChatInputSessions.SESSIONS.containsKey(id)) {
            return false;
        }
        MinecraftServer.getServer().processQueue.add(() -> ChatInputSessions.handle(player, message));
        return true;
    }

    public static void tick(final Player player) {
        if (ChatInputSessions.SESSIONS.isEmpty()) {
            return;
        }
        final ChatInputSession session = ChatInputSessions.SESSIONS.get(player.getUniqueId());
        if (session == null) {
            return;
        }
        if (--session.ticksUntilTimeout <= 0) {
            ChatInputSessions.end(session, ChatInputEndReason.TIMEOUT);
        } else if (--session.ticksUntilRefresh <= 0) {
            ChatInputSessions.sendPrompt(session);
        }
    }

    public static void quit(final Player player) {
        ChatInputSessions.end(player, ChatInputEndReason.QUIT);
    }

    private static void handle(final Player player, final String message) {
        final ChatInputSession session = ChatInputSessions.SESSIONS.get(player.getUniqueId());
        if (session == null) {
            return;
        }
        final String input = message.trim();
        if (input.equalsIgnoreCase(ChatInputSessions.CANCEL)) {
            ChatInputSessions.end(session, ChatInputEndReason.CANCELLED);
            return;
        }
        if (session.handler().onInput(player, input)) {
            ChatInputSessions.end(session, ChatInputEndReason.COMPLETED);
        } else {
            session.ticksUntilTimeout = ChatInputSessions.TIMEOUT_TICKS;
        }
    }

    private static boolean end(final Player player, final ChatInputEndReason reason) {
        final ChatInputSession session = ChatInputSessions.SESSIONS.get(player.getUniqueId());
        return session != null && ChatInputSessions.end(session, reason);
    }

    private static boolean end(final ChatInputSession session, final ChatInputEndReason reason) {
        // the handler may have begun a new session meanwhile, only remove ours
        if (!ChatInputSessions.SESSIONS.remove(session.player().getUniqueId(), session)) {
            return false;
        }
        if (reason != ChatInputEndReason.QUIT) {
            session.player().sendActionBar(Component.empty());
        }
        session.handler().onEnd(session.player(), reason);
        return true;
    }

    private static void sendPrompt(final ChatInputSession session) {
        session.ticksUntilRefresh = ChatInputSessions.PROMPT_REFRESH_TICKS;
        session.player().sendActionBar(session.prompt());
    }

}
