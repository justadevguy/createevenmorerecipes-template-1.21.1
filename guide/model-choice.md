# Model and effort choice

Which model and effort to use for planning an update. Building follows the rules in CLAUDE.md ("Models, subagents and worktrees"): the main agent does small and medium work itself, and large updates use 2-4 subagents.

## Example updates

| Example update | Model | Effort | Why |
|---|---|---|---|
| 20 new decor blocks for an existing material (Bronze stairs, slabs, walls, pillars) | Sonnet | Low | Pure pattern copying; a generator script already exists for similar decor |
| Recipe or lang pass: tooltip rewrites, JEI info page fixes | Sonnet | Low | No design decisions |
| A Compressed / Parallel / Routed tier of an existing machine (e.g. Routed Pottery Kiln) | Sonnet | Low-Med | The tier pattern is set; mostly numbers and asset names |
| A new sheet / part storage block set, or more Sifter inputs | Sonnet | Medium | Needs care with the nugget-only and no-loop rules, but it's within one system |
| One new standalone machine (e.g. a Bronze Rope Walk, a Cast Iron Nail Header) | Sonnet | Medium | New block entity and recipe type, but fits an existing update's patterns |
| A small new update with 5-10 blocks inside one tier (e.g. "Apiary update": more honey machines on the Workshop base) | Sonnet | Low | Many features, but one system and one tier; in the effort trial Sonnet low did as well as high for half the tokens |
| More Ponder scenes or advancements for a finished update | Sonnet | Medium | Follows existing scenes; judgment is mostly about what to show |
| A new Fabrication part or Hardware use with yield math (anything near the 2.5x / 1.5x caps) | Sonnet | High | The yield math has to be right, but the generator scripts check the caps |
| A new metal or gem in the ore line | Opus | Medium | Touches the 10x cap, no-loop rules, sifting, alloy tags, advancement tags, gated metal tags and generators across systems |
| A new fluid set tier between two existing tiers (like Galvanized at 1.5) | Opus | Medium | Grading touches pumps, tanks, canisters, the Smart Pump and the Compressed tier rules |
| Anything that needs a new mixin into Create (e.g. changing how belts or deployers process) | Opus | High | Mixins crash at class load if wrong; the descriptors need care and Sable must be checked; in the effort trial Opus never missed a bug that passes every check; Sonnet 5.6 missed one in 1 of 3 runs, Sonnet 5.5 in all 3 |
| Big cross-system updates like Fluid Expansion (~55 fluids, ~40 machines, deposits, corrosion) or Maintenance (buff channels on top of Lubrication, x4 -> x6 cap) | Opus | High | Many rules, tiers and existing systems at once, and a large dependency graph for the subagents |
| A new progression gate or tier placement (e.g. a tier between Steel and Blazesteel) | Opus | High | Changes rules that every later recipe must follow |

**Rule of thumb:** if the update stays inside one system and copies existing patterns, use Sonnet at low effort (medium for a new framework); more effort did not help in either trial below. Use Opus when it changes progression rules, crosses three or more systems, or needs a mixin.

## Building after an Opus plan

1. Plan with Opus at high.
2. Make sure the plan is in the spec (`guide/systems/<update>.md`), committed, with the user's decisions in memory.
3. Run `/clear`, then switch to Sonnet: low by default, medium for a new framework, global rules (speed caps, gates) or tricky stacking logic; stages with mixins into Create on Opus high.
4. Build stage by stage, with `/clear` between stages; each stage reads its spec section and the guides' Contents blocks.
5. Optional: Opus at high for the final review of a big branch before merging into main.

## Switching mid-session

- Changing effort is safe; the new level applies from the next message. It may cost one cache miss (the history is re-read once at full price).
- Changing model always costs that, because each model has its own cache.
- So switch at natural breaks (right after `/clear`, between planning and building), and avoid flipping back and forth late in a long session.

## Effort trial (2026-12-21)

One brief ("Millwright": 3 blocks incl. a kinetic transmission and a recipe machine, 2 mixins into Create's `WaterWheelBlockEntity` and `WindmillBearingBlockEntity`), built five times on the 5.5 models and five times on 5.6, each in its own worktree; nothing was merged.

| Model + effort | Requests 5.5 -> 5.6 | Cache reads | Est. cost | Bugs that pass every check |
|---|---|---|---|---|
| Sonnet low | 48 -> 20 | 6.1M -> 2.6M | $1.64 -> $1.21 | 2 -> 0 |
| Sonnet medium | 65 -> 21 | 9.8M -> 2.9M | $2.26 -> $1.30 | 2 -> 1 |
| Sonnet high | 69 -> 27 | 11.6M -> 3.8M | $2.48 -> $1.69 | 2 -> 0 |
| Opus medium | 95 -> 26 | 14.8M -> 5.1M | $5.38 -> $3.80 | 0 -> 0 |
| Opus high | 85 -> 18 | 12.2M -> 3.0M | $4.94 -> $3.40 | 0 -> 0 |

- All ten passed the build, the full `check_all`, `check_boot` and `check_boot --sable`, and avoided both Create traps (the early return in `setFlowScoreAndUpdate`, the double boost through `lastGeneratedSpeed`). The checks cannot tell them apart.
- **Bug 1, a lookup every tick:** `WindmillBearingBlockEntity.getGeneratedSpeed` runs every tick (through `getAngularSpeed`), so a `SableCompat` lookup in it is wrong. All three Sonnet 5.5 runs and Sonnet 5.6 medium did that; the others cache the height.
- **Bug 2, total SU:** a speed bonus raises a generator's total SU (capacity is per RPM). No Sonnet 5.5 run noticed; every 5.6 run did. Sonnet 5.6 low and high kept the total; Sonnet 5.6 medium and both Opus 5.6 runs let it rise and said so, which the brief's wording allows.
- Every 5.6 run wrote temporary game tests for its features, no 5.5 run did; one caught a Drop Hammer that deleted hand-inserted items.
- Cost follows the number of requests, not the effort level. Opus high was cheaper than Opus medium on both generations.
- So: Sonnet low unless a new framework needs medium; Opus high (not medium) where a mixin touches Create internals. Sonnet 5.6 low did this mixin job for about a third of Opus high's cost, but one good run is not enough to change that rule.
- Not part of the trial: Away Factory chat 1 (a new framework, 2026-12-24) was built on Opus 5.6 low. Temporary game tests showed that its first recipe solver refused honest factories when a growth recipe was around and overcharged by-products; both were fixed in the same chat. No playtest yet.
- Caveats: one run per setting, on a loaded machine; 5.5 ran as subagents and 5.6 as headless sessions, so part of the drop in requests may be the setup.
- **Repeating it:** this section names the bugs, so trial agents must not see it. Base the worktrees on `b4d793ddf` (older than this section), start fresh headless sessions inside them, and check the transcripts afterwards.
