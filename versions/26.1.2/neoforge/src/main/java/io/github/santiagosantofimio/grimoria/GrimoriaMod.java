package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.loot.TomeLoot;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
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
        NeoForge.EVENT_BUS.addListener(GrimoriaMod::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(GrimoriaMod::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(GrimoriaMod::onLootTableLoad);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(ManaSyncPayload.TYPE, ManaSyncPayload.CODEC,
                (payload, context) -> ClientMana.onSync(payload));
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ManaSync.send(player);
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
