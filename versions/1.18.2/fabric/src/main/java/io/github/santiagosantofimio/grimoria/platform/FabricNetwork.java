package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import io.github.santiagosantofimio.grimoria.platform.services.INetwork;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class FabricNetwork implements INetwork {

    @Override
    public void sendManaSync(ServerPlayer player, ManaSyncPayload payload) {
        if (ServerPlayNetworking.canSend(player, ManaSyncPayload.ID)) {
            FriendlyByteBuf buffer = PacketByteBufs.create();
            payload.write(buffer);
            ServerPlayNetworking.send(player, ManaSyncPayload.ID, buffer);
        }
    }
}
