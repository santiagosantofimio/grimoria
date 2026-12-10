package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.entity.Wisp;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import io.github.santiagosantofimio.grimoria.worldgen.ModWorldgen;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class GrimoriaMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();
        ServerPlayNetworking.registerGlobalReceiver(CycleSpellPayload.ID, (server, player, handler, buffer, sender) -> server.execute(() -> WandItem.cycleHeld(player)));
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> GrimoriaCommands.register(dispatcher));
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, tableBuilder, source) -> {
            if (source.isBuiltin() && TomeLoot.isTarget(id)) {
                tableBuilder.withPool(TomeLoot.pool());
            }
        });
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                BuiltinRegistries.PLACED_FEATURE.getResourceKey(ModWorldgen.etherOre().value()).orElseThrow());
        ModEntities.attributes((type, attributes) -> FabricDefaultAttributeRegistry.register(type, attributes));
        SpawnPlacements.register(ModEntities.WISP.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Wisp::canSpawn);
        SpawnPlacements.register(ModEntities.ROGUE_MAGE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.AMBIENT, ModEntities.WISP.get(), 6, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, ModEntities.ROGUE_MAGE.get(), 8, 1, 1);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.SURFACE_STRUCTURES,
                BuiltinRegistries.PLACED_FEATURE.getResourceKey(ModWorldgen.ruinedTower().value()).orElseThrow());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> PlayerJoin.handle(handler.getPlayer()));
    }
}
