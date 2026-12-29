---
name: evokers-court-plan
description: "Illager expansion, the Evoker's Court: court mages digging up the old war and holding rites in trial chambers, court raiders, an Arch-Evoker's manor, 32 features in 4 chats"
type: project
chat_topic: EvokersCourt
---

Drafted 2026-12-29. Names can change. Builds on `guide/systems/war-ruins.md`, `trial-rooms.md`, `bad-omen.md`, `purple-trials.md`.

## User decisions
- Theme: the Evoker's Court (dark magic: new mages and summons dig up war relics and hold ritual rooms in trial chambers, ending in an Arch-Evoker's manor).
- 32 features in 4 chats. Content is the main focus.
- Court raiders join village raids at Bad Omen IV and above, and with Dread Omen (the purple one). Lower raids stay vanilla.
- Connects seamlessly with War Ruins and trial chambers. Existing worlds must not break.

Reading of "Dread Omen": today Dread Omen only changes trial spawners and vaults. In this update, carrying it into a village
also starts a raid, the hardest one (vanilla level V waves plus the full Court).

## Story
The Court never fought in the old war; it is digging it up. Court camps search war ruins for relics, carry them into trial
chambers to work rites, and serve the Arch-Evoker in a hidden manor. Relics and ledgers found in ruins and chambers lead there.
War Ruins III (war machines) is planned separately; this update leaves the Legion and its structures as they are.

## Features and chats
1. Chat 1 (Sonnet medium; the Court's people, 8): (1) Hex Acolyte, curses the ground under you; (2) Bone Binder, raises dug-up soldiers; (3) Lantern Keeper, wards allies and releases vexes when killed; (4) Relic Delver, throws unearthed charges; (5) Mirror Illusionist on the vanilla illusioner, with decoys; (6) Court Guard, shielded bodyguard that protects casters; (7) Relic Beast, a ravager armoured in old war salvage; (8) the Court Magister, first boss, teaching the hex and ward mechanics. **DONE 2026-12-29** (guide `evokers-court.md`).
2. Chat 2 (Sonnet medium; digs and rites, 8): (9) Court Dig Camp, a surface structure beside broken war works; (10) Relic Excavation, an underground dig into a buried battlefield; (11) Summoning Circle, a trial chamber arena started by a lever and a key; (12) Hex Library, a trial chamber puzzle room with vaults; (13) two hallway subrooms: Vex Cages and Ossuary Passage; (14) Rite Altar, a block that empowers nearby court mobs until broken; (15) war relics added to War Ruins and trial room chest loot; (16) Court Ledger pieced from those relics, giving a map (as the war dossier does). **DONE 2026-12-29** (the ledger maps to the Relic Excavation until chat 3 points it at the manor).
3. Chat 3 (Sonnet medium; raids and the manor, 8): (17) court raiders in raids at Bad Omen IV and above; (18) Dread Omen raids, the hardest waves; (19) the Herald of the Court, a raid boss on the last wave; (20) raid rewards and a village thank-you (trades or a chest); (21) Arch-Evoker's Manor, the finale structure; (22) its prison wing, freeing captured villagers or allays; (23) its summoning hall, waves before the boss; (24) the Arch-Evoker, a three-phase boss. **DONE 2026-12-29** (guide `evokers-court.md`).
4. Chat 4 (Sonnet medium; gear and rewards, 8): DONE 2026-12-29. (25) relic staves (fangs, ward, vexes); (26) Court Robes armour set with a magic-resistance bonus; (27) Hexbane weapon that hits casters and vexes harder; (28) a warding totem, weaker than the Totem of Undying, from court shards; (29) Warding Lantern area device that keeps vexes and hexes off a base; (30) a deployable bound vex that guards its owner; (31) consumables and throwables (salt bomb, warding tonic) and a Hexbreaker TaCZ round; (32) decor set, trophies, final advancements and guide pass.

## Gates and rules
- Rewards are loot only: no ore, no metal, nothing that skips the Thermal, Fire, Combustion, Blazesteel or Cryosteel gates.
- Crafted gear and devices need a Fire or Combustion Mechanism or an already gated input; check inputs with `tools/check_recipe_conflicts.py`.
- Bosses come from levers, keys or raids, never from a trial spawner that Dread can multiply.
- Court mobs must not become a cheap new source of Totems of Undying.
- Check every new id with `tools/reg_find.py`.

## Build notes (VERIFY before building)
- Raids: whether `Raid.RaiderType` is extensible in this NeoForge version (`IExtensibleEnum` and `enumExtensions`); if not, add court mobs to each raid wave another way. How to read the raid's omen level, and how to start a raid from Dread Omen. An enum or raid change must also be booted with `-Pwith_sable=true`.
- Bases: `enemies_table.py` has no `illusioner` or `ravager` base yet (`mobkit/MobBases`); add both once. New powers (hex ground, ward, decoys, vex release) are Java in `mobkit/`.
- Vexes need an owner mob so they act for the Court; check the vanilla owner field.
- The manor may not fit one 48 block template: use two structures or a jigsaw pool (`POOL_FALLBACKS`, as the Frozen Vaults do).
- Existing worlds: only new structure sets and new trial rooms; never change existing structure ids. Loot additions reach unopened chests, which is intended.
- War Ruins III may edit the same tables (enemies, structures, advancements): add entries at the end of each list, and on conflicts rerun the generators.
- Traps, lanterns and boss logic: no per-tick area scans; distance checks go through `SableCompat`.
- Templates to use: enemies, weapons, rooms and `TRIAL_ROOMS`, armor_sets, gear, special_ammo, area_devices, treasure, decor, advancements, `check_client.py --mobs/--structures`.

## Extras to fold in per chat
Lang, JEI info pages, advancements, spawn eggs, boot test coverage, pictures of new mobs and rooms, `guide/systems/evokers-court.md`, Sable check.

## Why
War Ruins gives soldiers and trial chambers give copper rooms; illagers have little to do beyond raids. The Court ties both
places together with a chain of finds, and makes high Bad Omen and Dread Omen matter in villages too.
