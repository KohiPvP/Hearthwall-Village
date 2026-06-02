package com.villagegame.engine;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_A;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_D;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_E;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_Q;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_S;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_W;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_X;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_Z;

public final class Camera {
    private final Vector3f target = new Vector3f(0.0f, 0.0f, 0.0f);
    private float yawDegrees = 42.0f;
    private float pitchDegrees = 52.0f;
    private float distance = 28.0f;

    public void update(Input input, float dt) {
        float panSpeed = 12.0f * dt;
        float yaw = (float) Math.toRadians(yawDegrees);
        Vector3f forward = new Vector3f(-(float) Math.sin(yaw), 0.0f, -(float) Math.cos(yaw));
        Vector3f right = new Vector3f((float) Math.cos(yaw), 0.0f, -(float) Math.sin(yaw));

        if (input.keyDown(GLFW_KEY_W)) {
            target.add(new Vector3f(forward).mul(panSpeed));
        }
        if (input.keyDown(GLFW_KEY_S)) {
            target.sub(new Vector3f(forward).mul(panSpeed));
        }
        if (input.keyDown(GLFW_KEY_D)) {
            target.add(new Vector3f(right).mul(panSpeed));
        }
        if (input.keyDown(GLFW_KEY_A)) {
            target.sub(new Vector3f(right).mul(panSpeed));
        }
        if (input.keyDown(GLFW_KEY_Q)) {
            yawDegrees -= 90.0f * dt;
        }
        if (input.keyDown(GLFW_KEY_E)) {
            yawDegrees += 90.0f * dt;
        }
        if (input.keyDown(GLFW_KEY_Z)) {
            distance = Math.min(48.0f, distance + 18.0f * dt);
        }
        if (input.keyDown(GLFW_KEY_X)) {
            distance = Math.max(10.0f, distance - 18.0f * dt);
        }
    }

    public Matrix4f viewMatrix(Matrix4f destination) {
        float yaw = (float) Math.toRadians(yawDegrees);
        float pitch = (float) Math.toRadians(pitchDegrees);
        float horizontal = (float) Math.cos(pitch) * distance;
        Vector3f position = new Vector3f(
                target.x + (float) Math.sin(yaw) * horizontal,
                target.y + (float) Math.sin(pitch) * distance,
                target.z + (float) Math.cos(yaw) * horizontal);

        return destination.identity().lookAt(position, target, new Vector3f(0.0f, 1.0f, 0.0f));
    }
}
