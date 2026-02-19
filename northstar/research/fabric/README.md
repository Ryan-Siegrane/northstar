Fabric notes (original mod state / useful references)

- Original target: Fabric 1.20.1
- Useful Fabric-specific references found in repo:
  - `src/main/resources/fabric.mod.json` — original mod metadata
  - `registry/ClientParticleRegistry.java` — uses `ParticleFactoryRegistry` from Fabric API
- Guidance: When porting away from Fabric, either replace Fabric API usage with NeoForge equivalents or add minimal compile-time shims (compileOnly) until full refactor is complete.
