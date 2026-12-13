"""Shared helpers of the Fluid Expansion F11a decor generators (JSON writing, vanilla jar access, lang block, tags)."""

import io
import json
import functools
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
RECIPES = DATA / "recipe"
TEX = ASSETS / "textures"
LANG = ASSETS / "lang/en_us.json"
MC_TAGS = RES / "data/minecraft/tags"
MOD = "createevenmorerecipes"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def asset(rel, obj):
    write_json(ASSETS / rel, obj)


def save_tex(img, rel):
    path = TEX / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


@functools.lru_cache(maxsize=None)
def _zip(jar):
    return zipfile.ZipFile(jar)


def vanilla_image(jar, rel):
    return Image.open(io.BytesIO(_zip(jar).read("assets/minecraft/" + rel))).convert("RGBA")


def vanilla_state(jar, name, replacements):
    text = _zip(jar).read("assets/minecraft/blockstates/%s.json" % name).decode()
    for old, new in replacements:
        text = text.replace(old, new)
    return json.loads(text)


def loot(block_id, kind="self"):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}
    if kind == "slab":
        entry["functions"] = [
            {"function": "minecraft:set_count", "count": 2.0, "add": False, "conditions": [{
                "condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block_id),
                "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
    pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry]}
    if kind != "slab":
        pool["conditions"] = [{"condition": "minecraft:survives_explosion"}]
    write_json(DATA / ("loot_table/blocks/%s.json" % block_id), {
        "type": "minecraft:block", "pools": [pool], "random_sequence": "%s:blocks/%s" % (MOD, block_id)})


def block_item(block_id, model):
    asset("models/item/%s.json" % block_id, {"parent": model})


def tag_append(path, ids):
    obj = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
    for i in ids:
        if i not in obj["values"]:
            obj["values"].append(i)
    write_json(path, obj)


def lang_block(entries):
    """Keys already in the file are updated in place; missing keys are appended as one contiguous block at the end, so
    a rerun (of any of the three F11a generators, in any order) leaves git status clean."""
    lines = LANG.read_text().rstrip().split("\n")
    assert lines[-1] == "}"
    wanted = {'"%s"' % k: '  "%s": %s' % (k, json.dumps(v)) for k, v in entries.items()}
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


def shaped(pattern, key, result, count, category="building"):
    return {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
            "key": {k: (v if isinstance(v, dict) else {"item": v}) for k, v in key.items()},
            "result": {"count": count, "id": result}}


def cut(src, result, count):
    return {"type": "minecraft:stonecutting", "ingredient": {"item": src}, "result": {"id": result, "count": count}}
