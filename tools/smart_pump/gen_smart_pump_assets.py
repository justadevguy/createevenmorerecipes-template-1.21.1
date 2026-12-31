#!/usr/bin/env python3
"""Generates the Smart Mechanical Pump's assets (textures, models, blockstates, loot tables).

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/smart_pump/gen_smart_pump_assets.py

14 blocks: `smart_mechanical_pump` (Create's copper pump) and `<prefix>smart_mechanical_pump` for every fluid tier
(iron_, galvanized_, bronze_, cast_iron_, steel_, blazesteel_, compressed_, compressed_iron_, ...).

Textures (`textures/block/smart_pump/`): `<prefix>pump.png` is the tier's own pump texture (Create's for the base, the
repo's `block/<prefix>fluid_pipe/pump.png` for the tiers; 32x32) with a brass smart-pipe accent on the flange: a brass
ring around the opening on the end faces (UV 0..6 x 0..6 of the 0..16 space = px 0..11) and a brass band around the
flange's side (UV 6.5..8 x 0..6 = px 13..15 x 0..11). The cog regions of the sheet are left untouched, so the item
model (which has the cog baked in) still shows the tier's cog. The brass is Create's smart pipe brass, the same for every
tier. `display.png` is the dark 16x16 display plate for the mB/t label.

Models (`models/block/smart_pump/{block_base,item_base}.json`): Create's `mechanical_pump/block.json` / `item.json`
elements, verbatim, plus two display plates. In the block model they sit on the input flange's north and south faces (model space; the top and bottom of a
horizontal pump)
(fixed positions, see `smart_pump/SmartPumpGeometry.java`, which draws the label text just outside them). In the item
model (the pump lies along X there, the cog is part of the model) they sit on the top of both flanges instead, because
the block model's positions would be inside the flange. The plates sample the band rows 6..9 of display.png. Per id:
`models/block/<id>/{block,item}.json` (children overriding the texture keys `4` and `particle`) and
`models/item/<id>.json`. The rotating cog is not part of the block model (Java renders it from the tier's cog partial).

Blockstates and loot tables copy the Bronze Mechanical Pump's.

Everything is deterministic, so a rerun changes nothing.
"""

import json
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEX = ASSETS / "textures/block"
OUT_TEX = TEX / "smart_pump"
MOD = "createevenmorerecipes"
CREATE_JARS = sorted(p for p in (Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create").glob(
    "create-1.21.1/*/*/create-1.21.1-*.jar") if not p.name.endswith("-sources.jar"))

PREFIXES = ["", "iron_", "galvanized_", "pvc_", "bronze_", "cast_iron_", "steel_", "stainless_steel_", "titanium_", "blazesteel_", "compressed_",
            "compressed_iron_", "compressed_galvanized_", "compressed_bronze_", "compressed_cast_iron_",
            "compressed_steel_", "compressed_titanium_", "compressed_blazesteel_", "ptfe_", "compressed_ptfe_"]

# Create's smart pipe brass (textures/block/smart_pipe_1/2.png).
BRASS_SHADOW = (191, 142, 85, 255)
BRASS_MID = (228, 183, 99, 255)
BRASS_LIGHT = (247, 203, 108, 255)
BRASS_SHINE = (255, 235, 140, 255)

DISPLAY_GLASS = (13, 17, 19, 255)
DISPLAY_SHEEN = (22, 29, 32, 255)

PLATE_UV = [0, 6, 16, 10]   # band of display.png the plates show
EDGE_UV = [4, 7, 5, 8]      # a dark pixel for the plates' plain edges


def jar_text(path):
    if not CREATE_JARS:
        raise SystemExit("Create's jar is not in the Gradle cache; run ./gradlew compileJava first")
    with zipfile.ZipFile(CREATE_JARS[-1]) as z:
        return z.read(path)


def jar_image(path):
    import io
    return Image.open(io.BytesIO(jar_text(path))).convert("RGBA")


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


# ---- Textures -------------------------------------------------------------------------------------------------------

def smart_pump_texture(src):
    img = src.copy()
    px = img.load()
    # End faces (px 0..11 square): brass ring right inside the rim, lit from the top left.
    for i in range(1, 11):
        for x, y in ((i, 1), (1, i), (i, 10), (10, i)):
            if y == 1 or x == 1:
                c = BRASS_LIGHT
            else:
                c = BRASS_SHADOW
            px[x, y] = c
    for x, y in ((1, 1), (10, 1), (1, 10), (10, 10)):
        px[x, y] = BRASS_SHINE
    for x, y in ((2, 2), (9, 2), (2, 9), (9, 9)):
        px[x, y] = BRASS_MID
    # Side faces (px 13..15 x 0..11): brass band along the middle column.
    for y in range(1, 11):
        px[14, y] = BRASS_SHADOW if y in (1, 10) else BRASS_MID
    for y in (2, 9):
        px[14, y] = BRASS_LIGHT
    return img


def display_texture():
    img = Image.new("RGBA", (16, 16), DISPLAY_GLASS)
    px = img.load()
    for x in range(1, 15):
        px[x, 7] = DISPLAY_SHEEN  # glass sheen across the band the plates show
    # 1 px brass border; the band rows 6..9 get their own top and bottom rim so the 10x2 voxel plate is framed.
    for x in range(16):
        for y in (0, 6):
            px[x, y] = BRASS_LIGHT
        for y in (9, 15):
            px[x, y] = BRASS_SHADOW
    for y in range(16):
        px[0, y] = BRASS_LIGHT if y < 8 else BRASS_SHADOW
        px[15, y] = BRASS_SHADOW
    return img


# ---- Models ---------------------------------------------------------------------------------------------------------

def plate(frm, to, outward):
    faces = {}
    for d in ("north", "east", "south", "west", "up", "down"):
        if d == outward:
            faces[d] = {"uv": list(PLATE_UV), "texture": "#plate"}
        elif d == {"west": "east", "east": "west", "north": "south", "south": "north", "up": "down"}[outward]:
            continue  # against the flange
        else:
            faces[d] = {"uv": list(EDGE_UV), "texture": "#plate"}
    return {"from": frm, "to": to, "faces": faces}


def item_plate(frm, to):
    p = plate(frm, to, "up")
    p["faces"]["up"]["rotation"] = 90  # the long side runs along z
    return p


def base_model(src_path, plates):
    model = json.loads(jar_text(src_path))
    model["textures"] = {
        "4": "%s:block/smart_pump/pump" % MOD,
        "plate": "%s:block/smart_pump/display" % MOD,
        "particle": "%s:block/smart_pump/pump" % MOD,
    }
    model["elements"] = model["elements"] + plates
    return model


def main():
    OUT_TEX.mkdir(parents=True, exist_ok=True)
    display_texture().save(OUT_TEX / "display.png")

    write_json(ASSETS / "models/block/smart_pump/block_base.json", base_model(
        "assets/create/models/block/mechanical_pump/block.json",
        [plate([3, 0.5, 1.9], [13, 2.5, 2], "north"), plate([3, 0.5, 14], [13, 2.5, 14.1], "south")]))
    write_json(ASSETS / "models/block/smart_pump/item_base.json", base_model(
        "assets/create/models/block/mechanical_pump/item.json",
        [item_plate([0.5, 14, 3], [2.5, 14.1, 13]), item_plate([13.5, 14, 3], [15.5, 14.1, 13])]))

    blockstate = json.loads((ASSETS / "blockstates/bronze_mechanical_pump.json").read_text())
    loot = json.loads((DATA / "loot_table/blocks/bronze_mechanical_pump.json").read_text())

    for prefix in PREFIXES:
        bid = prefix + "smart_mechanical_pump"
        if prefix:
            src = Image.open(TEX / (prefix + "fluid_pipe") / "pump.png").convert("RGBA")
        else:
            src = jar_image("assets/create/textures/block/pump.png")
        smart_pump_texture(src).save(OUT_TEX / (prefix + "pump.png"))

        tex = {"4": "%s:block/smart_pump/%spump" % (MOD, prefix),
               "particle": "%s:block/smart_pump/%spump" % (MOD, prefix)}
        write_json(ASSETS / "models/block" / bid / "block.json",
                   {"parent": "%s:block/smart_pump/block_base" % MOD, "textures": tex})
        write_json(ASSETS / "models/block" / bid / "item.json",
                   {"parent": "%s:block/smart_pump/item_base" % MOD, "textures": tex})
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": "%s:block/%s/item" % (MOD, bid)})

        bs = {"variants": {k: dict(v, model="%s:block/%s/block" % (MOD, bid))
                           for k, v in blockstate["variants"].items()}}
        write_json(ASSETS / "blockstates" / (bid + ".json"), bs)

        text = json.dumps(loot).replace("bronze_mechanical_pump", bid)
        write_json(DATA / "loot_table/blocks" / (bid + ".json"), json.loads(text))

    print("wrote %d smart pumps" % len(PREFIXES))


if __name__ == "__main__":
    main()
