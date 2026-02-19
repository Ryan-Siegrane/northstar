# Complete Forge-to-NeoForge 1.21.1 Migration Guide
## Deep Dive for Complex Mods with Networking, Structures & Worldgen

---

## Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Phase 1: Core Java Package Updates](#phase-1-core-java-package-updates)
3. [Phase 2: Event System Migration](#phase-2-event-system-migration)
4. [Phase 3: Registry & DeferredRegister](#phase-3-registry--deferredregister)
5. [Phase 4: Data Generation Pipeline](#phase-4-data-generation-pipeline)
6. [Phase 5: Network Packets & Payloads](#phase-5-network-packets--payloads)
7. [Phase 6: Assets & Model Generation](#phase-6-assets--model-generation)
8. [Phase 7: Structures & Worldgen](#phase-7-structures--worldgen)
9. [Phase 8: Capabilities API](#phase-8-capabilities-api)
10. [Troubleshooting & Debugging](#troubleshooting--debugging)

---

## Architecture Overview

### What's Different in NeoForge 1.21.1?

#### 1. **Event System Architecture**
```
FORGE 1.20.1:
  @Mod.EventBusSubscriber(modid = MOD_ID)
  public class MyListener {
      @SubscribeEvent
      public static void onEvent(MyEvent event) { ... }
  }
  ← Automatic discovery and registration

NEOFORGE 1.21.1:
  public class MyListener {
      @SubscribeEvent
      public static void onEvent(MyEvent event) { ... }
  }
  // Manually registered in mod constructor
  modEventBus.addListener(MyListener::onEvent);
  ← Explicit, manual registration
```

**Why Changed?** Explicit registration is more performant and allows fine-grained control.

---

#### 2. **Registry System Architecture**
```
FORGE 1.20.1:
  ForgeRegistries.BLOCKS.getValue(location)      // Direct access
  IForgeBlock interface for capabilities         // Direct to forge
  ForgeEventFactory.* for events                // Forge factory methods

NEOFORGE 1.21.1:
  Registries.BLOCK.get(location)                // Via Registries constant
  NeoForge capabilities system                   // Via capabilities API
  ModEvents.* or BuiltinEvents.*               // Event sources
```

**Key Difference**: NeoForge uses `Registries.*` constants rather than `ForgeRegistries.*` methods.

---

#### 3. **ResourceLocation Constructor Change**
```
FORGE 1.20.1:
  public ResourceLocation(String namespace, String path)  // Public constructor

NEOFORGE 1.21.1:
  private ResourceLocation(...)                           // Constructor private!
  public static ResourceLocation.fromNamespaceAndPath(...)  // Factory method
```

**Impact**: Every `new ResourceLocation(ns, path)` must become `ResourceLocation.fromNamespaceAndPath(ns, path)`

**Why?** Allows NeoForge to validate namespace/path at creation time rather than later.

---

### Compilation Target Overview

```
├── MAIN JAR (from src/main/java)
│   ├── Block/Item/Entity registration
│   ├── Event listeners
│   ├── Network packet handlers
│   └── Creative mode tabs
│
├── GENERATED RESOURCES (from src/generated/resources, created by DataGenerator)
│   ├── Blockstates (JSON)
│   ├── Model definitions (JSON)
│   └── Recipe definitions
│
├── SOURCE RESOURCES (from src/main/resources, developer-created)
│   ├── Textures (PNG)
│   ├── Sounds (JSON manifest + WAV/OGG files)
│   ├── Language files (JSON)
│   ├── NBT structures
│   └── Tags
│
└── FINAL JAR ARTIFACT
    └── Everything merged (with DuplicatesStrategy handling conflicts)
```

**Critical**: Generated resources take precedence over source resources. If both blockstate.json exist, generated wins.

---

## Phase 1: Core Java Package Updates

### Step 1.1: Global Package Replacement

**Pattern**: `net.minecraftforge` → `net.neoforged`

```bash
# Find all imports using Forge
find src/main/java -name "*.java" -exec grep -l "import net.minecraftforge" {} \;

# Replace all imports (careful - test after)
# Use IDE Find & Replace:
#   Find:    ^import net\.minecraftforge
#   Replace: import net.neoforged
#   Regex:   ON
```

### Step 1.2: Check Specific Forge-Only APIs

These packages **don't exist** in NeoForge:

| Forge Package | NeoForge Replacement | Notes |
|---------------|---------------------|-------|
| `net.minecraftforge.api.distmarker` | `net.neoforged.api.distmarker` | Same functionality |
| `net.minecraftforge.fml` | `net.neoforged.fml` | Different structure |
| `net.minecraftforge.fmllegacy` | *REMOVED* | Use `net.neoforged.fml` |
| `net.minecraftforge.event.server` | `net.neoforged.neoforge.event.server` | Nested differently |
| `net.minecraftforge.common.util` | `net.neoforged.neoforge.common.util` | Check specific classes |

**Action**: Search for `net.minecraftforge.fmllegacy` - this is **always** an error in NeoForge.

### Step 1.3: Update Java Version Target

NeoForge 1.21.1 requires **Java 21+**

```gradle
// build.gradle
sourceCompatibility = targetCompatibility = JavaLanguageVersion.of(21)

// Verify no older source patterns like @Nullable annotations with custom implementations
// Use standard Java nullability (javax.annotation.Nullable still works though)
```

### Step 1.4: Check @Mod Annotation

```java
// BEFORE (Forge)
@Mod(AlekiShips.MOD_ID)
public class AlekiShips {
    public static final String MOD_ID = "alekiships";
    // ...
}

// AFTER (NeoForge) - @Mod is still available but works differently
@Mod(AlekiShips.MOD_ID)
public class AlekiShips {
    public static final String MOD_ID = "alekiships";
    
    public AlekiShips(IModEventBus modEventBus) {
        // Constructor-based initialization
        // Register listeners here instead of using @Mod.EventBusSubscriber
    }
}
```

---

## Phase 2: Event System Migration

### Why Events Changed

| Aspect | Forge 1.20.1 | NeoForge 1.21.1 |
|--------|--------------|-----------------|
| **Discovery** | Classpath scan for `@Mod.EventBusSubscriber` | Manual `addListener()` registration |
| **Registration** | Automatic when class annotated | Explicit in mod constructor |
| **Performance** | Higher startup cost (scanning) | Lower startup cost (explicit) |
| **Debugging** | Harder to trace which listeners load | Clear registration sequence |

### Step 2.1: Remove EventBusSubscriber Annotations

**BEFORE** (Forge):
```java
@Mod.EventBusSubscriber(modid = MOD_ID)
public class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        // ...
    }
}
```

**AFTER** (NeoForge):
```java
public class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        // ...
    }
}

// Register in main mod class or construction handler:
// modEventBus.addListener(ClientEvents::onClientTick);
```

### Step 2.2: Register Listeners Manually

```java
// AlekiShips.java (main mod class)
@Mod(MOD_ID)
public class AlekiShips {
    
    public AlekiShips(IModEventBus modEventBus) {
        // Event listener registration (new in NeoForge)
        
        // Block/Item/Entity registration (still needed)
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        ENTITY_TYPES.register(modEventBus);
        
        // Data generation
        modEventBus.addListener(DataGenerators::gatherData);
        
        // Creative tabs
        CREATIVE_TABS.register(modEventBus);
        
        // Block entities
        BLOCK_ENTITIES.register(modEventBus);
    }
}
```

### Step 2.3: Handle Two Event Buses

NeoForge has **two** event buses:

```java
IModEventBus modEventBus        // Mod-specific lifecycle events
IEventBus forgeEventBus         // Global Forge events

// Mod event bus - fired during loading
modEventBus.addListener(GatherDataEvent.class, DataGenerators::gatherData);

// Forge event bus - fired during gameplay
MinecraftForge.EVENT_BUS.addListener(PlayerTickEvent.class, MyClass::onPlayerTick);
```

**Key Difference**: 
- Use **mod event bus** for registration events (FMLCommonSetupEvent, RegisterEvent, etc.)
- Use **Forge event bus** for gameplay events (PlayerTickEvent, TickEvent, ServerTickEvent)

---

## Phase 3: Registry & DeferredRegister

### Step 3.1: Verify DeferredRegister Setup

```java
// AlekiShipsBlocks.java
public class AlekiShipsBlocks {
    public static final DeferredRegister<Block> BLOCKS = 
        DeferredRegister.create(Registries.BLOCK, MOD_ID);
    
    public static final DeferredHolder<Block, WatercraftFrameFlatBlock> WATERCRAFT_FRAME_FLAT =
        BLOCKS.register("watercraft_frame_flat", WatercraftFrameFlatBlock::new);
    
    // ✅ CORRECT: Always return DeferredHolder from register()
}
```

### Step 3.2: Update Registry References

```java
// ❌ WRONG - Forge pattern
Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(MOD_ID, "myblock"));

// ✅ CORRECT - NeoForge pattern (for getting instances)
Block block = BLOCKS.get().getValue(new ResourceLocation.fromNamespaceAndPath(MOD_ID, "myblock"));

// ✅ BEST - Use DeferredHolder directly
Block block = WATERCRAFT_FRAME_FLAT.value();  // or .get()
```

### Step 3.3: Check Registries Constants

All registries are now in `net.minecraft.core.registries.Registries`:

```java
// ✅ Correct registry references
Registries.BLOCK           // Block registry
Registries.ITEM            // Item registry
Registries.ENTITY_TYPE     // Entity type registry
Registries.BLOCK_ENTITY_TYPE  // Block entity registry
Registries.PARTICLE_TYPE   // Particle registry
Registries.SOUND_EVENT     // Sound event registry
Registries.MOB_EFFECT      // Mob effect registry
Registries.POTION          // Potion type registry
```

---

## Phase 4: Data Generation Pipeline

### Step 4.1: Understand Data Generation Flow

```
Developer runs: ./gradlew runData
         ↓
GatherDataEvent fires (fires on mod event bus)
         ↓
DataGenerators.gatherData() called
         ↓
For each provider (BlockStateProvider, ItemModelProvider, etc):
  - generate(CachedOutput) called
  - Writes JSON files to src/generated/resources/
         ↓
Gradle includes generated files in compilation
         ↓
JAR now contains blockstates, models, recipes, etc.
```

### Step 4.2: Fix DataGenerators Class

```java
// BEFORE - Forge pattern (doesn't work in NeoForge)
public class DataGenerators {
    public DataGenerators(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        // ... provider registration
    }
}

// AFTER - NeoForge pattern
public class DataGenerators {
    public static void gatherData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput packOutput = gen.getPackOutput();
        
        // Add providers for CLIENT
        if (event.includeClient()) {
            gen.addProvider(new BlockStateProvider(packOutput, MOD_ID, new ExistingFileHelper(...)));
            gen.addProvider(new ItemModelProvider(packOutput, MOD_ID, new ExistingFileHelper(...)));
        }
        
        // Add providers for SERVER
        if (event.includeServer()) {
            gen.addProvider(new RecipeProvider(packOutput));
            gen.addProvider(new LootTableProvider(...));
        }
    }
}
```

### Step 4.3: Fix ResourceLocation Constructor Calls

Search for **all** instances of `new ResourceLocation(`:

```java
// ❌ WRONG - NeoForge 1.21.1 (constructor is private)
new ResourceLocation(MOD_ID, "mymodel")

// ✅ CORRECT - NeoForge 1.21.1+
ResourceLocation.fromNamespaceAndPath(MOD_ID, "mymodel")
```

**Critical**: This appears in:
- `BlockStateProvider.withExistingParent()`
- `ItemModelProvider.withExistingParent()`
- `modelBuilder.parent()`
- Anywhere creating model/blockstate ResourceLocations

### Step 4.4: Configure build.gradle for Generated Resources

```gradle
// REQUIRED: Include generated resources
sourceSets {
    main {
        resources {
            srcDir 'src/generated/resources'
            srcDir 'src/main/resources'
        }
    }
}

// REQUIRED: Handle duplicate files (generated takes precedence)
tasks.withType(Copy).configureEach {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.named('sourcesJar', Jar).configure {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
```

### Step 4.5: Run Data Generation

```bash
./gradlew clean runData
# Check: src/generated/resources/ should now have blockstates/*.json
```

**If generation fails**:
1. Check ResourceLocation constructor calls (see Step 4.3)
2. Verify all providers added with `event.includeClient()`/`event.includeServer()`
3. Copy blockstates/models from Forge version as fallback
4. Debug in IDE: set breakpoint in `gatherData()` method

### Step 4.6: BlockStateProvider forEach Issue (AlekiShips-Specific)

**Problem**: forEach on `WOODEN_BOAT_FRAME_FLAT` doesn't generate wood variants in NeoForge

```java
// This pattern WORKS in Forge but DOESN'T generate in NeoForge
WOODEN_BOAT_FRAME_FLAT.forEach(this::flat);
WOODEN_BOAT_FRAME_ANGLED.forEach(this::angled);
```

**Workaround**: Copy blockstates from Forge version:
```bash
# From reference Forge mod in port material folder
Copy-Item "port material\1.20.1 Forge Nifty Ships\blockstates\wood\*" `
  -Destination "src\generated\resources\assets\alekiships\blockstates\wood\" `
  -Force
```

**Root Cause**: Likely due to NeoForge API differences in multipart builders or stream iteration patterns. Investigate if critical to your port; often copying Forge assets is faster than debugging the discrepancy.

---

## Phase 5: Network Packets & Payloads

### Step 5.1: Understand NeoForge Networking Changes

| Aspect | Forge 1.20.1 | NeoForge 1.21.1 |
|--------|--------------|-----------------|
| **Channel** | `NetworkDirection.PLAY_TO_CLIENT` / `PLAY_TO_SERVER` | Same concept, different API |
| **Message Class** | Implements `IMessage` or extends `Packet` | Implements `CustomPayload` |
| **Codec** | Custom write/read methods | StreamCodec-based |
| **Registration** | `INSTANCE.registerMessage()` | `RegisterPayloadHandlersEvent` |
| **Sending** | `INSTANCE.sendTo()` / `INSTANCE.sendToServer()` | `PacketDistributor` with predicates |

### Step 5.2: Rewrite Packet Registration

**BEFORE** (Forge):
```java
public class NetworkHandler {
    private static int id = 0;
    
    public static void registerMessages() {
        INSTANCE.registerMessage(id++, BreakBoatPacket.class, 
            BreakBoatPacket::encode, BreakBoatPacket::decode,
            BreakBoatPacket::handle);
    }
}
```

**AFTER** (NeoForge):
```java
public class NetworkHandler {
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar(MOD_ID)
            .playToServer(
                BreakBoatPacket.TYPE,
                BreakBoatPacket.CODEC,
                BreakBoatPacket::handleServer
            )
            .playToClient(
                MyClientPacket.TYPE,
                MyClientPacket.CODEC,
                MyClientPacket::handleClient
            );
    }
}
```

### Step 5.3: Rewrite CustomPayload Class

**BEFORE** (Forge):
```java
public class BreakBoatPacket {
    private int entityId;
    
    public BreakBoatPacket(int entityId) {
        this.entityId = entityId;
    }
    
    public static void encode(BreakBoatPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityId);
    }
    
    public static BreakBoatPacket decode(FriendlyByteBuf buf) {
        return new BreakBoatPacket(buf.readInt());
    }
    
    public static void handle(BreakBoatPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                // Handle packet
            }
        });
        return true;
    }
}
```

**AFTER** (NeoForge):
```java
public record BreakBoatPacket(int entityId) implements CustomPayload {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "break_boat");
    public static final StreamCodec<RegistryFriendlyByteBuf, BreakBoatPacket> CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        BreakBoatPacket::entityId,
        BreakBoatPacket::new
    );
    
    @Override
    public ResourceLocation id() {
        return ID;
    }
    
    public static void handleServer(BreakBoatPacket payload, PayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() != null) {
                // Handle packet
            }
        }).exceptionally(ex -> {
            context.disconnect(Component.literal("An error occurred"));
            return null;
        });
    }
}
```

### Step 5.4: Update Packet Sending

```java
// BEFORE (Forge)
NetworkHandler.INSTANCE.sendToServer(new MyPacket());
NetworkHandler.INSTANCE.sendTo(new MyPacket(), player);

// AFTER (NeoForge)
PayloadDistributor.SERVER.noArg().send(new MyPacket());
PayloadDistributor.PLAYER.with(() -> player).send(new MyPacket());
```

---

## Phase 6: Assets & Model Generation

### Step 6.1: Item Model Parent References

**Problem**: `item/generated` model doesn't exist in NeoForge 1.21.1

```json
// ❌ WRONG - NeoForge 1.21.1 doesn't have this
{
  "parent": "item/generated",
  "textures": {
    "layer0": "alekiships:item/cannonball"
  }
}

// ✅ CORRECT - Always use handheld as fallback
{
  "parent": "item/handheld",
  "textures": {
    "layer0": "alekiships:item/cannonball"
  }
}
```

**Action**: Search all item model JSONs for `"parent": "item/generated"` and replace with `"parent": "item/handheld"`

### Step 6.2: Block Model Texture Paths

```json
// ✅ CORRECT - Use namespaced resource paths
{
  "parent": "block/cube_all",
  "textures": {
    "all": "alekiships:block/watercraft_frame"
  }
}

// Namespace prefix is required for custom textures
// minecraft:block/stone is correct for vanilla
// alekiships:block/myblock is correct for mod blocks
```

### Step 6.3: BlockState Multipart Conditions

```json
// Example: Multipart blockstate with conditions
{
  "multipart": [
    {
      "apply": { "model": "alekiships:block/watercraft_frame_flat" }
    },
    {
      "when": { "facing": "north" },
      "apply": { "model": "alekiships:block/connector_north" }
    }
  ]
}
```

**Key Points**:
- Conditions use `when` object with property=value pairs
- Multiple conditions in `when` must ALL be true (AND logic)
- Use array of multipart entries for multiple states
- Parent references must use `ResourceLocation.fromNamespaceAndPath()`

### Step 6.4: Texture File Organization

```
src/main/resources/assets/alekiships/textures/
├── block/
│   ├── watercraft_frame.png          (required for model)
│   ├── connector_north.png
│   └── cannon_base.png
├── item/
│   ├── cannonball.png                (required for model)
│   ├── rope.png
│   └── oarlock.png
├── entity/
│   ├── rowboat.png
│   └── sloop.png
└── gui/
    └── ship_interface.png
```

**Important**: PNG files must be **exactly** 16x16 pixels for items, variable for blocks/entities

---

## Phase 7: Structures & Worldgen

### Step 7.1: NBT Structure Format

NeoForge 1.21.1 has stricter requirements for structures:

```
REQUIRED Components:
✅ Jigsaw blocks at connection points (even for single-piece structures)
✅ Proper rotation metadata (0, 1, 2, or 3 for facing)
✅ Size metadata (1x1x1 minimum, can be larger)
✅ No floating blocks (all must connect to structure grid)

OPTIONAL Components:
- Palette sharing (compression technique)
- AirClear mode (clears existing blocks)
- LiquidSmoothing (shapes water around structure)
```

### Step 7.2: Creating Structures in Blockbench

**Process**:
1. Open `externals/blockbench/entities/rowboat.bbmodel` (or your structure)
2. Click "Export → Export NBT Structure"
3. Set size (width, depth, height)
4. **Add Jigsaw blocks** at each connection point:
   - Right-click block → Add Jigsaw
   - Set pool name (e.g., `alekiships:rowboat_pool`)
   - Set target (e.g., `alekiships:rowboat_connector`)
5. Export to `src/main/resources/data/alekiships/structures/`

### Step 7.3: Template Pool Definition

```json
// src/main/resources/data/alekiships/worldgen/template_pool/rowboat_pool.json
{
  "name": "alekiships:rowboat_pool",
  "description": "Template pool for rowboat structures",
  "fallback": "minecraft:empty",
  "elements": [
    {
      "weight": 1,
      "element": {
        "location": "alekiships:rowboat",
        "processors": "minecraft:empty",
        "projection": "rigid",
        "element_type": "minecraft:legacy_single_pool_element"
      }
    }
  ]
}
```

### Step 7.4: Worldgen Structure Registration

```java
// AlekiShipsWorldgen.java
public class AlekiShipsWorldgen {
    public static final Holder<Structure> ROWBOAT_STRUCTURE = 
        STRUCTURES.register("rowboat", 
            () -> new JigsawStructure(
                AlekiShipsWorldgen.settingsFromOldString("..."),
                Holders.holderLazy(Registry.TEMPLATE_POOL, 
                    ResourceLocation.fromNamespaceAndPath("alekiships", "rowboat_pool")),
                7,  // max depth
                VerticalAnchor.absolute(64),
                false,
                Optional.empty()
            )
        );
}
```

### Step 7.5: Biome Tagging

```json
// src/main/resources/data/alekiships/tags/worldgen/biome/has_structure_rowboat.json
{
  "replace": false,
  "values": [
    "minecraft:ocean",
    "minecraft:deep_ocean",
    "minecraft:river",
    "minecraft:warm_ocean"
  ]
}
```

Then register in your structure definition to spawn in these biomes.

---

## Phase 8: Capabilities API

### Step 8.1: Understand Capability Changes

| Aspect | Forge | NeoForge |
|--------|-------|---------|
| **Definition** | `@CapabilityInject` + ICapabilityProvider | `ICapabilityProvider` interface |
| **Attachment** | `AttachCapabilitiesEvent` | `AttachCapabilitiesEvent` (similar) |
| **Query** | `capability.getStorage()` | Direct interface methods |
| **Default** | Forge handles default impl | Must provide own |

### Step 8.2: Migrate Capability Handler

**BEFORE** (Forge):
```java
public class MyCapability {
    @CapabilityInject(IMyCapability.class)
    public static Capability<IMyCapability> CAPABILITY = null;
}

public class CapabilityAttachHandler {
    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(
                new ResourceLocation(MOD_ID, "mydata"),
                new CapabilityHandler()
            );
        }
    }
}
```

**AFTER** (NeoForge):
```java
public interface IMyCapability {
    void doSomething();
}

public class CapabilityAttachHandler {
    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "mydata"),
                new ICapabilityProvider() {
                    @Override
                    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
                        return CAP.orEmpty(cap, LazyOptional.of(() -> new IMyCapability() {
                            public void doSomething() { /* ... */ }
                        }));
                    }
                }
            );
        }
    }
}
```

---

## Troubleshooting & Debugging

### Problem: "Cannot resolve symbol 'Event'" in IDE

**Cause**: Event classes moved to `net.neoforged.neoforge.event.*`

**Fix**:
```java
// ❌ Wrong
import net.minecraftforge.event.TickEvent;

// ✅ Correct
import net.neoforged.neoforge.event.TickEvent;
```

---

### Problem: Items Render as Purple Checkerboard

**Diagnosis**:
1. Check if blockstate JSON exists for block
2. Check if model JSON references correct texture paths
3. Check texture file exists in `assets/*/textures/`

**Common Causes**:
- Item model parent `item/generated` broken → use `item/handheld`
- Texture path missing namespace prefix: `texture` → `alekiships:item/texture`
- Model not in generated resources

**Debug Steps**:
```bash
# Check model file exists
dir src/generated/resources/assets/alekiships/models/item/
# Should see your_item.json

# Check texture file exists
dir src/main/resources/assets/alekiships/textures/item/
# Should see your_item.png (16x16 pixels)

# Check blockstate references
type src/generated/resources/assets/alekiships/blockstates/your_block.json
# Verify "model" path uses namespace prefix
```

---

### Problem: Data Generation Doesn't Run

**Diagnosis**:
1. Check listener registered: `modEventBus.addListener(DataGenerators::gatherData);`
2. Check method signature correct: `public static void gatherData(GatherDataEvent event)`
3. Check ResourceLocation constructors fixed

**Debug Steps**:
```bash
# Run with verbose output
./gradlew runData --debug

# Check for errors in build output
# Look for "ERROR" in runData output

# Set breakpoint in DataGenerators.gatherData()
# and debug in IDE
```

---

### Problem: Build Fails with "Duplicate: cannonball.json"

**Cause**: Both source and generated resources have same file

**Fix**:
```gradle
// Add to build.gradle
tasks.withType(Copy).configureEach {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.named('sourcesJar', Jar).configure {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
```

Then rebuild: `./gradlew clean build`

---

### Problem: Structures Locate But Don't Spawn

**Diagnosis**:
1. Check NBT file size > 1000 bytes (tiny files are likely placeholder)
2. Check for Jigsaw blocks in structure
3. Check template pool defined
4. Check biome tags set

**Debug Steps**:
```bash
# Check NBT file size
dir src/main/resources/data/alekiships/structures/

# Open in Blockbench
# Look for Jigsaw blocks (special pink blocks)
# If missing: Add them, re-export

# Check template pool exists
dir src/main/resources/data/alekiships/worldgen/template_pool/

# Test in game
/locate structure alekiships:mystructure  # Should find one
```

---

### Problem: Compiler Error "ResourceLocation constructor is private"

**Cause**: NeoForge 1.21.1 made constructor private

**Fix**: Global find/replace:
```
Find:    new ResourceLocation(
Replace: ResourceLocation.fromNamespaceAndPath(
```

---

### Problem: Event Listeners Not Firing

**Diagnosis**:
1. Check listener method is `public static`
2. Check listener registered on correct event bus (mod vs forge)
3. Check `@SubscribeEvent` annotation present

**Example for PlayerTickEvent**:
```java
// ❌ WRONG - Method not static
@SubscribeEvent
public void onPlayerTick(TickEvent.PlayerTickEvent event) { }

// ✅ CORRECT - Static method
@SubscribeEvent
public static void onPlayerTick(TickEvent.PlayerTickEvent event) { }

// And register on Forge bus (not mod bus):
MinecraftForge.EVENT_BUS.addListener(YourClass::onPlayerTick);
```

---

### Problem: "Missing texture" for custom sounds

**Cause**: Sound event not registered properly

**Fix**: Verify `sounds.json` exists and is valid:

```json
// src/main/resources/assets/alekiships/sounds.json
{
  "alekiships:cannon_fire": {
    "subtitle": "subtitle.alekiships.cannon_fire",
    "sounds": ["alekiships:cannon_fire"]
  }
}

// Then src/main/resources/assets/alekiships/sounds/cannon_fire.ogg must exist
```

---

## Performance Tips

1. **Use DeferredHolder instead of LazyOptional** when possible:
   ```java
   // Better performance
   MY_BLOCK.get()  // vs ForgeRegistries.BLOCKS.getValue()
   ```

2. **Minimize classpath scanning**: Manual registration faster than auto-discovery

3. **Cache Registries lookups**:
   ```java
   // Get once, cache it
   static Block myBlock = Registries.BLOCK.get(location);
   ```

4. **Use StreamCodec for packets**: More efficient than custom ByteBuf code

---

## Verification Checklist

- [ ] All `net.minecraftforge` imports replaced with `net.neoforged`
- [ ] No `ForgeRegistries.` usage (use `DeferredHolder` instead)
- [ ] No `new ResourceLocation()` calls (use `.fromNamespaceAndPath()`)
- [ ] No `@Mod.EventBusSubscriber` annotations (manual registration in constructor)
- [ ] Data generators registered with `modEventBus.addListener(DataGenerators::gatherData)`
- [ ] `build.gradle` has `duplicatesStrategy = DuplicatesStrategy.EXCLUDE`
- [ ] `build.gradle` sourceSets includes `src/generated/resources`
- [ ] Item models use `item/handheld` parent (not `item/generated`)
- [ ] All blockstate parent references use `ResourceLocation.fromNamespaceAndPath()`
- [ ] `./gradlew clean build` succeeds with 0 errors
- [ ] `./gradlew runClient` starts game successfully
- [ ] Items render with correct textures (not purple)

---

**Last Updated**: January 21, 2026  
**Reference**: AlekiShips/Nifty Ships 1.20.1 → 1.21.1 Port  
**Complexity**: Advanced (networking, structures, worldgen)
