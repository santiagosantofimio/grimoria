package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.screens.MenuScreens;

public class GrimoriaClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModRegistries.ALTAR_MENU.get(), AltarScreen::new);
        ClientPlayNetworking.registerGlobalReceiver(ManaSyncPayload.TYPE, (payload, context) -> ClientMana.onSync(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientMana.reset());
        HudElementRegistry.addLast(Constants.id("mana_hud"), (graphics, tickCounter) -> ManaHud.render(graphics));
    }
}
