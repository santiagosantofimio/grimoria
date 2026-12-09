package io.github.santiagosantofimio.grimoria.block;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class AltarBlock extends Block {

    public AltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, ignored) -> new AltarMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
                    new TranslatableComponent("container.grimoria.altar")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
