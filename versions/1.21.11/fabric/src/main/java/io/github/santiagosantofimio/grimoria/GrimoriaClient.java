package io.github.santiagosantofimio.grimoria;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import io.github.santiagosantofimio.grimoria.client.ClientEntities;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.client.ModKeys;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screens.MenuScreens;

public class GrimoriaClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModRegistries.ALTAR_MENU.get(), AltarScreen::new);
        ClientPlayNetworking.registerGlobalReceiver(ManaSyncPayload.TYPE, (payload, context) -> ClientMana.onSync(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientMana.reset());
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> ManaHud.render(graphics));
        ClientEntities.renderers(new ClientEntities.RendererSink() {
            @Override
            public <T extends Entity> void accept(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                EntityRendererRegistry.register(type, provider);
            }
        });
        ClientEntities.blockRenderers(new ClientEntities.BlockRendererSink() {
            @Override
            public <T extends BlockEntity, S extends BlockEntityRenderState> void accept(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                BlockEntityRenderers.register(type, provider);
            }
        });
        BlockRenderLayerMap.putBlock(ModContent.MOONBLOOM_CROP.get(), ChunkSectionLayer.CUTOUT);
        KeyBindingHelper.registerKeyBinding(ModKeys.CYCLE_SPELL);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (ModKeys.CYCLE_SPELL.consumeClick()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(CycleSpellPayload.INSTANCE);
                }
            }
        });
    }
}
