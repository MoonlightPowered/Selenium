package com.moonlightpowered.selenium.network;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.configuration.SeleniumGlobalConfig;
import com.moonlightpowered.selenium.network.protocol.ClientboundCombatSynchronizePayload;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.Function;

public class SeleniumNetworkManager {
    private SeleniumNetworkManager() {
        throw new IllegalStateException();
    }

    private static final Function<ByteBuf, RegistryFriendlyByteBuf> REGISTRY_BYTE_BUF_GENERATOR = RegistryFriendlyByteBuf.decorator(
        MinecraftServer.getServer()
            .registryAccess()
    );

    public static void synchronizeCombatProperties(final ServerPlayer player, final CombatProfile<?,?,?> profile) {
        final ClientboundCombatSynchronizePayload payload = new ClientboundCombatSynchronizePayload(SeleniumGlobalConfig.getInstance().client.enabled, SeleniumGlobalConfig.getInstance().client.skipMissHitPenalty);
        final FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        final RegistryFriendlyByteBuf registryBytBuf = REGISTRY_BYTE_BUF_GENERATOR.apply(buffer);
        ClientboundCombatSynchronizePayload.CODEC.encode(registryBytBuf, payload);
        player.connection.send(new ClientboundCustomPayloadPacket(new DiscardedPayload(ClientboundCombatSynchronizePayload.COMBAT_SYNCHRONIZE_PAYLOAD_ID, registryBytBuf.array())));
    }

}
