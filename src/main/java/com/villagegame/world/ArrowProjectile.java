package com.villagegame.world;

import com.villagegame.assets.AssetId;
import org.joml.Vector3f;

public final class ArrowProjectile {
    private static final float SPEED = 20.0f;
    private static final float HIT_DISTANCE = 0.45f;

    private final Vector3f position;
    private final Attacker target;
    private final float damage;
    private final RenderableInstance instance;
    private boolean expired;

    public ArrowProjectile(Vector3f startPosition, Attacker target, float damage) {
        this.position = new Vector3f(startPosition);
        this.target = target;
        this.damage = damage;
        this.instance = new RenderableInstance(
                AssetId.ARROW,
                new Transform()
                        .setPosition(position.x, position.y, position.z)
                        .setScale(0.10f, 0.10f, 0.75f),
                new Vector3f(0.68f, 0.54f, 0.30f));
    }

    public void update(float dt) {
        if (expired || !target.isAlive()) {
            expired = true;
            return;
        }

        Vector3f targetPosition = new Vector3f(target.position()).add(0.0f, 0.75f, 0.0f);
        Vector3f direction = targetPosition.sub(position);
        float distance = direction.length();

        if (distance <= HIT_DISTANCE || distance <= SPEED * dt) {
            target.damage(damage);
            expired = true;
            return;
        }

        direction.div(distance);
        position.add(new Vector3f(direction).mul(SPEED * dt));
        instance.transform()
                .setPosition(position.x, position.y, position.z)
                .setRotationY((float) Math.atan2(direction.x, direction.z));
    }

    public boolean expired() {
        return expired;
    }

    public RenderableInstance instance() {
        return instance;
    }
}
