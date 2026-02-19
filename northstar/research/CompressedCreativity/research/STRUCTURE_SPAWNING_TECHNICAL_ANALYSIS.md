# Technical Analysis: Boat Structure Spawning - Reasoning & Investigation Process

**Date:** January 21, 2026  
**Topic:** Root cause analysis and debugging methodology for NeoForge 1.21.1 structure spawning

---

## Investigation Flow & Decision Points

### Phase 1: Initial Problem Assessment

**Observation:** Structures register and locate but don't appear in world

**Initial Hypothesis Chain:**
1. ❌ Structures not registered? (Disproven by `/locate` working)
2. ❌ NBT files corrupted? (Would show `/locate` failing)
3. ❌ Height encoding wrong? (Structure JSON would be invalid)
4. ✅ **Structures registered but worldgen never tries to place them**

**Key Insight:** In Minecraft/NeoForge, structure registration and structure placement are decoupled. Registration puts it in the registry, but worldgen needs a separate signal to know WHERE and WHEN to try placing it.

**Investigation Method:**
- Reviewed NeoForge structure system design
- Checked if structures had biome requirements
- Found structures referenced `AlekiShipsTags.Biomes.HAS_UNFINISHED_ROWBOAT` but tag was never populated
- Conclusion: **Missing BiomeTagsProvider to populate biome tags**

---

### Phase 2: BiomeTagsProvider Implementation

**Design Decision:** Should we:
- **Option A**: Hardcode biomes in AlekiShipsStructures.java
- **Option B**: Use BiomeTagsProvider for data-driven biome configuration

**Choice: Option B** (BiomeTagsProvider)

**Reasoning:**
- Follows Minecraft/NeoForge best practices (data-driven > hardcoded)
- Allows future easy modification without code changes
- Mirrors vanilla structure setup patterns
- Generates JSON files consumed by worldgen system

**Problem Encountered:** File won't compile despite existing

**Investigation:**
1. File physically exists in correct location ✓
2. Package declaration correct ✓
3. Imports exist ✓
4. Gradle error: "package does not exist"

**Root Cause Discovery:**
- `build.gradle` had `exclude 'com/alekiponi/alekiships/data/providers/tags/**'`
- This was overly broad exclusion
- Tag providers are meant for data generation only, but BiomeTagsProvider needed at compile time because it's registered in DataGenerators

**Key Learning:** Build exclusions need precision—wildcards can accidentally exclude runtime dependencies

---

### Phase 3: Height Calibration

**Observation:** Sloop structure partially underwater

**Analysis:**
- Y coordinate shown: 62
- Water level shown: 63
- VerticalAnchor.absolute(62) places structure at Y=62
- Structure sits IN water because blocks placed from Y=62 upward
- Bottom blocks end up below water surface

**Solution Logic:**
- Change to Y=63 so structure blocks start AT water surface
- This is standard Minecraft convention: water = Y=63, structures should spawn at water level

**Historical Context:**
- We had spent 10+ attempts adjusting spawn height in previous sessions
- This single 1-block difference was the issue all along
- Demonstrates importance of precise height provider configuration

---

### Phase 4: Biome Selection Problem

**Observation After Height Fix:** Structures still partially underground in some locations

**New Data Points:**
- Works perfectly in oceans ✓
- Fails in beaches/stony shores ✗
- Structures at Y=63 sometimes in ground, sometimes in water

**Root Cause Analysis:**
- Beach and stony shore biomes have variable terrain height
- Some beaches have sand at Y=65
- Some beaches have sand at Y=62
- Fixed height Y=63 works when terrain is at Y=62 or below
- Fixed height Y=63 fails when terrain is at Y=63 or above

**Design Options Evaluated:**

| Approach | Pros | Cons |
|----------|------|------|
| Adaptive height provider | Adapts to terrain | Complex, may not exist in NeoForge |
| All beach variants | Many spawn locations | Height conflicts |
| Ocean only + height Y=63 | Guaranteed water level | Fewer spawn locations |
| Custom terrain adjustment | Full control | Complex, potential bugs |

**Decision: Ocean biomes only**

**Reasoning:**
1. Ocean water level is reliably Y=63 across all ocean variants
2. River water level also Y=63 (rowboats make sense there)
3. Boats are thematic in oceans/rivers anyway (not on beaches)
4. Avoids complex height calculations
5. Follows Minecraft convention: sea level = Y=63 universally

**Biome Selection Logic:**
```
All ocean variants:
- OCEAN (0,0,0 base)
- DEEP_OCEAN (0,0,1)
- COLD_OCEAN
- DEEP_COLD_OCEAN
- FROZEN_OCEAN
- DEEP_FROZEN_OCEAN
- LUKEWARM_OCEAN
- DEEP_LUKEWARM_OCEAN
+ RIVER (freshwater - rowboat appropriate)
```

All these have water at Y=63 guaranteed.

---

### Phase 5: Technical Debt & Lessons

**What We Learned About NeoForge 1.21.1:**

1. **Structure System Architecture**
   - Decoupled registration from placement
   - Requires explicit biome tag population
   - Different from Forge 1.20.1 (which had implicit placement)

2. **Height Providers**
   - ConstantHeight = fixed Y level
   - Different from terrain adaptation
   - Best used with consistent biome terrain

3. **Build System**
   - Source exclusions apply broadly
   - Compilation order matters for data providers
   - Cache issues can hide problems (solved with clean)

4. **Biome Configuration**
   - Biome constants available in `net.minecraft.world.level.biome.Biomes`
   - Not all biome combinations make sense
   - Water level varies by biome type (ocean=Y=63, beaches=variable)

---

## Debugging Methodology Applied

### Systematic Approach Used

1. **Divide & Conquer**
   - Problem: Structures not spawning
   - Split into: Registration, Placement, Height, Biome
   - Tested each independently

2. **Evidence Collection**
   - `/locate structure` command (proves registration)
   - F3 debug screen (proves Y coordinate)
   - Screenshot analysis (proves visual issues)
   - Log file inspection (proves error causes)

3. **Hypothesis Testing**
   - Proposed theory
   - Designed test to validate/falsify
   - Iterated based on results

4. **Minimal Reproducible Case**
   - Found one reliable spawn location
   - Used it to test height changes
   - Avoided randomness in world generation

### Tools & Techniques

| Tool | Used For |
|------|----------|
| `/locate structure` | Verify registration |
| F3 debug screen | Check Y coordinates |
| Git history | Reference previous attempts |
| Gradle clean build | Clear cache issues |
| Log files | Error diagnosis |
| File search | Locate biome tag definitions |

---

## Decision Trees

### When Structures Don't Spawn:

```
├─ Does `/locate` find it?
│  ├─ YES → Check biome tags
│  │  ├─ Are tags populated? 
│  │  │  ├─ YES → Check height provider
│  │  │  │  ├─ Is height correct?
│  │  │  │  │  ├─ YES → Check structure NBT files
│  │  │  │  │  └─ NO → Fix VerticalAnchor.absolute(Y)
│  │  │  │  └─ NO → Fix structure settings
│  │  │  └─ NO → Create BiomeTagsProvider
│  │  └─ NO → Check if structure registered
│  └─ NO → Structure not registered - check bootstrap()
```

### When Spawning but Height Wrong:

```
├─ Is it in water?
│  ├─ YES & wants to float → Increase Y by 1
│  ├─ YES & wants on bed → Decrease Y by 1
│  └─ NO → Check biome terrain
│     ├─ Variable terrain → Use ocean only
│     └─ Flat terrain → Calculate proper Y
└─ Is it in ground?
   ├─ YES → Increase Y
   └─ NO → Decrease Y (if too high)
```

---

## Technical Insights for Future Porting

### What Won't Change (Stable APIs)

- `JigsawStructure` class structure
- `VerticalAnchor.absolute()` height system
- Biome registry system
- Registry bootstrapping pattern

### What Might Change (Volatile APIs)

- Biome constant names (e.g., `Biomes.COLD_OCEAN_BEACH` → doesn't exist)
- Height provider options (new types added/removed)
- Data generator registration patterns
- Build system source exclusion syntax

### Prevention Strategies

1. **Always test in multiple biomes**
   - Ocean: Verify height works
   - Beach: Verify terrain interaction
   - River: Verify water level

2. **Use debug screen (F3) constantly**
   - Check Y coordinate during spawn
   - Verify water surface level
   - Compare structure vs terrain

3. **Keep changelog of structure positions**
   - Know where they spawned before
   - Can detect regressions easily

4. **Version control data files**
   - Track generated JSON changes
   - Can see what data gen wrote

---

## Code Architecture Review

### Current Structure System

**Strengths:**
- Clean separation: Registration, Sets, Biome Tags
- Data-driven biome configuration
- Reusable template pools (one per wood type)
- Symmetric rowboat/sloop setup

**Potential Issues:**
- Hardcoded Y=63 might not work in 1.22+ if level height changes
- Ocean-only restriction limits spawn frequency
- No variant for shallow water (sloops might be too large)

**Future Improvements:**
- Make height Y configurable in registry
- Add beach biomes with adaptive height provider
- Create sloop variant for shallow water
- Add config option for spawn frequency

---

## Summary: Why This Took Investigation

The structures problem seemed simple ("why won't structures spawn?") but was actually a **systems integration issue**:

1. Minecraft structures have multiple independent requirements
2. Each requirement is checked by a different system
3. Missing ANY requirement = no spawning (no fallback)
4. The missing piece (biome tags) had no error—just silent failure

This is actually **good design** for robustness but **hard to debug** without understanding the architecture.

**Key Takeaway:** When troubleshooting complex systems, create a mental model of all the pieces that must work together, then systematically verify each piece.

