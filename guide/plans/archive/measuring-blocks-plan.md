---
name: measuring-blocks-plan
description: "Measuring Blocks plan, 2026-12-22: 30 features in 5 build chats (kinetic instruments, panels, throughput, world/entity sensors, extras)"
metadata:
  type: project
  chat_topic: MeasuringBlocks
---

Planned 2026-12-22. More instruments in the spirit of Create's Speedometer and Stressometer. Add a guide `guide/systems/instruments.md` in chat 1 and a section per chat.

Build on, do not redo: Kinetic Monitor and Governor (`kinetic.md`), Item Counter, Boiler Monitor, Pressure Gauge and Flow Meter (`infrastructure.md` I2), Anemometer/Barometer/Weather Vane (`millworks.md` M9), Multimeter and Infrared Thermometer (`components.md`), Line Efficiency Meter, Stock Sensor, Heat Meter, Burner Gauge, Heat Detector. Leave to other plans: gas meter (`gas-expansion`), Yield Monitor (`sifting-industry`), throughput history graph and Tank Farm Board (`supply-chain`).

**User decisions (2026-12-22):**
- Families: kinetics and power, throughput and items, world and entities. No flight instruments.
- About 30 features.
- Readout: animated dials and panels (no history graphs).

## Features and chats (sequential, each merged before the next; model + effort are suggestions)
1. DONE 2026-12-22, v1.0.287. **Kinetic instruments (Sonnet medium, new framework: shared dial and digit renderer, base block entity, display source):** (1) Tachometer (large dial, adjustable full scale); (2) Speed Switch (redstone inside an RPM band); (3) Stress Switch (on/off thresholds with hysteresis); (4) Load Meter (spare SU in digits); (5) Power Meter (stress used and produced over time, resettable); (6) Overstress Alarm (lamp, bell, last trip time). VERIFY what `KineticNetworkStats` already collects and reuse it. (Built: not needed, Create's per-member `capacity` / `stress` is enough; framework notes in `guide/systems/instruments.md`.)
2. DONE 2026-12-22, v1.0.290. **Panels and readouts (Sonnet medium, linking system):** (7) Peak Hold Dial (lowest and highest signal seen); (8) Instrument Panel (up to 4 linked readings on a wall); (9) Big Digit Display (joins into wide numbers); (10) Annunciator (8 named warning lamps); (11) Remote Dial (wireless copy of another instrument); (12) Calibration Key (custom scales and labels).
3. DONE 2026-12-22, v1.0.293. **Throughput and items (Sonnet low; medium if belts need a new hook):** (13) Rate Meter (items per minute on belts, funnels, chutes); (14) Item Totalizer (lifetime counts by item); (15) Fluid Totalizer (total mB through a pipe); (16) Batching Valve (passes a set amount, then shuts); (17) Idle Monitor (signals when a machine sits idle); (18) Jam Detector (signals a stuck item). Verified: the Item Counter's detection is reused as `util/ItemWatcher` (no hook). The two fluid blocks are buffered like the One-Way Valve, so amounts are exact; funnels are covered by reading the belt or chest they feed.
4. DONE 2026-12-22, v1.0.298. **World and entities (Sonnet low):** (19) Light Meter; (20) Altimeter; (21) Rangefinder (distance to the block ahead); (22) Entity Radar (counts mobs, players or animals); (23) Crop Meter (average ripeness of a field); (24) Server Tick Meter (lag).
5. DONE 2026-12-22, v1.0.303. **Extras (Sonnet low):** (25) Day and Moon Dial; (26) XP Meter; (27) Apiary Meter (bees and honey); (28) Compressed Entity Radar and Compressed Rangefinder (longer reach); (29) Surveyor's Tablet (all linked readings in hand); (30) instrument decor set (dial faces, control panels).

## Extras to fold in per chat
- Every instrument: animated needle or digits, goggles, comparator output, Display Link source, recipe, JEI info page, lang, guide notes. Ponder scenes and advancements in the chat that builds the block.
- Gates: basic meters use an Andesite Mechanism, finer ones a Precision Mechanism; no Bronze, Cast Iron or Steel in base tier. Only Compressed versions use a Thermal Mechanism. A Fluid Totalizer or Batching Valve that joins a metal pipe network follows that network's gate.
- Performance: read on timers (never scan per tick); radar is one bounding-box query per second; crop meter covers a small fixed area.
- Sable: altimeter, rangefinder and radar go through `SableCompat`; run with `-Pwith_sable=true` for any mixin.

**Why:** the mod measures heat, fluids and weather but has little beyond Create's two gauges for kinetics, throughput and the surrounding world.
