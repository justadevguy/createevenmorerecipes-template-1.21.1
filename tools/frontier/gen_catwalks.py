#!/usr/bin/env python3
"""Generates the Frontier update's FR17 Catwalk assets (needs Pillow; Create's jar in the Gradle cache).

Usage (from the repo root):

    python3 tools/frontier/gen_catwalks.py

For m in andesite, copper, brass, galvanized (blocks `<m>_catwalk`, `<m>_catwalk_stairs`, `<m>_catwalk_railing`) it writes:
  textures/block/<m>_catwalk/grate.png  16x16 expanded-metal grate (4 px cells, 2x2 transparent holes)
  textures/block/<m>_catwalk/rail.png   16x16 solid metal strip with two rivets (rails, posts, stringers)
  models/block/<m>_catwalk/{floor,rail,item}.json, models/block/<m>_catwalk_stairs/block.json,
  models/block/<m>_catwalk_railing/block.json (every model has "render_type": "minecraft:cutout")
  models/item/<id>.json, blockstates/<id>.json (catwalk: multipart floor + one railing per side boolean; stairs and
  railing: facing variants), loot tables (self drop)
and makes sure the 12 ids are in tags/block/mineable/pickaxe.json and tags/item/frontier_items.json.

Palettes: andesite / copper / brass are the 5th / 35th / 65th / 95th luminance percentile colours of Create's
andesite_casing / copper_casing / brass_casing; galvanized is the Frontier ramp #4F5862 > #7D8792 > #A9B3BC > #D3DAE0.
A rerun leaves git status clean.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, create_texture, luminance, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data" / MOD
MATERIALS = ["andesite", "copper", "brass", "galvanized"]
CASINGS = {"andesite": "block/andesite_casing", "copper": "block/copper_casing", "brass": "block/brass_casing"}
GALVANIZED = [(0x4F, 0x58, 0x62), (0x7D, 0x87, 0x92), (0xA9, 0xB3, 0xBC), (0xD3, 0xDA, 0xE0)]
CUTOUT = "minecraft:cutout"


def palette(m):
    """(dark, mid, light, highlight) of the material."""
    if m == "galvanized":
        return GALVANIZED
    img = create_texture(CASINGS[m])
    px = sorted((p for p in img.getdata() if p[3] > 0), key=luminance)
    return [tuple(px[int(len(px) * q)][:3]) for q in (0.05, 0.35, 0.65, 0.95)]


def grate_texture(pal):
    dark, mid, light, high = pal
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            cx, cy = x % 4, y % 4
            if cx >= 2 and cy >= 2:
                continue  # hole
            if cx == 0 and cy == 0:
                c = high
            elif cx == 0 or cy == 0:
                c = light
            elif (cx == 1 and cy >= 2) or (cy == 1 and cx >= 2):
                c = dark
            else:
                c = mid
            px[x, y] = c + (255,)
    return img


def rail_texture(pal):
    dark, mid, light, high = pal
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = mid
            if y % 8 == 0:
                c = light
            elif y % 8 == 7:
                c = dark
            px[x, y] = c + (255,)
    for x, y in ((1, 3), (9, 11), (13, 3), (5, 11)):
        px[x, y] = high + (255,)
    return img


def textured(m):
    return {"grate": "%s:block/%s_catwalk/grate" % (MOD, m), "rail": "%s:block/%s_catwalk/rail" % (MOD, m),
            "particle": "%s:block/%s_catwalk/rail" % (MOD, m)}


def model(m, elements, gui_scale=0.625):
    return {
        "parent": "minecraft:block/block",
        "render_type": CUTOUT,
        "textures": textured(m),
        "elements": elements,
        "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [gui_scale] * 3}},
    }


def grate_box(frm, to, name):
    """A grate slab: the side faces use rows 0-1 of the texture, which are solid, so the edge is a closed strip."""
    x1, y1, z1 = frm
    x2, y2, z2 = to
    uv = {"north": [x1, 0, x2, 2], "south": [x1, 0, x2, 2], "east": [z1, 0, z2, 2], "west": [z1, 0, z2, 2]}
    return box(frm, to, "#grate", uv=uv, name=name)


def north_rail(bottom, top_rail=(14, 16), name="rail"):
    """The railing on the NORTH edge of a block: posts at both ends, a top rail, a mid rail. `bottom` is the floor top."""
    b = bottom
    return [
        box([0, b, 0], [2, top_rail[0], 2], "#rail", name=name + "_post_w"),
        box([14, b, 0], [16, top_rail[0], 2], "#rail", name=name + "_post_e"),
        box([2, top_rail[0], 0], [14, top_rail[1], 2], "#rail", name=name + "_top"),
        box([2, (b + top_rail[0]) / 2 - 1, 0.5], [14, (b + top_rail[0]) / 2 + 0.5, 1.5], "#rail", name=name + "_mid"),
    ]


def stair_elements():
    """A stair rising towards NORTH (z = 0 is the high end): four 4 px steps, a grate tread each, a stringer, a post, a
    top rail and a mid rail on both sides."""
    els = []
    for i in range(4):
        z0, z1 = 12 - 4 * i, 16 - 4 * i
        y = 4 * i
        els.append(grate_box([2, y + 2, z0], [14, y + 4, z1], "tread_%d" % i))
        for side, (x0, x1) in (("w", (0, 2)), ("e", (14, 16))):
            els.append(box([x0, y, z0], [x1, y + 4, z1], "#rail", name="stringer_%s_%d" % (side, i)))
            els.append(box([x0, y + 4, z0], [x1, y + 12, z0 + 1.5], "#rail", name="post_%s_%d" % (side, i)))
            els.append(box([x0, y + 12, z0], [x1, y + 14, z1], "#rail", name="top_%s_%d" % (side, i)))
            els.append(box([x0 + 0.5, y + 7, z0], [x1 - 0.5, y + 8, z1], "#rail", name="mid_%s_%d" % (side, i)))
    return els


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


def ensure_in_tag(path, ids):
    data = json.loads(path.read_text())
    changed = False
    for i in ids:
        if i not in data["values"]:
            data["values"].append(i)
            changed = True
    if changed:
        path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    ids = []
    for m in MATERIALS:
        pal = palette(m)
        save_texture("block/%s_catwalk/grate" % m, grate_texture(pal))
        save_texture("block/%s_catwalk/rail" % m, rail_texture(pal))
        cw, st, rl = "%s_catwalk" % m, "%s_catwalk_stairs" % m, "%s_catwalk_railing" % m
        floor = grate_box([0, 0, 0], [16, 2, 16], "floor")
        write_model("block/%s/floor" % cw, model(m, [floor]))
        write_model("block/%s/rail" % cw, model(m, north_rail(2)))
        write_model("block/%s/item" % cw, model(m, [floor] + north_rail(2)))
        write_model("block/%s/block" % st, model(m, stair_elements(), 0.5))
        write_model("block/%s/block" % rl, model(m, [
            box([0, 0, 0], [2, 14, 2], "#rail", name="post_w"),
            box([14, 0, 0], [16, 14, 2], "#rail", name="post_e"),
            box([2, 14, 0], [14, 16, 2], "#rail", name="top"),
            box([2, 6.5, 0.5], [14, 7.5, 1.5], "#rail", name="mid_low"),
            box([2, 10.5, 0.5], [14, 11.5, 1.5], "#rail", name="mid_high")]))
        item_models = {cw: "block/%s/item" % cw, st: "block/%s/block" % st, rl: "block/%s/block" % rl}
        for bid, parent in item_models.items():
            write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": "%s:%s" % (MOD, parent)})
            write_json(DATA / "loot_table/blocks" / (bid + ".json"), loot(bid))
            ids.append("%s:%s" % (MOD, bid))
        # blockstates
        multipart = [{"apply": {"model": "%s:block/%s/floor" % (MOD, cw)}}]
        for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            apply = {"model": "%s:block/%s/rail" % (MOD, cw)}
            if y:
                apply["y"] = y
            multipart.append({"when": {side: "true"}, "apply": apply})
        write_json(ASSETS / "blockstates" / (cw + ".json"), {"multipart": multipart})
        for bid in (st, rl):
            variants = {}
            for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
                v = {"model": "%s:block/%s/block" % (MOD, bid)}
                if y:
                    v["y"] = y
                variants["facing=" + facing] = v
            write_json(ASSETS / "blockstates" / (bid + ".json"), {"variants": variants})
    ensure_in_tag(ROOT / "src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json", ids)
    ensure_in_tag(DATA / "tags/item/frontier_items.json", ids)
    print("wrote %d blocks" % len(ids))


if __name__ == "__main__":
    main()
