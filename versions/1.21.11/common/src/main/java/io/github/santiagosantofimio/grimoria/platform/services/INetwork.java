package io.github.santiagosantofimio.grimoria.platform.services;

import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import net.minecraft.server.level.ServerPlayer;

public interface INetwork {

    void sendManaSync(ServerPlayer player, ManaSyncPayload payload);
}
