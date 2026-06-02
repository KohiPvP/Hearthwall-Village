package com.villagegame.engine;

import com.villagegame.assets.ModelRepository;
import com.villagegame.world.RenderableInstance;
import java.util.List;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT;
import static org.lwjgl.opengl.GL11.glClear;
import static org.lwjgl.opengl.GL11.glClearColor;
import static org.lwjgl.opengl.GL11.glViewport;

public final class Renderer implements AutoCloseable {
    private static final String VERTEX_SHADER = """
            #version 330 core

            layout (location = 0) in vec3 aPosition;
            layout (location = 1) in vec3 aNormal;

            uniform mat4 uProjection;
            uniform mat4 uView;
            uniform mat4 uModel;

            out vec3 vNormal;

            void main() {
                vec4 worldPosition = uModel * vec4(aPosition, 1.0);
                vNormal = mat3(transpose(inverse(uModel))) * aNormal;
                gl_Position = uProjection * uView * worldPosition;
            }
            """;

    private static final String FRAGMENT_SHADER = """
            #version 330 core

            in vec3 vNormal;

            uniform vec3 uColor;
            uniform vec3 uLightDirection;

            out vec4 fragColor;

            void main() {
                vec3 normal = normalize(vNormal);
                float diffuse = max(dot(normal, normalize(-uLightDirection)), 0.0);
                vec3 color = uColor * (0.35 + diffuse * 0.65);
                fragColor = vec4(color, 1.0);
            }
            """;

    private final ModelRepository models;
    private final ShaderProgram shader;
    private final HudRenderer hudRenderer;
    private final Matrix4f projection = new Matrix4f();
    private final Matrix4f view = new Matrix4f();
    private final Matrix4f model = new Matrix4f();
    private final Vector3f lightDirection = new Vector3f(-0.45f, -1.0f, -0.35f);

    public Renderer(ModelRepository models) {
        this.models = models;
        this.shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
        this.hudRenderer = new HudRenderer();
        glClearColor(0.55f, 0.72f, 0.92f, 1.0f);
    }

    public void render(List<RenderableInstance> instances, Camera camera, int framebufferWidth, int framebufferHeight,
                       int coins, int population) {
        int width = Math.max(1, framebufferWidth);
        int height = Math.max(1, framebufferHeight);

        glViewport(0, 0, width, height);
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        projection.identity().perspective((float) Math.toRadians(55.0f), width / (float) height, 0.1f, 160.0f);
        camera.viewMatrix(view);

        shader.bind();
        shader.setMatrix4f("uProjection", projection);
        shader.setMatrix4f("uView", view);
        shader.setVector3f("uLightDirection", lightDirection);

        for (RenderableInstance instance : instances) {
            instance.transform().toMatrix(model);
            shader.setMatrix4f("uModel", model);
            shader.setVector3f("uColor", instance.color());
            models.mesh(instance.asset()).render();
        }

        hudRenderer.render(width, height, coins, population);
    }

    @Override
    public void close() {
        hudRenderer.close();
        shader.close();
        models.close();
    }
}
