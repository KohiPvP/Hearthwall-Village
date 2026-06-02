package com.villagegame.world;

import org.joml.Vector3f;

public final class Attacker {
    private final AttackerKind kind;
    private final Vector3f position;
    private final RenderableInstance instance;
    private float health;

    public Attacker(AttackerKind kind, Vector3f spawnPosition) {
        this.kind = kind;
        this.position = new Vector3f(spawnPosition);
        this.health = kind.health();
        this.instance = new RenderableInstance(
                kind.asset(),
                new Transform()
                        .setPosition(position.x, kind.scaleY() * 0.5f, position.z)
                        .setScale(kind.scaleX(), kind.scaleY(), kind.scaleZ()),
                kind.color());
    }

    public void moveToward(Vector3f target, float dt) {
        Vector3f direction = new Vector3f(target).sub(position);
        direction.y = 0.0f;
        float distance = direction.length();
        if (distance <= 0.0001f) {
            return;
        }

        direction.div(distance);
        position.add(direction.mul(kind.speed() * dt));
        instance.transform()
                .setPosition(position.x, kind.scaleY() * 0.5f, position.z)
                .setRotationY((float) Math.atan2(direction.x, direction.z));
    }

    public void damage(float amount) {
        health -= amount;
    }

    public boolean isAlive() {
        return health > 0.0f;
    }

    public float damagePerSecond() {
        return kind.damagePerSecond();
    }

    public Vector3f position() {
        return position;
    }

    public RenderableInstance instance() {
        return instance;
    }
}
