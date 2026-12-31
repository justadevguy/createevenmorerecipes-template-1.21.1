#!/usr/bin/env python3
"""Starts the real client without a screen (Xvfb, software OpenGL), waits for the title screen, takes a screenshot, stops it and
greps the log. With --world it then opens a world and takes pictures of blocks. For cloud sessions; also works on any Linux machine
with Xvfb. Standard library only.

Usage (repo root):  python3 tools/check_client.py [--sable] [--timeout SECONDS] [--shot PATH] [--no-warn] [--grep REGEX [-m N] [-C N]]
                                                      [--world changed|REGEX [--max N] [--flywheel-off]]

What it adds to check_boot.py (a server): client setup, renderer and client mixins, every blockstate, model, texture atlas and
shader. About 1-2 minutes. Needs a finished build first in a new clone (`python3 tools/build_quiet.py`).
    --sable       adds -Pwith_sable=true
    --timeout     give up after this many seconds (default 400)
    --shot PATH   where the screenshot goes (default build/client.png)
    --world WHAT  also place blocks in a new flat world and save pictures (gametest/WorldShots): build/shots/blocks-NN.png, 12 blocks
                  each, and icons-NN.png, 32 item icons each. The output says which block is where. WHAT is `changed` (blocks and
                  items whose blockstate, model or texture differs from origin/main) or a regex over ids. After a change that is
                  only in Java (a renderer, a visual) give the ids as a regex. Look at the pictures with Read
    --max N       with --world: at most this many blocks, and as many items (default 48)
    --mobs REGEX  pictures of our mobs whose id matches, five to a picture (build/shots/scene-NN.png)
    --structures REGEX  three pictures of each matching structure or trial/<room>: outside, upper half off, cut to head height
    --flywheel-off  with --world: the block pictures a second time with Flywheel off (blocks-flywheel-off-NN.png): the renderers
    --grep REGEX  print matching log lines afterwards (as in check_log.py)

Errors:
  client-fail     the client crashed or exited before its resources were loaded
  client-timeout  the resources were not loaded in time (stopped)
  client-setup    no Xvfb, or it did not start
  client-ponder   --world: a scene of tools/tables/ponder_table.py fails or never ends
  client-shots    --world: nothing matched, or the pictures were not all taken
Warnings:
  client-shot-gone  --world: a block did not stay where it was placed (it needs a wall or a neighbour), so no picture shows it
Plus every log-* finding of check_log.py.

Not seen without --world: anything inside a world. A pass means "the client loads and every model resolves", not "it looks right".
Not seen with --world: running machines, multiblocks, other block states than the default, contraptions, GUIs, JEI, Ponder. Those stay
"not seen in game", and so does every block whose picture nobody looked at.
"""

import os
import json
import re
import shutil
import signal
import subprocess
import sys
import threading
import time
from pathlib import Path

from _check_common import ASSETS, MOD, ROOT, cli, rel

NAME = "check_client"
PREFIXES = ("client-", "log-")  # finding ids this check emits (stale-allowlist detection)
LOADED = "textures/atlas/gui.png-atlas"  # the last atlas: every model and texture has been read
QUIET = 12  # seconds without a new log line after LOADED: the reload is over and the title screen is up


def _arg(argv, flag, default):
    return argv[argv.index(flag) + 1] if flag in argv else default


def _start_xvfb():
    """(process, ":N") of a new virtual screen; Xvfb picks a free number itself."""
    proc = subprocess.Popen(["Xvfb", "-displayfd", "1", "-screen", "0", "1280x720x24", "-nolisten", "tcp"],
                            stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True)
    number = proc.stdout.readline().strip()
    return proc, (":" + number if number else None)


def _stop(proc, seconds=20):
    """End a process group we started: politely first, so that Gradle takes the game down with it."""
    for sig in (signal.SIGINT, signal.SIGKILL):
        if proc.poll() is not None:
            return
        try:
            os.killpg(proc.pid, sig)
            proc.wait(timeout=seconds)
        except (ProcessLookupError, subprocess.TimeoutExpired):
            pass


def _changed_ids():
    """(block ids, item ids) whose blockstate or item model is, or uses, a file that differs from origin/main."""
    def git(*args):
        return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True).stdout.splitlines()

    names = git("diff", "--name-only", "origin/main", "--", str(ASSETS)) + git("ls-files", "-o", "--exclude-standard", "--", str(ASSETS))
    base = rel(ASSETS) + "/"
    hot = set()  # "block/x" for models and textures, "blockstates/x" for blockstates
    for name in names:
        kind, _, rest = name[len(base):].partition("/")
        stem = rest.split(".")[0]
        if kind == "blockstates":
            hot.add("blockstates/" + stem)
        elif kind == "models":
            hot.add("model:" + stem)
        elif kind == "textures":
            hot.add("texture:" + stem)
    uses = {}
    ref = re.compile(r'"%s:((?:block|item)/[^"]+)"' % MOD)
    for path in (ASSETS / "models").rglob("*.json"):
        uses["model:" + path.relative_to(ASSETS / "models").as_posix()[:-5]] = ref.findall(path.read_text())
    for path in (ASSETS / "blockstates").glob("*.json"):
        uses["blockstates/" + path.stem] = ref.findall(path.read_text())
    grew = True
    while grew:
        more = {k for k, refs in uses.items() if k not in hot and any("model:" + r in hot or "texture:" + r in hot for r in refs)}
        hot |= more
        grew = bool(more)
    return ({k[12:] for k in hot if k.startswith("blockstates/")}, {k[11:] for k in hot if k.startswith("model:item/")})


def _mob_ids():
    lang = json.loads((ASSETS / "lang/en_us.json").read_text(encoding="utf-8"))
    skip = ("sapper_charge", "mob_lob")
    return [k.split(".")[2] for k in lang if k.startswith("entity.%s." % MOD) and k.count(".") == 2 and k.split(".")[2] not in skip]


def _structure_ids():
    data = ROOT / "src/main/resources/data" / MOD
    return [p.stem for p in (data / "worldgen/structure").glob("*.json")] + \
        ["trial/" + p.stem for p in (data / "structure/trial").glob("*.nbt")]


def _matching(argv, flag, ids):
    regex = _arg(argv, flag, "")
    found = sorted(i for i in ids if re.search(regex, i)) if regex else []
    if regex and not found:
        raise SystemExit("%s %s matches nothing of: %s" % (flag, regex, ", ".join(sorted(ids))))
    return found


def _write_shot_list(argv):
    """Write the list WorldShots reads; returns (list file, blocks, items)."""
    mobs, structures = _matching(argv, "--mobs", _mob_ids()), _matching(argv, "--structures", _structure_ids())
    what, most = _arg(argv, "--world", "none" if mobs or structures else "changed"), int(_arg(argv, "--max", 48))
    all_blocks = {p.stem for p in (ASSETS / "blockstates").glob("*.json")}
    all_items = {p.stem for p in (ASSETS / "models/item").glob("*.json")}
    if what == "none":
        blocks, items = set(), set()
    elif what == "changed":
        blocks, items = _changed_ids()
        blocks |= items & all_blocks  # a block drawn by its renderer: only its item model names the textures
    else:
        blocks, items = ({i for i in ids if re.search(what, i)} for ids in (all_blocks, all_items))
    blocks, items = sorted(blocks & all_blocks), sorted(items & all_items)
    for kind, ids in (("blocks", blocks), ("items", items)):
        if len(ids) > most:
            print("%d %s match, taking the first %d (--max); left out: %s ..." % (len(ids), kind, most, ", ".join(ids[most:most + 8])))
    blocks, items = blocks[:most], items[:most]
    folder = ROOT / "build/shots"
    folder.mkdir(parents=True, exist_ok=True)
    for old in folder.glob("*.png"):
        old.unlink()
    shutil.rmtree(ROOT / "run/saves/createevenmorerecipes_shots", ignore_errors=True)  # WorldShots.WORLD, made by the last run
    path = folder / "list.txt"
    path.write_text("".join("block %s:%s\n" % (MOD, b) for b in blocks) + "".join("item %s:%s\n" % (MOD, i) for i in items)
                    + "".join("mob %s:%s\n" % (MOD, m) for m in mobs) + "".join("structure %s:%s\n" % (MOD, s) for s in structures)
                    + ("flywheel_off\n" if "--flywheel-off" in argv else ""))
    scenes = ["mobs %s (left to right)" % ", ".join(mobs[i:i + 5]) for i in range(0, len(mobs), 5)]
    scenes += ["%s: %s" % (s, view) for s in structures for view in ("outside", "upper half off", "cut to head height")]
    return path, blocks, items, scenes


def _report_shots(ctx, lines, blocks, items):
    text = "\n".join(lines)
    gone = set(re.findall(r"SHOTS block-gone %s:(\S+)" % MOD, text))
    unknown = set(re.findall(r"SHOTS unknown (block|item) %s:(\S+)" % MOD, text))
    if "SHOTS DONE" not in text or "SHOTS FAILED" in text:
        why = [l for l in lines if "SHOTS FAILED" in l] or lines[-3:]
        ctx.error("client-shots", "the pictures were not all taken: %s" % " | ".join(why)[:400])
    for scene in sorted(set(re.findall(r"SHOTS ponder-fail (\S+)", text))):
        ctx.error("client-ponder", "the Ponder scene of %s does not play to its end (see the log)" % scene, key=scene)
    played = re.findall(r"SHOTS ponder (\S+) (\d+) ticks", text)
    if played:
        print("%d table Ponder scenes played (tools/tables/ponder_table.py); changed ones: build/shots/ponder-NN.png" % len(played))
    for block in sorted(gone):
        ctx.warn("client-shot-gone", "%s did not stay in place: not in any picture" % block, key=block)
    for name, kind, ids, across, size in (("blocks", "block", blocks, 4, 12), ("icons", "item", items, 8, 32)):
        ids = [i for i in ids if (kind, i) not in unknown]
        for page in range(0, len(ids), size):
            shot = ROOT / "build/shots" / ("%s-%02d.png" % (name, page // size + 1))
            print("%s%s (rows from the top, left to right)" % (rel(shot), "" if shot.exists() else " MISSING"))
            for row in range(page, min(page + size, len(ids)), across):
                print("    " + " | ".join(i + (" (gone)" if i in gone else "") for i in ids[row:min(row + across, page + size)]))


def run(ctx):
    argv = sys.argv[1:]
    world = bool({"--world", "--mobs", "--structures"} & set(argv))
    scenes = []
    timeout = int(_arg(argv, "--timeout", 600 if world else 400))
    shots = blocks = items = None
    if world:
        shots, blocks, items, scenes = _write_shot_list(argv)
        if not blocks and not items and not scenes and _arg(argv, "--world", "changed") == "changed":
            print("no block or item looks different from origin/main: only loading the client (Java changed? --world REGEX)")
            world = False
        elif not blocks and not items and not scenes:
            ctx.error("client-shots", "--world %s matches no block or item" % _arg(argv, "--world", "changed"))
            return
    shot = Path(_arg(argv, "--shot", ROOT / "build" / "client.png"))
    if not shutil.which("Xvfb"):
        ctx.error("client-setup", "Xvfb is not installed (Linux only: apt-get install xvfb; on a Mac use ./gradlew runClient)")
        return
    screen, display = _start_xvfb()
    if not display:
        ctx.error("client-setup", "Xvfb did not start")
        return
    # --no-daemon: the game is then below our own process group, and stopping it cannot touch another build's daemon.
    cmd = [str(ROOT / "gradlew"), "runClient", "--console=plain", "--no-daemon"] + (["-Pwith_sable=true"] if "--sable" in argv else [])
    if world:
        cmd.append("-Pshots=%s" % shots)
    print("running: %s on display %s (timeout %ds)" % (" ".join(cmd[1:]), display, timeout))
    started = time.time()
    proc = subprocess.Popen(cmd, cwd=ROOT, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True,
                            errors="replace", start_new_session=True, env=dict(os.environ, DISPLAY=display, LIBGL_ALWAYS_SOFTWARE="1"))
    lines, last, loaded, pictured = [], [started], threading.Event(), threading.Event()

    def pump():
        for line in proc.stdout:
            lines.append(line.rstrip("\n"))
            last[0] = time.time()
            if LOADED in line:
                loaded.set()
            if "SHOTS DONE" in line:
                pictured.set()

    reader = threading.Thread(target=pump, daemon=True)
    reader.start()
    ready = False
    try:
        while proc.poll() is None and time.time() - started < timeout:
            if pictured.is_set() if world else loaded.is_set() and time.time() - last[0] > QUIET:
                ready = True
                break
            time.sleep(0.5)
        exit_code = proc.poll()
        if ready and not world and shutil.which("import"):
            shot.parent.mkdir(parents=True, exist_ok=True)
            took = subprocess.run(["import", "-display", display, "-window", "root", str(shot)], capture_output=True, timeout=30)
            print("screenshot: %s" % (rel(shot) if took.returncode == 0 else "failed"))
    finally:
        _stop(proc)
        screen.terminate()
        screen.wait(timeout=10)
    reader.join(timeout=10)

    if ready:
        print("client %s in %.0fs and was stopped" % ("took its pictures" if world else "loaded its resources", time.time() - started))
    elif exit_code is not None:
        tail = [l for l in lines if re.search(r"error|exception|crash|what went wrong", l, re.I)][-4:] or lines[-4:]
        ctx.error("client-fail", "the client exited early (%s): %s" % (exit_code, " | ".join(tail)[:600]))
    else:
        ctx.error("client-timeout", "not loaded after %ds; last lines: %s" % (timeout, " | ".join(lines[-3:])[:400]))
    if world:
        _report_shots(ctx, lines, blocks, items)
        text = "\n".join(lines)
        for failed in re.findall(r"SHOTS (?:structure-fail|unknown mob) (\S+)", text):
            ctx.error("client-shots", "%s could not be placed for its picture" % failed)
        for n, what_is in enumerate(scenes):
            shot_file = ROOT / "build/shots" / ("scene-%02d.png" % (n + 1))
            print("%s%s: %s" % (rel(shot_file), "" if shot_file.exists() else " MISSING", what_is))
    import check_log
    check_log.run(ctx)


if __name__ == "__main__":
    code = cli(NAME, run)
    if "--grep" in sys.argv:
        import check_log
        check_log.grep_log()
    sys.exit(code)
