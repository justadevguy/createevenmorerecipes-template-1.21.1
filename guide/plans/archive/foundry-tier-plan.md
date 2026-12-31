---
name: foundry-tier-plan
description: "Cast Iron \"Foundry\" tier between Bronze and Steel (v1.0.34): Blast Furnace temperature, Firebox, Stove, hard Bessemer route + all extras; built + merged into main (08e23c7b), not checked by eye"
metadata:
  node_type: memory
  type: project
  originSessionId: 57e8fea3-c2f1-4a23-a1da-b4e7aaf4fadb
  modified: 2026-12-06T21:21:44.696Z
---

Planned and built 2026-12-06 in 14 parallel stages (F1-F12), merged into main as 08e23c7b (v1.0.34). System guide: `guide/systems/foundry.md`. Verified: build, check_assets, all generators, client title screen, full datapack load (game-test server). NOT checked by eye: models, textures, Ponder scenes (framing, Bessemer tilt), machine behaviour in a real world. Goal: fill the Bronze (Heated) → Steel (Superheated / blaze cake) gap.

User decisions:
- Metal is **Cast Iron**, fluid grade 3 (Bronze 2, Steel 4).
- The middle heat step is a furnace **temperature** inside the new machines (Create's HeatLevel enum can't be extended), driven by Coke + Bellows.
- **Bessemer Converter** is an ALTERNATE Steel route without blaze cakes, but it must take "a lot more effort" than the Superheated mixer. The mixer recipe stays.
- **Coke Firebox**: Coke gives Heated; it reaches Superheated only with a Hot Blast Stove feeding its Bellows (burns Coke fast).
- **Cast Iron fluid tier is inserted in the chain**: Bronze → Cast Iron → Steel (Steel fluid blocks get made from Cast Iron ones; Compressed chain likewise).
- User said "add all the extras": Compressed Blast Furnace, Coke Oven Gas (Coke Oven byproduct, WARM stove fuel), Cast Iron Dies/Hob, Cast Iron Mesh, Pyrometer, Molten Steel casting in the Sand Caster.
- Firebox Superheated needs a HOT blast = Fuel Gas stove (Fuel Gas needs Distillation = Steel), so blaze-free Superheated can't skip Steel.
- Added during build: molten Blast Furnace recipes need a Tap (else a White-hot furnace could never make ingots).
- The Blast Furnace takes iron ingots, not ore (ore cap and no-infinite-metal rules untouched).

**Why:** the user felt there was little to unlock between Bronze and Steel, and that Heated → Superheated was too big a jump.
**How to apply:** keep these choices when building; see [[thermal-mechanism-plan]] and [[blazesteel-tier-plan]] for the neighbouring tiers.
