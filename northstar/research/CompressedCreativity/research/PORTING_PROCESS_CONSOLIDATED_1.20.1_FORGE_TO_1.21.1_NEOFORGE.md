# Porting Playbook: Forge 1.20.1 → NeoForge 1.21.1 (Consolidated)

**Audience:** mod developers porting a real mod (registries, datagen, assets, worldgen/structures, networking).

**Goal:** a single, repeatable porting process you can follow and audit.

**Scope note:** This playbook is consolidated from the existing `research/` documentation for the AlekiShips/Nifty Ships port. It is written to be reusable for other mods, but examples are aligned with what actually broke/fixed in this port.

---

## Table of contents

- [0) Preconditions](#0-preconditions)
- [1) Phase 1 — Build system + resource pipeline (do this first)](#1-phase-1--build-system--resource-pipeline-do-this-first)
- [2) Phase 2 — Mechanical API migration (imports + obvious breakages)](#2-phase-2--mechanical-api-migration-imports--obvious-breakages)
- [3) Phase 3 — Events: from auto-discovery to explicit wiring](#3-phase-3--events-from-auto-discovery-to-explicit-wiring)
- [4) Phase 4 — Datagen pipeline (make it deterministic early)](#4-phase-4--datagen-pipeline-make-it-deterministic-early)
- [5) Phase 5 — Assets & models (where “purple textures” usually come from)](#5-phase-5--assets--models-where-purple-textures-usually-come-from)
- [6) Phase 6 — Worldgen & structures (registration ≠ placement)](#6-phase-6--worldgen--structures-registration--placement)
- [7) Phase 7 — Networking (only if your mod uses packets)](#7-phase-7--networking-only-if-your-mod-uses-packets)
- [8) Verification / acceptance checklist](#8-verification--acceptance-checklist)
- [9) Common failure modes (and fast fixes)](#9-common-failure-modes-and-fast-fixes)
- [10) Source documents used for this consolidation](#10-source-documents-used-for-this-consolidation)

## 0) Preconditions

### Required tooling
- **Java:** 21 (NeoForge 1.21.1 targets Java 21)
- **Gradle:** use the wrapper (`gradlew` / `gradlew.bat`)
- **IDE:** any (VS Code/IntelliJ), but you want reliable global search/replace and import management

### Baseline project structure (what “good” looks like)

```
project/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew / gradlew.bat
├── gradle/wrapper/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── generated/
│       └── resources/
└── research/   (keep; docs only)
```

**Key principle:**
- **Source resources** live in `src/main/resources/`.
- **Generated resources** live in `src/generated/resources/` and are produced by datagen.

---

## Commands used in this repo (Windows)

All commands assume PowerShell/CMD with working directory at the project root.

### Build + datagen

```powershell
# Clean build
.\gradlew.bat --no-daemon clean build

# Data generation
.\gradlew.bat --no-daemon clean runData
```

### Run

```powershell
# Launch client
.\gradlew.bat --no-daemon runClient

# Launch dedicated server
.\gradlew.bat --no-daemon runServer
```

### When diagnosing failures

```powershell
.\gradlew.bat --no-daemon clean build --stacktrace
.\gradlew.bat --no-daemon clean runData --info
```

### In-game verification commands

```text
/locate structure <modid>:<structure_id>
/tp @s <x> <y> <z>
```

---

## 1) Phase 1 — Build system + resource pipeline (do this first)

### 1.1 Ensure generated resources are on the classpath
If your mod uses datagen, you want generated resources included in `main.resources`.

Recommended pattern (and used in this port):
- Put `src/generated/resources` **first** so it overrides duplicates.
- Keep `src/main/resources` as fallback.

### 1.2 Prevent duplicate-resource build failures
When generated + source assets overlap, Gradle copy tasks can fail or cause noisy conflicts. Use a consistent duplicates strategy.

Recommended patterns:
- `tasks.withType(Copy).configureEach { duplicatesStrategy = EXCLUDE }`
- `tasks.named('sourcesJar', Jar) { duplicatesStrategy = EXCLUDE }`

### 1.3 Do **not** exclude your data generator packages broadly
A common “optimization” is excluding datagen packages from compilation. In this port, a broad exclude was a **root cause**:
- It prevented critical generator classes/providers from compiling and/or being usable.

If you must exclude, do it narrowly (specific files), not wildcards.

---

## 2) Phase 2 — Mechanical API migration (imports + obvious breakages)

### 2.1 Global package renames
Typical bulk changes:
- `net.minecraftforge.*` → `net.neoforged.*`
- `forge` JSON loader namespaces → `neoforge` (see assets section)

### 2.2 ResourceLocation constructor privatized
In NeoForge 1.21.1, `new ResourceLocation(namespace, path)` may not compile.

Fix pattern:
- `new ResourceLocation(ns, path)` → `ResourceLocation.fromNamespaceAndPath(ns, path)`

This often appears in:
- datagen providers
- model generation
- worldgen registry bootstrapping

### 2.3 Registry access patterns
Avoid direct “registry lookup by name” patterns unless needed; prefer holding onto `DeferredHolder`s.

Typical migration:
- `ForgeRegistries.*` usage replaced with
  - `DeferredRegister` + `DeferredHolder`
  - or vanilla `Registries.*`/`BuiltInRegistries` for lookups (datagen often uses these)

---

## 3) Phase 3 — Events: from auto-discovery to explicit wiring

### 3.1 Remove reliance on `@Mod.EventBusSubscriber` auto-discovery
In NeoForge 1.21.1, treat event registration as explicit wiring.

Recommended approach:
- Keep your event handler methods.
- Register them from your mod constructor using the provided `IModEventBus`.

Example pattern:
- In main mod class constructor:
  - register registries (`BLOCKS.register(modEventBus)` etc.)
  - register datagen hook (`modEventBus.addListener(DataGenerators::gatherData)`)

### 3.2 Know your buses
- **Mod event bus:** lifecycle/register/datagen
- **Gameplay/global bus:** runtime events

Avoid mixing them unintentionally.

---

## 4) Phase 4 — Datagen pipeline (make it deterministic early)

### 4.1 Register providers explicitly in GatherDataEvent
NeoForge wants explicit provider registration.

Rules of thumb:
- Client-side providers: blockstates, models, lang (depends)
- Server-side providers: recipes, loot tables, tags, worldgen tags

### 4.2 Run datagen early and inspect outputs
Command:
- `./gradlew clean runData`

What to verify (minimum):
- Blockstates exist where you expect them
- Models exist where you expect them
- Tags/recipes/loot are generated

### 4.3 If generation is incomplete, copy from a known-good reference (pragmatic fallback)
In this port:
- Wood-variant blockstate generation was incomplete.
- The pragmatic workaround was copying Forge-generated blockstates/models.

**Rule:** copying is acceptable if:
- it unblocks functionality
- you keep a task/issue to fix datagen later
- you preserve generated-vs-source separation (don’t duplicate worldgen)

---

## 5) Phase 5 — Assets & models (where “purple textures” usually come from)

### 5.1 Update JSON loader namespaces
If you use NeoForge/Forge model loaders, update:
- `"forge:"` → `"neoforge:"`

Common affected loaders:
- `item_model`
- `separate_transforms`
- `composite`

### 5.2 Item model parents: avoid `item/generated` if it breaks
In this port, several items rendered purple due to parent incompatibility.

Fix that worked reliably:
- change item model parent to `item/handheld`

If you need NeoForge-specific transforms, use:
- `neoforge:item/default` + `neoforge:separate_transforms`

### 5.3 Understand what is generated vs authored
A frequent confusion:
- **Blockstates** and many **models** may be generated by datagen and therefore won’t appear in `src/main/resources`.

Always check:
- `src/generated/resources/assets/<modid>/blockstates/`
- `src/generated/resources/assets/<modid>/models/`

---

## 6) Phase 6 — Worldgen & structures (registration ≠ placement)

### 6.1 Keep worldgen JSON in source resources
Worldgen definitions (structures, template pools, structure sets, etc.) should live in:
- `src/main/resources/data/<modid>/worldgen/...`

Avoid having worldgen definitions duplicated under generated resources unless your pipeline is intentionally generating them.

### 6.2 Template pool `location` values must be fully qualified
When template pools reference NBT pieces, use fully qualified IDs:
- `"location": "<modid>:structures/<name>"`

### 6.3 Biome-to-structure mapping must be explicit
**Critical insight from this port:**
- `/locate` proving your structure exists does **not** prove worldgen will place it.

NeoForge 1.21.1 requires an explicit link between:
- structures
- structure sets/placement
- biome tags

Practical solution used here:
- Add a `BiomeTagsProvider` that populates `data/<modid>/tags/worldgen/biome/has_structure/...`
- Register that provider in `DataGenerators.gatherData`

### 6.4 Height calibration is real; use consistent biomes
If you use constant height:
- Ocean water level is reliably around $Y=63$.

In this port:
- Setting height to `VerticalAnchor.absolute(63)` fixed “partially submerged” boats.

If terrain varies (beaches), a constant height can put structures in ground.
Pragmatic fix:
- restrict spawns to biomes with stable water level (oceans/rivers).

### 6.5 NBT jigsaw blocks may be required (external tooling)
If your structure is `minecraft:jigsaw`:
- the NBT pieces must contain configured Jigsaw block entities at connection points.

Symptom pattern:
- `/locate` finds the structure
- teleport shows nothing generated

Fix pattern:
- open NBT in Blockbench
- add/configure jigsaw blocks
- re-export

---

## 7) Phase 7 — Networking (only if your mod uses packets)

High-level migration target:
- Use NeoForge payload registration (`RegisterPayloadHandlersEvent`) rather than old Forge channel patterns.

Minimum verification:
- client join doesn’t disconnect
- relevant interactions sync (vehicle state, container state, etc.)

---

## 8) Verification / acceptance checklist

### Build + datagen
- `./gradlew clean build` succeeds (0 compilation errors)
- `./gradlew clean runData` produces expected outputs

### In-game smoke test
- `./gradlew runClient` launches
- creative inventory: items render correctly (no purple)
- blocks place + render correctly
- worldgen:
  - `/locate structure <modid>:<your_structure>` returns results
  - and the structure **actually generates** at the location

### Log hygiene
- no recurring “missing model”, “missing texture”, “duplicate resource” spam

---

## 9) Common failure modes (and fast fixes)

### “Constructor ResourceLocation is private”
- Replace with `ResourceLocation.fromNamespaceAndPath`.

### Items are purple
- Check texture exists
- Check parent model exists
- If `item/generated` is used, try `item/handheld`.

### Datagen runs but output missing pieces
- Confirm provider registered (client/server include flags)
- Confirm providers compile (no over-broad excludes)
- If blocked, copy known-good generated assets temporarily.

### `/locate` works but nothing spawns
- Validate biome tags are populated and referenced
- Validate template pool references are namespaced
- Validate NBT has Jigsaw blocks (if jigsaw structure)

---

## 10) Source documents used for this consolidation

Primary inputs in `research/`:
- `START_HERE.md`
- `FORGE_TO_NEOFORGE_QUICK_PORT.md`
- `COMPLETE_NEOFORGE_MIGRATION_GUIDE.md`
- `ALEKISHIPS_PORT_IMPLEMENTATION.md`
- `FINAL_PORT_SUMMARY_AND_TEST_RESULTS.md`
- `BOAT_STRUCTURE_SPAWNING_FIX_GUIDE.md`
- `STRUCTURE_SPAWNING_TECHNICAL_ANALYSIS.md`
- `4_TEXTURE_AND_MODEL_GUIDE.md`
- `3_NEOFORGE_REFERENCE.md`
- `project-inventory-audit.md`
- `NEXT_STEPS_CHECKLIST.md`
