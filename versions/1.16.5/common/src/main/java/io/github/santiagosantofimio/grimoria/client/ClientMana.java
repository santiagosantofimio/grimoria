package io.github.santiagosantofimio.grimoria.client;

import java.util.Collections;
import io.github.santiagosantofimio.grimoria.item.CoreType;
import io.github.santiagosantofimio.grimoria.mana.MageGear;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class ClientMana {

    private static boolean known;
    private static double mana;
    private static double max;
    private static double regenPerTick;
    private static long syncedAtTick;
    private static List<Integer> costTenths = Collections.emptyList();
    private static int learnedMask;
    private static List<Double> tuning = Collections.emptyList();

    private ClientMana() {
    }

    public static void onSync(ManaSyncPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        known = true;
        mana = payload.mana();
        max = payload.max();
        regenPerTick = payload.regenPerTick();
        costTenths = payload.costTenths();
        learnedMask = payload.learnedMask();
        tuning = payload.tuning();
        syncedAtTick = minecraft.level == null ? 0L : minecraft.level.getGameTime();
    }

    public static boolean isKnown() {
        return known;
    }

    public static double max() {
        Player player = Minecraft.getInstance().player;
        return player == null ? max : max + MageGear.maxBonus(player, tuned(0, MageGear.MAX_PER_PIECE));
    }

    public static double cost(int spellIndex) {
        return spellIndex >= 0 && spellIndex < costTenths.size() ? costTenths.get(spellIndex) / 10.0 : 0.0;
    }

    public static boolean isLearned(int spellIndex) {
        return known && (learnedMask & (1 << spellIndex)) != 0;
    }

    public static double current() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!known || minecraft.level == null) {
            return mana;
        }
        long elapsed = Math.max(0L, minecraft.level.getGameTime() - syncedAtTick);
        double regen = regenPerTick + (minecraft.player == null ? 0.0 : MageGear.regenBonus(minecraft.player, tuned(1, MageGear.REGEN_PER_PIECE)));
        return Math.min(max(), mana + elapsed * regen);
    }

    public static double coreCost(CoreType core) {
        return core == CoreType.NONE ? 1.0 : tuned(2 + CoreType.REAL.indexOf(core), 1.0);
    }

    private static double tuned(int index, double fallback) {
        return index < tuning.size() ? tuning.get(index) : fallback;
    }

    public static void reset() {
        known = false;
    }
}
