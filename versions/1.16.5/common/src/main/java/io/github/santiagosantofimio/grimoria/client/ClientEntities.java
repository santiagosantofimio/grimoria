package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.client.model.VoxelPoses;
import io.github.santiagosantofimio.grimoria.client.render.VoxelMobRenderer;
import io.github.santiagosantofimio.grimoria.client.render.WispRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.function.Function;

public final class ClientEntities {

    public interface RendererSink {
        <T extends Entity> void accept(EntityType<? extends T> type, Function<EntityRenderDispatcher, EntityRenderer<T>> provider);
    }

    private ClientEntities() {
    }

    public static void renderers(RendererSink sink) {
        sink.accept(ModEntities.WISP.get(), WispRenderer::new);
        sink.accept(ModEntities.ROGUE_MAGE.get(), dispatcher -> new VoxelMobRenderer<>(dispatcher, "rogue_mage", 0.5F, VoxelPoses.mage(0.0F)));
        sink.accept(ModEntities.GRIMOIRE_WARDEN.get(), dispatcher -> new VoxelMobRenderer<>(dispatcher, "grimoire_warden", 0.9F, VoxelPoses.mage(1.2F)));
    }
}
