package io.github.santiagosantofimio.grimoria.loot;

import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.core.Holder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class TomeLoot {

    private static final Set<Identifier> TARGETS = Set.of(
            Identifier.withDefaultNamespace("chests/simple_dungeon"),
            Identifier.withDefaultNamespace("chests/abandoned_mineshaft"),
            Identifier.withDefaultNamespace("chests/desert_pyramid"),
            Identifier.withDefaultNamespace("chests/jungle_temple"),
            Identifier.withDefaultNamespace("chests/stronghold_library"),
            Identifier.withDefaultNamespace("chests/woodland_mansion"),
            Identifier.withDefaultNamespace("chests/end_city_treasure"),
            Identifier.withDefaultNamespace("chests/ancient_city"));

    private static final Map<String, Integer> WEIGHTS = new LinkedHashMap<>();

    static {
        WEIGHTS.put("fire_dart", 3);
        WEIGHTS.put("frost_nova", 2);
        WEIGHTS.put("arcane_leap", 1);
        WEIGHTS.put("remedy", 3);
        WEIGHTS.put("gust", 2);
        WEIGHTS.put("aegis", 1);
        WEIGHTS.put("chain_lightning", 1);
        WEIGHTS.put("life_drain", 2);
        WEIGHTS.put("roots", 2);
        WEIGHTS.put("feather", 3);
        WEIGHTS.put("magnet", 3);
        WEIGHTS.put("familiar", 1);
    }

    private TomeLoot() {
    }

    public static boolean isTarget(Identifier table) {
        return TARGETS.contains(table);
    }

    public static LootPool.Builder pool() {
        LootPool.Builder builder = LootPool.lootPool()
                .setRolls(Holder.direct(new ConstantValue(1)))
                .when(LootItemRandomChanceCondition.randomChance((float) GrimoriaConfig.get().tomeLootChance()));
        for (Map.Entry<String, Integer> entry : WEIGHTS.entrySet()) {
            builder.add(LootItem.lootTableItem(ModRegistries.SPELL_TOME.get())
                    .setWeight(entry.getValue())
                    .apply(SetComponentsFunction.setComponent(ModRegistries.TOME_SPELL.get(), entry.getKey())));
        }
        return builder;
    }
}
