# Fluid and Industry update

<!-- tldr -->
**TL;DR** One fluid and industry line per metal (Bronze, Cast Iron, Steel, Titanium, Carbon Steel), 10 chats (plan memory `fluid-industry-plan`). Chats 1 (Bronze plumbing), 2 (Bronze foundry and water) and 3 (Cast Iron heat loops) built.
- **Code**: `fluidindustry/<stage>/`, client `fluidindustry/client/`, Ponder `fluidindustry/ponder/`, JEI `compat/jei/FluidIndustryJEI`.
- **Generated**: textures, models, blockstates, loot, recipes, advancements, lang by `tools/fluidindustry/gen_chat1.py` and `gen_chat2.py`; Ponder structures `tools/ponder/fluid_industry_plumbing.py` and `fluid_industry_heat.py`.
- **Rules**: every Bronze block's recipe has a Thermal Mechanism; numbers in the lang text are hand-copied from the block entities.
<!-- /tldr -->

## Bronze plumbing (chat 1)

Holder `fluidindustry/plumbing/BronzePlumbing`. Fluid `silt_water` (sealed bucket, not placeable); recipe type `straining` (`StrainingRecipe`: one fluid in, at most one fluid and four chance items out; `processing_time` is at 32 RPM).

- **`river_intake` / `compressed_river_intake`**: biome `#minecraft:is_river` or `#c:is_swamp` and water below or beside; 100 / 400 mB of Silt Water every 20 ticks into a 4000 / 32000 mB drain-only tank. No power. `check_progression.py` lists `silt_water` as a natural fluid.
- **`strainer` / `compressed_strainer`**: shaft from below, 4 su/RPM (x8 Compressed), Compressed 2x speed and 8x tanks (4000 mB in and out), four item slots. Run speed scales with RPM. A blocked run retries every 10 ticks. Recipe `straining/silt_water`: 500 Silt Water -> 450 water, sand 50%, clay ball 40%, River Silt 30%. No metal comes out.
- **`flow_regulator`**: `facing` = outlet, `powered` = shut. 1000 mB buffer; sides other than the outlet accept at most the dialled 1-200 mB per tick (default 20), the outlet drains, and each tick it pushes into a handler on the outlet. It never pulls.
- **`hand_transfer_pump`**: no block entity; right-click moves up to 250 mB from the back handler to the outlet handler.
- **`safety_shower`**: water only, 4000 mB; every 10 ticks washes living things up to 3 blocks below that burn or have a harmful effect (fire out, harmful effects removed, 250 mB each). Entity positions go through `SableCompat`.
- **`drip_feeder`**: `facing` = the machine; 4000 mB; moves the dialled 10-1000 mB (default 50) into it every 20 ticks. `powered` stops that and each rising edge gives one dose.

Advancements `fluid_industry/` (5). Ponder `fluid_industry/straining` and `fluid_industry/dosing`. No Supercompressed twins (listed in `check_supercompressed.py`).

## Bronze foundry and water (chat 2)

Holder `fluidindustry/foundry/BronzeFoundry`, client `fluidindustry/client/BronzeFoundryClient`.

- **`lost_wax_bench` / `bell_casting_pit` / `centrifugal_caster`** (and Compressed): `Industry4Kind`s, written by `gen_industry4.py` (`MACHINES`, `BRONZE`, `bronze_recipes()`, `info_bronze()`). Recipes: `lost_wax_casting` (honeycomb + 2 clay ball -> Wax Mould; mould + 180 mB Molten Bronze -> Cast Bronze Fitting), `bell_casting` (mould + 2 clay ball + fitting + 540 mB -> Tuned Alarm Bell), `centrifugal_casting` (sand + 90 mB -> Bronze Ring; sand + 180 mB -> Bronze Sleeve). The parts never turn back into metal.
- **`tide_mill`**: 8 RPM with water below in an ocean or beach biome; capacity per RPM by moon phase 64 / 48 / 32 (`TideMillBlockEntity`).
- **`bucket_dredge` / `compressed_bucket_dredge`**: water below in a river, swamp, ocean or beach; a scoop every 100 ticks at 32 RPM: gravel 40%, sand 35%, clay ball 25%, River Silt 20%; four extract-only slots; 4 su/RPM (x8), Compressed 2x speed.
- **`tuned_alarm_bell`**: blockstates `note` (0-11) and `powered`; use raises a semitone and rings, a rising redstone edge rings.
- **`fountain_works`**: Grand Multiblock (`MultiblockDef.FOUNTAIN_WORKS`, Cast Iron tier, 5x3x5, casing `fountain_casing`, shaft-driven): 4000 mB Silt Water -> 3600 water, 4 sand, 3 clay, 2 River Silt; and the Caster's ring and sleeve x4.

Gates: every machine has a Thermal Mechanism. The Compressed foundry machines and dredge have no Supercompressed twin (`check_supercompressed.py` `PENDING`). No Ponder for chat 2.

## Cast Iron heat loops (chat 3)

Holder `fluidindustry/heat/HeatLoops`. Fluids `thermal_oil`, `hot_thermal_oil`, `scalding_thermal_oil` (sealed buckets). Mixing, heated: 500 Base Oil + redstone, or 1000 Plant Oil + 2 redstone, -> 500 Thermal Oil. The loop is lossless.

- **`thermal_oil_heater` / `compressed_thermal_oil_heater`**: reads `HEAT_LEVEL` of the block below; FADING or KINDLED makes Hot, SEETHING makes Scalding, 20 / 40 mB a tick (lagged +25%), 4000 / 32000 mB each way. A Heat Jacket below counts as no heat (or the loop would heat itself). It is a `HeatDemander` (Heated), so a Heat Exchanger below burns fuel for it.
- **`heat_jacket`**: has `BlazeBurnerBlock.HEAT_LEVEL`, so Basins and our heated machines read it like a burner. It shows heat only while the machine above demands heat its oil can give (`HeatDemander`, else `HeatDemand.required`, checked every 10 ticks) and then turns 10 mB a tick (lagged 8) into cold oil. Not a `BoilerHeater`. Like the Heat Exchanger, it does not heat machines that neither implement `HeatDemander` nor are Basin operators.
- **`expansion_tank`**: 16000 mB of cold oil, pushes 40 mB a tick into the block below, comparator by fill.
- **`heat_meter`**: `facing` points away from the block it reads; comparator 0 / 8 / 15 from that block's `HEAT_LEVEL` or hot oil; goggles and Display Link source.
- **`slag_wool_lagging`** (`LaggingItem`): sets `lagged` on a heater or jacket (`LoopBlock`); their loot tables return it. No way to strip it without breaking.
- **Decor**: `lagged_pipe_cladding`, `lagged_tank_cladding` (+ slab, stairs) in `gen_decor.py`, cut from Foundry `slag_wool`.

Every machine has a Thermal Mechanism. The Compressed heater has no Supercompressed twin. Ponder `fluid_industry/heat_loop`; advancements `fluid_industry/` (4 more).

## Testing

A headless game test (temporary, `guide/testing.md`) confirmed the strainer run, the regulator cap, the regulator -> feeder -> tank chain and the shower. Not tested: the River Intake biome check, the Hand Transfer Pump, a Drip Feeder redstone pulse, anything on a Sable sub-level. Nothing has been seen in a client.

Chat 2: compile, `check_all` and the boot smoke tests only; none of its machines has been run in a game or seen in a client.

Chat 3: a temporary game test confirmed the heater over a Blaze Burner, no heating over a jacket, and the jacket idling then heating under a Basin with a Mixer. Not tested: the Heat Meter, Expansion Tank, lagging, Compressed heater, Sable. Nothing seen in a client.
