# Village Siege Prototype

Java 21 + LWJGL 3 + OpenGL prototype for a fenced village defense game.

## Run

```powershell
mvn compile exec:java
```

or:

```powershell
.\run.bat
```

## Controls

- `W/A/S/D`: pan camera
- `Q/E`: rotate camera
- `Z/X`: zoom
- `B`: buy a new resident and place another cottage slot
- `L`: buy an archer tower
- `T`: buy equipment
- `F`: repair the palisade wall
- `R`: force the next attack wave
- `Esc`: close

The in-game HUD shows coins and population. The window title still carries debug status for equipment, towers, fence integrity, village core health, wave, and the last action result.

## Referenced model assets

The prototype runs without these files by falling back to colored primitives. Later, add the files at these exact paths and the Assimp loader will use them:

- `assets/models/environment/village_ground.obj`
- `assets/models/buildings/town_hall.obj`
- `assets/models/buildings/cottage_house.obj`
- `assets/models/buildings/workshop.obj`
- `assets/models/buildings/well.obj`
- `assets/models/buildings/field_patch.obj`
- `assets/models/defense/palisade_wall.obj`
- `assets/models/defense/archer_tower.obj`
- `assets/models/projectiles/arrow.obj`
- `assets/models/people/villager.obj`
- `assets/models/attackers/night_stalker.obj`
- `assets/models/attackers/stone_brute.obj`
- `assets/models/props/coin_crate.obj`

Current loader notes:

- The fence is built by placing `assets/models/defense/palisade_wall.obj` repeatedly with touching segment bounds.
- OBJ is the intended first format, but Assimp can import many formats if the path extension is changed in `AssetId`.
- The loader normalizes meshes to fit roughly inside a unit cube; placement scale is controlled by game transforms.
- Texture/material rendering is intentionally deferred; the first prototype uses per-instance colors and lighting.
