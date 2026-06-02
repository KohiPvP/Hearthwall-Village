package com.villagegame.world;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class Transform {
    private final Vector3f position = new Vector3f();
    private final Vector3f scale = new Vector3f(1.0f, 1.0f, 1.0f);
    private float rotationY;

    public Transform setPosition(float x, float y, float z) {
        position.set(x, y, z);
        return this;
    }

    public Transform setScale(float x, float y, float z) {
        scale.set(x, y, z);
        return this;
    }

    public Transform setRotationY(float rotationY) {
        this.rotationY = rotationY;
        return this;
    }

    public Matrix4f toMatrix(Matrix4f destination) {
        return destination.identity()
                .translate(position)
                .rotateY(rotationY)
                .scale(scale);
    }
}
