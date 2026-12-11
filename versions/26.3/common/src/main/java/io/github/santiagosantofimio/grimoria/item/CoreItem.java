package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class CoreItem extends Item {

    private final CoreType type;

    public CoreItem(Properties properties, CoreType type) {
        super(properties);
        this.type = type;
    }

    public CoreType type() {
        return type;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.grimoria.core." + type.id() + ".good").withStyle(ChatFormatting.GREEN));
        tooltip.accept(Component.translatable("tooltip.grimoria.core." + type.id() + ".bad").withStyle(ChatFormatting.RED));
        tooltip.accept(Component.translatable("tooltip.grimoria.core.how_to").withStyle(ChatFormatting.DARK_GRAY));
    }
}
