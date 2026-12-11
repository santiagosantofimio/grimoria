package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StackData {

    private static final String ROOT = "grimoria";
    private static final String IMBUED = "imbued_spells";
    private static final String SELECTED = "selected_spell";
    private static final String TOME = "tome_spell";

    private static final String CORE = "wand_core";
    private static final String UPGRADED = "upgraded";

    private StackData() {
    }

    public static List<String> imbuedSpells(ItemStack stack) {
        CompoundTag root = stack.getTagElement(ROOT);
        if (root == null) {
            return Collections.emptyList();
        }
        ListTag list = root.getList(IMBUED, 8);
        List<String> result = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getString(i));
        }
        return result;
    }

    public static void setImbuedSpells(ItemStack stack, List<String> spells) {
        ListTag list = new ListTag();
        for (String spell : spells) {
            list.add(StringTag.valueOf(spell));
        }
        stack.getOrCreateTagElement(ROOT).put(IMBUED, list);
    }

    public static int selectedIndex(ItemStack stack) {
        CompoundTag root = stack.getTagElement(ROOT);
        return root == null ? 0 : root.getInt(SELECTED);
    }

    public static void setSelectedIndex(ItemStack stack, int index) {
        stack.getOrCreateTagElement(ROOT).putInt(SELECTED, index);
    }

    public static String tomeSpell(ItemStack stack) {
        CompoundTag root = stack.getTagElement(ROOT);
        return root == null ? "" : root.getString(TOME);
    }

    public static void setTomeSpell(ItemStack stack, String spellId) {
        stack.getOrCreateTagElement(ROOT).putString(TOME, spellId);
    }

    public static String core(ItemStack stack) {
        CompoundTag root = stack.getTagElement(ROOT);
        return root == null ? "" : root.getString(CORE);
    }

    public static void setCore(ItemStack stack, String coreId) {
        if (!coreId.isEmpty()) {
            stack.getOrCreateTagElement(ROOT).putString(CORE, coreId);
        } else if (stack.getTagElement(ROOT) != null) {
            stack.getTagElement(ROOT).remove(CORE);
        }
    }

    public static boolean upgraded(ItemStack stack) {
        CompoundTag root = stack.getTagElement(ROOT);
        return root != null && root.getBoolean(UPGRADED);
    }

    public static void setUpgraded(ItemStack stack) {
        stack.getOrCreateTagElement(ROOT).putBoolean(UPGRADED, true);
    }
}
