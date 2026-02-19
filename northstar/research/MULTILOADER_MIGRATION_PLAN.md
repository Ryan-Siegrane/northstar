# Loot & Explore - Multiloader Migration Plan

## Current Status Analysis

### What We Have (Updated Feb 2, 2026)
- **NeoForge 1.21.1 Port**: MOSTLY WORKING ✅
  - Mod loads successfully
  - Blocks and items register properly
  - **Structures are spawning** - Verified with `/locate`:
    - ✅ `plains_inn` - Working
    - ✅ `cold_monster_rooms` - Working
    - ✅ `frostmonarch_temple` - Working
    - ✅ `skeleton_quest` tag - Working
    - ✅ `pillager_quest` tag - Working
  - Some trial spawner loot tables disabled (use potions not registered)
  - Entity-dependent structures disabled (glacial_tomb, glaze_tower)

- **Original Fabric 1.21.1**: Located in `research/Loot-N-Explore-1.21.1/`
  - Full working mod with all features
  - Uses Fabric API, Fabric Loader 0.16.9
  - Has entities, effects, all worldgen features

### Blocks Registered (NeoForge)
- `innkeeper_shelf` - InnkeeperShelfBlock
- `blue_ice_bricks` - Block
- `cracked_blue_ice_bricks` - Block  
- `blue_ice_brick_slab` - SlabBlock
- `blue_ice_brick_wall` - WallBlock
- `blue_ice_brick_stairs` - StairBlock ✅ (newly added)
- `frozen_soul_block` - Block
- `monarchs_crown` - MonarchsCrownBlock ✅ (newly added, placeholder)
- `frozen_chain` - FrozenChainBlock
- `soulfrost_lantern` - LanternBlock
- `frost_bloom` - FrostbloomBlock

### Items Registered (NeoForge)
- `glaze_rod`
- `frozen_key`
- `monarchs_key`
- `frozen_soul`
- `frostmonarch_upgrade_smithing_template`
- `frostball`

### Issues Found During NeoForge Port

1. **Missing Entity Registrations**
   - `frost_haunt` entity not registered
   - `glaze` entity not registered
   - Entity classes exist but are disabled (complex AI goals need porting)

2. **Missing Item Registrations**
   - `frostball` item not registered
   - Recipe references it causing loading errors

3. **Structure Dependencies**
   - `glacial_tomb.json` references `frost_haunt` entity
   - `glaze_tower.json` references `glaze` entity
   - Both structures disabled, along with `dungeons.json` structure_set

4. **Recipe Issues**
   - `frostball.json` recipe disabled (references unregistered item)

---

## Multiloader Architecture Plan

### Project Structure

```
Loot-N-Explore-Multiloader/
├── build.gradle                    # Root build file
├── settings.gradle                 # Multi-project settings
├── gradle.properties               # Shared properties
│
├── common/                         # Shared code module
│   ├── build.gradle
│   └── src/main/java/
│       └── more_rpg_loot/
│           ├── RPGLootCommon.java  # Shared initialization
│           ├── blocks/             # Block definitions (platform-agnostic)
│           ├── config/             # Configuration classes
│           ├── effects/            # Effect definitions
│           ├── entity/             # Entity classes (with platform abstraction)
│           ├── item/               # Item definitions
│           ├── sounds/             # Sound definitions
│           ├── util/               # Utility classes
│           ├── worldgen/           # Worldgen classes
│           └── platform/           # Platform abstraction interfaces
│               └── Services.java   # Service loader for platform implementations
│
├── fabric/                         # Fabric-specific module
│   ├── build.gradle
│   └── src/main/
│       ├── java/
│       │   └── more_rpg_loot/
│       │       ├── RPGLootFabric.java    # Fabric entry point
│       │       ├── platform/
│       │       │   └── FabricPlatform.java  # Fabric implementations
│       │       └── mixin/                 # Fabric mixins
│       └── resources/
│           ├── fabric.mod.json
│           ├── rpg-loot.mixins.json
│           └── assets/data/...           # Fabric-specific resources
│
├── neoforge/                       # NeoForge-specific module
│   ├── build.gradle
│   └── src/main/
│       ├── java/
│       │   └── more_rpg_loot/
│       │       ├── RPGLootNeoForge.java  # NeoForge entry point
│       │       ├── platform/
│       │       │   └── NeoForgePlatform.java  # NeoForge implementations
│       │       └── mixin/                 # NeoForge mixins (if any)
│       └── resources/
│           ├── META-INF/neoforge.mods.toml
│           └── assets/data/...           # NeoForge-specific resources
│
└── shared-resources/               # Resources shared between loaders
    └── data/
        └── loot_n_explore/
            ├── structure/          # NBT structure files
            ├── worldgen/           # Worldgen JSON files
            ├── recipe/             # Recipe files
            ├── loot_table/         # Loot tables
            └── tags/               # Tags
```

### Platform Abstraction Layer

Create interfaces for platform-specific functionality:

```java
// common/src/main/java/more_rpg_loot/platform/IPlatformHelper.java
public interface IPlatformHelper {
    String getPlatformName();
    boolean isModLoaded(String modId);
    boolean isDevelopmentEnvironment();
    
    // Registry helpers
    <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block);
    <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item);
    <T extends MobEffect> Supplier<T> registerEffect(String name, Supplier<T> effect);
    <T extends EntityType<?>> Supplier<T> registerEntity(String name, Supplier<T> entity);
}
```

### Build System

**Root build.gradle**:
```gradle
plugins {
    id 'architectury-plugin' version '3.4-SNAPSHOT'
    id 'dev.architectury.loom' version '1.6-SNAPSHOT' apply false
}

architectury {
    minecraft = rootProject.minecraft_version
}

subprojects {
    apply plugin: 'dev.architectury.loom'
    // Common configuration
}
```

**Or Manual Multi-Project** (without Architectury):
- Use Gradle composite builds
- Each module has its own build.gradle
- Common module is compiled as a library
- Fabric/NeoForge modules include common as dependency

---

## Migration Steps

### Phase 1: Fix Current NeoForge Port (Immediate)
1. ✅ Disable broken recipes (`frostball.json`)
2. ✅ Disable structures referencing missing entities
3. ✅ Add missing item registrations to ModItems.java
4. ✅ Add missing block registrations (monarchs_crown, blue_ice_brick_stairs)
5. ✅ Test that structures spawn in new worlds - WORKING
6. ⬜ Port entity registration (for full feature parity)
7. ⬜ Port potion/effect registration (for spawner loot tables)

### Phase 2: Extract Common Code
1. Identify platform-agnostic code
2. Create platform abstraction interfaces
3. Move shared resources to common location

### Phase 3: Create Multiloader Structure
1. Set up multi-project Gradle build
2. Create Fabric module with Fabric-specific implementations
3. Create NeoForge module with NeoForge-specific implementations
4. Test both platforms

### Phase 4: Documentation
1. Document all API differences encountered
2. Create mapping tables for common conversions
3. Document build system configuration
4. Create template for future multiloader mods

---

## Key API Differences Reference

### Class/Package Mappings

| Concept | Fabric (Yarn) | NeoForge (Mojang) |
|---------|---------------|-------------------|
| Resource Location | `Identifier` | `ResourceLocation` |
| Effect | `StatusEffect` | `MobEffect` |
| Effect Instance | `StatusEffectInstance` | `MobEffectInstance` |
| World | `World` | `Level` |
| Player | `PlayerEntity` | `Player` |
| Block Settings | `AbstractBlock.Settings` | `BlockBehaviour.Properties` |
| Item Settings | `Item.Settings` | `Item.Properties` |

### Entry Points

| Fabric | NeoForge |
|--------|----------|
| `implements ModInitializer` | `@Mod` annotation |
| `onInitialize()` | Constructor with `IEventBus` |
| Direct registry | `DeferredRegister` |

### Mod Loading Checks

```java
// Fabric
FabricLoader.getInstance().isModLoaded("modid")

// NeoForge
ModList.get().isLoaded("modid")
```

### Data File Conditions

```json
// Fabric
"fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["modid"]}]

// NeoForge
"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "modid"}]
```

---

## Estimated Effort

| Task | Time Estimate |
|------|---------------|
| Fix remaining NeoForge issues | 2-4 hours |
| Extract common code | 4-6 hours |
| Set up multiloader build | 2-3 hours |
| Port entities | 4-8 hours |
| Port effects | 2-4 hours |
| Testing both platforms | 2-4 hours |
| Documentation | 2-4 hours |
| **Total** | **18-33 hours** |

---

## Recommendations

1. **Start Simple**: Get NeoForge fully working first before attempting multiloader
2. **Use Architectury**: Consider using Architectury API for multiloader as it handles most abstraction
3. **Incremental Porting**: Port features one at a time, testing frequently
4. **Keep Backups**: Maintain working versions before major changes

---

## Files Needing Attention

### Currently Disabled
- `src/main/java/more_rpg_loot/entity/mob/*.java.disabled` (4 entity files)
- `src/main/resources/data/loot_n_explore/worldgen/structure/glacial_tomb.json.disabled`
- `src/main/resources/data/loot_n_explore/worldgen/structure/glaze_tower.json.disabled`
- `src/main/resources/data/loot_n_explore/worldgen/structure_set/dungeons.json.disabled`
- `src/main/resources/data/loot_n_explore/recipe/frostball.json.disabled`

### Need Updates
- `ModItems.java` - Add frostball and other missing items
- `ModEntities.java` - Port entity registration
- `Effects.java` - Port effect registration

---

*Document created: February 2, 2026*
