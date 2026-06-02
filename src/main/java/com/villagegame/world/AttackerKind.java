package com.villagegame.world;

import com.villagegame.assets.AssetId;
import org.joml.Vector3f;

public enum AttackerKind {
    STALKER(AssetId.NIGHT_STALKER, 24.0f, 2.0f, 4.5f, 0.65f, 1.20f, 0.65f, 0.33f, 0.08f, 0.14f),
    BRUTE(AssetId.STONE_BRUTE, 68.0f, 1.15f, 8.0f, 1.05f, 1.75f, 1.05f, 0.20f, 0.20f, 0.24f);

    private final AssetId asset;
    private final float health;
    private final float speed;
    private final float damagePerSecond;
    private final float scaleX;
    private final float scaleY;
    private final float scaleZ;
    private final float red;
    private final float green;
    private final float blue;

    AttackerKind(AssetId asset, float health, float speed, float damagePerSecond,
                 float scaleX, float scaleY, float scaleZ,
                 float red, float green, float blue) {
        this.asset = asset;
        this.health = health;
        this.speed = speed;
        this.damagePerSecond = damagePerSecond;
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.scaleZ = scaleZ;
        this.red = red;
        this.green = green;
        this.blue = blue;
    }

    public AssetId asset() {
        return asset;
    }

    public float health() {
        return health;
    }

    public float speed() {
        return speed;
    }

    public float damagePerSecond() {
        return damagePerSecond;
    }

    public float scaleX() {
        return scaleX;
    }

    public float scaleY() {
        return scaleY;
    }

    public float scaleZ() {
        return scaleZ;
    }

    public Vector3f color() {
        return new Vector3f(red, green, blue);
    }
}
