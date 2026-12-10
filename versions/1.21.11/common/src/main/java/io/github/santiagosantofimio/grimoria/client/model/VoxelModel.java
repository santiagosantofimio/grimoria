package io.github.santiagosantofimio.grimoria.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VoxelModel extends EntityModel<VoxelRenderState> {

    private final VoxelMesh mesh;
    private final VoxelPose pose;

    private VoxelModel(ModelPart root, VoxelMesh mesh, VoxelPose pose) {
        super(root, RenderTypes::entityCutoutNoCull);
        this.mesh = mesh;
        this.pose = pose;
    }

    public static VoxelModel of(VoxelMesh mesh, VoxelPose pose, boolean glowOnly) {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        for (VoxelMesh.Part part : mesh.parts()) {
            parts.put(part.name, bake(part, glowOnly));
        }
        return new VoxelModel(new ModelPart(List.of(), parts), mesh, pose);
    }

    private static ModelPart bake(VoxelMesh.Part part, boolean glowOnly) {
        List<ModelPart.Cube> cubes = new ArrayList<>();
        for (VoxelMesh.Quad quad : part.quads) {
            if (glowOnly && !quad.glowing) {
                continue;
            }
            ModelPart.Vertex[] vertices = new ModelPart.Vertex[4];
            for (int i = 0; i < vertices.length; i++) {
                float[] values = quad.corners;
                int at = i * 5;
                vertices[i] = new ModelPart.Vertex(values[at] - part.pivotX, values[at + 1] - part.pivotY, values[at + 2] - part.pivotZ,
                        values[at + 3], values[at + 4]);
            }
            ModelPart.Cube cube = new ModelPart.Cube(0, 0, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, false, 1.0F, 1.0F,
                    EnumSet.of(Direction.UP));
            cube.polygons[0] = new ModelPart.Polygon(vertices, new Vector3f(quad.normalX, quad.normalY, quad.normalZ));
            cubes.add(cube);
        }
        ModelPart baked = new ModelPart(cubes, Map.of());
        baked.setInitialPose(PartPose.offset(part.pivotX, part.pivotY, part.pivotZ));
        baked.resetPose();
        return baked;
    }

    @Override
    public void setupAnim(VoxelRenderState state) {
        super.setupAnim(state);
        for (VoxelMesh.Part part : mesh.parts()) {
            part.xRot = 0.0F;
            part.yRot = 0.0F;
            part.zRot = 0.0F;
            part.lift = 0.0F;
            pose.apply(part, state.aggressive, state.walkAnimationPos, state.walkAnimationSpeed, state.ageInTicks, state.attackTime);
            ModelPart baked = root().getChild(part.name);
            baked.xRot = part.xRot;
            baked.yRot = part.yRot;
            baked.zRot = part.zRot;
            baked.y += part.lift;
        }
    }
}
