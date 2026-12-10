package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.client.GuideScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GrimoireItem extends LoreItem {

    public GrimoireItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            GuideScreen.open();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
