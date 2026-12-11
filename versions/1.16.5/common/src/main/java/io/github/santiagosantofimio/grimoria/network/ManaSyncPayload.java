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
    private final List<Double> tuning;

    public ManaSyncPayload(double mana, double max, double regenPerTick, List<Integer> costTenths, int learnedMask, List<Double> tuning) {
        this.mana = mana;
        this.max = max;
        this.regenPerTick = regenPerTick;
        this.costTenths = costTenths;
        this.learnedMask = learnedMask;
        this.tuning = tuning;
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
        int learnedMask = buffer.readVarInt();
        int count = buffer.readVarInt();
        List<Double> tuning = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            tuning.add(buffer.readDouble());
        }
        return new ManaSyncPayload(mana, max, regenPerTick, costTenths, learnedMask, tuning);
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeDouble(mana);
        buffer.writeDouble(max);
        buffer.writeDouble(regenPerTick);
        buffer.writeVarInt(costTenths.size());
        costTenths.forEach(buffer::writeVarInt);
        buffer.writeVarInt(learnedMask);
        buffer.writeVarInt(tuning.size());
        tuning.forEach(buffer::writeDouble);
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

    public List<Double> tuning() {
        return tuning;
    }
}
