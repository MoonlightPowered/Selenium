package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfiguration;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;

/**
 * Names used for assisted block entries in commands, the file keys of the flags are too long for
 * commands sent from 1.8 clients
 */
@NullMarked
public final class AssistedBlocks {
    private AssistedBlocks() {
        throw new IllegalStateException();
    }

    public static ButtonLabel flagLabel(final CombatProfileEditor.AssistedFlag flag) {
        return switch (flag) {
            case INTERACTABLE_WHILE_HOLDING_PEARL -> ButtonLabel.INTERACT;
            case CHAIN_TELEPORT -> ButtonLabel.CHAIN;
            case ALLOW_DIAGONAL_CLIPPING -> ButtonLabel.CLIP;
        };
    }

    public static String flagId(final CombatProfileEditor.AssistedFlag flag) {
        return AssistedBlocks.flagLabel(flag).text();
    }

    public static String flagDescription(final CombatProfileEditor.AssistedFlag flag) {
        return switch (flag) {
            case INTERACTABLE_WHILE_HOLDING_PEARL -> "Can be interacted with while holding a pearl";
            case CHAIN_TELEPORT -> "Passes teleports to its opposite side when hit";
            case ALLOW_DIAGONAL_CLIPPING -> "Can be clipped into when teleporting diagonally";
        };
    }

    public static Optional<CombatProfileEditor.AssistedFlag> flagById(final String id) {
        for (final CombatProfileEditor.AssistedFlag flag : CombatProfileEditor.AssistedFlag.values()) {
            if (AssistedBlocks.flagId(flag).equals(id)) {
                return Optional.of(flag);
            }
        }
        return CombatProfileEditor.AssistedFlag.byKey(id);
    }

    public static String canonical(final String block) {
        return CombatProfileConfiguration.AssistedBlock.identifier(block)
            .map(identifier -> (CombatProfileConfiguration.AssistedBlock.isTag(block) ? "#" : "") + identifier)
            .orElse(block);
    }

    public static String shortForm(final String block) {
        return CombatProfileConfiguration.AssistedBlock.identifier(block)
            .map(identifier -> (CombatProfileConfiguration.AssistedBlock.isTag(block) ? "#" : "") + identifier.toShortString())
            .orElse(block);
    }

}
