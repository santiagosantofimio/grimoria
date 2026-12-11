package io.github.santiagosantofimio.grimoria.block;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.entity.WardenSummoning;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.ritual.Rituals;
import java.util.Random;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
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
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() == ModContent.ARCANE_SEAL.get()) {
            if (level instanceof ServerLevel && player instanceof ServerPlayer) {
                ServerLevel serverLevel = (ServerLevel) level;
                ServerPlayer serverPlayer = (ServerPlayer) player;
                WardenSummoning.attempt(serverLevel, serverPlayer, pos, held);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.getItem() instanceof WandItem) {
            if (level instanceof ServerLevel && player instanceof ServerPlayer
                    && !Rituals.attempt((ServerLevel) level, (ServerPlayer) player, pos)) {
                open(level, pos, player);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            open(level, pos, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, Random random) {
        Rituals.tick(level, pos);
    }

    private static void open(Level level, BlockPos pos, Player player) {
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, ignored) -> new AltarMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
                new TranslatableComponent("container.grimoria.altar")));
    }
}
