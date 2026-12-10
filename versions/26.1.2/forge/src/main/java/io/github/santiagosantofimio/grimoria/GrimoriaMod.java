package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.entity.Wisp;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import io.github.santiagosantofimio.grimoria.platform.ForgeRegistrar;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Constants.MOD_ID)
public class GrimoriaMod {

    public GrimoriaMod(FMLJavaModLoadingContext context) {
        CommonClass.init();
        BusGroup modBus = context.getModBusGroup();
        RegisterEvent.getBus(modBus).addListener(ForgeRegistrar::onRegister);
        EntityAttributeCreationEvent.BUS.addListener(GrimoriaMod::registerAttributes);
        SpawnPlacementRegisterEvent.BUS.addListener(GrimoriaMod::registerSpawnPlacements);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(GrimoriaMod::onPlayerLoggedIn);
        RegisterCommandsEvent.BUS.addListener(GrimoriaMod::onRegisterCommands);
        LootTableLoadEvent.BUS.addListener(GrimoriaMod::onLootTableLoad);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            GrimoriaClient.init(modBus);
        }
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        ModEntities.attributes((type, attributes) -> event.put(type, attributes.build()));
    }

    private static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.WISP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Wisp::canSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.ROGUE_MAGE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerJoin.handle(player);
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        GrimoriaCommands.register(event.getDispatcher());
    }

    private static boolean onLootTableLoad(LootTableLoadEvent event) {
        if (TomeLoot.isTarget(event.getName())) {
            event.getTable().addPool(TomeLoot.pool().build());
        }
        return false;
    }
}
