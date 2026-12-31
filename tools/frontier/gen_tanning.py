#!/usr/bin/env python3
"""Generates the Frontier FR3 assets: Debarker, Tanning Vat, Bark and Bark Mulch, and the debarking recipes.

Usage (from the repo root): python3 tools/frontier/gen_tanning.py

Models (models/block/<id>/): block.json is the static frame drawn by the game, cutter.json (Debarker) / paddle.json
(Tanning Vat) the partial that spins with the shaft, item.json both together. Also: the blockstates, loot tables, item
models, the textures item/bark, block/bark_mulch and block/tanning_vat/tannin (Pillow, seeded), the mineable and
frontier_items tag entries (appended, never duplicated), the Bark Mulch fan_transparent and Bulk Growing catalyst
entries, and every recipe/debarking/ recipe (log -> stripped log + 2 Bark, wood likewise, bamboo block + 1 Bark).
A rerun leaves git status clean. The other FR3 recipes are hand-written.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, box, write_model  # noqa: E402

from PIL import Image  # noqa: E402

RES = ASSETS.parent.parent
DATA = RES / "data" / MOD
TAGS = RES / "data" / "minecraft" / "tags"


# ---- JSON helpers -----------------------------------------------------------------------------------------------

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def add_tag_values(path, values):
    """Appends the values to a tag file's list when missing (a new file is created)."""
    tag = json.loads(path.read_text()) if path.exists() else {"values": []}
    for v in values:
        if v not in tag["values"]:
            tag["values"].append(v)
    write_json(path, tag)


# ---- Textures ---------------------------------------------------------------------------------------------------

def bark_item():
    """A curled strip of bark: furrowed dark brown with a lighter inner edge."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(31)
    for y in range(16):
        for x in range(16):
            # A tilted rounded slab running from the lower left to the upper right.
            u = (x + y) / 2.0
            v = (x - y) / 2.0
            if abs(v) <= 3.2 - (abs(u - 7.5) / 7.5) ** 3 * 2.0 and 1.5 <= u <= 14:
                furrow = 0.78 if x % 3 == 0 else 1.0
                edge = 1.18 if abs(v) > 2.2 else 1.0
                base = (104, 72, 44)
                shade = furrow * edge + rnd.uniform(-0.06, 0.06)
                px[x, y] = tuple(max(0, min(255, int(c * shade))) for c in base) + (255,)
    # A darker underside.
    for y in range(16):
        for x in range(16):
            if px[x, y][3] and y + 1 < 16 and px[x, y + 1][3] == 0:
                px[x, y] = (58, 38, 22, 255)
    return img


def mulch_block():
    """Chunks of shredded bark: dark brown ground with lighter and darker flecks."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    rnd = random.Random(53)
    for y in range(16):
        for x in range(16):
            s = 0.8 + rnd.uniform(-0.07, 0.07)
            px[x, y] = tuple(int(c * s) for c in (92, 62, 38)) + (255,)
    for _ in range(26):
        x, y = rnd.randrange(16), rnd.randrange(16)
        w, h = rnd.choice([(2, 1), (3, 1), (1, 2), (2, 2)])
        colour = rnd.choice([(128, 90, 54), (146, 106, 66), (66, 44, 26), (112, 76, 46)])
        for dx in range(w):
            for dy in range(h):
                px[(x + dx) % 16, (y + dy) % 16] = colour + (255,)
    return img


def tannin_surface():
    """Murky tea-brown liquid with faint ripples and a few pale bubbles."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    rnd = random.Random(77)
    for y in range(16):
        for x in range(16):
            ripple = 0.06 if (x * 3 + y * 2) % 7 < 2 else 0.0
            s = 0.92 + ripple + rnd.uniform(-0.04, 0.04)
            px[x, y] = tuple(min(255, int(c * s)) for c in (107, 58, 30)) + (255,)
    for _ in range(4):
        px[rnd.randrange(1, 15), rnd.randrange(1, 15)] = (160, 104, 62, 255)
    return img


def save(path, img):
    out = ASSETS / "textures" / (path + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


# ---- Models -----------------------------------------------------------------------------------------------------

DEBARKER_TEXTURES = {
    "casing": "create:block/andesite_casing",
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "blade": "minecraft:block/iron_block",
    "log": "minecraft:block/stripped_oak_log",
    "log_top": "minecraft:block/stripped_oak_log_top",
    "particle": "create:block/andesite_casing",
}
VAT_TEXTURES = {
    "casing": "create:block/andesite_casing",
    "stave": "minecraft:block/spruce_planks",
    "hoop": "create:block/andesite_casing",
    "tannin": "%s:block/tanning_vat/tannin" % MOD,
    "floor": "minecraft:block/dark_oak_planks",
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "bar": "minecraft:block/stripped_spruce_log",
    "particle": "minecraft:block/spruce_planks",
}


def shaft(frm, to):
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return box(frm, to, {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
               uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")


def debarker_frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 14, z + 2], "#casing", name="post%d" % i))
    # Cutting chamber back wall (north) and a top frame with an opening for the log.
    e += [
        box([2, 4, 0], [14, 12, 2], "#casing", name="back"),
        box([0, 14, 0], [16, 16, 2], "#casing", name="ring_n"),
        box([0, 14, 14], [16, 16, 16], "#casing", name="ring_s"),
        box([0, 14, 2], [2, 16, 14], "#casing", name="ring_w"),
        box([14, 14, 2], [16, 16, 14], "#casing", name="ring_e"),
    ]
    # Two feed rollers (stripped logs lying across the chamber) above the cutter head.
    log = {f: "#log" for f in ("north", "south", "up", "down")} | {"east": "#log_top", "west": "#log_top"}
    e += [
        box([2, 11, 4], [14, 13, 6], log, name="roller_a"),
        box([2, 11, 10], [14, 13, 12], log, name="roller_b"),
    ]
    return e


def debarker_cutter():
    return [
        shaft([6, 4, 6], [10, 11, 10]),
        box([4, 7, 4], [12, 9, 12], "#blade", name="disc"),
        box([2, 8, 7], [14, 9.5, 9], "#blade", name="blade_x"),
        box([7, 8, 2], [9, 9.5, 14], "#blade", name="blade_z"),
    ]


def vat_frame():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
         box([2, 3, 2], [14, 4, 14], "#floor", name="floor")]
    e += [
        box([1, 3, 1], [15, 14, 2], "#stave", name="wall_n"),
        box([1, 3, 14], [15, 14, 15], "#stave", name="wall_s"),
        box([1, 3, 2], [2, 14, 14], "#stave", name="wall_w"),
        box([14, 3, 2], [15, 14, 14], "#stave", name="wall_e"),
    ]
    # Two iron-ish hoops round the staves.
    for i, y in enumerate((5, 10)):
        e += [
            box([0.5, y, 0.5], [15.5, y + 1, 1], "#hoop", name="hoop%d_n" % i),
            box([0.5, y, 15], [15.5, y + 1, 15.5], "#hoop", name="hoop%d_s" % i),
            box([0.5, y, 1], [1, y + 1, 15], "#hoop", name="hoop%d_w" % i),
            box([15, y, 1], [15.5, y + 1, 15], "#hoop", name="hoop%d_e" % i),
        ]
    # The Tannin: a brown surface just below the rim.
    e.append(box([2, 4, 2], [14, 11.5, 14], {"up": "#tannin"}, faces=("up",), name="tannin"))
    return e


def vat_paddle():
    return [
        shaft([6, 3, 6], [10, 13, 10]),
        box([3, 6, 7.5], [13, 9, 8.5], "#bar", name="blade_x"),
        box([7.5, 6, 3], [8.5, 9, 13], "#bar", name="blade_z"),
    ]


def model(elements, textures, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: textures[k] for k in keys} | {"particle": textures["particle"]},
        "elements": elements,
    }


def machine(block_id, textures, frame, frame_keys, part, part_elements, part_keys, render_type=None, clear=None):
    """`render_type`: "minecraft:cutout" when the frame shows a texture with see-through pixels (else they are drawn black).
    `clear`: the key of a half see-through texture (stained glass): translucent layer, and those boxes drawn after the rest, because
    the inventory and Ponder do not sort faces."""
    whole = frame + part_elements
    if clear:
        render_type = "minecraft:translucent"
        last = lambda e: any(f["texture"] == "#" + clear for f in e["faces"].values())
        frame, whole = sorted(frame, key=last), sorted(whole, key=last)
    layer = {"render_type": render_type} if render_type else {}
    write_model("block/%s/block" % block_id, dict(model(frame, textures, frame_keys), **layer))
    write_model("block/%s/%s" % (block_id, part), model(part_elements, textures, part_keys))
    write_model("block/%s/item" % block_id,
                dict(model(whole, textures, tuple(dict.fromkeys(frame_keys + part_keys))), **layer))
    write_json(ASSETS / "blockstates" / (block_id + ".json"),
               {"variants": {"": {"model": "%s:block/%s/block" % (MOD, block_id)}}})
    write_json(ASSETS / "models" / "item" / (block_id + ".json"), {"parent": "%s:block/%s/item" % (MOD, block_id)})


def loot_table(block_id):
    write_json(DATA / "loot_table" / "blocks" / (block_id + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    })


# ---- Recipes ----------------------------------------------------------------------------------------------------

WOODS = ["oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry"]
BARK = "%s:bark" % MOD


def debarking(name, source, stripped, bark):
    results = [{"id": stripped}, {"id": BARK, "count": bark}]
    if name.startswith("jungle_"):  # Culinary chat 1: jungle logs give a cinnamon stick as well
        results.append({"id": "%s:cinnamon_stick" % MOD})
    write_json(DATA / "recipe" / "debarking" / (name + ".json"), {
        "type": "%s:debarking" % MOD,
        "ingredients": [{"item": source}],
        "results": results,
        "processing_time": 60,
    })


def recipes():
    for w in WOODS:
        debarking(w + "_log", "minecraft:%s_log" % w, "minecraft:stripped_%s_log" % w, 2)
        debarking(w + "_wood", "minecraft:%s_wood" % w, "minecraft:stripped_%s_wood" % w, 2)
    for w in ("crimson", "warped"):
        debarking(w + "_stem", "minecraft:%s_stem" % w, "minecraft:stripped_%s_stem" % w, 2)
        debarking(w + "_hyphae", "minecraft:%s_hyphae" % w, "minecraft:stripped_%s_hyphae" % w, 2)
    debarking("bamboo_block", "minecraft:bamboo_block", "minecraft:stripped_bamboo_block", 1)


# ---- Main -------------------------------------------------------------------------------------------------------

def main():
    machine("debarker", DEBARKER_TEXTURES, debarker_frame(), ("casing", "log", "log_top"),
            "cutter", debarker_cutter(), ("axis", "axis_top", "blade"))
    machine("tanning_vat", VAT_TEXTURES, vat_frame(), ("casing", "stave", "hoop", "tannin", "floor"),
            "paddle", vat_paddle(), ("axis", "axis_top", "bar"))

    save("item/bark", bark_item())
    save("block/bark_mulch", mulch_block())
    save("block/tanning_vat/tannin", tannin_surface())
    write_json(ASSETS / "models" / "item" / "bark.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/bark" % MOD}})
    write_json(ASSETS / "models" / "block" / "bark_mulch.json",
               {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/bark_mulch" % MOD}})
    write_json(ASSETS / "models" / "item" / "bark_mulch.json", {"parent": "%s:block/bark_mulch" % MOD})
    write_json(ASSETS / "blockstates" / "bark_mulch.json",
               {"variants": {"": {"model": "%s:block/bark_mulch" % MOD}}})
    for block_id in ("debarker", "tanning_vat", "bark_mulch"):
        loot_table(block_id)

    add_tag_values(TAGS / "block" / "mineable" / "pickaxe.json", ["%s:debarker" % MOD, "%s:tanning_vat" % MOD])
    add_tag_values(TAGS / "block" / "mineable" / "shovel.json", ["%s:bark_mulch" % MOD])
    add_tag_values(DATA / "tags" / "item" / "frontier_items.json",
                   ["%s:%s" % (MOD, i) for i in ("debarker", "tanning_vat", "bark", "bark_mulch")])
    add_tag_values(DATA / "tags" / "block" / "fan_processing_catalysts" / "growing.json", ["%s:bark_mulch" % MOD])
    add_tag_values(RES / "data" / "create" / "tags" / "block" / "fan_transparent.json", ["%s:bark_mulch" % MOD])

    recipes()
    print("Wrote the Debarker, Tanning Vat, Bark and Bark Mulch assets and the debarking recipes.")


if __name__ == "__main__":
    main()
