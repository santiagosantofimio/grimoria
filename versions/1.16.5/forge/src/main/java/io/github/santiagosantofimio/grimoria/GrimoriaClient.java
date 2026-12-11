package io.github.santiagosantofimio.grimoria;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import java.util.function.Function;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import io.github.santiagosantofimio.grimoria.client.ClientEntities;
import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.client.ModKeys;
import io.github.santiagosantofimio.grimoria.platform.ForgeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.event.TickEvent;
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
        ClientRegistry.registerKeyBinding(ModKeys.CYCLE_SPELL);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaClient::onLoggedOut);
        MinecraftForge.EVENT_BUS.addListener(GrimoriaClient::onRenderOverlay);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModRegistries.ALTAR_MENU.get(), AltarScreen::new);
            ItemBlockRenderTypes.setRenderLayer(ModContent.MOONBLOOM_CROP.get(), RenderType.cutout());
            ClientEntities.blockRenderers(new ClientEntities.BlockRendererSink() {
                @Override
                public <T extends BlockEntity> void accept(BlockEntityType<T> type, Function<BlockEntityRenderDispatcher, BlockEntityRenderer<? super T>> provider) {
                    ClientRegistry.bindTileEntityRenderer(type, provider);
                }
            });
            ClientEntities.renderers(new ClientEntities.RendererSink() {
                @Override
                public <T extends Entity> void accept(EntityType<? extends T> type, Function<EntityRenderDispatcher, EntityRenderer<T>> provider) {
                    register(type, provider);
                }
            });
        });
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> void register(EntityType<? extends T> type, Function<EntityRenderDispatcher, EntityRenderer<T>> provider) {
        RenderingRegistry.registerEntityRenderingHandler((EntityType<T>) type, provider::apply);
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

    private static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            ManaHud.render(event.getMatrixStack());
        }
    }

    private static void onLoggedOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        ClientMana.reset();
    }
}
