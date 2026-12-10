package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.entity.Wisp;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import io.github.santiagosantofimio.grimoria.platform.ForgeRegistrar;
import io.github.santiagosantofimio.grimoria.worldgen.ModWorldgen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.RegistryEvent;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Constants.MOD_ID)
public class GrimoriaMod {

    public GrimoriaMod() {
        CommonClass.init();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addGenericListener(Block.class, (RegistryEvent.Register<Block> event) -> ForgeRegistrar.onRegister(event));
        modBus.addGenericListener(Item.class, (RegistryEvent.Register<Item> event) -> ForgeRegistrar.onRegister(event));
        modBus.addGenericListener(MenuType.class, (RegistryEvent.Register<MenuType<?>> event) -> ForgeRegistrar.onRegister(event));
        modBus.addGenericListener(EntityType.class, (RegistryEvent.Register<EntityType<?>> event) -> ForgeRegistrar.onRegister(event));
        modBus.addGenericListener(Feature.class, (RegistryEvent.Register<Feature<?>> event) -> ForgeRegistrar.onRegister(event));
        modBus.addGenericListener(RecipeSerializer.class, (RegistryEvent.Register<RecipeSerializer<?>> event) -> ForgeRegistrar.onRegister(event));
        modBus.addListener(GrimoriaMod::onCommonSetup);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaMod::onBiomeLoading);
        modBus.addListener(GrimoriaMod::registerAttributes);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaMod::onPlayerLoggedIn);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaMod::onRegisterCommands);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaMod::onLootTableLoad);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            GrimoriaClient.init(modBus);
        }
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModWorldgen.etherOre();
            ModWorldgen.ruinedTower();
            SpawnPlacements.register(ModEntities.WISP.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Wisp::canSpawn);
            SpawnPlacements.register(ModEntities.ROGUE_MAGE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        });
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        ModEntities.attributes((type, attributes) -> event.put(type, attributes.build()));
    }

    private static void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.BiomeCategory category = event.getCategory();
        if (category != Biome.BiomeCategory.NETHER && category != Biome.BiomeCategory.THEEND) {
            event.getGeneration().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ModWorldgen.etherOre());
            event.getGeneration().addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, ModWorldgen.ruinedTower());
            event.getSpawns().addSpawn(MobCategory.AMBIENT, new MobSpawnSettings.SpawnerData(ModEntities.WISP.get(), 6, 1, 2));
            event.getSpawns().addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(ModEntities.ROGUE_MAGE.get(), 8, 1, 1));
        }
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer) {
            PlayerJoin.handle((ServerPlayer) event.getEntity());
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
