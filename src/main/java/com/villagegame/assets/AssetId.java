package com.villagegame.assets;

public enum AssetId {
    VILLAGE_GROUND("assets/models/environment/village_ground.obj", PrimitiveType.PLANE),
    TOWN_HALL("assets/models/buildings/town_hall.obj", PrimitiveType.BOX),
    COTTAGE_HOUSE("assets/models/buildings/cottage_house.obj", PrimitiveType.BOX),
    WORKSHOP("assets/models/buildings/workshop.obj", PrimitiveType.BOX),
    WELL("assets/models/buildings/well.obj", PrimitiveType.BOX),
    FIELD_PATCH("assets/models/buildings/field_patch.obj", PrimitiveType.PLANE),
    PALISADE_WALL("assets/models/defense/palisade_wall.obj", PrimitiveType.BOX),
    ARCHER_TOWER("assets/models/defense/archer_tower.obj", PrimitiveType.BOX),
    ARROW("assets/models/projectiles/arrow.obj", PrimitiveType.BOX),
    VILLAGER("assets/models/people/villager.obj", PrimitiveType.BOX),
    NIGHT_STALKER("assets/models/attackers/night_stalker.obj", PrimitiveType.BOX),
    STONE_BRUTE("assets/models/attackers/stone_brute.obj", PrimitiveType.BOX),
    COIN_CRATE("assets/models/props/coin_crate.obj", PrimitiveType.BOX);

    private final String path;
    private final PrimitiveType fallbackPrimitive;

    AssetId(String path, PrimitiveType fallbackPrimitive) {
        this.path = path;
        this.fallbackPrimitive = fallbackPrimitive;
    }

    public String path() {
        return path;
    }

    public PrimitiveType fallbackPrimitive() {
        return fallbackPrimitive;
    }
}
