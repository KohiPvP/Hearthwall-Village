package com.villagegame.engine;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_LAST;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.glfwGetKey;

public final class Input {
    private final boolean[] currentKeys = new boolean[GLFW_KEY_LAST + 1];
    private final boolean[] previousKeys = new boolean[GLFW_KEY_LAST + 1];

    public void update(long windowHandle) {
        System.arraycopy(currentKeys, 0, previousKeys, 0, currentKeys.length);
        for (int key = GLFW_KEY_SPACE; key < currentKeys.length; key++) {
            currentKeys[key] = glfwGetKey(windowHandle, key) == GLFW_PRESS;
        }
    }

    public boolean keyDown(int key) {
        return key >= 0 && key < currentKeys.length && currentKeys[key];
    }

    public boolean keyPressed(int key) {
        return key >= 0 && key < currentKeys.length && currentKeys[key] && !previousKeys[key];
    }
}
