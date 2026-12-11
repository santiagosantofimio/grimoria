package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.ModRegistries;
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

    public static CoreType core(ItemStack stack) {
        return CoreType.byId(stack.getOrDefault(ModRegistries.WAND_CORE.get(), ""));
    }

    public static int selectedIndex(ItemStack stack) {
        List<String> imbued = imbuedSpells(stack);
        return imbued.isEmpty() ? 0 : Math.floorMod(stack.getOrDefault(ModRegistries.SELECTED_SPELL.get(), 0), imbued.size());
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
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if (player.isShiftKeyDown()) {
                cycleSpell(stack, serverPlayer, 1);
            } else {
                castSelected(stack, serverPlayer, serverLevel);
            }
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }

    private void castSelected(ItemStack stack, ServerPlayer player, ServerLevel level) {
        Optional<Spell> spell = selectedSpell(stack);
        if (spell.isEmpty()) {
            Feedback.fail(player, Component.translatable("message.grimoria.empty_wand"));
            Feedback.hint(player, Component.translatable("message.grimoria.empty_wand.hint"));
            return;
        }
        int cooldown = SpellCaster.tryCast(player, level, spell.get(), tier, core(stack));
        if (cooldown != SpellCaster.FAILED) {
            player.getCooldowns().addCooldown(stack, cooldown);
        }
    }

    private static void cycleSpell(ItemStack stack, ServerPlayer player, int step) {
        List<String> imbued = imbuedSpells(stack);
        if (imbued.size() > 1) {
            int next = Math.floorMod(selectedIndex(stack) + step, imbued.size());
            stack.set(ModRegistries.SELECTED_SPELL.get(), next);
            if (player.connection != null) {
                Feedback.chime(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F, 1.0F + next * 0.12F);
            }
        }
        ManaSync.send(player);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        List<String> imbued = imbuedSpells(stack);
        tooltip.accept(Component.translatable("tooltip.grimoria.capacity", imbued.size(), tier.capacity()).withStyle(ChatFormatting.GRAY));
        for (int i = 0; i < imbued.size(); i++) {
            String marker = i == selectedIndex(stack) ? "▶ " : "   ";
            Spells.byId(imbued.get(i)).ifPresent(spell -> tooltip.accept(Component.literal(marker).append(spell.coloredName())));
        }
        if (imbued.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.grimoria.no_spells").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (core(stack) != CoreType.NONE) {
            tooltip.accept(Component.translatable("item.grimoria." + core(stack).id() + "_core").withStyle(ChatFormatting.GOLD));
        }
        tooltip.accept(Component.translatable("tooltip.grimoria.how_to.cast").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Component.translatable("tooltip.grimoria.how_to.cycle", Component.keybind("key.grimoria.cycle_spell")).withStyle(ChatFormatting.DARK_GRAY));
    }
}
