package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import java.util.List;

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
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(new TranslatableComponent("tooltip.grimoria.core." + type.id() + ".good").withStyle(ChatFormatting.GREEN));
        tooltip.add(new TranslatableComponent("tooltip.grimoria.core." + type.id() + ".bad").withStyle(ChatFormatting.RED));
        tooltip.add(new TranslatableComponent("tooltip.grimoria.core.how_to").withStyle(ChatFormatting.DARK_GRAY));
    }
}
