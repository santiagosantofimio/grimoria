package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class ManaSyncPayload {

    public static final ResourceLocation ID = Constants.id("mana_sync");

    private final double mana;
    private final double max;
    private final double regenPerTick;

    public ManaSyncPayload(double mana, double max, double regenPerTick) {
        this.mana = mana;
        this.max = max;
        this.regenPerTick = regenPerTick;
    }

    public static ManaSyncPayload read(FriendlyByteBuf buffer) {
        return new ManaSyncPayload(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeDouble(mana);
        buffer.writeDouble(max);
        buffer.writeDouble(regenPerTick);
    }

    public double mana() {
        return mana;
    }

    public double max() {
        return max;
    }

    public double regenPerTick() {
        return regenPerTick;
    }
}
