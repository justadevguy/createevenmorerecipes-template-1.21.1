#!/usr/bin/env python3
"""Generates the Stabilizing Bath's textures, models, blockstate and loot table (Redstone Synthesis stage R5). Never
hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/redstone/gen_stabilizing_bath.py

An open steel tub with riveted bands on a short steel-casing frame, a frosted rim (the coolant) and a silvery film
inside (the quicksilver). Based on tools/frontier/gen_stabilizing_bath.py. Output (assets/createevenmorerecipes,
data/createevenmorerecipes):
    textures/block/stabilizing_bath/{body,band,rim,inside}.png
    models/block/stabilizing_bath/block.json, models/item/stabilizing_bath.json, blockstates/stabilizing_bath.json
    loot_table/blocks/stabilizing_bath.json
Redstone R11e tiers (compressed / parallel / routed_stabilizing_bath, plus the two lane blocks that reuse the Parallel /
Routed models): the same tub model under textures/block/<id>/{body,band,rim,inside}.png recoloured (dark copper,
red, magenta), the Compressed frame a dark-copper steel casing and the Parallel / Routed frames the Parallel / Routed
casings; blockstates (the rows by `axis`, the lanes by `axis` and `positive`), item models and the three loot tables.
The tag entries (mineable/pickaxe, redstone_synthesis_items) are hand-appended lines, not written here. Everything is
opaque (no transparent pixels), so no cutout render type is needed.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, DARK_COPPER, ROOT, TEXTURES, box, recolour, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

# Steel ramp (dark to light), quicksilver sheen and coolant frost.
IRON = [(0x20, 0x22, 0x26), (0x2D, 0x30, 0x35), (0x42, 0x46, 0x4D), (0x62, 0x69, 0x74), (0x7E, 0x87, 0x94)]
SOOT = [(0x1C, 0x1B, 0x1C), (0x28, 0x26, 0x27), (0x34, 0x31, 0x32)]
ZINC = [(0x9A, 0xA3, 0xAB), (0xC9, 0xCE, 0xD4), (0xEE, 0xF0, 0xF4)]  # quicksilver sheen
FROST = [(0x9F, 0xD8, 0xE6), (0xC8, 0xEE, 0xF5), (0xF0, 0xFB, 0xFE)]  # coolant frost


def body():
    """Vertical iron staves, 4 px wide, with a seam, a lit left edge and a little wear."""
    rng = random.Random(1010)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for x in range(16):
        stave = x // 4
        base = 2 + (stave * 7 % 3 - 1)
        for y in range(16):
            shade = base
            if x % 4 == 0:
                shade += 1
            elif x % 4 == 3:
                shade -= 1
            if rng.random() < 0.12:
                shade += rng.choice((-1, 1))
            px[x, y] = IRON[max(0, min(4, shade))] + (255,)
    for y in range(16):
        for x in (3, 7, 11, 15):
            px[x, y] = IRON[0] + (255,)
    return img


def band():
    """A riveted iron band: highlight on the top row, shadow on the bottom row, rivets every 4 px on row 1."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            colour = IRON[3] if y > 1 else IRON[4]
            if y == 15 or y == 2:
                colour = IRON[1]
            px[x, y] = colour + (255,)
    for x in range(2, 16, 4):
        px[x, 1] = IRON[1] + (255,)
        px[x, 0] = IRON[2] + (255,)
    return img


def rim():
    """The rolled rim: light with a dark lip, so the top reads as a rolled edge."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            px[x, y] = (IRON[1] if edge == 0 else IRON[3] if edge == 1 else IRON[4]) + (255,)
    rng = random.Random(4242)
    for _ in range(34):
        x, y = rng.randrange(1, 15), rng.randrange(1, 15)
        px[x, y] = rng.choice(FROST) + (255,)
    return img


def inside():
    """Dark steel with a film of silvery quicksilver beads."""
    rng = random.Random(77)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rng.choice(SOOT) + (255,)
    for _ in range(26):
        x, y = rng.randrange(16), rng.randrange(16)
        px[x, y] = rng.choice(ZINC) + (255,)
        if rng.random() < 0.4:
            px[(x + 1) % 16, y] = ZINC[0] + (255,)
    return img


def faces(side=None, up=None, down=None, **explicit):
    """Face -> texture key dict for box(): `side` for the four sides, then up/down, then explicit overrides."""
    out = {}
    for f in ("north", "east", "south", "west"):
        out[f] = side
    out["up"] = up if up else side
    out["down"] = down if down else side
    out.update(explicit)
    return out


def band_box(frm, to, name):
    """A 0.5 px strip around the tub: the long outer face gets the band texture along its width."""
    w = max(to[0] - frm[0], to[2] - frm[2])
    h = to[1] - frm[1]
    el = box(frm, to, "#band", name=name, uv={"north": [0, 0, w, h], "south": [0, 0, w, h], "east": [0, 0, w, h],
                                              "west": [0, 0, w, h], "up": [0, 0, w, 0.5], "down": [0, 0, w, 0.5]})
    return el


RED = [(0.0, (40, 10, 10)), (0.5, (140, 36, 32)), (1.0, (214, 96, 84))]
MAGENTA = [(0.0, (40, 10, 38)), (0.5, (136, 40, 130)), (1.0, (210, 100, 200))]

# Tier id -> (ramp, frame texture (None: generated), blockstate kind)
TIERS = {
    "compressed_stabilizing_bath": (DARK_COPPER, None, "single"),
    "parallel_stabilizing_bath": (RED, "createevenmorerecipes:block/parallel_kinetics/andesite_casing", "row"),
    "routed_stabilizing_bath": (MAGENTA, "createevenmorerecipes:block/routed_parallel_kinetics/andesite_casing", "row"),
}


def model(prefix="stabilizing_bath", frame="createevenmorerecipes:block/steel_casing"):
    els = []
    # Four andesite legs and the base plate.
    for x0, z0 in ((0, 0), (13, 0), (0, 13), (13, 13)):
        els.append(box((x0, 0, z0), (x0 + 3, 4, z0 + 3), "#frame", name="leg"))
    els.append(box((3, 2, 3), (13, 4, 13), "#frame", name="plate"))
    # The tub: floor, then four walls (outside the stave texture, inside the sooty one).
    els.append(box((0.5, 4, 0.5), (15.5, 5, 15.5), faces("#body", up="#inside"), name="floor"))
    els.append(box((0.5, 4, 0.5), (15.5, 14, 2), faces("#body", south="#inside"), name="wall_north"))
    els.append(box((0.5, 4, 14), (15.5, 14, 15.5), faces("#body", north="#inside"), name="wall_south"))
    els.append(box((0.5, 4, 2), (2, 14, 14), faces("#body", east="#inside"), name="wall_west"))
    els.append(box((14, 4, 2), (15.5, 14, 14), faces("#body", west="#inside"), name="wall_east"))
    # Two riveted bands (strips just outside the walls).
    for y0, y1 in ((6, 8), (11, 13)):
        els.append(band_box((0, y0, 0), (16, y1, 0.5), "band_north"))
        els.append(band_box((0, y0, 15.5), (16, y1, 16), "band_south"))
        els.append(band_box((0, y0, 0.5), (0.5, y1, 15.5), "band_west"))
        els.append(band_box((15.5, y0, 0.5), (16, y1, 15.5), "band_east"))
    # The rolled rim on top.
    rim_faces = faces("#rim")
    els.append(box((0, 14, 0), (16, 15, 2), rim_faces, name="rim_north"))
    els.append(box((0, 14, 14), (16, 15, 16), rim_faces, name="rim_south"))
    els.append(box((0, 14, 2), (2, 15, 14), rim_faces, name="rim_west"))
    els.append(box((14, 14, 2), (16, 15, 14), rim_faces, name="rim_east"))
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "frame": frame,
            "body": f"createevenmorerecipes:block/{prefix}/body",
            "band": f"createevenmorerecipes:block/{prefix}/band",
            "rim": f"createevenmorerecipes:block/{prefix}/rim",
            "inside": f"createevenmorerecipes:block/{prefix}/inside",
            "particle": f"createevenmorerecipes:block/{prefix}/body",
        },
        "elements": els,
    }


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot(block):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "createevenmorerecipes:" + block}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "createevenmorerecipes:blocks/" + block,
    }


def tiers():
    from PIL import Image
    for tid, (ramp, frame, kind) in TIERS.items():
        for name, img in (("body", body()), ("band", band()), ("rim", rim())):
            save_texture(f"block/{tid}/{name}", recolour(img, ramp))
        save_texture(f"block/{tid}/inside", inside())
        if frame is None:
            frame = f"createevenmorerecipes:block/{tid}/frame"
            save_texture(f"block/{tid}/frame", recolour(Image.open(TEXTURES / "block/steel_casing.png"), ramp))
        write_model(f"block/{tid}/block", model(tid, frame))
        write_model(f"item/{tid}", {"parent": f"createevenmorerecipes:block/{tid}/block"})
        mdl = f"createevenmorerecipes:block/{tid}/block"
        if kind == "single":
            write_json(ASSETS / f"blockstates/{tid}.json", {"variants": {"": {"model": mdl}}})
        else:
            write_json(ASSETS / f"blockstates/{tid}.json", {"variants": {
                "axis=x": {"model": mdl}, "axis=z": {"model": mdl, "y": 90}}})
            write_json(ASSETS / f"blockstates/{tid}_lane.json", {"variants": {
                f"axis={a},positive={p}": ({"model": mdl} if a == "x" else {"model": mdl, "y": 90})
                for a in ("x", "z") for p in ("false", "true")}})
        write_json(DATA / f"loot_table/blocks/{tid}.json", loot(tid))


def main():
    tiers()
    for name, img in (("body", body()), ("band", band()), ("rim", rim()), ("inside", inside())):
        save_texture("block/stabilizing_bath/" + name, img)
    write_model("block/stabilizing_bath/block", model())
    write_model("item/stabilizing_bath", {"parent": "createevenmorerecipes:block/stabilizing_bath/block"})
    write_json(ASSETS / "blockstates/stabilizing_bath.json",
               {"variants": {"": {"model": "createevenmorerecipes:block/stabilizing_bath/block"}}})
    write_json(DATA / "loot_table/blocks/stabilizing_bath.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "createevenmorerecipes:stabilizing_bath"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "createevenmorerecipes:blocks/stabilizing_bath",
    })


if __name__ == "__main__":
    main()
