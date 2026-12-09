package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class GrimoriaClient {

    private GrimoriaClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(GrimoriaClient::onClientSetup);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaClient::onLoggedOut);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaClient::onRenderOverlay);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModRegistries.ALTAR_MENU.get(), AltarScreen::new);
        });
    }

    private static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            ManaHud.render(event.getMatrixStack());
        }
    }

    private static void onLoggedOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        ClientMana.reset();
    }
}
