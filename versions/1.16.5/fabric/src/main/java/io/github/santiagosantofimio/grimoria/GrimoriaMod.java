package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.loot.v1.event.LootTableLoadingCallback;
import io.github.santiagosantofimio.grimoria.worldgen.ModWorldgen;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class GrimoriaMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();
        ModWorldgen.etherOre();
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> GrimoriaCommands.register(dispatcher));
        LootTableLoadingCallback.EVENT.register((resourceManager, lootManager, id, supplier, setter) -> {
            if (TomeLoot.isTarget(id)) {
                supplier.withPool(TomeLoot.pool().build());
            }
        });
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                ModWorldgen.ETHER_ORE_KEY);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ManaSync.send(handler.player));
    }
}
