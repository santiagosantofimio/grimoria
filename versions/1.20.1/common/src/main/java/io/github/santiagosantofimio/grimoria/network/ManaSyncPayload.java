package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record ManaSyncPayload(double mana, double max, double regenPerTick) {

    public static final ResourceLocation ID = Constants.id("mana_sync");

    public static ManaSyncPayload read(FriendlyByteBuf buffer) {
        return new ManaSyncPayload(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeDouble(mana);
        buffer.writeDouble(max);
        buffer.writeDouble(regenPerTick);
    }
}
