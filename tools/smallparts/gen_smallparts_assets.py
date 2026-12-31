#!/usr/bin/env python3
"""Bits & Bobs machine assets (stdlib): block / rotor / item models, blockstates, item models and loot tables of the Bits & Bobs machines (chat 1: four, chat 2: three, chat 3: three). No new PNGs: the models borrow Create's casings and this mod's sheet-block textures.

Run from the repo root:  python3 tools/smallparts/gen_smallparts_assets.py   (a rerun changes nothing)
Writes models/block/bitsbobs/<id>/{block,rotor,item}.json, models/item/<id>.json, blockstates/<id>.json,
loot_table/blocks/<id>.json. The part icons are `gen_smallparts_textures.py`'s. Lang, mineable tag and crafting recipes are
hand-written.
"""
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import forms  # noqa: E402

ROOT = HERE.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"

# machine id -> (casing texture, plate texture, rotor kind)
LOOK = {
    "washer_punch": ("create:block/andesite_casing", MOD + ":block/iron_sheet_block", "pins"),
    "cold_header": ("create:block/brass_casing", MOD + ":block/brass_sheet_block", "cam"),
    "thread_roller": ("create:block/copper_casing", MOD + ":block/bronze_sheet_block", "rollers"),
    "wire_former": ("create:block/copper_casing", MOD + ":block/copper_sheet_block", "spool"),
    "gear_shaper": (MOD + ":block/steel_casing", MOD + ":block/steel_sheet_block", "hob"),
    "ring_roller": (MOD + ":block/cast_iron_casing", MOD + ":block/cast_iron_sheet_block", "ring"),
    "bearing_assembler": (MOD + ":block/steel_casing", MOD + ":block/stainless_steel_sheet_block", "carousel"),
    # chat 3
    "micro_moulder": ("create:block/brass_casing", MOD + ":block/stainless_steel_sheet_block", "cam"),
    "kitting_bench": ("create:block/brass_casing", MOD + ":block/brass_sheet_block", "carousel"),
    "plating_barrel": (MOD + ":block/cast_iron_casing", MOD + ":block/copper_sheet_block", "ring"),
    # chat 4
    "riveting_station": (MOD + ":block/steel_casing", MOD + ":block/steel_sheet_block", "cam"),
}


def write_json(path, data):
    text = json.dumps(data, indent=2) + "\n"
    if not path.exists() or path.read_text() != text:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text)


def box(name, a, b, tex):
    """A cuboid with the six faces mapped to the texture by position (like a vanilla block model)."""
    x1, y1, z1 = a
    x2, y2, z2 = b
    faces = {
        "north": [x1, 16 - y2, x2, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
        "east": [z1, 16 - y2, z2, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1],
        "up": [x1, z1, x2, z2], "down": [x1, z1, x2, z2],
    }
    return {"name": name, "from": list(a), "to": list(b),
            "faces": {side: {"uv": uv, "texture": "#" + tex} for side, uv in faces.items()}}


def axis_box(name, a, b):
    """A shaft stub: Create's axis texture on the four sides, the end cap on top and bottom."""
    el = box(name, a, b, "axis")
    el["faces"]["north"]["uv"] = el["faces"]["south"]["uv"] = el["faces"]["east"]["uv"] = el["faces"]["west"]["uv"] = [
        a[0], 0, b[0], 16]
    for side in ("up", "down"):
        el["faces"][side] = {"uv": [6, 6, 10, 10], "texture": "#axis_top"}
    return el


def body_elements():
    els = [
        box("footing_n", (0, 0, 0), (16, 3, 6), "casing"), box("footing_s", (0, 0, 10), (16, 3, 16), "casing"),
        box("footing_w", (0, 0, 6), (6, 3, 10), "casing"), box("footing_e", (10, 0, 6), (16, 3, 10), "casing"),
        box("post0", (0, 3, 0), (3, 13, 3), "casing"), box("post1", (13, 3, 0), (16, 13, 3), "casing"),
        box("post2", (0, 3, 13), (3, 13, 16), "casing"), box("post3", (13, 3, 13), (16, 13, 16), "casing"),
        box("die_plate", (3, 3, 0), (13, 11, 2), "plate"), box("back_plate", (3, 3, 14), (13, 11, 16), "plate"),
        box("top", (0, 13, 0), (16, 16, 16), "plate"), box("hopper", (4, 13, 4), (12, 16, 12), "casing"),
    ]
    return els


def rotor_elements(kind):
    els = [axis_box("shaft", (6, 0, 6), (10, 13, 10))]
    if kind == "pins":
        els.append(box("wheel", (3, 6, 3), (13, 8, 13), "plate"))
        for i, (x, z) in enumerate(((4, 7), (11, 7), (7, 4), (7, 11))):
            els.append(box("pin%d" % i, (x - 0.5 + 0.5, 8, z - 0.5 + 0.5), (x + 1.5, 11, z + 1.5), "plate"))
    elif kind == "cam":
        els.append(box("cam", (4, 5, 5), (12, 9, 11), "plate"))
        els.append(box("lobe", (11, 6, 6), (14, 8, 10), "plate"))
    elif kind == "rollers":
        els.append(box("roller_a", (2, 4, 6), (6, 10, 10), "plate"))
        els.append(box("roller_b", (10, 4, 6), (14, 10, 10), "plate"))
        els.append(box("hub", (5, 6, 5), (11, 8, 11), "plate"))
    elif kind == "hob":
        for i, y in enumerate((4, 6, 8)):          # a stack of cutter discs, each a little smaller
            els.append(box("disc%d" % i, (4 + i, y, 4 + i), (12 - i, y + 1, 12 - i), "plate"))
        els.append(box("tooth_a", (2, 6, 7), (4, 8, 9), "plate"))
        els.append(box("tooth_b", (12, 6, 7), (14, 8, 9), "plate"))
    elif kind == "ring":
        els.append(box("hub", (5, 6, 5), (11, 8, 11), "plate"))
        els.append(box("rim_n", (3, 5, 2), (13, 9, 4), "plate"))
        els.append(box("rim_s", (3, 5, 12), (13, 9, 14), "plate"))
        els.append(box("rim_w", (2, 5, 4), (4, 9, 12), "plate"))
        els.append(box("rim_e", (12, 5, 4), (14, 9, 12), "plate"))
    elif kind == "carousel":
        els.append(box("lower", (3, 4, 3), (13, 5, 13), "plate"))
        els.append(box("upper", (3, 9, 3), (13, 10, 13), "plate"))
        for i, (x, z) in enumerate(((3, 3), (11, 3), (3, 11), (11, 11))):
            els.append(box("ball%d" % i, (x, 5, z), (x + 2, 9, z + 2), "plate"))
    else:  # spool
        els.append(box("flange_lo", (3, 4, 3), (13, 5, 13), "plate"))
        els.append(box("reel", (5, 5, 5), (11, 10, 11), "plate"))
        els.append(box("flange_hi", (3, 10, 3), (13, 11, 13), "plate"))
    return els


def wheel_elements():
    """The Sprocket Chain Drive's moving part, authored along Z (Create's `ofZ` visual / `partialFacing` turn it to the axis):
    a shaft through the block, an octagonal plate (two plates, one turned 45 degrees), eight teeth and a hub."""
    els = []
    shaft = box("shaft", (6, 6, 0), (10, 10, 16), "axis")
    for side in ("up", "down", "east", "west"):
        shaft["faces"][side] = {"uv": [6, 0, 10, 16], "texture": "#axis"}
    for side in ("north", "south"):
        shaft["faces"][side] = {"uv": [6, 6, 10, 10], "texture": "#axis_top"}
    els.append(shaft)
    els.append(box("plate_a", (3, 3, 6), (13, 13, 10), "plate"))
    turned = box("plate_b", (3, 3, 6), (13, 13, 10), "plate")
    turned["rotation"] = {"angle": 45, "axis": "z", "origin": [8, 8, 8]}
    els.append(turned)
    teeth = (((6, 12.5, 6.5), (10, 15, 9.5)), ((6, 1, 6.5), (10, 3.5, 9.5)),
             ((12.5, 6, 6.5), (15, 10, 9.5)), ((1, 6, 6.5), (3.5, 10, 9.5)))
    for i, (a, b) in enumerate(teeth):
        els.append(box("tooth%d" % i, a, b, "plate"))
        diagonal = box("diag%d" % i, a, b, "plate")          # the same tooth turned 45 degrees: the four diagonal teeth
        diagonal["rotation"] = {"angle": 45, "axis": "z", "origin": [8, 8, 8]}
        els.append(diagonal)
    hub = box("hub", (5, 5, 5), (11, 11, 11), "casing")
    els.append(hub)
    return els


def textures(mid):
    casing, plate, _ = LOOK[mid]
    return {"casing": casing, "plate": plate, "axis": "create:block/axis", "axis_top": "create:block/axis_top",
            "particle": casing}


def main_sprockets():
    for drive in forms.SPROCKET_DRIVES:
        did = drive["id"]
        base = ASSETS / "models/block/bitsbobs" / did
        tex = {"plate": MOD + ":block/" + drive["plate"], "casing": MOD + ":block/" + drive["plate"],
               "axis": "create:block/axis", "axis_top": "create:block/axis_top", "particle": MOD + ":block/" + drive["plate"]}
        write_json(base / "block.json", {"parent": "minecraft:block/block", "textures": tex, "elements": []})
        write_json(base / "wheel.json", {"parent": "minecraft:block/block", "textures": tex, "elements": wheel_elements()})
        write_json(base / "item.json", {"parent": "minecraft:block/block", "textures": tex, "elements": wheel_elements(),
                   "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.7, 0.7, 0.7]}, "fixed": {"scale": [0.6, 0.6, 0.6]}}})
        write_json(ASSETS / "models/item" / (did + ".json"), {"parent": "%s:block/bitsbobs/%s/item" % (MOD, did)})
        model = {"model": "%s:block/bitsbobs/%s/block" % (MOD, did)}
        write_json(ASSETS / "blockstates" / (did + ".json"),
                   {"variants": {"axis=x": model, "axis=y": model, "axis=z": model}})
        write_json(DATA / "loot_table/blocks" / (did + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, did)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "%s:blocks/%s" % (MOD, did)})
    print("gen_smallparts_assets: %d sprocket drives" % len(forms.SPROCKET_DRIVES))


def main():
    main_sprockets()
    for machine in forms.MACHINES:
        mid = machine["id"]
        base = ASSETS / "models/block/bitsbobs" / mid
        body = {"parent": "minecraft:block/block", "textures": textures(mid), "elements": body_elements()}
        rotor = {"parent": "minecraft:block/block", "textures": textures(mid), "elements": rotor_elements(LOOK[mid][2])}
        item = {"parent": "minecraft:block/block", "textures": textures(mid),
                "elements": body_elements() + rotor_elements(LOOK[mid][2]),
                "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.6, 0.6, 0.6]}, "fixed": {"scale": [0.5, 0.5, 0.5]}}}
        write_json(base / "block.json", body)
        write_json(base / "rotor.json", rotor)
        write_json(base / "item.json", item)
        write_json(ASSETS / "models/item" / (mid + ".json"), {"parent": "%s:block/bitsbobs/%s/item" % (MOD, mid)})
        write_json(ASSETS / "blockstates" / (mid + ".json"),
                   {"variants": {"": {"model": "%s:block/bitsbobs/%s/block" % (MOD, mid)}}})
        write_json(DATA / "loot_table/blocks" / (mid + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, mid)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "%s:blocks/%s" % (MOD, mid)})
    print("gen_smallparts_assets: %d machines" % len(forms.MACHINES))


if __name__ == "__main__":
    main()
