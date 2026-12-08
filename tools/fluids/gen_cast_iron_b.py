#!/usr/bin/env python3
"""Generates the Fluid Expansion F4b assets (Glass Tank Furnace, Concrete Mixer, Formwork, Molten Salt Thermal Store).
Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_cast_iron_b.py

Owns (all under src/main/resources/):
  assets/createevenmorerecipes/textures/block/cast_iron_b/*.png: 16x16 textures drawn here (Cast Iron graphite ramp,
      refractory brick, glowing brick, drum, hot plate, salt cell)
  assets/createevenmorerecipes/models/block/cast_iron_b/<machine>/*.json, blockstates/<id>.json, models/item/<id>.json
  data/createevenmorerecipes/loot_table/blocks/<id>.json
  the four blocks' entries in data/minecraft/tags/block/mineable/{pickaxe,axe}.json and needs_iron_tool.json (appended
      once, in place)

No random: noise comes from hashes, so a rerun leaves git status clean.
"""

import hashlib
import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import MOD, box, write_model  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets" / MOD
DATA = RES / "data"
TEX = ASSETS / "textures/block/cast_iron_b"

IRON = ["1E1F22", "3B3D42", "55585E", "7A7E86"]  # Cast Iron graphite ramp, dark to light


def hv(*parts):
    return hashlib.sha256("|".join(str(p) for p in parts).encode()).digest()


def hexc(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def lerp(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


def pick(ramp, t):
    t = max(0.0, min(0.999, t)) * (len(ramp) - 1)
    i = int(t)
    return lerp(hexc(ramp[i]), hexc(ramp[i + 1]), t - i)


def tex(name, fn):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = tuple(fn(x, y)) + (255,)
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


def noise(name, *keys):
    return hv(name, *keys)[0] / 255.0


# ---- Textures ----------------------------------------------------------------------------------------------------

def cast_iron(x, y):
    base = 0.35 + 0.35 * noise("ci", x, y)
    if x in (0, 15) or y in (0, 15):
        base = 0.15 + 0.1 * noise("cie", x, y)
    if (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
        base = 0.95  # rivets
    return pick(IRON, base)


def post(x, y):
    base = 0.25 + 0.3 * noise("post", x, y // 3)
    if x in (0, 15):
        base *= 0.6
    return pick(IRON, base)


def brick(x, y):
    row = y // 4
    off = 4 if row % 2 else 0
    if y % 4 == 3 or (x + off) % 8 == 7:
        return (40, 24, 22)  # mortar
    n = noise("brick", (x + off) // 8, row)
    return lerp((92, 46, 36), (124, 66, 48), n)


def brick_glow(x, y):
    row = y // 4
    off = 4 if row % 2 else 0
    if y % 4 == 3 or (x + off) % 8 == 7:
        return (120, 40, 12)
    n = noise("brickg", (x + off) // 8, row, x // 3)
    return lerp((230, 110, 20), (255, 200, 70), n)


def drum(x, y):
    stripe = (x + y) % 8 < 2
    base = 0.55 + 0.25 * noise("drum", x // 2, y // 2)
    if y in (0, 15) or x in (0, 15):
        base = 0.2
    return pick(IRON, 0.9 if stripe else base)


def plate_hot(x, y):
    if x % 4 == 0 or y % 4 == 0:
        return (255, 214, 96)
    return lerp((214, 84, 24), (240, 140, 40), noise("hot", x, y))


def plate(x, y):
    base = 0.3 + 0.25 * noise("plate", x, y)
    if x in (0, 15) or y in (0, 15):
        base = 0.12
    if (x % 8 == 4 and y % 8 == 4):
        base = 0.9
    return pick(IRON, base)


def salt_cell(x, y):  # the pale pale lining visible inside the store ends
    return lerp((200, 196, 188), (232, 228, 220), noise("salt", x, y))


def mortar_dark(x, y):
    return lerp((26, 22, 22), (40, 34, 34), noise("md", x, y))


def textures():
    for name, fn in [("cast_iron", cast_iron), ("post", post), ("brick", brick), ("brick_glow", brick_glow),
                     ("drum", drum), ("plate_hot", plate_hot), ("plate", plate), ("salt_cell", salt_cell),
                     ("floor_dark", mortar_dark)]:
        tex(name, fn)


# ---- Models ------------------------------------------------------------------------------------------------------

def t(name):
    return "%s:block/cast_iron_b/%s" % (MOD, name)


def model(elements, textures, extra=None):
    out = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if extra:
        out.update(extra)
    return out


def ring(y0, y1, key):
    return [box([0, y0, 0], [16, y1, 2], key), box([0, y0, 14], [16, y1, 16], key),
            box([0, y0, 2], [2, y1, 14], key), box([14, y0, 2], [16, y1, 14], key)]


def furnace(lit):
    el = [box([0, 0, 0], [16, 4, 16], "#iron", name="plinth")]
    el += [box([0, 4, 0], [16, 13, 2], "#brick"), box([0, 4, 14], [16, 13, 16], "#brick"),
           box([0, 4, 2], [2, 13, 14], "#brick"), box([14, 4, 2], [16, 13, 14], "#brick")]
    el += ring(13, 15, "#iron")
    # The pool floor: dark when cold, glowing when lit.
    el.append(box([2, 4, 2], [14, 4.2, 14], "#floor", faces=("up",)))
    # Charging door on the front and a flue stub on top of the rim.
    el.append(box([5, 5, -0.5], [11, 10, 0.5], "#iron", name="door"))
    el.append(box([6, 6, -0.8], [10, 9, -0.5], "#glow" if lit else "#floor", name="door_window"))
    keys = {"iron": t("cast_iron"), "brick": t("brick_glow" if lit else "brick"), "floor": t("floor_dark"),
            "glow": t("brick_glow"), "particle": t("cast_iron")}
    return model(el, keys, {"render_type": "minecraft:solid"})


def mixer_frame():
    el = [box([0, 0, 0], [16, 4, 16], "#iron", name="plinth")]
    for x, z in [(0, 0), (14, 0), (0, 14), (14, 14)]:
        el.append(box([x, 4, z], [x + 2, 14, z + 2], "#post"))
    el += ring(14, 16, "#iron")
    el += [box([2, 14, 6], [14, 15.5, 10], "#iron")]
    # A water inlet stub on the north side and a pour spout on the south side.
    el += [box([6, 8, -2], [10, 12, 2], "#iron"), box([6, 4, 14], [10, 6, 18], "#iron")]
    return model(el, {"iron": t("cast_iron"), "post": t("post"), "particle": t("cast_iron")})


def mixer_drum():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    shaft = box([6, 4, 6], [10, 16, 10], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")
    d1 = box([2.8, 5, 2.8], [13.2, 13, 13.2], "#drum", name="drum_a")
    d2 = box([2.8, 5, 2.8], [13.2, 13, 13.2], "#drum", name="drum_b")
    d2["rotation"] = {"angle": 45, "axis": "y", "origin": [8, 8, 8]}
    return model([shaft, d1, d2], {"axis": "create:block/axis", "axis_top": "create:block/axis_top", "drum": t("drum"),
                                   "particle": t("drum")})


def formwork():
    planks = "minecraft:block/oak_planks"
    el = [box([0, 0, 0], [16, 2, 16], "#planks"),
          box([0, 2, 0], [16, 8, 1], "#planks"), box([0, 2, 15], [16, 8, 16], "#planks"),
          box([0, 2, 1], [1, 8, 15], "#planks"), box([15, 2, 1], [16, 8, 15], "#planks"),
          box([-0.5, 5, 3], [0, 6, 13], "#planks"), box([16, 5, 3], [16.5, 6, 13], "#planks")]
    return model(el, {"planks": planks, "particle": planks})


def store(part, lit):
    plate_bottom = part in ("single", "bottom")
    plate_top = part in ("single", "top")
    roof = "#hot" if lit else "#plate"
    el = []
    for x, z in [(0, 0), (14, 0), (0, 14), (14, 14)]:
        el.append(box([x, 0, z], [x + 2, 16, z + 2], "#post"))
    if plate_bottom:
        el.append(box([0, 0, 0], [16, 2, 16], "#plate"))
    else:
        el += [e for e in ring(0, 2, "#plate") if e["from"][0] in (0, 14) or e["from"][2] in (0, 14)]
    if plate_top:
        el.append(box([0, 14, 0], [16, 16, 16], roof))
        if lit:
            el.append(box([2, 13.5, 2], [14, 14, 14], "#hot", faces=("down",)))
    else:
        el += ring(14, 16, "#plate")
    # A pale salt crust lining the inside of the end plates.
    if plate_bottom:
        el.append(box([2, 2, 2], [14, 2.2, 14], "#salt", faces=("up",)))
    return model(el, {"post": t("post"), "plate": t("plate"), "hot": t("plate_hot"), "salt": t("salt_cell"),
                      "particle": t("cast_iron")})


def write_all_models():
    base = "block/cast_iron_b/"
    write_model(base + "glass_tank_furnace/block", furnace(False))
    write_model(base + "glass_tank_furnace/block_lit", furnace(True))
    write_model(base + "concrete_mixer/block", mixer_frame())
    write_model(base + "concrete_mixer/drum", mixer_drum())
    frame, drum_m = mixer_frame(), mixer_drum()
    item = model(frame["elements"] + drum_m["elements"], frame["textures"] | drum_m["textures"])
    write_model(base + "concrete_mixer/item", item)
    write_model(base + "formwork/block", formwork())
    for part in ("single", "bottom", "middle", "top"):
        write_model(base + "thermal_store/%s" % part, store(part, False))
    for part in ("single", "top"):
        write_model(base + "thermal_store/%s_hot" % part, store(part, True))


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def blockstates():
    bs = ASSETS / "blockstates"
    m = lambda p: {"model": "%s:block/cast_iron_b/%s" % (MOD, p)}
    write_json(bs / "glass_tank_furnace.json", {"variants": {"lit=false": m("glass_tank_furnace/block"),
                                                              "lit=true": m("glass_tank_furnace/block_lit")}})
    write_json(bs / "concrete_mixer.json", {"variants": {"": m("concrete_mixer/block")}})
    write_json(bs / "formwork.json", {"variants": {"": m("formwork/block")}})
    variants = {}
    for part in ("single", "bottom", "middle", "top"):
        for heat in ("none", "smouldering", "fading", "kindled", "seething"):
            hot = heat == "seething" and part in ("single", "top")
            variants["blaze=%s,part=%s" % (heat, part)] = m("thermal_store/%s%s" % (part, "_hot" if hot else ""))
    write_json(bs / "molten_salt_thermal_store.json", {"variants": variants})


def items_and_loot():
    ids = {"glass_tank_furnace": "glass_tank_furnace/block", "concrete_mixer": "concrete_mixer/item",
           "formwork": "formwork/block", "molten_salt_thermal_store": "thermal_store/single"}
    for bid, model_path in ids.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": "%s:block/cast_iron_b/%s" % (MOD, model_path)})
        write_json(DATA / MOD / "loot_table/blocks" / (bid + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, bid)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "%s:blocks/%s" % (MOD, bid)})


def tags():
    entries = {
        "mineable/pickaxe.json": ["glass_tank_furnace", "concrete_mixer", "molten_salt_thermal_store"],
        "mineable/axe.json": ["formwork"],
        "needs_iron_tool.json": ["molten_salt_thermal_store"],
    }
    for rel, ids in entries.items():
        p = DATA / "minecraft/tags/block" / rel
        doc = json.loads(p.read_text())
        values = doc["values"]
        changed = False
        for bid in ids:
            full = "%s:%s" % (MOD, bid)
            if full not in values:
                values.append(full)
                changed = True
        if changed:
            p.write_text(json.dumps(doc, indent=2) + "\n")


def main():
    textures()
    write_all_models()
    blockstates()
    items_and_loot()
    tags()
    print("Wrote the F4b assets.")


if __name__ == "__main__":
    main()
