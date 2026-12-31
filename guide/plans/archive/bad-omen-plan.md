---
name: bad-omen-plan
description: "Renewable Ominous Bottles: crop and illager routes, levels I-V, and uses for Bad Omen"
type: project
chat_topic: BadOmen
---

Agreed 2026-12-28. Names can change.

## User decisions
- Create lines make Ominous Bottles (the 1.21 Bad Omen item), renewably and automatically.
- Both routes: a crop route and an illager-harvest route.
- Unlock gate: Precision Mechanism; levels II-V also need a Thermal Mechanism.
- 15 features in 2 chats, sequential.

## Features and chats
1. DONE 2026-12-28. Chat 1 (Sonnet medium, making the omen, 8): (1) Gloomroot crop, found wild near outposts; (2) Gloom Pulp (milled) and Omen Extract fluid (heated mixing); (3) Spout fills a glass bottle into an Ominous Bottle; (4) levels II-V by concentrating the extract; (5) illager route: a collector that draws omen from pillagers and raid captains; (6) Omen Essence from that route, a faster way to high levels; (7) Compressed and Supercompressed versions of the collector; (8) JEI pages, advancements and Ponder for the line.
2. DONE 2026-12-28. Chat 2 (Sonnet medium, using the omen, 7): (9) Omen Censer, redstone-controlled, gives nearby players Bad Omen; (10) Omen Sensor for redstone and Display Links (holder's omen, raid waves); (11) Raid Siren, sounds and signals when a raid starts; (12) thrown omen flask and a long-lasting omen drink; (13) antidote that clears Bad Omen; (14) ominous decor set; (15) advancements, JEI, Ponder and guide polish.

## Build notes (VERIFY first)
- The level is the `minecraft:ominous_bottle_amplifier` component (0-4): check that Spout filling results keep components, or `gen_recipes.py` can write them.
- Vanilla already drops bottles from raid captains and vaults; this adds a factory route and changes no vanilla loot.
- Check `guide/rules.md` for unused machine inputs; no recipe may turn a bottle back into more extract than made it (no loops).
- Bottle of Dread keeps needing an Ominous Trial Key, so Dread stays gated.
- Templates: `crops`, `fluids`, `recipes_table`, `farm` (collector), `machines`, `twins`, `sensors`, `area_devices`, `gear`, `foods`, `gen_decor`, `advancements`, `scenes`.
- Custom Java likely: the collector's illager check, Censer effect, raid detection. Player and entity distance checks go through `SableCompat`; no big-area scans.

## Extras to fold in per chat
Lang, guide page `guide/systems/bad-omen.md` (chat 1), Sable check for every area or entity check.

## Why
Ominous Bottles only come from fighting; a factory line makes raids and ominous trials repeatable.
