package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraft.world.level.Level;
import java.util.List;
import org.jetbrains.annotations.Nullable;

public class MageArmorItem extends ArmorItem {

    public MageArmorItem(ArmorMaterial material, EquipmentSlot slot, Properties properties) {
        super(material, slot, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(new TranslatableComponent("tooltip.grimoria.robe.mana").withStyle(ChatFormatting.AQUA));
        tooltip.add(new TranslatableComponent("tooltip.grimoria.robe.set").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
