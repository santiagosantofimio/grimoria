package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class MageArmorItem extends Item {

    public MageArmorItem(Properties properties) {
        super(properties);
    }

    public static boolean isUpgraded(ItemStack stack) {
        return stack.getOrDefault(ModRegistries.UPGRADED.get(), false);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isUpgraded(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (isUpgraded(stack)) {
            tooltip.accept(Component.translatable("tooltip.grimoria.robe.upgraded", Math.round(GrimoriaConfig.get().upgradedRobeMana())).withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.accept(Component.translatable("tooltip.grimoria.robe.mana").withStyle(ChatFormatting.AQUA));
        }
        tooltip.accept(Component.translatable("tooltip.grimoria.robe.set").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
