---
name: away-factory-plan
description: "Away Factory plan, 2026-12-24: 18 features in 3 chats (Factory Ledger measures a factory while loaded and pays its production out of real inputs after its chunks were unloaded; cheat-resistant by design)"
metadata:
  type: project
  chat_topic: AwayFactory
---

Planned 2026-12-24. Create's machines and logistics freeze in unloaded chunks. A Factory Ledger measures a factory's input and output storage while it is loaded and, on return, applies that to the time away. It never simulates single machines, belts or packages. Add a guide `guide/systems/away-factory.md` in chat 1 and a section per chat.

**User decisions (2026-12-24):**
- In-game time only, while the player is elsewhere in the world: never while the game is closed, no wall clock. On a server it counts only while the owner (who placed the Ledger) is online.
- As cheat-resistant as possible: the rules below are the core of the update, not polish.
- Factories without inputs: only an allowed list of renewables (cobblestone, logs, crops, ...) at a low fixed cap per hour that measuring cannot raise; never metals or gems.
- Balanced payout: 50% speed for up to 2 h per trip at the first tier, up to 75% for up to 8 h at the best tier. Always worse than keeping the factory loaded.
- Model and effort (changed 2026-12-24): chat 1 on Opus low, chats 2-3 on Sonnet low. Opus low was not in the effort trial (`guide/model-choice.md`): note there how chat 1 went.

## Features and chats (sequential, each merged before the next; model + effort are suggestions)
1. **Core (Opus low; medium only if recipe checking or safe payout proves difficult; a mixin into Create internals goes to Opus high):** (1) Factory Ledger, Brass tier; (2) Input Dock; (3) Output Dock; (4) linking tool with area outline; (5) measuring; (6) recipe checking; (7) owner-online clock and safe payout. DONE 2026-12-24 (notes: `guide/systems/away-factory.md`; the clock counts per Ledger, not per owner, so that half-loaded time is left out).
2. **Content (Sonnet low):** (8) Steel Ledger; (9) Titanium Ledger; (10) Fluid Docks; (11) fuel use (fuel is an input like any other); (12) renewables list and Harvest Dock; (13) factory-to-factory links at average rates (no simulated packages). DONE 2026-12-24 (notes: `guide/systems/away-factory.md`; a freight link passes on what the supplier was paid, through a saved buffer).
3. DONE 2026-12-24. **Polish (Sonnet low):** (14) "While you were away" report; (15) Display Source and comparator output; (16) time and efficiency upgrades; (17) server config; (18) Ponder, JEI pages, advancements. Also guide, Sable run and performance check.

## Anti-cheat rules (chat 1 builds them, later chats must keep them)
- **Recipes decide what, measuring only how fast.** Each output must be reachable from the docked inputs through real recipes. Yield = the lower of the measured one and the recipes' expected yield (chance outputs at their average). An output no recipe explains pays nothing.
- **Speed:** the slowest of several measuring windows, also capped by the machines present. Known remaining hole: hand-feeding may inflate the speed a little, which only uses up the player's own inputs faster.
- **Machine check:** store the machines (type, count) and their RPM with the measurement; compare on return, before paying. Changed: no payout until measured again.
- **Real storage only:** inputs and fuel are removed from the docked storage, outputs must fit. Out of inputs or full: production stops there. Pay whole cycles; remove inputs before adding outputs.
- **Clock:** a per-owner counter of online ticks, saved with the world. Never `System.currentTimeMillis`, never day time (`/time set` and sleep change it). `/tick sprint` is an operator command and accepted.
- **Time away** counts only while no chunk of the factory is ticking, so a half-loaded factory is never paid as well as run.
- **No double pay:** a storage belongs to one Ledger (check the whole vault, not the clicked block). The dock keeps its last paid time in its own block entity, beside the storage it pays; a dock that was moved, copied or placed from a schematic starts unlinked and unmeasured.
- **Mod rules stay:** 10x ore cap, no metal loops, sifting pays nuggets only, Blazesteel and Cryosteel gates (`guide/rules.md`).

## VERIFY before building
- How to read each machine's recipe time at an RPM (Create's and our Workshop machines); if there is no common way, cap by a table per machine type.
- Recipe tracing: bounded depth, done once per measurement (never per tick or on chunk load), cached, cleared on datapack reload. Must handle Sequenced Assembly and containers.
- Payout timing: on the first ticks after every chunk of the factory ticks again, not while chunks load; what happens after a crash between two saves.
- Server hook for a ticking chunk: `ServerLevel.shouldTickBlocksAt(long)` (seen in the 1.21.1 source).
- Sable: whether docks can work on moving structures. If not, Ledgers refuse to work there.
- Create facts found while planning (6.0.11): links leave the network when unloaded; a normal Factory Gauge waits while any link on its network is unloaded; trains serve unloaded postboxes through an 18-slot `offlineBuffer`, so a postbox used as a docked storage needs its own test for double pay.

## Extras to fold in per chat
- Recipes, JEI info, lang, guide notes and goggles (state, measured rate, why it does not pay) with each block; Ponder waits for chat 3.
- Gates: Brass tier needs a Precision Mechanism; Steel and Titanium a Thermal Mechanism and `gated/` metal tags. Upgrades never exceed 75% or 8 h.
- Performance: no per-tick area scans; docks watch inventory changes (see `util/ItemWatcher`); payout is one calculation, not a loop over ticks.
- Temporary game tests for each cheat in chat 1: fake output, dismantled machine, changed RPM, two Ledgers on one vault, full output, missing input, half-loaded factory, save and reload.
- Several other plans are unfinished: run one chat at a time to avoid conflicts in shared files.

## Why
Distant factories do nothing today unless they are chunk-loaded. This makes them worth building without the server cost of loading them, and because recipes and real inputs limit every payout, it adds no free items.
