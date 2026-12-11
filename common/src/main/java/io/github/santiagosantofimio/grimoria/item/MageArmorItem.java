package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class MageArmorItem extends ArmorItem {

    public MageArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    public static boolean isUpgraded(ItemStack stack) {
        return stack.getOrDefault(ModRegistries.UPGRADED.get(), false);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isUpgraded(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (isUpgraded(stack)) {
            tooltip.add(Component.translatable("tooltip.grimoria.robe.upgraded", Math.round(GrimoriaConfig.get().upgradedRobeMana())).withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.translatable("tooltip.grimoria.robe.mana").withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("tooltip.grimoria.robe.set").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
