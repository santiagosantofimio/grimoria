package io.github.santiagosantofimio.grimoria.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class PedestalRenderer implements BlockEntityRenderer<PedestalBlockEntity> {

    public PedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PedestalBlockEntity pedestal, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack stack = pedestal.item();
        if (stack.isEmpty() || pedestal.getLevel() == null) {
            return;
        }
        float age = pedestal.getLevel().getGameTime() % 24000L + partialTick;
        pose.pushPose();
        pose.translate(0.5, 1.05 + Mth.sin(age / 12.0F) * 0.04F, 0.5);
        pose.mulPose(Vector3f.YP.rotationDegrees(age * 2.0F % 360.0F));
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemTransforms.TransformType.GROUND, light,
                OverlayTexture.NO_OVERLAY, pose, buffers, (int) pedestal.getBlockPos().asLong());
        pose.popPose();
    }
}
