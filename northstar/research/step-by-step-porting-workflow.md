# Step-by-Step Porting Workflow
**Forge 1.20.x → NeoForge 1.21.1**

This guide provides a proven workflow for porting Minecraft mods to NeoForge 1.21.1.

---

## Phase 1: Pre-Migration Setup

### Step 1.1: Backup & Version Control
```bash
# Create backup
cp -r mymod mymod-1.20-backup

# Initialize git if not already done
cd mymod
git init
git add .
git commit -m "Pre-migration snapshot (Forge 1.20.x)"
git tag forge-1.20-final
```

### Step 1.2: Document Current State
Create a checklist of mod features:
- [ ] List all custom blocks
- [ ] List all custom items
- [ ] List all custom entities
- [ ] List all custom recipes
- [ ] List all custom loot tables
- [ ] List all custom dimensions
- [ ] List all networking packets
- [ ] List all client rendering code
- [ ] List all config files
- [ ] List all integrations (JEI, Patchouli, etc.)

### Step 1.3: Test Baseline
Ensure mod compiles and runs on 1.20.x:
```bash
gradlew clean build
# Launch client/server, test core features
```

---

## Phase 2: Build System Migration

### Step 2.1: Update build.gradle
Replace ForgeGradle with ModDevGradle:

```gradle
plugins {
    id 'java-library'
    id 'eclipse'
    id 'idea'
    id 'maven-publish'
    id 'net.neoforged.moddev' version '2.0.28-beta'
}

version = project.mod_version
group = project.mod_group_id

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

neoForge {
    version = project.neo_version
    
    parchment {
        minecraftVersion = project.parchment_minecraft_version
        mappingsVersion = project.parchment_mappings_version
    }
    
    runs {
        configureEach {
            systemProperty 'forge.logging.console.level', 'debug'
        }
        
        client {
            client()
        }
        
        server {
            server()
            programArgument '--nogui'
        }
        
        data {
            data()
            programArguments.addAll '--mod', project.mod_id,
                '--all',
                '--output', file('src/generated/resources/').getAbsolutePath(),
                '--existing', file('src/main/resources/').getAbsolutePath()
        }
    }
    
    mods {
        "${mod_id}" {
            sourceSet sourceSets.main
        }
    }
}

dependencies {
    // No explicit minecraft dependency
    
    // Optional: JEI/REI
    // compileOnly "mezz.jei:jei-${minecraft_version}-neoforge-api:${jei_version}"
    // runtimeOnly "mezz.jei:jei-${minecraft_version}-neoforge:${jei_version}"
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
}
```

### Step 2.2: Update gradle.properties
```properties
org.gradle.jvmargs=-Xmx4G
org.gradle.daemon=false

# Minecraft & NeoForge
minecraft_version=1.21.1
minecraft_version_range=[1.21.1,1.22)
neo_version=21.1.80
neo_version_range=[21.1,21.2)
loader_version_range=[4,)

# Parchment (optional)
parchment_minecraft_version=1.21
parchment_mappings_version=2024.07.28

# Mod Info
mod_id=yourmodid
mod_name=YourMod
mod_license=MIT
mod_version=2.0.0
mod_group_id=com.yourname.yourmod
mod_authors=YourName
mod_description=Your mod description

# JEI (optional)
jei_version=19.17.3.178
```

### Step 2.3: Update gradle-wrapper.properties
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.10.2-bin.zip
```

### Step 2.4: Update mods.toml
```toml
modLoader="neoforge"
loaderVersion="${loader_version_range}"
license="${mod_license}"

[[mods]]
modId="${mod_id}"
version="${mod_version}"
displayName="${mod_name}"
description='''${mod_description}'''
authors="${mod_authors}"

[[dependencies.${mod_id}]]
    modId="neoforge"
    type="required"
    versionRange="${neo_version_range}"
    ordering="NONE"
    side="BOTH"

[[dependencies.${mod_id}]]
    modId="minecraft"
    type="required"
    versionRange="${minecraft_version_range}"
    ordering="NONE"
    side="BOTH"
```

### Step 2.5: Test Build System
```bash
gradlew clean
gradlew tasks --all  # Verify NeoForge tasks available
gradlew classes      # Should fail with compilation errors (expected)
```

**Success Criteria:** Build system runs, compilation fails with API errors (not build errors).

---

## Phase 3: Package & Import Updates

### Step 3.1: Global Package Rename
Use IDE "Replace in Path" or sed:

```bash
# Forge → NeoForge packages
find src -name "*.java" -type f -exec sed -i 's/net.minecraftforge/net.neoforged.neoforge/g' {} +
find src -name "*.java" -type f -exec sed -i 's/import net.minecraftforge.fml/import net.neoforged.fml/g' {} +

# Common replacements
# net.minecraftforge.api → net.neoforged.neoforge.common
# net.minecraftforge.event → net.neoforged.neoforge.event
# net.minecraftforge.network → net.neoforged.neoforge.network
```

**IntelliJ IDEA Method:**
1. `Ctrl+Shift+R` (Replace in Path)
2. Find: `net.minecraftforge.fml`
3. Replace: `net.neoforged.fml`
4. Scope: Project Files
5. Click "Replace All"

### Step 3.2: Fix Mixin Config
Update `yourmod.mixins.json`:
```json
{
  "required": true,
  "minVersion": "0.8.5",
  "package": "com.yourname.yourmod.mixins",
  "compatibilityLevel": "JAVA_21",
  "refmap": "yourmod.refmap.json",
  "mixins": [],
  "client": [],
  "injectors": {
    "defaultRequire": 1
  }
}
```

### Step 3.3: Compile & Review Errors
```bash
gradlew compileJava 2>&1 | tee errors.txt
wc -l errors.txt  # Count errors
```

Create error categorization:
- Registry errors
- Networking errors
- Rendering errors
- Recipe errors
- Loot errors
- Config errors
- Other

---

## Phase 4: Iterative Error Resolution

### Step 4.1: Priority Order
Fix errors in this order for best efficiency:

1. **Registry & Entrypoint** (blocks crashes early)
2. **Build Infrastructure** (gradle, mixins)
3. **Networking** (affects many systems)
4. **Core Game Logic** (entities, items, blocks)
5. **Recipes & Loot** (data-driven)
6. **Rendering** (client-only)
7. **Config & Serialization** (isolated)
8. **Integration/Compat** (optional features)

### Step 4.2: Batch Similar Errors
Group and fix related errors together:

**Example Batch: Explosion API**
```bash
# Find all explosion-related errors
grep -n "Explosion" errors.txt > explosion-errors.txt

# Fix all in one session:
# - CannonballExplosion.java
# - CannonballEntity.java  
# - Any other explosion usage
```

### Step 4.3: Compile-Test-Fix Loop
```bash
# Quick compile (no tests)
gradlew --no-daemon compileJava

# Count remaining errors
gradlew compileJava 2>&1 | grep "error:" | wc -l

# Target: reduce by 10-20 errors per iteration
```

### Step 4.4: Track Progress
Keep a progress log:
```
Session 1: 150 errors → 120 errors (registries, networking)
Session 2: 120 errors → 85 errors (entities, blocks)
Session 3: 85 errors → 45 errors (recipes, rendering)
Session 4: 45 errors → 14 errors (loot, explosions)
Session 5: 14 errors → 0 errors (final fixes)
```

---

## Phase 5: Specific API Migrations

### Step 5.1: Explosion API (High Priority)
- [ ] Update constructor signatures
- [ ] Replace `getPosition()` with Vec3 access
- [ ] Replace `getDamageSource()` with field storage
- [ ] Add explosion parameter to `ignoreExplosion()`
- [ ] Update `ClientboundExplodePacket` calls

### Step 5.2: Loot System
- [ ] Replace `getLootData()` with `reloadableRegistries()`
- [ ] Change `ResourceLocation` to `ResourceKey<LootTable>`
- [ ] Rename `KILLER_ENTITY` → `ATTACKING_ENTITY`
- [ ] Rename `DIRECT_KILLER_ENTITY` → `DIRECT_ATTACKING_ENTITY`

### Step 5.3: Recipe System
- [ ] Change `Container` to `SingleRecipeInput` in CachedCheck
- [ ] Wrap ItemStacks in `SingleRecipeInput` for recipe calls
- [ ] Change `Recipe<?>` to `RecipeHolder<?>` in lists
- [ ] Use `.value()` to extract recipe from holder
- [ ] Update recipe serialization

### Step 5.4: Brewing System
- [ ] Get `PotionBrewing` instance from level
- [ ] Replace `brewPotions()` with manual mix logic
- [ ] Update all static calls to instance methods
- [ ] Rename `isValidInput()` → `isInput()`
- [ ] Rename `isValidIngredient()` → `isIngredient()`

### Step 5.5: Block Entity Data
- [ ] Replace `BlockItem.getBlockEntityData()` with DataComponents
- [ ] Use `itemStack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY)`
- [ ] Replace private constants with custom ones
- [ ] Update write operations to use CustomData

### Step 5.6: Banner Rendering
- [ ] Remove `BannerBlockEntity.getItemPatterns()` calls
- [ ] Get patterns via `DataComponents.BANNER_PATTERNS`
- [ ] Update `renderPatterns()` signature to include DyeColor

### Step 5.7: Entity Data Serializers
- [ ] Replace `simpleEnum()` with `forValueType(ByteBufCodecs.idMapper())`
- [ ] Replace `optional()` with custom StreamCodec implementation
- [ ] Replace `simple()` with `forValueType(StreamCodec.of())`
- [ ] Add required `copy()` method to custom serializers

### Step 5.8: Rendering Updates
- [ ] Remove `endVertex()` calls from VertexConsumer chains
- [ ] Update passenger positioning overrides
- [ ] Fix `lerpTo()` calls (remove teleport parameter)
- [ ] Add `codec()` implementation to custom blocks

### Step 5.9: Dimension Travel
- [ ] Change `changeDimension(ServerLevel)` to `changeDimension(DimensionTransition)`
- [ ] Extract level/pos/rotation from transition parameter

### Step 5.10: Config Registration
- [ ] Add `.getActiveContainer()` to `ModLoadingContext.get().registerConfig()` calls

---

## Phase 6: Testing & Validation

### Step 6.1: Compilation Success
```bash
gradlew clean build
# Should complete with 0 errors, warnings OK
```

### Step 6.2: In-Game Testing Checklist
Launch client:
```bash
gradlew runClient
```

Test systematically:
- [ ] Mod loads without crash
- [ ] Main menu appears
- [ ] Create new world
- [ ] All custom items appear in creative tabs
- [ ] All custom blocks place correctly
- [ ] All custom entities spawn and behave correctly
- [ ] Recipes work in crafting table
- [ ] Loot tables drop items
- [ ] Networking works (if applicable)
- [ ] Config loads/saves
- [ ] Render effects display correctly
- [ ] No console errors/warnings

### Step 6.3: Server Testing
```bash
gradlew runServer
```

Test:
- [ ] Server starts without crash
- [ ] World generates
- [ ] Player can join
- [ ] Gameplay functions match client
- [ ] No desync issues

### Step 6.4: Data Generation
```bash
gradlew runData
```

Verify generated resources match expectations.

---

## Phase 7: Cleanup & Documentation

### Step 7.1: Code Cleanup
- [ ] Remove commented-out old code
- [ ] Organize imports
- [ ] Format code consistently
- [ ] Update JavaDoc for changed APIs
- [ ] Remove unused imports

### Step 7.2: Version Tagging
```bash
git add .
git commit -m "Complete NeoForge 1.21.1 migration"
git tag neoforge-1.21.1-v2.0.0
```

### Step 7.3: Update Documentation
Update:
- README.md (new version requirements)
- CHANGELOG.md (migration notes)
- Build instructions
- Mod compatibility notes

### Step 7.4: Create Migration Guide
Document any:
- Breaking changes for users
- New features from 1.21
- Config migration steps
- World upgrade notes

---

## Phase 8: Release Preparation

### Step 8.1: Final Testing
- [ ] Clean install test
- [ ] Test with real world saves (if applicable)
- [ ] Test mod compatibility
- [ ] Performance profiling
- [ ] Memory leak check

### Step 8.2: Build Release
```bash
gradlew clean build
# Artifact in: build/libs/yourmod-2.0.0.jar
```

### Step 8.3: Update Mod Platforms
Update on:
- [ ] CurseForge
- [ ] Modrinth
- [ ] GitHub Releases

Include:
- Changelog
- Known issues
- Migration guide link

---

## Common Pitfalls & Solutions

### Pitfall 1: Gradle Cache Corruption
**Symptom:** Strange build errors, inconsistent failures  
**Solution:**
```bash
gradlew clean
rm -rf .gradle/ build/
gradlew --refresh-dependencies build
```

### Pitfall 2: Java Version Mismatch
**Symptom:** "invalid target release: 21"  
**Solution:**
```bash
java -version  # Ensure Java 21
# Set JAVA_HOME to Java 21 JDK
export JAVA_HOME=/path/to/jdk-21  # Linux/Mac
set JAVA_HOME=C:\path\to\jdk-21   # Windows
```

### Pitfall 3: Mixing Old & New APIs
**Symptom:** Compilation succeeds but runtime crashes  
**Solution:** Search for old API patterns:
```bash
grep -r "net.minecraftforge" src/  # Should find none
grep -r "getLootData" src/          # Should find none
grep -r "getBlockEntityData" src/   # Should find none
```

### Pitfall 4: Incomplete Migration
**Symptom:** Some features work, others broken  
**Solution:** Use comprehensive testing checklist (Phase 6).

---

## Time Estimates

Based on AlekiShips port (medium-large mod):
- Phase 1: 30 min
- Phase 2: 1-2 hours
- Phase 3: 30 min
- Phase 4-5: 8-12 hours (depends on mod size)
- Phase 6: 2-3 hours
- Phase 7-8: 1 hour

**Total: 1-2 days** for experienced modder on medium mod.

---

## Emergency Rollback

If migration fails critically:
```bash
git checkout forge-1.20-final
# Or restore from backup
cp -r mymod-1.20-backup/* mymod/
```

---

**Workflow Version:** 1.0 (January 2026)  
**Tested On:** AlekiShips 1.20.x → 1.21.1 (Jan 2026)
