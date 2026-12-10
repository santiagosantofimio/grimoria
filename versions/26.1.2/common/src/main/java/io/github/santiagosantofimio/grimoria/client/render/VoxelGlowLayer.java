package io.github.santiagosantofimio.grimoria.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.santiagosantofimio.grimoria.client.model.VoxelModel;
import io.github.santiagosantofimio.grimoria.client.model.VoxelRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class VoxelGlowLayer extends RenderLayer<VoxelRenderState, VoxelModel> {

    private static final int FULL_BRIGHT = 15728880;

    private final VoxelModel glowModel;
    private final RenderType renderType;

    public VoxelGlowLayer(RenderLayerParent<VoxelRenderState, VoxelModel> parent, VoxelModel glowModel, Identifier texture) {
        super(parent);
        this.glowModel = glowModel;
        this.renderType = RenderTypes.eyes(texture);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, VoxelRenderState state, float yRot, float xRot) {
        if (!state.isInvisible) {
            collector.order(1).submitModel(glowModel, state, poseStack, renderType, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1, null,
                    state.outlineColor, null);
        }
    }
}
