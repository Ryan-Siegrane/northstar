# CompressedCreativity: Forge 1.20.1 to NeoForge 1.21.1 Migration Log

**Date:** February 2, 2026  
**Source Version:** Forge 1.20.1  
**Target Version:** NeoForge 1.21.1  
**Status:** ✅ Successfully Running

---

## Table of Contents
1. [Overview](#overview)
2. [Dependencies & Build Configuration](#dependencies--build-configuration)
3. [Compilation Errors & Fixes](#compilation-errors--fixes)
4. [Runtime Errors & Fixes](#runtime-errors--fixes)
5. [API Changes Reference](#api-changes-reference)
6. [Final Configuration](#final-configuration)

---

## Overview

This document records every problem encountered and fix applied during the port of CompressedCreativity mod from Forge 1.20.1 to NeoForge 1.21.1.

### Key Version Changes
| Component | Old Version | New Version |
|-----------|-------------|-------------|
| Minecraft | 1.20.1 | 1.21.1 |
| Mod Loader | Forge | NeoForge 21.1.206 |
| Java | 17 | 21 |
| Create | 0.5.x | 6.0.9 |
| PneumaticCraft | 6.x | 8.2.16 |
| Registrate | 1.1.x | 1.3.0+67 |
| Flywheel | 0.6.x | 1.0.6 |
| Ponder | (integrated) | 1.0.81+mc1.21.1 |

---

## Dependencies & Build Configuration

### Problem 1: NeoForge Version Too Old
**Error:** Create/Ponder required a newer NeoForge version  
**File:** `gradle/libs.versions.toml`  
**Fix:** Updated NeoForge from 21.1.197 to 21.1.206

```toml
# Before
neoforge = "21.1.197"

# After
neoforge = "21.1.206"
```

### Problem 2: Mixin Configuration Invalid
**Error:** `MixinInitialisationError` - mixin config was placeholder text  
**File:** `neoforge/src/main/resources/mixins.compressedcreativity.json`  
**Fix:** Replaced placeholder comment with valid JSON configuration

```json
{
  "required": true,
  "package": "com.lgmrszd.compressedcreativity.mixin",
  "compatibilityLevel": "JAVA_21",
  "refmap": "mixins.compressedcreativity.refmap.json",
  "mixins": [
    "create.AirCurrentMixin",
    "create.BackTankUtilMixin",
    "create.BracketBlockMixin",
    "create.ChuteBlockEntityMixin"
  ],
  "client": [
    "create.BackTankUtilMixinClient"
  ],
  "injectors": {
    "defaultRequire": 1
  },
  "minVersion": "0.8"
}
```

---

## Compilation Errors & Fixes

### Problem 3: Registrate Generic Type Parameters Changed
**Error:** `RegistryEntry<?>` and `ItemProviderEntry<?>` require 2 type parameters  
**File:** `CCPonder.java`  
**Cause:** Registrate 1.3.x changed RegistryEntry to require both registry type and value type  
**Fix:** Added second type parameter

```java
// Before
RegistryEntry<?> entry
ItemProviderEntry<?> item

// After  
RegistryEntry<?, ?> entry
ItemProviderEntry<?, ?> item
```

### Problem 4: Block.use() Method Signature Changed
**Error:** Method `use()` does not exist  
**File:** `AdvancedAirBlowerBlock.java`  
**Cause:** MC 1.21 renamed and changed the signature of block interaction methods  
**Fix:** Changed method name and signature

```java
// Before
@Override
protected InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, 
                                 Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
    // ... returns InteractionResult
}

// After
@Override
protected ItemInteractionResult useItemOn(ItemStack stack, BlockState pState, Level pLevel, 
                                           BlockPos pPos, Player pPlayer, InteractionHand pHand, 
                                           BlockHitResult pHit) {
    // ... returns ItemInteractionResult
}
```

**Additional Change:** Lambda callback method also changed:
```java
// Before
return onBlockEntityUse(pState, pLevel, pPos, te -> { ... });

// After
return onBlockEntityUseItemOn(pState, pLevel, pPos, te -> { ... });
```

### Problem 5: Capability Access Pattern Changed
**Error:** `getCapability()` method not found on ItemStack/BlockEntity  
**Files:** `TooltipEventHandler.java`, `PonderScenes.java`  
**Cause:** NeoForge 1.21 completely rewrote the capability system - capabilities are now queried from Level, not from objects directly  
**Fix:** Use PNCCapabilities helper methods

```java
// Before (Item capability)
stack.getCapability(PNCCapabilities.AIR_HANDLER_ITEM_CAPABILITY).ifPresent(handler -> {
    // use handler
});

// After (Item capability)
PNCCapabilities.getAirHandler(stack).ifPresent(handler -> {
    // use handler
});

// Before (BlockEntity capability)
te.getCapability(PNCCapabilities.AIR_HANDLER_MACHINE_CAPABILITY).ifPresent(handler -> {
    // use handler
});

// After (BlockEntity capability)  
PNCCapabilities.getAirHandler(te).ifPresent(handler -> {
    // use handler
});
```

### Problem 6: DistExecutor Removed
**Error:** `DistExecutor.unsafeCallWhenOn()` method not found  
**File:** `BackTankUtilMixinClient.java`  
**Cause:** NeoForge removed DistExecutor - use `@OnlyIn(Dist.CLIENT)` annotation and direct calls instead  
**Fix:** Since the class was already `@OnlyIn(Dist.CLIENT)`, removed DistExecutor wrapper and called directly

```java
// Before
@Inject(...)
private static void onCanAbsorbDamage(...) {
    DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> {
        Player player = Minecraft.getInstance().player;
        // ...
    });
}

// After
@Inject(...)
private static void onCanAbsorbDamage(...) {
    Player player = Minecraft.getInstance().player;
    // ... (direct call, class is already @OnlyIn(Dist.CLIENT))
}
```

---

## Runtime Errors & Fixes

### Problem 7: Non-Functional Mixin in Config
**Error:** `MixinInitialisationError: BacktankBlockEntityMixin class not found`  
**File:** `mixins.compressedcreativity.json`  
**Cause:** `BacktankBlockEntityMixin.java` had its entire implementation commented out (marked TODO for capability API rewrite)  
**Fix:** Removed the non-functional mixin from the configuration

```json
// Before
"mixins": [
    "create.AirCurrentMixin",
    "create.BacktankBlockEntityMixin",  // <-- This was broken
    "create.BackTankUtilMixin",
    "create.BracketBlockMixin",
    "create.ChuteBlockEntityMixin"
]

// After
"mixins": [
    "create.AirCurrentMixin",
    "create.BackTankUtilMixin",
    "create.BracketBlockMixin",
    "create.ChuteBlockEntityMixin"
]
```

### Problem 8: EventBusSubscriber Without SubscribeEvent Methods
**Error:** `IllegalArgumentException: class X has no @SubscribeEvent methods, but register was called anyway`  
**Files:** `CompressedCreativity.java`, `CCCreativeTabs.java`, `CCMisc.java`  
**Cause:** NeoForge 1.21 enforces that classes registered to event bus must have @SubscribeEvent methods

**Fix 1 - Main mod class:** Remove direct bus registration when using addListener()
```java
// Before
NeoForge.EVENT_BUS.register(this);
NeoForge.EVENT_BUS.addListener(this::serverStart);

// After
NeoForge.EVENT_BUS.addListener(this::serverStart);
```

**Fix 2 - CCCreativeTabs:** Remove @EventBusSubscriber annotation (no event handlers)
```java
// Before
@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public class CCCreativeTabs { ... }

// After
public class CCCreativeTabs { ... }
```

**Fix 3 - CCMisc:** Remove @EventBusSubscriber annotation (no event handlers)
```java
// Before
@EventBusSubscriber
public class CCMisc { ... }

// After
public class CCMisc { ... }
```

### Problem 9: Missing Client Handler for PNC Upgrade
**Error:** `NullPointerException: Null client-handler for upgrade handler 'compressedcreativity:mechanical_visor'`  
**File:** `CompressedCreativity.java`  
**Cause:** `CCClientSetup.init()` was commented out, so client-side armor upgrade handlers weren't registered  
**Fix:** Uncommented CCClientSetup.init()

```java
// Before
private void doClientStuff(final FMLClientSetupEvent event) {
    // TODO: Fix client setup - temporarily disabled
    // CCClientSetup.init(event);
}

// After
private void doClientStuff(final FMLClientSetupEvent event) {
    CCClientSetup.init(event);
}
```

### Problem 10: Duplicate Creative Tab Items
**Error:** `IllegalArgumentException: Itemstack 1 compressedcreativity:mechanical_visor_upgrade already exists in the tab's list`  
**File:** `CCCreativeTabs.java`  
**Cause:** Items were being added twice - once by Registrate via `setCreativeTab()` and again manually in the creative tab builder  
**Fix:** Removed manual item addition since Registrate handles it

```java
// Before
public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BASE_CREATIVE_TAB = REGISTER.register("base",
    () -> CreativeModeTab.builder()
        .title(...)
        .icon(...)
        .displayItems((params, output) -> {
            List<ItemStack> items = CompressedCreativity.REGISTRATE.getAll(Registries.ITEM)
                    .stream()
                    .map((regItem) -> new ItemStack(regItem.get()))
                    .toList();
            output.acceptAll(items);  // DUPLICATE!
        })
        .build());

// After
public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BASE_CREATIVE_TAB = REGISTER.register("base",
    () -> CreativeModeTab.builder()
        .title(...)
        .icon(...)
        // Note: Items are added automatically by Registrate via setCreativeTab()
        .build());
```

---

## API Changes Reference

### Block Interaction Methods (MC 1.21)
| Old Method | New Method | Return Type |
|------------|------------|-------------|
| `use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)` | `useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)` | `ItemInteractionResult` |
| `onBlockEntityUse(...)` | `onBlockEntityUseItemOn(...)` | `ItemInteractionResult` |

### Capability System (NeoForge 1.21)
| Old Pattern | New Pattern |
|-------------|-------------|
| `stack.getCapability(CAP).ifPresent(...)` | `PNCCapabilities.getAirHandler(stack).ifPresent(...)` |
| `blockEntity.getCapability(CAP).ifPresent(...)` | `PNCCapabilities.getAirHandler(blockEntity).ifPresent(...)` |
| `level.getCapability(CAP, pos, side)` | `level.getCapability(CAP, pos, side)` (same) |

### Event Registration (NeoForge 1.21)
| Pattern | Requirement |
|---------|-------------|
| `@EventBusSubscriber` on class | Must have at least one `@SubscribeEvent` method |
| `eventBus.register(object)` | Object must have `@SubscribeEvent` methods |
| `eventBus.addListener(method)` | No annotation required on method |

### DistExecutor Replacement
| Old Pattern | New Pattern |
|-------------|-------------|
| `DistExecutor.unsafeCallWhenOn(Dist.CLIENT, ...)` | Use `@OnlyIn(Dist.CLIENT)` and direct calls |
| `DistExecutor.safeRunWhenOn(...)` | Use `FMLEnvironment.dist` check |

### Registrate Type Parameters
| Old | New |
|-----|-----|
| `RegistryEntry<?>` | `RegistryEntry<?, ?>` |
| `ItemProviderEntry<?>` | `ItemProviderEntry<?, ?>` |

---

## Final Configuration

### Working libs.versions.toml
```toml
[versions]
minecraft = "1.21.1"
neoforge = "21.1.206"
create = "6.0.9"
ponder = "1.0.81+mc1.21.1"
flywheel = "1.0.6"
registrate = "1.3.0+67"
pneumaticcraft = "8.2.16"
```

### Working Mixin Configuration
```json
{
  "required": true,
  "package": "com.lgmrszd.compressedcreativity.mixin",
  "compatibilityLevel": "JAVA_21",
  "refmap": "mixins.compressedcreativity.refmap.json",
  "mixins": [
    "create.AirCurrentMixin",
    "create.BackTankUtilMixin", 
    "create.BracketBlockMixin",
    "create.ChuteBlockEntityMixin"
  ],
  "client": [
    "create.BackTankUtilMixinClient"
  ],
  "injectors": {
    "defaultRequire": 1
  },
  "minVersion": "0.8"
}
```

---

## Remaining Issues (Non-Critical)

These are warnings that don't prevent the mod from running:

1. **Missing Model Files** - Many item/block models are missing (e.g., `mesh_haunted.json`, `mechanical_visor_upgrade.json`)
2. **Missing Blockstate Variants** - Blockstate files need updating for new block states
3. **BacktankBlockEntityMixin Disabled** - Needs rewrite for new capability API
4. **Unknown Upgrade ID Warning** - `compressedcreativity:block_tracker_module_kinetic` not registered properly

---

## Summary

The port from Forge 1.20.1 to NeoForge 1.21.1 required:

1. **10 distinct fixes** across compilation and runtime errors
2. **Major API changes** in capabilities, block interactions, and event registration
3. **Mixin system** updates for Java 21 compatibility
4. **Dependency updates** across all major libraries

The mod now successfully:
- ✅ Compiles without errors
- ✅ Loads in the mod list
- ✅ Allows world creation and gameplay
- ✅ Shuts down cleanly

Total session time: ~30 minutes of active debugging
