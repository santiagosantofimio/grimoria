package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import net.minecraft.client.Minecraft;

public final class ClientMana {

    private static boolean known;
    private static double mana;
    private static double max;
    private static double regenPerTick;
    private static long syncedAtTick;

    private ClientMana() {
    }

    public static void onSync(ManaSyncPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        known = true;
        mana = payload.mana();
        max = payload.max();
        regenPerTick = payload.regenPerTick();
        syncedAtTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
    }

    public static boolean isKnown() {
        return known;
    }

    public static double max() {
        return max;
    }

    public static double current() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!known || minecraft.level == null) {
            return mana;
        }
        long elapsed = Math.max(0L, minecraft.level.getGameTime() - syncedAtTick);
        return Math.min(max, mana + elapsed * regenPerTick);
    }

    public static void reset() {
        known = false;
    }
}
