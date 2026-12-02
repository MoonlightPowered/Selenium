package com.moonlightpowered.selenium.command.input;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ChatInputHandler {

    boolean onInput(Player player, String input);
    void onEnd(Player player, ChatInputEndReason reason);

}
