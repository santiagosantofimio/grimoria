package io.github.santiagosantofimio.grimoria;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.fabricmc.fabric.api.client.rendereregistry.v1.BlockEntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import io.github.santiagosantofimio.grimoria.client.ClientEntities;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendereregistry.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.client.ModKeys;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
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
        ClientEntities.renderers(new ClientEntities.RendererSink() {
            @Override
            public <T extends Entity> void accept(EntityType<? extends T> type, Function<EntityRenderDispatcher, EntityRenderer<T>> provider) {
                EntityRendererRegistry.INSTANCE.register(type, (dispatcher, context) -> provider.apply(dispatcher));
            }
        });
        ClientEntities.blockRenderers(new ClientEntities.BlockRendererSink() {
            @Override
            public <T extends BlockEntity> void accept(BlockEntityType<T> type, Function<BlockEntityRenderDispatcher, BlockEntityRenderer<? super T>> provider) {
                BlockEntityRendererRegistry.INSTANCE.register(type, provider::apply);
            }
        });
        BlockRenderLayerMap.INSTANCE.putBlock(ModContent.MOONBLOOM_CROP.get(), RenderType.cutout());
        KeyBindingHelper.registerKeyBinding(ModKeys.CYCLE_SPELL);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (ModKeys.CYCLE_SPELL.consumeClick()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(CycleSpellPayload.ID, PacketByteBufs.empty());
                }
            }
        });
    }
}
