package com.villagegame.world;

import com.villagegame.assets.AssetId;
import org.joml.Vector3f;

public final class Resident {
    private final Vector3f home;
    private final RenderableInstance instance;
    private float walkPhase;

    public Resident(Vector3f home, float walkPhase) {
        this.home = new Vector3f(home);
        this.walkPhase = walkPhase;
        this.instance = new RenderableInstance(
                AssetId.VILLAGER,
                new Transform().setPosition(home.x, 0.45f, home.z).setScale(0.45f, 0.90f, 0.45f),
                new Vector3f(0.18f, 0.30f, 0.58f));
    }

    public void update(float dt, int index) {
        walkPhase += dt * (0.55f + index * 0.025f);
        float radius = 0.9f + (index % 3) * 0.25f;
        float x = home.x + (float) Math.cos(walkPhase) * radius;
        float z = home.z + (float) Math.sin(walkPhase * 0.8f) * radius;
        instance.transform()
                .setPosition(x, 0.45f, z)
                .setRotationY(walkPhase);
    }

    public RenderableInstance instance() {
        return instance;
    }
}
