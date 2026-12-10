package io.github.santiagosantofimio.grimoria.client.render;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.client.model.VoxelMesh;
import io.github.santiagosantofimio.grimoria.client.model.VoxelModel;
import io.github.santiagosantofimio.grimoria.client.model.VoxelPose;
import io.github.santiagosantofimio.grimoria.client.model.VoxelRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class VoxelMobRenderer<T extends Mob> extends MobRenderer<T, VoxelRenderState, VoxelModel> {

    private final Identifier texture;

    public VoxelMobRenderer(EntityRendererProvider.Context context, String name, float shadow, VoxelPose pose) {
        this(context, name, shadow, VoxelMesh.load(name), pose);
    }

    private VoxelMobRenderer(EntityRendererProvider.Context context, String name, float shadow, VoxelMesh mesh, VoxelPose pose) {
        super(context, VoxelModel.of(mesh, pose, false), shadow);
        this.texture = Constants.id("textures/entity/" + name + ".png");
        if (mesh.glowing()) {
            addLayer(new VoxelGlowLayer(this, VoxelModel.of(mesh, pose, true), Constants.id("textures/entity/" + name + "_glow.png")));
        }
    }

    @Override
    public VoxelRenderState createRenderState() {
        return new VoxelRenderState();
    }

    @Override
    public void extractRenderState(T entity, VoxelRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.aggressive = entity.isAggressive();
        state.attackTime = entity.getSwingAnimation(partialTick);
    }

    @Override
    public Identifier getTextureLocation(VoxelRenderState state) {
        return texture;
    }
}
