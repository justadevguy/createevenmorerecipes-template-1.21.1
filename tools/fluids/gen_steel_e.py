#!/usr/bin/env python3
"""Generates the Fluid Expansion F6b assets (Horton Sphere, Argon Lamp). Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_steel_e.py

Owns (under src/main/resources/):
  assets/createevenmorerecipes/textures/block/fluids/{horton_*,argon_lamp_*}.png
  assets/createevenmorerecipes/models/block/fluids/horton_<column>_<part>.json (16 part models),
      argon_lamp.json, argon_lamp_lit.json
  assets/createevenmorerecipes/models/item/{horton_sphere,argon_lamp}.json
  assets/createevenmorerecipes/blockstates/{horton_sphere,argon_lamp}.json
  data/createevenmorerecipes/loot_table/blocks/{horton_sphere,argon_lamp}.json

Horton Sphere: the blockstate has `column` (single / corner / edge / center: where the block sits in the 2x2 or 3x3 footprint),
`part` (single / bottom / middle / top) and `facing` (turns corner and edge models). Each part model is a shell of 2 px panels on
the exposed sides, a 45 degree post at every exposed corner (so the footprint reads as an octagon), caps with a 2 px inset on the
top and bottom blocks (the poles are narrower than the equator) and, in the bottom blocks, a floor plate raised 4 px on legs at
the corners. Canonical orientation: corner = north + east exposed, edge = north exposed; facing rotates it about Y.
No random: noise comes from hashes, so a rerun leaves `git status` clean.
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_steel_c import S0, S1, S2, S3, S4, brushed, mix, noise, rivet  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"
TEX = ASSETS / "textures/block/fluids"
MODELS = ASSETS / "models/block/fluids"

BR0 = (70, 38, 12)
BR1 = (117, 65, 18)
BR2 = (164, 89, 22)
BR3 = (222, 170, 112)
V0 = (0x3A, 0x1E, 0x66)
V1 = (0x7A, 0x4A, 0xC8)
V2 = (0xB8, 0x8C, 0xF0)
V3 = (0xEA, 0xDC, 0xFF)


def save(img, name):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / f"{name}.png")


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


# ---------- textures ----------

def horton_textures():
    shell = brushed("horton_shell", S2, S3, 0.3)
    for x in range(16):  # weld seam rows
        shell.putpixel((x, 0), S1 + (255,))
        shell.putpixel((x, 1), S4 + (255,))
        shell.putpixel((x, 15), S1 + (255,))
        shell.putpixel((x, 8), mix(S2, S1, 0.5) + (255,))
    for x, y in ((2, 3), (12, 3), (2, 11), (12, 11)):
        rivet(shell, x, y)
    save(shell, "horton_shell")
    leg = brushed("horton_leg", S1, S2, 0.4)
    for y in range(16):
        leg.putpixel((0, y), S0 + (255,))
        leg.putpixel((15, y), S0 + (255,))
    for x in range(16):
        leg.putpixel((x, 0), S3 + (255,))
    save(leg, "horton_leg")
    cap = brushed("horton_cap", S2, S3, 0.3)
    for i in range(16):
        for e in (0, 15):
            cap.putpixel((i, e), S1 + (255,))
            cap.putpixel((e, i), S1 + (255,))
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        rivet(cap, x, y)
    save(cap, "horton_cap")


def lamp_textures():
    iron = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for x in range(16):
        for y in range(16):
            iron.putpixel((x, y), mix(BR1, BR2, noise("argon_iron", x, y) * 0.5) + (255,))
    for x in range(16):
        iron.putpixel((x, 0), BR3 + (255,))
        iron.putpixel((x, 15), BR0 + (255,))
    save(iron, "argon_lamp_iron")
    glass = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for x in range(16):
        for y in range(16):
            edge = x in (0, 15) or y in (0, 15)
            glass.putpixel((x, y), (V2 + (190,)) if edge else (mix(V1, V2, noise("argon_glass", x, y) * 0.4) + (110,)))
    for i in range(2, 6):
        glass.putpixel((i, 2), V3 + (200,))
    save(glass, "argon_lamp_glass")
    glow = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for x in range(16):
        for y in range(16):
            glow.putpixel((x, y), mix(V2, V3, 0.35 + noise("argon_glow", x, y) * 0.65) + (255,))
    save(glow, "argon_lamp_glow")
    mantle = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for x in range(16):
        for y in range(16):
            mantle.putpixel((x, y), mix(V0, V1, noise("argon_mantle", x, y) * 0.5) + (255,))
    save(mantle, "argon_lamp_mantle")


# ---------- models ----------

FACES = ("north", "east", "south", "west", "up", "down")


def box(frm, to, tex, rotation=None):
    el = {"from": [round(v, 3) for v in frm], "to": [round(v, 3) for v in to],
          "faces": {f: {"texture": tex, "cullface": None} for f in FACES}}
    for f in FACES:
        del el["faces"][f]["cullface"]
    if rotation:
        el["rotation"] = rotation
    return el


def diamond(cx, cz, ylo, yhi, tex):
    """A square post turned 45 degrees about Y (the sign of the angle does not matter for a square)."""
    s = 3.4 / 2
    return box((cx - s, ylo, cz - s), (cx + s, yhi, cz + s), tex, {"origin": [cx, 8, cz], "axis": "y", "angle": 45})


def display(scale, rot=(30, 225, 0), trans=(0, 0, 0)):
    return {
        "gui": {"rotation": list(rot), "translation": list(trans), "scale": [scale] * 3},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [scale * 0.7] * 3},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [scale] * 3},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [scale * 0.7] * 3},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [scale * 0.7] * 3},
    }


EXPOSED = {"single": {"n", "e", "s", "w"}, "corner": {"n", "e"}, "edge": {"n"}, "center": set()}
HORTON_TEX = {"particle": f"{MOD}:block/fluids/horton_shell", "shell": f"{MOD}:block/fluids/horton_shell",
              "leg": f"{MOD}:block/fluids/horton_leg", "cap": f"{MOD}:block/fluids/horton_cap"}


def horton_model(column, part):
    ex = EXPOSED[column]
    i = 0 if part == "middle" else 2  # poles are narrower than the equator
    has_bottom = part in ("bottom", "single")
    has_top = part in ("top", "single")
    ylo = 4 if has_bottom else 0
    yhi = 14 if has_top else 16
    n, e, s, w = ("n" in ex, "e" in ex, "s" in ex, "w" in ex)
    trim = 3 + i
    els = []
    if n:
        els.append(box((trim if w else 0, ylo, i), (16 - trim if e else 16, yhi, i + 2), "#shell"))
    if s:
        els.append(box((trim if w else 0, ylo, 14 - i), (16 - trim if e else 16, yhi, 16 - i), "#shell"))
    if w:
        els.append(box((i, ylo, trim if n else 0), (i + 2, yhi, 16 - trim if s else 16), "#shell"))
    if e:
        els.append(box((14 - i, ylo, trim if n else 0), (16 - i, yhi, 16 - trim if s else 16), "#shell"))
    for (a, b, cx, cz) in ((n, e, 16 - i - 2.4, i + 2.4), (e, s, 16 - i - 2.4, 16 - i - 2.4),
                           (s, w, i + 2.4, 16 - i - 2.4), (w, n, i + 2.4, i + 2.4)):
        if a and b:
            els.append(diamond(cx, cz, ylo, yhi, "#shell"))
    fx0, fx1 = (i if w else 0), (16 - i if e else 16)
    fz0, fz1 = (i if n else 0), (16 - i if s else 16)
    if has_top:
        els.append(box((fx0, 14, fz0), (fx1, 16, fz1), "#cap"))
    if has_bottom:
        els.append(box((fx0, 4, fz0), (fx1, 6, fz1), "#cap"))
        if column in ("corner", "single"):  # legs at every exposed corner
            for (a, b, lx, lz) in ((n, e, 11.5, 1.5), (e, s, 11.5, 11.5), (s, w, 1.5, 11.5), (w, n, 1.5, 1.5)):
                if a and b:
                    els.append(box((lx, 0, lz), (lx + 3, 4, lz + 3), "#leg"))
    return {"parent": "minecraft:block/block", "textures": HORTON_TEX, "elements": els}


def lamp_elements(glow):
    core = "#glow" if glow else "#mantle"
    els = [box((4, 0, 4), (12, 1, 12), "#iron"), box((5, 1, 5), (11, 9, 11), "#glass"),
           box((7, 1, 7), (9, 6, 9), core), box((4, 9, 4), (12, 10, 12), "#iron"), box((6, 10, 6), (10, 11, 10), "#iron")]
    for x, z in ((4.5, 4.5), (10.5, 4.5), (4.5, 10.5), (10.5, 10.5)):
        els.append(box((x, 1, z), (x + 1, 9, z + 1), "#iron"))
    return els


def lamp_model(glow):
    return {"parent": "minecraft:block/block", "render_type": "minecraft:translucent",
            "textures": {"particle": f"{MOD}:block/fluids/argon_lamp_iron", "iron": f"{MOD}:block/fluids/argon_lamp_iron",
                         "glass": f"{MOD}:block/fluids/argon_lamp_glass", "glow": f"{MOD}:block/fluids/argon_lamp_glow",
                         "mantle": f"{MOD}:block/fluids/argon_lamp_mantle"},
            "elements": lamp_elements(glow)}


def loot(item_id):
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{item_id}"}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]}


def main():
    horton_textures()
    lamp_textures()

    # Horton Sphere
    variants = {}
    for column in EXPOSED:
        for part in ("single", "bottom", "middle", "top"):
            write_json(MODELS / f"horton_{column}_{part}.json", horton_model(column, part))
            for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
                v = {"model": f"{MOD}:block/fluids/horton_{column}_{part}"}
                if y and column in ("corner", "edge"):
                    v["y"] = y
                variants[f"column={column},facing={facing},part={part}"] = v
    write_json(ASSETS / "blockstates/horton_sphere.json", {"variants": variants})
    write_json(ASSETS / "models/item/horton_sphere.json", {
        "parent": f"{MOD}:block/fluids/horton_single_single", "display": display(0.6, trans=(0, -1, 0))})
    write_json(DATA / "loot_table/blocks/horton_sphere.json", loot("horton_sphere"))

    # Argon Lamp (blockstate rotations copied from the Gas Lamp's)
    gas = json.loads((ASSETS / "blockstates/gas_lamp.json").read_text())
    lamp_variants = {}
    for key, v in gas["variants"].items():
        nv = dict(v)
        nv["model"] = v["model"].replace("block/millworks/gas_lamp", f"block/fluids/argon_lamp")
        lamp_variants[key] = nv
    write_json(MODELS / "argon_lamp.json", lamp_model(False))
    write_json(MODELS / "argon_lamp_lit.json", lamp_model(True))
    write_json(ASSETS / "blockstates/argon_lamp.json", {"variants": lamp_variants})
    write_json(ASSETS / "models/item/argon_lamp.json", {"parent": f"{MOD}:block/fluids/argon_lamp_lit"})
    write_json(DATA / "loot_table/blocks/argon_lamp.json", loot("argon_lamp"))


if __name__ == "__main__":
    main()
