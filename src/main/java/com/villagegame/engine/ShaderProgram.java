package com.villagegame.engine;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

import static org.lwjgl.opengl.GL20.GL_COMPILE_STATUS;
import static org.lwjgl.opengl.GL20.GL_FRAGMENT_SHADER;
import static org.lwjgl.opengl.GL20.GL_LINK_STATUS;
import static org.lwjgl.opengl.GL20.GL_VERTEX_SHADER;
import static org.lwjgl.opengl.GL20.glAttachShader;
import static org.lwjgl.opengl.GL20.glCompileShader;
import static org.lwjgl.opengl.GL20.glCreateProgram;
import static org.lwjgl.opengl.GL20.glCreateShader;
import static org.lwjgl.opengl.GL20.glDeleteProgram;
import static org.lwjgl.opengl.GL20.glDeleteShader;
import static org.lwjgl.opengl.GL20.glGetProgramInfoLog;
import static org.lwjgl.opengl.GL20.glGetProgrami;
import static org.lwjgl.opengl.GL20.glGetShaderInfoLog;
import static org.lwjgl.opengl.GL20.glGetShaderi;
import static org.lwjgl.opengl.GL20.glGetUniformLocation;
import static org.lwjgl.opengl.GL20.glLinkProgram;
import static org.lwjgl.opengl.GL20.glShaderSource;
import static org.lwjgl.opengl.GL20.glUniform3f;
import static org.lwjgl.opengl.GL20.glUniform2f;
import static org.lwjgl.opengl.GL20.glUniform4f;
import static org.lwjgl.opengl.GL20.glUniformMatrix4fv;
import static org.lwjgl.opengl.GL20.glUseProgram;

public final class ShaderProgram implements AutoCloseable {
    private final int programId;
    private final Map<String, Integer> uniformLocations = new HashMap<>();

    public ShaderProgram(String vertexShaderSource, String fragmentShaderSource) {
        int vertexShader = compile(GL_VERTEX_SHADER, vertexShaderSource);
        int fragmentShader = compile(GL_FRAGMENT_SHADER, fragmentShaderSource);
        programId = glCreateProgram();

        glAttachShader(programId, vertexShader);
        glAttachShader(programId, fragmentShader);
        glLinkProgram(programId);

        if (glGetProgrami(programId, GL_LINK_STATUS) == 0) {
            throw new IllegalStateException("Shader link failed: " + glGetProgramInfoLog(programId));
        }

        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
    }

    public void bind() {
        glUseProgram(programId);
    }

    public void setMatrix4f(String name, Matrix4f matrix) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buffer = stack.mallocFloat(16);
            matrix.get(buffer);
            glUniformMatrix4fv(uniformLocation(name), false, buffer);
        }
    }

    public void setVector3f(String name, Vector3f vector) {
        glUniform3f(uniformLocation(name), vector.x, vector.y, vector.z);
    }

    public void setVector2f(String name, float x, float y) {
        glUniform2f(uniformLocation(name), x, y);
    }

    public void setVector4f(String name, float x, float y, float z, float w) {
        glUniform4f(uniformLocation(name), x, y, z, w);
    }

    private int uniformLocation(String name) {
        return uniformLocations.computeIfAbsent(name, uniform -> {
            int location = glGetUniformLocation(programId, uniform);
            if (location < 0) {
                throw new IllegalArgumentException("Uniform not found: " + uniform);
            }
            return location;
        });
    }

    private static int compile(int type, String source) {
        int shaderId = glCreateShader(type);
        glShaderSource(shaderId, source);
        glCompileShader(shaderId);

        if (glGetShaderi(shaderId, GL_COMPILE_STATUS) == 0) {
            throw new IllegalStateException("Shader compile failed: " + glGetShaderInfoLog(shaderId));
        }

        return shaderId;
    }

    @Override
    public void close() {
        glUseProgram(0);
        glDeleteProgram(programId);
    }
}
