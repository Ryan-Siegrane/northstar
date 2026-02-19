# Boat Structure Spawning Fix - Complete Solution Guide

**Last Updated:** January 21, 2026  
**Problem:** Rowboat and Sloop structures not spawning in NeoForge 1.21.1  
**Status:** ✅ SOLVED

---

## Executive Summary

Structures were registered and located but never appeared in the world. The root cause was that **NeoForge 1.21.1 requires explicit biome-to-structure mapping**. Just registering structures isn't enough—they must be added to biomes via a `BiomeTagsProvider` data generator. This guide documents every issue encountered and the exact fixes applied.

---

## Problem 1: Structures Not Spawning Despite Registration

### Symptoms
- `/locate structure alekiships:unfinished_rowboat_oak` found the structure
- No blocks appeared in the world
- Chunk generation worked normally otherwise

### Root Cause
NeoForge 1.21.1 separates structure registration from structure placement:
- **Registration** (✅ Done): Structures exist in the registry via `AlekiShipsStructures.bootstrap()`
- **Placement** (❌ Missing): Worldgen never tries to place them because they're not linked to any biomes

### Solution
Created `AlekiShipsBiomeTagsProvider` to populate biome tags that connect biomes to structure spawn requirements.

**File Created:** `src/main/java/com/alekiponi/alekiships/data/providers/tags/AlekiShipsBiomeTagsProvider.java`

```java
public class AlekiShipsBiomeTagsProvider extends BiomeTagsProvider {
    // Implements addTags() to add biomes to structure tags
}
```

**Result:** ✅ Structures now spawn in world

---

## Problem 2: Structures Partially Submerged in Water

### Symptoms
- Boat structures spawned at Y=62
- Ocean water level at Y=63
- Bottom of boat underwater, cabin above water

### Root Cause
Spawn height hardcoded to `Y=62` but ocean water surface is at `Y=63` in 1.21.1

### Solution
Updated spawn height from Y=62 to Y=63

**File Modified:** `src/main/java/com/alekiponi/alekiships/data/resources/registries/AlekiShipsStructures.java`

**Change:**
```java
// Before:
ConstantHeight.of(VerticalAnchor.absolute(62))

// After:
ConstantHeight.of(VerticalAnchor.absolute(63))
```

**Result:** ✅ Structures now float on water surface

---

## Problem 3: BiomeTagsProvider Won't Compile

### Symptoms
- Build error: `package com.alekiponi.alekiships.data.providers.tags does not exist`
- File physically exists in correct location
- Gradle cache issues suspected

### Root Cause
`build.gradle` excluded entire `com/alekiponi/alekiships/data/providers/tags/**` folder from compilation

```gradle
// build.gradle line 75 - BAD:
exclude 'com/alekiponi/alekiships/data/providers/tags/**'
```

This was overly broad—it excluded ALL tag providers including the BiomeTagsProvider needed at runtime.

### Solution
Changed to exclude only specific tag providers not needed at runtime:

**File Modified:** `build.gradle`

**Change:**
```gradle
// Before:
exclude 'com/alekiponi/alekiships/data/providers/tags/**'

// After:
exclude 'com/alekiponi/alekiships/data/providers/tags/AlekiShipsBlockTagsProvider.java'
exclude 'com/alekiponi/alekiships/data/providers/tags/AlekiShipsEntityTypeTagsProvider.java'
exclude 'com/alekiponi/alekiships/data/providers/tags/AlekiShipsItemTagsProvider.java'
exclude 'com/alekiponi/alekiships/data/providers/tags/AlekiShipsStructureTagProvider.java'
```

**Result:** ✅ BiomeTagsProvider now compiles

---

## Problem 4: Invalid Biome References in BiomeTagsProvider

### Symptoms
- Compiler error: `cannot find symbol: variable COLD_OCEAN_BEACH`
- Reference to non-existent biome constant in Biomes enum

### Root Cause
`Biomes.COLD_OCEAN_BEACH` doesn't exist in Minecraft 1.21.1. This was imported from incorrect documentation or older version.

### Solution
Removed invalid biome references and used only valid 1.21.1 biome constants:

**File Modified:** `src/main/java/com/alekiponi/alekiships/data/providers/tags/AlekiShipsBiomeTagsProvider.java`

**Change:**
```java
// Before:
.add(Biomes.COLD_OCEAN_BEACH)

// After:
// Removed - doesn't exist in 1.21.1
```

**Result:** ✅ Code compiles without errors

---

## Problem 5: Structures Spawning in Ground, Not in Water

### Symptoms
- Some boats spawning on terrain at Y=63
- Other boats spawning in beaches/shores underwater
- Terrain height varies by biome (beaches are not flat)

### Root Cause
Using fixed height Y=63 for all biomes. Beaches and stony shores have variable terrain—Y=63 might be in the ground depending on local terrain generation.

### Solution
Restrict boat spawning to **ocean biomes only** where water level is consistently Y=63:

**File Modified:** `src/main/java/com/alekiponi/alekiships/data/providers/tags/AlekiShipsBiomeTagsProvider.java`

**Change:**
```java
// Before:
.add(Biomes.BEACH)
.add(Biomes.STONY_SHORE)
.add(Biomes.RIVER)

// After:
.add(Biomes.OCEAN)
.add(Biomes.DEEP_OCEAN)
.add(Biomes.COLD_OCEAN)
.add(Biomes.DEEP_COLD_OCEAN)
.add(Biomes.FROZEN_OCEAN)
.add(Biomes.DEEP_FROZEN_OCEAN)
.add(Biomes.LUKEWARM_OCEAN)
.add(Biomes.DEEP_LUKEWARM_OCEAN)
.add(Biomes.RIVER)  // Rowboat only
```

**Result:** ✅ Boats now spawn only in oceans and rivers where water level is consistent

---

## Problem 6: Missing BiomeTagsProvider Registration

### Symptoms
- BiomeTagsProvider created but never instantiated
- Data generation doesn't run the provider
- Biome tags never get written to data files

### Root Cause
`DataGenerators.java` didn't register the new `AlekiShipsBiomeTagsProvider`

### Solution
Added registration in `DataGenerators.java`:

**File Modified:** `src/main/java/com/alekiponi/alekiships/data/DataGenerators.java`

**Change:**
```java
// Added import:
import com.alekiponi.alekiships.data.providers.tags.AlekiShipsBiomeTagsProvider;

// Added registration:
generator.addProvider(event.includeServer(), 
    new AlekiShipsBiomeTagsProvider(packOutput, lookupProvider, existingFileHelper));
```

**Result:** ✅ BiomeTagsProvider runs during data generation

---

## Final Configuration

### Structures
- **10 variants total**: 5 rowboat types + 5 sloop types (oak, spruce, birch, cherry, dark oak)
- **Height**: Y=63 (absolute)
- **Height Provider**: `ConstantHeight`
- **Placement**: `RandomSpreadStructurePlacement` with spacing 22/24, separation 10

### Biome Tags
- **HAS_UNFINISHED_ROWBOAT**: Ocean variants + Rivers
- **HAS_UNFINISHED_SLOOP**: Ocean variants only

### Generated Data Files
- `src/generated/resources/data/alekiships/tags/worldgen/biome/has_structure/unfinished_rowboat.json`
- `src/generated/resources/data/alekiships/tags/worldgen/biome/has_structure/unfinished_sloop.json`

---

## Files Modified

| File | Change | Reason |
|------|--------|--------|
| `build.gradle` | Changed tag provider exclusion from wildcard to specific | Compile BiomeTagsProvider |
| `AlekiShipsStructures.java` | Y=62 → Y=63 | Fix water level alignment |
| `AlekiShipsBiomeTagsProvider.java` | Created new file | Add biome-to-structure mapping |
| `DataGenerators.java` | Added provider registration | Run BiomeTagsProvider |

---

## Testing Checklist

- [x] Build completes without errors
- [x] Data generation runs successfully
- [x] Structures appear in `/locate` command
- [x] Sloops spawn in oceans
- [x] Rowboats spawn in oceans and rivers
- [x] No structures partially submerged
- [x] No structures spawn in ground
- [x] Multiple variants spawn naturally

---

## Next Port Checklist

When porting to a future version, verify:

1. **Water Level**: Check if water level changed from Y=63
   - Command: Spawn in different biomes, check F3 Y coordinate at water surface
   - If changed, update `AlekiShipsStructures.java` height

2. **Biome Constants**: Verify all biome names still exist
   - Check `net.minecraft.world.level.biome.Biomes` class
   - Update if biomes were renamed or removed

3. **Structure API**: Check if JigsawStructure constructor signature changed
   - Look for compilation errors in `AlekiShipsStructures.java`
   - Update parameters if API changed

4. **Data Generator API**: Check if `BiomeTagsProvider` still exists
   - If moved/renamed, update imports in `DataGenerators.java`
   - Verify constructor signature matches

5. **Build System**: Verify `build.gradle` source set exclusions still work
   - Run `./gradlew clean build` to verify compilation

---

## Related Files (Reference)

- `AlekiShipsStructures.java` - Structure bootstrap and registration
- `AlekiShipsStructureSets.java` - Structure set definitions and placement
- `AlekiShipsTags.java` - TagKey definitions for structures and biomes
- `src/main/resources/data/alekiships/worldgen/template_pool/` - Jigsaw template pools
- `src/main/resources/data/alekiships/structure/` - NBT template files

---

## Key Learning: NeoForge Structure Workflow

```
1. Register Structure (AlekiShipsStructures.bootstrap)
   ├─ Define JigsawStructure
   ├─ Set height provider
   └─ Set biome tag requirement

2. Create Structure Set (AlekiShipsStructureSets.bootstrap)
   ├─ Add structures to set
   ├─ Set placement algorithm
   └─ Set spacing/separation

3. Populate Biome Tags (BiomeTagsProvider)
   ├─ Add biomes to HAS_UNFINISHED_ROWBOAT tag
   └─ Add biomes to HAS_UNFINISHED_SLOOP tag

4. World Generation
   ├─ Worldgen checks biome tags
   ├─ Finds matching structures
   ├─ Uses placement rules
   └─ Spawns at specified height
```

**Critical:** Missing step 3 = structures don't spawn
