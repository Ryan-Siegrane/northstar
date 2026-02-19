Porting summary — Fabric 1.20.1 → NeoForge 1.21.1

Overview
- Goal: Migrate mod from Fabric 1.20.1 to NeoForge (Minecraft 1.21.1, Java 21).
- Method: Use a Parchment/NFRT mapped vanilla jar on the compile classpath, iterate compile → diagnose → targeted fixes, keep deterministic backups.

Authoritative artifacts
- Mapped vanilla JAR: `build/vanilla.jar`
- Entry list: `build/vanilla-entries.txt`
- Backups: `build/backup_*`

High-level changes applied so far
- Registry API: `RegistryKey`/`RegistryKeys` → `ResourceKey`/`Registries`
- Item settings: `FabricItemSettings` → `Item.Properties`
- Tool materials: `ToolMaterial`/`ToolMaterials` → `Tier`/`Tiers`
- Status effects: `StatusEffect`/`StatusEffectInstance` → `MobEffect`/`MobEffectInstance`
- Particles: `ParticleTextureSheet` → `ParticleRenderType` and particle factory signature updates
- Client model/GeoLib: adjusted model return signatures to match obfuscated types on classpath (temporary null-return stubs used to unblock compile)
- Sound/Resource constructors, ArmorItem/Holder and Attribute/AttributeModifier API changes identified and partially addressed

Current status
- Build failing; errors reduced from initial malformed-import issues to ~400–470 API/signature unresolved-type errors.
- Most frequent remaining hotspots: GeoLib generics & renderer bounds, obfuscated class references (class_XXXX), `Attribute`/`AttributeModifier` signature changes, `ResourceLocation`/`SoundEvent` constructor shifts, Fabric API references.

Next priorities
1. Align GeoArmorRenderer generics and armor item signatures with the GeoLib and Minecraft types on the classpath.
2. Fix `Attribute` / `AttributeModifier` usage and new constructors/signatures.
3. Replace remaining Fabric API usages or add minimal compile-time shims if necessary.
4. Iterate compile → fix until green.

Notes
- All source edits are deterministic and backed up under `build/backup_*`.
- If you want me to move or duplicate specific research documents into these folders, tell me which files to relocate.
