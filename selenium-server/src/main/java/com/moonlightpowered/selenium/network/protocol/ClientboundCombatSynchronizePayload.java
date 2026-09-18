package com.moonlightpowered.selenium.network.protocol;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record ClientboundCombatSynchronizePayload(boolean enabled, boolean skipMissHitPenalty) implements CustomPacketPayload {
    public static final Identifier COMBAT_SYNCHRONIZE_PAYLOAD_ID = Identifier.fromNamespaceAndPath("selenium", "combat_synchronize");
    public static final CustomPacketPayload.Type<ClientboundCombatSynchronizePayload> TYPE = new CustomPacketPayload.Type<>(COMBAT_SYNCHRONIZE_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundCombatSynchronizePayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        ClientboundCombatSynchronizePayload::enabled,
        ByteBufCodecs.BOOL,
        ClientboundCombatSynchronizePayload::skipMissHitPenalty,
        ClientboundCombatSynchronizePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

}
