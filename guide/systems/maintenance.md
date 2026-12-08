# Maintenance update (spec)

Stackable consumable buffs for machines, on top of Lubrication: six new **buff channels** (Cooling, Damping, Cutting Fluid, Fuel Economy, Overdrive, Byproduct Recovery), a **speed cap** of x4 that cap raisers lift to a hard x6, and the blocks and tools to apply buffs by hand, by attachment, network-wide, on contraptions and through logistics. Package `maintenance/` (holder `Maintenance`, client `maintenance/client/MaintenanceClient`, JEI `compat/jei/MaintenanceJEI` + `MachineBuffsCategory`, Ponder `maintenance/ponder/`). Branch `maintenance` (worktree `../cemr-maintenance`, from main 62def1d9). Built **in parallel with Fluid Expansion using pre-FE materials only**; FE grades are stage B12, after FE merges. Version: 1.0.41 or 1.0.42, whichever of this and FE merges second takes the higher one. Keep this file up to date while building; it becomes the system guide.

Status: **spec, not built.**

## Rules

- **No penalty** without buffs. Every buff is a pure bonus with a duration.
- **Speed, stress, wear, fuel and byproduct chance only.** No buff adds output to a recipe that makes metal; Byproduct Recovery only touches recipes with no metal output (reuse the Verdant Tuning Crystal's check). No infinite metal, no new metal source.
- **Stacking inside a channel** is Lubrication's rule (`Lubrications.apply`): a better grade replaces a worse one (the worse one's time is lost); the same grade adds time up to the channel's `MAX_TICKS` (or the single application's length if longer); a worse grade is refused while a better one lasts (the item or fluid is not used up).
- **Channels multiply** with each other, with RPM, the Compressed speed-ups, Machine Upgrades (Gearsets, Bearing Kits) and Tuning Crystals.
- **Speed cap.** The product of all *consumable* speed buffs on a machine (Lubrication, Cooling, Cutting Fluid's cutting bonus, Overdrive, Fully Serviced) is clamped to the machine's cap: **4.0 + raisers, hard ceiling 6.0**. Gearsets, Compressed tiers and RPM are outside the cap. Overdrive counts **under** the cap.
- **Cap raisers** (they add; the total cap never passes 6.0): Heat Sink touching the machine (Bronze +0.25, Cast Iron +0.5, Steel +1.0; only the best adjacent one counts), Cryo Coolant active (+0.5), Overclock Governor on the machine's kinetic network (+1.0), Prismatic Tuning Crystal fitted (+0.5, Workshop-base machines only).
- **Stress floor.** Damping x Bearing Kit never takes a machine below x0.5 of its registered stress. The Lubricator / Central Lubricator network cut is separate and unchanged.
- **Cost multiplier** (`Lubrications.costMultiplier`: Parallel / Routed / Compressed Parallel 3, other Compressed 2) applies to every attachment, can and Service Bay grant, for every fluid channel. Items applied by hand cost one item whatever the tier.
- **Hand-copied numbers.** Every number below goes into lang tooltips, JEI info pages and Ponder text by hand: change them together.
- **Pre-Bronze.** Frontier-tier grades (Ice Pack, Water cooling, Felt Pad, Soluble Oil, Fuel Stabilizer, Sorting Reagent, the Coolant Jacket and Cutting Fluid Nozzle) contain no Bronze, Cast Iron, Steel, Blazesteel or Thermal Mechanism. Compressed attachments are Bronze-graded and Thermal-gated.
- **Sable.** Any range check between a machine and a player or entity (Maintenance Tablet, Service Bay range) goes through `SableCompat`.

## Channels and grades

Durations in ticks (20 = 1 s). "Fluid" grades are applied by attachments, Oil Cans and the Service Bay at a cost of `ceil(grant / ticksPerMb) x costMultiplier` mB, like oil.

### Lubrication (exists, unchanged)

See `lubrication.md`. Its speed now goes through the cap. `Lubrications.speedFactor` / `hammerFactor` keep their signatures and delegate to `MachineBuffs`, so every existing call site and Create speed mixin picks up the new channels with no change.

### Cooling (speed; stacks with oil)

| Grade | Kind | Speed | Lasts | Made from |
|---|---|---|---|---|
| Ice Pack | item | x1.1 | 6,000 (5 min) | crafting: Leather + 4 Ice -> 2 (Frontier) |
| Water | fluid | x1.1 | 1 mB / 10 ticks | any water (Coolant Jacket only); returns nothing |
| Packed Ice Pack | item | x1.2 | 12,000 | crafting: Ice Pack + 4 Packed Ice -> 1 |
| Coolant (exists, Industry) | fluid | x1.3 | 1 mB / 20 ticks | Cryo Chiller / Mixer (existing recipes) |
| Blue Ice Pack | item | x1.3 | 24,000 | crafting: Packed Ice Pack + 4 Blue Ice -> 1 |
| Cryo Coolant (new fluid) | fluid | x1.5, **cap +0.5** | 1 mB / 30 ticks | `chilling/maintenance/cryo_coolant`: 1,000 Coolant + Polished Frost Quartz -> 1,000 (Compressed Cryo Chiller or Chiller) |

`MAX_TICKS` 36,000. Packs are applied by hand or Deployer (right-click the machine); a Blue Ice Pack and Coolant are the same speed (they stack time). Ice Packs return nothing; fluid cooling returns nothing until B12 (Spent Coolant).

### Damping (stress; generators get capacity)

| Grade | Machine stress | Generator capacity | Lasts | Made from |
|---|---|---|---|---|
| Felt Pad | x0.9 | x1.1 | 24,000 (20 min) | crafting: 4 any Wool + Tallow -> 4 (Frontier) |
| Cork Mount | x0.8 | x1.2 | 36,000 | crafting: 4 Bark + Iron Nails + Andesite Alloy -> 4 |
| Spring Mount | x0.7 | x1.3 | 48,000 | crafting: 2 Steel Springs + Leather + `#c:plates/cast_iron` -> 4 |

Items only (hand, Deployer, Maintenance Kit, Service Bay item slots). **Generators** = every `GeneratingKineticBlockEntity` (Water Wheels, Windmill Bearing, Steam Engine, Creative Motor excluded, this mod's generators). A stress or capacity change must update the network (`updateStressFor` / `notifyStressCapacityChange`) on apply AND on expiry: expiry goes through `BuffExpiry` (see Framework), never a per-tick check.

### Cutting Fluid (tool wear; cutting machines also faster)

| Grade | Wear | Cutting speed | Lasts | Made from |
|---|---|---|---|---|
| Soluble Oil (new fluid) | x0.75 | x1.15 | 1 mB / 20 ticks | `mixing/maintenance/soluble_oil`: 250 Plant Oil + 750 Water + Soap -> 1,000 (Frontier) |
| Sulfurized Cutting Oil (new fluid) | x0.5 | x1.15 | 1 mB / 40 ticks | `mixing/maintenance/sulfurized_cutting_oil` (heated): 1,000 Gear Oil + Sulfur -> 1,000 |
| Synthetic Cutting Fluid (new fluid) | x0.25 | x1.15 | 1 mB / 60 ticks | `mixing/maintenance/synthetic_cutting_fluid` (heated): 500 Synthetic Lubricant + 250 Glycerin + 250 Water -> 1,000 |

- **Wear** = the chance a tool-damage event is skipped is `1 - wear` (per event, server random). Hooks: Sifter mesh (`SifterBlockEntity`), Gear Hobber hob (`GearHobberBlockEntity`), Stamping Press dies (`StampingPressBlockEntity` and tiers), Trip Hammer heads (`HammerHeads`), Assembly Station tools (`AssemblyStationBlockEntity`), Die Caster / Sand Caster molds if they wear. One helper: `MachineBuffs.wearDamage(be, amount, random)` returns the damage to apply.
- **Cutting speed** x1.15 (under the cap) on cutting machines only: Mechanical Saw, Drill (`BlockBreakingKineticBlockEntity`, incl. Steel tiers), Brass Lathe, Gear Hobber, Stamping Press tiers, Extruder, Debarker. Tag the classes with a `CuttingMachine` marker interface (or a set in `MachineBuffs`).
- **Spent Oil:** cutting fluids return `SPENT_OIL_FRACTION` 0.5 as the existing Spent Oil (no new spent fluid); its burn / distil / filter loops already exist.

### Fuel Economy (heaters burn longer)

| Grade | Burn time | Lasts | Made from |
|---|---|---|---|
| Fuel Stabilizer | x1.25 | 12,000 | crafting: Tallow + 2 Charcoal -> 2 (Frontier) |
| Combustion Catalyst | x1.5 | 24,000 | mixing (heated): Sulfur + Paraffin Wax + Coke -> 2 |
| Blazing Additive | x2 | 48,000 | mixing (superheated): Blaze Powder + Ember Quartz + Combustion Catalyst -> 2 (fire resistant) |

- **Heaters:** Create Blaze Burner and the Extreme Blaze Burner (the `remainingBurnTime--` hook `BlazeBurnerEmberLiningMixin` already wraps: skip with a fractional accumulator), Coke Firebox, Hot Blast Stove, Vertical Boiler, Brazier, Cooking Range, Combustion Engine (fuel per tick), Pottery Kiln, Copper Kettle. Each of this mod's heaters gets a one-line `MachineBuffs.burnStep(this)` at its fuel decrement.
- Stacks with the Ember Lining / Ember Core (x2): the combined burn factor is capped at **x4**.
- **Delivery:** by hand, Deployer, Maintenance Kit, Service Bay, and **funnels / chutes / hoppers into a Blaze Burner or Coke Firebox** (the heater's item insertion accepts the additive and applies it instead of burning it).
- Fuel Economy only changes fuel use, never the heat level (the Blazesteel gate and Ultra heat are untouched).

### Overdrive (burst speed)

| Grade | Burst | Cooldown after | Made from |
|---|---|---|---|
| Overdrive Charge | x2 for 600 (30 s) | 2,400 (2 min) | crafting: Charged Redstone Lattice + 2 Copper Sheets + Redstone -> 4 |
| Supercharged Overdrive Charge | x2 for 1,200 (60 s) | 2,400 | crafting: Supercharged Redstone Lattice + 2 Brass Sheets + Overdrive Charge -> 4 |

- Under the cap. A machine in **cooldown** refuses a new charge; an active Cooling buff halves the cooldown (computed when the burst ends). Cooldown is stored as a channel entry (`OVERDRIVE_COOLDOWN`), shown on goggles.
- **Overdrive Coil** (block, Brass + Charged Redstone): 9-slot charge inventory (funnels, hoppers), `facing` like the Drip Oiler, fires on a redstone **rising edge**, giving one charge to each machine on its 6 faces that accepts it. Comparator = charges left.

### Byproduct Recovery (chanced outputs, non-metal recipes only)

| Grade | Chance multiplier | Lasts | Made from |
|---|---|---|---|
| Sorting Reagent | x1.1 | 12,000 | crafting: Bone Meal + Clay Ball + Kelp -> 4 (Frontier) |
| Refining Reagent | x1.25 | 24,000 | mixing: 250 Glycerin + Sulfur + Sorting Reagent -> 4 |
| Prismatic Reagent | x1.5 | 36,000 | crafting: Polished Prismatic Quartz + 4 Refining Reagent -> 4 |

- Multiplies the **chance** of each chanced output (results already at 100% are untouched; a roll never goes over 100%). Skipped entirely for any recipe that has a metal output (the Verdant crystal's rule, shared helper).
- With the Verdant Tuning Crystal the combined chance multiplier is capped at **x1.5**.
- Hooks: the Workshop base's output roll (one line next to the Verdant check) and, for Create, Millstone, Crushing Wheels, Saw and Mixer / Press basin recipes (Opus mixins at their `rollResults` call sites).

### Fully Serviced

A machine with **4 or more** channels active (Lubrication, Cooling, Damping, Cutting Fluid, Overdrive, Byproduct Recovery; cooldown does not count) gets **x1.1** speed (under the cap), a shimmer particle and the `maintenance/fully_serviced` advancement trigger (once per player when they apply the fourth buff).

## Coverage (what counts as a buffable block)

- **Machines** = `Lubrications.isMachine` (Create's processing machines and every `LubricatedMachine`) for every channel.
- **New, all speed channels + Damping:** Encased Fans (shorter processing time: `FanProcessing.decrementProcessingTime` and the belt `TransportedItemStack.processingTime` path; Fan Extensions and Nozzles use their source fan's buffs), Mechanical Arms (movement / phase speed in `ArmBlockEntity.tick`), Mechanical Pumps and all tier pumps incl. Smart Pumps (pressure / flow scale with the speed factor).
- **Heaters** = Fuel Economy only. **Generators** = Damping only (capacity).
- `MachineBuffs.accepts(be, channel)` is the one place that decides; proxies (`LubricationProxy`) are followed as for oil.

## Cap raisers

| Raiser | Cap | Notes | Recipe |
|---|---|---|---|
| Bronze Heat Sink | +0.25 | block; touching the machine (any face); the best adjacent sink counts | 4 Bronze Sheets + 4 Copper Sheets + Bronze Gear (Thermal gate: + Thermal Mechanism) |
| Cast Iron Heat Sink | +0.5 | same | 4 `#c:plates/cast_iron` + 4 Copper Sheets + Bronze Heat Sink |
| Steel Heat Sink | +1.0 | same | 4 Steel Sheets + 4 Copper Sheets + Cast Iron Heat Sink |
| Cryo Coolant | +0.5 | while the Cooling grade is Cryo Coolant | (fluid above) |
| Overclock Governor | +1.0 | Kinetic tier, on a shaft; every machine on its kinetic network within 32 blocks; 32 SU/RPM; one per network counts | Kinetic Mechanism + Steel Casing + 2 Steel Sheets + Precision Mechanism + Charged Redstone Lattice |
| Prismatic Tuning Crystal | +0.5 | Workshop-base machines (fitted) | existing |

The machine's cap is cached and recomputed on its lazy tick and on neighbour changes (Heat Sinks), never per tick. Heat Sinks: fin-stack texture per metal (`tools/maintenance/gen_heat_sinks.py`), `cutout` render type, connected look not required.

## Delivery blocks and tools

- **Coolant Jacket** (`facing` attachment like the Drip Oiler; Copper): 1,000 mB tank (Water, Coolant, Cryo Coolant), grants 240 ticks of Cooling when the machine's Cooling ends within 100 ticks, every 20 ticks (staggered). Comparator = level, Display Source. Recipe: 4 Copper Sheets + Fluid Pipe + Ice -> 2 (pre-Bronze). **Compressed Coolant Jacket**: full block, 8,000 mB, all 6 faces; Jacket + 3 Bronze Sheet Blocks + Thermal Mechanism + 2 Bronze Gears.
- **Cutting Fluid Nozzle** (attachment; Copper / Iron): 1,000 mB cutting fluid, 2,000 mB Spent Oil out, same grant rules. **Compressed Cutting Fluid Nozzle**: 8,000 / 16,000, 6 faces, Bronze + Thermal Mechanism.
- **Oil Cans** also carry Coolant, Cryo Coolant and the cutting fluids (one fluid at a time; the can applies the channel its fluid belongs to).
- **Maintenance Kit** (handheld, stack 1): 9 slots (vanilla 9x1 chest menu on sneak + use in air). Right-click a machine: applies every buff item in it that the machine accepts (one item per channel, best grade first). Recipe: Andesite Casing + 2 Leather + Iron Sheet + Andesite Mechanism.
- **Service Bay** (Steel, Kinetic tier; on a shaft, `axis`): three 8,000 mB tanks (lubricant, coolant, cutting fluid), a 16,000 mB Spent Oil tank, 9 item slots (packs, pads / mounts, additives, reagents; not Overdrive Charges). Every 40 ticks it services up to 64 buffable blocks of its kinetic network within 16 blocks, each channel by the attachments' grant rules. 8 SU/RPM. Display Source. Recipe: Central Lubricator + Kinetic Mechanism + 2 Steel Sheet Blocks + Fluid Tank. **Compressed Service Bay**: 128 machines, 32 blocks, 32,000 mB tanks, 27 slots; Service Bay + Compressed-grade Steel inputs (Thermal-gated).
- **Mounted Service Bay** (contraptions and trains): `MovementBehaviour` like the mounted Drip Oiler; gives the contraption Lubrication, Cooling and Cutting Fluid for its actors (Drills, Saws, Deployers, Harvesters, Ploughs where they have a speed), one machine's cost per grant, tanks carried in the block entity data so levels survive disassembly.
- **Service Gauge** (attachment on a machine face): filter slot picks a channel (a buff item or a fluid container); comparator 0-15 = that channel's time left (15 = at its `MAX_TICKS`); emits redstone below a threshold (scroll value, default 25%). **Stock Link demand**: with a Stock Link next to it, it requests N (scroll value) of the filter item to its address when below the threshold, at most once per 200 ticks, reusing the Smart Pump's Stock Link demand code (`smart_pump/`).
- **Maintenance Tablet** (handheld): right-click a machine or shaft; the server collects up to 64 buffable blocks on that kinetic network within 32 blocks and sends a list (block, position, channel icons, time left). Client screen; any channel under 60 s is flagged and outlined in the world with Create's `Outliner` for 10 s. Recipe: Brass Sheet + Precision Mechanism + Glass Pane + Redstone.
- **Coolant Tuning Crystal**: was "lubricant lasts 2x"; becomes **every fluid buff lasts 2x** (Lubrication, Cooling, Cutting Fluid). Update its tooltip, JEI page and the Quartz guide.

## Framework (B0, Opus)

- **State.** Lubrication stays where it is (`KineticBlockEntityLubricationMixin`, NBT `CemrLubricant` / `CemrLubricatedUntil`), so old saves need no migration. The new channels live in a nullable `BuffState` on **`SmartBlockEntity`** (mixin `SmartBlockEntityBuffMixin`, interface `Buffed`): a small array indexed by `BuffChannel` of (grade id, until), allocated on first apply. NBT compound `CemrBuffs`, also in client packets (`sendData()` on apply; expiry needs no packet: the client compares game time). A null field costs nothing for unbuffed block entities.
- **API** `MachineBuffs`: `accepts`, `canApply`, `apply` (Lubrication's stacking rules, Coolant crystal 2x for fluid channels), `active`, `remaining`, `speedFactor(be)` (product of consumable speed buffs, clamped to `cap(be)`), `hammerFactor(be)`, `stressFactor`, `capacityFactor`, `wearDamage`, `burnStep`, `chanceFactor`, `cap(be)` (cached), `addGoggleLines`, `clientTick` (particles). `BuffChannel` enum + `BuffGrade` records (id, channel, value, ticks per mB or duration, item / fluid), all grades in one table class so JEI, lang and Ponder read the same numbers.
- **Generic `BuffItem`** (right-click a buffable block, Deployer use, refuses with an action-bar message) and a HIGH-priority `RightClickBlock` listener, as Machine Upgrades and grease do. Grease stays `GreaseItem`.
- **Stress / capacity**: mixins on `KineticBlockEntity.calculateStressApplied` and `GeneratingKineticBlockEntity.calculateAddedStressCapacity` (verify with `javap`), plus `BuffExpiry`: a per-`ServerLevel` priority queue (time, pos) for stress and capacity buffs only, polled once per level tick; on expiry it re-pushes the stress / capacity. Machines re-queue themselves on load (`initialize`).
- **Mixins** (verify every descriptor against 6.0.11 with `javap -c -p`; run with `-Pwith_sable=true` too): fan processing time (`FanProcessing.decrementProcessingTime`, the belt path in `applyProcessing(TransportedItemStack, ...)`), arm speed (`ArmBlockEntity.tick`), pump pressure (`PumpBlockEntity` pressure / `onSpeedChanged`), Blaze Burner fuel (extend `BlazeBurnerEmberLiningMixin`'s hook with `MachineBuffs.burnStep`), Create `rollResults` call sites for Byproduct Recovery, Blaze Burner / Coke Firebox item insertion for additives.
- **Goggles:** one line per active channel (`createevenmorerecipes.maintenance.goggles.<channel>`: grade, factor, time left), plus the cap line when buffs are clamped ("Speed capped at x4.5").
- **Visuals** (client tick, throttled, null check when no buffs): Cooling `SNOWFLAKE` mist, Overdrive `ELECTRIC_SPARK`, Fully Serviced `END_ROD` shimmer, Fuel Economy small `SMOKE` puffs on heaters, Damping none.

## Integration

- **JEI:** `MachineBuffsCategory` (`createevenmorerecipes.recipe.machine_buffs`) replaces `LubricantsCategory`: one entry per grade of every channel (Lubrication's included), catalysts = the attachments, cans, Kit, Service Bay, Overdrive Coil. Info pages `createevenmorerecipes.info.maintenance.*` on every item, block and new fluid, and one on the speed cap (raisers listed) on the Heat Sinks and Governor.
- **Advancements** `advancement/maintenance/`: `root` (any buff item), `cooled`, `damped`, `cutting_fluid`, `fuel_economy`, `overdrive`, `byproduct`, `heat_sink`, `fully_serviced` (goal), `service_bay` (goal), `overclocked` (challenge: a machine at the x6 ceiling).
- **Ponder** (`maintenance/ponder/`, tag `createevenmorerecipes:maintenance`, icon Service Bay; hooked with one line each in `KineticPonderScenes.register` / `KineticPonderTags.register`): `coolant_jacket`, `damping` (stress shown on goggles before / after, a generator's capacity), `cutting_fluid` (Nozzle on a Gear Hobber, wear), `fuel_economy` (funnel feeding additive into a Blaze Burner), `overdrive_coil`, `speed_cap` (Heat Sinks + Governor), `service_bay` (+ mounted on a Drill contraption), `service_gauge` (Stock Link refill) and `maintenance_tools` (Kit + Tablet). Structures `tools/ponder/maintenance.py` via `tools/gen_ponder_structures.py`, lang via `tools/gen_ponder_lang.py`. Buff state is written by hand in a scene kit (Ponder has no server logic), as `LubricationSceneKit` does.
- **Assets:** one generator per stage under `tools/maintenance/` (`gen_cooling.py`, `gen_damping.py`, `gen_cutting.py`, `gen_fuel.py`, `gen_overdrive.py`, `gen_reagents.py`, `gen_heat_sinks.py`, `gen_service.py`): textures, models, blockstates, item models, loot tables; a rerun leaves `git status` clean. Add each to CLAUDE.md's generated-files list. Fluids are bucketless slurries tinted by `MaintenanceClient` like Lubrication's (Cryo Coolant `9FF4FF`, Soluble Oil `E8E0C0`, Sulfurized Cutting Oil `B08A30`, Synthetic Cutting Fluid `7FD4C8`).
- **CLAUDE.md:** add the Maintenance row to the systems table and the overview paragraph when B0 merges.

## Stages and agents

Dependency graph: **B0 first** (everything needs the API and `BuffItem`). Then **wave 1, all in parallel**, each in its own worktree `../cemr-mt-<stage>` from `maintenance`, registering in its own sub-holder with one-line hooks in `Maintenance`, one contiguous lang block, its own asset generator. Then **wave 2**. B12 waits for Fluid Expansion to merge into main.

| Stage | Content | Agent |
|---|---|---|
| B0 | Framework, state, API, `BuffItem`, `BuffExpiry`, all mixins (stress, capacity, fan, arm, pump, burner, byproduct, insertion), goggles, particles, cap computation incl. raiser interface `CapRaiser`, `Lubrications` delegation, `Maintenance` holder skeleton | Opus |
| B1 | Cooling: 3 packs, Cryo Coolant fluid + chilling recipe, Coolant Jacket + Compressed, Oil Can fluids | Sonnet (Java) + Haiku (assets, recipes, lang) |
| B2 | Damping: 3 items via `BuffItem`, recipes, lang | Haiku |
| B3 | Cutting Fluid: 3 fluids, recipes, wear hooks in the 6 machines, `CuttingMachine` marker, Nozzle + Compressed, Spent Oil return | Sonnet + Haiku |
| B4 | Fuel Economy: 3 items, `burnStep` lines in this mod's heaters, recipes | Sonnet |
| B5 | Overdrive: 2 charges, cooldown, Overdrive Coil | Sonnet + Haiku |
| B6 | Byproduct Recovery: 3 reagents via `BuffItem`, Workshop-base line, recipes | Haiku |
| B7 | Heat Sinks x3, Overclock Governor, Prismatic +0.5 | Sonnet + Haiku |
| B8a | Maintenance Kit, Maintenance Tablet (screen, outliner) | Sonnet |
| B8b | Service Bay + Compressed + mounted, Service Gauge (Stock Link demand) | Sonnet |
| B9 | JEI `MachineBuffsCategory` + info pages (wave 2) | Sonnet |
| B10 | Ponder scenes, structures, lang (wave 2) | Sonnet |
| B11 | Advancements, Coolant crystal text, guide + CLAUDE.md, lang review (wave 2) | Haiku |
| B12 | **After FE merges:** Chilled Brine cooling x1.4 (returns Brine), Liquid Nitrogen x1.5 + cap +0.5, lasts 1 mB / 60 (returns Nitrogen gas 1:4), Coolant returns Spent Coolant 1:1, Rubber Isolator damping x0.6 / x1.4 (Rubber + Steel Spring), Zeolite Reagent (x1.35, Zeolite Catalyst), Cutting Fluid wear on FE catalysts and Oxy-Hydrogen burner nozzles, Oxygen-enriched Fuel Economy for the Blast Furnace / Bessemer if FE has not already done it | Sonnet + Haiku |

Every stage: `python3 tools/check_assets.py`, `./gradlew compileJava`, a client launch with the log grep from CLAUDE.md before merging into `maintenance`. Game-test (temporary) the framework: stacking rules per channel, cap clamping with and without raisers, stress update on apply and on expiry, Fully Serviced count, a Coolant Jacket and a Cutting Fluid Nozzle granting, fuel skip on a Blaze Burner.
