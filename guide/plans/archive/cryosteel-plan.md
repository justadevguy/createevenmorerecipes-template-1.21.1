---
name: cryosteel-plan
description: "Cryosteel plan, 2026-12-20: new metal past Blazesteel (grade 9, absolute cold, gated by a Cryo Forge Grand Multiblock), 22 features in 5 sequential chats; ALL 5 chats DONE 2026-12-20 (chat 5 = upgrades, decor + Frost Glass, 5 Ponder scenes, merged as v1.0.121); stretch items 21-22 and feature 9 not built"
metadata:
  node_type: memory
  type: project
  chat_topic: Cryosteel
  originSessionId: f404f1ce-16c0-4f78-afb2-07e00f5b0ec4
  modified: 2026-12-20T17:19:59.887Z
---

Planned 2026-12-20 (`/plan-update Metal past blazesteel`, planned on Sonnet). Precedent: Industry IV (Carbon Steel, `archive/industry-4-plan.md`, `guide/systems/industry4.md`). Related: [[fluid-expansion-4-plan]], [[finished-updates]]. Guide to create: `guide/systems/cryosteel.md` (add to `guide/README.md` in chat 1). Package `cryosteel/` (holder `Cryosteel`), generators `tools/cryosteel/`, advancement root `cryosteel/root`.

## User decisions
- Metal = **Cryosteel** (absolute cold), the cold mirror of Blazesteel (grade 9; Blazesteel is 8).
- Gate = a **Grand Multiblock forge** (Cryo Forge): the only thing that may consume a Cryosteel Blend. No fan step.
- Rollout = **everywhere**, in chats: every tier ladder gets a Cryosteel tier.
- Chat split, models and the stretch items are my suggestions.

## Concept
Blazesteel Ingots (`gated/ingots/blazesteel`) + Cryo Core + Frost Quartz etc. -> Cryosteel Blend; the Cryo Forge turns 4 Blazesteel-derived Blend inputs into 4 Cryosteel Ingots (1:1, no metal gained). New `ColdLevel.ABSOLUTE` (appended) from a Cold Plate fed Liquid Helium (boils off helium gas 1:4). Cryo Core = sequenced assembly on a Blazesteel Sheet (mirror of the Ignition Core line: Blue Ice -> Rime Dust -> ... -> Cryo Core). New Cryo Mechanism = the gate item. Uses only existing gases (helium, liquid_helium, liquid_nitrogen): no new gas ids, so no clash with Fluid Expansion IV. Verified 2026-12-20: no `cryosteel`, `cryo_forge`, `cryo_core`, `rime_dust`, `cryo_mechanism`, `superconductor`, `freeze_dryer`, `cryo_treater` id exists.

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1 DONE 2026-12-20, merged as v1.0.111.** Foundation + gate (Opus high; new progression gate and global rules): (1) Cryosteel metal + full part set (`UtilityMetal.CRYOSTEEL`, `c:` and `gated/<form>/cryosteel` tags, Molten Cryosteel; colour pale ice-blue ~0xFFA8DCF0); (2) Absolute cold (`ColdLevel.ABSOLUTE`, Cold Plate with Liquid Helium); (3) Cryo Core line + Cryosteel Blend; (4) Cryo Mechanism; (5) Cryo Forge Grand Multiblock (Blend -> ingots, casting recipes, structure, wall, JEI).
2. **Chat 2 DONE 2026-12-20 (Sonnet high), built features 6, 7, 8; feature 9 SKIPPED (see below):** (6) Cryosteel fluid tier + Compressed (grade 9, 90x tank) + canister; (7) Grand/Hatch tier (batch 20, tank 20, speed 10, hatch upgrade 10x, casing, advancement); (8) Frame tier (Industry III frame machines); (9) Compressed/Supercompressed Blazesteel-line ladder to Cryosteel Sheet Blocks (VERIFY it fits).
3. **Chat 3 DONE 2026-12-20, merged as v1.0.116 (Sonnet high), features 10-13 all built:** (10) Overhead Rail tier; (11) Transport tier; (12) Trap tier; (13) Bits & Bobs 9th metal (22 forms, `part_costs.py`).
4. **Chat 4 DONE 2026-12-20, merged as v1.0.118 (Sonnet high), features 14-17 all built:** (14) Cryogenic Treater (Cryo-Treated parts); (15) Superconductor Winder (Superconducting Coil); (16) Freeze Dryer (vacuum + cold); (17) Cryo Shatter Mill (non-metal items only). Industry IV shared block/BE, Compressed twins free.
5. **Chat 5 DONE 2026-12-20, merged as v1.0.121 (Sonnet medium), features 18-20 built, stretch 21-22 NOT built (see below);** original scope (Sonnet medium; haiku for decor JSON, sonnet for Ponder):** (18) Machine Upgrades (Cryosteel Bearing Kit, Superconducting upgrade); (19) decor set (`MetalDecorSet`, Frost Glass); (20) JEI info pages, advancement tree, 8 Ponder scenes, guide, `progression.md`. STRETCH (21) Cryo Lance hardware tool; STRETCH (22) TaCZ Cryosteel barrel and cryo ammo.

## Chat 1 as built (facts the guide `cryosteel.md` does not repeat)
- VERIFY results: `ColdLevel` was 4 values, appended ABSOLUTE; Liquid Helium was already a CRYOGENIC Cold Plate fluid and now gives ABSOLUTE. A Grand controller CAN read cold: `readCold()` on lazy tick from the controller's 6 sides + every Heat Input Hatch (hatch forwards `ColdDemander`). Chemical Mechanism = sequenced assembly on a Thermal Mechanism, no Fabricator recipe; the Cryo Mechanism copies that.
- Deviations: Frost Quartz already existed (quartz type), so the line uses it (Supercooled Frost Quartz, new). The Cryo Chiller holds 1 item per recipe, so Rime Dust goes into the Cryo Core and the Blend. Forge recipes use Liquid Nitrogen as the quench (the plates give the Absolute cold). `check_progression.py` ALLOYS NOT extended (it is the ore-line family list); instead a `cryosteel` rank family + bypass check 1b.
- For chat 2: the Cryo Forge is GrandTier.BLAZESTEEL (no CRYOSTEEL GrandTier yet); `cryo_mechanism` is the gate item; `gated/<form>/cryosteel` tags exist for every part form.

## Chat 2 as built (facts the guide `cryosteel.md` does not repeat)
- Feature 9 not built: `CompressionTier.SUPER` is the top of the compression ladder (75 uses in 35 Java files), so a Cryosteel line would be a new compression tier, not a ladder entry. Ask the user if wanted.
- Grand tier built with no structure and no `cryosteel_casing` wall (the Cryo Forge stays Blazesteel; a Cryosteel Sheet Block controller would be circular). Chat 4's Cryo Works could add a Grand structure on `GrandTier.CRYOSTEEL`.
- Fluid set copies the Blazesteel tier (generator `tools/cryosteel/gen_cryosteel_fluids.py`); every recipe uses the Cryo Mechanism. Frame tier: cap 16 / weight 16 / special 5 / 256 runs, on top of the Carbon Steel segments. Cryosteel `Material` has Ultra heat like Blazesteel, corrosion 2. Run `gen_ponder_lang.py` last or `check_all` reports gen-drift.

## Chat 3 as built (facts the guide `cryosteel.md` does not repeat)
- Rail: speed 5 / 40 trolleys; Drive Wheel still caps at 4, so only boosters pass 4; `Trolleys.effectiveCap` has `BASE_HARD_SPEED` 4 (Blazesteel and below unchanged) and `HARD_SPEED` 7.5 on all-Cryosteel routes. Transport: 12x chute, 1-tick funnel/tunnel, 3x belt, 8x8x24 vault with 36 slots, depot 48. Trap tier freezes (no fire). Bits & Bobs: ninth metal = one `forms.METALS` row + `BitsBobs.METAL_IDS` (`part_costs.py` needed no edit; REFERENCE is filled from forms).
- Gotchas: `tag_add.py` in zsh needs the ids as separate words (an unquoted `$VAR` is one argument); `gen_extensions.py` re-sorts `mineable/pickaxe.json`; run `gen_ponder_lang.py` after adding Ponder item lists.

## Chat 4 as built (facts the guide `cryosteel.md` does not repeat)
- Machines are four `Industry4Kind` rows plus `Industry4Kind.cold` (new field/ctor); everything else came from the existing generator `gen_industry4.py` (group `CRYO`, `chat8_recipes()`, `cryo_parts()`, `info7()`, `cadv`). Shatter Mill avoids the ore-line grit items on purpose; Dryer avoids `foam_insulation` (a placed block). Free for chat 5: Cryo-Treated Bearing Race / Saw Blade / Spring, Superconducting Coil. No Ponder yet (chat 5 audit). Worked on `main` directly (no worktree).

## Chat 5 as built (facts the guide `cryosteel.md` does not repeat)
- Built: 4 upgrades (Cryosteel Bearing Kit x0.42, Cryosteel Gearset 3.25/1.05, Superconducting Gearset 3.75/0.90, Cryo Spring Loader push 128), CryosteelDecor (MetalDecorSet) + Frost Glass/pane, JEI pages, advancements `cryosteel/decor` + `upgrades`, 5 Ponder scenes in `industry4/ponder/scenes/CryosteelScenes` (plan said 8: fewer, since rail/transport/trap/Bits & Bobs already join old scenes), guide, progression Stage 9.
- Not built, left for the user to ask for: Cryo Lance tool, TaCZ Cryosteel barrel/cryo ammo, Supercompressed Cryosteel ladder (feature 9), a Grand structure on `GrandTier.CRYOSTEEL`, Cryo-Treated Saw Blade use. Nothing visual was seen in a client.
- Gotcha: `advancement/` lives under `data/createevenmorerecipes/` (CEMR), not `data/`; `check_all` did not catch a generator writing to the wrong dir.

## Extras to fold in per chat
JEI info page, advancement, Display Source or goggles line on every new machine, lang, guide section, `check_all.py` per chat, Ponder where cheap (final audit in chat 5), `check_boot.py --sable` after Java changes.

## Rules that bite
- New `gate-cryosteel` check in `tools/check_gates.py`: a Blend consumed only by Cryo Forge recipes; never smelting, blasting, melting, freezing or chilling. `check_gated_tags.py` METALS and `check_progression.py` ALLOYS learn `cryosteel`; update CLAUDE.md + `guide/rules.md` gates text in chat 1.
- No infinite metal: Cryosteel never enters the ore line or sifting; check the Salvager does not break Cryosteel parts down; nothing turns a Cryosteel item back into Blazesteel.
- Thermal gate on Bronze/Steel-graded blocks; every Cryosteel recipe holds a Cryo Mechanism, a Cryo Core or a gated Cryosteel/Blazesteel input.
- Enums (`FluidTier`, `GrandTier`, `HatchTier`, `FrameTier`, `RailTier`, `TransportTier`, `TrapTier`, `ColdLevel`): append at the end so ordinals don't move.
- Cache cold/heat on lazy tick and neighbour change, no area scans; Sable distance checks via `SableCompat`; lang-writing generators append after the ponder block (run `gen_ponder_lang.py` last).

## VERIFY before building
- Chat 1: `ColdLevel` ordinals/codecs/Cold Plate blockstate (`fluids/cold/`), whether a Grand Multiblock controller can read `ColdLevel.around` from plates in its shell (`guide/systems/grand-multiblocks.md`), how the Chemical Mechanism is made (Mechanism Fabricator, `industry/fabricator/`).
- Chat 2: whether `BoilerDataMixin` needs a change for a Cryosteel steam engine; the Supercompressed ladder (`compressed.md`) for feature 9.
- Chat 3: Blazesteel numbers in `TransportTier` / `TrapTier` / `RailTier` to extrapolate from; Bits & Bobs generator size.
- Always: `python3 tools/reg_find.py <id>` before registering any id.

## Fluid Expansion IV overlap
Both plans touch `gen_multiblocks.py`, lang, `check_progression.py` and the version number: run sequentially, never in parallel. FE4 chat 1 plans a Cryogenic Air Separation Plant, but `recipe/grand_multiblock/air_separation_plant/` already exists: check before running FE4 chat 1.

## Why
Next logical tier above Blazesteel, a cold counterpart to the heat gate; the cold system (ColdLevel, Cold Plate, Cryo Chiller, Liquid Nitrogen/Helium) already exists, so no new dependency. User wants 15+ features and every ladder covered.
