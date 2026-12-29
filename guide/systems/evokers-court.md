# Evoker's Court
Illager dark mages digging up the old war. Plan: `guide/plans/evokers-court-plan.md` (4 chats; chats 1-2 built).

## Chat 1: the Court's people and the Magister
All are table entries (`tools/tables/enemies_table.py`); spawn eggs only until chat 2 adds camps.

| Id | Base | What it does |
|---|---|---|
| `hex_acolyte` | caster | Marks a ring where you stand: magic damage, weakness, slowness, poison cloud |
| `bone_binder` | caster | Summons `dug_up_soldier` pairs while fewer than 4 allies are near |
| `dug_up_soldier` | skeleton | Extra: sword soldier, takes 0.6x from projectiles |
| `lantern_keeper` | caster | Resistance and regeneration to allies; 3 vexes on death (45 s life) |
| `relic_delver` | pillager | Lobs blast charges (no block damage) |
| `mirror_illusionist` | illusioner | Vanilla mirror images and blindness, plus blink and nausea |
| `court_guard` | vindicator | Tower shield; `bodyguard`: stands between the nearest spellcaster and its enemy |
| `relic_beast` | ravager | 140 hp, 0.5x from the front, 1.3x behind, ground slam |
| `court_magister` | caster | Boss, 260 hp: hex rings; below 66% calls Lantern Keepers; below 33% rains hexes and a ring wave. `warded`: takes 0.15x while a keeper is within 20 |

- **New in `mobkit/`:** bases `illusioner` and `ravager`; powers `warded` and `bodyguard` (`BodyguardGoal`); vexes from `summon` / `death_spawn` are owned and time out.
- **Calling the Magister:** court mobs drop `torn_court_page` on a player's kill; 4 make a `magister_writ`; use it on a `magisters_lectern` (trigger block, craft needs a Fire Mechanism). Chat 2/3 structures can place lecterns.
- **Loot:** `court_shard` (for the chat 4 warding totem) and `magister_signet`. No totems, no metal.
- Not tried by a player: fight pacing, the bodyguard's footwork, the illusion images in motion.

## Chat 2: the digs and rites
The court entries of `structures_table.py` are all at the end of the file (added to `CHESTS`, `VAULTS`, `LOADOUTS`, `ARENAS`, `STRUCTURES`, `TRIAL_ROOMS`).

| Piece | What it is |
|---|---|
| `court_dig_camp` | Surface camp beside a broken war work: dig trench, tents, rite altar, war chest vault |
| `relic_excavation` | Underground buried battlefield: two bone piles, rite altar, a Magister's Lectern, vault on a scaffold |
| `summoning_circle` | Trial room: gauntlet lever that takes a `court_key`, four court waves, two rite altars |
| `hex_library` | Trial room: four `hex_rune`s woken in the order of their candles drop a dark oak screen before a vault |
| `vex_cages`, `ossuary_passage` | Hallway rooms: a `vex_latch` (3 vexes, once) and three `bone_pile`s |

- **Rite Altar** (trigger block): while a survival player is within 20, mobs of the tag `createevenmorerecipes:court` within 16 get Strength and Resistance. The tag file is hand-written: add new court mobs to it. It drops nothing.
- **Relics and ledger:** `relic_medal`, `relic_seal`, `relic_standard`, `relic_charm` drop in War Ruin chests, trial room chests and the digs. The four make a `court_ledger`; reading it (`Ruins.MAP_READERS`) gives a map to the tag `court_seat`. **Chat 3: point that tag (in `gen_structures.py`) at the manor.**
- **Court Key:** court chests and vaults; only the Summoning Circle takes it.
- **New action** `("allies", "#tag", effect, seconds, level, reach)`; a `("summon", "minecraft:vex", n)` vex now times out after about 45 s.
- **Structures** say `"tree": "court"` so their "found it" advancement hangs under `court/root`, and `"group": "court"`, `"own_map": True` so War Ruins maps and advancements leave them out.
- Not tried by a player: finding the structures in a new world, the rune puzzle, the arena's pacing.
