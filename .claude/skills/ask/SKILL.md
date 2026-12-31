---
name: ask
description: Interview the user about a new feature or change to this mod before building it, until both share the exact same understanding (gates, tiers, numbers, recipes, JEI/Ponder, Sable). Use when the user types /ask or asks to be questioned first. For a whole multi-chat update use /plan-update.
---

The user wants to be on the exact same page before anything is built. Do not build until they confirm a written playback.

## 1. Read first, so you ask less

One batch: `python3 tools/ctx.py <names in the request> --head <closest guide>` plus `guide_find.py`, and `guide/rules.md` headings that apply. Learn what exists (sibling blocks, tiers, generators, lang keys) and what constrains the request (gates, caps). Do not ask what the code or a guide already answers.

## 2. Map every gap

Go through the request line by line and check each area that applies:

- **Fit:** which system/guide it extends; extension of a Create block (own `BlockEntityType`) or a new machine; what it replaces or sits beside.
- **Progression and gates:** tier (Frontier pre-Bronze, Andesite, Brass, Bronze, Steel, Titanium, Blazesteel...); which mechanism gates it (Thermal, Logistics, Network, Precision...); gated metal tags; Blazesteel only via Bulk Fluxing.
- **Economy:** inputs and outputs per recipe, ratios against the 10x per-ore cap, no loops back to a lower step, nuggets-only from sifting, no infinite metal, yields near the 2.5x / 1.5x caps.
- **Numbers:** stress and speed (RPM), capacity, fluid grade, heat level, throughput, durations, efficiency vs the sibling machines; which numbers get quoted in lang/JEI and must match.
- **Variants:** tier twins (Compressed, Supercompressed, Parallel, Routed), upgrades, decor set, how many metals/materials.
- **Behaviour:** edge cases, who can use it (multiplayer, owner-bound), what happens when full or unpowered, persistence across unload, performance on big setups.
- **Content around it:** JEI info page, advancement, Ponder scene, Display Source, textures and models (generator or hand-made), item names and tooltips.
- **Compat:** Sable (block position vs entity checks), TaCZ, optional deps, Create version cap `[6.0.10,6.1)`, mixin needed or not.
- **Scope and intent:** why they want it, what "done" looks like, what must not be touched, what can wait.
- **Interpretation:** any phrase readable two ways.

## 3. Ask in rounds

Use AskUserQuestion, up to 4 questions per call, 2-4 concrete options each with short descriptions and numbers (e.g. "x4 speed, 8 buckets/s" not "faster"), your pick first marked "(Recommended)". Make each question stand alone: name the block or system. After each round re-read the answers for contradictions and new unknowns and ask again; skip a question only when every sensible default gives the same result, and record that default. Never ask the same thing twice or something the prompt answered.

## 4. Play back and confirm

Write: **What I will build** (behaviour, numbers, recipes, assets), **Decisions from your answers**, **Defaults I assumed**, **Out of scope**, **Files and generators I expect to touch**, **Checks I will run**. Ask via AskUserQuestion: "Yes, build it" / "No, needs changes". Build only after an explicit yes, then compare the result with the summary and report deviations. Finishing a built change: `/finish`.

If the request is fully specified, say so in one line, still give the short playback and get a quick yes.
