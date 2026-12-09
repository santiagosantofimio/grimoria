package io.github.santiagosantofimio.grimoria.mana;

import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import io.github.santiagosantofimio.grimoria.platform.Services;
import net.minecraft.server.level.ServerPlayer;

public final class ManaSync {

    private ManaSync() {
    }

    public static void send(ServerPlayer player, ManaPool pool) {
        if (player.connection == null) {
            return;
        }
        Services.NETWORK.sendManaSync(player, new ManaSyncPayload(pool.mana(), pool.max(), pool.regenPerTick()));
    }

    public static void send(ServerPlayer player) {
        send(player, ManaStorage.get(player.serverLevel()).poolOf(player));
    }
}
