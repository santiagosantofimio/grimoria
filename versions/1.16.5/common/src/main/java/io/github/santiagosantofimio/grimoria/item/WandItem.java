package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.SpellCaster;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class WandItem extends Item {

    private final WandTier tier;

    public WandItem(Properties properties, WandTier tier) {
        super(properties);
        this.tier = tier;
    }

    public WandTier tier() {
        return tier;
    }

    public static List<String> imbuedSpells(ItemStack stack) {
        return StackData.imbuedSpells(stack);
    }

    public static Optional<Spell> selectedSpell(ItemStack stack) {
        List<String> imbued = imbuedSpells(stack);
        if (imbued.isEmpty()) {
            return Optional.empty();
        }
        int index = Math.floorMod(StackData.selectedIndex(stack), imbued.size());
        return Spells.byId(imbued.get(index));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel && player instanceof ServerPlayer) {
            ServerLevel serverLevel = (ServerLevel) level;
            ServerPlayer serverPlayer = (ServerPlayer) player;
            if (player.isShiftKeyDown()) {
                cycleSpell(stack, serverPlayer);
            } else {
                castSelected(stack, serverPlayer, serverLevel);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void castSelected(ItemStack stack, ServerPlayer player, ServerLevel level) {
        Optional<Spell> spell = selectedSpell(stack);
        if (!spell.isPresent()) {
            player.displayClientMessage(new TranslatableComponent("message.grimoria.empty_wand"), true);
            return;
        }
        int cooldown = SpellCaster.tryCast(player, level, spell.get(), tier);
        if (cooldown != SpellCaster.FAILED) {
            player.getCooldowns().addCooldown(this, cooldown);
        }
    }

    private static void cycleSpell(ItemStack stack, ServerPlayer player) {
        List<String> imbued = imbuedSpells(stack);
        if (imbued.size() > 1) {
            int next = Math.floorMod(StackData.selectedIndex(stack) + 1, imbued.size());
            StackData.setSelectedIndex(stack, next);
        }
        ManaSync.send(player);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(new TranslatableComponent("tooltip.grimoria.capacity", imbuedSpells(stack).size(), tier.capacity()).withStyle(ChatFormatting.GRAY));
        Optional<Spell> spell = selectedSpell(stack);
        if (spell.isPresent()) {
            tooltip.add(new TranslatableComponent("tooltip.grimoria.selected_spell", spell.get().displayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(new TranslatableComponent("tooltip.grimoria.no_spells").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(new TranslatableComponent("tooltip.grimoria.how_to").withStyle(ChatFormatting.DARK_GRAY));
    }
}
