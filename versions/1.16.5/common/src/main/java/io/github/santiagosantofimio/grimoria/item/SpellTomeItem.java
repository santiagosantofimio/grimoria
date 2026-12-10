package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SpellTomeItem extends Item {

    public SpellTomeItem(Properties properties) {
        super(properties);
    }

    public static String spellId(ItemStack stack) {
        return StackData.tomeSpell(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Spells.byId(spellId(stack))
                .map(spell -> (Component) new TranslatableComponent("item.grimoria.spell_tome.named", spell.displayName()))
                .orElseGet(() -> super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Spells.byId(spellId(stack)).ifPresent(spell -> tooltip.add(spell.description().copy().withStyle(ChatFormatting.GRAY)));
        tooltip.add(new TranslatableComponent("tooltip.grimoria.tome").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
