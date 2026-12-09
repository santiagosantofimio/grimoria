package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class GrimoriaClient {

    private GrimoriaClient() {
    }

    public static void init(BusGroup modBus) {
        AddGuiOverlayLayersEvent.getBus(modBus).addListener(GrimoriaClient::addOverlayLayers);
        FMLClientSetupEvent.getBus(modBus).addListener(GrimoriaClient::onClientSetup);
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(GrimoriaClient::onLoggedOut);
    }

    private static void addOverlayLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(Constants.id("mana_hud"), (graphics, deltaTracker) -> ManaHud.render(graphics));
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModRegistries.ALTAR_MENU.get(), AltarScreen::new));
    }

    private static void onLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientMana.reset();
    }
}
