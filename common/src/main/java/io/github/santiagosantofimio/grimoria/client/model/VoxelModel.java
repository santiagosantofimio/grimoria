package io.github.santiagosantofimio.grimoria.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Mob;
import org.joml.Quaternionf;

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
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        emit(poseStack, consumer, light, overlay, color, false);
    }

    public void renderGlow(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        emit(poseStack, consumer, light, overlay, -1, true);
    }

    private void emit(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color, boolean glowOnly) {
        for (VoxelMesh.Part part : mesh.parts()) {
            poseStack.pushPose();
            poseStack.translate(part.pivotX * PIXEL, (part.pivotY + part.lift) * PIXEL, part.pivotZ * PIXEL);
            poseStack.mulPose(new Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot));
            poseStack.translate(-part.pivotX * PIXEL, -part.pivotY * PIXEL, -part.pivotZ * PIXEL);
            PoseStack.Pose last = poseStack.last();
            for (VoxelMesh.Quad quad : part.quads) {
                if (glowOnly && !quad.glowing) {
                    continue;
                }
                float[] values = quad.corners;
                for (int i = 0; i < values.length; i += 5) {
                    consumer.addVertex(last, values[i] * PIXEL, values[i + 1] * PIXEL, values[i + 2] * PIXEL)
                            .setColor(color)
                            .setUv(values[i + 3], values[i + 4])
                            .setOverlay(overlay)
                            .setLight(light)
                            .setNormal(last, quad.normalX, quad.normalY, quad.normalZ);
                }
            }
            poseStack.popPose();
        }
    }
}
