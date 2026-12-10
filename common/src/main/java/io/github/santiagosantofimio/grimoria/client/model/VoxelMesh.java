package io.github.santiagosantofimio.grimoria.client.model;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

public final class VoxelMesh {

    private static final int CORNERS = 4;
    private static final int VALUES_PER_CORNER = 5;

    public static final class Quad {
        public final float[] corners = new float[CORNERS * VALUES_PER_CORNER];
        public float normalX;
        public float normalY;
        public float normalZ;
        public boolean glowing;
    }

    public static final class Part {
        public String name;
        public float pivotX;
        public float pivotY;
        public float pivotZ;
        public Quad[] quads;
        public float xRot;
        public float yRot;
        public float zRot;
        public float lift;
    }

    private final Part[] parts;
    private final boolean glowing;

    private VoxelMesh(Part[] parts, boolean glowing) {
        this.parts = parts;
        this.glowing = glowing;
    }

    public static VoxelMesh load(String name) {
        String path = "/assets/grimoria/voxel/" + name + ".bin";
        try (InputStream stream = VoxelMesh.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IOException("Missing mesh " + path);
            }
            return read(new DataInputStream(new BufferedInputStream(stream)));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static VoxelMesh read(DataInputStream input) throws IOException {
        Part[] parts = new Part[input.readInt()];
        boolean glowing = false;
        for (int p = 0; p < parts.length; p++) {
            Part part = new Part();
            part.name = input.readUTF();
            part.pivotX = input.readFloat();
            part.pivotY = input.readFloat();
            part.pivotZ = input.readFloat();
            part.quads = new Quad[input.readInt()];
            for (int q = 0; q < part.quads.length; q++) {
                Quad quad = new Quad();
                for (int i = 0; i < quad.corners.length; i++) {
                    quad.corners[i] = input.readFloat();
                }
                quad.normalX = input.readByte();
                quad.normalY = input.readByte();
                quad.normalZ = input.readByte();
                quad.glowing = input.readBoolean();
                glowing |= quad.glowing;
                part.quads[q] = quad;
            }
            parts[p] = part;
        }
        return new VoxelMesh(parts, glowing);
    }

    public Part[] parts() {
        return parts;
    }

    public boolean glowing() {
        return glowing;
    }
}
