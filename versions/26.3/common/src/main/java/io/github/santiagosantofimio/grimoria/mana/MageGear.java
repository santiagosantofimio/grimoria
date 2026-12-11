package io.github.santiagosantofimio.grimoria.mana;

import net.minecraft.world.entity.EquipmentSlot;
import io.github.santiagosantofimio.grimoria.item.MageArmorItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class MageGear {

    public static final double MAX_PER_PIECE = 25.0;
    public static final double REGEN_PER_PIECE = 0.025;
    private static final double SET_COST_MULTIPLIER = 0.85;
    private static final int SET_SIZE = 4;

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private MageGear() {
    }

    public static int pieces(Player player) {
        int count = 0;
        for (EquipmentSlot slot : SLOTS) {
            if (player.getItemBySlot(slot).getItem() instanceof MageArmorItem) {
                count++;
            }
        }
        return count;
    }

    private static int upgradedPieces(Player player) {
        int count = 0;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.getItem() instanceof MageArmorItem && MageArmorItem.isUpgraded(stack)) {
                count++;
            }
        }
        return count;
    }

    public static double maxBonus(Player player, double upgradedPiece) {
        int upgraded = upgradedPieces(player);
        return (pieces(player) - upgraded) * MAX_PER_PIECE + upgraded * upgradedPiece;
    }

    public static double regenBonus(Player player, double upgradedPiece) {
        int upgraded = upgradedPieces(player);
        return (pieces(player) - upgraded) * REGEN_PER_PIECE + upgraded * upgradedPiece;
    }

    public static double costMultiplier(Player player) {
        return pieces(player) >= SET_SIZE ? SET_COST_MULTIPLIER : 1.0;
    }
}
