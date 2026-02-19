# AlekiShips Port: Thinking Log (Consolidated)

**Purpose:** capture the reasoning, hypotheses, decision points, and debugging methodology across the full port effort.

This is intentionally narrative. The goal is to preserve *why* we did things, not just *what* we did.

---

## Table of contents

- [1) Starting assumptions and initial observations](#1-starting-assumptions-and-initial-observations)
- [2) The “big five” discoveries that unblocked everything](#2-the-big-five-discoveries-that-unblocked-everything)
- [3) How the structure investigation evolved](#3-how-the-structure-investigation-evolved)
- [4) Datagen and asset strategy (pragmatism vs purity)](#4-datagen-and-asset-strategy-pragmatism-vs-purity)
- [5) Debugging methodology that worked](#5-debugging-methodology-that-worked)
- [6) Final posture: what “done” meant for this port](#6-final-posture-what-done-meant-for-this-port)
- [7) Primary sources (what this file consolidates)](#7-primary-sources-what-this-file-consolidates)

## 1) Starting assumptions and initial observations

### What we started with
- A Forge 1.20.1 mod with a working baseline.
- A NeoForge 1.21.1 target where “most things compile” is not equivalent to “the mod is correct”.

### Early symptoms
- Missing/purple items in creative inventory.
- Datagen and/or generated assets not appearing as expected.
- Structures could be found via `/locate` but were not visibly present.

### Early meta-insight
Minecraft mod ports fail in two broad ways:
1. **Compile-time breaks** (API changes, imports, access modifiers)
2. **Pipeline/runtime breaks** (datagen not running, assets mis-referenced, events not wired, worldgen not mapped)

The port required treating the build+datagen pipeline as a first-class system.

---

## 2) The “big five” discoveries that unblocked everything

### Discovery A — Datagen was effectively disabled
**Why this mattered:** the mod relied on generated blockstates/models.

**Root cause:** build configuration excluded the datagen packages broadly.

**Consequence:**
- no blockstates/models generated
- blocks/items looked broken even if registries were correct

**Decision:** remove broad excludes, keep only targeted excludes where needed.

**Reasoning:** datagen isn’t optional scaffolding here; it is part of the artifact pipeline.

---

### Discovery B — `ResourceLocation` creation changed (constructor privatized)
**Symptom:** compilation errors when creating resource locations in code.

**Fix:** move to factory method `ResourceLocation.fromNamespaceAndPath`.

**Why it was important:** these calls were concentrated in datagen providers, so it blocked not only compilation but also asset generation.

---

### Discovery C — Event handlers were not firing due to registration model changes
**Symptom:** code existed, but expected effects (like datagen gathering) did not happen.

**Cause:** relying on implicit/annotation-based discovery.

**Fix:** explicitly register listeners on the mod event bus in the mod constructor.

**Reasoning:** NeoForge 1.21.1 is “explicit wiring first”. Treat listeners like dependencies.

---

### Discovery D — Item models broke due to parent compatibility
**Symptom:** purple/magenta items even though textures existed.

**Root cause:** item models used `item/generated` parent which was unreliable/broken in this target.

**Fix:** switch to `item/handheld`.

**Reasoning:**
- minimal change
- consistent with other working items
- avoided requiring NeoForge loader config for simple items

---

### Discovery E — Structure existence ≠ structure placement
**Key learning:**
- `/locate` only proves the structure is registered and discoverable.
- It does **not** prove worldgen is placing it.

We treated structures as a pipeline:
- registry → placement rules → biome mapping → template pool → NBT → (optional) jigsaw expansion

This reframing prevented thrashing.

---

## 3) How the structure investigation evolved

### Stage 1: “/locate works, so it should spawn” (false)
We initially over-weighted `/locate` as proof of success.

**Correction:** `/locate` is a registry/placement query, not a guarantee that blocks will appear.

### Stage 2: Check the obvious: JSON correctness
We validated:
- structure definitions
- structure sets
- template pools
- namespacing in pool `location`

This eliminated a broad class of “typo bugs”.

### Stage 3: Placement is data-driven: biome tags
**Key insight:** NeoForge 1.21.1 requires explicit biome-to-structure mapping.

**Fix introduced:** a `BiomeTagsProvider` to generate the biome tag files.

**Why that was chosen (vs hardcoding):**
- aligns with vanilla’s data-driven approach
- easiest to iterate and audit
- avoids code changes for balancing

### Stage 4: Height calibration and biome strategy
We saw boats partially submerged and sometimes placed in terrain.

**Height reasoning:**
- oceans/rivers provide stable water surface near $Y=63$
- fixed-height placements are safe only in stable-terrain biomes

**Decision:** restrict spawns to oceans (and rivers for rowboats) to avoid variable beach terrain.

### Stage 5: NBT/jigsaw: where external tools are required
For jigsaw structures:
- if NBT lacks jigsaw blocks, the generator can silently “do nothing” after selecting placement.

**Decision:** treat NBT editing (Blockbench) as a separate external work item rather than blocking the code port.

---

## 4) Datagen and asset strategy (pragmatism vs purity)

### When we chose to copy Forge-generated assets
There were cases where datagen produced partial output (e.g., wood-variant blockstates/models).

**Decision:** copy the known-good generated assets from the Forge reference to restore function.

**Reasoning:**
- this port’s goal was a working NeoForge mod quickly
- debugging provider writer issues can be deep and time-consuming
- copied assets are deterministic and testable

**Guardrail:** keep a note that the “real fix” is to repair datagen generation, not rely on manual copies forever.

---

## 5) Debugging methodology that worked

### Evidence-first loop
1. Observe symptom
2. Form hypothesis
3. Design a test that can falsify it
4. Iterate based on results

### Divide-and-conquer on complex systems
For structures, we split the system into independent checkpoints:
- registry presence
- placement rules/structure set
- biome mapping
- height
- template pool resolution
- NBT content

This prevented random changes.

### Comparative analysis
Comparing:
- working items vs broken items
- Forge-generated outputs vs NeoForge outputs

…was one of the fastest ways to identify the deltas that mattered.

---

## 6) Final posture: what “done” meant for this port

We considered the port production-ready when:
- build: 0 compilation errors
- datagen: runs and outputs expected files (or assets restored via copy)
- client: launches and mod loads
- visuals: items/blocks render without purple textures
- worldgen: structures are registered and placement is validated; remaining NBT jigsaw authoring is explicitly tracked if needed

---

## 7) Primary sources (what this file consolidates)

- `2_SESSION_LOG.md`
- `SESSION_SUMMARY_2026-01-20.md`
- `ALEKISHIPS_PORT_IMPLEMENTATION.md`
- `STRUCTURE_SPAWNING_TECHNICAL_ANALYSIS.md`
- `BOAT_STRUCTURE_SPAWNING_FIX_GUIDE.md`
- `4_TEXTURE_AND_MODEL_GUIDE.md`
- `FINAL_PORT_SUMMARY_AND_TEST_RESULTS.md`
- `PORT_COMPLETE_FINAL_SUMMARY.md`
- `FORGE_TO_NEOFORGE_QUICK_PORT.md`
- `COMPLETE_NEOFORGE_MIGRATION_GUIDE.md`
