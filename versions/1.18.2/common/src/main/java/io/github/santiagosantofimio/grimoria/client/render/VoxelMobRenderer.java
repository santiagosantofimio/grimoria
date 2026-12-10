package io.github.santiagosantofimio.grimoria.client.render;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.client.model.VoxelMesh;
import io.github.santiagosantofimio.grimoria.client.model.VoxelModel;
import io.github.santiagosantofimio.grimoria.client.model.VoxelPose;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class VoxelMobRenderer<T extends Mob> extends MobRenderer<T, VoxelModel<T>> {

    private final ResourceLocation texture;

    public VoxelMobRenderer(EntityRendererProvider.Context context, String name, float shadow, VoxelPose pose) {
        this(context, name, shadow, VoxelMesh.load(name), pose);
    }

    private VoxelMobRenderer(EntityRendererProvider.Context context, String name, float shadow, VoxelMesh mesh, VoxelPose pose) {
        super(context, new VoxelModel<>(mesh, pose), shadow);
        this.texture = Constants.id("textures/entity/" + name + ".png");
        if (mesh.glowing()) {
            addLayer(new VoxelGlowLayer<>(this, Constants.id("textures/entity/" + name + "_glow.png")));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
