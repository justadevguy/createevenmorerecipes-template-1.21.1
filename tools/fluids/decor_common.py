"""Shared helpers of the Fluid Expansion F11c decor generators (gen_plastic.py, gen_salt_decor.py)."""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "foundry"))
import gen_material_textures as gm  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MC_TAGS = RES / "data/minecraft/tags/block"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"
ramp_colour, noise, blank, put, evenly, hexc = gm.ramp_colour, gm.noise, gm.blank, gm.put, gm.evenly, gm.hexc


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def save_tex(img, rel):
    path = ASSETS / "textures" / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def loot(block_id, kind="self"):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}
    if kind == "slab":
        entry["functions"] = [
            {"function": "minecraft:set_count", "count": 2.0, "add": False, "conditions": [{
                "condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block_id),
                "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
    pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}
    write_json(DATA / ("loot_table/blocks/%s.json" % block_id), {
        "type": "minecraft:block", "pools": [pool], "random_sequence": "%s:blocks/%s" % (MOD, block_id)})


def item_model(block_id, model):
    write_json(ASSETS / ("models/item/%s.json" % block_id), {"parent": model})


def tag_append(path, ids):
    obj = json.loads(path.read_text())
    for i in ids:
        if i not in obj["values"]:
            obj["values"].append(i)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def lang(names):
    """Updates keys in place, appends missing ones at the end (one contiguous block)."""
    lines = LANG.read_text().rstrip().split("\n")
    assert lines[-1] == "}"
    wanted = {'"block.%s.%s"' % (MOD, i): '  "block.%s.%s": "%s"' % (MOD, i, n) for i, n in names.items()}
    body, seen = [], set()
    for l in lines[:-1]:
        key = l.split(":")[0].strip()
        if key in wanted:
            seen.add(key)
            l = wanted[key] + ("," if l.rstrip().endswith(",") else "")
        body.append(l)
    missing = [line for key, line in wanted.items() if key not in seen]
    if missing:
        body[-1] = body[-1].rstrip(",") + ","
        body += [m + ("," if n < len(missing) - 1 else "") for n, m in enumerate(missing)]
    LANG.write_text("\n".join(body + ["}"]) + "\n")


def ing(spec):
    if spec.startswith("#"):
        return {"tag": spec[1:]}
    return {"item": spec if ":" in spec else "%s:%s" % (MOD, spec)}


def shaped(path, pattern, key, result, count, category="building"):
    write_json(path, {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
                      "key": {k: ing(v) for k, v in key.items()},
                      "result": {"count": count, "id": result if ":" in result else "%s:%s" % (MOD, result)}})


def shapeless(path, ingredients, result, count, category="building"):
    write_json(path, {"type": "minecraft:crafting_shapeless", "category": category,
                      "ingredients": [ing(i) for i in ingredients],
                      "result": {"count": count, "id": result if ":" in result else "%s:%s" % (MOD, result)}})


def cutting(path, src, result, count):
    write_json(path, {"type": "minecraft:stonecutting", "ingredient": ing(src),
                      "result": {"count": count, "id": "%s:%s" % (MOD, result)}})
