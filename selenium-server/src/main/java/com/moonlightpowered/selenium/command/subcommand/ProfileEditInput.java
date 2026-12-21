package com.moonlightpowered.selenium.command.subcommand;

import com.moonlightpowered.selenium.combat.ConfiguredCombatProfile;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.command.input.ChatInputEndReason;
import com.moonlightpowered.selenium.command.input.ChatInputHandler;
import com.moonlightpowered.selenium.command.input.ChatInputSession;
import com.moonlightpowered.selenium.command.input.ChatInputSessions;
import com.moonlightpowered.selenium.command.view.CombatProfileFeedback;
import com.moonlightpowered.selenium.command.view.CombatProfileView;
import com.moonlightpowered.selenium.command.view.SeleniumComponents;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileLoader;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@NullMarked
final class ProfileEditInput implements ChatInputHandler {

    /**
     * Token of the session, identifies what is being edited
     *
     * @param key profile key
     * @param path path of the value
     */
    private record Target(Key key, String path) {
    }

    private final Target target;
    // Trace of the accepted value, sent once the session has ended
    private @Nullable Component trace;

    private ProfileEditInput(final Target target) {
        this.target = target;
    }

    /**
     * Starts listening for the value, replacing any other input the player was typing
     *
     * @param player player
     * @param stored profile
     * @param path path of a single value
     */
    static void begin(final Player player, final ConfiguredCombatProfile stored, final String path) {
        final Target target = new Target(stored.key(), path);
        final Component prompt = Component.text()
            .append(Component.text("Editing ", SeleniumMessages.PRIMARY))
            .append(Component.text(path, SeleniumMessages.INFO))
            .append(Component.text(": type a value, or cancel", SeleniumMessages.SECONDARY))
            .build();
        ChatInputSessions.begin(player, prompt, target, new ProfileEditInput(target));
    }

    /**
     * Path of a profile the player is typing a value for
     *
     * @param player player
     * @param key profile key
     * @return path, null if the player isn't editing this profile
     */
    static @Nullable String editing(final Player player, final Key key) {
        return ProfileEditInput.target(player)
            .filter(target -> target.key().equals(key))
            .map(Target::path)
            .orElse(null);
    }

    /**
     * Stops every player typing a value for a profile
     *
     * @param key profile key
     */
    static void endAll(final Key key) {
        final List<Player> editing = new ArrayList<>();
        for (final Player player : Bukkit.getOnlinePlayers()) {
            if (ProfileEditInput.editing(player, key) != null) {
                editing.add(player);
            }
        }
        editing.forEach(ChatInputSessions::end);
    }

    private static Optional<Target> target(final Player player) {
        return ChatInputSessions.current(player)
            .map(ChatInputSession::token)
            .filter(Target.class::isInstance)
            .map(Target.class::cast);
    }

    @Override
    public boolean onInput(final Player player, final String input) {
        final Optional<ConfiguredCombatProfile> stored = CombatProfileLoader.find(this.target.key());
        if (stored.isEmpty()) {
            SeleniumComponents.sendError(player, "Combat profile " + this.target.key().asString() + " no longer exists");
            return true;
        }

        final CombatProfileEditor.Result result = CombatProfileEditor.set(stored.get(), this.target.path(), input);
        final CombatProfileFeedback.Reply reply = CombatProfileFeedback.set(stored.get(), this.target.path(), input, result);
        if (result instanceof CombatProfileEditor.Result.Rejected) {
            final List<Component> lines = new ArrayList<>(reply.confirmation());
            lines.add(SeleniumComponents.line(Component.text("Try again or type cancel", SeleniumMessages.SECONDARY)));
            SeleniumComponents.send(player, lines);
            return false;
        }
        // Quiet like the rest of the editor. The session only ends once this returns, so the row
        // must not be marked, and the action bar is cleared after this, so the trace waits for onEnd
        ProfileViewCommands.sendMenu(player, stored.get(), CombatProfileView.parentOrNull(this.target.path()));
        final @Nullable Component alsoApplied = reply.alsoApplied();
        if (alsoApplied != null) {
            SeleniumComponents.send(player, alsoApplied);
        }
        this.trace = reply.trace();
        return true;
    }

    @Override
    public void onEnd(final Player player, final ChatInputEndReason reason) {
        switch (reason) {
            case COMPLETED -> {
                final @Nullable Component trace = this.trace;
                if (trace != null) {
                    player.sendActionBar(trace);
                }
            }
            case CANCELLED -> this.sendMenu(player);
            case TIMEOUT -> {
                this.sendMenu(player);
                SeleniumComponents.send(player, Component.text("Stopped editing " + this.target.path() + ", no value received", SeleniumMessages.INFO));
            }
            case REPLACED, QUIT -> {
            }
        }
    }

    private void sendMenu(final Player player) {
        CombatProfileLoader.find(this.target.key()).ifPresent(stored -> ProfileViewCommands.sendMenu(player, stored, CombatProfileView.parentOrNull(this.target.path())));
    }

}
