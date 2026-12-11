package io.github.santiagosantofimio.grimoria.block;

import io.github.santiagosantofimio.grimoria.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PedestalBlock extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 3, 14), Block.box(5, 3, 5, 11, 11, 11), Block.box(3, 11, 3, 13, 14, 13));

    public PedestalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockGetter level) {
        return Services.PLATFORM.createPedestal();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (!(entity instanceof PedestalBlockEntity)) {
            return InteractionResult.PASS;
        }
        PedestalBlockEntity pedestal = (PedestalBlockEntity) entity;
        ItemStack stack = player.getItemInHand(hand);
        ItemStack taken = pedestal.item();
        if (!taken.isEmpty()) {
            if (!level.isClientSide) {
                pedestal.setItem(ItemStack.EMPTY);
                if (!player.addItem(taken)) {
                    player.drop(taken, false);
                }
                click(level, pos, 0.7F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack offered = stack.copy();
            offered.setCount(1);
            pedestal.setItem(offered);
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            click(level, pos, 1.1F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void click(Level level, BlockPos pos, float pitch) {
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, pitch);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (!state.is(newState.getBlock()) && entity instanceof PedestalBlockEntity) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), ((PedestalBlockEntity) entity).item());
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
