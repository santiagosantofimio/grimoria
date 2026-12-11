package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record ManaSyncPayload(double mana, double max, double regenPerTick, List<Integer> costTenths, int learnedMask, List<Double> tuning) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ManaSyncPayload> TYPE = new CustomPacketPayload.Type<>(Constants.id("mana_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ManaSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, ManaSyncPayload::mana,
            ByteBufCodecs.DOUBLE, ManaSyncPayload::max,
            ByteBufCodecs.DOUBLE, ManaSyncPayload::regenPerTick,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), ManaSyncPayload::costTenths,
            ByteBufCodecs.VAR_INT, ManaSyncPayload::learnedMask,
            ByteBufCodecs.DOUBLE.apply(ByteBufCodecs.list()), ManaSyncPayload::tuning,
            ManaSyncPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
