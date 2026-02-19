# Aether-Empyrion (Northstar Extension)

Aether-Empyrion is a high-fidelity, mechanical space exploration mod for Minecraft 1.21+. 
Built on the **Northstar** framework and powered by the **Create Mod**, it transforms 
Minecraft into a seamless galactic survival experience inspired by Empyrion: Galactic Survival.

## 🌌 Core Pillars

### 1. Seamless Atmosphere-to-Void Transition
* **The Sky Bridge:** No loading screens. Flying a ship above Y=500 in the Overworld 
    physically transitions the entity and passengers to the Orbit dimension.
* **Re-entry:** Descending below Y=0 in Orbit triggers a high-velocity re-entry 
    sequence back into the Overworld, complete with atmospheric friction (fire).

### 2. Physical Spaceflight (The Mechanical Helm)
* **Tactile Control:** Ships are block-by-block Create Contraptions.
* **Analog Pilotage:** Use the `Mechanical Helm` block to steer ships via 
    mouse-look and WASD, translating player input into kinetic thrust and rotation.
* **Inertia:** In the vacuum of space, ships and players maintain momentum. 
    Stopping requires counter-thrust (RCS).

### 3. Kinetic Life Support & Pressurization
* **Sealed Hulls:** Contraptions must be air-tight. A breach in the hull vents oxygen.
* **Scrubbers:** Create-powered `Oxygen Scrubbers` consume Stress Units (SU) to 
    provide breathable air within sealed environments.
* **Zero-G EVA:** Outside of gravity anchors or ships, players experience true 
    weightlessness with Newtonian movement.

### 4. Directed Energy & Defense (Lasers & Shields)
* **Industrial Lasers:** High-SU laser emitters for long-range mining and ship combat.
* **Kinetic Shields:** Bubble-shaped forcefields that absorb damage by 
    transferring impact energy into the ship's Create Stress network. Overloading 
    the shield causes mechanical failure.

---

## 🛠️ Implementation Roadmap for Copilot

### Phase 1: The Transition Manager
- [ ] Implement `SpaceTransitionHandler` (Y-level dimension swapping).
- [ ] Maintain `Vec3` velocity vectors during world jumps.

### Phase 2: Zero-G Physics Engine
- [ ] Override `LivingTickEvent` to neutralize gravity in space dimensions.
- [ ] Implement "RCS" movement logic (Jump/Sneak for verticality).

### Phase 3: The Pilot's Interface
- [ ] Build `MechanicalHelmBlock` (Create-integrated seat).
- [ ] Map mouse-delta to `Contraption` yaw/pitch.

### Phase 4: Environmental Hazards
- [ ] Create `OxygenCapability` for players.
- [ ] Implement `AblativeHeatTile` and re-entry friction damage logic.

### Phase 5: Energy Systems
- [ ] Implement `LaserTurret` (Hitscan raytracing + SU consumption).
- [ ] Implement `ShieldProjector` (Entity-based barrier + Stress Spike logic).

---

## 🎨 Aesthetic Guidelines (Vanilla-Plus)
* **No Magic:** Everything must have a mechanical explanation (gears, steam, or gold circuitry).
* **Tactile UI:** Prefer Nixie Tubes and Display Boards over GUI overlays.
* **Lo-Fi Sci-Fi:** Use chunky particles (End Rods, Flashes) and Minecraft sounds (Anvil hits, Glass breaks).