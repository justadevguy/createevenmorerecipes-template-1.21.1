---
name: thermal-mechanism-plan
description: "Thermal Mechanism: heat/fluid sibling of the Logistics Mechanism, made from Forged Bronze Sheets (nested sequenced assembly); user's decisions 2026-12-04; built and merged into main (433bd1b)"
metadata:
  node_type: memory
  type: project
  originSessionId: 36a99ca0-be4d-4558-8618-9cc9803495c0
  modified: 2026-12-05T02:57:26.786Z
---

Planned 2026-12-04. Built 2026-12-04 in 5 stage commits and merged into main as 433bd1b (worktree and branch deleted); not yet checked in the game client. Still open: Ore 10x Flotation Cell/Autoclave gating (see How to apply). A second mechanism branch off Create's Precision Mechanism, same tier as the Logistics Mechanism, for heat/fluid/processing (Logistics = item routing).

User's decisions:
- **Forged Bronze Sheet** (sequenced assembly, nested): Bronze Sheet (`c:plates/bronze`) → 3 loops of fill 100 mB lava / press / fill 100 mB water. Gets a sheet block + tag + "other uses"; its only other use chosen is the Ore 10x machines (Flotation Cell / Autoclave).
- **Thermal Mechanism**: mirrors the Logistics Mechanism: Precision Mechanism → 3 loops of deploy Forged Bronze Sheet / fill 250 mB lava / press.
- **Retrofits** (Precision Mechanism → Thermal Mechanism): Centrifuge, Fan Extension, the 5 Compressed Steam Engines; add it to the Extreme Blaze Burner.
- **Bronze + Steel tiers need it**: Bronze and Steel fluid sets (tank, pump, valve, smart pipe, steam engine; NOT pipes), Compressed machines graded Bronze/Steel (Millstone, Press, Spout, Item Drain, Mixer, Deployer, Crushing Wheel), the Steel Canister. Bronze Canister gets only a Precision Mechanism (user's explicit choice). The compressed_bronze/steel *_from_compressed_* chain recipes also get a mechanism so neither route skips it (pipes excepted).
- **New blocks**: Burner Controller (feeds a Blaze Burner only when the basin recipe needs the heat), Lava Heater (pipe-fed lava → Heated), Boiler Monitor (Display Source + goggles for tiered boilers), Thermal Fan Extension (above the Fan Extension; note fan tiers come from RPM and MAX_TIER 6 = 256 RPM is already Create's cap, so it must be a boost multiplier, not more RPM).
- **Extras**: advancements, JEI info pages, bulk mechanical-crafting recipes. Not chosen: scrap/nugget recycling.

**How to apply:** Ore 10x is in progress on branch `ore-10x` ([[ore-10x-final-plan]]); the ore-10x branch must swap (thermal merged first) the Flotation Cell/Autoclave recipes to Thermal Mechanism + Forged Bronze. Build in a worktree with Sonnet subagents per CLAUDE.md. Related: [[compressed-materials-plan]], [[bulk-growing-sanding-plan]] (its half-boost mapping must account for the Thermal Fan Extension).
