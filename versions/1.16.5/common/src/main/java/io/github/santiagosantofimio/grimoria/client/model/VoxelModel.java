package io.github.santiagosantofimio.grimoria.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Mob;
import com.mojang.math.Vector3f;

public class VoxelModel<T extends Mob> extends EntityModel<T> {

    private static final float PIXEL = 1.0F / 16.0F;

    private final VoxelMesh mesh;
    private final VoxelPose pose;

    public VoxelModel(VoxelMesh mesh, VoxelPose pose) {
        this.mesh = mesh;
        this.pose = pose;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        for (VoxelMesh.Part part : mesh.parts()) {
            part.xRot = 0.0F;
            part.yRot = 0.0F;
            part.zRot = 0.0F;
            part.lift = 0.0F;
            pose.apply(part, entity.isAggressive(), limbSwing, limbSwingAmount, age, attackTime);
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
        emit(poseStack, consumer, light, overlay, red, green, blue, alpha, false);
    }

    public void renderGlow(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        emit(poseStack, consumer, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F, true);
    }

    private void emit(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha, boolean glowOnly) {
        for (VoxelMesh.Part part : mesh.parts()) {
            poseStack.pushPose();
            poseStack.translate(part.pivotX * PIXEL, (part.pivotY + part.lift) * PIXEL, part.pivotZ * PIXEL);
            poseStack.mulPose(Vector3f.ZP.rotation(part.zRot));
            poseStack.mulPose(Vector3f.YP.rotation(part.yRot));
            poseStack.mulPose(Vector3f.XP.rotation(part.xRot));
            poseStack.translate(-part.pivotX * PIXEL, -part.pivotY * PIXEL, -part.pivotZ * PIXEL);
            PoseStack.Pose last = poseStack.last();
            for (VoxelMesh.Quad quad : part.quads) {
                if (glowOnly && !quad.glowing) {
                    continue;
                }
                float[] values = quad.corners;
                for (int i = 0; i < values.length; i += 5) {
                    consumer.vertex(last.pose(), values[i] * PIXEL, values[i + 1] * PIXEL, values[i + 2] * PIXEL)
                            .color(red, green, blue, alpha)
                            .uv(values[i + 3], values[i + 4])
                            .overlayCoords(overlay)
                            .uv2(light)
                            .normal(last.normal(), quad.normalX, quad.normalY, quad.normalZ)
                            .endVertex();
                }
            }
            poseStack.popPose();
        }
    }
}
