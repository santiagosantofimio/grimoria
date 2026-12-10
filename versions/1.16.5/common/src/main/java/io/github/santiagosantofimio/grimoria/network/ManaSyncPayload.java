package io.github.santiagosantofimio.grimoria.network;

import java.util.ArrayList;
import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class ManaSyncPayload {

    public static final ResourceLocation ID = Constants.id("mana_sync");

    private final double mana;
    private final double max;
    private final double regenPerTick;
    private final List<Integer> costTenths;
    private final int learnedMask;

    public ManaSyncPayload(double mana, double max, double regenPerTick, List<Integer> costTenths, int learnedMask) {
        this.mana = mana;
        this.max = max;
        this.regenPerTick = regenPerTick;
        this.costTenths = costTenths;
        this.learnedMask = learnedMask;
    }

    public static ManaSyncPayload read(FriendlyByteBuf buffer) {
        double mana = buffer.readDouble();
        double max = buffer.readDouble();
        double regenPerTick = buffer.readDouble();
        int size = buffer.readVarInt();
        List<Integer> costTenths = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            costTenths.add(buffer.readVarInt());
        }
        return new ManaSyncPayload(mana, max, regenPerTick, costTenths, buffer.readVarInt());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeDouble(mana);
        buffer.writeDouble(max);
        buffer.writeDouble(regenPerTick);
        buffer.writeVarInt(costTenths.size());
        costTenths.forEach(buffer::writeVarInt);
        buffer.writeVarInt(learnedMask);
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

    public List<Integer> costTenths() {
        return costTenths;
    }

    public int learnedMask() {
        return learnedMask;
    }
}
