# Nail Guns (Hardware, Wave 1 F)

Package `hardware/nailgun/` (`NailGuns` holder + geometry + payment, `NailGunItem`, client `NailGunClient`).

- Items `nail_gun` (cooldown 4 ticks), `rivet_gun` (8), `bolt_driver` (6, reach 8). Stack 1, no durability. Component `fastener_credit` (int 0..64) on the gun = blocks already paid for.
- Click a block face: Nail Gun glues clicked block + block behind (box 1x1x2); Rivet Gun the 3x3 of the face plane + behind (3x3x2); Bolt Driver 5 blocks going away along the face normal (1x1x5). Box = `SuperGlueEntity.span`, entity spawned with `playPlaceSound` + `spawnParticles`. Cost = non-air blocks in the box; fewer than 2 = nothing; a box already inside one existing glue box = "Already glued".
- Payment (`NailGuns.pay`): credit first, then Steel Bolts (4 blocks), Bronze Rivets (2), Iron Nails (1), whole fasteners only; leftover goes to the credit. Nothing is taken if the inventory is short. Creative pays nothing.
- Sneak-click: removes every `SuperGlueEntity` containing the block (`contains(pos)`), refund = floor(solid blocks in the removed boxes / 4) Iron Nails (always a net loss).
- Bolt Driver reach: `NailGunItem.use` (click on air / far block) does `player.pick(8)` server-side and validates the hit distance through `SableCompat.distanceSqr`; close clicks go through `useOn`.
- Client: `NailGunClient` outlines the target box with Create's `Outliner` (green = would place, red = invalid / covered / removal). Skipped for blocks on a Sable sub-level (plot space), a known gap.
- Recipes `recipe/crafting/hardware/{nail_gun,rivet_gun,bolt_driver}.json`; textures from `tools/hardware/gen_tool_textures.py`; advancements `hardware/nail_gun` ("Nailed It"), `hardware/bolt_driver` ("Bolted Down"); JEI info `createevenmorerecipes.info.hardware.nail_guns` (line in `HardwareJEI.registerRecipes`).
- Tested with a temporary game test (deleted): credit across clicks, 3x3x2 and 1x1x5 boxes, covered check, no ammo, removal + refund. Not tested: assembling a glued pair with a piston, in-game visuals.
