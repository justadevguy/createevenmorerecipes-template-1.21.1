---
name: playtest
description: Make a short in-game checklist of what changed since the last playtest, then fix what the user reports back from the game. Use when the user types /playtest, asks what to test or check in game, or sends playtest results or screenshots for a checklist made with it.
---

Argument (optional): a system, a plan chat, a version or a commit range. With none, cover everything since the last playtest.

The user plays; you write the checklist and fix what fails. Never mark an item passed unless the user said so.

## 1. Find what changed (one batch)

- Read `guide/playtested.md` if it exists: the last tested commit and the items still open.
- `git fetch origin main`, then `git log --no-merges --format='%h %s' <last tested>..origin/main`. With no record, take the last 10 such commits and say that older work is not covered.
- `git diff --stat <last tested>..origin/main -- src/main/java` shows what moved. For what a feature should do, read its guide section (`guide_find.py`, then `guide_section.py`), not the code.

## 2. Write the checklist

Only things a person has to see or do in game. Leave out what `check_all.py`, `check_boot.py` and `check_client.py` already cover (recipes parse, tags, loot, lang keys, server boot, the client starting, missing models). In a cloud session run `check_client.py --world changed` first (or `--world '<ids>'`), look at the pictures and fix what is wrong, so the user does not play to find it. A good picture is not a passed item, but still blocks that look right need no line of their own.

- Group by system, riskiest first: new renderers and Flywheel visuals, mixins, moving or connected blocks, screens, then JEI and Ponder, then plain items.
- One line per item: **what to do -> what should happen**, with the exact block names (`lang_find.py`) and the numbers from the guide.
- For a renderer or visual, say to check it with Flywheel on and off (`/flywheel backend off`); also the block in hand, in the inventory and in JEI (`guide/testing.md` "Client-side manual checklist").
- Sable items only when a mixin or a position check changed: `./gradlew runClient -Pwith_sable=true`.
- Number the items so the user can answer "3 fails, 7 looks wrong". Aim for 20 or fewer; say what was left for a later round.

Put the checklist in the reply, after how to get the build (on their own computer):

```bash
git pull --no-rebase fork main
```

```bash
./gradlew runClient
```

If the work to test is not merged yet, give the commands to fetch and check out its branch instead.

## 3. Handle the results

- For each failure: ask for a screenshot or `run/logs/latest.log` lines only if the report is not enough to find the cause. Screenshots are never committed.
- Fix the root cause, then look for the same fault in sibling blocks and tiers. A visual fix stays "not seen in game" until the user confirms it: put it first on the next checklist.
- Update `guide/playtested.md`, also when everything passed: the line `Last tested: v<version> (<commit>)` exactly like that (`tools/cloud_finish.sh` counts the versions since it), then one line per item still open (failed, fixed but unconfirmed, or skipped). Remove items once confirmed. The repo is public: no personal details or local paths.
- Close with `/finish`.
