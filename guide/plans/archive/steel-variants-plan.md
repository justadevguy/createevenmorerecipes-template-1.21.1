---
name: steel-variants-plan
description: "Steel Variants plan, 2026-12-21: 60 features, 10 chats of 6; new cast iron / steel side-grade alloys with machines, decor, logistics; chats 1-7 DONE (v1.0.260), next chat 8 Sonnet low"
metadata:
  node_type: memory
  type: project
  chat_topic: SteelVariants
  originSessionId: 228869ff-33af-44dc-95a8-271f04fc390f
  modified: 2026-12-22T02:42:48.875Z
---

Planned 2026-12-21 (`/plan-update expansion on cast-iron and steel variants, like stainless steel (machines, decoration, logistics)`). Approved as presented ("save it").

## User decisions (2026-12-21)
- Mostly new alloys (Stainless exists and is included); side-grades with own perks, no new step in the tier ladder; about 60 features, 10 chats; built in parallel with [[pyro-plan]].

## Alloys (Alloy Hearth, never more ingots out than in; all Thermal gated; gated/ tags + check_gated_tags)
- Stainless Steel (exists: 2 Steel + Cu + Zn -> 4): clean, acid-proof, food-grade.
- Electrical Steel (3 Steel + 1 Ferrosilicon -> 4): magnetic.
- Weathering Steel (3 Steel + 1 Copper -> 4): patina, outdoor blocks that never wear.
- Armour Steel (3 Steel + 1 Nickel -> 4): shock and blast.
- White Iron (3 Cast Iron + 1 Nickel -> 4): abrasion, grinding and crushing.
- Silal (3 Cast Iron + 1 Ferrosilicon -> 4): holds heat.
- Ductile Iron stays, used in some recipes. No manganese / chromium in the mod.

## Features and chats (sequential, each merged via /finish before the next)
1. **DONE 2026-12-21, merged as v1.0.225** (Nickel VERIFY false: Nichrome used; casings are made from each alloy's annealed signature part, Stainless included; see guide `steel-variants.md`). **Alloys + framework (Sonnet medium):** (1) five alloys, all forms, gated tags; (2) Alloy Annealer finishing bench; (3) casings; (4) encased shafts + cogs; (5) sheet / plate / bar blocks; (6) advancement tab + JEI info.
2. **DONE 2026-12-21, merged as v1.0.233** (VERIFY: Steel already resists the same acids, so the Stainless fluid set's perk is food-only viscosity; grade 4, no engine, no Compressed (chat 9); machines on the Annealer bench pattern; new fluid Pasteurised Milk; Pickling Bath = sulfuric acid de-patinas copper, corroded-pipe restore dropped (would convert metals); pipe perk and visuals untested in game). **Stainless process (Sonnet medium):** (7) fluid tanks + pipes; (8) pumps + valves; (9) Hygienic Mixer; (10) Pasteuriser; (11) Clean-in-Place Washer; (12) Pickling Bath.
3. **DONE 2026-12-21, merged as v1.0.237** (VERIFY false: no food freshness in the mod, so the Food Conveyor Cover only stops hands / dropped items by its shape. Belt etc. = `TransportTier.STAINLESS`, keep last in the enum; tunnel + depot came free. Counter and shelving are decor, no inventory. Nothing seen in a client): (13)-(18).
4. **DONE 2026-12-22, merged as v1.0.240** Electrical (Electrical Steel). No Motor Coil existed: built as a `Kind.MOTOR` Machine Upgrade; heater renamed Induction Billet Heater (Kinetic Induction Heater already exists); tools/armour salvage left to the Salvager. `gen_components.py` ALLOWED_CONSUMERS now lists `magnetic_separating` and `crafting/steel_variants`.
5. **DONE 2026-12-22, merged as v1.0.245** (patina ageing/waxing via neoforge data maps, no mixins; aged stages listed in check_progression.py) Weathering (Sonnet low): (25) four patina stages + waxing; (26) facade blocks; (27) bridge girders + trusses; (28) outdoor belt canopy; (29) Rail Freight Buffer; (30) sculptures + planters.
6. **DONE 2026-12-22, merged as v1.0.254** White Iron (mills and jaw crusher subclass the Cast Iron / Frontier machines; bulk chute is Steel tier; guide has the numbers): (31) Ball Mill; (32) Compressed Ball Mill; (33) Jaw Crusher; (34) Shot Blaster; (35) wear-proof bulk chute; (36) cobbled + ribbed decor.
7. **DONE 2026-12-22, merged as v1.0.260** Silal (VERIFY false: Industry IV already has `soaking_pit`, so (38) is the Ember Oven; heat bricks carry heat from it to a Heat Recovery Grate, always at a loss; no Ponder): (37) Forge Hearth; (38) Soaking Pit; (39) Hot Item Conveyor; (40) Heat Recovery Grate; (41) stoves + grates decor; (42) Compressed Forge Hearth.
8. **DONE 2026-12-25** (Blast Door already existed in infrastructure, so it is the Bulkhead Door) **Armour (Sonnet low):** (43) Drop Press; (44) Armoured Vault; (45) Blast Door; (46) Impact Package Catcher; (47) plating decor; (48) armour set.
9. **DONE 2026-12-25** **Cross-alloy (Opus high, Create hooks):** (49) alloy upgrade kits; (50) filtered funnels per alloy; (51) frogports + packagers; (52) Metallurgy Monitor display source; (53) Compressed twins; (54) Grand Alloy Works multiblock.
10. **DONE 2026-12-25** **Polish + audit (Sonnet low):** (55) Ponder steel alloys; (56) Ponder iron alloys; (57) advancements; (58) JEI + tooltips; (59) performance + Sable check; (60) in-game test pass + guide.

## Extras to fold in per chat
- Every new processing recipe: unused machine/input (`check_recipe_conflicts.py`); gates into `tools/gates.json`, `guide/rules.md`, `thermal.md`; alloy tags into advancement item tags.
- New guide `guide/systems/steel-variants.md` (+ README) in chat 1.
- VERIFY in chat 1: Nickel ingot exists as alloy input (only crystals / dusts seen). VERIFY in chat 2: whether Steel already resists the acids Stainless would; if so give the Stainless fluid set a food-only perk. Check against existing Drop/Trip Hammer, Magnetic Collector, Blast Hatch so nothing is redone.
- Sable: distance / entity checks (magnets, crane, catcher) via `SableCompat`; no per-tick area scans.
- Nothing outputs more metal than it takes in; no ore-line loops.

## Why
The variant metals exist only as ingots and storage items while plain Cast Iron and Steel are already well covered. Parallel with Pyro: share `en_us.json`, `gates.json`, big tag files, `mod_version`; merge `main` right before `/finish` and don't finish two chats at once.
