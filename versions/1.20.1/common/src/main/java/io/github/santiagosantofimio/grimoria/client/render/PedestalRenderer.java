package io.github.santiagosantofimio.grimoria.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

public class PedestalRenderer implements BlockEntityRenderer<PedestalBlockEntity> {

    private final ItemRenderer items;

    public PedestalRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(PedestalBlockEntity pedestal, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (pedestal.item().isEmpty() || pedestal.getLevel() == null) {
            return;
        }
        float age = pedestal.getLevel().getGameTime() % 24000L + partialTick;
        pose.pushPose();
        pose.translate(0.5F, 1.05F + Mth.sin(age / 12.0F) * 0.04F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(age * 2.0F % 360.0F));
        items.renderStatic(pedestal.item(), ItemDisplayContext.GROUND, light, overlay, pose, buffers, pedestal.getLevel(), (int) pedestal.getBlockPos().asLong());
        pose.popPose();
    }
}
