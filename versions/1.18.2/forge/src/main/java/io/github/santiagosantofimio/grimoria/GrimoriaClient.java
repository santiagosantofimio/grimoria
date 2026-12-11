package io.github.santiagosantofimio.grimoria;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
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
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.event.TickEvent;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.gui.ForgeIngameGui;
import net.minecraftforge.client.gui.OverlayRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class GrimoriaClient {

    private GrimoriaClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(GrimoriaClient::onClientSetup);
        ClientRegistry.registerKeyBinding(ModKeys.CYCLE_SPELL);
        modBus.addListener(GrimoriaClient::registerRenderers);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaClient::onLoggedOut);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModRegistries.ALTAR_MENU.get(), AltarScreen::new);
            ItemBlockRenderTypes.setRenderLayer(ModContent.MOONBLOOM_CROP.get(), RenderType.cutout());
            OverlayRegistry.registerOverlayTop("Grimoria Mana", (gui, poseStack, partialTick, width, height) -> ManaHud.render(poseStack));
        });
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ClientEntities.blockRenderers(new ClientEntities.BlockRendererSink() {
            @Override
            public <T extends BlockEntity> void accept(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider) {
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

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (ModKeys.CYCLE_SPELL.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ForgeNetwork.sendCycleSpell();
            }
        }
    }

    private static void onLoggedOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        ClientMana.reset();
    }
}
