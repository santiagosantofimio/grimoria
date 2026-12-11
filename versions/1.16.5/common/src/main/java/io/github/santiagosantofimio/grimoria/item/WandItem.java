package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.network.chat.KeybindComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.SpellCaster;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

    public static CoreType core(ItemStack stack) {
        return CoreType.byId(StackData.core(stack));
    }

    public static int selectedIndex(ItemStack stack) {
        List<String> imbued = imbuedSpells(stack);
        return imbued.isEmpty() ? 0 : Math.floorMod(StackData.selectedIndex(stack), imbued.size());
    }

    public static Optional<Spell> selectedSpell(ItemStack stack) {
        List<String> imbued = imbuedSpells(stack);
        return imbued.isEmpty() ? Optional.empty() : Spells.byId(imbued.get(selectedIndex(stack)));
    }

    public static boolean cycleHeld(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof WandItem)) {
            stack = player.getOffhandItem();
        }
        if (!(stack.getItem() instanceof WandItem)) {
            return false;
        }
        cycleSpell(stack, player, player.isShiftKeyDown() ? -1 : 1);
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel && player instanceof ServerPlayer) {
            ServerLevel serverLevel = (ServerLevel) level;
            ServerPlayer serverPlayer = (ServerPlayer) player;
            if (player.isShiftKeyDown()) {
                cycleSpell(stack, serverPlayer, 1);
            } else {
                castSelected(stack, serverPlayer, serverLevel);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void castSelected(ItemStack stack, ServerPlayer player, ServerLevel level) {
        Optional<Spell> spell = selectedSpell(stack);
        if (!spell.isPresent()) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.empty_wand"));
            Feedback.hint(player, new TranslatableComponent("message.grimoria.empty_wand.hint"));
            return;
        }
        int cooldown = SpellCaster.tryCast(player, level, spell.get(), tier, core(stack));
        if (cooldown != SpellCaster.FAILED) {
            player.getCooldowns().addCooldown(this, cooldown);
        }
    }

    private static void cycleSpell(ItemStack stack, ServerPlayer player, int step) {
        List<String> imbued = imbuedSpells(stack);
        if (imbued.size() > 1) {
            int next = Math.floorMod(selectedIndex(stack) + step, imbued.size());
            StackData.setSelectedIndex(stack, next);
            if (player.connection != null) {
                player.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.0F + next * 0.12F);
            }
        }
        ManaSync.send(player);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        List<String> imbued = imbuedSpells(stack);
        tooltip.add(new TranslatableComponent("tooltip.grimoria.capacity", imbued.size(), tier.capacity()).withStyle(ChatFormatting.GRAY));
        for (int i = 0; i < imbued.size(); i++) {
            String marker = i == selectedIndex(stack) ? "▶ " : "   ";
            Spells.byId(imbued.get(i)).ifPresent(spell -> tooltip.add(new TextComponent(marker).append(spell.coloredName())));
        }
        if (imbued.isEmpty()) {
            tooltip.add(new TranslatableComponent("tooltip.grimoria.no_spells").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (core(stack) != CoreType.NONE) {
            tooltip.add(new TranslatableComponent("item.grimoria." + core(stack).id() + "_core").withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(new TranslatableComponent("tooltip.grimoria.how_to.cast").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(new TranslatableComponent("tooltip.grimoria.how_to.cycle", new KeybindComponent("key.grimoria.cycle_spell")).withStyle(ChatFormatting.DARK_GRAY));
    }
}
