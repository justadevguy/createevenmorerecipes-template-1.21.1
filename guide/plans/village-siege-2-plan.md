---
name: village-siege-2-plan
description: "Village Siege II, Reclaim: the dead Warlord's captains hold occupied hamlets; free them, escort their people, break the captains' forts, 32 features in 4 chats"
type: project
chat_topic: VillageSiegeTwo
---

Drafted 2026-12-30. Names can change. Follows `archive/village-siege-plan.md`; read `guide/systems/village-siege.md` and
`guide/systems/action-templates.md` ("Start here") first.

## User decisions
- Story: take the land back. The dead Warlord's captains hold occupied hamlets; free them, defend them against counter-sieges, break their forts.
- 32 features in 4 chats. Content is the main focus. Existing worlds must not break; vanilla raids stay as they are.
- Code: templates, plus ONE reusable Java addition: escort and protect goals for events (later updates use it too). Anything else that
  needs Java gets the nearest table version instead.
- No mob or engine breaks player or village blocks. Every fight is opt-in (banner, horn, event block or entering a structure).

**Status:** chats 1-3 built. Chat 4 left. Chat 4: the finale event takes `usurpers_writ` as its `key`.

## Features and chats
Built with: (E) events_table, (P) PREFABS, (M) enemies_table, (G) gear/weapons/armor_sets, (O) owned_table, (T) triggers_table,
(J) Java.
1. Chat 1 (Sonnet medium; escort fights and the first hamlets, 8): (1) protect goal: keep a mob alive through the waves (J, eventkit);
   (2) escort goal: a mob walks to a set point while waves attack (J, eventkit); (3) `hamlet` prefab piece: houses, well, banner (one
   function in prefabs.py); (4) Occupied Hamlet, freed by the protect fight (P, E); (5) Supply Caravan, escort or ambush for loot
   (E); (6) Warband Crossbow Sergeant, leads a volley along a warned line (M); (7) Warband Torchbearer, warned fire circles that hurt
   players only (M); (8) Liberator's Standard, raises hamlet morale: rewards and a short buff (E, `"hooks"`).
2. Chat 2 (Sonnet medium; the captains, 8; DONE 2026-12-31): (9) Captain's Toll Tower (P tower); (10) Smuggler Tunnel under a hamlet (P tunnel);
   (11) Gladiator Pit where prisoners are held (P arena, E); (12) Iron Quartermaster, mini boss with phases (M); (13) Beast Master,
   mini boss with war hounds (M); (14) captains' seals: three taken from the three sites open the finale (items_table, E `key`);
   (15) hamlet finds and new trades from freed villagers (treasure); (16) alarm gong, trip wire and barred gate traps (T).
3. Chat 3 (Sonnet medium; holding what you took, 8; DONE; the Signal Brazier became a handheld gear item, as a trigger block has no wielder for `guard`): (17) Militia Pikeman, posted guard kit (O `guard`); (18) Militia Crossbowman
   (O `guard`); (19) Signal Brazier, calls bound allies (T, `guard` action); (20) Swivel Gun, hand-loaded defence (O `gun`);
   (21) Counter-Siege at a freed hamlet, endless with milestones (E); (22) Liberator armour set (G); (23) Halberd and War Flail
   shapes (weapons_table, icons_table); (24) hamlet decor set: bunting, cart wheel, sandbags, watch lamp (gen_decor).
4. Chat 4 (Sonnet medium; the Usurper, 8): (25) War Wagon, boss body with breakable wheels (M `body`); (26) Fortified Pass, the road to
   the fort (P or text map); (27) Usurper's Keep, finale structure (P tower + arena, text map only if needed); (28) the Usurper,
   three-phase boss who calls the militia's enemies (M); (29) Usurper's blade and a TaCZ round or attachment (G, special_ammo or
   gun_mods); (30) final great fight with champions and pacts (E); (31) peace rewards: trophies, banner, villager trades (treasure);
   (32) final advancements and guide pass.

## Extras to fold in per chat
Lang, JEI info pages, advancements, spawn eggs, boot test coverage, pictures of new mobs and structures, the guide, Sable check
(mob distances through `SableCompat`).

## Gates and rules
- Rewards are loot only: no ore, no metal, nothing that skips the Thermal, Fire, Combustion, Blazesteel or Cryosteel gates.
- Crafted gear and devices need a Fire or Combustion Mechanism or an already gated input; check with `tools/check_recipe_conflicts.py`.
- Bosses come from event blocks, banners or levers, never a trial spawner that Dread can multiply. No new source of Totems.
- Siege and event mobs drop nothing that makes a fight a farm; caravans and counter-sieges need a rest time.
- Check every new id with `tools/reg_find.py`.

## Build notes (VERIFY before building)
- Escort and protect: VERIFY `eventkit/EventBlockEntity` "defend" targeting and how waves pick targets; the escorted mob needs a simple
  walk goal that survives unload and restart. Check state every 20 ticks or more, no area scans, cap live mobs.
- A hamlet is our own structure; real villages are not converted. The protected villagers are spawned by the event.
- Events have no `"craft"` needed for structure blocks. New events and prefabs have not been tried by a player yet.
- Templates come before Java. Other follow-up updates share these tables: add entries at the end of each list and, on conflicts,
  rerun the generators (run `gen_guns` before `gen_gun_mods`).

## Why
The first update gave villages a siege to survive; this one lets the player go on the offensive, and the escort and protect goals are
a gap the event template has today.
