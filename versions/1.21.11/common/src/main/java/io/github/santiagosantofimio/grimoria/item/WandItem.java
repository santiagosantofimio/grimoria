package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.SpellCaster;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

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
        return stack.getOrDefault(ModRegistries.IMBUED_SPELLS.get(), List.of());
    }

    public static Optional<Spell> selectedSpell(ItemStack stack) {
        List<String> imbued = imbuedSpells(stack);
        if (imbued.isEmpty()) {
            return Optional.empty();
        }
        int index = Math.floorMod(stack.getOrDefault(ModRegistries.SELECTED_SPELL.get(), 0), imbued.size());
        return Spells.byId(imbued.get(index));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (player.isShiftKeyDown()) {
                cycleSpell(stack, serverPlayer);
            } else {
                castSelected(stack, serverPlayer, serverLevel);
            }
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }

    private void castSelected(ItemStack stack, ServerPlayer player, ServerLevel level) {
        Optional<Spell> spell = selectedSpell(stack);
        if (spell.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.grimoria.empty_wand"), true);
            return;
        }
        int cooldown = SpellCaster.tryCast(player, level, spell.get(), tier);
        if (cooldown != SpellCaster.FAILED) {
            player.getCooldowns().addCooldown(stack, cooldown);
        }
    }

    private static void cycleSpell(ItemStack stack, ServerPlayer player) {
        List<String> imbued = imbuedSpells(stack);
        if (imbued.size() > 1) {
            int next = Math.floorMod(stack.getOrDefault(ModRegistries.SELECTED_SPELL.get(), 0) + 1, imbued.size());
            stack.set(ModRegistries.SELECTED_SPELL.get(), next);
        }
        ManaSync.send(player);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.grimoria.capacity", imbuedSpells(stack).size(), tier.capacity()).withStyle(ChatFormatting.GRAY));
        Optional<Spell> spell = selectedSpell(stack);
        if (spell.isPresent()) {
            tooltip.accept(Component.translatable("tooltip.grimoria.selected_spell", spell.get().displayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.accept(Component.translatable("tooltip.grimoria.no_spells").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.accept(Component.translatable("tooltip.grimoria.how_to").withStyle(ChatFormatting.DARK_GRAY));
    }
}
