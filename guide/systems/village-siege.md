# Village Siege
The illager warband besieges a village the player calls it to. Plan: `guide/plans/village-siege-plan.md` (4 chats, chat 1 built).

## Sieges
`tools/tables/sieges_table.py` + `gen_sieges.py` (docstring: all keys): one line is a war horn item, its waves, its reward chest and its text. `siege/Sieges.java` runs the event, no mixin, not a vanilla `Raid`.

- Blowing the horn inside a village (`level.isVillage`) starts it at the meeting place (bell), else where the player stands; the horn is spent. One siege and one rest (`rest` minutes, 60) per village, both in `Ledger`s.
- First wave after 10 s, later ones `break_` seconds (20) after the last besieger falls, each from a new side 30-36 blocks out. Besiegers never break blocks; they carry the NBT tag `cemr_village_siege`, leave farmland alone, march on the centre and are pulled back if they stray past 48 blocks.
- It waits while no player is within 96 (or chunks are unloaded) and is lost after 5 minutes of that, when every villager is dead, or on Peaceful. A besieger left in an unloaded chunk is dropped when it loads again.
- Won: a chest (`loot_table/siege/<id>`) by the meeting place, Hero of the Village, and a `warband_pennant` in the chest (the `village_siege/held` advancement).
- Sable: distances go through `SableCompat`; a village built on a sub-level is not handled.

## The warband
Table entries in `enemies_table.py`; spawn eggs only outside a siege until chat 2's camps.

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

## Not tried by a player
Wave difficulty, mobs' path into a real village, how often villagers die, the horn and bell art.
