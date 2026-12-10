package io.github.santiagosantofimio.grimoria.mana;

import net.minecraft.world.entity.EquipmentSlot;
import io.github.santiagosantofimio.grimoria.item.MageArmorItem;
import net.minecraft.world.entity.player.Player;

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

    public static double maxBonus(Player player) {
        return pieces(player) * MAX_PER_PIECE;
    }

    public static double regenBonus(Player player) {
        return pieces(player) * REGEN_PER_PIECE;
    }

    public static double costMultiplier(Player player) {
        return pieces(player) >= SET_SIZE ? SET_COST_MULTIPLIER : 1.0;
    }
}
