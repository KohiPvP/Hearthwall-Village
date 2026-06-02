package com.villagegame.world;

import com.villagegame.assets.AssetId;
import org.joml.Vector3f;

public final class RenderableInstance {
    private final AssetId asset;
    private final Transform transform;
    private final Vector3f color;

    public RenderableInstance(AssetId asset, Transform transform, Vector3f color) {
        this.asset = asset;
        this.transform = transform;
        this.color = color;
    }

    public AssetId asset() {
        return asset;
    }

    public Transform transform() {
        return transform;
    }

    public Vector3f color() {
        return color;
    }
}
