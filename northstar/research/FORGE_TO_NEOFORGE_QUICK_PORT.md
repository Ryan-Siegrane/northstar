# Forge 1.20.1 → NeoForge 1.21.1 Mod Porting - Quick Reference

**Status**: Core port complete + assets restored. Structures require NBT fixes (external tool).

---

## TL;DR - What Changed

| Component | Forge 1.20.1 | NeoForge 1.21.1 | Migration |
|-----------|--------------|-----------------|-----------|
| **Event Bus** | `@Mod.EventBusSubscriber` | Manual `modEventBus.addListener()` | Replace annotations |
| **ResourceLocation** | `new ResourceLocation(ns, path)` | `ResourceLocation.fromNamespaceAndPath(ns, path)` | Find/replace (constructor privatized) |
| **Data Generation** | Automatic scan with `@SubscribeEvent` | Manual registration in `gatherData(GatherDataEvent)` | Register each provider |
| **Registry Access** | `ForgeRegistries` | `DeferredRegister` + `Registries.*` | Update registry references |
| **Blockstate Generation** | `.forEach()` iteration works | Same pattern works (but debug generation) | Copy Forge assets if generation fails |
| **Item Model Parents** | `item/generated`, `item/handheld` | `item/handheld` only (generated broken) | Change to `item/handheld` |
| **Packet Registration** | Forge channels | `RegisterPayloadHandlersEvent` | Rewrite packet system |
| **Capabilities** | Forge Capabilities API | NeoForge Capabilities API | Same pattern, different imports |
| **NBT Structures** | Jigsaw blocks optional for single-piece | Jigsaw blocks REQUIRED even for single-piece | Re-export in Blockbench |

---

## Step-by-Step Quick Port Checklist

### Phase 1: Imports & Package Names (20 minutes)
- [ ] Replace all `forge/` imports with `neoforge/`
- [ ] Find: `import net.minecraftforge` → Replace: `import net.neoforged`
- [ ] Update JSON loaders: `"forge:"` → `"neoforge:"`
- [ ] Check `@Mod` annotation - ensure `MOD_ID` matches

### Phase 2: Registry & Blocks (30 minutes)
- [ ] Verify `DeferredRegister` initialization
- [ ] Check `BLOCKS.register()`, `ITEMS.register()`, `ENTITY_TYPES.register()`
- [ ] Ensure all registries use `Registries.*` constants
- [ ] Test block/item registration

### Phase 3: Event Listeners (15 minutes)
- [ ] Remove `@Mod.EventBusSubscriber` annotations
- [ ] Add manual `modEventBus.addListener()` calls in mod constructor
- [ ] For each listener: `modEventBus.addListener(YourClass::methodName);`
- [ ] Test mod loads without subscriber errors

### Phase 4: Data Generators (20 minutes)
- [ ] Register providers explicitly in `DataGenerators.gatherData()`
- [ ] Fix `ResourceLocation` constructor calls
- [ ] Run `./gradlew runData` to generate blockstates/models
- [ ] If generation fails → Copy from Forge version
- [ ] Configure `build.gradle` to include generated resources

### Phase 5: Network Packets (30 minutes)
- [ ] Rewrite packet registration using `RegisterPayloadHandlersEvent`
- [ ] Update `CustomPayload` interfaces
- [ ] Update packet codec usage
- [ ] Test server-client communication

### Phase 6: Assets & Models (20 minutes)
- [ ] Verify blockstate JSONs have correct parent references
- [ ] Change item model parent: `item/generated` → `item/handheld`
- [ ] Copy textures from Forge version (if compatible)
- [ ] Verify block models reference correct templates

### Phase 7: NBT Structures (Conditional - External Tool)
- [ ] Open NBT files in Blockbench
- [ ] Add Jigsaw blocks at connection points
- [ ] Re-export as NBT overwriting originals
- [ ] Run `./gradlew runClient` to verify `/locate` works

---

## Common Errors & Fixes

### Error: "Cannot resolve symbol 'Mod'"
```java
// ❌ Wrong
@Mod.EventBusSubscriber
public class MyListener {}

// ✅ Correct
public class MyListener {
    @SubscribeEvent
    public static void yourMethod(YourEvent event) { }
}

// Then in mod constructor:
modEventBus.addListener(MyListener::yourMethod);
```

### Error: "Constructor 'ResourceLocation' is private"
```java
// ❌ Wrong (Forge & old NeoForge)
new ResourceLocation("mymod", "myname")

// ✅ Correct (NeoForge 1.21.1+)
ResourceLocation.fromNamespaceAndPath("mymod", "myname")
```

### Error: "Cannot find symbol 'ForgeRegistries'"
```java
// ❌ Wrong
Block myBlock = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(...));

// ✅ Correct
use DeferredHolder instead:
private static final DeferredHolder<Block, MyBlock> MY_BLOCK = ...
Block myBlock = MY_BLOCK.get();
```

### Error: "Item model parent 'item/generated' not found"
```json
{
  "parent": "item/generated"  // ❌ NeoForge 1.21.1 doesn't have this
}

// Change to:
{
  "parent": "item/handheld"  // ✅ This always works
}
```

### Error: "Cannot find symbol 'dataGenerator.addProvider'"
```java
// ❌ Old Forge pattern
generator.addProvider(new MyProvider(output));

// ✅ NeoForge 1.21.1 pattern
generator.addProvider(event.includeClient(), new MyProvider(output));
generator.addProvider(event.includeServer(), new MyProvider(output));
```

---

## Build Configuration Changes

### build.gradle - Key Updates

```gradle
// Handle resource duplicates (generated + source)
tasks.withType(Copy).configureEach {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

// Include generated resources in compilation
sourceSets {
    main {
        resources {
            srcDir 'src/generated/resources'   // Generated FIRST (takes precedence)
            srcDir 'src/main/resources'
        }
    }
}

// sourcesJar should also exclude duplicates
tasks.named('sourcesJar', Jar) {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
```

---

## File Locations to Update

### Critical Files (Must Update)
- `/src/main/java/com/yourmodid/YourMod.java` - Main mod class
- `/src/main/java/com/yourmodid/*/registration/*` - Registry classes
- `/src/main/java/com/yourmodid/events/*` - Event listeners
- `/src/main/java/com/yourmodid/network/*` - Packet handlers
- `/build.gradle` - Build configuration

### Asset Files (Verify Compatibility)
- `/src/main/resources/assets/*/models/item/*.json` - Item models
- `/src/generated/resources/assets/*/models/block/*.json` - Block models
- `/src/generated/resources/assets/*/blockstates/*.json` - Blockstates

### Data Files (May Need Regeneration)
- `/src/main/resources/data/*/worldgen/*` - Structure definitions
- `/src/main/resources/data/*/tags/*` - Tag files
- `/src/main/resources/data/*/recipes/*` - Recipes
- NBT structure files - Check if Jigsaw blocks present

---

## Testing Workflow

1. **Compilation**: `./gradlew clean build`
   - Should show **0 compilation errors**
   - Warnings (null safety) are okay

2. **Data Generation**: `./gradlew clean runData`
   - Check `/src/generated/resources/` for new files
   - Blockstates should match expected count

3. **Client Test**: `./gradlew runClient`
   - Items should have proper textures
   - Blocks should render in creative
   - No purple/missing texture blocks

4. **Structure Test**: (if applicable)
   - Run `/locate structure mymod:mystructure`
   - Should find coordinates
   - Check if blocks actually spawn (may require Jigsaw fixes)

---

## When Things Go Wrong

### Items Render as Purple
- Blockstates missing or broken JSON
- Item model parent missing (`item/handheld` not available)
- Texture file missing

**Fix**: Copy blockstates/models from Forge version

### DataGenerator Not Running
- Listener not registered properly
- Event not firing
- No `event.includeClient()` in provider registration

**Fix**: Verify manual listener registration in mod constructor

### Structures Locate But Don't Spawn
- NBT files missing Jigsaw blocks
- Template pool references wrong structure location
- Biome tags not set correctly

**Fix**: Edit NBT in Blockbench, add Jigsaw blocks, re-export

### Build Fails with Duplicate Files
- Generated + source resources conflict
- sourceSets misconfigured

**Fix**: Add `duplicatesStrategy = DuplicatesStrategy.EXCLUDE`

---

## Useful Commands

```bash
# Clean build from scratch
./gradlew clean build

# Generate data files only
./gradlew clean runData

# Launch client for testing
./gradlew runClient

# Launch server for testing
./gradlew runServer

# Check for compilation errors
./gradlew check

# View build reports
# Check: build/reports/problems/problems-report.html
```

---

## Key Concepts

### ResourceLocation Constructor Change
**Why?** NeoForge 1.21.1 made the constructor private to enforce namespace validation at compile time.
**Impact?** Every `new ResourceLocation(ns, path)` needs changing.
**Solution?** Use `ResourceLocation.fromNamespaceAndPath(ns, path)` instead.

### Manual Event Listener Registration
**Why?** `@Mod.EventBusSubscriber` doesn't exist in NeoForge.
**Impact?** Event handlers won't run if using Forge pattern.
**Solution?** Register listeners manually in mod constructor: `modEventBus.addListener(Class::method);`

### Item Model Parent 'generated' Broken
**Why?** NeoForge restructured model inheritance differently.
**Impact?** Items show purple/missing texture indicator.
**Solution?** All items use `item/handheld` parent instead.

### NBT Structures Require Jigsaw Blocks
**Why?** 1.21.1 Jigsaw system stricter than 1.20.1 Forge.
**Impact?** Structures locate but don't spawn physically.
**Solution?** Edit NBT in Blockbench, add Jigsaw blocks.

---

## Port Statistics (AlekiShips Example)

- **Total Files**: 150+ Java files
- **Compilation Errors**: 0 (after fixes)
- **Files Requiring Updates**: ~20 (main, registries, events, network)
- **Find/Replace Operations**: ~5-10 major regex patterns
- **Time to Port Core**: ~2-3 hours
- **Time to Debug**: ~1-2 hours
- **Time for Assets**: ~30 minutes (copy from Forge)
- **Remaining Work**: NBT structure fixes (external tool)

---

## Resources

- **NeoForge Migration Guide**: https://docs.neoforged.net
- **Official Gradle Setup**: Look at `build.gradle` in NeoForge example project
- **GitHub Issues**: Search "[NeoForge 1.21.1]" for common problems
- **Community Forum**: Check for similar mods already ported

---

**Last Updated**: January 21, 2026  
**Reference Mod**: AlekiShips (Nifty Ships) 1.0.13  
**Target Versions**: Forge 1.20.1 → NeoForge 1.21.1
