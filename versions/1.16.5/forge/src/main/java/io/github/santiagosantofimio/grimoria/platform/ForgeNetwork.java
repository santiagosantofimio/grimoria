package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import io.github.santiagosantofimio.grimoria.platform.services.INetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public class ForgeNetwork implements INetwork {

    private static final String PROTOCOL = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder.named(Constants.id("main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(version -> true)
            .serverAcceptedVersions(version -> true)
            .simpleChannel();

    static {
        CHANNEL.registerMessage(0, ManaSyncPayload.class, ManaSyncPayload::write, ManaSyncPayload::read, (payload, context) -> {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientMana.onSync(payload)));
            context.get().setPacketHandled(true);
        });
        CHANNEL.registerMessage(1, CycleSpellPayload.class, CycleSpellPayload::write, CycleSpellPayload::read, (payload, context) -> {
            context.get().enqueueWork(() -> {
                if (context.get().getSender() != null) {
                    WandItem.cycleHeld(context.get().getSender());
                }
            });
            context.get().setPacketHandled(true);
        });
    }

    public static void sendCycleSpell() {
        CHANNEL.sendToServer(CycleSpellPayload.INSTANCE);
    }

    @Override
    public void sendManaSync(ServerPlayer player, ManaSyncPayload payload) {
        if (CHANNEL.isRemotePresent(player.connection.connection)) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
        }
    }
}
