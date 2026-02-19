# AlekiShips 1.21.1 Port - NeoForge Migration Reference

## Quick Fix Matrix

### Problem → Root Cause → Solution

| Issue | Root Cause | NeoForge 1.21.1 Solution | Files |
|-------|-----------|--------------------------|-------|
| Items show missing texture | `item/generated` parent unsupported | Change parent to `item/handheld` | 4 item JSONs |
| Blocks show missing texture | Texture PNG files not created | Create texture PNGs | 3 PNG files |
| Block models missing | Model JSON files not created | Create model JSONs | 2 block JSONs ✅ |
| Structure `/locate` works but no spawn | No Jigsaw blocks in NBT | Add Jigsaw blocks in Blockbench, re-export | 20 NBT files |
| Template pool paths not resolved | Missing namespace prefix | Add `modid:structures/` prefix | 20 pool JSONs ✅ |

---

## NeoForge 1.21.1 Item Model Parent Comparison

```json
// ❌ DOESN'T WORK in 1.21.1
{
  "parent": "item/generated",
  "textures": {"layer0": "modid:item/name"}
}
// Result: Missing texture, doesn't render

// ✅ WORKS - SIMPLE
{
  "parent": "item/handheld",
  "textures": {"layer0": "modid:item/name"}
}
// Result: Renders correctly, reliable

// ✅ WORKS - COMPLEX
{
  "parent": "item/handheld",
  "display": {
    "thirdperson_righthand": {
      "rotation": [45, 0, 0],
      "translation": [0, 2, 0],
      "scale": [0.9, 0.9, 0.9]
    }
  },
  "textures": {"layer0": "modid:item/name"}
}
// Result: Custom transforms, works perfectly

// ✅ WORKS - WITH LOADER
{
  "parent": "neoforge:item/default",
  "loader": "neoforge:separate_transforms",
  "textures": {"layer0": "modid:item/name"}
}
// Result: Works with NeoForge-specific features
```

---

## File Organization (1.21.1)

### Correct Structure
```
src/main/resources/
├── assets/modid/
│   ├── models/
│   │   ├── item/        ← Item models (custom only)
│   │   └── block/       ← Block models
│   ├── textures/
│   │   ├── item/        ← Item textures
│   │   └── block/       ← Block textures
│   ├── sounds.json
│   ├── lang/
│   └── patchouli_books/
└── data/modid/
    ├── structures/      ← NBT files (.nbt)
    ├── worldgen/
    │   ├── structure/   ← Structure definitions
    │   ├── structure_set/
    │   ├── template_pool/
    │   └── (⚠️ NO blockstates here!)
    ├── recipes/
    ├── advancements/
    ├── loot_tables/
    └── tags/

src/generated/resources/
├── assets/modid/
│   ├── blockstates/     ← Auto-generated from datagen
│   ├── models/
│   └── lang/
└── data/modid/
    ├── recipes/
    ├── advancements/
    ├── loot_tables/
    └── tags/
```

**CRITICAL**: Worldgen files (structures/, structure_set/, template_pool/) must ONLY be in `src/main/resources/`, never in generated.

---

## Jigsaw Structure Generation (1.21.1)

### System Requirements

**What's Needed**:
1. Structure Definition JSON (`worldgen/structure/`)
   - Defines placement type (jigsaw)
   - References start pool
   - Specifies biome tags
   - Sets max distance from center

2. Structure Set JSON (`worldgen/structure_set/`)
   - Lists all structure variants
   - Sets spacing/separation
   - Sets weights (which variant to use)

3. Template Pool JSON (`worldgen/template_pool/`)
   - Lists available structure pieces
   - References NBT files with NAMESPACE: `"modid:structures/name"`
   - Defines jigsaw connections

4. NBT Structure File
   - Binary structure data
   - **MUST contain Jigsaw block entities** at connection points
   - Each Jigsaw block needs:
     - Target pool name
     - Connection type
     - Orientation

### Why `/locate` Works But Structures Don't Spawn

**Phase 1: Placement** (What `/locate` does)
```
1. WorldGen searches structure_set
2. Finds valid placement coordinate in correct biome
3. Returns to player
4. ✅ WORKS even without Jigsaw blocks
```

**Phase 2: Generation** (What actually creates blocks)
```
1. Load NBT structure file
2. Scan for Jigsaw block entities ← NBT MUST have these!
3. For each Jigsaw block:
   - Get target pool name
   - Load template pool JSON
   - Randomly select piece
   - Place piece at connection
4. Repeat until complete
5. ❌ FAILS if NBT has no Jigsaw blocks
```

### Verification Checklist

```
✅ Structure Definition JSON
   - "type": "minecraft:jigsaw" present
   - "start_pool": references pool correctly
   - "biomes": "#modid:has_structure/..." present

✅ Template Pool JSON
   - "location": "modid:structures/name" format
   - "modid:" namespace prefix present
   - "structures/" path included

✅ NBT Structure File
   - ❓ CONTAINS JIGSAW BLOCKS?
   - ❓ Each Jigsaw has target pool name?
   - ❓ Connection types set correctly?

If ANY item is ❌ or ❓ = Structure won't spawn
```

---

## Package/Import Migration Checklist

### Find & Replace List
Apply these global find/replace operations:

1. **Package Imports**
   ```
   Find: net.minecraftforge.
   Replace: net.neoforged.neoforge.
   ```

2. **JSON Loaders** (in ALL JSON files)
   ```
   Find: "forge:
   Replace: "neoforge:
   ```

3. **Specific Package Renames** (if needed)
   ```
   Find: net.minecraftforge.neoforge.
   Replace: net.neoforged.neoforge.
   
   Find: forge/api/
   Replace: neoforge/api/
   ```

### Files Needing Review
- [ ] All `.java` source files (package imports)
- [ ] All `.json` in `assets/` (loaders)
- [ ] All `.json` in `data/` (loaders, paths)
- [ ] All `.json` in `patchouli_books/` (if used)
- [ ] `mods.toml` (namespace references)

---

## Common Errors & Solutions

### Error: "Missing texture"
**Symptoms**: Purple/magenta texture in-game
**Causes**:
1. Texture PNG file doesn't exist
2. Texture path in model is wrong
3. Item model parent unsupported

**Fixes**:
1. Check texture file exists at exact path
2. Verify model references correct texture name
3. For items: change parent to `item/handheld`

### Error: "Structure not found"
**Symptoms**: `/locate structure` returns "not found"
**Causes**:
1. Structure definition missing
2. Structure not registered in structure tag
3. Resource location wrong (missing namespace)

**Fixes**:
1. Check structure JSON exists in `worldgen/structure/`
2. Check structure tag JSON includes the structure
3. Verify structure name matches between files

### Error: "Duplicate entry"
**Symptoms**: Build fails with "duplicate entry" for worldgen
**Causes**: Worldgen files exist in both `src/main` and `src/generated`

**Fixes**:
```powershell
Remove-Item "src/generated/resources/data/modid/worldgen" -Recurse -Force
```

### Error: "Jigsaw block missing"
**Symptoms**: `/locate` finds structure but no blocks appear
**Causes**: NBT structure file doesn't have Jigsaw blocks
**Fixes**: Re-export NBT from Blockbench with Jigsaw blocks

---

## Resource File Paths (1.21.1)

### Item Models
```
✅ Correct:   assets/modid/models/item/name.json
❌ Wrong:     assets/modid/models/block/name.json (for item)
             generated/resources/assets/modid/models/item/
```

### Block Models
```
✅ Correct:   assets/modid/models/block/name.json
❌ Wrong:     assets/modid/models/item/name.json (for block)
             generated/resources/assets/modid/models/block/
```

### Blockstates
```
✅ Correct:   generated/resources/assets/modid/blockstates/name.json
❌ Wrong:     assets/modid/blockstates/name.json
             main/resources/assets/modid/blockstates/
```

### Textures
```
✅ Correct:   assets/modid/textures/item/name.png
              assets/modid/textures/block/name.png
❌ Wrong:     generated/resources/assets/modid/textures/ (never generated)
```

### Worldgen
```
✅ Correct:   data/modid/worldgen/structure/name.json
              data/modid/structures/name.nbt
❌ Wrong:     generated/resources/data/modid/worldgen/ (causes duplicates!)
```

---

## Testing Commands

### Minecraft Testing
```
# Find structure
/locate structure modid:structure_name

# Check if structure exists at coordinate
/tp @s x y z
(Look around - should see structure blocks)

# Debug structure info
/locate biome minecraft:beach (verify biome present)
```

### Gradle Testing
```
# Clean compile (catches JSON errors early)
./gradlew clean build

# Data generation (generates blockstates, recipes, etc)
./gradlew runData

# Client launch
./gradlew runClient

# See all tasks
./gradlew tasks
```

---

## NeoForge 1.21.1 Breaking Changes

### Item System
- ❌ `Item.Properties` constructor changed
- ✅ New: `Item.Properties()` with builder methods
- ✅ `DataComponents` system for special properties
- ⚠️ `item/generated` parent not reliable

### Block System
- ✅ Block registration same as before
- ✅ BlockState generation via datagen
- ⚠️ Blockstates MUST be in generated/, not main/

### Worldgen
- ✅ Structure system similar to 1.20.3
- ⚠️ BUT: Jigsaw blocks REQUIRED in NBT files
- ✅ Template pool namespace prefix REQUIRED

### Jukebox
- ❌ Completely refactored
- ✅ Now uses ResourceKey + DataComponent
- ✅ Requires `jukebox_songs/` JSON files

---

## Summary for Quick Reference

| Aspect | 1.20.x | 1.21.1 | Effort |
|--------|--------|--------|--------|
| Package imports | `forge/` | `neoforge/` | Auto-replace |
| Item parents | `item/generated` works | Doesn't work | Change to `handheld` |
| Block models | `assets/block/` | `assets/block/` | No change |
| Blockstates | Manual JSON | Auto-generated | Generate once |
| Worldgen files | `main/resources/` | `main/resources/` | No change |
| NBT structures | Optional Jigsaw blocks | REQUIRED Jigsaw blocks | Re-export |
| Jukebox items | `RecordItem` class | `Item` + DataComponent | Rewrite |
| Textures | Same path | Same path | No change |

**Migration Difficulty**: 🟢 Easy (mostly find/replace) except structures (🟡 Medium - requires re-export)

---

**Last Updated**: Current session  
**Applies To**: NeoForge 1.21.1 / Minecraft 1.21.1  
**Use**: Reference for future updates or similar ports
