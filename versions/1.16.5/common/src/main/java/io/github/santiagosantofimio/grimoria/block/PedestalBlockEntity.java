package io.github.santiagosantofimio.grimoria.block;

import io.github.santiagosantofimio.grimoria.ModContent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PedestalBlockEntity extends BlockEntity {

    private static final String ITEM = "Item";
    private static final int UPDATE_ALL = 3;

    private ItemStack item = ItemStack.EMPTY;

    public PedestalBlockEntity() {
        super(ModContent.PEDESTAL_ENTITY.get());
    }

    public ItemStack item() {
        return item;
    }

    public void setItem(ItemStack stack) {
        item = stack;
        setChanged();
        if (level != null && !level.isClientSide) {
            sync();
        }
    }

    public void sync() {
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), UPDATE_ALL);
    }

    public void readItem(CompoundTag tag) {
        item = ItemStack.of(tag.getCompound(ITEM));
    }

    public CompoundTag writeItem(CompoundTag tag) {
        tag.put(ITEM, item.save(new CompoundTag()));
        return tag;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return writeItem(super.save(tag));
    }

    @Override
    public void load(BlockState state, CompoundTag tag) {
        super.load(state, tag);
        readItem(tag);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return save(new CompoundTag());
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(worldPosition, 0, getUpdateTag());
    }
}
