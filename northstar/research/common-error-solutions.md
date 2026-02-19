# Common Compilation Errors & Solutions

Quick reference for fixing common errors when porting Forge 1.20.x → NeoForge 1.21.1

---

## Error Patterns

### 1. "cannot find symbol: method getLootData()"
```
error: cannot find symbol
    serverLevel.getServer().getLootData().getLootTable(resourcelocation);
                           ^
  symbol:   method getLootData()
  location: class MinecraftServer
```

**Cause:** Loot system refactored  
**Solution:**
```java
// OLD
server.getLootData().getLootTable(resourceLocation);

// NEW
ResourceKey<LootTable> key = ...; // Convert ResourceLocation to ResourceKey
server.reloadableRegistries().getLootTable(key);
```

---

### 2. "cannot find symbol: variable KILLER_ENTITY"
```
error: cannot find symbol
    .withOptionalParameter(LootContextParams.KILLER_ENTITY, entity)
                                            ^
  symbol:   variable KILLER_ENTITY
```

**Cause:** Loot context params renamed  
**Solution:**
```java
// OLD
LootContextParams.KILLER_ENTITY
LootContextParams.DIRECT_KILLER_ENTITY

// NEW
LootContextParams.ATTACKING_ENTITY
LootContextParams.DIRECT_ATTACKING_ENTITY
```

---

### 3. "type argument Container is not within bounds of type-variable I"
```
error: type argument Container is not within bounds of type-variable I
    private final RecipeManager.CachedCheck<Container, ? extends Recipe> quickCheck;
                                            ^
  where I is a type-variable:
    I extends RecipeInput declared in interface CachedCheck
```

**Cause:** Recipe system now requires RecipeInput instead of Container  
**Solution:**
```java
// OLD
RecipeManager.CachedCheck<Container, ? extends AbstractCookingRecipe>

// NEW
RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe>

// When using:
quickCheck.getRecipeFor(new SingleRecipeInput(itemStack), level)
```

---

### 4. "incompatible types: AbstractEntity cannot be converted to SingleRecipeInput"
```
error: incompatible types: MyFurnaceEntity cannot be converted to SingleRecipeInput
    recipe.assemble(this, registryAccess)
                    ^
```

**Cause:** Recipe.assemble() requires SingleRecipeInput  
**Solution:**
```java
// OLD
recipe.assemble(this, registryAccess)
quickCheck.getRecipeFor(this, level)

// NEW
ItemStack input = this.getItem(SLOT_INPUT);
recipe.assemble(new SingleRecipeInput(input), registryAccess)
quickCheck.getRecipeFor(new SingleRecipeInput(input), level)
```

---

### 5. "incompatible types: List<Recipe<?>> cannot be converted to Collection<RecipeHolder<?>>"
```
error: incompatible types: List<Recipe<?>> cannot be converted to Collection<RecipeHolder<?>>
    player.awardRecipes(list);
                        ^
```

**Cause:** Recipe type changed to RecipeHolder wrapper  
**Solution:**
```java
// OLD
List<Recipe<?>> list = Lists.newArrayList();
for (Recipe<?> recipe : list) {
    float exp = ((AbstractCookingRecipe) recipe).getExperience();
}

// NEW
List<RecipeHolder<?>> list = Lists.newArrayList();
for (RecipeHolder<?> holder : list) {
    float exp = ((AbstractCookingRecipe) holder.value()).getExperience();
}
```

---

### 6. "cannot find symbol: method brewPotions()"
```
error: cannot find symbol
    BrewingRecipeRegistry.brewPotions(itemStacks, itemstack, SLOTS);
                         ^
  symbol:   method brewPotions(NonNullList<ItemStack>,ItemStack,int[])
```

**Cause:** Brewing API changed from static to instance methods  
**Solution:**
```java
// OLD
BrewingRecipeRegistry.brewPotions(itemStacks, ingredient, slots);

// NEW
PotionBrewing brewing = level.potionBrewing();
for (int slot : slots) {
    if (slot < INGREDIENT_SLOT) {
        ItemStack potion = itemStacks.get(slot);
        if (!potion.isEmpty() && brewing.hasMix(potion, ingredient)) {
            ItemStack result = brewing.mix(ingredient, potion);
            if (!result.isEmpty()) {
                itemStacks.set(slot, result);
            }
        }
    }
}
```

---

### 7. "non-static method isIngredient(ItemStack) cannot be referenced from a static context"
```
error: non-static method isIngredient(ItemStack) cannot be referenced from a static context
    if (!PotionBrewing.isIngredient(itemstack)) {
                      ^
```

**Cause:** PotionBrewing methods now instance-based  
**Solution:**
```java
// OLD
PotionBrewing.isIngredient(itemStack)
BrewingRecipeRegistry.isValidInput(itemStack)
BrewingRecipeRegistry.isValidIngredient(itemStack)

// NEW
PotionBrewing brewing = level.potionBrewing();
brewing.isIngredient(itemStack)
brewing.isInput(itemStack)  // Note: method renamed
```

---

### 8. "cannot find symbol: method getBlockEntityData(ItemStack)"
```
error: cannot find symbol
    final CompoundTag tag = BlockItem.getBlockEntityData(itemStack);
                                     ^
  symbol:   method getBlockEntityData(ItemStack)
```

**Cause:** Block entity data moved to DataComponents  
**Solution:**
```java
// OLD
import net.minecraft.world.item.BlockItem;
CompoundTag tag = BlockItem.getBlockEntityData(itemStack);

// NEW
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

CustomData data = itemStack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
if (!data.isEmpty()) {
    CompoundTag tag = data.copyTag();
    // Use tag
}
```

---

### 9. "TAG_NOTE_BLOCK_SOUND has private access in SkullBlockEntity"
```
error: TAG_NOTE_BLOCK_SOUND has private access in SkullBlockEntity
    tag.putString(SkullBlockEntity.TAG_NOTE_BLOCK_SOUND, value);
                                  ^
```

**Cause:** Constant made private in vanilla  
**Solution:**
```java
// OLD
SkullBlockEntity.TAG_NOTE_BLOCK_SOUND

// NEW - Define your own constant
private static final String TAG_NOTE_BLOCK_SOUND = "note_block_sound";
tag.putString(TAG_NOTE_BLOCK_SOUND, value);
```

---

### 10. "cannot find symbol: method getItemPatterns(ItemStack)"
```
error: cannot find symbol
    BannerBlockEntity.getItemPatterns(bannerItem)
                     ^
  symbol:   method getItemPatterns(ItemStack)
```

**Cause:** Banner pattern API changed to DataComponents  
**Solution:**
```java
// OLD
List<Pair<Holder<BannerPattern>, DyeColor>> patterns = 
    BannerBlockEntity.createPatterns(color, BannerBlockEntity.getItemPatterns(itemStack));

// NEW
import net.minecraft.core.component.DataComponents;
BannerPatternLayers patterns = itemStack.getOrDefault(
    DataComponents.BANNER_PATTERNS, 
    BannerPatternLayers.EMPTY
);
```

---

### 11. "no suitable method found for renderPatterns()"
```
error: no suitable method found for renderPatterns(PoseStack,MultiBufferSource,int,int,ModelPart,Material,boolean,List<Pair<Holder<BannerPattern>,DyeColor>>)
    method BannerRenderer.renderPatterns(...DyeColor,BannerPatternLayers) is not applicable
```

**Cause:** Method signature changed  
**Solution:**
```java
// OLD
BannerRenderer.renderPatterns(poseStack, buffer, light, overlay, flag, 
    base, true, patternList);

// NEW
BannerItem item = (BannerItem) itemStack.getItem();
BannerPatternLayers patterns = itemStack.getOrDefault(
    DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);

BannerRenderer.renderPatterns(poseStack, buffer, light, overlay, flag,
    base, true, item.getColor(), patterns);
```

---

### 12. "cannot find symbol: method registerConfig(Type,ModConfigSpec)"
```
error: cannot find symbol
    ModLoadingContext.get().registerConfig(type, spec);
                           ^
  symbol:   method registerConfig(Type,ModConfigSpec)
```

**Cause:** API requires active container  
**Solution:**
```java
// OLD
ModLoadingContext.get().registerConfig(type, spec);

// NEW
ModLoadingContext.get().getActiveContainer().registerConfig(type, spec);
```

---

### 13. "cannot find symbol: method simpleEnum(Class<DyeColor>)"
```
error: cannot find symbol
    EntityDataSerializer.simpleEnum(DyeColor.class)
                        ^
  symbol:   method simpleEnum(Class<DyeColor>)
```

**Cause:** EntityDataSerializer factory methods replaced with StreamCodec  
**Solution:**
```java
// OLD
EntityDataSerializer.simpleEnum(DyeColor.class)

// NEW
import net.minecraft.network.codec.ByteBufCodecs;
EntityDataSerializer.forValueType(
    ByteBufCodecs.idMapper(i -> DyeColor.values()[i], DyeColor::ordinal)
)
```

---

### 14. "method does not override or implement a method from a supertype"
```
error: method does not override or implement a method from a supertype
    @Override
    ^
    protected Vec3 collide(Vec3 pVec) { }
```

**Cause:** Method became private in parent class  
**Solution:**
```java
// If not critical, remove the override:
// @Override  ← Remove this
// protected Vec3 collide(Vec3 pVec) { }  ← Remove entire method

// If needed, use alternative public collision methods or mixins
```

---

### 15. "cannot find symbol: method getPosition()"
```
error: cannot find symbol
    explosion.getPosition()
             ^
  symbol:   method getPosition()
```

**Cause:** Explosion helper methods removed  
**Solution:**
```java
// OLD
Vec3 pos = explosion.getPosition();

// NEW - use accessor mixin or direct fields
@Mixin(Explosion.class)
public interface ExplosionAccessor {
    @Accessor double x();
    @Accessor double y();
    @Accessor double z();
}

ExplosionAccessor accessor = (ExplosionAccessor) explosion;
Vec3 pos = new Vec3(accessor.x(), accessor.y(), accessor.z());
```

---

### 16. "reached end of file while parsing"
```
error: reached end of file while parsing
}
^
```

**Cause:** Mismatched braces, often from incomplete multi-replace  
**Solution:**
1. Count opening `{` and closing `}` braces
2. Use IDE's "Go to Matching Brace" feature
3. Check recent edits for incomplete replacements
4. Look for double-pasted code blocks

---

### 17. "variable X is already defined in method"
```
error: variable explosionPos is already defined in method explode()
    final Vec3 explosionPos = new Vec3(...);
               ^
```

**Cause:** Variable declared multiple times in same scope  
**Solution:**
```java
// BAD - duplicate declaration
final Vec3 explosionPos = new Vec3(x, y, z);
// ... some code ...
final Vec3 explosionPos = new Vec3(x, y, z);  // ERROR

// GOOD - single declaration, reuse
final Vec3 explosionPos = new Vec3(x, y, z);
// ... use explosionPos multiple times ...
```

---

### 18. "no suitable constructor found for Explosion()"
```
error: no suitable constructor found for Explosion(Level,Entity,DamageSource,...)
    super(pLevel, pSource, pDamageSource, pDamageCalculator, x, y, z, radius, ...);
    ^
```

**Cause:** Explosion constructor signature changed  
**Solution:**
```java
// OLD (1.20)
super(pLevel, pSource, pDamageSource, pDamageCalculator, 
    x, y, z, radius, blockInteraction, 
    particles, emitter, sound);

// NEW (1.21) - DamageSource/DamageCalculator removed, List<BlockPos> added
super(pLevel, pSource, 
    x, y, z, radius,
    java.util.List.of(),  // explosion positions
    blockInteraction, 
    particles, emitter, sound);

// Store damage source separately if needed
this.damageSource = pDamageSource != null 
    ? pDamageSource 
    : pLevel.damageSources().explosion(this);
```

---

### 19. "incompatible types: ResourceKey<LootTable> cannot be converted to ResourceLocation"
```
error: incompatible types: ResourceKey<LootTable> cannot be converted to ResourceLocation
    return this.getType().getDefaultLootTable();
```

**Cause:** Loot table type changed  
**Solution:**
```java
// OLD
public ResourceLocation getLootTable() {
    return this.getType().getDefaultLootTable();
}

// NEW
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public ResourceKey<LootTable> getLootTable() {
    return this.getType().getDefaultLootTable();
}
```

---

### 20. "collide(Vec3) has private access in Entity"
```
error: collide(Vec3) has private access in Entity
    Vec3 result = super.collide(pVec);
                       ^
```

**Cause:** Method access changed to private  
**Solution:**
```java
// Option 1: Remove override if not critical
// Delete the entire method

// Option 2: Use public alternatives
@Override
public void move(MoverType type, Vec3 movement) {
    // Custom collision logic here
    super.move(type, movement);
}

// Option 3: Use mixin accessor if absolutely necessary
```

---

## Debugging Tips

### 1. Incremental Compilation
Compile frequently to catch errors early:
```bash
gradlew --no-daemon compileJava
```

### 2. Error Clustering
Group errors by file/class to fix related issues together:
- Loot errors → Fix all in AbstractVehicle at once
- Recipe errors → Fix all in AbstractFurnaceCompartmentEntity
- Brewing errors → Fix all in BrewingStandCompartmentEntity

### 3. Import Organization
After fixing errors, organize imports:
```bash
# In IDE: Ctrl+Alt+O (IntelliJ) or Ctrl+Shift+O (Eclipse)
```

### 4. Use Search
Find all occurrences of problematic patterns:
```bash
# Example: Find all getLootData calls
grep -r "getLootData" src/
```

### 5. Gradle Cache Issues
If strange errors persist:
```bash
gradlew clean
rm -rf .gradle/
gradlew --refresh-dependencies classes
```

---

## Prevention Checklist

Before submitting code:
- [ ] All compilation errors resolved
- [ ] Warnings reviewed (not all are critical)
- [ ] Imports organized and unused removed
- [ ] Code formatted consistently
- [ ] No commented-out old code left behind
- [ ] JavaDoc updated for changed APIs

---

**Generated from:** AlekiShips 1.20.x → 1.21.1 port (January 2026)
