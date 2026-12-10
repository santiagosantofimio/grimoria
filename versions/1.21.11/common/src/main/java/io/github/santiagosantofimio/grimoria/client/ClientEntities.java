package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.client.model.VoxelPoses;
import io.github.santiagosantofimio.grimoria.client.render.VoxelMobRenderer;
import io.github.santiagosantofimio.grimoria.client.render.WispRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class ClientEntities {

    public interface RendererSink {
        <T extends Entity> void accept(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    private ClientEntities() {
    }

    public static void renderers(RendererSink sink) {
        sink.accept(ModEntities.WISP.get(), WispRenderer::new);
        sink.accept(ModEntities.ROGUE_MAGE.get(), context -> new VoxelMobRenderer<>(context, "rogue_mage", 0.5F, VoxelPoses.mage(0.0F)));
        sink.accept(ModEntities.GRIMOIRE_WARDEN.get(), context -> new VoxelMobRenderer<>(context, "grimoire_warden", 0.9F, VoxelPoses.mage(1.2F)));
    }
}
