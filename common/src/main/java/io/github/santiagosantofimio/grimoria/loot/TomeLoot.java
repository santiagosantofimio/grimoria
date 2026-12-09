package io.github.santiagosantofimio.grimoria.loot;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Set;

public final class TomeLoot {

    public static final ResourceKey<LootTable> POOL_TABLE = ResourceKey.create(Registries.LOOT_TABLE, Constants.id("chests/tome_pool"));

    private static final Set<ResourceLocation> TARGETS = Set.of(
            ResourceLocation.withDefaultNamespace("chests/simple_dungeon"),
            ResourceLocation.withDefaultNamespace("chests/abandoned_mineshaft"),
            ResourceLocation.withDefaultNamespace("chests/desert_pyramid"),
            ResourceLocation.withDefaultNamespace("chests/jungle_temple"),
            ResourceLocation.withDefaultNamespace("chests/stronghold_library"),
            ResourceLocation.withDefaultNamespace("chests/woodland_mansion"),
            ResourceLocation.withDefaultNamespace("chests/end_city_treasure"),
            ResourceLocation.withDefaultNamespace("chests/ancient_city"));

    private TomeLoot() {
    }

    public static boolean isTarget(ResourceLocation table) {
        return TARGETS.contains(table);
    }

    public static LootPool.Builder pool() {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance((float) GrimoriaConfig.get().tomeLootChance()))
                .add(NestedLootTable.lootTableReference(POOL_TABLE));
    }
}
