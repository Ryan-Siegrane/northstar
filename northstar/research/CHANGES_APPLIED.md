Summary of notable source edits applied so far

- Items & Registry
  - `ItemRegistry.java` — `FabricItemSettings` → `Item.Properties`; `ToolMaterials.*` → `Tiers.*`; `Rarity` import updates
  - `RunebladeItem.java`, `RuneaxeItem.java` — `ToolMaterial` → `Tier` updates; method name adjustments for `Tier` interface

- Spells & Damage
  - `RemorselessWinter.java`, `BreathOfAgony.java` — `RegistryKey`→`ResourceKey`, `RegistryKeys`→`Registries`; `ServerPlayerEntity`→`ServerPlayer`; updated damage-type registry access

- Particles & Client
  - `LitSpellParticle.java`, `OpaqueSpellParticle.java` — updated factory method names and `ParticleRenderType` returns
  - Client particle registry updated to use registered factories (compile-time signatures still being aligned)

- Status effects & Enchantments
  - `SpellEffect.java`, `DeathCoilHandler.java` — `StatusEffect` → `MobEffect`, `StatusEffectInstance` → `MobEffectInstance`
  - `DecayingEnchantment.java` — `RegistryKeys` → `Registries` for TagKey usage

- Client models & GeoLib
  - `InitiateArmorModel.java`, `TieredArmorModel.java` — temporarily changed model/texture/animation return types to `class_2960` and returned `null` to unblock generics mismatches; further work needed to restore correct ResourceLocation usage once mappings are finalized

- Misc
  - Various mixins, attribute and registry helper patches across the codebase; deterministic backup copies exist under `build/`.

This list is not exhaustive — use `git diff` or inspect `build/backup_*` for a full set of automated mapping edits.
