package com.villagegame.assets;

import com.villagegame.engine.Mesh;
import java.nio.IntBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.PointerBuffer;
import org.lwjgl.assimp.AIFace;
import org.lwjgl.assimp.AIMesh;
import org.lwjgl.assimp.AIScene;
import org.lwjgl.assimp.AIVector3D;

import static org.lwjgl.assimp.Assimp.aiGetErrorString;
import static org.lwjgl.assimp.Assimp.aiImportFile;
import static org.lwjgl.assimp.Assimp.aiProcess_GenSmoothNormals;
import static org.lwjgl.assimp.Assimp.aiProcess_ImproveCacheLocality;
import static org.lwjgl.assimp.Assimp.aiProcess_JoinIdenticalVertices;
import static org.lwjgl.assimp.Assimp.aiProcess_Triangulate;
import static org.lwjgl.assimp.Assimp.aiReleaseImport;

public final class AssimpModelLoader {
    private AssimpModelLoader() {
    }

    public static Mesh load(Path path) {
        AIScene scene = aiImportFile(path.toString(),
                aiProcess_Triangulate
                        | aiProcess_JoinIdenticalVertices
                        | aiProcess_GenSmoothNormals
                        | aiProcess_ImproveCacheLocality);

        if (scene == null) {
            throw new IllegalStateException(aiGetErrorString());
        }

        try {
            PointerBuffer meshPointers = scene.mMeshes();
            if (meshPointers == null || scene.mNumMeshes() == 0) {
                throw new IllegalStateException("Model has no meshes: " + path);
            }

            List<Float> vertexData = new ArrayList<>();
            List<Integer> indexData = new ArrayList<>();
            Bounds bounds = new Bounds();

            for (int meshIndex = 0; meshIndex < scene.mNumMeshes(); meshIndex++) {
                AIMesh mesh = AIMesh.create(meshPointers.get(meshIndex));
                appendMesh(mesh, vertexData, indexData, bounds);
            }

            normalize(vertexData, bounds);
            return new Mesh(toFloatArray(vertexData), toIntArray(indexData));
        } finally {
            aiReleaseImport(scene);
        }
    }

    private static void appendMesh(AIMesh mesh, List<Float> vertexData, List<Integer> indexData, Bounds bounds) {
        AIVector3D.Buffer positions = mesh.mVertices();
        AIVector3D.Buffer normals = mesh.mNormals();
        int vertexBase = vertexData.size() / 6;

        for (int i = 0; i < mesh.mNumVertices(); i++) {
            AIVector3D position = positions.get(i);
            AIVector3D normal = normals != null ? normals.get(i) : null;

            float x = position.x();
            float y = position.y();
            float z = position.z();
            bounds.include(x, y, z);

            vertexData.add(x);
            vertexData.add(y);
            vertexData.add(z);
            vertexData.add(normal != null ? normal.x() : 0.0f);
            vertexData.add(normal != null ? normal.y() : 1.0f);
            vertexData.add(normal != null ? normal.z() : 0.0f);
        }

        AIFace.Buffer faces = mesh.mFaces();
        for (int i = 0; i < mesh.mNumFaces(); i++) {
            AIFace face = faces.get(i);
            if (face.mNumIndices() != 3) {
                continue;
            }

            IntBuffer indices = face.mIndices();
            indexData.add(vertexBase + indices.get(0));
            indexData.add(vertexBase + indices.get(1));
            indexData.add(vertexBase + indices.get(2));
        }
    }

    private static void normalize(List<Float> vertexData, Bounds bounds) {
        float extent = Math.max(bounds.maxX - bounds.minX, Math.max(bounds.maxY - bounds.minY, bounds.maxZ - bounds.minZ));
        if (extent <= 0.0001f) {
            return;
        }

        float centerX = (bounds.minX + bounds.maxX) * 0.5f;
        float centerY = (bounds.minY + bounds.maxY) * 0.5f;
        float centerZ = (bounds.minZ + bounds.maxZ) * 0.5f;
        float invExtent = 1.0f / extent;

        for (int i = 0; i < vertexData.size(); i += 6) {
            vertexData.set(i, (vertexData.get(i) - centerX) * invExtent);
            vertexData.set(i + 1, (vertexData.get(i + 1) - centerY) * invExtent);
            vertexData.set(i + 2, (vertexData.get(i + 2) - centerZ) * invExtent);
        }
    }

    private static float[] toFloatArray(List<Float> values) {
        float[] result = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }
        return result;
    }

    private static int[] toIntArray(List<Integer> values) {
        int[] result = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }
        return result;
    }

    private static final class Bounds {
        private float minX = Float.POSITIVE_INFINITY;
        private float minY = Float.POSITIVE_INFINITY;
        private float minZ = Float.POSITIVE_INFINITY;
        private float maxX = Float.NEGATIVE_INFINITY;
        private float maxY = Float.NEGATIVE_INFINITY;
        private float maxZ = Float.NEGATIVE_INFINITY;

        private void include(float x, float y, float z) {
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
            maxZ = Math.max(maxZ, z);
        }
    }
}
