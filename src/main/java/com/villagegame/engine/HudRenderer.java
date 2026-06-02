package com.villagegame.engine;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.BufferUtils;

import static org.lwjgl.opengl.GL11.GL_BLEND;
import static org.lwjgl.opengl.GL11.GL_CULL_FACE;
import static org.lwjgl.opengl.GL11.GL_DEPTH_TEST;
import static org.lwjgl.opengl.GL11.GL_FLOAT;
import static org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.GL_SRC_ALPHA;
import static org.lwjgl.opengl.GL11.GL_TRIANGLES;
import static org.lwjgl.opengl.GL11.glBlendFunc;
import static org.lwjgl.opengl.GL11.glDisable;
import static org.lwjgl.opengl.GL11.glDrawArrays;
import static org.lwjgl.opengl.GL11.glEnable;
import static org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER;
import static org.lwjgl.opengl.GL15.GL_DYNAMIC_DRAW;
import static org.lwjgl.opengl.GL15.glBindBuffer;
import static org.lwjgl.opengl.GL15.glBufferData;
import static org.lwjgl.opengl.GL15.glDeleteBuffers;
import static org.lwjgl.opengl.GL15.glGenBuffers;
import static org.lwjgl.opengl.GL20.glDisableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glEnableVertexAttribArray;
import static org.lwjgl.opengl.GL20.glVertexAttribPointer;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glDeleteVertexArrays;
import static org.lwjgl.opengl.GL30.glGenVertexArrays;

public final class HudRenderer implements AutoCloseable {
    private static final String VERTEX_SHADER = """
            #version 330 core

            layout (location = 0) in vec2 aPosition;

            uniform vec2 uViewport;

            void main() {
                vec2 clip = vec2(
                    aPosition.x / uViewport.x * 2.0 - 1.0,
                    1.0 - aPosition.y / uViewport.y * 2.0
                );
                gl_Position = vec4(clip, 0.0, 1.0);
            }
            """;

    private static final String FRAGMENT_SHADER = """
            #version 330 core

            uniform vec4 uColor;

            out vec4 fragColor;

            void main() {
                fragColor = uColor;
            }
            """;

    private final ShaderProgram shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
    private final int vaoId;
    private final int vboId;

    public HudRenderer() {
        vaoId = glGenVertexArrays();
        vboId = glGenBuffers();

        glBindVertexArray(vaoId);
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 2 * Float.BYTES, 0L);
        glBindVertexArray(0);
    }

    public void render(int framebufferWidth, int framebufferHeight, int coins, int population) {
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        shader.bind();
        shader.setVector2f("uViewport", framebufferWidth, framebufferHeight);

        drawRect(16.0f, 16.0f, 282.0f, 86.0f, 0.04f, 0.06f, 0.07f, 0.68f);
        drawText("COIN " + coins, 28.0f, 28.0f, 4.0f, 0.95f, 0.78f, 0.28f, 1.0f);
        drawText("POPULATION " + population, 28.0f, 60.0f, 3.0f, 0.86f, 0.92f, 0.88f, 1.0f);

        glDisable(GL_BLEND);
        glEnable(GL_CULL_FACE);
        glEnable(GL_DEPTH_TEST);
    }

    private void drawText(String text, float x, float y, float pixelSize, float red, float green, float blue, float alpha) {
        List<Float> vertices = new ArrayList<>();
        float cursorX = x;

        for (int i = 0; i < text.length(); i++) {
            char character = Character.toUpperCase(text.charAt(i));
            if (character == ' ') {
                cursorX += pixelSize * 4.0f;
                continue;
            }

            String[] glyph = glyph(character);
            for (int row = 0; row < glyph.length; row++) {
                String line = glyph[row];
                for (int column = 0; column < line.length(); column++) {
                    if (line.charAt(column) == '1') {
                        float x0 = cursorX + column * pixelSize;
                        float y0 = y + row * pixelSize;
                        emitRect(vertices, x0, y0, pixelSize, pixelSize);
                    }
                }
            }
            cursorX += pixelSize * 6.0f;
        }

        drawVertices(vertices, red, green, blue, alpha);
    }

    private void drawRect(float x, float y, float width, float height, float red, float green, float blue, float alpha) {
        List<Float> vertices = new ArrayList<>();
        emitRect(vertices, x, y, width, height);
        drawVertices(vertices, red, green, blue, alpha);
    }

    private void drawVertices(List<Float> vertices, float red, float green, float blue, float alpha) {
        if (vertices.isEmpty()) {
            return;
        }

        FloatBuffer buffer = BufferUtils.createFloatBuffer(vertices.size());
        for (Float vertex : vertices) {
            buffer.put(vertex);
        }
        buffer.flip();

        shader.setVector4f("uColor", red, green, blue, alpha);
        glBindVertexArray(vaoId);
        glBindBuffer(GL_ARRAY_BUFFER, vboId);
        glBufferData(GL_ARRAY_BUFFER, buffer, GL_DYNAMIC_DRAW);
        glDrawArrays(GL_TRIANGLES, 0, vertices.size() / 2);
        glBindVertexArray(0);
    }

    private void emitRect(List<Float> vertices, float x, float y, float width, float height) {
        float x1 = x + width;
        float y1 = y + height;

        vertices.add(x);
        vertices.add(y);
        vertices.add(x1);
        vertices.add(y);
        vertices.add(x1);
        vertices.add(y1);

        vertices.add(x1);
        vertices.add(y1);
        vertices.add(x);
        vertices.add(y1);
        vertices.add(x);
        vertices.add(y);
    }

    private String[] glyph(char character) {
        return switch (character) {
            case '0' -> new String[]{"01110", "10001", "10011", "10101", "11001", "10001", "01110"};
            case '1' -> new String[]{"00100", "01100", "00100", "00100", "00100", "00100", "01110"};
            case '2' -> new String[]{"01110", "10001", "00001", "00010", "00100", "01000", "11111"};
            case '3' -> new String[]{"11110", "00001", "00001", "01110", "00001", "00001", "11110"};
            case '4' -> new String[]{"00010", "00110", "01010", "10010", "11111", "00010", "00010"};
            case '5' -> new String[]{"11111", "10000", "10000", "11110", "00001", "00001", "11110"};
            case '6' -> new String[]{"01110", "10000", "10000", "11110", "10001", "10001", "01110"};
            case '7' -> new String[]{"11111", "00001", "00010", "00100", "01000", "01000", "01000"};
            case '8' -> new String[]{"01110", "10001", "10001", "01110", "10001", "10001", "01110"};
            case '9' -> new String[]{"01110", "10001", "10001", "01111", "00001", "00001", "01110"};
            case 'A' -> new String[]{"01110", "10001", "10001", "11111", "10001", "10001", "10001"};
            case 'C' -> new String[]{"01111", "10000", "10000", "10000", "10000", "10000", "01111"};
            case 'I' -> new String[]{"11111", "00100", "00100", "00100", "00100", "00100", "11111"};
            case 'L' -> new String[]{"10000", "10000", "10000", "10000", "10000", "10000", "11111"};
            case 'N' -> new String[]{"10001", "11001", "10101", "10011", "10001", "10001", "10001"};
            case 'O' -> new String[]{"01110", "10001", "10001", "10001", "10001", "10001", "01110"};
            case 'P' -> new String[]{"11110", "10001", "10001", "11110", "10000", "10000", "10000"};
            case 'T' -> new String[]{"11111", "00100", "00100", "00100", "00100", "00100", "00100"};
            case 'U' -> new String[]{"10001", "10001", "10001", "10001", "10001", "10001", "01110"};
            default -> new String[]{"00000", "00000", "00000", "00000", "00000", "00000", "00000"};
        };
    }

    @Override
    public void close() {
        glBindVertexArray(vaoId);
        glDisableVertexAttribArray(0);
        glBindVertexArray(0);
        glDeleteBuffers(vboId);
        glDeleteVertexArrays(vaoId);
        shader.close();
    }
}
