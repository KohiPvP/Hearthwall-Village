package com.villagegame.world;

import com.villagegame.assets.AssetId;
import java.util.List;
import org.joml.Vector3f;

public final class ArcherTower {
    private static final float RANGE = 13.0f;
    private static final float RELOAD_SECONDS = 1.15f;
    private static final float ARROW_DAMAGE = 18.0f;

    private final Vector3f position;
    private final RenderableInstance instance;
    private float reloadRemaining;

    public ArcherTower(Vector3f position, float initialReloadOffset) {
        this.position = new Vector3f(position);
        this.instance = new RenderableInstance(
                AssetId.ARCHER_TOWER,
                new Transform()
                        .setPosition(position.x, 1.35f, position.z)
                        .setScale(1.4f, 2.7f, 1.4f),
                new Vector3f(0.38f, 0.29f, 0.18f));
        this.reloadRemaining = initialReloadOffset;
    }

    public void update(List<Attacker> attackers, List<ArrowProjectile> arrows, float dt) {
        reloadRemaining = Math.max(0.0f, reloadRemaining - dt);
        if (reloadRemaining > 0.0f) {
            return;
        }

        Attacker target = findTarget(attackers);
        if (target == null) {
            return;
        }

        Vector3f direction = new Vector3f(target.position()).sub(position);
        instance.transform().setRotationY((float) Math.atan2(direction.x, direction.z));
        arrows.add(new ArrowProjectile(new Vector3f(position.x, 2.85f, position.z), target, ARROW_DAMAGE));
        reloadRemaining = RELOAD_SECONDS;
    }

    public RenderableInstance instance() {
        return instance;
    }

    private Attacker findTarget(List<Attacker> attackers) {
        Attacker best = null;
        float bestDistanceSquared = RANGE * RANGE;

        for (Attacker attacker : attackers) {
            if (!attacker.isAlive()) {
                continue;
            }

            float distanceSquared = attacker.position().distanceSquared(position);
            if (distanceSquared < bestDistanceSquared) {
                best = attacker;
                bestDistanceSquared = distanceSquared;
            }
        }

        return best;
    }
}
