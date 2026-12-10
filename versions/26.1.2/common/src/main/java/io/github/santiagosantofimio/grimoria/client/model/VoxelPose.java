package io.github.santiagosantofimio.grimoria.client.model;

public interface VoxelPose {

    void apply(VoxelMesh.Part part, boolean aggressive, float limbSwing, float limbSwingAmount, float age, float attackTime);
}
