package com.villagegame.world;

public final class VillageEconomy {
    private float coins = 85.0f;
    private int equipment = 1;
    private float fenceIntegrity = 100.0f;
    private float villageCoreHealth = 100.0f;
    private int wave;

    public float coins() {
        return coins;
    }

    public void addCoins(float amount) {
        coins = Math.min(9999.0f, coins + amount);
    }

    public boolean spend(int amount) {
        if (coins < amount) {
            return false;
        }
        coins -= amount;
        return true;
    }

    public int equipment() {
        return equipment;
    }

    public void addEquipment(int amount) {
        equipment += amount;
    }

    public float fenceIntegrity() {
        return fenceIntegrity;
    }

    public void damageFence(float amount) {
        fenceIntegrity = Math.max(0.0f, fenceIntegrity - amount);
    }

    public void repairFence(float amount) {
        fenceIntegrity = Math.min(100.0f, fenceIntegrity + amount);
    }

    public float villageCoreHealth() {
        return villageCoreHealth;
    }

    public void damageVillage(float amount) {
        villageCoreHealth = Math.max(0.0f, villageCoreHealth - amount);
    }

    public int wave() {
        return wave;
    }

    public void nextWave() {
        wave++;
    }
}
