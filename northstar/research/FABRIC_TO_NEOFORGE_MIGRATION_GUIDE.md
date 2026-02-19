# Fabric 1.20.1 to NeoForge 1.21.1 Migration Guide

This document provides an incredibly detailed guide for migrating a Minecraft mod from Fabric 1.20.1 to NeoForge 1.21.1, based on the actual migration of the **Loot & Explore** mod. Every error encountered and fix applied is documented for future reference.

---

## Table of Contents

1. [Overview](#overview)
2. [Build System Migration](#build-system-migration)
3. [Main Mod Class Migration](#main-mod-class-migration)
4. [Registry System Changes](#registry-system-changes)
5. [Package Mapping Changes](#package-mapping-changes)
6. [Block Registration](#block-registration)
7. [Item Registration](#item-registration)
8. [Effect Registration](#effect-registration)
9. [Entity Registration](#entity-registration)
10. [Resource/Data File Migration](#resourcedata-file-migration)
11. [Common API Changes](#common-api-changes)
12. [Tools Created During Migration](#tools-created-during-migration)
13. [Errors Encountered and Fixes](#errors-encountered-and-fixes)
14. [Remaining Work / Known Issues](#remaining-work--known-issues)

---

## Overview

### Source and Target Versions
- **Source**: Fabric 1.20.1 with Fabric API
- **Target**: NeoForge 1.21.1 (NeoForge 21.1.x)

### Key Differences
| Aspect | Fabric 1.20.1 | NeoForge 1.21.1 |
|--------|---------------|-----------------|
| Build Plugin | `fabric-loom` | `net.neoforged.moddev` |
| Mod Annotation | `implements ModInitializer` | `@Mod(MOD_ID)` |
| Event Bus | Direct callbacks | `IEventBus` subscription |
| Registry | Direct `Registry.register()` or Fabric extensions | `DeferredRegister` pattern |
| Resource Location | `new ResourceLocation(modid, path)` | `ResourceLocation.fromNamespaceAndPath(modid, path)` |
| Load Conditions | `fabric:load_conditions` | `neoforge:conditions` |

---

## Build System Migration

### Original Fabric build.gradle (Key Parts)
```gradle
plugins {
    id 'fabric-loom' version '1.6-SNAPSHOT'
    id 'maven-publish'
}

dependencies {
    minecraft "com.mojang:minecraft:${project.minecraft_version}"
    mappings "net.fabricmc:yarn:${project.yarn_mappings}:v2"
    modImplementation "net.fabricmc:fabric-loader:${project.loader_version}"
    modImplementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_version}"
}
```

### Migrated NeoForge build.gradle
```gradle
plugins {
    id 'net.neoforged.moddev' version '2.0.28-beta'
    id 'maven-publish'
}

// NeoForge configuration
neoForge {
    version = project.neo_version  // e.g., "21.1.54"

    runs {
        configureEach {
            systemProperty 'forge.logging.console.level', 'debug'
        }
        client { client() }
        server { server() }
        data { data() }
    }

    addModdingDependenciesTo sourceSets.main

    sourceSets {
        main {
            java {
                exclude 'more_rpg_loot/client/**'  // Exclude client code if needed
            }
            resources {
                srcDir 'src/main/generated'  // Include generated resources
            }
        }
    }

    mods {
        "${mod_id}" {
            sourceSet sourceSets.main
        }
    }
}
```

### gradle.properties Changes
```properties
# FABRIC (removed)
# minecraft_version=1.20.1
# yarn_mappings=1.20.1+build.10
# loader_version=0.15.11
# fabric_version=0.92.2+1.20.1

# NEOFORGE (added)
neo_version=21.1.54
minecraft_version=1.21.1
mod_id=loot_n_explore
```

### Error: Missing NeoForge mod descriptor
**Symptom**: Mod doesn't load, no errors but mod isn't detected
**Fix**: Create or update `META-INF/neoforge.mods.toml`:

```toml
modLoader="javafml"
loaderVersion="[4,)"
license="MIT"
issueTrackerURL="https://github.com/yourrepo/issues"

[[mods]]
modId="loot_n_explore"
version="${file.jarVersion}"
displayName="Loot & Explore"
authors="ModAuthor"
description='''
A mod adding RPG loot and exploration content.
'''

[[dependencies.loot_n_explore]]
modId="neoforge"
type="required"
versionRange="[21.1,)"
ordering="NONE"
side="BOTH"

[[dependencies.loot_n_explore]]
modId="minecraft"
type="required"
versionRange="[1.21.1,)"
ordering="NONE"
side="BOTH"
```

---

## Main Mod Class Migration

### Original Fabric Main Class
```java
package more_rpg_loot;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public class RPGLoot implements ModInitializer {
    public static final String MOD_ID = "loot_n_explore";
    
    @Override
    public void onInitialize() {
        Effects.register();
        ModBlocks.register();
        ItemsRegistry.registerModItems();
        ModEntities.register();
    }
    
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
```

### Migrated NeoForge Main Class
```java
package more_rpg_loot;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(RPGLoot.MOD_ID)
public class RPGLoot {
    public static final String MOD_ID = "loot_n_explore";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public RPGLoot(IEventBus modEventBus) {
        LOGGER.info("Initializing Loot & Explore mod for NeoForge 1.21.1");
        
        // Register deferred registries during mod construction
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        Effects.register(modEventBus);
        ModEntities.register(modEventBus);
        
        modEventBus.addListener(this::commonSetup);
    }
    
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            LOGGER.info("Loot & Explore common setup");
            // Non-registry setup goes here
        });
    }
    
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
```

### Key Changes:
1. **Annotation**: `implements ModInitializer` → `@Mod(MOD_ID)`
2. **Constructor**: `onInitialize()` → Constructor with `IEventBus` parameter
3. **Event Bus**: Registry classes receive `IEventBus` for deferred registration
4. **ResourceLocation**: `new ResourceLocation()` → `ResourceLocation.fromNamespaceAndPath()`
5. **Setup Events**: Use `FMLCommonSetupEvent` for post-registry initialization

---

## Registry System Changes

### Fabric Registry Pattern
```java
Registry.register(Registries.BLOCK, new ResourceLocation("modid", "block_name"), block);
```

### NeoForge DeferredRegister Pattern
```java
public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    
    public static final DeferredItem<Item> MY_ITEM = ITEMS.registerSimpleItem("my_item");
    
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
```

### Alternative: Direct Registry (Still Works)
```java
public class ModBlocks {
    public static void register() {
        Registry.register(BuiltInRegistries.BLOCK, 
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "my_block"), 
            myBlock);
    }
}
```

**Note**: Direct registry works in NeoForge 1.21.1 but DeferredRegister is preferred for proper load ordering.

---

## Package Mapping Changes

This is one of the most time-consuming parts of migration. Fabric uses Yarn mappings while NeoForge uses Mojang mappings.

### Major Package Renames

| Yarn (Fabric) | Mojang (NeoForge) |
|---------------|-------------------|
| `net.minecraft.util.Identifier` | `net.minecraft.resources.ResourceLocation` |
| `net.minecraft.entity.effect.StatusEffect` | `net.minecraft.world.effect.MobEffect` |
| `net.minecraft.entity.effect.StatusEffectInstance` | `net.minecraft.world.effect.MobEffectInstance` |
| `net.minecraft.entity.effect.StatusEffects` | `net.minecraft.world.effect.MobEffects` |
| `net.minecraft.world.World` | `net.minecraft.world.level.Level` |
| `net.minecraft.entity.player.PlayerEntity` | `net.minecraft.world.entity.player.Player` |
| `net.minecraft.block.BlockState` | `net.minecraft.world.level.block.state.BlockState` |
| `net.minecraft.block.Blocks` | `net.minecraft.world.level.block.Blocks` |
| `net.minecraft.item.ItemStack` | `net.minecraft.world.item.ItemStack` |
| `net.minecraft.nbt.NbtCompound` | `net.minecraft.nbt.CompoundTag` |
| `net.minecraft.particle.ParticleTypes` | `net.minecraft.core.particles.ParticleTypes` |
| `net.minecraft.sound.SoundEvent` | `net.minecraft.sounds.SoundEvent` |
| `net.minecraft.entity.mob.HostileEntity` | `net.minecraft.world.entity.monster.Monster` |
| `net.minecraft.server.world.ServerWorld` | `net.minecraft.server.level.ServerLevel` |
| `net.minecraft.util.math.BlockPos` | `net.minecraft.core.BlockPos` |
| `net.minecraft.util.math.Vec3d` | `net.minecraft.world.phys.Vec3` |

### Class Name Renames (Same Package After Mapping)

| Yarn | Mojang |
|------|--------|
| `Identifier` | `ResourceLocation` |
| `StatusEffectInstance` | `MobEffectInstance` |
| `StatusEffect` | `MobEffect` |
| `PlayerEntity` | `Player` |
| `ServerPlayerEntity` | `ServerPlayer` |
| `World` | `Level` |
| `ServerWorld` | `ServerLevel` |
| `NbtCompound` | `CompoundTag` |

### Method Renames

| Yarn | Mojang |
|------|--------|
| `getWorld()` | `level()` |
| `getStatusEffect()` | `getEffect()` |
| `addStatusEffect()` | `addEffect()` |
| `hasStatusEffect()` | `hasEffect()` |
| `getBlockPos()` | `blockPosition()` |
| `getRandom()` | `getRandom()` (unchanged, but `Random` → `RandomSource`) |

---

## Block Registration

### Fabric Pattern
```java
public class ModBlocks {
    public static final Block MY_BLOCK = new Block(
        FabricBlockSettings.create().strength(2.0f));
    
    public static void register() {
        Registry.register(Registries.BLOCK, new Identifier("modid", "my_block"), MY_BLOCK);
        Registry.register(Registries.ITEM, new Identifier("modid", "my_block"), 
            new BlockItem(MY_BLOCK, new FabricItemSettings()));
    }
}
```

### NeoForge Pattern (DeferredRegister)
```java
public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    
    public static final DeferredBlock<Block> MY_BLOCK = BLOCKS.registerSimpleBlock(
        "my_block", 
        BlockBehaviour.Properties.of().strength(2.0f));
    
    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
```

### Key Changes:
- `FabricBlockSettings` → `BlockBehaviour.Properties`
- `FabricBlockSettings.create()` → `BlockBehaviour.Properties.of()`
- Block items auto-registered with `registerSimpleBlock()` or manually via separate `DeferredRegister.Items`

---

## Item Registration

### Fabric Pattern
```java
public static final Item MY_ITEM = new Item(new FabricItemSettings().maxCount(16));

Registry.register(Registries.ITEM, new Identifier("modid", "my_item"), MY_ITEM);
```

### NeoForge Pattern
```java
public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    
    public static final DeferredItem<Item> MY_ITEM = ITEMS.registerSimpleItem(
        "my_item",
        new Item.Properties().stacksTo(16));
    
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
```

### Key Changes:
- `FabricItemSettings` → `Item.Properties`
- `.maxCount()` → `.stacksTo()`
- Use `DeferredItem<Item>` instead of direct `Item` reference

---

## Effect Registration

### Fabric Pattern (1.20.1)
```java
public static final StatusEffect MY_EFFECT = new MyEffect();
Registry.register(Registries.STATUS_EFFECT, new Identifier("modid", "my_effect"), MY_EFFECT);
```

### NeoForge Pattern (1.21.1)
```java
public class Effects {
    public static final DeferredRegister<MobEffect> EFFECTS = 
        DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, MOD_ID);
    
    public static final DeferredHolder<MobEffect, MyEffect> MY_EFFECT = 
        EFFECTS.register("my_effect", MyEffect::new);
    
    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
```

### Major API Change in 1.21:
**MobEffectInstance now requires `Holder<MobEffect>` instead of `MobEffect`**

```java
// OLD (1.20)
new MobEffectInstance(MobEffects.POISON, 200, 0);

// NEW (1.21.1)
new MobEffectInstance(MobEffects.POISON, 200, 0);  // MobEffects entries are now Holders
// OR with custom effects:
new MobEffectInstance(myEffectHolder, 200, 0);
```

---

## Entity Registration

### Fabric Pattern
```java
public static final EntityType<MyEntity> MY_ENTITY = Registry.register(
    Registries.ENTITY_TYPE,
    new Identifier("modid", "my_entity"),
    FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, MyEntity::new)
        .dimensions(EntityDimensions.fixed(0.6f, 1.8f))
        .build());
```

### NeoForge Pattern
```java
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = 
        DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MOD_ID);
    
    public static final DeferredHolder<EntityType<?>, EntityType<MyEntity>> MY_ENTITY = 
        ENTITIES.register("my_entity", () -> 
            EntityType.Builder.of(MyEntity::new, MobCategory.MONSTER)
                .sized(0.6f, 1.8f)
                .build(ResourceLocation.fromNamespaceAndPath(MOD_ID, "my_entity").toString()));
    
    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }
}
```

### Entity Class Changes:
- `SpawnGroup` → `MobCategory`
- `FabricEntityTypeBuilder` → `EntityType.Builder`
- AI Goals: Same class names but check for API changes
- `SpawnReason` enum values may differ

---

## Resource/Data File Migration

### Recipe Load Conditions

**Fabric format:**
```json
{
  "fabric:load_conditions": [
    {
      "condition": "fabric:all_mods_loaded",
      "values": ["spell_engine"]
    }
  ],
  "type": "minecraft:crafting_shaped",
  ...
}
```

**NeoForge format:**
```json
{
  "neoforge:conditions": [
    {
      "type": "neoforge:mod_loaded",
      "modid": "spell_engine"
    }
  ],
  "type": "minecraft:crafting_shaped",
  ...
}
```

### Other Condition Types
| Fabric | NeoForge |
|--------|----------|
| `fabric:all_mods_loaded` | `neoforge:mod_loaded` (one modid per condition) |
| `fabric:any_mod_loaded` | Multiple `neoforge:mod_loaded` with `neoforge:or` wrapper |
| `fabric:not` | `neoforge:not` |

### Recipe Format Changes (1.20 → 1.21)
The `result` field changed:
```json
// OLD (1.20)
"result": {
  "item": "modid:my_item",
  "count": 1
}

// NEW (1.21)
"result": {
  "id": "modid:my_item",
  "count": 1
}
```

### Mod Descriptor Files
- **Fabric**: `fabric.mod.json` in resources root
- **NeoForge**: `META-INF/neoforge.mods.toml`

### Mixin Configuration
- **Fabric**: `modid.mixins.json` referenced in `fabric.mod.json`
- **NeoForge**: Same file, referenced in `neoforge.mods.toml` under `[[mixins]]`

---

## Common API Changes

### Random
```java
// Fabric/Yarn
import java.util.Random;
Random random = entity.getRandom();

// NeoForge/Mojang
import net.minecraft.util.RandomSource;
RandomSource random = entity.getRandom();
```

### Block Properties
```java
// Fabric
FabricBlockSettings.create()
    .mapColor(MapColor.STONE)
    .strength(1.5f, 6.0f)
    .requiresTool()
    .sounds(BlockSoundGroup.STONE);

// NeoForge
BlockBehaviour.Properties.of()
    .mapColor(MapColor.STONE)
    .strength(1.5f, 6.0f)
    .requiresCorrectToolForDrops()
    .sound(SoundType.STONE);
```

### Item Properties
```java
// Fabric
new FabricItemSettings()
    .maxCount(64)
    .rarity(Rarity.RARE)
    .fireproof();

// NeoForge
new Item.Properties()
    .stacksTo(64)
    .rarity(Rarity.RARE)
    .fireResistant();
```

---

## Tools Created During Migration

Several PowerShell and Python scripts were created to automate the migration:

### `remap_symbols.ps1`
Renames common class names from Yarn to Mojang mappings:
```powershell
$text = $text -replace '\bIdentifier\b','ResourceLocation'
$text = $text -replace '\bStatusEffectInstance\b','MobEffectInstance'
$text = $text -replace '\bStatusEffect\b','MobEffect'
```

### `apply_manual_mappings.py`
Replaces import statements with proper package paths:
```python
mappings = {
    'net.minecraft.entity.effect.StatusEffect': 'net.minecraft.world.effect.MobEffect',
    'net.minecraft.world.World': 'net.minecraft.world.level.Level',
    # ...
}
```

### `fix_remaining_imports.ps1`
Adds missing imports after class renames.

---

## Errors Encountered and Fixes

### Error 1: `Cannot find symbol: Identifier`
**Cause**: Fabric uses `Identifier`, NeoForge uses `ResourceLocation`
**Fix**: 
```
Replace: Identifier → ResourceLocation
Replace: new Identifier(a, b) → ResourceLocation.fromNamespaceAndPath(a, b)
```

### Error 2: `Cannot find symbol: FabricBlockSettings`
**Cause**: Fabric API class not available
**Fix**: 
```java
// Replace
FabricBlockSettings.create()
// With
BlockBehaviour.Properties.of()
```

### Error 3: `Cannot find symbol: ModInitializer`
**Cause**: Fabric interface not available
**Fix**: Convert to NeoForge `@Mod` annotation pattern (see Main Mod Class section)

### Error 4: `Cannot find symbol: StatusEffectInstance`
**Cause**: Yarn mapping name
**Fix**: Replace with `MobEffectInstance`

### Error 5: `incompatible types: MobEffect cannot be converted to Holder<MobEffect>`
**Cause**: 1.21 changed MobEffectInstance constructor signature
**Fix**: Use holder references from registry or call `.builtInRegistryHolder()`

### Error 6: `Cannot find symbol: FabricLoader`
**Cause**: Fabric-specific API for mod detection
**Fix**: Use NeoForge's `ModList.get().isLoaded("modid")`:
```java
// Fabric
FabricLoader.getInstance().isModLoaded("spell_engine")

// NeoForge
ModList.get().isLoaded("spell_engine")
```

### Error 7: Recipe files fail to load silently
**Cause**: `fabric:load_conditions` not recognized
**Fix**: Convert to `neoforge:conditions` format (see Resource Migration section)

### Error 8: Block/Item models not found
**Cause**: Generated assets not included in build
**Fix**: Add to `build.gradle`:
```gradle
sourceSets {
    main {
        resources {
            srcDir 'src/main/generated'
        }
    }
}
```

### Error 9: `Caused by: java.lang.NoSuchMethodError: 'void net.minecraft.world.level.block.Block.<init>'`
**Cause**: Block constructor changed - requires Properties parameter
**Fix**: Always pass `BlockBehaviour.Properties.of()` to Block constructor

### Error 10: Mixin fails to apply
**Cause**: Target method signature changed between versions
**Fix**: Update mixin targets to match 1.21.1 method signatures. Check official mappings.

---

## Remaining Work / Known Issues

### Deferred for Future Work

1. **Entity Classes**: Complex entities with custom AI goals need manual porting
   - `FrosthauntEntity`, `FrostMonarchEntity`, `GlazeEntity` remain disabled
   - Need to update AI goal classes and spawn mechanics

2. **Effects with Custom Logic**: Effects that apply MobEffectInstance need Holder updates

3. **Thermoo Integration**: Third-party mod API calls need updating when Thermoo is available for NeoForge

4. **FabricLoader Checks**: All `FabricLoader.getInstance().isModLoaded()` calls need conversion

5. **Config System**: TinyConfig needs replacement with NeoForge's `ModConfigSpec`

### Files Left Disabled
```
- src/main/java/more_rpg_loot/entity/mob/*.java.disabled (4 files)
- src/main/java/more_rpg_loot/item/consumables/*.java.disabled (multiple)
- src/main/java/more_rpg_loot/util/HelperMethods.java.disabled
```

### Testing Checklist (Updated Feb 2, 2026)
- [x] Mod loads without crash
- [x] Blocks register and appear in creative menu
- [x] Items register and appear in creative menu
- [x] Worldgen data loads (structures re-enabled)
- [x] **Structures spawn in-game** - Verified with `/locate`:
  - plains_inn ✅
  - cold_monster_rooms ✅
  - frostmonarch_temple ✅
  - skeleton_quest tag ✅
  - pillager_quest tag ✅
- [ ] Entities spawn and function (disabled - need porting)
- [ ] Effects apply correctly (stub implementation only)
- [ ] Recipes load and work (most disabled due to dependencies)
- [ ] Compat with other mods
- [x] Block tags load correctly (pickaxe mineable, ice, etc.)
- [x] Advancements load correctly

### Current Known Warnings (Non-Fatal)
1. `minecraft:incorrect_for_gold_tool` tag warning - cascading from needs_stone_tool
2. `minecraft:incorrect_for_wooden_tool` tag warning - cascading from needs_stone_tool
3. `ranged_weapon:damage` attribute warning - optional attribute from compatibility mod

### Disabled Files Summary
| File/Folder | Reason | Re-enable Condition |
|-------------|--------|---------------------|
| `glacial_tomb.json.disabled` | References frost_haunt entity | Port FrosthauntEntity |
| `glaze_tower.json.disabled` | References glaze entity | Port GlazeEntity |
| `dungeons.json.disabled` | Structure set for above | Re-enable structures first |
| `frostball.json.disabled` | Recipe for frostball | Already have item, just needs recipe fix |
| `spawners.disabled/` | Loot tables use set_potion function | Register potions properly |
| `chests/trials.disabled/` | Loot tables use set_potion function | Register potions properly |

---

## Appendix: Structure Spawning Verification

When testing structure spawning, use these commands in-game:

```
/locate structure loot_n_explore:plains_inn
/locate structure loot_n_explore:cold_monster_rooms
/locate structure loot_n_explore:frostmonarch_temple
/locate structure #loot_n_explore:skeleton_quest
/locate structure #loot_n_explore:pillager_quest
/locate structure #loot_n_explore:monster_quest
```

All should return valid coordinates if the structures are properly registered and spawning.

---

## Quick Reference: Search and Replace

Run these replacements across all `.java` files:

```
Identifier → ResourceLocation
new ResourceLocation( → ResourceLocation.fromNamespaceAndPath(
StatusEffect → MobEffect  
StatusEffectInstance → MobEffectInstance
PlayerEntity → Player
ServerPlayerEntity → ServerPlayer
World → Level (careful: WorldGen stays)
ServerWorld → ServerLevel
NbtCompound → CompoundTag
FabricBlockSettings → BlockBehaviour.Properties
FabricItemSettings → Item.Properties
.maxCount( → .stacksTo(
.fireproof() → .fireResistant()
SpawnGroup → MobCategory
FabricLoader.getInstance().isModLoaded( → ModList.get().isLoaded(
```

---

## Conclusion

Migrating from Fabric to NeoForge requires:
1. Complete build system overhaul
2. Main mod class rewrite with new annotation and event bus pattern
3. Registry system conversion to DeferredRegister
4. Systematic package/class renaming (Yarn → Mojang mappings)
5. Data file condition format updates
6. API-specific changes for each subsystem (effects, entities, etc.)

The migration is substantial but methodical. Create backup files before each major change, and use automated scripts where possible to handle the bulk renaming. Test frequently with `gradlew compileJava` and `gradlew runClient`.

---

*Document created during migration of Loot & Explore mod, January 2025*
*Migration performed with assistance from GitHub Copilot*
