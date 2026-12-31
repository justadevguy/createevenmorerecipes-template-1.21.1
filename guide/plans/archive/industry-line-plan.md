---
name: industry-line-plan
description: "Industry update (mid Steel + late Blazesteel machines): built in 7 stages and merged into main (1c2d04c, v1.0.24, 2026-12-05); docs in guide/systems/industry.md; never checked visually in game"
metadata:
  node_type: memory
  type: project
  originSessionId: 3513cae3-f131-4b72-94a0-4d7ce8fdf670
  modified: 2026-12-05T14:19:26.666Z
---

Planned 2026-12-04. An "Industry" line of interlocking machines gated by EXISTING mechanisms (Thermal/Kinetic/Logistics for Steel, Parallel/Kinetic/Network for late) plus Steel/Blazesteel. Avoids anything on the Kinetic tier ([[kinetic-tier-plan]]).

User decisions:
- Early-mid Bronze group (Coke Oven, Bellows, Rolling Mill, Fermenter, Power Hammer) is being built in ANOTHER parallel Claude chat. Don't plan or build it here; the mid line consumes its outputs (Coke, Creosote, Rods/Wire, Mash, Forged Steel Sheet), so item ids must match that work.
- This plan: Mid (Steel Crucible, Distillation Column, Heat Exchanger, Cryo Chiller, Bulk Freezing fan type, Salvager), Late (Hardened Steel, Mechanism Fabricator), Extras (c:-tagged parts, Asphalt blocks (Treated Wood is the workshop's), Display Sources, "Industry" advancement tree, JEI, Ponder).
- No new mechanism; reuse existing ones.
- Compressed variants for processing machines only (Blazesteel Sheet Blocks); utility blocks single-tier.
- Distillation Column is a stackable tower (2-4 segments, each level adds an output fluid).

- Additions chosen: Flare Stack (burns surplus flammable fluids so the Column never stalls), Distilled Water = 2x water for tiered boilers, Coolant raises Combustion Engine output, Enchantment Extractor (pairs with Salvager), Pressure Forge (Ultra: Hardened Steel Gears, Blazesteel Rods for the Fabricator).
- Dependency: WAIT until the parallel chat's Bronze-group work is merged into main, then read its real item ids (Coke, Creosote, rods, wire, Mash, Forged Steel Sheet) before building. Nothing built yet.
- Compressed set = Steel Crucible, Salvager. (Lathe DROPPED 2026-12-05 by the user: the workshop Trip Hammer already makes rods/gears.)
- 2026-12-05: kinetic-tier merged into main (78c4960). The Bronze work is branch `workshop` (worktree ../cemr-workshop), not merged yet. Its real ids: coke, coke_block, creosote, plant_oil, biogas, iron/bronze/steel_rod, iron/bronze/steel_gear (made by `hammering` on the Trip Hammer), treated_planks etc., bellows, BurnerFluidFuel (liquid Blaze Burner fuel). No Fermenter/Mash, no Power Hammer, no Forged Steel, no wire/coil. So drop this plan's Treated Wood; Distillation should take Creosote/Plant Oil/Biogas instead of Mash; Lathe overlapped the Trip Hammer's gears/rods, so the user dropped it.
- 2026-12-05: workshop merged into main (8187990). Building started on branch `industry`, worktree ../cemr-industry. Stage 0 (hardened_steel_sheet/gear, blazesteel_rod, fluids coolant/distilled_water/tar/naphtha/ethanol, advancement/industry/root) delegated to a Sonnet subagent; done (d3d4760), then per-stage hook comments in Industry/IndustryClient (0d1fc7d). Stages 1-3 running in parallel in worktrees ../cemr-industry-s1..s3 (branches industry-s1..s3, merge back into `industry`): s1 Sonnet = Steel Crucible(+Compressed, recipe type crucible_smelting), Heat Exchanger (lava→Heated, Molten Blaze→Superheated, HEAT_LEVEL blockstate like Lava Heater), Flare Stack; s2 Opus = Distillation Column (base + 1-3 segments, type distilling), Naphtha/Ethanol fuels, Coolant engine x1.5, Distilled Water = 2x boiler water; s3 Sonnet = Cryo Chiller (type chilling), red_hot_steel_sheet (Bulk Fluxing) → hardened_steel_sheet, Bulk Freezing fan (priority 530), Asphalt. 2026-12-05: s1 + s3 merged into `industry` (559b305; Bulk Freezing priority moved to 540, Drying has 530); all 26 stage 1/3 recipes parse (temp game test). s2 merged too (3b0cfb3; boiler mixin BoilerFluidHandlerMixin; kinetic/combustion now depends on industry via CombustionFluidFuel/IndustryFuels); CLAUDE.md still lacks stage 2 notes (do in stage 6 docs). s4 merged (5e23ba1). Then salvfix (Compressed Salvager 9 input slots, b150073) and s5 (Pressure Forge Ultra-only, Mechanism Fabricator ~half sequenced-assembly cost, keeps base mechanism; 7bc7b1c) merged. s6 (Display Sources, Ponder scenes in tag createevenmorerecipes:industry via the Kinetic plugin, JEI IndustryInfo, CLAUDE.md docs) merged (053f93d): ALL 7 stages built on `industry`. After s6: ASK the user before merging `industry` into main (and version bump); nothing checked visually in game yet. Remaining: stage 4 Salvager(+Compressed)+Enchantment Extractor, stage 5 Pressure Forge + Fabricator, stage 6 Display Sources/JEI/Ponder/docs.

**Why:** user wants machines that help each other and other systems (Combustion Engine fuels, Lubricator Gear Oil, casting molds, Slag, Autoclave heat, vanilla furnaces).
**How to apply:** build after the Kinetic tier (Gear Oil, Combustion Engine) and the parallel Bronze-group work are merged, or coordinate ids with them. Related: [[thermal-mechanism-plan]], [[compressed-materials-plan]].

2026-12-05: merged into main as 1c2d04c, version bumped to 1.0.24 (8e8b866); worktree and branch deleted. Docs live in guide/systems/industry.md (main split CLAUDE.md into core + guide/systems/). Never checked visually in game (no display available to agents): Ponder scenes (hardened_steel fan direction may need its sign flipped), Display Sources, models, JEI pages.
