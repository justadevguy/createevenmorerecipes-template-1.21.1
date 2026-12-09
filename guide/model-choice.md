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
| A small new update with 5-10 blocks inside one tier (e.g. "Apiary update": more honey machines on the Workshop base) | Sonnet | High | Many features, but one system and one tier; high effort covers the extras list and the subagent split |
| More Ponder scenes or advancements for a finished update | Sonnet | Medium | Follows existing scenes; judgment is mostly about what to show |
| A new Fabrication part or Hardware use with yield math (anything near the 2.5x / 1.5x caps) | Sonnet | High | The yield math has to be right, but the generator scripts check the caps |
| A new metal or gem in the ore line | Opus | Medium | Touches the 10x cap, no-loop rules, sifting, alloy tags, advancement tags, gated metal tags and generators across systems |
| A new fluid set tier between two existing tiers (like Galvanized at 1.5) | Opus | Medium | Grading touches pumps, tanks, canisters, the Smart Pump and the Compressed tier rules |
| Anything that needs a new mixin into Create (e.g. changing how belts or deployers process) | Opus | High | Mixins crash at class load if wrong; the descriptors need care and Sable must be checked |
| Big cross-system updates like Fluid Expansion (~55 fluids, ~40 machines, deposits, corrosion) or Maintenance (buff channels on top of Lubrication, x4 -> x6 cap) | Opus | High | Many rules, tiers and existing systems at once, and a large dependency graph for the subagents |
| A new progression gate or tier placement (e.g. a tier between Steel and Blazesteel) | Opus | High | Changes rules that every later recipe must follow |

**Rule of thumb:** if the update stays inside one system and copies existing patterns, use Sonnet, with more effort as the feature count grows. Use Opus when it changes progression rules, crosses three or more systems, or needs a mixin.

## Building after an Opus plan

1. Plan with Opus at high.
2. Make sure the plan is in the spec (`guide/systems/<update>.md`), committed, with the user's decisions in memory.
3. Run `/clear`, then switch to Sonnet: medium by default, high for stages with mixins, global rules (speed caps, gates) or tricky stacking logic.
4. Build stage by stage, with `/clear` between stages; each stage reads its spec section and the guides' Contents blocks.
5. Optional: Opus at high for the final review of a big branch before merging into main.

## Switching mid-session

- Changing effort is safe; the new level applies from the next message. It may cost one cache miss (the history is re-read once at full price).
- Changing model always costs that, because each model has its own cache.
- So switch at natural breaks (right after `/clear`, between planning and building), and avoid flipping back and forth late in a long session.
