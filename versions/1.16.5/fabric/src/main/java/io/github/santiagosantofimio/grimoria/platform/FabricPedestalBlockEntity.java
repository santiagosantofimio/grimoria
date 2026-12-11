package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import net.fabricmc.fabric.api.block.entity.BlockEntityClientSerializable;
import net.minecraft.nbt.CompoundTag;

public class FabricPedestalBlockEntity extends PedestalBlockEntity implements BlockEntityClientSerializable {

    @Override
    public void sync() {
        BlockEntityClientSerializable.super.sync();
    }

    @Override
    public void fromClientTag(CompoundTag tag) {
        readItem(tag);
    }

    @Override
    public CompoundTag toClientTag(CompoundTag tag) {
        return writeItem(tag);
    }
}
