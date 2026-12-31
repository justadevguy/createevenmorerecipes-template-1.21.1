# Oil Expansion

Plan: `guide/plans/archive/oil-expansion-plan.md`. Builds on the Fluid Expansion wells (`fluid-expansion.md`) and Oil Works.

## Chat 1: drilling (`fluids/drilling/`)

A Pumpjack on a Wellhead works unchanged; drilling is the upgrade path.

- **Deep reservoirs** (`DeepReservoirs`, chunk attachment `deep_reservoir`, own seeded roll so `OilDeposits` is unchanged): 1 chunk in 10
  (oil-rich 1 in 4), 300-1500 buckets, 80-220 m, pressure = depth + 0-60 bar (only shown so far), sour 50%, richness 0.75-1.75.
  The record also holds `drilled` (metres), kept even when there is no deep reservoir. Shallow deposits have a depth of 24-56 m
  (`shallowDepth`, from the seed).
- **Core Sampler** (64 uses): chat report of shallow oil, deep reservoir, depths, pressure, drilled depth. Uses the clicked block's chunk.
- **Rotary Table** (32 SU/RPM, at least 32 RPM, `rpm/64` m/s) on a Wellhead with 3 Derrick Masts above. Target: deep depth, else
  shallow depth. Per metre: 1 bit wear, 25 mB Drilling Mud to Spent Mud (own 4000 mB tanks; a running Mud Pump beside the
  Wellhead is used first); 1 Drill Pipe per 5 m. Automation may only insert items.
- **Bits**: Cast Iron (100 m, 128 m of wear), Hardened Steel (160 m, 256), Titanium (220 m, 512).
- **Drilled well** (`drilled >= shallow depth`, in `PumpjackBlockEntity`): rate x1.25, oil x1.2 per mB taken. Mud x fracking x
  drilled is capped at 3.5 (`COMBINED_CAP`). A deep reservoir drilled, cased and
  perforated (chat 2) is pumped first.
- **Shale Shaker / Compressed** (8 / 64 SU/RPM, `ChemRecipe.Kind.SHALE_SHAKING`): 500 mB Spent Mud to 400 mB Drilling Mud + 1.5
  Drill Cuttings on average; cuttings wash into gravel and sand. No Supercompressed twin yet (listed in `check_supercompressed.py`).

Assets, recipes, lang, advancements: `python3 tools/fluids/gen_drilling.py`; Spent Mud bucket: `gen_fluid_textures.py`;
Ponder: `tools/ponder/fluids_a.py` (`drilling_rig`) + `gen_ponder_structures.py`, `gen_ponder_lang.py`.

## Chat 2: well control (`fluids/drilling/`)

The state of a well is in the chunk's `DeepReservoir` (`drilled`, `cased`, `perforated`, `gushing`).

- **Casing** (`RotaryTableBlockEntity`): once the hole is at its target, 1 Well Casing + 100 mB Cement Slurry per 10 m, at the
  drilling speed (needs the masts). Third item slot and third tank; old saves are resized on load.
- **Perforating Gun** (`WellToolItem`, used on the Wellhead or what stands on it): needs a deep reservoir drilled and cased to
  its depth. `accessible()` needs it, so a deep reservoir is only pumped after perforation.
- **Blowout Preventer**: beside the Wellhead (4 sides). Without it, the metre that reaches the deep reservoir starts a
  `Gusher` (ticked by the Wellhead every 10 ticks): 400 mB/s of the reservoir lost, flammable gas in `VapourField`, up to 8
  Oil Slick sources on open ground (config `gusherSpills` in `createevenmorerecipes-oilworks.toml`), no blocks broken. Ends with
  a **Capping Stack** or when the pressure can no longer flow.
- **Pressure**: `currentBar = pressureBar x (0.4 + 0.6 x share left)`; flows while `>= 0.75 x depth`.
- **Production Choke**: on a perforated deep Wellhead in the Pumpjack's place; 200 mB/s x richness x opening (0-100% in 25%
  steps), oil x1.2 per mB taken, redstone shuts it, no mud or fracking. Claims the chunk like a Pumpjack. Comparator: spare
  pressure.
- **Well Logger**: beside the Wellhead; goggles, Display Source `well_logger`, comparator = share left of the reservoir in use.

Assets, recipes, lang, advancements: `python3 tools/fluids/gen_well_control.py`; Ponder `well_control`.

## Chat 3: well stream and recovery (`fluids/recovery/`)

- **Live Crude**: a drilled well's Pumpjack brings up Live Crude (Sour Live Crude from a sour deposit) and the Production
  Choke always does; heavy deposits still give Heavy Crude, undrilled wells are unchanged.
- **Three-Phase Separator / Compressed** (8 / 64 SU/RPM, `ChemRecipe.Kind.THREE_PHASE_SEPARATING`): 1000 mB Live Crude to 850
  crude + 200 gas (Petroleum or Sour) + 250 Produced Water.
- **Produced Water Treater / Compressed** (`Kind.WATER_TREATING`): 500 Produced Water + 500 water to 1000 Injection Water + 25
  crude; heated Produced Water alone 1000 to 400 Brine + 50 crude.
- **Injection Well** (8 SU/RPM, at least 32 RPM, 200 mB/s at 64 RPM, any drilled chunk): puts oil back into a drained deposit
  (or a drained perforated deep reservoir) up to `OilRecovery.SHARE` = 0.3 of capacity, once per chunk (attachment
  `oil_recovery`, one counter for shallow and one for deep). Oil per mB: water 0.5 (heavy 0.25), CO2 and steam 1. Steam is for
  heavy deposits only; while oil is left it warms the chunk for 40 ticks, and the Pumpjack's heavy factor is then 1.2, not 0.7.
- **Gas Lift Valve** (beside the Wellhead, 4000 mB Petroleum Gas): pumping x1.35 (inside `COMBINED_CAP` 3.5 for the Pumpjack),
  0.1 mB gas per mB of oil; a choked well flows down to 0.5 bar per metre.
- Neither twin has a Supercompressed version yet (`check_supercompressed.py`).

Assets, recipes, lang, advancements: `python3 tools/fluids/gen_recovery.py`; fluid textures: `gen_fluid_textures.py`; Ponder
`well_recovery`.

## Chat 4: heavy crude (`fluids/heavy/`)

Bitumen and Asphalt Binder are now a line: deasphalt -> hydrocrack or hydrotreat, visbreak -> hydrocrack, or oxidise.

| unit (+ Compressed) | tier, drive | recipe type and recipes (1000 mB feed) |
|---|---|---|
| Hydrocracker (+ Parallel, Routed rows) | Steel, 24 SU/RPM, Superheated, Zeolite, **High** pressure | `hydrocracking`: Deasphalted Oil + 250 Crude Hydrogen -> Jet Fuel 400, Diesel 450, H2S 80; Fuel Oil -> Diesel 600, Naphtha 250, H2S 80 (240 ticks) |
| Visbreaker | Cast Iron, non-kinetic, Superheated | `visbreaking`: Bitumen -> Fuel Oil 700, Naphtha 100, Petroleum Gas 100; Asphalt Binder -> Fuel Oil 600, Diesel 150, Gas 80 |
| Propane Deasphalter | Steel, 12 SU/RPM, **Pressurised**, no heat | `deasphalting`: + 200 Propane: Bitumen -> Deasphalted Oil 600 + 3 Asphaltene; Asphalt Binder -> 450 + 4 |
| Bitumen Oxidiser | Cast Iron, 8 SU/RPM, Heated | `bitumen_oxidising`: + 500 Compressed Air (or 200 Oxygen, faster) -> Blown Bitumen; Asphalt Binder + 300 Air -> 900 |

- **Upgrading:** `hydrotreating/heavy/deasphalted_oil` (Crude Hydrogen 200, Zeolite) -> Synthetic Crude 950 + H2S 50; the Column
  splits Synthetic Crude as before.
- **Blown Bitumen:** Mixer asphalt x6, Spout Tar Paper. **Asphaltene** (item): furnace fuel 1600, asphalt x5 (Mixer), 4 ->
  Petroleum Coke (compacting), Carbon Black 60% (crushing). Chat 6 (Asphalt Batch Plant) takes Asphalt Binder.
- Rows reuse `oilworks/units/OilUnitRows`; each lane reads its own pressure booster. No Supercompressed twins yet
  (`check_supercompressed.py`). Renderers: `oilworks/client/OilUnitsClient` (also the chat 3 Separator and Treater shafts).

Assets, recipes, lang, advancements: `python3 tools/fluids/gen_heavy.py`; fluid textures: `gen_fluid_textures.py`. No Ponder.

## Chat 5: tar (`fluids/tar/`)

Tar (Pitch Kiln, skimming, distilling) is now split: **Tar Still / Compressed / Parallel / Routed** (Cast Iron, 8 SU/RPM,
Superheated, `tar_stilling`): 1000 mB Tar to 450 Creosote + 150 Naphtha + 2 Naphthalene + 3 Coal Tar Pitch (200 ticks).

- **Naphthalene:** compacts to Mothballs (use: resets time since rest, so no Phantoms); Reactor with Plant Oil and Oxygen
  to 750 mB Plasticizer (PVC, foam).
- **Coal Tar Pitch:** fuel 1200, asphalt x5, Oakum (+ 2 String = 2), Tar Coating (+ 100 mB Naphtha = 2).
- **Oakum / Tar Coating** (`PipeCareItem`, `CorrosionData.seal/coat`): caulk a corroded pipe or tank / block C1
  corrosion until broken (C2 and superacids ignore the coating).
- **Tar Pit:** 2000 mB Tar trap (`TrapOwnerBlockEntity` filter; survival players are always held), 20 mB per second held.
- **Pressure Treating Cylinder / Compressed** (no power): every 100 ticks up to 16 (64) planks at 30 mB or logs at 100 mB
  Creosote (5 Treated Planks a log). Hand-coded, no recipe type.
- No Supercompressed twins (`check_supercompressed.py`). Assets, recipes, lang, advancements: `tools/fluids/gen_tar.py`.
  No Ponder.

## Chat 6: lube, wax and road (`fluids/lube/`)

Lube Cut and Asphalt Binder get a second use each; Toluene, Slack Wax and Asphaltene feed the line.

- **Dewaxing Unit / Compressed** (Cast Iron, 8 / 64 SU/RPM, no heat, `dewaxing`): 1000 mB Lube Cut + 100 mB Toluene to
  750 mB Motor Oil + 2 Slack Wax (200 ticks).
- **Motor Oil:** lubricant grade x1.75 (Trip Hammer x2.25), 1 mB / 50 ticks, between Gear Oil and Synthetic Lubricant;
  oilers give Spent Oil back, which distils as before.
- **Bunker Fuel:** Fuel Blending Tank, 750 Fuel Oil + 250 Asphalt Binder to 1000 mB. Burner fuel (100 mB = 1800 ticks) and
  Heat Exchanger (Heated, 15 mB / 60 ticks). Not an engine fuel.
- **Slack Wax** uses: Petroleum Jelly (heated Mixer with 250 mB Base Oil; Gear Grease, torches), 16 Crayons
  (`CrayonItem`, a `SignApplicator`, not a dye), Waxed Paper (Wax Press; 4 rockets, or Tar Paper in a Spout).
- **Asphalt Batch Plant / Compressed** (8 / 64 SU/RPM, shaft below, `asphalt_batching`, a Workshop machine): 4 Graded
  Aggregate (Mixer: gravel, sand, flint) + 250 mB Asphalt Binder to 8 Asphalt, with Blown Bitumen 10, or 3 aggregate +
  Asphaltene + 100 mB Binder to 8.
- **Detergent** (heated Mixer: Kerosene + Sulfuric Acid): washes wool, carpets and beds in the Pressure Cooker, makes
  Degreaser; Kerosene + Toluene also makes Thinner.
- No Supercompressed twins (`check_supercompressed.py`). Assets, recipes, lang, advancements: `tools/fluids/gen_lube.py`;
  fluid textures: `gen_fluid_textures.py`. No Ponder.


## Chat 7: rubber (`fluids/rubber/`)

Latex to Crumb Rubber to Compound to fabric, cord and tyres, and tyres back to crumb at a loss.

- **Latex:** Tree Tap, or heated Mixer 500 mB Butadiene + 250 mB Styrene to 1000 mB. 500 mB Latex + 50 mB Sulfuric Acid
  to 3 Crumb Rubber. 2 Crumb + sulfur vulcanize to 1 Rubber; 2 Compound compact (heated) to 2 Rubber.
- **Four Workshop machines** (Cast Iron, shaft below, 8 / 64 SU/RPM, Compressed twins, `TradeRecipe`, times at 16 RPM):
  Banbury Mixer (`banbury_mixing`: 4 Crumb, Carbon Black, sulfur, 250 mB Base Oil to 4 Compound), Calender
  (`calendering`: 2 Compound + Synthetic Fabric to 2 Rubberised Fabric; Compound + 4 string to 2 Tyre Cord), Tyre Press
  (`tyre_pressing`), Tyre Shredder (`tyre_shredding`: small/medium/large to 1/2/3 Crumb, 25/50/100% Carbon Black,
  50/100/150 mB Fuel Oil).
- **Tyres** (2 / 4 / 6 Compound): `TyreBlock`, an axis wheel, half fall damage; they do not spin on contraptions.
- **Dock Bumper** (`DockBumperBlock`: entities inside lose 70% horizontal speed, no fall damage). **Waders**: boots with
  `WATER_MOVEMENT_EFFICIENCY` 1, leather armor layer.
- No Supercompressed twins yet (polish chat). Assets, recipes, lang, advancements: `tools/fluids/gen_rubber.py`. No Ponder.

## Chat 8: plastics (`fluids/plastics/`)

Pellets and sheets to packaging, film and thermoformed goods, and back to pellets at a loss.

- **Four Workshop machines** (Cast Iron, shaft below, 8 / 64 SU/RPM, Compressed twins, one `PlasticBlock` /
  `PlasticBlockEntity` pair, `TradeRecipe` types): Blow Moulder (`blow_moulding`: pellets to 4 bottles, 2 PVC Resin to
  2 cans, 4 Plastic Sheet to a drum), Film Blower (`film_blowing`: pellets to 4 film), Thermoformer (`thermoforming`:
  Acrylic Sheet to domes and curved windows, Plastic Sheet to 4 trays), Plastics Recycler (`plastics_recycling`).
- **Goods:** Greenhouse Sheeting (in `c:glass_blocks`, so it roofs a Greenhouse Controller room), Plant Cloche, Can
  Rack, Pontoon, Wrapped Fodder Bale (compacts to Silage Bale), Foam Board (Polystyrene Pellets + Butane or Isobutane,
  heated Mixer; 4 boards to 2 Foam Insulation).
- **Recycling:** 8 bottles (2 pellets) give 1 Regrind, 4 Regrind give 1 Polyethylene Pellets, so it always loses.
- No Supercompressed twins yet (polish chat). Assets, recipes, lang, advancements: `tools/fluids/gen_plastics.py`.
  No Ponder.

## Chat 9: fuel and power (`fluids/power/`)

Filling, piping, selling and burning fuel. Assets: `tools/fluids/gen_power.py`.

- **Drum Filling Line** (`KineticDevice`, 4 SU/RPM): 8000 mB tank, any fluid; fills one Jerrycan, Steel Drum or bucket
  full per cycle (20 ticks at 32 RPM). A Steel Drum item is written through `Canisters.FLUID_CONTENT`.
- **Trunk Station + Trunk Pipe** (`links_table.py`): buried fluid link, 500 mB/t, 192 blocks, both ends loaded.
- **Filling Station** (`SmartDevice`, 8000 mB of Jerrycan fuels): the owner (placer) names a price by using an item on
  it; others pay that item count per started 1000 mB from their inventory into the till (4 slots).
- **Heavy Marine Diesel** (`fluids_table.py`): heated mixing of 750 mB Bunker Fuel + 250 mB Diesel; 56 burn per mB.
- **Engine Sump** (`SmartDevice`) beside a Combustion Engine: Motor Oil in, Spent Oil out (half), 1 mB a second (8x for a
  Compressed engine), fuel lasts a third longer.
- **Turbocharger** (the Pyro block) also boosts a Combustion Engine that has an oiled sump: 1.5x capacity, the engine
  burns fuel twice as fast (of the oiled rate) and uses twice the oil.

## Chat 10: refinery scale and control (`fluids/scale/`)

- **Petroleum Complex** (`multiblocks_table.py`, Steel, 5x6x5, shaft port and heat): Crude Oil to Gasoline, Kerosene,
  Diesel and Fuel Oil at once; Blended Crude gives 15% more. For it the Grand Controller got four output tanks
  (`fluidOutA`-`D`, `fillOutputs` gives each result its own tank) and `GrandMultiblockRecipe` takes 4 fluid results.
- **Spent Catalyst / Catalyst Regenerator** (`machines_table.py`): the Catalytic Cracker drops fines at 10%; 4 + Oxygen
  make 1 Zeolite Catalyst and Carbon Dioxide. Catalysts themselves are still never used up.
- **Sulfur Recovery Unit** (`machines_table.py`): 1000 mB H2S + 500 mB Oxygen to 500 mB Molten Sulfur and Water.
- **Crude Assay Lab** (`machines_table.py`): two unlike crudes to Blended Crude (`fluids_table.py`); the Column's
  `distilling/oil_expansion/blended_crude` is written by `tools/fluids/gen_scale.py`.
- **Floating-Roof Tank** (`towers_table.py`): `FloatingRoofRenderer` draws a yellow band at the fill height.
- **Control Room** (`ControlRoomBlockEntity`, `LineStatus`): item used on up to 16 machines, then placed within 64
  blocks. Reads Workshop, Chem, Column, Grand and `util/device` machines every 40 ticks; goggles, Display Link,
  comparator = machines needing attention. Basins, Create machines and Frame machines are not read.

## Chat 11: polish and audit

Ponder scenes for chats 5-10 are step scenes in `tools/tables/scenes_table.py`. A temporary game test (then removed)
confirmed: the Drum Filling Line fills a Jerrycan and a bucket, an Engine Sump returns Spent Oil from a running
Combustion Engine, the Control Room counts a starved line. Sable boot run passed. Not built: Supercompressed twins.
