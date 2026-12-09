package io.github.santiagosantofimio.grimoria.loot;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Set;

public final class TomeLoot {

    public static final ResourceKey<LootTable> POOL_TABLE = ResourceKey.create(Registries.LOOT_TABLE, Constants.id("chests/tome_pool"));

    private static final Set<Identifier> TARGETS = Set.of(
            Identifier.withDefaultNamespace("chests/simple_dungeon"),
            Identifier.withDefaultNamespace("chests/abandoned_mineshaft"),
            Identifier.withDefaultNamespace("chests/desert_pyramid"),
            Identifier.withDefaultNamespace("chests/jungle_temple"),
            Identifier.withDefaultNamespace("chests/stronghold_library"),
            Identifier.withDefaultNamespace("chests/woodland_mansion"),
            Identifier.withDefaultNamespace("chests/end_city_treasure"),
            Identifier.withDefaultNamespace("chests/ancient_city"));

    private TomeLoot() {
    }

    public static boolean isTarget(Identifier table) {
        return TARGETS.contains(table);
    }

    public static LootPool.Builder pool() {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance((float) GrimoriaConfig.get().tomeLootChance()))
                .add(NestedLootTable.lootTableReference(POOL_TABLE));
    }
}
