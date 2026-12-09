package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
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
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(GrimoriaMod::onPlayerLoggedIn);
        RegisterCommandsEvent.BUS.addListener(GrimoriaMod::onRegisterCommands);
        LootTableLoadEvent.BUS.addListener(GrimoriaMod::onLootTableLoad);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            GrimoriaClient.init(modBus);
        }
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ManaSync.send(player);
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
