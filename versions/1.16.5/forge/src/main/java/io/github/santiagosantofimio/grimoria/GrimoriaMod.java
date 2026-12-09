package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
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
        modBus.addListener(GrimoriaMod::onCommonSetup);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaMod::onBiomeLoading);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaMod::onPlayerLoggedIn);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaMod::onRegisterCommands);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaMod::onLootTableLoad);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            GrimoriaClient.init(modBus);
        }
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModWorldgen::etherOre);
    }

    private static void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.BiomeCategory category = event.getCategory();
        if (category != Biome.BiomeCategory.NETHER && category != Biome.BiomeCategory.THEEND) {
            event.getGeneration().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, ModWorldgen.etherOre());
        }
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer) {
            ManaSync.send((ServerPlayer) event.getEntity());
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
