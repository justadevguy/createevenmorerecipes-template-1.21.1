# Action templates
Trigger blocks, composed mob attacks, item hooks, room shapes and the probe: table entries only, no Java. Built 2026-12-29.

## Action lists
`tools/tables/acts.py` (docstring: every action) is the one vocabulary of trigger blocks, enemy `"attack"`s and item `"hooks"`; `acts/Acts.java` runs it. A new action is one line in `SIGS` there and one `case` in `Acts`. Ids are full, effect levels count from 0.

## Trigger blocks
`tools/tables/triggers_table.py` + `gen_triggers.py` (docstring: all keys): bells, braziers, levers, order puzzles, mortars, traps, thin ice. `triggerkit/`: one `TriggerBlock` per line with states `on` and `order` (1-4). In a layout: `b.trigger(x, y, z, id, order=, mobs=)`, or `"triggers"` in `Room.contents`. Thin ice is `("step",)` + `delay` + `("blocks", own id, "minecraft:water", 0)`. The older hand-written ruin blocks stay as they are. A layout lock that compares states (the Bulb Lock) still needs Java.

## Composed attacks and phases
In `enemies_table.py`: `("attack", {shape, size, warn, every, hit, ...})` and `"phases": [(share, "line", [powers])]` (docstring there). `mobkit/MobCombos` marks the shape, waits, then runs `hit` on the survival players inside. A mob warns one attack at a time.

## Item hooks
`"hooks": {"hit" | "kill" | "held" | "worn" | "hurt" | "eat": [actions]}` in the gear, weapon, gun attachment and food tables (`tools/tables/item_hooks.py`: which table takes which). Each of those generators rewrites `acts/GeneratedItemHooks.java`; `gen_gun_mods.py` needs `run/tacz`, so without it run `item_hooks.py`. `acts/ItemHooks` listens; an action's own damage has no attacker, so hooks cannot set each other off. A hook adds no tooltip: say it in `info` / `about` / `tip`.

## Room shapes
`tools/tables/rooms.py` (docstring): in a room `scatter`, `path`, `channel`, `pool`, `row`, `ring`, `contents(...)`; in the open `b.wall_run`, `b.fort`, `b.tent`, `b.hull`, `b.bridge`, `b.stairway`, `b.moat`, `b.decay`.

## Probe
`python3 tools/probe.py "trigger <id>" "mob <id> 30 0.3" "hit <item>" "rooms 200 frost" "guns <attachment>"` (`gametest/ProbeGameTests`): use it before writing a temporary game test. It does nothing in a normal test run. Not covered: `held` / `worn` / `eat` hooks (the dummy player is not ticked), pictures (`check_client.py`).
