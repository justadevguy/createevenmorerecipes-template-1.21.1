---
name: template-kits-plan
description: "Template kits plan, 2026-12-25: 15 features in 2 chats that make custom work cheaper to build (device block entity base; connected towers/tanks and Ponder scenes)"
metadata:
  type: project
  chat_topic: TemplateKits
---

Planned 2026-12-25. Tooling only: no new in-game content, no recipes, no gates.

## User decisions
- All three templates: device block entity base, tower/tank multiblocks, Ponder for custom multiblocks. Towers and tanks stay in although no unfinished plan clearly needs them yet.
- For new content only: don't port existing machines, towers or scenes.

## Features and chats (sequential, each merged via /finish before the next)
1. **DONE 2026-12-25** **Device base (Sonnet medium, new framework):** (1) declare tanks, slots and numbers once in a base for `SmartBlockEntity` devices: save, load, sync; (2) the same for `KineticBlockEntity` devices (shared helper object, single inheritance); (3) item and fluid capabilities through `BlockKit`, using the existing `util/` handlers; (4) goggle tooltip lines; (5) comparator and Display Link readouts (`util/DisplayKit`); (6) work-cycle helper: progress, speed, redstone pause, heat and cold; (7) `check_templates` warning for hand-written versions, "Shared bases" in `guide/architecture.md`, temporary game test.
2. **DONE 2026-12-25** **Towers, tanks and Ponder (Sonnet medium):** (8) connected tank or store up to 3x3 and several blocks high, with its own `BlockEntityType`; (9) shared contents and ports; (10) safe breaking and splitting, run with Sable; (11) one table line per tank, art and lang included; (12) a custom behaviour hook for `frames_table.py` towers; (13) `scenes_table.py`: box fills in `build` and plates wider than 9; (14) layer-by-layer and highlight steps; (15) automatic scene for each new tank.

## Extras to fold in per chat
- Chat 1, verify first: what `WorkshopMachineBlockEntity`, `KitMachineBlockEntity`, `utility_alloys/AlloyProcessorBlockEntity`, `util/` handlers and the kits already cover ("Machine kit" and "Shared bases" in `guide/architecture.md`, including its "Looked at and left" list). Build only the gap, and use the base in one real or temporary device to prove it.
- Chat 2, verify first: whether Create's `ConnectivityHandler` works for a new block type as `util/ControllerLookup` users do (`python3 tools/create_src.py ConnectivityHandler`); why `scenes_table.py` caps `size` at 9; how `gen_frames.py` could take a Java class per entry.
- Both: add the new template to the `CLAUDE.md` list of tables in one short line.

## Why
Most of the cost of a large update is custom work. Processing machines, recipe towers, fixed shells and plain scenes already have templates, so these fill the gaps. A rough guess is 15-25% off custom work, new content only. Towers and tanks (8-12) are the weakest part and can be dropped from chat 2 if no plan needs them when it starts.

## As built
### Chat 1
- `util/device/`: `SmartDevice` / `KineticDevice` with `DeviceParts` (tanks, slots, `DeviceCycle`), `DeviceBlock` / `KineticDeviceBlock`, `BlockKit...device()`, one "Device" Display Link source; `tpl-device` warning. Usage: "Shared bases" in `guide/architecture.md`.
- Proven with temporary devices and a game test (capabilities, cycle, shaft, heat, comparator, reload). Not seen in a client: goggle lines, Display Link screen. No real device uses it yet.
- Not in the base: `ConnectivityHandler` (chat 2), chance results, renderers.
### Chat 2
- `util/tower/` + `tools/tables/towers_table.py` / `gen_towers.py` (8-11, 15); `FrameHook` and `"hook"` in `frames_table.py` (12); box fills, plates to 15, `layers` and `highlight` steps in `scenes_table.py` (13, 14). Tables ship empty.
- Proven with temporary entries, a game test (also with Sable) and client pictures. Not tried by hand: clicks with buckets and items, goggle lines, a moving contraption.
