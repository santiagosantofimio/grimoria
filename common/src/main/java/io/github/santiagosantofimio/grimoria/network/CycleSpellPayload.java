package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CycleSpellPayload() implements CustomPacketPayload {

    public static final CycleSpellPayload INSTANCE = new CycleSpellPayload();

    public static final CustomPacketPayload.Type<CycleSpellPayload> TYPE = new CustomPacketPayload.Type<>(Constants.id("cycle_spell"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CycleSpellPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
