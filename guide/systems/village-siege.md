# Village Siege
The illager warband besieges a village the player calls it to. Plan: `guide/plans/archive/village-siege-plan.md` (4 chats, all built).

## Sieges
`tools/tables/sieges_table.py` + `gen_sieges.py` (docstring: all keys): one line is a war horn item, its waves, its reward chest and its text. `siege/Sieges.java` runs the event, no mixin, not a vanilla `Raid`.

- Blowing the horn inside a village (`level.isVillage`) starts it at the meeting place (bell), else where the player stands; the horn is spent. One siege and one rest (`rest` minutes, 60) per village, both in `Ledger`s.
- First wave after 10 s, later ones `break_` seconds (20) after the last besieger falls, each from a new side 30-36 blocks out. Besiegers never break blocks; they carry the NBT tag `cemr_village_siege`, leave farmland alone, march on the centre and are pulled back if they stray past 48 blocks.
- It waits while no player is within 96 (or chunks are unloaded) and is lost after 5 minutes of that, when every villager is dead, or on Peaceful. A besieger left in an unloaded chunk is dropped when it loads again.
- Won: a chest (`loot_table/siege/<id>`) by the meeting place, Hero of the Village, and a `warband_pennant` in the chest (the `village_siege/held` advancement).
- Sable: distances go through `SableCompat`; a village built on a sub-level is not handled.

## The warband
Table entries in `enemies_table.py`; met in sieges and war camps.

| Id | Base | What it does |
|---|---|---|
| `warband_skirmisher` | pillager (trident: keeps its distance) | Javelin along a marked line |
| `warband_shield_bearer` | vindicator | Frontal shield, Resistance to allies |
| `warband_brute` | vindicator | Marked charge lane that throws players, then lunges |
| `war_drummer` | caster | Strength and Speed to the line |
| `warband_houndmaster` | pillager | Whistles up hounds (summons carry the siege tag) |
| `warband_hound` | wolf | Leaps |

## Village Alarm Bell
A trigger block (`village_alarm_bell`): within 8 blocks during a siege inside 64, it says which side the wave comes from, rings and draws a flame trail that way (action `("siege_warning",)` in `acts.py`).

## War camps (chat 2)
Three surface structures, table entries at the end of `structures_table.py` (`group` "warcamp", own advancement tab): `forward_camp`, `supply_depot` (vault `warcamp_depot` always gives the **War Banner**), `siege_yard` (half-built ram and catapult, scenery only; vault `warcamp_yard`). Trigger blocks (`triggers_table.py`, found only):
- `captain_standard`: use it once for the **Camp Captain** (`warband_captain`, boss), who drops `warband_horn`.
- `war_table`: a map to a war camp not yet visited (`loot_table/ruins/camp_map`, tag `war_camps`), every 10 minutes.
- `prisoner_latch`: opens a cage, spawns a villager, gives Hero of the Village (the discount) for 10 minutes.

`warband_war_banner` is a second `sieges_table.py` line (`"banner"` instead of `"horn"`): five waves, a ravager at the end, a richer chest. Pillager outposts: camp map, `warcamp_outpost` supplies; village cartographers: camp map (`CHAMBER_FINDS` in `gen_structures.py`).

## Holding the village (chat 3)
All table lines, "Village Siege chat 3" in each table. Every crafted one needs a Fire Mechanism or a gated input.

| Id | Table | What it does |
|---|---|---|
| `village_guard` | owned, new kind `"guard"` | Hired with emeralds. Holds the post it was placed at (16 blocks), walks back; right-click follows / posts; bread mends |
| `watch_ballista` | owned, turret | 9 damage every 2.5 s, range 22 |
| `caltrop_strip` | triggers, `touch` | Slows hostile mobs to half speed and cuts them; 12 a craft |
| `tar_spout` | area_devices | Shaft + crude oil: Slowness V and Weakness II on attackers within 6 |
| `field_kitchen` | area_devices | Shaft + water: heals `#town_folk` (players, villagers, golems, `#town_watch`) within 8 |
| `palisade`, `palisade_gate`, `palisade_timber`, `stake_barricade`, `watch_brazier` | decor (`gate` is a new shape) | The Palisade is a wall, so mobs cannot jump it |
| `pavise_shield` | weapons | Held: Resistance I and Slowness I |
| `rally_horn` | gear | Absorption to the holder, Strength to `#town_watch` (guards, ballistas, golems) within 24 |
| `town_watch_*` | armor_sets | Armour against arrows and javelins |

The `guard` kind is Java in `ownedkit/KitMachine` (post saved on the entity as `post`/`placed`).

## The Warlord (chat 4)
All table lines, "Village Siege chat 4" in each table; no Java.

| Id | Table | What it does |
|---|---|---|
| `siege_ram` | enemies (`body`) | Charges a marked lane; hard front, resists arrows. Break the head to end the charge, the crew to end its calls |
| `field_catapult` | enemies (`body`) | Creeps forward, lobs stones on marked circles (not within 5 blocks). The arm breaks off |
| `warband_great_horn` | sieges | Great Siege: six waves with rams, catapults and the Camp Captain. Crafted from two War Banners, 2 brass plates twice over, a Fire Mechanism; rest 90 min |
| `warband_stronghold` | structures (`warcamp`) | Finale camp: hall with vault (`warcamp_stronghold`, always a Banner of Protection), arena with cover |
| `warlord_gong` | triggers | In the stronghold, once: calls `warband_warlord` |
| `warband_warlord` | enemies (`body`, boss) | War beast and rider, three phases. Banner part stops summons, tusks stop leaps. Drops `warchief_hammer`, `warband_warlord_trophy` |
| `warchief_hammer` | weapons | Use: ward (throws mobs back), 12 s cooldown |
| `warlord_compensator` | gun_mods | Loot only (stronghold vault): hits slow and mark |
| `village_ward_banner` | triggers | Resistance to `#town_folk` within 12 |
| `village_deed` | treasure | Great Siege reward; cartographers and masons buy it |
| `warband_siege_trophy` | decor | In the Great Siege chest |

`warband_war_banner` is listed as naturally obtainable in `tools/check_progression.py` (vault only, and the Great War Horn uses it).

## Occupied hamlets (Village Siege II chat 1)
| id | table | what |
|---|---|---|
| `hamlet_banner` | events | `("protect", villager, 3, 3)`: three still villagers, keep one alive through three waves; `liberators_standard` 35% |
| `supply_caravan` | events (craftable) | `("escort", wandering_trader, 1, 48, 4)`: walks the way you face |
| `baggage_train` | events (craftable) | Ambush: two waves, loot |
| `occupied_hamlet` | structures (`PREFABS`, piece `hamlet`) | Hamlet with the banner in its square |
| `warband_sergeant`, `warband_torchbearer` | enemies | Volley lane; fire circle on the player |
| `liberators_standard` | gear | Strength, Hero of the Village, regeneration for `#town_folk` |

Escort and protect are goals of any `events_table.py` line (`eventkit/EventBlockEntity`). Wards glow, are removed when the fight ends
(no trade farm: trader offers are cleared), and half of each wave goes for them. Escort walkers move only with a player within 12,
halt with a raider within 6, and are carried 4 blocks on after 10 s without progress; arriving wins. Watch one with
`python3 tools/probe.py "event <block> <seconds> <kill raiders every N s>"`.

## The captains (Village Siege II chat 2)
| id | table | what |
|---|---|---|
| `captains_toll_tower` | structures (`PREFABS`, tower) | Barred gate and snares at the door; drum fights `warband_quartermaster` |
| `smugglers_tunnel` | structures (tunnel) | Snare, alarm gong and gate before the end hall; `warband_beastmaster` |
| `gladiator_pit` | structures (arena) + events `pit_gate` | Protect 1 of 3 prisoners; gives `pit_seal` |
| `toll_seal`, `beast_seal`, `pit_seal` -> `usurpers_writ` | items | The writ is the key for chat 4's finale (`key` of that event) |
| `toll_coin`, `smugglers_ledger`, `pit_token` | treasure | From the captains' men; villagers buy them, and sell rally flasks and dressings |
| `alarm_gong`, `trip_wire_snare`, `barred_gate` | triggers | Laid over prefab pieces with the `traps` key |

The Village Siege structures use `group: "reclaim"` so they do not count for War Ruins' "every ruin" advancement.

## Holding what you took (Village Siege II chat 3)
| id | table | what |
|---|---|---|
| `militia_pikeman`, `militia_crossbowman` | owned (`guard`) | Posted guards; the crossbowman also shoots (`every` / `does`, 7 damage, 18 blocks) |
| `signal_brazier` | gear | Handheld: two bound iron golems for 30 s, 2 min rest, 12 uses. A trigger block has no wielder, so `("guard", ...)` cannot run from one |
| `swivel_gun`, `swivel_shot` | owned (`gun`), items | Hand-loaded flat gun |
| `counter_siege_post` | events (`"endless"`, craftable) | Milestones every 3 waves; rests 45 min once a full round was beaten |
| `liberator_*` | armor_sets | Projectile resistance, Hero of the Village |
| `militia_halberd`, `militia_flail` | weapons | Knockback |
| `hamlet_bunting`, `leaning_wheel`, `watch_lamp`, `hamlet_barricade` | decor | Sandbags and bunting's plain form already existed |

## Not tried by a player
Guards holding a post in a real siege, whether besiegers attack them, the new devices' balance, the gate's look.
Wave difficulty, mobs' path into a real village, how often villagers die, the captain's fight, camp layouts on uneven ground, the horn, banner and bell art.
The engines in a real siege (path to the centre, catapult reaching it), the Warlord's fight and whether the beast fits between obstacles, the Great Siege's difficulty, the stronghold on uneven ground.
The hamlet fight and caravan with a real player, ward toughness, the escort over rough ground, water and cliffs.
The captains' fights, the pit's difficulty, the gate and snare looks and whether players can get past them.
The militia guards, swivel gun, brazier golems and counter-siege waves in a real fight; the four decor blocks' looks.

## The Usurper (Village Siege II chat 4)
| id | table | what |
|---|---|---|
| `war_wagon` | enemies (`body`) | Boss body; left wheels stop the lunge, right wheels the slam, the hatch the crew |
| `fortified_pass` | structures (`PREFABS`, piece `pass`) | Road between rock walls with a barred gap; drum fights the wagon |
| `usurper` | enemies (`body`) | Three phases: blade, then calls the warband and charges, then fire and rings. Standard and blade break off |
| `usurpers_keep` | structures (`PREFABS`, piece `keep`) | Walled court with four towers and a dais; the finale block in the middle |
| `usurpers_banner` | events (`key` `usurpers_writ`) | Three waves, then the Usurper; champions on wave 2 and 4, pacts with `toll_coin` / `pit_token` |
| `usurper_sword`, `usurper_brake` | weapons, gun_mods | Blade from the boss; muzzle made of `usurpers_sigil` |
| `war_wagon_trophy`, `usurper_trophy`, `peace_banner` | decor | Trophies; the banner comes from the finale or a cartographer |
| `village_siege/wagon`, `usurper`, `peace`, `blade` | advancements | `peace` is awarded by the finale's win |

Nothing here has been played by hand: balance of the two bosses is untested.
