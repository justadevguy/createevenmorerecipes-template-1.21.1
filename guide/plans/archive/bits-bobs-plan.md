---
name: bits-bobs-plan
description: "Bits & Bobs plan (2026-12-19): ~24 small-part forms made only in new machines; chats 1-3 DONE (v1.0.80, .83, .85), next chat 4 (Opus for Fastener Deployer); built status lives in guide/systems/bitsbobs.md"
metadata:
  node_type: memory
  type: project
  originSessionId: fb7f5473-e006-4987-99b1-df61c526d7e5
  modified: 2026-12-20T00:51:49.417Z
---

"Bits & Bobs" (the user's name for gears, rivets, nails and the like), planned and agreed with the user 2026-12-19. Builds on `guide/systems/hardware.md` and `fabrication.md` (read their heads first). New guide to create: `guide/systems/bitsbobs.md` (add to `guide/README.md`).

**User decisions:** (1) 8 core metals per form: Iron, Brass, Bronze, Cast Iron, Steel, Stainless, Titanium, Carbon Steel (about 120 generated items; leave a hook so the ~25 existing alloys can be added later). (2) The new forms are MACHINE-ONLY: no crafting-table recipe, no Trip Hammer / Stamping Press / Extruder / Hobber / Die Caster / Sand Caster / Coil Winder route. (3) The Required-parts pass covers only the NEW machines; existing machines are NOT changed. (4) Run IN PARALLEL with [[logistics-2-plan]] (worktrees; conflicts resolved later). (5) Plated fasteners included.

**New forms (~24):** Washers, Lock Washers, Shims, Screws, Hex Nuts, Studs, Threaded Rod, Staples, Blind Rivets; Cotter Pins, Circlips, Hooks and Eyes, Ferrules, Piston Rings, Collars; Bevel / Worm / Helical Gear, Rack, Sprocket, Roller Bearing, Thrust Bearing; soft parts (no metal): O-Rings, Grommets, Nylon Gear, Cable Ties. Each gets `c:<form>/<metal>` tags (+ `gated/` ones for Steel / Bronze / Cast Iron / Titanium / Carbon Steel) and joins `#createevenmorerecipes:hardware_parts`.

**Machines (all new; "Tumbler" name is taken by Millworks; Frontier Lathe not checked):** Washer Punch (Frontier, Andesite Mechanism), Cold Header (Brass, Precision Mechanism), Thread Roller (Bronze, Thermal), Wire Former (Bronze), Gear Shaper (Steel), Ring Roller (Cast Iron), Bearing Assembler (Steel), Micro Moulder (polymers, no metal), Kitting Bench (Fastener / Bearing / Seal / Drive Kits used in the new machines' recipes), Parts Hopper (feeds machines + Nail Guns), Parts Cabinet, Fastener Deployer (contraption deployer, Sable + MovementBehaviour risk), Riveting Station (Riveted Tank Plate, Reinforced Frame), Worm Drive (locks shaft unpowered), Sprocket Chain Drive (3 tiers), Screw Jack (lead screw lifter), 3 Machine Upgrades (Roller Bearing Kit, Worm Gearset, Seal Kit), JEI "Bits & Bobs" catalog + Part Yields extension, part storage kegs for the new forms, Plating (a `plated` data component on fasteners that resists the corrosion system; needs a Plating Barrel machine; check `fluid-expansion` corrosion code first), Compressed twins of the biggest machines, Ponder, advancements.

**Chats (sequential within this update; Sonnet plans):**
1. Sonnet high: foundation (forms, tags, `part_costs.py` reference costs for forms with no crafting route, new `tools/smallparts/gen_smallparts.py` in the Fabrication -> salvage -> Fabrication chain, 2.5x cap) + Washer Punch, Cold Header, Thread Roller, Wire Former.
2. Sonnet high: Gear Shaper, Ring Roller, Bearing Assembler, 3 upgrades, Sprocket Chain Drive.
3. Sonnet high: Micro Moulder, Kitting Bench + kits, Parts Hopper, Parts Cabinet, Plating Barrel + plated component, JEI catalog, storage kegs.
4. Opus high for Fastener Deployer, Sonnet high for the rest: Fastener Deployer, Riveting Station, Worm Drive, Screw Jack, Compressed twins, Ponder, polish.

**Parallel-with-Logistics-II rules (both touch lang, tags, `mod_version`, the main mod class hooks, `guide/README.md`):** one worktree per chat off current `main`; register in an own holder (`bitsbobs/BitsBobs`, client `BitsBobsClient`, JEI `BitsBobsJEI`) with one-line hooks in shared files; lang keys as ONE contiguous block via `tools/lang_add.py`; do NOT bump `mod_version` until merge (take the next free number then); never hand-edit generated files; after any merge rerun the generator chain (`gen_fabrication_recipes.py`, `gen_salvage_recipes.py`, `gen_smallparts.py`, `gen_guide_toc.py`) and expect `git status` clean; resolve lang and tag conflicts by keeping both sides.

**Rules that bite:** no infinite metal; Thermal gate (Bronze+ machines need a Thermal Mechanism, Frontier ones none of Bronze / Steel / Thermal); gated metal tags; hand-copied numbers (JEI / lang / guide); Sable for any block-vs-entity check.

**Why:** the user loves extra content and wants parts that only new machines make, so the existing machines stay as they are. **How to apply:** when the user says "begin Bits & Bobs chat N", run `tools/ctx.py` on the names, read `hardware.md` + `fabrication.md` heads, check the worktree base, and update this file when a chat merges. Related: [[finished-updates]], [[logistics-2-plan]].

**Status (chats 1-3 merged as v1.0.80, v1.0.83, v1.0.85):** what was built is in `guide/systems/bitsbobs.md` (read its head and the sections you need). Chat 4 can use the packs (Kitting Bench) and plated blind rivets (Riveted Tank Plate); remaining: Fastener Deployer (Opus), Riveting Station, Worm Drive, Screw Jack, Compressed twins, Ponder (new machines, Seal Kit, Sprocket), polish.

**Open leftovers not in the guide:** the Fabrication generator deletes hand-written `recipe/stamping/fluids3/chem/ptfe_sheet.json` (a `git checkout` restores it); a full `check_all` piped through `| tail` may exceed the 120 s tool timeout, so run it in the background to a file; a plated entry survives a block removed without a break event; visuals and the Parts Cabinet GUI were never seen in game.


**Chat 4 DONE (2026-12-19, merged as v1.0.87; update COMPLETE):** Riveting Station (`riveting`, Riveted Tank Plate + Reinforced Frame components), 7 Compressed twins (`compressed_<machine>`, same BitsMachine classes with the compressed flag; Supercompressed twins are listed in `check_supercompressed.py` PENDING = possible follow-up), Worm Drive (SplitShaft inline 4:1, jams when driven from the wheel end), Screw Jack (extends the Steel piston block: 0.5x speed / 0.5x stress / 4x poles; looks identical to the Steel piston), Fastener Deployer (contraption actor, `NailGuns.payFrom`), Ponder by a Sonnet subagent (`bitsbobs/ponder/`, 6 scenes). Built on Sonnet although the plan said Opus for the Deployer: a review of it is worth it. Generator `gen_smallparts_chat4.py` (run after gen_smallparts + assets + lang). NOT verified: any visual, the Ponder scenes, the Deployer on a real contraption (incl. Sable sub-levels), Screw Jack lifting. Temp game test (5 passed) deleted. Gotcha: zsh does not word-split an unquoted $IDS (tag_add got one argument).

**Post-merge review fix (v1.0.88):** the Opus review of the Fastener Deployer found 5 defects, all fixed: nozzle faces out of the CLICKED face, not-supportive check registered, `NailGuns.payExact` (no credit), `isGlued` lookup (+ `covered` / sneak-removal search 16 blocks), sideways-sweep design (lang + Ponder). New `tools/check_actors.py` (in check_all); it flags 6 older actors (Parallel Deployer, Liquid / Foam Sprayer, Spray Painter, Drip Oiler, Mine Sweeper) without a not-supportive check and 2 with the wrong placement: UNREVIEWED, allow-listed in `tools/check_allow.json` (`actor-unsupportive`, `actor-placement`): a possible follow-up.
