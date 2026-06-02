package com.villagegame.assets;

import com.villagegame.engine.Mesh;
import com.villagegame.engine.PrimitiveMeshes;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public final class ModelRepository implements AutoCloseable {
    private final Map<AssetId, Mesh> meshes = new EnumMap<>(AssetId.class);

    private ModelRepository() {
    }

    public static ModelRepository loadAll() {
        ModelRepository repository = new ModelRepository();
        for (AssetId asset : AssetId.values()) {
            repository.meshes.put(asset, repository.loadOrFallback(asset));
        }
        return repository;
    }

    public Mesh mesh(AssetId asset) {
        Mesh mesh = meshes.get(asset);
        if (mesh == null) {
            throw new IllegalArgumentException("Missing mesh for " + asset);
        }
        return mesh;
    }

    private Mesh loadOrFallback(AssetId asset) {
        Path path = Path.of(asset.path());
        if (Files.exists(path)) {
            try {
                return AssimpModelLoader.load(path);
            } catch (RuntimeException ex) {
                System.err.println("Could not load model " + asset.path() + ": " + ex.getMessage());
            }
        }

        return switch (asset.fallbackPrimitive()) {
            case BOX -> PrimitiveMeshes.createBox();
            case PLANE -> PrimitiveMeshes.createPlane();
        };
    }

    @Override
    public void close() {
        for (Mesh mesh : meshes.values()) {
            mesh.close();
        }
        meshes.clear();
    }
}
