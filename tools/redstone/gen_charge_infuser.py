#!/usr/bin/env python3
"""Generates the Charge Infuser (Redstone R4) and its tiers' (R11d) assets: textures, models, blockstate, item model and loot table.

Usage (from the repo root): python3 tools/redstone/gen_charge_infuser.py

Models (models/block/charge_infuser/): block.json is the static body drawn with the shaft along X (a Steel Casing base,
two end plates, two steel poles and a hopper slot on top; the blockstate turns it with y 90 for a Z shaft),
block_working.json the same with arcing red glow on the pole faces (emissive, cutout), armature.json the copper-wound
rotor spinning with the shaft (authored along Y for Flywheel, which turns it to the axis) and armature_x.json /
armature_z.json the same rotor authored along X / Z for the renderer used without Flywheel, item.json body and rotor.
Textures (textures/block/charge_infuser/): winding, pole and glow, drawn here with fixed patterns, so a rerun changes
nothing. The casing is the mod's own Steel Casing texture.

Tiers (R11d): compressed_charge_infuser (dark steel casing, dark copper winding), parallel_charge_infuser and
routed_charge_infuser (the Parallel / Routed tiers' andesite casing, the plain winding) get the same models under
models/block/<id>/, textures/block/<id>/ for what differs, a blockstate, item model and loot table each. The two lanes
(parallel_charge_infuser_lane, routed_charge_infuser_lane, no item, no loot table) reuse the master's models and
blockstate variants (the lane's extra "positive" property is not part of the variant keys).
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, TEXTURES as TEXTURE_DIR, box, recolour, save_texture, write_model

BASE = "charge_infuser"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEXTURES = {
    "casing": "%s:block/steel_casing" % MOD,
    "pole": "%s:block/%s/pole" % (MOD, BASE),
    "winding": "%s:block/%s/winding" % (MOD, BASE),
    "glow": "%s:block/%s/glow" % (MOD, BASE),
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
}
STEEL_DARK = [(0.0, (18, 20, 26)), (0.5, (52, 56, 66)), (1.0, (104, 110, 124))]
# id -> (casing source: None = this tier's own generated texture, or a mod texture path; dark winding)
TIERS = {
    "compressed_charge_infuser": ("dark", True),
    "parallel_charge_infuser": ("block/parallel_kinetics/andesite_casing", False),
    "routed_charge_infuser": ("block/routed_parallel_kinetics/andesite_casing", False),
}
LANES = {"parallel_charge_infuser": "parallel_charge_infuser_lane", "routed_charge_infuser": "routed_charge_infuser_lane"}
GLOW_DATA = {"block_light": 15, "sky_light": 15, "ambient_occlusion": False}


# ---- Textures -------------------------------------------------------------------------------------------------------

def _hash(x, y, salt):
    return ((x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)) & 0xFF


def pole_texture():
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = 96 + (_hash(x, y, 1) % 14) - 7
            if x in (0, 15) or y in (0, 15):
                v -= 28
            elif x in (1, 14) or y in (1, 14):
                v += 12
            # Laminated plates: a dark seam every four rows.
            if y % 4 == 3 and 1 < x < 14:
                v -= 18
            px[x, y] = (v, v + 3, v + 10, 255)
    return img


def winding_texture(dark=False):
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            row = y % 3
            if row == 0:
                c = (112, 58, 32)
            elif row == 1:
                c = (200, 116, 66)
            else:
                c = (158, 86, 48)
            n = (_hash(x, y, 2) % 9) - 4
            # A bright strand every few columns where the wire crosses.
            if (x + y // 3) % 5 == 0:
                c = (226, 150, 96)
            if dark:
                c = tuple(round(v * 0.62) for v in c)
            px[x, y] = (max(0, min(255, c[0] + n)), max(0, min(255, c[1] + n)), max(0, min(255, c[2] + n)), 255)
    return img


def glow_texture():
    """Red arcs with a hot yellow-white core on a transparent background (the working glow)."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    # Three jagged arcs, as (x, y) paths.
    arcs = [
        [(1, 4), (2, 5), (3, 5), (4, 6), (5, 6), (6, 7), (7, 7), (8, 8), (9, 8), (10, 9), (11, 9), (12, 10), (13, 10), (14, 11)],
        [(1, 10), (2, 9), (3, 9), (4, 8), (5, 8), (6, 9), (7, 10), (8, 10), (9, 11), (10, 11), (11, 12), (12, 12), (14, 13)],
        [(3, 2), (4, 3), (5, 3), (6, 4), (7, 5), (8, 5), (9, 6), (10, 6), (11, 5), (12, 4), (13, 4)],
    ]
    for path in arcs:
        for x, y in path:
            for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < 16 and 0 <= ny < 16 and px[nx, ny][3] == 0:
                    px[nx, ny] = (214, 24, 24, 150)
            px[x, y] = (255, 70, 40, 255)
    for path in arcs:
        for i, (x, y) in enumerate(path):
            if i % 2 == 0:
                px[x, y] = (255, 232, 150, 255)
    return img


# ---- Models ---------------------------------------------------------------------------------------------------------

def body(working):
    e = [
        box([0, 0, 0], [16, 4, 16], "#casing", name="base"),
        # End plates the shaft passes through.
        box([0, 4, 2], [2, 12, 14], "#casing", name="plate_west"),
        box([14, 4, 2], [16, 12, 14], "#casing", name="plate_east"),
        # The steel poles either side of the rotor.
        box([2, 4, 2], [14, 12, 4], "#pole", name="pole_north"),
        box([2, 4, 12], [14, 12, 14], "#pole", name="pole_south"),
        # Top plate with a slot the items drop through.
        box([2, 12, 2], [14, 14, 14], "#casing", name="top"),
        box([5, 14, 5], [11, 15, 11], "#pole", name="slot_rim"),
    ]
    if working:
        glow_face = {"uv": [2, 4, 14, 12], "texture": "#glow", "neoforge_data": GLOW_DATA}
        e.append({"name": "arc_north", "from": [2, 4, 4], "to": [14, 12, 4.02], "faces": {"south": dict(glow_face)}})
        e.append({"name": "arc_south", "from": [2, 4, 11.98], "to": [14, 12, 12], "faces": {"north": dict(glow_face)}})
    return e


def armature_y():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    axis = {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"}
    return [
        # The shaft through the whole block.
        box([6, 0, 6], [10, 16, 10], axis,
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        # The copper-wound rotor between the poles, with a flange at each end.
        box([4.5, 4, 4.5], [11.5, 12, 11.5], "#winding", name="coil"),
        box([4, 3.5, 4], [12, 4.5, 12], "#pole", name="flange_low"),
        box([4, 11.5, 4], [12, 12.5, 12], "#pole", name="flange_high"),
    ]


FACE_MAP = {
    # Y-authored -> X-authored: swap the x and y coordinates.
    "x": ((1, 0, 2), {"up": "east", "down": "west", "east": "up", "west": "down", "north": "north", "south": "south"}),
    # Y-authored -> Z-authored: swap y and z.
    "z": ((0, 2, 1), {"up": "south", "down": "north", "south": "up", "north": "down", "east": "east", "west": "west"}),
}


def turned(elements, axis):
    perm, faces = FACE_MAP[axis]
    out = []
    for el in elements:
        frm = [el["from"][i] for i in perm]
        to = [el["to"][i] for i in perm]
        out.append({**el, "from": frm, "to": to, "faces": {faces[f]: v for f, v in el["faces"].items()}})
    return out


def model(elements, keys, render_type=None, tex=TEXTURES):
    out = {"parent": "minecraft:block/block", "textures": {k: tex[k] for k in keys} | {"particle": tex["casing"]}}
    if render_type:
        out["render_type"] = render_type
    out["elements"] = elements
    return out


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def tier_textures(tier):
    """The texture map of a tier: its own casing and winding, the plain pole, glow and shaft."""
    source, dark = TIERS[tier]
    tex = dict(TEXTURES)
    if source == "dark":
        from PIL import Image
        steel = Image.open(TEXTURE_DIR / "block/steel_casing.png").convert("RGBA")
        save_texture("block/%s/casing" % tier, recolour(steel, STEEL_DARK))
        tex["casing"] = "%s:block/%s/casing" % (MOD, tier)
    else:
        tex["casing"] = "%s:%s" % (MOD, source)
    if dark:
        save_texture("block/%s/winding" % tier, winding_texture(True))
        tex["winding"] = "%s:block/%s/winding" % (MOD, tier)
    return tex


def write_models(base, tex):
    body_keys = ("casing", "pole")
    arm_keys = ("pole", "winding", "axis", "axis_top")
    write_model("block/%s/block" % base, model(body(False), body_keys, tex=tex))
    write_model("block/%s/block_working" % base, model(body(True), body_keys + ("glow",), "minecraft:cutout", tex=tex))
    write_model("block/%s/armature" % base, model(armature_y(), arm_keys, tex=tex))
    write_model("block/%s/armature_x" % base, model(turned(armature_y(), "x"), arm_keys, tex=tex))
    write_model("block/%s/armature_z" % base, model(turned(armature_y(), "z"), arm_keys, tex=tex))
    write_model("block/%s/item" % base, model(body(False) + turned(armature_y(), "x"),
                                               tuple(dict.fromkeys(body_keys + arm_keys)), tex=tex))


def write_blockstate(block_id, model_base):
    variants = {}
    for axis, rot in (("x", 0), ("z", 90)):
        for working in ("false", "true"):
            v = {"model": "%s:block/%s/%s" % (MOD, model_base, "block_working" if working == "true" else "block")}
            if rot:
                v["y"] = rot
            variants["axis=%s,working=%s" % (axis, working)] = v
    write_json(ASSETS / "blockstates" / (block_id + ".json"), {"variants": variants})


def write_item_and_loot(block_id, model_base):
    write_json(ASSETS / "models/item" / (block_id + ".json"), {"parent": "%s:block/%s/item" % (MOD, model_base)})
    write_json(DATA / "loot_table/blocks" / (block_id + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    })


def main():
    save_texture("block/%s/pole" % BASE, pole_texture())
    save_texture("block/%s/winding" % BASE, winding_texture())
    save_texture("block/%s/glow" % BASE, glow_texture())

    write_models(BASE, TEXTURES)
    write_blockstate(BASE, BASE)
    write_item_and_loot(BASE, BASE)
    for tier in TIERS:
        write_models(tier, tier_textures(tier))
        write_blockstate(tier, tier)
        write_item_and_loot(tier, tier)
        if tier in LANES:
            write_blockstate(LANES[tier], tier)
    print("Wrote the Charge Infuser textures, models, blockstates, item models and loot tables (plain and tiers).")


if __name__ == "__main__":
    main()
