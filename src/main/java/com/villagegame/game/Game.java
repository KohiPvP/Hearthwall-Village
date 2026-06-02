package com.villagegame.game;

import com.villagegame.assets.ModelRepository;
import com.villagegame.engine.Camera;
import com.villagegame.engine.Input;
import com.villagegame.engine.Renderer;
import com.villagegame.engine.Window;
import com.villagegame.world.GameWorld;

import static org.lwjgl.glfw.GLFW.glfwGetTime;

public final class Game {
    private Window window;
    private Renderer renderer;
    private Camera camera;
    private Input input;
    private GameWorld world;

    public void run() {
        try {
            init();
            loop();
        } finally {
            close();
        }
    }

    private void init() {
        window = new Window(1280, 720, "Village Siege Prototype");
        window.init();

        ModelRepository models = ModelRepository.loadAll();
        renderer = new Renderer(models);
        camera = new Camera();
        input = new Input();
        world = new GameWorld();
    }

    private void loop() {
        double lastTime = glfwGetTime();
        float titleTimer = 0.0f;
        int maxFrames = Integer.getInteger("prototype.maxFrames", -1);
        int frameCount = 0;

        while (!window.shouldClose()) {
            window.pollEvents();
            input.update(window.handle());

            double now = glfwGetTime();
            float dt = (float) Math.min(0.05, now - lastTime);
            lastTime = now;

            camera.update(input, dt);
            world.update(input, dt);

            renderer.render(
                    world.renderables(),
                    camera,
                    window.framebufferWidth(),
                    window.framebufferHeight(),
                    world.coinCount(),
                    world.populationCount());
            window.swapBuffers();

            titleTimer -= dt;
            if (titleTimer <= 0.0f) {
                window.setTitle(world.statusLine());
                titleTimer = 0.25f;
            }

            frameCount++;
            if (maxFrames > 0 && frameCount >= maxFrames) {
                window.requestClose();
            }
        }
    }

    private void close() {
        if (renderer != null) {
            renderer.close();
        }
        if (window != null) {
            window.close();
        }
    }
}
