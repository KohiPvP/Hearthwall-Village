package com.villagegame.world;

import com.villagegame.assets.AssetId;
import com.villagegame.engine.Input;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import org.joml.Vector3f;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_B;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_F;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_L;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_R;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_T;

public final class GameWorld {
    private static final float FENCE_HALF_SIZE = 11.0f;
    private static final float FENCE_SEGMENT_LENGTH = 2.0f;
    private static final float FENCE_HEIGHT = 1.45f;
    private static final float FENCE_THICKNESS = 0.35f;
    private static final float FENCE_HIT_RANGE = 1.05f;
    private static final float FENCE_DEFENSE_RANGE = 3.1f;
    private static final Vector3f VILLAGE_CORE = new Vector3f(0.0f, 0.0f, 0.0f);
    private static final Vector3f[] HOUSE_SLOTS = {
            new Vector3f(-4.8f, 0.0f, 4.3f),
            new Vector3f(4.8f, 0.0f, 4.3f),
            new Vector3f(-5.8f, 0.0f, -2.7f),
            new Vector3f(5.8f, 0.0f, -2.7f),
            new Vector3f(-2.4f, 0.0f, 7.0f),
            new Vector3f(2.4f, 0.0f, 7.0f),
            new Vector3f(-7.5f, 0.0f, 1.4f),
            new Vector3f(7.5f, 0.0f, 1.4f)
    };
    private static final Vector3f[] TOWER_SLOTS = {
            new Vector3f(-9.4f, 0.0f, -9.4f),
            new Vector3f(9.4f, 0.0f, -9.4f),
            new Vector3f(-9.4f, 0.0f, 9.4f),
            new Vector3f(9.4f, 0.0f, 9.4f),
            new Vector3f(0.0f, 0.0f, -9.6f),
            new Vector3f(0.0f, 0.0f, 9.6f),
            new Vector3f(-9.6f, 0.0f, 0.0f),
            new Vector3f(9.6f, 0.0f, 0.0f)
    };

    private final Random random = new Random(42);
    private final VillageEconomy economy = new VillageEconomy();
    private final List<RenderableInstance> scenery = new ArrayList<>();
    private final List<RenderableInstance> fenceSections = new ArrayList<>();
    private final List<ArcherTower> archerTowers = new ArrayList<>();
    private final List<ArrowProjectile> arrows = new ArrayList<>();
    private final List<Resident> residents = new ArrayList<>();
    private final List<Attacker> attackers = new ArrayList<>();
    private final List<RenderableInstance> scratchRenderables = new ArrayList<>();
    private int nextHouseSlot;
    private int nextTowerSlot;
    private float waveTimer = 8.0f;
    private boolean waveActive;
    private String message = "Ready";
    private float messageTimer;

    public GameWorld() {
        buildVillage();
        for (int i = 0; i < 5; i++) {
            addResident(false);
        }
    }

    public void update(Input input, float dt) {
        handleActions(input);
        updateMessage(dt);
        updateFenceColor();

        if (economy.villageCoreHealth() <= 0.0f) {
            return;
        }

        economy.addCoins(residents.size() * 0.65f * dt);

        waveTimer -= dt;
        if (waveTimer <= 0.0f && attackers.isEmpty()) {
            spawnWave();
        }

        for (int i = 0; i < residents.size(); i++) {
            residents.get(i).update(dt, i);
        }

        updateArcherTowers(dt);
        updateArrows(dt);
        updateAttackers(dt);
    }

    public List<RenderableInstance> renderables() {
        scratchRenderables.clear();
        scratchRenderables.addAll(scenery);
        for (Resident resident : residents) {
            scratchRenderables.add(resident.instance());
        }
        for (ArcherTower archerTower : archerTowers) {
            scratchRenderables.add(archerTower.instance());
        }
        for (ArrowProjectile arrow : arrows) {
            scratchRenderables.add(arrow.instance());
        }
        for (Attacker attacker : attackers) {
            scratchRenderables.add(attacker.instance());
        }
        return scratchRenderables;
    }

    public String statusLine() {
        return String.format(Locale.ROOT,
                "Village Siege Prototype | Coins %d | Pop %d | Gear %d | Towers %d | Fence %.0f%% | Core %.0f%% | Wave %d | %s | B resident, L tower, T gear, F repair, R wave",
                Math.round(economy.coins()),
                residents.size(),
                economy.equipment(),
                archerTowers.size(),
                economy.fenceIntegrity(),
                economy.villageCoreHealth(),
                economy.wave(),
                message);
    }

    public int coinCount() {
        return Math.round(economy.coins());
    }

    public int populationCount() {
        return residents.size();
    }

    private void handleActions(Input input) {
        if (input.keyPressed(GLFW_KEY_B)) {
            int cost = residentCost();
            if (economy.spend(cost)) {
                addHouseIfPossible();
                addResident(true);
                setMessage("Resident joined (-" + cost + ")");
            } else {
                setMessage("Need " + cost + " coins for resident");
            }
        }

        if (input.keyPressed(GLFW_KEY_T)) {
            int cost = 20 + economy.equipment() * 8;
            if (economy.spend(cost)) {
                economy.addEquipment(1);
                setMessage("Equipment bought (-" + cost + ")");
            } else {
                setMessage("Need " + cost + " coins for equipment");
            }
        }

        if (input.keyPressed(GLFW_KEY_L)) {
            int cost = towerCost();
            if (nextTowerSlot >= TOWER_SLOTS.length) {
                setMessage("All tower slots are occupied");
            } else if (economy.spend(cost)) {
                addArcherTower(0.0f);
                setMessage("Archer tower built (-" + cost + ")");
            } else {
                setMessage("Need " + cost + " coins for tower");
            }
        }

        if (input.keyPressed(GLFW_KEY_F)) {
            if (economy.fenceIntegrity() >= 100.0f) {
                setMessage("Fence already repaired");
                return;
            }

            if (economy.spend(15)) {
                economy.repairFence(35.0f);
                setMessage("Fence repaired (-15)");
            } else {
                setMessage("Need 15 coins for repair");
            }
        }

        if (input.keyPressed(GLFW_KEY_R)) {
            spawnWave();
        }
    }

    private void updateAttackers(float dt) {
        boolean fenceStanding = economy.fenceIntegrity() > 0.0f;
        float defenseDps = 0.9f + residents.size() * 0.33f + economy.equipment() * 0.75f;
        int fightingTargets = 0;

        for (Attacker attacker : attackers) {
            if (!attacker.isAlive()) {
                continue;
            }

            if (canDefendersReach(attacker, fenceStanding)) {
                fightingTargets++;
            }
        }

        for (Attacker attacker : attackers) {
            if (!attacker.isAlive()) {
                continue;
            }

            boolean atCore = attacker.position().distance(VILLAGE_CORE) < 1.65f;

            if (fenceStanding && !isInsideFence(attacker.position())) {
                Vector3f fenceTarget = closestFencePoint(attacker.position());
                if (attacker.position().distance(fenceTarget) <= FENCE_HIT_RANGE) {
                    economy.damageFence(attacker.damagePerSecond() * dt);
                } else {
                    attacker.moveToward(fenceTarget, dt);
                }
            } else if (atCore) {
                economy.damageVillage(attacker.damagePerSecond() * dt);
            } else {
                attacker.moveToward(VILLAGE_CORE, dt);
            }

            if (canDefendersReach(attacker, fenceStanding) && fightingTargets > 0) {
                attacker.damage(defenseDps * dt / fightingTargets);
            }
        }

        int defeated = 0;
        Iterator<Attacker> iterator = attackers.iterator();
        while (iterator.hasNext()) {
            Attacker attacker = iterator.next();
            if (!attacker.isAlive()) {
                defeated++;
                iterator.remove();
            }
        }

        if (defeated > 0) {
            economy.addCoins(defeated * (7.0f + economy.wave() * 1.5f));
        }

        if (waveActive && attackers.isEmpty()) {
            waveActive = false;
            waveTimer = 14.0f;
            economy.addCoins(18.0f + economy.wave() * 4.0f);
            setMessage("Wave cleared");
        }
    }

    private void spawnWave() {
        economy.nextWave();
        waveActive = true;
        waveTimer = 30.0f;
        int count = 3 + economy.wave() * 2;

        for (int i = 0; i < count; i++) {
            AttackerKind kind = (economy.wave() >= 3 && i % 4 == 0) ? AttackerKind.BRUTE : AttackerKind.STALKER;
            attackers.add(new Attacker(kind, randomSpawnPoint()));
        }

        setMessage("Wave " + economy.wave() + " incoming");
    }

    private void buildVillage() {
        scenery.add(new RenderableInstance(
                AssetId.VILLAGE_GROUND,
                new Transform().setPosition(0.0f, -0.02f, 0.0f).setScale(52.0f, 1.0f, 52.0f),
                new Vector3f(0.33f, 0.55f, 0.30f)));

        buildFence();
        addArcherTower(0.15f);
        addArcherTower(0.70f);
        addArcherTower(0.40f);
        addArcherTower(0.95f);

        addScenery(AssetId.TOWN_HALL, 0.0f, 0.0f, 3.3f, 2.5f, 3.3f, 0.0f, new Vector3f(0.58f, 0.45f, 0.32f));
        addScenery(AssetId.WORKSHOP, -3.7f, -5.6f, 2.8f, 1.8f, 2.4f, 0.2f, new Vector3f(0.48f, 0.39f, 0.35f));
        addScenery(AssetId.WELL, 3.8f, -5.3f, 1.2f, 1.0f, 1.2f, 0.0f, new Vector3f(0.42f, 0.46f, 0.50f));
        addScenery(AssetId.COIN_CRATE, 1.8f, -2.8f, 0.9f, 0.7f, 0.9f, 0.0f, new Vector3f(0.72f, 0.56f, 0.20f));

        addField(-7.0f, 7.7f);
        addField(7.0f, 7.7f);

        for (int i = 0; i < 3; i++) {
            addHouseIfPossible();
        }
    }

    private void buildFence() {
        int segmentCount = Math.round(FENCE_HALF_SIZE * 2.0f / FENCE_SEGMENT_LENGTH);
        for (int i = 0; i < segmentCount; i++) {
            float x = -FENCE_HALF_SIZE + FENCE_SEGMENT_LENGTH * 0.5f + i * FENCE_SEGMENT_LENGTH;
            addFenceSection(x, FENCE_HALF_SIZE, 0.0f);
            addFenceSection(x, -FENCE_HALF_SIZE, 0.0f);
        }

        for (int i = 0; i < segmentCount; i++) {
            float z = -FENCE_HALF_SIZE + FENCE_SEGMENT_LENGTH * 0.5f + i * FENCE_SEGMENT_LENGTH;
            addFenceSection(-FENCE_HALF_SIZE, z, (float) Math.toRadians(90.0f));
            addFenceSection(FENCE_HALF_SIZE, z, (float) Math.toRadians(90.0f));
        }
    }

    private void addFenceSection(float x, float z, float rotationY) {
        RenderableInstance section = addScenery(
                AssetId.PALISADE_WALL,
                x,
                z,
                FENCE_SEGMENT_LENGTH,
                FENCE_HEIGHT,
                FENCE_THICKNESS,
                rotationY,
                fenceColor());
        fenceSections.add(section);
    }

    private void addField(float x, float z) {
        scenery.add(new RenderableInstance(
                AssetId.FIELD_PATCH,
                new Transform().setPosition(x, 0.01f, z).setScale(4.2f, 1.0f, 2.4f),
                new Vector3f(0.54f, 0.62f, 0.25f)));
    }

    private RenderableInstance addScenery(AssetId asset, float x, float z,
                                          float sx, float sy, float sz,
                                          float rotationY, Vector3f color) {
        RenderableInstance instance = new RenderableInstance(
                asset,
                new Transform()
                        .setPosition(x, sy * 0.5f, z)
                        .setScale(sx, sy, sz)
                        .setRotationY(rotationY),
                color);
        scenery.add(instance);
        return instance;
    }

    private void addHouseIfPossible() {
        if (nextHouseSlot >= HOUSE_SLOTS.length) {
            return;
        }

        Vector3f slot = HOUSE_SLOTS[nextHouseSlot++];
        addScenery(AssetId.COTTAGE_HOUSE, slot.x, slot.z, 2.5f, 1.65f, 2.2f, 0.15f * nextHouseSlot, new Vector3f(0.50f, 0.37f, 0.27f));
    }

    private void addArcherTower(float initialReloadOffset) {
        if (nextTowerSlot >= TOWER_SLOTS.length) {
            return;
        }

        archerTowers.add(new ArcherTower(TOWER_SLOTS[nextTowerSlot++], initialReloadOffset));
    }

    private void addResident(boolean nearNewestHouse) {
        Vector3f home;
        if (nearNewestHouse && nextHouseSlot > 0) {
            home = HOUSE_SLOTS[nextHouseSlot - 1];
        } else {
            home = HOUSE_SLOTS[random.nextInt(Math.max(1, Math.min(nextHouseSlot, HOUSE_SLOTS.length)))];
        }
        residents.add(new Resident(home, random.nextFloat() * (float) Math.PI * 2.0f));
    }

    private Vector3f fenceColor() {
        return new Vector3f(0.35f, 0.23f, 0.12f);
    }

    private void updateFenceColor() {
        float integrity = economy.fenceIntegrity() / 100.0f;
        for (RenderableInstance section : fenceSections) {
            section.color().set(
                    0.35f + (1.0f - integrity) * 0.45f,
                    0.23f * integrity,
                    0.12f * integrity);
        }
    }

    private boolean canDefendersReach(Attacker attacker, boolean fenceStanding) {
        if (fenceStanding && !isInsideFence(attacker.position())) {
            return attacker.position().distance(closestFencePoint(attacker.position())) < FENCE_DEFENSE_RANGE;
        }
        return attacker.position().distance(VILLAGE_CORE) < 7.0f;
    }

    private Vector3f randomSpawnPoint() {
        float distance = FENCE_HALF_SIZE + 7.0f + random.nextFloat() * 8.0f;
        float offset = -FENCE_HALF_SIZE + random.nextFloat() * FENCE_HALF_SIZE * 2.0f;

        return switch (random.nextInt(4)) {
            case 0 -> new Vector3f(offset, 0.0f, -distance);
            case 1 -> new Vector3f(offset, 0.0f, distance);
            case 2 -> new Vector3f(-distance, 0.0f, offset);
            default -> new Vector3f(distance, 0.0f, offset);
        };
    }

    private Vector3f closestFencePoint(Vector3f position) {
        float clampedX = clamp(position.x, -FENCE_HALF_SIZE, FENCE_HALF_SIZE);
        float clampedZ = clamp(position.z, -FENCE_HALF_SIZE, FENCE_HALF_SIZE);
        float distanceToWest = Math.abs(position.x + FENCE_HALF_SIZE);
        float distanceToEast = Math.abs(position.x - FENCE_HALF_SIZE);
        float distanceToSouth = Math.abs(position.z + FENCE_HALF_SIZE);
        float distanceToNorth = Math.abs(position.z - FENCE_HALF_SIZE);
        float nearestVertical = Math.min(distanceToWest, distanceToEast);
        float nearestHorizontal = Math.min(distanceToSouth, distanceToNorth);

        if (nearestVertical < nearestHorizontal) {
            return new Vector3f(distanceToWest < distanceToEast ? -FENCE_HALF_SIZE : FENCE_HALF_SIZE, 0.0f, clampedZ);
        }

        return new Vector3f(clampedX, 0.0f, distanceToSouth < distanceToNorth ? -FENCE_HALF_SIZE : FENCE_HALF_SIZE);
    }

    private boolean isInsideFence(Vector3f position) {
        float innerLimit = FENCE_HALF_SIZE - FENCE_THICKNESS;
        return Math.abs(position.x) < innerLimit && Math.abs(position.z) < innerLimit;
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private void updateArcherTowers(float dt) {
        for (ArcherTower archerTower : archerTowers) {
            archerTower.update(attackers, arrows, dt);
        }
    }

    private void updateArrows(float dt) {
        Iterator<ArrowProjectile> iterator = arrows.iterator();
        while (iterator.hasNext()) {
            ArrowProjectile arrow = iterator.next();
            arrow.update(dt);
            if (arrow.expired()) {
                iterator.remove();
            }
        }
    }

    private int residentCost() {
        return 30 + residents.size() * 5;
    }

    private int towerCost() {
        return 70 + archerTowers.size() * 25;
    }

    private void setMessage(String message) {
        this.message = message;
        messageTimer = 4.0f;
    }

    private void updateMessage(float dt) {
        if (messageTimer <= 0.0f) {
            message = "Ready";
            return;
        }

        messageTimer -= dt;
    }
}
