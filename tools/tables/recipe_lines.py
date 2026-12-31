"""Recipe lines shared by recipes_table.py and fluids_table.py: expand() turns bulk entries into plain lines, write() writes one line.
The format is in the docstring of recipes_table.py."""

import itertools
import re
import sys

from tables_common import g, inputs, one, parse, results

# Create's own recipe types; any other bare kind is one of ours ("chem_mixing", a machine table type, ...)
CREATE = {"milling", "crushing", "mixing", "compacting", "pressing", "cutting", "filling", "emptying", "splashing", "haunting", "deploying",
          "item_application", "sandpaper_polishing"}
COOKING = {"smelting": 200, "blasting": 100, "smoking": 100, "campfire_cooking": 600}
EXTRA = {"time", "heat", "xp", "fields", "if", "if_tag"}

COLOURS = ("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown",
           "green", "red", "black")
WOODS = tuple({"wood": w, "log": log} for w, log in (
    *((w, w + "_log") for w in ("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry")),
    ("bamboo", "bamboo_block"), ("crimson", "crimson_stem"), ("warped", "warped_stem")))


def fill(value, row):
    """`value` with every {name} in its strings (keys too) replaced from `row`."""
    if isinstance(value, str):
        def put(m):
            if m.group(1) not in row:
                sys.exit("%r: {%s} is not in \"for\" (%s)" % (value, m.group(1), ", ".join(row)))
            return str(row[m.group(1)])
        out = re.sub(r"\{(\w+)\}", put, value)
        # "{amount}" alone keeps its type, so an amount or a time can differ per row
        return row[value[1:-1]] if re.fullmatch(r"\{\w+\}", value) else out
    if isinstance(value, dict):
        return {fill(k, row): fill(v, row) for k, v in value.items()}
    if isinstance(value, (list, tuple)):
        return type(value)(fill(v, row) for v in value)
    return value


def rows_of(spec):
    """{"m": [..], "n": [..]} = every combination; [{"m": .., "n": ..}, ...] = these rows only."""
    if isinstance(spec, dict):
        return [dict(zip(spec, values)) for values in itertools.product(*spec.values())]
    return [dict(r) for r in spec]


def expand(table):
    out = []
    for entry in table:
        if isinstance(entry, tuple):
            out.append(entry)
            continue
        if not {"for", "recipes"} <= set(entry) or set(entry) - {"for", "recipes", "skip"}:
            sys.exit("a bulk entry has \"for\", \"recipes\" and maybe \"skip\": %s" % sorted(entry))
        skip = set(entry.get("skip", ()))
        lines = [fill(line, row) for row in rows_of(entry["for"]) for line in entry["recipes"]]
        if skip - {line[1] for line in lines}:
            sys.exit("\"skip\" names no recipe of its entry: %s" % sorted(skip - {line[1] for line in lines}))
        out += [line for line in lines if line[1] not in skip]
    return out


def as_list(x):
    return list(x) if isinstance(x, list) else [x]


def result(spec):
    """(id, count) of a crafting or cooking result."""
    count, chance, name = parse(spec)
    if chance is not None or name.startswith("#"):
        sys.exit("%r: this kind of recipe has one sure item as its result" % spec)
    return name, count


def sequence(steps, via):
    out = []
    for kind, *takes in steps:
        out.append({"type": "create:" + kind, "ingredients": [g.ing(via)] + inputs(takes), "results": [g.out(via)]})
    return out


def recipes_of(line):
    """[(name, recipe JSON)] of one line; most kinds give one, "pack" and "bottle" two."""
    kind, name, ins, outs, *rest = line
    extra = rest[0] if rest else {}
    if set(extra) - EXTRA - ({"loops", "via"} if kind == "sequenced_assembly" else set()):
        sys.exit("%s: unknown extra %s" % (name, sorted(set(extra) - EXTRA)))
    if kind == "pack":  # 9 small <-> 1 big
        big, small = one(outs), one(ins)
        made = [("%s_pack" % name, shaped(["AAA"] * 3, {"A": small}, big)), ("%s_unpack" % name, shapeless([big], "9x " + small))]
    elif kind == "bottle":  # Spout and Item Drain, both ways: ("bottle", name, (fluid, mb), (empty, full))
        empty, full = outs
        made = [("%s_fill" % name, processing("create:filling", [empty, ins], [full], {})),
                ("%s_empty" % name, processing("create:emptying", [full], [empty, ins], {}))]
    elif kind in ("shaped", "mechanical_crafting"):
        pattern, key = ins
        made = [(name, shaped(pattern, key, outs))]
        if kind != "shaped":
            made[0][1].update({"type": "create:mechanical_crafting", "accept_mirrored": False, "show_notification": False})
    elif kind == "shapeless":
        made = [(name, shapeless(as_list(ins), outs))]
    elif kind == "stonecutting":
        made = [(name, {"type": "minecraft:stonecutting", "ingredient": g.ing(one(ins)), "result": crafted(outs)})]
    elif kind in COOKING:
        made = [(name, {"type": "minecraft:" + kind, "category": "misc", "ingredient": g.ing(one(ins)), "result": crafted(outs),
                        "experience": extra.get("xp", 0.1), "cookingtime": extra.get("time", COOKING[kind])})]
    elif kind == "sequenced_assembly":  # inputs = (start, [steps])
        start, steps = ins
        via = extra.get("via") or sys.exit("%s: a sequence needs \"via\": the unfinished item" % name)
        made = [(name, {"type": "create:sequenced_assembly", "ingredient": g.ing(one(start)), "loops": extra.get("loops", 1),
                        "results": results(as_list(outs)), "sequence": sequence(steps, via), "transitional_item": g.out(via)})]
    else:
        made = [(name, processing("create:" + kind if kind in CREATE else g.ref(kind), as_list(ins), as_list(outs), extra))]
    conditions = [{"type": "neoforge:mod_loaded", "modid": m} for m in as_list(extra.get("if", []))]
    conditions += [{"type": "neoforge:not", "value": {"type": "neoforge:tag_empty", "tag": t.lstrip("#")}} for t in as_list(extra.get("if_tag", []))]
    for _, data in made:
        data.update(extra.get("fields", {}))
        if conditions:
            data["neoforge:conditions"] = conditions
    return made


def crafted(spec):
    name, count = result(spec)
    return {"count": count, "id": g.ref(name)}


def shaped(pattern, key, outs):
    if set("".join(pattern)) - {" "} != set(key):
        sys.exit("%s: the pattern and its key differ" % outs)
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
            "key": {k: g.ing(one(v)) for k, v in key.items()}, "result": crafted(outs)}


def shapeless(ins, outs):
    ins = inputs(ins)
    if len(ins) > 9:
        sys.exit("%s: more than 9 ingredients" % outs)
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ins, "result": crafted(outs)}


def processing(kind, ins, outs, extra):
    data = {"type": kind}
    if extra.get("heat"):
        data["heat_requirement"] = extra["heat"]
    if extra.get("time"):
        data["processing_time"] = extra["time"]
    return {**data, "ingredients": inputs(ins), "results": results(outs)}


def write(owned, line, folder="table"):
    """Writes recipe/<kind>/<folder>/<name>.json (crafting kinds in crafting/, bottles in filling/ and emptying/) and owns it."""
    for name, data in recipes_of(line):
        kind = data["type"].split(":")[1]
        kind = "crafting" if kind.startswith("crafting_") else kind
        path = g.RECIPES / kind / folder / (name + ".json")
        if path in owned.paths:
            sys.exit("two recipes are written to %s" % path.relative_to(g.ROOT))
        owned.paths.add(path)
        g.write_json(path, data)
        owned.file(path)
