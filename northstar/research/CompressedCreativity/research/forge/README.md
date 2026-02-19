NeoForge / Forge notes (target)

- Target: NeoForge / Minecraft 1.21.1, Java 21.
- Key differences identified during port:
  - Registry and `ResourceKey`/`Registries` API changes vs Fabric mapping
  - Many mappings use obfuscated class names (e.g., `class_2960`) on the classpath; edits were made to match those when necessary
  - `ItemStack`, `Holder<Item>`, `ArmorItem` and `SoundEvent` constructors/signatures changed — adapt usages to new signatures
- Recommendation: Keep mapped vanilla jar (`build/vanilla.jar`) available on compile classpath while finishing migration; remove once source is fully adapted to deobfuscated API names expected by NeoForge runtime.
