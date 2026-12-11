package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record ManaSyncPayload(double mana, double max, double regenPerTick, List<Integer> costTenths, int learnedMask, List<Double> tuning) {

    public static final ResourceLocation ID = Constants.id("mana_sync");

    public static ManaSyncPayload read(FriendlyByteBuf buffer) {
        return new ManaSyncPayload(buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readList(FriendlyByteBuf::readVarInt), buffer.readVarInt(), buffer.readList(FriendlyByteBuf::readDouble));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeDouble(mana);
        buffer.writeDouble(max);
        buffer.writeDouble(regenPerTick);
        buffer.writeCollection(costTenths, FriendlyByteBuf::writeVarInt);
        buffer.writeVarInt(learnedMask);
        buffer.writeCollection(tuning, FriendlyByteBuf::writeDouble);
    }
}
