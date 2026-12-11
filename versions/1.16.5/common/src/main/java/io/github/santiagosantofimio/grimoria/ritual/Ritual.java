package io.github.santiagosantofimio.grimoria.ritual;

import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.Arrays;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.item.MageArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public enum Ritual {
    SKY("sky", 40.0, Collections.singletonMap("durationTicks", 12000), false, () -> Arrays.asList(
            ModRegistries.ETHER_SHARD.get(), ModRegistries.ARCANE_DUST.get(), Items.INK_SAC, Items.FEATHER)),
    DAWN("dawn", 60.0, Collections.emptyMap(), false, () -> Arrays.asList(
            ModContent.MOONBLOOM.get(), ModRegistries.ETHER_SHARD.get(), Items.GLOWSTONE_DUST, Items.CLOCK)),
    CALL("call", 40.0, Collections.singletonMap("count", 3), false, () -> Arrays.asList(
            ModRegistries.ARCANE_DUST.get(), ModRegistries.ARCANE_DUST.get(), ModContent.MOONBLOOM.get(), Items.GLOWSTONE_DUST)),
    HARVEST("harvest", 50.0, pair("radius", 5, "stages", 3), false, () -> Arrays.asList(
            ModContent.MOONBLOOM.get(), Items.BONE_BLOCK, Items.WHEAT_SEEDS, ModRegistries.ARCANE_DUST.get())),
    WEAVE("weave", 70.0, Collections.emptyMap(), true, () -> Arrays.asList(
            ModContent.ETHER_BLOCK_ITEM.get(), ModRegistries.ARCANE_DUST.get(), ModContent.WISP_ESSENCE.get()));

    private static Map<String, Integer> pair(String first, int firstValue, String second, int secondValue) {
        Map<String, Integer> values = new LinkedHashMap<>();
        values.put(first, firstValue);
        values.put(second, secondValue);
        return values;
    }

    private final String id;
    private final double manaCost;
    private final Map<String, Integer> extras;
    private final boolean needsRobe;
    private final Supplier<List<Item>> ingredients;

    Ritual(String id, double manaCost, Map<String, Integer> extras, boolean needsRobe, Supplier<List<Item>> ingredients) {
        this.id = id;
        this.manaCost = manaCost;
        this.extras = extras;
        this.needsRobe = needsRobe;
        this.ingredients = ingredients;
    }

    public String id() {
        return id;
    }

    public double manaCost() {
        return manaCost;
    }

    public Map<String, Integer> extras() {
        return extras;
    }

    public boolean needsRobe() {
        return needsRobe;
    }

    public List<Item> ingredients() {
        return ingredients.get();
    }

    public boolean matches(List<ItemStack> offered) {
        List<ItemStack> remaining = new ArrayList<>(offered);
        for (Item item : ingredients()) {
            if (!takeFirst(remaining, item)) {
                return false;
            }
        }
        if (needsRobe) {
            return remaining.size() == 1 && remaining.get(0).getItem() instanceof MageArmorItem;
        }
        return remaining.isEmpty();
    }

    private static boolean takeFirst(List<ItemStack> stacks, Item item) {
        for (int i = 0; i < stacks.size(); i++) {
            if (stacks.get(i).getItem() == item) {
                stacks.remove(i);
                return true;
            }
        }
        return false;
    }

    public static Optional<Ritual> match(List<ItemStack> offered) {
        for (Ritual ritual : values()) {
            if (ritual.matches(offered)) {
                return Optional.of(ritual);
            }
        }
        return Optional.empty();
    }
}
