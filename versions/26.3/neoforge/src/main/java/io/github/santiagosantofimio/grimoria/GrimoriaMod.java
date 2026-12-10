package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.entity.Wisp;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import io.github.santiagosantofimio.grimoria.platform.NeoForgeRegistrar;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(Constants.MOD_ID)
public class GrimoriaMod {

    public GrimoriaMod(IEventBus eventBus) {
        CommonClass.init();
        eventBus.addListener(NeoForgeRegistrar::onRegister);
        eventBus.addListener(GrimoriaMod::registerPayloads);
        eventBus.addListener(GrimoriaMod::registerAttributes);
        eventBus.addListener(GrimoriaMod::registerSpawnPlacements);
        NeoForge.EVENT_BUS.addListener(GrimoriaMod::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(GrimoriaMod::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(GrimoriaMod::onLootTableLoad);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        ModEntities.attributes((type, attributes) -> event.put(type, attributes.build()));
    }

    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.WISP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Wisp::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ROGUE_MAGE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToServer(CycleSpellPayload.TYPE, CycleSpellPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                WandItem.cycleHeld(player);
            }
        });
        event.registrar("1").optional().playToClient(ManaSyncPayload.TYPE, ManaSyncPayload.CODEC,
                (payload, context) -> ClientMana.onSync(payload));
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerJoin.handle(player);
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        GrimoriaCommands.register(event.getDispatcher());
    }

    private static void onLootTableLoad(LootTableLoadEvent event) {
        if (TomeLoot.isTarget(event.getName())) {
            event.getTable().addPool(TomeLoot.pool().build());
        }
    }
}
