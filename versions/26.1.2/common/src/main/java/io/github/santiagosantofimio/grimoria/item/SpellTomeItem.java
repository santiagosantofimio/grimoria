package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class SpellTomeItem extends Item {

    public SpellTomeItem(Properties properties) {
        super(properties);
    }

    public static String spellId(ItemStack stack) {
        return stack.getOrDefault(ModRegistries.TOME_SPELL.get(), "");
    }

    @Override
    public Component getName(ItemStack stack) {
        return Spells.byId(spellId(stack))
                .map(spell -> (Component) Component.translatable("item.grimoria.spell_tome.named", spell.displayName()))
                .orElseGet(() -> super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        Spells.byId(spellId(stack)).ifPresent(spell -> tooltip.accept(spell.description().copy().withStyle(ChatFormatting.GRAY)));
        tooltip.accept(Component.translatable("tooltip.grimoria.tome").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
