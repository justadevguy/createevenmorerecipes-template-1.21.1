---
name: frontier-workshop-plan
description: "Frontier + Workshop expansion plan, 2026-12-20: 8 early fluids, textile line (flax/hemp/spinning/linen), leatherworks + fletching + gear, woodworks, mining/prospecting, Calloy/Compressed/Supercompressed tier twins; 34 features in 7 sequential chats; package frontier2/; chats 1-6 DONE; next chat 7 (Polish) Sonnet medium"
metadata:
  node_type: memory
  type: project
  chat_topic: FrontierWorkshop
  originSessionId: 9bc59585-503b-4e66-9efd-0fb17b751b4c
  modified: 2026-12-20T20:02:52.268Z
---

Planned 2026-12-20 (`/plan-update Expansion on frontier/workshop updates`, planned on Sonnet). Builds on `guide/systems/frontier.md` (FR1-FR28, Calloy tier), `guide/systems/workshop.md` (Machine base), `compressed.md` (Supercompressed). Related plans running or pending at the same time: [[cryosteel-plan]], [[fluid-expansion-4-plan]], [[culinary-plan]], see [[finished-updates]]. Package `frontier2/` (holder `Frontier2`, one sub-holder per chat, client `frontier2/client/`, JEI `compat/jei/frontier2/`), generators `tools/frontier2/`, guide `guide/systems/frontier-workshop.md` (add to `guide/README.md` in chat 1), advancement root `frontier2/root`, item tag `frontier2_items`.

## User decisions
- Themes: **all four** (Textile Line, Leatherworks + Fletching, Woodworks, Mining + Prospecting) **plus some more early-game fluids** (user wrote "maybe some more early game fluids").
- Tier gaps: **yes, both** Calloy tier for Workshop machines AND the missing Compressed / Supercompressed twins, in dedicated chat(s).
- Chat split, models, efforts and the stretch items are my suggestions; the user had not asked for changes when asked to save.

## Already exists (do NOT duplicate; found 2026-12-20)
rope + rope_bridge, sawdust, tallow + tallow_candle + paraffin_candle, oil_lantern / hanging_lantern, charcoal_pit_mound, sluice_box (+ Compressed / Super), tumbler, smokehouse (+ twins), mortar_and_pestle, brick_lime_kiln, timber_dry_kiln, plaster decor (painted_plaster), milker / egg_collector / shearer / feeding_trough (all with twins), bucket_elevator, bandage, felt_pad, canvas / canvas_tent / canvas_awning / canvas_windmill_sail, plant_fibre, cast_iron_anvil, lye, vinegar, pyroligneous_acid, turpentine, coal_tar, lime_water, rosin, sawmill (Nature). Frontier machines already have Calloy + Compressed (+ Super) tiers: Jaw Crusher, Pottery Kiln, Horse Gin, Copper Kettle, Pot Still, Irrigation Sprinkler, Item Vacuum. Workshop machines with Compressed: Oil Press, Sifter, Composter, Fisher, Coke Oven, Trip Hammer, Item Vacuum (some with Super). Registry gaps found: no flax, hemp, linen, spinning wheel, leather goods (waterskin, satchel, quiver, saddle), arrows, brass or galvanized tools, planer, cooperage, thatch, mine hoist, safety lamp, prospecting, linseed oil, tannin liquor, hide glue, lamp oil, limewash.
Avoid: Dye Vat / synthetic fibre (FE4 chat 4), cooking oil / drinks / food crops (Culinary).

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1, DONE 2026-12-20, merged as v1.0.124, Foundation, fluids, fibre (Sonnet high):** (1) foundation (package, holders, guide, tags, advancement root); (2) 8 early fluids: Linseed Oil, Tannin Liquor, Hide Glue, Molten Beeswax, Molten Tallow, Lamp Oil, Limewash, Retting Liquor, each with a source and a sink in existing machines (Oil Press, Tanning Vat, Pot Still / Kettle, Honey Extractor, Mixer); (3) Flax and Hemp crops (CropBlock, Crop Harvester / Planter compatible, copy Culinary chat 1 pattern); (4) Retting Tank (event-driven timer, outputs Retted fibre + Retting Liquor); (5) Spinning Wheel (Workshop base, fibre / wool / string -> Thread, Yarn, Twine).
2. **Chat 2, DONE 2026-12-20, merged as v1.0.128, Textiles and Cobbler (Sonnet high):** (6) Linen and Hemp Cloth via the Loom (bandages, sailcloth); (7) Rope Walk + rope goods (rope ladder, coil); (8) Textile decor (curtains, rugs, hammock, bunting); (9) Cobbler's Bench (straps, belts, tanned goods); (10) Hardened Leather armor set (Tannin Liquor).
3. **Chat 3, DONE 2026-12-20, merged as v1.0.132, Gear and Fletching (Sonnet high; Opus high only if the Quiver needs a mixin):** (11) Waterskin (fluid item, drinks); (12) Satchel + Quiver; (13) Fletcher's Bench (copper, galvanized, calloy arrows); (14) Galvanized Iron tools + armor; (15) Brass tools + armor.
4. **Chat 4, DONE 2026-12-20, merged as v1.0.134, Woodworks (Sonnet high; haiku for decor):** (16) Wood Chipper (chips feed Composter Drum, Coke Oven, paper); (17) Planer (Veneer; Plywood with Hide Glue via Spout filling); (18) Cooper's Bench + Wooden Barrel (early fluid tank); (19) Thatch and Timber-Frame decor; (20) Stone Dresser (dressed ashlar / brick decor).
5. **Chat 5, DONE 2026-12-20, merged as v1.0.136, Mining and Prospecting (Sonnet high):** (21) Mine Timber decor; (22) Safety Lamp (burns Lamp Oil); (23) Surveyor's Transit (ore-density read-out, capped scan + cooldown); (24) Miner's Headlamp (helmet burning Lamp Oil, Night Vision effect, no dynamic light); (25) STRETCH: Black Powder + Quarry Charges.
6. **Chat 6, DONE 2026-12-20, merged as v1.0.139, Tier twins (Sonnet high; haiku for bulk twin JSON copied from named siblings):** (26) Calloy tier for the Workshop machines (Oil Press, Loom, Sifter, Honey Extractor, Composter, Fisher, Trip Hammer, Grinding Wheel, Bellows); (27) missing Compressed twins (Loom, Bellows, Honey Extractor, Grinding Wheel, Tanning Vat, Lathe, Crafting Bench, others after `reg_find`); (28) missing Supercompressed twins; (29) Compressed + Supercompressed twins of the new machines (Spinning Wheel, Rope Walk, Chipper, Planer, Retting Tank, Cobbler, Fletcher, Cooper); (30) STRETCH: Textile Mill (Frontier Grand Multiblock).
7. **Chat 7, Polish (Sonnet medium; a sonnet agent for Ponder):** (31) about 8 Ponder scenes; (32) JEI info pages, categories for new recipe types, Display Sources; (33) about 25 advancements + lang number audit; (34) guide, `progression.md`, `gen_guide_toc.py`, `check_all`, `check_boot --sable`.

## Extras to fold in per chat
JEI info page, Display Source or goggles line on every new machine, 2-5 advancements, lang (`lang_add.py`), guide section, `check_all.py` per chat, `check_boot.py --sable` after Java changes. Event-driven caching, no area scans.

## Rules that bite
- Pre-Bronze (Frontier): base machines use the Andesite Mechanism (Brass ones Create's Precision Mechanism); no Bronze / Cast Iron / Steel / Blazesteel / Thermal Mechanism in base recipes. Calloy-tier recipes take the Calloy Mechanism, no Thermal. Compressed twins are Bronze-graded and Thermal-gated (gated tags only). Brass machines need `calloy_mechanism` (FR28 soft gate).
- Galvanized Iron only from the Galvanizing Vat; tools and armor use gated tags `createevenmorerecipes:gated/<form>/galvanized_iron` (and `brass` inputs if gated).
- No infinite metal: Surveyor's Transit, Quarry Charges and Planer never yield or multiply metal; fishing / loot stay metal-free.
- Hand-copied numbers: lang and JEI text quote code numbers; update both. Lang-writing generators append after the ponder block: run `gen_ponder_lang.py` last. Machine-pumped fluids go in `OWN_NATURAL_FLUIDS` in `tools/check_progression.py`. Enums (`FluidTier`, `VacuumTier`, `FrontierTier`, ...) append at the end.
- Sable: block position vs entity / player distance checks go through `SableCompat`.
- `check_supercompressed.py` `PENDING` must end empty.

## VERIFY before building
- Chat 1: how `FrontierFluids` registers a fluid (bucketless or bucket); Culinary chat 1 crop pattern (`culinary/`); Workshop base recipe format (`workshop/machine/`).
- Chat 2: how the existing `rope` item is obtained; Tanning Vat recipe format.
- Chat 3: whether a Quiver can feed bows without a mixin (NeoForge 1.21.1 has no event; fallback = load arrows into the bow); grades of Galvanized (1.5) / Calloy (1.75) / Brass tools.
- Chat 4: how the Sawmill and sawdust are produced (Nature) so the Chipper does not duplicate them.
- Chat 6: which twins are truly missing (`python3 tools/reg_find.py <id>`), `FrontierTier` and the Workshop machine tier enums.
- Always: `python3 tools/reg_find.py <id>` before registering any id.

## Why
User loves extra content (CLAUDE.md), so 34 features in 7 chats of about 5 rather than a short list. Theme order puts shared inputs first (fluids, fibre) so later machines have real sources and sinks instead of standing alone (lasting preference: new machines feed other systems). Tier twins come after the machines exist so one pass covers old and new; Ponder / JEI / advancement audit goes last.

## Chat 1 facts (built 2026-12-20; guide guide/systems/frontier-workshop.md)
- Hooks: `Frontier2` hub hooked from `Frontier` / `FrontierClient` / `FrontierJEI`; fluids via `tools/frontier2/f2_fluids.py` -> `gen_f2_core.py`; chat generators `gen_f2_<chat>.py`; shared tables in `f2_table.py` (also read by check_assets / check_progression).
- Deviations: Limewash replaced by **Pine Pitch** (FE2 already has whitewash / lime_water); Retting Tank is a kinetic Workshop machine (not an event timer); Wool Yarn has no sink yet (chat 2 must give it one, cloth); hemp seed pressing gives Plant Oil.
- Items existing for later chats: `retted_flax`, `retted_hemp`, `linen_thread`, `hemp_twine`, `wool_yarn`; fluids `tannin_liquor` (chat 2 Hardened Leather), `hide_glue` (chat 4 Plywood), `lamp_oil` (chat 5 lamps), `molten_beeswax`, `molten_tallow`, `pine_pitch` (tarred rope).
- Merge gotcha: `gen_f2_core.py` / `gen_f2_fibre.py` append to shared lang / tag files; after a merge conflict take main's file and rerun both generators, then `gen_ponder_lang.py` and `extensions/gen_extensions.py` (check_generated drift).

## Chat 2 facts (built 2026-12-20; guide section "Chat 2 as built")
- Holder `frontier2/textile/Textile` (+ `Frontier2.register(bus)` hook for the armor material); generator `gen_f2_textile.py` (run after gen_f2_fibre; both now `append_tag` into `frontier2_items`); `f2_common.build_advancements` is the shared advancement builder.
- Built: 3 cloths + Sailcloth (Loom), Rope Walk (rope_walking: Rope, Rope Coil, Tarred Rope), Rope Ladder, 16 Curtains + 16 Rugs + Hammock + Bunting, Cobbler's Bench (cobbling: Leather Strap, Leather Belt, armor), Hardened Leather (Tanning Vat, 100 mB Tannin Liquor) + 4-piece armor. Recipe entry counts: `getMaxInputCount` counts entries, so recipes with big counts need a large max (Rope Walk 9, Cobbler 12).
- Deviations: no saddle at the Cobbler (tanning/saddle.json exists). Leather Straps / Belts, Tarred Rope (only sink: Hammock) are inputs for chat 3 (Waterskin, Satchel, Quiver). Homestead already has `mining/`, `prospecting/`, `surveyor/`, `lighting/` packages: chat 5 must `ctx.py` them before building Safety Lamp / Surveyor's Transit.
- Armor layer art + item art are vanilla leather recoloured from the client jar (`workshop_common.recolour`); nothing seen in game. Merge gotcha again: lang conflict -> take main's file, rerun core, fibre, textile, extensions, gen_ponder_lang.

## Chat 3 facts (built 2026-12-20; guide section "Chat 3 as built")
- Holder `frontier2/gear/Gear` (+ `GearEvents`, `PouchItem`, `WaterskinItem`, `MetalArrowItem`, Fletcher's Bench trio); generator `gen_f2_gear.py` (run after gen_f2_textile). `Gear.Set` registers a tool + armor set from constants (Galvanized sheets / Brass ingots).
- Quiver feeds bows with NO mixin: `LivingGetProjectileEvent` hands out a copy, `PlayerTickEvent.Post` deducts the shrink from the real Quiver (temp game test passed; real shot unseen). Satchel / Quiver reuse vanilla `ChestMenu` types, no screen. Waterskin reuses `Canisters.FLUID_CONTENT`, accepts Water / Milk / Honey / `drinks` tag; `FluidDrinkItem.applyEffects` now public static.
- Gotchas: a field named `Gear.GALVANIZED` tripped `check_tabs` (name clash with `Canisters.GALVANIZED`), so Set fields are `GALVANIZED_SET` / `BRASS_SET`. Calloy tools / armor were never in `minecraft:pickaxes` etc. or the enchantable tags: the gear generator now adds them. Galvanized Iron exists only as sheets (no ingot / nugget), so its gear and arrows use `gated/plates/galvanized_iron`.
- Free for later chats: Tarred Rope now has 2 sinks; Quiver is inventory-only (no Curios).

## Chat 4 facts (built 2026-12-20; guide section "Chat 4 as built")
- Holder `frontier2/wood/Woodworks` (+ `BenchRecipe` base shared by Chipping / Planing / Coopering / Dressing recipes, Wooden Barrel quartet), generator `gen_f2_wood.py` (run after gen_f2_gear). Machine ids `wood_chipper`, `planer`, `coopers_bench`, `stone_dresser`; items wood_chips, chip_briquette, veneer, glued_veneer, plywood_sheet, barrel_stave, iron_hoop.
- Deviations: Coke Oven coking takes ONE ingredient, so Wood Chips -> Chip Briquette (compacting) -> coking; Thatch uses `FireBlock.setFlammable` (public in this NeoForge, no flammables data map); Wooden Barrel (4000 mB, refuses gas and > 450 K) has no mounted-storage type; Timber-Frame uses `white_painted_plaster` (plaster itself is only a fluid).
- Free for later: Veneer / Plywood / Staves have no further sinks (chat 6 twins of the 4 benches go in `Woodworks`); Stone Dresser has no Compressed twin yet. Merge gotcha again: lang conflict -> take main's file, rerun core, fibre, textile, gear, wood, extensions, gen_ponder_lang. BSD `sed -i ''` on macOS.

## Chat 5 facts (built 2026-12-20; guide section "Chat 5 as built")
- Holder `frontier2/mining/Mining` (+ `MiningEvents`, Safety Lamp trio, `MinersHeadlampItem`, `OreSounderItem`, `QuarryChargeBlock`), generator `gen_f2_mining.py` (run after gen_f2_wood). Ids `safety_lamp`, `miners_headlamp`, `ore_sounder`, `black_powder`, `quarry_charge`, `mine_timber{,_beam,_planking,_stairs,_slab,_cribbing,_brace}`.
- Deviations: Homestead already had a distance-measuring `surveyors_transit`, so the ore read-out is the **Ore Sounder**; Quarry Charge extends Homestead's `BlastingKegBlock` (keg `tick` now calls protected `detonate`); Headlamp reuses the Hardened Leather material / layer art; no Display Source (goggles line + comparator on the lamp); Black Powder takes Sulfur by item id (the `c:dusts/sulfur` tag trips check_gated_tags).
- Free for later: Safety Lamp / Headlamp / Ore Sounder have no Compressed twins (not machines); chat 6 twins of the machines only. Temp game test passed (charge shaft, lamp burn, headlamp night vision, sounder wear); visuals and the bucket right-click event unseen.
- Merge gotcha again: lang + stairs/slabs tag conflicts -> take main's files, rerun core, fibre, textile, gear, wood, mining, extensions, gen_ponder_lang.

## Chat 6 facts (built)
- `frontier2/tiers/Tiers` + `TiersClient`, `WorkshopMachines.registerTwin` (plain block/BE class under own type; tier from the block). `CompressionTier.CALLOY` added (1.5x speed, 2x stress; `MachineLayout.calloy()`). Generator `tools/frontier2/gen_f2_tiers.py` runs BEFORE gen_supercompressed (12 new AUTO rows). Temp game test (layout/tier of all 16 twins) passed and was deleted; `check_boot` and `--sable` pass.
- Skipped: Calloy for Sifter / Fisher / Trip Hammer / Bellows / Grinding Wheel; Compressed for Bellows / Grinding Wheel / Lathe / Crafting Bench (custom renderers or menus); stretch Textile Mill. Free for a later chat. Visuals unseen; Ponder is chat 7.
