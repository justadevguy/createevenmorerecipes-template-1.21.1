# Action templates
Events, ready-made structures, item art, trigger blocks, composed mob attacks, item hooks and abilities, room shapes, text-map layouts, boss bodies, player machines and the probe: table entries only, no Java. Built 2026-12-29 and 2026-12-30.

**Start here when planning or building** (use these before writing Java or a layout function):

| Want | Use |
|---|---|
| wave fight, siege at a block, defend, hold out, endless gauntlet, pacts, champions | `events_table.py` ("Events") |
| a camp, tower, tunnel, arena or trial-chamber room with loot and spawners | `PREFABS` in `structures_table.py` ("Ready-made structures") |
| a new weapon or item shape, a different icon, a gun skin | "Art and shapes" |

## Events
`tools/tables/events_table.py` + `gen_events.py` (docstring: all keys): one block per line, right-click to start. `goal`: beat the waves, `("hold", seconds)`, `("defend", health)` or `"endless"` with `milestones`; `champion`, `affixes`, `pacts` (items used on it first), `key`, `per_player`, and `start` / `wave` / `win` / `lose` action lists. `eventkit/EventBlockEntity` is a data-driven war drum. No `"craft"`: unbreakable, placed by a structure. `"once": True` pays each milestone round to a player only once. `("protect", mob, count)` and `("escort", mob, count, blocks)` keep mobs alive or walk them somewhere (`probe.py "event ..."` watches one). New mob movement still needs Java.

## Ready-made structures
`PREFABS` at the bottom of `structures_table.py` (`tools/tables/prefabs.py` docstring): pieces `hamlet`, `camp`, `tower`, `tunnel`, `arena`, `hall`. One line writes layout, loadouts, chest, vault and boss loot, worldgen and advancement; `boss` or `event` sits in the middle. Off the Field Maps unless `own_map: False`. A new piece is one function in `prefabs.py`.

## Art and shapes
- Weapon or tool shape: `"pieces": ["spear:dagger"]` in `weapons_table.py` (drawn as `spear`, crafts and fights like `dagger`). Shapes: `SHAPES` in `icons_table.py`.
- Any item icon: a line in `ICONS` of `icons_table.py` (a shape in two colours, or 16 text rows), then `gen_icons.py`. It takes the icon over from the item's generator.
- Gun, ammo, attachment skins: `"color"` takes a palette name, `(r, g, b)` or `{"color", "pattern", "second"}` (`skins.py`); a gun's `"materials"` replaces its tier recipe.

## Action lists
`tools/tables/acts.py` (docstring: every action) is the one vocabulary of trigger blocks, enemy `"attack"`s and item `"hooks"`; `acts/Acts.java` runs it. A new action is one line in `SIGS` there and one `case` in `Acts`. Ids are full, effect levels count from 0.

## Trigger blocks
`tools/tables/triggers_table.py` + `gen_triggers.py` (docstring: all keys): bells, braziers, levers, order puzzles, mortars, traps, thin ice. Waterloggable (`b.trigger(..., wet=True)`). `triggerkit/`: one `TriggerBlock` per line with states `on`, `order` (1-4) and `facing`. In a layout: `b.trigger(x, y, z, id, order=, mobs=)`, or `"triggers"` in `Room.contents`. Thin ice is `("step",)` + `delay` + `("blocks", own id, "minecraft:water", 0)`. Own models: `art` (own textures, `tools/tables/blockart.py`), `cross` (wire), `facing`, `collide` (`none`, `tall`). Mines, wire, tank traps and charges to defend: `when ("touch",)`, `who` (`player`, `enemy`, `any`), `slow`, and `wears` with `delay` (hostile mobs within 3 blocks wreck it, then `wrong` runs). The older hand-written ruin blocks stay as they are. A layout lock that compares states (the Bulb Lock) still needs Java.

## Composed attacks and phases
In `enemies_table.py`: `("attack", {shape, size, warn, every, hit, ...})` and `"phases": [(share, "line", [powers])]` (docstring there). `mobkit/MobCombos` marks the shape, waits, then runs `hit` on the survival players inside. A mob warns one attack at a time.

## Item hooks
`"hooks": {"hit" | "kill" | "held" | "worn" | "hurt" | "eat": [actions]}` in the gear, weapon, gun attachment and food tables (`tools/tables/item_hooks.py`: which table takes which). Each of those generators rewrites `acts/GeneratedItemHooks.java`; `gen_gun_mods.py` needs `run/tacz`, so without it run `item_hooks.py`. `acts/ItemHooks` listens; an action's own damage has no attacker, so hooks cannot set each other off. A hook adds no tooltip: say it in `info` / `about` / `tip`.

## Abilities
Actions for items: `guard` (bound allies of any mob type with goals: follow, fight, drop nothing, at most 3 at a time; `court/BoundVex`), `fangs`, `ward`, `dash`, `blink`, `near` (a list on the hostile mobs around), `aim` (on the one looked at), and `("damage", n, "owner")` which counts as the wielder's kill. Hook events `use` (right-click; put `("cooldown", s)` first) and `death` (held or worn: uses one up, leaves 1 health, then the actions), in the gear and weapon tables.

## Boss bodies
`enemies_table.py` entry with `"base": "body"` and `"body": {...}` (docstring there): own box model with animations (`tools/tables/boxmodel.py`), hitbox, `fly` height, and weak points that break off, hide their boxes, stop a power and drop items. `mobkit/BodyEntity`, `GeneratedBodies.java`, `client/BoxModel`. The older Colossus stays hand-written.

## Player machines and hand guns
`tools/tables/owned_table.py` + `gen_owned.py` (docstring: all keys): `walker`, `guard` (posted: holds its spot, `range` blocks round it), `hover`, `turret` (folding kits, own box model, icon drawn from it, actions on what they see) and `gun` (a block loaded by hand, flat or lobbed, per-round actions). `ownedkit/`. Rounds are any item (usually an `items_table.py` line). No Ponder scene. The `arsenal/` cannon, mortar and companions stay as they are.

## Text-map layouts
`b.draw(legend, layer0, (layer1, 3), ..., at=, mirror="x"|"z"|"xz")` draws blocks as text; `rooms.textmap(...)` is the same as a whole `"layout"`, `room.draw(...)` the inside of a room. A legend value is a block or a Builder call such as `("chest", "south", table)` or `("spawner", loadout)`.

## Room shapes
`tools/tables/rooms.py` (docstring): in a room `scatter`, `path`, `channel`, `pool`, `row`, `ring`, `contents(...)`; in the open `b.wall_run`, `b.fort`, `b.tent`, `b.hull`, `b.bridge`, `b.stairway`, `b.moat`, `b.decay`.

## Probe
`python3 tools/probe.py "trigger <id>" "mob <id> 30 0.3" "hit <item>" "rooms 200 frost" "guns <attachment>"` (`gametest/ProbeGameTests`): use it before writing a temporary game test. It does nothing in a normal test run. Not covered: `held` / `worn` / `eat` hooks (the dummy player is not ticked), pictures (`check_client.py`).
