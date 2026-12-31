"""Every scene of ponder_table.py plus one per machine of machines_table.py, with the defaults filled in (used by gen_machine_ponder.py
and tools/ponder/generated_machines.py)."""

import sys
from pathlib import Path

sys.path[:0] = [str(Path(__file__).resolve().parent)]
from generators_table import GENERATORS  # noqa: E402
from machines_table import MACHINES  # noqa: E402
from ponder_table import SCENES  # noqa: E402
import ponder_tables  # noqa: E402
from sensors_table import SENSORS  # noqa: E402
from scenes_table import SCENES as STEPS  # noqa: E402
from tables_common import dishes  # noqa: E402
from towers_table import TOWERS  # noqa: E402

KEYS = {"id", "title", "intro", "stress", "item", "result", "fluid", "fluid_result", "extra", "compressed", "second_fluid", "heat", "cold"}


def first(specs, fluid):
    return next((s for s in specs if isinstance(s, tuple) == fluid), None)


def of_machine(m):
    name = m.get("name") or " ".join(w.capitalize() for w in m["id"].split("_"))
    lines = m["recipes"] or dishes(m["type"][0])
    _, ins, outs, *_ = lines[0]
    fluids = [i for i in ins if isinstance(i, tuple)]
    heat = ".withHeat()" in m["layout"]
    ultra = heat and any(line[3].get("heat") == "ultra" for line in lines[:1] if len(line) > 3)
    return {"id": m["id"], "title": "%s with the %s" % (m["type"][1], name), "intro": "The %s: %s It is powered by a shaft from %s."
            % (name, m["info"], "above" if heat else "below"), "stress": m["stress"], "item": first(ins, False), "result": first(outs, False),
            "fluid": first(ins, True), "fluid_result": first(outs, True), "heat": "ultra" if ultra else heat, "cold": ".withCold()" in m["layout"],
            "second_fluid": fluids[1] if len(fluids) > 1 else None, **(m.get("ponder") or {})}


def of_engine(e):
    name = e.get("name") or " ".join(w.capitalize() for w in e["id"].split("_"))
    fuels = e["fuel"] if isinstance(e["fuel"], list) else [e["fuel"]]
    items = [f[0] for f in fuels if isinstance(f, tuple) and f[0] != "fluid"]
    item = next(("minecraft:coal" if i == "any" else i for i in items if not i.startswith("#")), "minecraft:coal" if "#minecraft:coals" in items else None)
    fluid = next((f[1] for f in fuels if isinstance(f, tuple) and f[0] == "fluid" and not f[1].startswith("#")), None)
    return {"id": e["id"], "title": "Making power with the %s" % name, "name": name, "info": e["info"], "rpm": e["rpm"], "su": e["su"],
            "item": item, "fluid": fluid, "free": next((f for f in fuels if isinstance(f, str)), None),
            "exhaust": e["exhaust"][0] if "exhaust" in e else None, "ash": e["ash"][0] if "ash" in e else None}


def all_engines():
    return [of_engine(e) for e in GENERATORS if e.get("ponder", True)]


ACTS = {"show": (1, 2), "hide": (1, 2), "text": (2, 3), "wait": (1, 1), "spin": (2, 2), "click": (2, 3), "set": (2, 2), "swap": (2, 3),
        "tank": (2, 2), "drop": (2, 2), "signal": (1, 1),
        "layers": (1, 2), "highlight": (1, 3)}


def of_tower(e):
    """The automatic scene of a tank or store of towers_table.py: it grows layer by layer."""
    wide, high = min(e["size"][0], 3), min(e["size"][1], 4)
    low = 1 if wide > 1 else 2
    build = {}
    for y in range(1, high + 1):
        part = "single" if high == 1 else "bottom" if y == 1 else "top" if y == high else "middle"
        build[((low, y, low), (low + wide - 1, y, low + wide - 1))] = (e["id"], {"part": part})
    whole = ((low, 1, low), (low + wide - 1, high, low + wide - 1))
    name = e.get("name", e["id"].replace("_", " ").title())
    front = (low, 1, low)
    steps = [("layers", whole), ("wait", 10), ("text", front, "Equal %s blocks join into one, up to %dx%d and %d high." % (
        name, e["size"][0], e["size"][0], e["size"][1])), ("highlight", whole, "green", "Every block shows the same contents, and pipes or funnels reach them on any face.")]
    return {"id": e["id"], "title": "Building a " + name, "for": [e["id"]], "build": build, "steps": steps}


def filled(build):
    """`build` with every ((corner), (corner)) key written out as its cells."""
    out = {}
    for at, what in build.items():
        if isinstance(at[0], tuple):
            for x in range(at[0][0], at[1][0] + 1):
                for y in range(at[0][1], at[1][1] + 1):
                    for z in range(at[0][2], at[1][2] + 1):
                        out[(x, y, z)] = what
        else:
            out[at] = what
    return out


def all_steps():
    """The entries of scenes_table.py, checked."""
    entries = STEPS + [of_tower(t) for t in TOWERS if t.get("ponder", True)] + ponder_tables.scenes({i for e in STEPS for i in e["for"]})
    for e in entries:
        uid = e.get("id")
        if not {"id", "title", "for", "build", "steps"} <= set(e) or set(e) - {"id", "title", "for", "build", "steps", "size"}:
            sys.exit("%s: a scene has id, title, for, build, steps and maybe size (tools/tables/scenes_table.py)" % uid)
        size = e.setdefault("size", 5)
        if not 3 <= size <= 15:
            sys.exit("%s: size is 3 to 15" % uid)
        e["build"] = filled(e["build"])
        for at in e["build"]:
            if not (0 <= at[0] < size and 0 <= at[1] < 12 and 0 <= at[2] < size):
                sys.exit("%s: %s is outside the plate" % (uid, at))
        for kind, *args in e["steps"]:
            if kind not in ACTS or not ACTS[kind][0] <= len(args) <= ACTS[kind][1]:
                sys.exit("%s: bad step %r" % (uid, (kind, *args)))
            if kind in ("click", "set", "swap", "tank") and args[0] not in e["build"]:
                sys.exit("%s: %r works on %s, where nothing is built" % (uid, kind, args[0]))
    ids = [e["id"] for e in entries] + [s["id"] for s in SCENES] + [m["id"] for m in MACHINES] + [e["id"] for e in GENERATORS] + [e["id"] for e in SENSORS]
    if len(set(ids)) != len(ids):
        sys.exit("two Ponder scenes with one id: %s" % sorted({i for i in ids if ids.count(i) > 1}))
    return entries


def all_scenes():
    scenes = list(SCENES) + [of_machine(m) for m in MACHINES if m.get("ponder") is not False]
    for s in scenes:
        if set(s) - KEYS or not {"id", "title", "intro", "stress"} <= set(s):
            sys.exit("%s: a Ponder entry has the keys of tools/tables/ponder_table.py" % s.get("id"))
        for key in ("item", "result", "fluid", "second_fluid", "fluid_result"):
            spec = s.setdefault(key, None)
            if key.endswith("result") and "#" in str(spec[0] if isinstance(spec, tuple) else spec):
                sys.exit("%s: a result is no tag (%r): set \"%s\" (\"ponder\": {...} in machines_table.py)" % (s["id"], spec, key))
    ids = [s["id"] for s in scenes]
    if len(set(ids)) != len(ids):
        sys.exit("two Ponder entries for one machine: %s" % sorted(i for i in ids if ids.count(i) > 1))
    return scenes
