package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import net.fabricmc.api.ModInitializer;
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
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> GrimoriaCommands.register(dispatcher));
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, tableBuilder, source) -> {
            if (source.isBuiltin() && TomeLoot.isTarget(id)) {
                tableBuilder.withPool(TomeLoot.pool());
            }
        });
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                BuiltinRegistries.PLACED_FEATURE.getResourceKey(ModWorldgen.etherOre().value()).orElseThrow());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ManaSync.send(handler.getPlayer()));
    }
}
