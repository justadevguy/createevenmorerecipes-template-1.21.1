# Cloud sessions

Most work on this repo happens in Claude Code cloud sessions; local sessions follow the same rules with the differences in the table below. A cloud VM gets a fresh clone from GitHub: it sees what is committed and pushed, and nothing under `~/.claude/`. The VM is thrown away when idle for long: anything not pushed is lost, so commit and push at natural stops, not only at the end.

## What differs

| | Cloud (`CLAUDE_CODE_REMOTE=true`) | Local |
|---|---|---|
| Branch | the session branch, no worktree | a worktree per task |
| GitHub remote | `origin` | `fork` |
| Get the latest `main` | `tools/cloud_finish.sh --sync` | `git pull --no-rebase fork main` on `main` |
| `/finish` | `tools/finish_all.sh`: sync, build and all checks, then `tools/cloud_finish.sh`: gives the version, pushes the branch, opens a PR, waits for CI and merges it | `tools/finish_merge.sh`: merges into `main`, pushes |
| Merge into `main` | `/finish`, through the PR | `/finish` |
| Rename the chat | `mcp__claude-code-remote__set_session_title` (`get_session` gives the id) | `mcp__claude-vscode__renameSession` |
| Client check | `python3 tools/check_client.py`: loads the real client; `--world`: pictures of blocks in a world | `./gradlew runClient`, by eye |
| GitHub commands | `gh api` only (`gh pr` is refused) | any |
| Claude's memory | none: keep plans and facts in `guide/` | yes |

## A session, start to finish

1. Start it from claude.ai/code, or `claude --cloud "/chat <plan>"` in a terminal. The `SessionStart` hook runs `tools/cloud_setup.sh` (Pillow, the Maven mirror, Create's sources, TaCZ's default pack).
2. `/chat <plan>` or a plain request. Build and check with the usual tools.
3. `/finish`: commit, then `tools/finish_all.sh "<title>" <body file>`: sync, build, full checks, boot test, then `tools/cloud_finish.sh` publishes, all in one background call.
4. The script takes the next free version number, waits for CI (2 minutes, about 3-4 when code or `tools/` changed: then the game tests and generators run too, side by side) and merges the PR without asking. The local checkout then needs `git pull --no-rebase fork main`.

**Several sessions at once** each have their own VM, so they never disturb each other's files; they meet in the PRs. They merge one at a time, first come first served (the merge slot): `tools/cloud_finish.sh` puts a hidden `<!-- merge-slot ticket heartbeat -->` line in the text of its PR and waits until no open PR has an older live ticket. When its turn comes and `main` has moved, it merges `main`, compiles, reruns the full check, pushes and waits for CI by itself: once, however many sessions finish together. Each session ahead costs about 5-8 minutes of waiting; a dead session's ticket expires after 15. A branch with a copy of the script from before the slot (2026-12-24) and a local `finish_merge.sh` do not wait in the line; when one gets in between, the script goes round again. It stops only on a real conflict or a red check. Resolve conflicts yourself; ask the user only if there is no telling how. `en_us.json` and the tag files merge by key on their own (`tools/merge_json.py`, a git merge driver), and so do the generator manifests and `Generated*.java`: `cloud_finish.sh --sync` then reruns the table generators (`tools/regen_merged.py`) and commits the result. Hand-edited tables can still conflict; after resolving, run `--sync` again (or `finish_all.sh`). Regenerate other generated files instead of merging them by hand.

## Checks and their cost (4 cores, 16 GB; measured 2026-12-22)

| Command | Time |
|---|---|
| first build, empty caches | 4 min 17 s |
| `build_quiet.py compileJava`, warm Gradle caches, no `build/` | 12 s |
| `build_quiet.py build`, warm | 20-30 s |
| `check_all.py --fast` | about 26 s |
| full `check_all.py` (`check_generated.py` is most of it; per check: `check_times.py`) | about 45 s |
| `check_boot.py` | about 46 s, 80 s the first time |
| `precommit.py --check --boot`: both at once | about 65 s (74 s with `--serial`) |
| `check_client.py` | about 1-2 min |

Build before the first full check of a session: `check_mixins` reads Minecraft's classes from `build/moddev`. Don't run `check_boot.py` and `check_client.py` at the same time (both use `run/`). `precommit.py --check --boot` overlaps the full check and the game run by itself, but only after a first game run in this clone: that run writes TaCZ's files, which some generators read. `--serial` turns it off.

`check_client.py` starts the client on a virtual screen with software OpenGL, waits for the title screen, saves `build/client.png` and greps the log. It finds missing models, bad blockstates, broken client mixins and shader errors. With `--world changed` (or a regex over ids) it also opens a flat world, places the blocks and saves pictures in `build/shots/`: look at them. Running machines, multiblocks, GUIs, JEI and Ponder are still "not seen in game" and belong in the report.

## The environment (claude.ai/code, environment settings)

Java 21 and Gradle are preinstalled. **Setup script** (runs before Claude starts, from the folder above the clone):

```bash
if [ -f createevenmorerecipes-template-1.21.1/tools/cloud_setup.sh ]; then
  bash createevenmorerecipes-template-1.21.1/tools/cloud_setup.sh --warm || true
fi
```

It downloads all dependencies and compiles once. Without it everything still works, but the first build of each session takes over 4 minutes.

**Network:** Full access, or keep the default package-manager access on and add these under Allowed domains (enough for the build, the game tests and the client):

```
maven.neoforged.net
maven.parchmentmc.org
libraries.minecraft.net
piston-meta.mojang.com
piston-data.mojang.com
resources.download.minecraft.net
maven.createmod.net
mvn.devos.one
maven.blamejared.com
cursemaven.com
www.cursemaven.com
mediafilez.forgecdn.net
edge.forgecdn.net
maven.ryanhcode.dev
```

## Slow or failing downloads

- `429 Too Many Requests` from `repo.maven.apache.org` (also behind `plugins.gradle.org`): Maven Central limits the shared cloud addresses. `tools/cloud/mirror.init.gradle`, which the hook copies to `~/.gradle/init.d/`, asks Google's mirror first. If it still happens, check that the file is there, then rerun the build.
- "refusing to merge unrelated histories", or a `git log` that ends too early: the clone is shallow. `tools/cloud_finish.sh --sync` fetches the rest (about 11 s), or `git fetch --unshallow origin`.
- "Host not in allowlist": the network settings above.

## Move a session

`claude --teleport` (clean working tree) brings a cloud session into your terminal. It is a copy: later local work does not go back to the cloud session.
