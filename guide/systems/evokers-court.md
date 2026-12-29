# Evoker's Court
Illager dark mages digging up the old war. Plan: `guide/plans/evokers-court-plan.md` (4 chats; chat 1 built).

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
