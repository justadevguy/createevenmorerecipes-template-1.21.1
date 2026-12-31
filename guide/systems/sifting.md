# Sifting Industry update

<!-- tldr -->
**TL;DR** Sifting Industry extends the Workshop's Kinetic Sifter (machine notes: `workshop.md` "Kinetic Sifter + Compressed Kinetic Sifter"). Built so far: chat 1, six meshes; chat 2, mesh upkeep (Mesh Loom, coatings, Mesh Rack, Hand Sieve); chat 3, patch kits, frames, tempering, Sifter attachments, wear alarm; chat 4, gravel supply; chat 5, screening machines; chat 6, big screening; chat 7, treasure; chat 8, soil and life; chat 9, new materials.
- **Ladder** (`MESHES` in `tools/workshop/gen_sifter_recipes.py`): string, netting, iron, bronze, cast_iron, steel, titanium, blazesteel, cryosteel.
- **Side-grades** (`SPECIALTY`, same file): coarse, fine, magnetic, silk. Not rungs: each reads one ladder column and keeps part of it.
- **Rules**: nuggets only, at most 4 per item (veridium gravel, washed, on Cryosteel is exactly 4.0); lava hot wash only on `LAVA_MESHES`.
- **Upkeep** (`workshop/meshes/`, generator `tools/sifting/gen_mesh_upkeep.py`): see "Mesh upkeep (chat 2)".
- **Gravel supply** (`workshop/gravel/`, generator `tools/sifting/gen_gravel_supply.py`): see "Gravel supply (chat 4)".
<!-- /tldr -->

## Adding meshes and gravels (tables)

New ones are one entry each in `tools/tables/meshes_table.py` / `sift_gravels_table.py` (format in their docstrings), then `gen_meshes.py` / `gen_sift_gravels.py`. The meshes and gravels described below stay hand-written.
- A table mesh never adds a ladder column: it `reads` one rung and changes time, by-products, metals and sherds. With all metals its `mult` cannot pass 3.2 (4 nugget cap), so a better top mesh is faster, lasts longer and finds more by-products, or finds only some metals at a higher rate.
- A table mesh or gravel reuses the Sifter, repair and gravel Ponder scenes. Not written: new mesh behaviour (coatings are the same four upkeep jobs for all), new ladder-only rules (lava is `"lava": True`), the hand-written JEI overview pages `sifter_meshes*`.
- A gravel's source stone must be free: `check_recipe_conflicts` fails on a stone Create or another gravel already mills or crushes.

## Meshes (chat 1)

Items in `Sifters` (all `MeshItem`, so Unbreaking, Mending and Trip Anvil repair work), trays in `SifterClient.trayFor`, tray textures and icons from `tools/workshop/gen_sifter.py`, recipes `recipe/crafting/<id>.json` (frame corners + plus-shaped wires).

| Mesh | Uses | Time | Metals | Crafted from (corners / wires) | Repair |
|---|---|---|---|---|---|
| Titanium | 10240 | 0.25 | x2.5 | gated Titanium Rods / Titanium Nuggets | Titanium Nugget |
| Cryosteel | 24576 | 0.15 | x3.2 | gated Cryosteel Rods / Cryosteel Wire | Cryosteel Wire |
| Coarse | 1024 | 0.35 | none | Andesite Alloy / flint | flint |
| Fine | 512 | 0.7 | none | Copper Sheets / Netting | Netting |
| Magnetic | 1536 | 0.5 | iron, nickel x2.5 | Iron Rods / Iron Nails, Electron Tube in the middle | Iron Nails |
| Silk | 384 | 1.0 | none | Golden Sheets / string | string |

- Ladder organics above Bronze are the Bronze value x `EXTEND` (cast iron 1.1, steel 1.2, titanium 1.3, blazesteel 1.4, cryosteel 1.6). Sherds: steel 0.3%, titanium 0.4%, blazesteel 0.5%, cryosteel 0.7%.
- Specialty profile keys: `access` (highest group minimum it works on: coarse/fine iron, magnetic/silk bronze), `column` (table column read), `keep`, `factor`, `metals` + `mult`, `sherds`. A (group, mesh) pair with no results gets no file.
- Coarse keeps `COARSE_ITEMS`; Fine keeps everything outside `MINERALS`; Silk keeps results worth at most `RARE_EV` (0.1) on the Iron Mesh column. None gives cobblestone or anything that crushes back into gravel.
- `red_rock_grit` washes on every mesh.
- JEI: `info.workshop.sifter_meshes_high` and `sifter_meshes_special` (hand-copied numbers). Advancements `workshop/titanium_mesh`, `cryosteel_mesh`, `specialty_mesh`.
- `gen_components.py` and `gen_smallparts.py` fail when a hand recipe consumes a component or Bits & Bobs part (why titanium uses nuggets).
- Not seen in a client.

## Mesh upkeep (chat 2)

Package `workshop/meshes/` (holder `MeshUpkeep`, client `client/MeshUpkeepClient`, JEI `compat/jei/MeshUpkeepInfo` + `WeavingCategory.createMeshWeaving`). `tools/sifting/gen_mesh_upkeep.py` owns `recipe/mesh_weaving/`, the three blocks' models, blockstates, loot, crafting recipes, `tags/item/hand_sieve_meshes`, advancements `workshop/{mesh_loom,coated_mesh,hand_sieve}` and lang; rerun it after changing a mesh crafting recipe or `HardwareRepairs`.

- **Mesh Loom** (`mesh_loom`, 4 SU/RPM, shaft below, 4 in / 4 out, arm point; `recipe type mesh_weaving`, `MeshWorkRecipe extends WeavingRecipe`). Four recipes per mesh: weave (crafting recipe minus 1 of each of its two commonest ingredients, 200 ticks), `repair_` (mesh + its `HardwareRepairs` part: +50% durability, twice the Trip Anvil, 80), `wax_` (mesh + 4 Honeycomb, 100), `gild_` (mesh + 4 Golden Sheets, 100). Upkeep is told apart from weaving by the result also being an ingredient; it keeps the fitted stack (enchantments, coating). Repair needs a damaged mesh, coating a mesh without that coating. Recipes are tried most ingredients first (Magnetic holds Iron's parts).
- **Coatings** (`MeshCoatings`, component `mesh_coating`, one per mesh, gold tooltip line): `waxed` skips 50% of wear; `gilded` multiplies chances below 1 by 1.25, except `no_chance_boost` (metal) results and tag results, so the 4 nugget cap holds.
- **Mesh Rack** (`mesh_rack`, 6 hooks, item handler on every side, comparator). A Sifter whose mesh breaks takes the same item from a rack on any of its 6 faces (`MeshRackBlockEntity.takeSpare`).
- **Hand Sieve** (`hand_sieve`, pre-Bronze, planks, sticks, string): mesh tag `hand_sieve_meshes` (string, netting, iron, coarse, fine), 6 empty-hand clicks per item, dry `sifting` recipes only, drops pop out above, mesh wear and coatings apply. No item handler.
- Not seen in a client.

## Mesh upkeep 2 (chat 3)

Same package and generator as chat 2 (the generator also draws the five item icons).

- **Mesh Patch Kit** / **Reinforced** (`MeshPatchKitItem`): 256 / 1536 uses back (`PATCH_USES`, a fixed amount, so weak on high meshes). Kit in one hand with the worn mesh in the other, or click a Sifter. Netting x2 + Honeycomb -> 2; reinforced: kit + 2 Steel Wire + gated Steel Plate.
- **Mesh Frame** (`mesh_frame`, component `frame_of` = "steel" etc.): a mesh broken in a Sifter (output slots, else dropped) or Hand Sieve leaves one. `mesh_weaving/reframe_*`: frame (a `neoforge:components` ingredient) + half the wires (rounded up) + any other middle part. Enchantments and coatings are lost. Hidden from creative tabs.
- **Tempering**: `mesh_weaving/temper_*` (mesh + 2 Blaze Powder) only with a lit Blaze Burner on a side of the Loom (checked in `lazyTick`). Sets `max_damage` x1.5 and component `mesh_tempered`; once, beside any coating.
- **Attachments**: `mesh_oiler` (stress x1.05) and `auto_mender` (x1.15), `MachineUpgradeItem` kinds `OILER` / `MENDER`: Sifters only, one of each, outside the normal upgrade capacity. Oiler: while lubricated, wear is skipped with chance `speed - 0.85`, max 0.75 (Grease 30%, Plant 40%, Gear Grease 50%, Gear Oil 65%, Synthetic+ 75%). Mender: input slot 2 (`WIRE_SLOT`, takes mesh repair parts only while fitted) repairs 25% once 25% is gone. Thermal gated crafting.
- **Wear alarm**: the Sifter's comparator is mesh wear 0-14, 15 = no mesh (a Signal Tuning Crystal overrides it); the `workshop_machine` display source adds the mesh's % left, "WORN" at 10% or less.
- Advancements `workshop/{mesh_patch_kit,mesh_frame,tempered_mesh,mesh_attachment}`; JEI info on each item and on the Sifters.
- Server logic checked once by a temporary game test (mend, comparator, temper, frame ingredient). Not seen in a client; breaking to frame and the Loom's heat check were not tested.

## Gravel supply (chat 4)

Holder `GravelSupply`, client `client/GravelSupplyClient`, JEI `WeavingCategory.createRockBreaking` + `GravelSupplyInfo`. `tools/sifting/gen_gravel_supply.py` owns `recipe/rock_breaking/`, the three blocks' assets, the tailings and River Silt recipes, `recipe/settling/sifting/silt_water.json`, `tags/item/gravel_bin_contents`, advancements `workshop/{rock_breaker,gravel_bin,gravel_tailings}` and lang.

- **Rock Breaker** (`rock_breaker`, 8 SU/RPM, shaft below, 1 in / 4 out, arm point, `rock_breaking`, `RockBreakingRecipe extends WeavingRecipe`): 150 ticks, the stone's gravel plus 10% flint. Inputs are copied from the `milling/` and `crushing/` gravel recipes, plus cobblestone -> Gravel. **Rule:** the side filter only limits what it takes, never what a stone becomes. Ochrum, Veridium, Asurine and Crimsite gravel are left out on purpose (compacted from flint; their stones are free and their tables are the richest).
- **Gravel Bin** (`gravel_bin`): 32 stacks of one item from `gravel_bin_contents`, item handler on every side, comparator; every 8 ticks moves up to a stack into a Sifter directly below.
- **Gravel Tailings** (`gravel_tailings`): 20% from every sifting recipe of vanilla gravel and the 18 sifting gravels (`TAILINGS` in `gen_sifter_recipes.py`). Only decor: `tailings_bricks` / `tailings_concrete` families (`gen_decor.py`), `tailings_path` (speed factor 1.25). Never back into gravel.
- **River Silt**: Clay Block (compacting), Liquid Fertilizer (mixing), Basic Fertilizer, Clay Slip (Glaze Mill), Brown Glaze.
- **Wash water**: a water (not lava) run of a Sifter fills touching Settling Tanks with `WASH_RETURN` = 75 mB Silt Water per run; settling 1000 mB gives 900 mB water + 50% River Silt (800 t).
- A temporary game test checked bin -> Sifter and the tank accepting Silt Water. The Rock Breaker was not run under power; nothing was seen in a client.

## Screening machines (chat 5)

Holder `workshop/screening/Screening` (client `ScreeningClient`), generator `tools/sifting/gen_screening.py`.

- **Deck Sifter** (`deck_sifter`, 8 SU/RPM): `DeckSifterBlockEntity extends SifterBlockEntity`, decks in slots 1, 3, 4 (`decks()`, `meshFor(recipe)`). The topmost deck whose mesh takes the material wins; speed x number of decks holding that same mesh, wear to the freshest. One mesh per item, so the nugget cap holds. Renderer and visual are the Sifter's (only the top tray moves). Compressed (16 runs) and Supercompressed versions since chat 6.
- **Mesh Changer** (`mesh_changer`, extends the Mesh Rack): every 10 ticks, for each touching Sifter, `changeMeshes` swaps a mesh at 10% or less for a fresher one of its kind, and fits a mesh that sifts the waiting material when none does.
- **Yield**: `YieldMeter` counts items and nuggets over the last minute (goggles, Display Link line). **Yield Monitor** (`yield_monitor`, sensors table, reading `yield`): signal = nuggets per minute, max 15.
- **Mixed Spoil** (`mixed_spoil`, decor table; group in `gen_sifter_recipes.py`): dirt, gravel, sand, clay ball -> 4. Sifts on every mesh for less than its parts.
- **Rotary Screen** (`screening`) and **Shaker Table** (`table_washing`): `machines_table.py` entries, so both have Compressed and Supercompressed versions already. No metal results.
- Not seen in a client.

## Big screening (chat 6)

- **Grand Screening Plant** (`grand_screening_plant`, multiblocks table, Titanium, 5x4x5, 32 SU/RPM, `screening_plant_casing`): bulk breaking, spoil mixing and screening, washing. No mesh and no metal: a sifting gravel may only be an input under `recipe/sifting/` (checked by `gen_sifter_recipes.py`).
- **Parts**: `titanium_screen_panel` (casing), `titanium_eccentric` (items table).
- **Twins**: `compressed_deck_sifter` (`gen_screening.py`), `supercompressed_deck_sifter` (`gen_supercompressed.py` AUTO). Rotary Screen twins come from `machines_table.py`.
- **Vibration Motor** (`vibration_motor`, upgrades table, motor slot): x1.5 speed and stress; Sifters, Deck Sifters, Rotary Screen, Shaker Table.

## Treasure (chat 7)

- **Finds** (`treasure_table.py`): fossils (ammonite, trilobite, fern, raptor bone), relics (clay idol, rune tablet), coins (old, silver, crown; no recipe takes a coin to metal), `crusted_relic`, `map_corner`. The gravel group is at the 24-result limit: add no more `("sift", "gravel", ...)` finds.
- **Appraisal Bench** (`appraisal_bench`, `appraising`, machines table): crusted relic + water.
- **Museum Case / Plinth** (storage table) take `#createevenmorerecipes:museum_pieces`. **Skeleton displays** are decor boxes (`gen_decor.py`).
- **Collectors**: five Freight Office contracts (contracts table) that pay vouchers.
- **Treasure Map** (`workshop/screening/TreasureMapItem`, 4 map corners): marks a spot 80-240 blocks off, points to it, pays `loot_table/treasure/map_cache` within 4 blocks (no metal, nothing gated). Tag, art, loot, lang: `tools/sifting/gen_treasure_extras.py` (run it before `gen_storage.py` on a clean tree).

## Soil and life (chat 8)

Holder `workshop/soil/SoilLife`, generator `tools/sifting/gen_soil.py`.

- **Worms**: `earthworm` and `grub` (items table; tag `worms`), sifted from dirt, mud, podzol and mycelium (`gen_sifter_recipes.py`), also on the Hand Sieve.
- **Worm Bin** (`worm_bin`, BlockKit, no power): slots worms (16), compostable scraps, compost. Eats one scrap per 16 worm-seconds; 8 scraps give 1 Rich Compost, 25% a new worm.
- **Bait**: `FisherLoot.Bait.WORMS` (tag `fishing_bait/worms`, 94/3/3, 75% faster).
- **Soil Grader** (`soil_grader`, machines table) and **graded soils** `graded_loam` / `black_earth` (`GradedSoilBlock`: 35% / 80% of its random ticks give the plant above one more). Nature's `loam` is a different, older block.
- **Leaf Mould** (`leaf_mould`): 9 leaves compacted.

## New materials (chat 9)

- Sifting groups (`gen_sifter_recipes.py`, no metal): `snow` (snow block), `ice`, `wood_ash`, `sawdust`, `ocean_sand`.
- **Ocean Sand** (decor table: sand + kelp) gives shells, sea plants, and rarely `pearl` / `black_pearl` (items table; iron mesh and up).
- **Decor** (`gen_decor.py`): `shell_bricks` and `mother_of_pearl` families, `pearl_lamp`. `pearl_merchant` Freight contract.
- **Slag Gravel**: a Rotary Screen recipe, aggregate only (10x cap: no metal).

## Polish and audit (chat 10)

- Ponder step scenes in `tools/tables/scenes_table.py`: `deck_sifter_decks`, `worm_farming`, `graded_soils`.
- The Worm Bin gives automation only its compost (`WormBinBlockEntity.automation`); its `tpl-device` exception is in `tools/check_allow.json`.
- Checked by build, `check_all`, boot with and without Sable, and `check_client` pictures. Not played in game.
