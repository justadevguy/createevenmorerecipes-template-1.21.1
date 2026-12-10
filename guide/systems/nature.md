# Nature update (spec, v1.0.44)

Package `com/more_recipes/even_more_recipes/nature/`, holder `Nature`, client holder `NatureClient`, advancement root `nature/root`. Branch `nature`, worktree `.worktrees/nature`. Status: stages 1-5 built (see "As built"), stage 6 planned. Fan Bulk Growing (`growing/`, saplings and blocks) and Sweetening (`sweetening/`, sugar cane) already exist and stay unchanged except for the Greenhouse segment (see Fan).

## Already built elsewhere (do NOT duplicate; found when stage 1 started, 2026-12-09)

The first plan listed machines the mod already has. Reuse them; Nature only adds what is missing.

| Planned | Already exists | Where |
| :--- | :--- | :--- |
| Compost Press, Humus, Peat | Composter Drum (+ Compressed), Rich Compost, Composted Soil, Peat, Dried Peat | `workshop.md` 99-104 |
| Crop Sprinkler | Irrigation Sprinkler (water / Liquid Fertilizer), Sprinkler + Steel Sprinkler | `frontier.md` FR9, `infrastructure.md` |
| Nutrient Slurry fluid | Liquid Fertilizer (Mixer: Bone Meal or Rich Compost + water) | `frontier.md` FR9 |
| Resin Tap (Sap, Rubber) | Tree Tap (Pine Resin, Latex, Tree Sap), Rubber, Vulcanizer | `fluid-expansion.md` B1 |
| Tannery / Bark | Debarker, Bark Mulch, Tanning Vat | `frontier.md` FR3 |
| Charcoal Kiln | Pyrolysis Retort, Coke Oven | `fluid-expansion.md`, `workshop.md` |
| Greenhouse Glass + Greenhouse fan segment | Greenhouse Controller (Quartz), Verdant Quartz fan booster, Bulk Growing of any Bone Meal block | `quartz.md` 250-256, `fan.md` |
| Honey Extractor, Apiary Frames, Honey | Honey Extractor, Apiary Frame, Hive Sweetening | `workshop.md` 74-79 |
| Fertilizer source | Ammonium Nitrate prills (Prilling Tower), Wood Ash, Sulfuric Acid, Ammonia | `fluid-expansion.md` |
| Tree felling | Create Saw / Steel Saw (tree felling) | `kinetic.md` |

Dropped from scope: Compost Press, Crop Sprinkler, Nutrient Slurry, Resin Tap, Tannery, Charcoal Kiln, Greenhouse Glass, Greenhouse fan segment. Changed: Apiary becomes the multiblock that uses Apiary Frames; Tree Feller becomes a Tree Planter (replanting) only; the "Fertile" buff channel is built in stage 2 with the farming machines (a channel with no machine that uses it would be inert).

## Rules

- Tiered like other updates: base tier Andesite/Brass (Create's Andesite / Precision Mechanism), Compressed versions Bronze-graded and Thermal-gated (`guide/systems/thermal.md`). Use the `createevenmorerecipes:gated/<form>/<metal>` tags, never `c:` tags.
- **No infinite yield**: a Compressed Harvester or Planter multiplies speed and area, never yield per crop. Crop Genetics raises yield only up to a fixed cap (to decide, stage 5), and mutations never create items out of nothing.
- Nothing here gives metal (Resin, Bark, Honey and the rest stay metal-free). Fertilizers must not become inputs to the ore line. Sifting rules in `ore-refining.md` are unchanged.
- New fluids go through Fluid Expansion's registration and corrosion/viscosity tables (`fluid-expansion.md`). Ethanol and Biodiesel are added last, after Oil Works has merged (`oilworks.md`).
- Hand-copied numbers (yields, speeds, odds, capacities) go in both lang/JEI text and here.
- Generated files: before adding any recipe/asset dir check `guide/generated-files.md`; prefer a `tools/nature/` generator for bulk recipes and assets.

## Farming

- **Crop Harvester / Crop Planter** (base, Compressed): area set with a wrench, output to belt/inventory/Packager.
- **Greenhouse Glass** multiblock: sky light, water and an optional Grow Lamp speed up crops.
- **Crop Sprinkler**: water plus fertilizer slurry hydrates and speeds nearby crops.
- **Tree Feller / Tree Planter**: replants, drops logs to belts or a Packager.
- **Mushroom Cellar**, **Kelp Tank**, **Cane / Bamboo Cutter**.
- **Irrigation Pump**: windmill-powered, supplies water to field channels.

## Soil and fertilizer

- **Compost Press**: Compost, Humus, Bone Meal blends.
- Fertilizer tiers: Basic, Nitrate, Phosphate, Guano (different boosts).
- **Fertilizer Spreader** (deployer-style); the Sprinkler also accepts fertilizer.
- **Nutrient Slurry** fluid; Maintenance buff channel "Fertile" (`maintenance.md`).
- Soil blocks: Loam, Peat, Humus, each with a crop modifier.

## Timber and plant materials

Revised after the overlap audit: Tree Tap (Pine Resin, Latex, Tree Sap), Rubber, Debarker (Bark), Bark Mulch, Pyrolysis Retort and Ethanol already exist, and Oil Works (`oilworks.md`) already plans Biodiesel (Reactor: Plant Oil + Methanol + Lye), so Resin Tap, Charcoal Kiln, Ethanol and Biodiesel are not built here.
- **Sawmill** (+ Compressed): logs, wood, stems, hyphae and bamboo blocks (stripped or not) to planks and Sawdust.
- **Plant Fibre** (milled reeds and vines) to String, **Wood Pulp** (mixed from Sawdust or Fibre) to Paper, Bioplastic Sheet, or wood Mash for fermentation.
- **Particle Board** (Sawdust + Plant Oil), **Block of Bioplastic**.

## Animals and bees

Revised after the overlap audit: the Honey Extractor, Apiary Frames and Hive Sweetening, the Tanning Vat and the Mechanical Fisher already exist, so there is no Tannery and no frame tiers. Stage 4 adds animal machines on the area-machine base (`nature/farm/`) and a Royal Jelly source.
- **Animal Breeder**, **Milker**, **Shearer**, **Egg Collector**, **Apiary** (each + Compressed); Royal Jelly, Cheese; milk as a pipeable fluid (NeoForge's `minecraft:milk`).

## Crop Genetics (extra)

Seeds carry a **vigor** (1 to 5). The **Seed Sorter** finds vigor 1 seeds in a pile; the **Cross-breeder** raises it. A Crop Planter records the vigor of what it plants; a Crop Harvester gives +25% of each non-seed drop per vigor point. Details and numbers in "As built" (stage 5).

## Fan

Dropped: the Greenhouse fan segment (Bulk Growing already grows any Bone Meal block, the Greenhouse Controller and the Verdant booster exist). No mixin was needed for the whole update.

## Decor, Ponder, advancements, Display Sources

- Scarecrow, Bird Bath, Beehive decor.
- Ponder scenes for Harvester/Planter, Greenhouse, Apiary, Cross-breeder.
- Advancement tree `nature/root`.
- Display Sources for crop and bee stats (registered by hand in `commonSetup`).

## Integration

- Fan: Greenhouse segment (above). Fluid Expansion / Oil Works: Nutrient Slurry, Plant Oil, Ethanol, Biodiesel, Honey, Milk. Maintenance: "Fertile" channel. JEI: own categories via `CreateRecipeCategory.Builder`, info pages per machine. Update CLAUDE.md's guide list and Rules when built.

## Stages and agents

1. **Foundation**: holder, Compost Press, fertilizers, soil blocks, fluids, Fertile channel, gated tags.
2. **Farming**: Harvester/Planter, Greenhouse Glass, Sprinkler, Irrigation Pump, Tree Feller/Planter, Cellar/Tank/Cutter.
3. **Timber**: Sawmill, Resin Tap, Kiln, Fibre, Bioplastic (Ethanol/Biodiesel last).
4. **Animals and bees**: Apiary, Animal Pen modules, Tannery.
5. **Genetics and fan**: Sorter, Cross-breeder, Greenhouse fan segment (main agent, mixin).
6. **Polish**: JEI, Ponder, advancements, Display Sources, decor, lang, guide, client-log check.

Agents (CLAUDE.md rules): main agent keeps mixins, balance and cross-system work; one `haiku` agent for bulk asset JSON per stage; `sonnet` agents for independent Java chunks (BEs, renderers, Flywheel visuals, JEI, Ponder). Each stage: `./gradlew compileJava`, `python3 tools/check_assets.py`, `python3 tools/check_gated_tags.py`, client-log grep (`guide/testing.md`).

## As built (per stage)

**Stage 1 Foundation** (package `nature/`, holder `Nature`, generator `tools/nature/gen_nature_foundation.py`):
- Fertilizers (`FertilizerItem`, `useOn` + Dispenser behaviour registered in `Nature.commonSetup`, so Deployers work): apply Bone Meal N times in a row, stopping when the plant is finished. Rich Compost is 2. **Basic Fertilizer 3** (crafting: Rich Compost + Wood Ash -> 2), **Nitrate Fertilizer 4** (crafting: Ammonium Nitrate + Rich Compost -> 2), **Phosphate Fertilizer 5** (Mechanical Mixer: 4 Bone Meal + 250 mB Sulfuric Acid -> 4), **Guano 6** (Composter Drum: 2 Bone Meal + Phantom Membrane + Rotten Flesh -> 2, 120 ticks). Recipes in `recipe/crafting/nature/`, `recipe/mixing/nature/`, `recipe/drum_composting/guano.json`.
- **Loam**: a plain block (copy of Dirt), in `#minecraft:dirt`, `#minecraft:bamboo_plantable_on`, `mineable/shovel`, and in the new block tag `createevenmorerecipes:growth_soils` (with Composted Soil). Crafting: 2 Composted Soil + Sand + Clay Ball -> 3. A hoe turns it into farmland (`BlockEvent.BlockToolModificationEvent` in `Nature`).
- Only hook outside the package: `ComposterDrums.isOverCompostedSoil` now tests `#createevenmorerecipes:growth_soils` (Composted Soil and Loam give the same Bulk Growing bonus, `workshop.md` 103).
- Not done yet (deliberately): JEI info pages and advancements (stage 6), Fertile buff channel (stage 2), Fertilizer Spreader (stage 2). Verified: `compileJava`, `check_assets.py`, `check_gated_tags.py`; no client run yet.

**Stage 2 part 1: Crop Harvester / Crop Planter** (`nature/farm/`, holder `CropMachines`, client `nature/client/NatureClient`, generator `tools/nature/gen_nature_farm.py`):
- Four blocks, four block entity types (`WorkshopMachines.register`): `crop_harvester`, `crop_planter` and their `compressed_` versions. One block class `CropAreaBlock<BE>` (kinetic, shaft from below, like the Irrigation Sprinkler), one base block entity `CropAreaBlockEntity` (nine-slot `ItemStackHandler`, reach, cooldown, goggles) with `CropHarvesterBlockEntity` and `CropPlanterBlockEntity`.
- Numbers: stress 4 SU/RPM (Compressed 32); nothing below 8 RPM; radius `clamp(2 + |rpm|/32, 2, cap)`, cap 5 (11 x 11) base, 7 (15 x 15) Compressed; area = its own layer and the two below; base 4 jobs every 40 ticks, Compressed 16 every 20 (8x, matching the stress). Compressed multiplies speed and reach only, never yield.
- **Harvester**: cuts ripe `CropBlock`s, Nether Wart, Cocoa, Sweet Berries (age reset to 1, bush kept), Melon and Pumpkin blocks, with an unenchanted Iron Hoe's loot (`BlockState.getDrops`, no Fortune). A crop whose clone item (seed) is in its drops is replanted at age 0 for one of them. A crop is skipped when all its drops would not fit the buffer (`canStore` simulates), so a full buffer stops it. Item capability: extract only, every side but down.
- **Planter**: plants `CropBlock`, `StemBlock`, Nether Wart and Sweet Berry `BlockItem`s from its store on empty spots whose block `canSurvive`; Dirt, Grass Block, Coarse Dirt, Dirt Path and Loam are tilled to farmland first when that makes the plant survive (not for Nether Wart). Item capability: insert only (seeds), every side but down.
- Client: spinning partials `crop_harvester/blades`, `crop_planter/dibbler` (+ compressed) through `SpinningPartRenderer` (renderer and Flywheel visual); models, blockstates, loot tables and the Compressed textures are generated.
- Recipes (`recipe/crafting/nature/`): base `NHN/SMS/ DC ` with Iron Nails, Iron Hoe (Harvester) or Hopper (Planter), Iron Sheets, Andesite Mechanism, Andesite Casing; Compressed = `GMG/SXS/RSR` (Bronze Gear, Thermal Mechanism, Bronze Sheet Block, base machine, Bronze Rivets), so Thermal-gated.
- Verified with a temporary game test (deleted): harvester cut 3 ripe wheat, kept the unripe one, replanted at age 0; planter planted 4 seeds on Dirt x3 + Loam (tilled), kept the rest; 6-step Guano finished a wheat plant. Not looked at in a client; goggle text, partial models and the Flywheel visual are unchecked.

**Stage 2 part 2: the other area machines** (`nature/farm/`, all share `CropAreaBlock` / `CropAreaBlockEntity`; `CropMachines` registers each as a `Pair` of base + Compressed, `CropMachines.ids()` lists them for the client and generators):
- **Tree Planter** (`TreePlanterBlockEntity`): plants Saplings (`SaplingBlock` items) where the Sapling `canSurvive` and no `#minecraft:saplings` / `#minecraft:logs` block is within one block (3x3x3), so crowns have room. Insert-only item handler.
- **Cane Cutter** (`CaneCutterBlockEntity`): cuts Sugar Cane, Cactus and Bamboo above each column's base block (the block below must be the same plant, so the base stays), from the top down; each block cut is one job; reach up to 6 layers above its own layer. Drops go to the output buffer (extract-only handler), a block is skipped when its drops would not fit.
- **Fertilizer Spreader** (`FertilizerSpreaderBlockEntity`): feeds every plant `FertilizerItem.canApply` accepts, spending the weakest stored fertilizer first (Bone Meal 1, Rich Compost 2, Basic 3, Nitrate 4, Phosphate 5, Guano 6 steps; `stepsOf`). One plant = one job. Insert-only handler for those items.
- **Irrigation Pump** (`IrrigationPumpBlockEntity`): while a water block (any `FluidTags.WATER`) touches any side but the bottom, sets every farmland in reach to full moisture, free. Reach cap 9 (19 x 19) base, 13 (27 x 27) Compressed (`baseCap` / `compressedCap` overrides); no item handler. Hydrates only: the Irrigation Sprinkler (Frontier) is still what speeds crops up.
- Same numbers as the Harvester/Planter (stress 4 SU/RPM, Compressed 32; 4 jobs per 40 ticks, Compressed 16 per 20). Recipes: the base `NHN/SMS/ C ` with a different centre item (Iron Hoe, Hopper, `#minecraft:saplings`, Shears, Bone Meal, Create's Mechanical Pump), Compressed `GMG/SXS/RSR` (Thermal-gated). Generator `tools/nature/gen_nature_farm.py` writes the six machines' assets and recipes (spin part named `<id>/spin`, so `NatureClient` builds the partials from `CropMachines.ids()`).

**Stage 2 part 3: growing beds** (`nature/bed/`, holder `GrowingBeds`, JEI `compat/jei/NatureJEI` + `NatureBedCategory`, generator `tools/nature/gen_nature_beds.py`): **Mushroom Cellar** and **Kelp Tank**, each with a Compressed version, on the Workshop machine base (`GrowingBedBlockEntity`, `GrowingBedBlock`; layout 3 input slots, 9 outputs, the tank also a 4000 mB input tank; Compressed `LAYOUT.compressed()`; 4 SU/RPM, Compressed 32; arm points `mushroom_cellar` etc.; organic: Verdant crystal and Byproduct Recovery apply, though no recipe has a chanced result). Recipe types `createevenmorerecipes:cellar_growing` / `tank_growing` (`BedRecipe`: up to 3 item ingredients, at most 1 fluid ingredient, up to 3 results, `processing_time` at 16 RPM). Every recipe gives back more of its stock than it takes:
- Cellar (6, `recipe/cellar_growing/`): Brown or Red Mushroom + Rich Compost -> 4 (200 ticks); Crimson or Warped Fungus + Rich Compost -> 3 (240); Brown or Red Mushroom + 2 Bone Meal -> 3 (160).
- Tank (8, `recipe/tank_growing/`, each 250 mB water): Kelp, Seagrass, Bamboo, Sugar Cane, Cactus, Sweet Berries 1 -> 3 (140-200 ticks), Sea Pickle and Lily Pad 1 -> 2.
- Crafting: `NHN/SMS/ C ` with Mycelium (Cellar) or Create's Fluid Tank (Tank) in the centre; Compressed as above.

**Stage 2 part 4: Fertile buff channel** (Maintenance framework, the only edits outside `nature/`): `BuffChannel.FERTILE` (appended last, 72,000 ticks max, gold; does not count towards Fully Serviced), `MachineBuffs.accepts` (any `CropAreaBlockEntity`), `MachineBuffs.workFactor`, a happy-villager particle, `MaintenanceItems` (four `BuffItem` packs), `Maintenance`'s tab. `CropAreaBlockEntity.tick` multiplies `actionsPerPass()` by the factor and carries the fraction to the next pass. Grades (`BuffGrades`): **Nutrient Pack x1.25 / 12,000 ticks**, **Nitrate Pack x1.5 / 24,000**, **Phosphate Pack x1.75 / 36,000**, **Guano Pack x2.0 / 48,000** (crafting: 2 Basic / Nitrate / Phosphate Fertilizer or Guano + Paper -> 2 packs, `recipe/crafting/nature/<pack>.json`, written by `gen_nature_foundation.py`), and the fluid grade **Liquid Fertilizer x1.5** (1 mB per 20 ticks, registered in `Nature.commonSetup`), usable by every delivery block (Service Bay, attachments, cans) that accepts the channel. Bays and attachments reach the area machines like any machine. Not capped by the speed cap (it is not a speed channel). Hand-copied numbers: lang `maintenance.grade.*`, item tooltips here.
- Verified with temporary game tests (deleted): Tree Planter planted two trees on four grass tiles (spacing rule), Cane Cutter kept the base and took two canes, Spreader spent the Bone Meal before the Guano, Pump hydrated farmland beside water, all 14 bed recipes load, a Guano Pack gives the Harvester x2 and is refused by the Cellar, Liquid Fertilizer is a grade. Not looked at in a client: the six area-machine models, the four bed models (the Kelp Tank uses a translucent render type), goggles, particles and JEI pages.
- Not done (stage 6): JEI info pages for these machines, Ponder, advancements, Display Sources, the Maintenance guide / JEI info page entry for the Fertile channel (`maintenance.md`), CLAUDE.md's guide list.

**Stage 3 Timber** (`nature/timber/`, holder `Sawmills`, materials `nature/NatureMaterials`, generator `tools/nature/gen_nature_timber.py`):
- **Sawmill / Compressed Sawmill** (`SawmillBlock`, `SawmillBlockEntity`, Workshop base, layout `items(1, 9)`, Compressed `.compressed()`; 4 SU/RPM, Compressed 32; arm points `sawmill`, `compressed_sawmill`). Recipe type `createevenmorerecipes:sawmilling` (`BedRecipe`, shared with the growing beds; 1 ingredient, up to 3 results; `processing_time` at 16 RPM). 42 generated recipes in `recipe/sawmilling/`: for the eight overworld woods plus crimson / warped, `<w>_log` and `<w>_wood` (80 ticks) -> 6 planks + 2 Sawdust, `stripped_<w>_log` / `stripped_<w>_wood` (60 ticks) -> 6 planks + 1 Sawdust; bamboo block 4 planks + 2 Sawdust (stripped 1). Nothing makes logs, so no loops. Debarker + Sawmill is the rich route (Bark and stripped log first). Crafting: `NHN/SMS/ C ` with Create's Mechanical Saw; Compressed `GMG/SXS/RSR` (Thermal-gated).
- **Items** (`NatureMaterials`): `sawdust`, `plant_fibre`, `wood_pulp`, `bioplastic_sheet`; blocks `particle_board`, `bioplastic_block`.
- **Recipes**: Millstone (`recipe/milling/nature/`): Sugar Cane 2 Fibre, Bamboo / Kelp / Vine 1, Short Grass and Fern 1 + 50% another; Loom (`weaving/plant_fibre_string`): 3 Fibre -> 2 String; Mixer (`mixing/nature/`): 4 Sawdust + 250 mB water -> 2 Pulp, 4 Fibre + 250 mB water -> 3 Pulp, heated 3 Pulp + 100 mB Glycerin -> 2 Bioplastic Sheet; Press (`pressing/nature/paper_from_pulp`): 1 Pulp -> 1 Paper; Basin (`compacting/nature/particle_board`): 8 Sawdust + 100 mB Plant Oil -> 4 Particle Board; Fermenting Vat (`fermenting/wood_mash`): 4 Pulp + 1000 mB water -> 1000 mB Mash + 50 mB CO2 (a renewable route to Ethanol through the existing Column / Pot Still); crafting 9 Bioplastic Sheet <-> Block.
- **Data maps**: furnace fuel Sawdust 100, Plant Fibre 100, Particle Board 300 ticks; compost chances Sawdust 0.2, Plant Fibre 0.3, Wood Pulp 0.3 (`data/neoforge/data_maps/item/compostables.json`, new file).
- JEI: `NatureBedCategory` page `sawmilling`. Verified with a temporary game test (deleted): all 42 sawmilling recipes and the other 14 recipes checked by id load. Models and textures not seen in a client.
- Found while testing (not Nature): two `reacting/titanium/titanium_tetrachloride_from_*_slag` recipes fail validation at load (from the Titanium commit on main).

**Stage 4 Animals and bees** (all in `nature/farm/`, registered as more `CropMachines.Pair`s; same numbers as the other area machines: stress 4 SU/RPM, Compressed 32; 4 jobs per 40 ticks, Compressed 16 per 20; reach 2 + RPM/32 up to 5, Compressed 7, horizontally, plus 3 blocks up and down for animals):
- `CropAreaBlockEntity` gained `fluidHandler()` (the Milker's, registered for all pairs, null for the rest), `entitiesInReach` (box in world space; a Sable sub-level machine is projected out, distances go through `SableCompat`) and `cooldownOver` (per-animal cooldown kept in the entity's persistent data).
- **Animal Breeder** (`AnimalBreederBlockEntity`): per species, puts adult pairs in love (`setInLove`) with food from its store (`Animal.isFood`, 2 items per pair, 2 jobs); stops feeding a species at 12 animals in reach (24 Compressed, `populationCap`), so farms cannot run away. Insert-only handler (any item).
- **Milker** (`MilkerBlockEntity`): Cows, Mooshrooms and Goats, adults only, 250 mB milk each, at most once per 1200 ticks per animal, into a 8000 mB tank (Compressed 64000), drain-only fluid handler; `Nature.init` calls `NeoForgeMod.enableMilkFluid()` (Create enables it too). Goggles: milk amount.
- **Shearer** (`ShearerBlockEntity`): every `IShearable` that is shearable (Sheep, Mooshrooms, modded), drops into the buffer; stops with fewer than 2 free slots. Extract-only.
- **Egg Collector** (`EggCollectorBlockEntity`): 1 Egg per adult Chicken per 3000 ticks (cooldown in the chicken); stops when an Egg does not fit. Extract-only.
- **Apiary** (`ApiaryBlockEntity`): each Sugar lifts the honey level of one Beehive / Bee Nest in reach that has bees inside and is not full by 1 (1 job); 1 job in 8 also leaves a **Royal Jelly** in the buffer. The handler lets only Sugar in and only non-Sugar out; the Honey Extractor and Deployers still harvest the honey.
- **Items** (`NatureMaterials`): `royal_jelly` (food: 6 hunger, Regeneration II for 10 s), `cheese` (food: 5 hunger). Cheese: `recipe/fermenting/cheese.json` (Fermenting Vat, 2400 ticks: 1000 mB milk + Salt -> 2 Cheese; written by `gen_nature_foundation.py`). The Fertile channel (stage 2) applies to these machines too.
- Recipes: `NHN/SMS/ C ` with Wheat (Breeder), Bucket (Milker), Shears (Shearer), Egg (Egg Collector), Beehive (Apiary); Compressed `GMG/SXS/RSR` (Thermal-gated). `gen_nature_farm.py` writes all assets and recipes.
- Verified with a temporary game test (deleted): two cows put in love with 2 of 4 wheat, two cows milked 500 mB and the cooldown held, drain works, a sheep sheared into the buffer, a chicken's egg collected, a hive with a bee fed (empty hive untouched, 1 Sugar used), the cheese recipe loads. Not looked at in a client. Found: NeoForge's milk fluid is `minecraft:milk`, not `neoforge:milk`.

**Stage 5 Crop Genetics** (`nature/genetics/`, holder `GeneticsMachines`, rules in `Genetics`, `GeneticsBlock` / `GeneticsBlockEntity`; assets from `gen_nature_farm.py`):
- **Vigor**: int data component `createevenmorerecipes:vigor` (1-5, absent = 0, synced), shown in the tooltip (`NatureClient.onTooltip`). A planted crop's vigor is chunk data (attachment `crop_vigor`: block position as a long -> vigor, `Genetics.vigorAt` / `setVigorAt`). **Crop Planter** records the vigor of the seed it plants (0 clears the entry); **Crop Harvester** reads it, adds `count x vigor x 25%` to every non-seed drop stack (the fraction rounded up by chance, `Genetics.boost`; at most x2.25), keeps the entry when it replants and clears it when the crop is removed. Hand-harvested crops give no bonus; a crop replanted by hand over a stale entry would keep it (not fixed).
- **Seed Sorter** (+ Compressed; 4 input and 4 output slots): needs 8 RPM, progress `|rpm| / 16` per tick (Compressed x2), a cycle is 20 ticks; per cycle sorts 4 seeds (Compressed 16): a seed without vigor has a 10% chance to come out with vigor 1, every seed comes out, count never changes. Stalls when the output is full.
- **Cross-breeder** (+ Compressed): slots 0 and 1 hold two seeds of the same item, slot 2 an optional Royal Jelly (only that fits); a cycle is 160 ticks at 16 RPM; consumes one of each parent (and the jelly) and makes **2** children, so seeds are never duplicated. Child vigor = the better parent's, 25% chance +1 and 10% chance -1 (cap 3); with Royal Jelly 60% chance +1, no loss, cap 5.
- Item handler: slots 0-3 insert-only (seeds, jelly), 4-7 extract-only; never from below. Stress 4 SU/RPM (Compressed 32). Recipes: `NHN/SMS/ C ` with Wheat Seeds (Sorter) or Golden Carrot (Cross-breeder); Compressed `GMG/SXS/RSR`. Seeds are any `BlockItem` the Crop Planter plants (`CropPlanterBlockEntity.isSeed`: crops, stems, Nether Wart, Sweet Berries, so also Carrots and Potatoes).
- Verified with a temporary game test (deleted): 64 seeds sorted keeping the count with a plausible number of vigor 1 seeds, 20 vigor-3 pairs gave 40 children with vigor <= 3, slot 2 takes only jelly, a Planter recorded vigor 4, the Harvester returned 2 wheat (1 + 4 x 25%) and kept vigor 4 after replanting. Not looked at in a client.

