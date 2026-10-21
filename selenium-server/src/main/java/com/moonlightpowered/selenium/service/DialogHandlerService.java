package com.moonlightpowered.selenium.service;

import com.moonlightpowered.selenium.key.SeleniumKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;

@NullMarked
public final class DialogHandlerService {
    private DialogHandlerService() {
        throw new RuntimeException();
    }

    public static boolean handleInternalCustomClickAction(final ServerCommonPacketListener listener, final ServerboundCustomClickActionPacket packet) {
        if (!(listener instanceof ServerGamePacketListenerImpl packetListener)) {
            return false;
        }

        if (!packetListener.player.getBukkitEntity().hasPermission("bukkit.command.selenium.combat_profiles")) {
            return false;
        }

        final Optional<Tag> tagOptional = packet.payload();
        if (tagOptional.isEmpty()) {
            return false;
        }

        if (!(tagOptional.get() instanceof CompoundTag tag)) {
            return false;
        }

        final Identifier identifier = packet.id();
        if (!SeleniumKey.is(identifier)) {
            return false;
        }



        return false;
    }

}
