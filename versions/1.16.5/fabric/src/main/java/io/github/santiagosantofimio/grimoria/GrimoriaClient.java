package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;

public class GrimoriaClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ScreenRegistry.register(ModRegistries.ALTAR_MENU.get(), AltarScreen::new);
        ClientPlayNetworking.registerGlobalReceiver(ManaSyncPayload.ID, (client, handler, buffer, sender) -> {
            ManaSyncPayload payload = ManaSyncPayload.read(buffer);
            client.execute(() -> ClientMana.onSync(payload));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientMana.reset());
        HudRenderCallback.EVENT.register((graphics, tickDelta) -> ManaHud.render(graphics));
    }
}
