package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;

public class ForgePedestalBlockEntity extends PedestalBlockEntity {

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        readItem(packet.getTag());
    }
}
