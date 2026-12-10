package io.github.santiagosantofimio.grimoria.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.santiagosantofimio.grimoria.client.model.VoxelPoses;
import io.github.santiagosantofimio.grimoria.client.model.VoxelRenderState;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;

public class WispRenderer extends VoxelMobRenderer<Wisp> {

    public WispRenderer(EntityRendererProvider.Context context) {
        super(context, "wisp", 0.15F, VoxelPoses.wisp());
    }

    @Override
    public void extractRenderState(Wisp wisp, VoxelRenderState state, float partialTick) {
        super.extractRenderState(wisp, state, partialTick);
        state.familiar = wisp.isFamiliar();
    }

    @Override
    protected void scale(VoxelRenderState state, PoseStack poseStack) {
        float size = state.familiar ? 0.65F : 1.0F;
        poseStack.scale(size, size, size);
    }

    @Override
    protected int getBlockLightLevel(Wisp wisp, BlockPos pos) {
        return 15;
    }
}
