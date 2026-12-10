package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.entity.Wisp;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class GrimoriaMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();
        PayloadTypeRegistry.clientboundPlay().register(ManaSyncPayload.TYPE, ManaSyncPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CycleSpellPayload.TYPE, CycleSpellPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(CycleSpellPayload.TYPE, (payload, context) -> WandItem.cycleHeld(context.player()));
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> GrimoriaCommands.register(dispatcher));
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (source.isBuiltin() && TomeLoot.isTarget(key.identifier())) {
                tableBuilder.withPool(TomeLoot.pool());
            }
        });
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(Registries.PLACED_FEATURE, Constants.id("ether_ore")));
        ModEntities.attributes((type, attributes) -> FabricDefaultAttributeRegistry.register(type, attributes));
        SpawnPlacements.register(ModEntities.WISP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Wisp::canSpawn);
        SpawnPlacements.register(ModEntities.ROGUE_MAGE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.AMBIENT, ModEntities.WISP.get(), 6, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, ModEntities.ROGUE_MAGE.get(), 8, 1, 1);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.SURFACE_STRUCTURES,
                ResourceKey.create(Registries.PLACED_FEATURE, Constants.id("ruined_tower")));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> PlayerJoin.handle(handler.getPlayer()));
    }
}
