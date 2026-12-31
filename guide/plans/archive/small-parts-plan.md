---
name: small-parts-plan
description: "Small Parts: 15 new ways to get Create's basic parts (shafts, cogs, electron tubes, ...), 2 chats (8 + 7)"
metadata:
  type: project
  chat_topic: SmallParts
---

Planned 2026-12-26 (`/plan-update`). More routes to Create's small parts. Builds on `guide/systems/fabrication.md`, `hardware.md` and `frontier.md`.

## User decisions
- The goal is more ways to get small things (shafts, cogs, electron tubes and the like).
- The wood route for shafts and cogwheels is wood **plus iron nuggets**, never wood alone.
- Carried over from Bits & Bobs: machine-only parts (Bits & Bobs, components) stay machine-only; this plan is about Create's basic parts.

## Features and chats
Both chats: Sonnet, medium effort.

1. DONE 2026-12-26 Chat 1 (existing machines and recipes, features 1-8): (1) wooden shafts and cogwheels: stripped logs + iron nuggets compacted in a basin, cogwheels from those shafts + planks + nuggets (a Brass Lathe recipe takes one item only, so not there); (2) andesite alloy from other stones and from molten iron; (3) electron tubes in the Glassblowing machine or vacuum sealing (glass, polished rose quartz, iron wire); (4) more rose quartz routes to feed them; (5) belt connectors from rubber, leather or hemp cloth, super glue from hide glue or pine pitch; (6) propellers, whisks and brass hands on the Stamping Press and Extruder; (7) sheets cast from molten metal, brass included; (8) bulk Mechanical Crafting recipes for shafts, cogs and tubes.
2. DONE 2026-12-27 Chat 2 (new machines and other sources, features 9-15): (9) Gear Bench (new, Andesite Mechanism: cogwheels, gearboxes, chain drives, piston poles; takes the wood route too), with Compressed and Supercompressed; (10) Parallel, Routed and Compressed Parallel Gear Bench (`"rows": True`); (11) Tube Works (new, Precision Mechanism, heated electron tubes), with Compressed and Supercompressed; (12) dismantling: the Salvager gives shafts and cogs back from Create machines; (13) villagers and the wandering trader sell spare parts; (14) spare parts in chest loot; (15) a "ways to get it" JEI info page per part, plus advancements and the two machines' Ponder scenes.

Stretch goals to drop first: 8 and 14.

## Rules
- No route beats the current 2.5x cap over crafting; no new metal, no loops, nothing multiplies a mechanism.
- One input, one recipe per machine (`tools/check_recipe_conflicts.py`); several outputs from one input need a filter machine.
- Metal parts added to `tools/fabrication/part_costs.py` where needed; rerun Fabrication, salvage, Fabrication.

## To verify before building
- No early (pre-Brass) lathe exists; only the Brass Lathe.
- Whether villager trades and chest loot can give Create items with the existing table templates, or need a small generator.
- Whether Salvager recipes can return parts (priced to stay under the cheapest route).
- "Gear Bench" and "Tube Works" are placeholder names: check they are free.

## Extras to fold in per chat
JEI info pages, advancements, Ponder for new machines, compressed tiers, Sable check for anything that compares a block with an entity position.

## Why
The user loves extra content; today andesite alloy, propellers, whisks and brass hands have no route of the mod's own, and shafts and cogwheels have only two each.

## As built (chat 1)
See `guide/systems/small-parts.md`. There is no iron wire item (tube recipes use iron sheets); whisks are Extruder only.
