package io.github.santiagosantofimio.grimoria.loot;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Set;

public final class TomeLoot {

    public static final ResourceLocation POOL_TABLE = Constants.id("chests/tome_pool");

    private static final Set<ResourceLocation> TARGETS = Set.of(
            new ResourceLocation("chests/simple_dungeon"),
            new ResourceLocation("chests/abandoned_mineshaft"),
            new ResourceLocation("chests/desert_pyramid"),
            new ResourceLocation("chests/jungle_temple"),
            new ResourceLocation("chests/stronghold_library"),
            new ResourceLocation("chests/woodland_mansion"),
            new ResourceLocation("chests/end_city_treasure"),
            new ResourceLocation("chests/ancient_city"));

    private TomeLoot() {
    }

    public static boolean isTarget(ResourceLocation table) {
        return TARGETS.contains(table);
    }

    public static LootPool.Builder pool() {
        return LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance((float) GrimoriaConfig.get().tomeLootChance()))
                .add(LootTableReference.lootTableReference(POOL_TABLE));
    }
}
