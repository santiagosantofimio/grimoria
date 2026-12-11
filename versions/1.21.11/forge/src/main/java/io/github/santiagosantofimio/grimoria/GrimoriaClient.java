package io.github.santiagosantofimio.grimoria;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import io.github.santiagosantofimio.grimoria.client.ClientEntities;
import net.minecraftforge.client.event.EntityRenderersEvent;
import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.client.ModKeys;
import io.github.santiagosantofimio.grimoria.platform.ForgeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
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
        RegisterKeyMappingsEvent.getBus(modBus).addListener(GrimoriaClient::registerKeys);
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(GrimoriaClient::registerRenderers);
        TickEvent.ClientTickEvent.Post.BUS.addListener(GrimoriaClient::onClientTick);
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(GrimoriaClient::onLoggedOut);
    }

    private static void addOverlayLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(Constants.id("mana_hud"), (graphics, deltaTracker) -> ManaHud.render(graphics));
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModRegistries.ALTAR_MENU.get(), AltarScreen::new));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ClientEntities.blockRenderers(new ClientEntities.BlockRendererSink() {
            @Override
            public <T extends BlockEntity, S extends BlockEntityRenderState> void accept(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                event.registerBlockEntityRenderer(type, provider);
            }
        });
        ClientEntities.renderers(new ClientEntities.RendererSink() {
                @Override
                public <T extends Entity> void accept(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                    event.registerEntityRenderer(type, provider);
                }
            });
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ModKeys.CYCLE_SPELL);
    }

    private static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        while (ModKeys.CYCLE_SPELL.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ForgeNetwork.sendCycleSpell();
            }
        }
    }

    private static void onLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientMana.reset();
    }
}
