#!/usr/bin/env python3
"""Generates all textures, models, blockstates, and loot tables for the Titanium update.

Usage (from the repo root, needs Pillow):
    python3 tools/titanium/gen_titanium_assets.py

Deterministic (hash noise only, no random), so a rerun leaves `git status` clean.
"""

import json
import shutil
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEX = ASSETS / "textures"
MOD = "createevenmorerecipes"

# Titanium palette: bright cool aerospace silver-lavender
TITANIUM_RAMP = [
    (0.00, (0x3A, 0x3D, 0x4D)),
    (0.25, (0x69, 0x6F, 0x88)),
    (0.55, (0x9E, 0xA6, 0xC2)),
    (0.80, (0xCD, 0xD4, 0xEA)),
    (1.00, (0xEC, 0xF0, 0xFC)),
]
GREY_SPREAD = 40


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def is_grey(p):
    return max(p[:3]) - min(p[:3]) <= GREY_SPREAD


def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def noise(x, y, salt=0):
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def recolour_image(img, ramp, grey_only=False, lo=None, hi=None):
    img = img.convert("RGBA")
    src = img.load()
    lums = [
        luminance(src[x, y])
        for y in range(img.height)
        for x in range(img.width)
        if src[x, y][3] > 0 and (not grey_only or is_grey(src[x, y]))
    ]
    if not lums:
        return img
    lo = min(lums) if lo is None else lo
    hi = max(lums) if hi is None else hi
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                continue
            if grey_only and not is_grey(p):
                px[x, y] = p
            else:
                px[x, y] = ramp_colour(ramp, (luminance(p) - lo) / span) + (p[3],)
    return out


def recolour_file(src_rel, dst_rel, ramp=TITANIUM_RAMP, grey_only=False):
    src = TEX / src_rel
    dst = TEX / dst_rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.open(src).convert("RGBA")
    recolour_image(img, ramp, grey_only=grey_only).save(dst)


def recolour_set(pairs, ramp=TITANIUM_RAMP):
    """Recolour a set of textures together using 1st-99th percentile luminance of grey pixels."""
    images = [(Image.open(src).convert("RGBA"), dst) for src, dst in pairs]
    lums = sorted(luminance(p) for img, _ in images for p in img.getdata() if p[3] > 0 and is_grey(p))
    lo = lums[int(len(lums) * 0.01)]
    hi = lums[min(len(lums) - 1, int(len(lums) * 0.99))]
    for img, dst in images:
        dst.parent.mkdir(parents=True, exist_ok=True)
        recolour_image(img, ramp, grey_only=True, lo=lo, hi=hi).save(dst)


def draw_titanium_sponge():
    """Porous metallic sponge lump in Titanium tones."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    cx, cy = 7.5, 7.8
    outline = (0x24, 0x26, 0x33, 255)
    for y in range(16):
        for x in range(16):
            dx = (x - cx) / 5.4
            dy = (y - cy) / 4.8
            r = (dx * dx + dy * dy) ** 0.5 + (noise(x, y, 31) - 0.5) * 0.25
            if r <= 1.08:
                if r > 0.92:
                    px[x, y] = outline
                else:
                    # Porous pits
                    pit = noise(x, y, 77)
                    if pit < 0.22:
                        px[x, y] = ramp_colour(TITANIUM_RAMP, 0.08) + (255,)
                    elif pit < 0.36:
                        px[x, y] = ramp_colour(TITANIUM_RAMP, 0.28) + (255,)
                    else:
                        shade = 0.55 + 0.35 * (1.0 - (x + y) / 24.0) + (noise(x, y, 19) - 0.5) * 0.15
                        px[x, y] = ramp_colour(TITANIUM_RAMP, shade) + (255,)
    dst = TEX / "item/titanium_sponge.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)


def draw_titanium_lamp():
    """Titanium-framed industrial lamp with cool cyan-white glow."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    frame_dark = (0x3A, 0x3D, 0x4D, 255)
    frame_mid = (0x69, 0x6F, 0x88, 255)
    frame_hi = (0xCD, 0xD4, 0xEA, 255)
    glow_edge = (0xA8, 0xE6, 0xF8, 255)
    glow_mid = (0xD8, 0xF5, 0xFF, 255)
    glow_core = (0xF8, 0xFE, 0xFF, 255)
    for y in range(16):
        for x in range(16):
            border = x in (0, 15) or y in (0, 15)
            inner_frame = x in (1, 14) or y in (1, 14) or (x in (2, 13) and y in (2, 13))
            cage = (x in (7, 8) or y in (7, 8)) and not (4 <= x <= 11 and 4 <= y <= 11)
            if border:
                px[x, y] = frame_dark
            elif inner_frame or cage:
                px[x, y] = frame_hi if (x + y < 15) else frame_mid
            else:
                d = max(abs(x - 7.5), abs(y - 7.5))
                if d <= 2.5:
                    px[x, y] = glow_core
                elif d <= 4.5:
                    px[x, y] = glow_mid
                else:
                    px[x, y] = glow_edge
    dst = TEX / "block/titanium_decor/titanium_lamp.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)


def copy_json(src_path, dst_path, replacements):
    text = src_path.read_text(encoding="utf-8")
    for old, new in replacements:
        text = text.replace(old, new)
    dst_path.parent.mkdir(parents=True, exist_ok=True)
    dst_path.write_text(text, encoding="utf-8")


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def generate_textures():
    # Simple item recolours
    for src, dst in (
        ("item/steel_ingot.png", "item/titanium_ingot.png"),
        ("item/cast_iron_nugget.png", "item/titanium_nugget.png"),
        ("item/steel_sheet.png", "item/titanium_sheet.png"),
        ("item/steel_rod.png", "item/titanium_rod.png"),
        ("item/steel_gear.png", "item/titanium_gear.png"),
        ("item/steel_bolts.png", "item/titanium_bolts.png"),
        ("item/steel_spring.png", "item/titanium_spring.png"),
        ("item/iron_offcuts.png", "item/titanium_offcuts.png"),
        ("item/steel_canister.png", "item/titanium_canister.png"),
        ("item/infrastructure/steel_door.png", "item/infrastructure/titanium_door.png"),
    ):
        recolour_file(src, dst, grey_only=("canister" in dst))

    draw_titanium_sponge()
    draw_titanium_lamp()

    # Block recolours: sheet block, casing, decor
    for src, dst in (
        ("block/steel_sheet_block.png", "block/titanium_sheet_block.png"),
        ("block/steel_casing.png", "block/titanium_casing.png"),
        ("block/steel_casing_connected.png", "block/titanium_casing_connected.png"),
        ("block/steel_casing_end.png", "block/titanium_casing_end.png"),
        ("block/steel_casing_opening.png", "block/titanium_casing_opening.png"),
        ("block/steel_encased_cogwheel_side.png", "block/titanium_encased_cogwheel_side.png"),
        ("block/steel_encased_cogwheel_side_connected.png", "block/titanium_encased_cogwheel_side_connected.png"),
        ("block/steel_decor/steel_catwalk.png", "block/titanium_decor/titanium_catwalk.png"),
        ("block/steel_decor/steel_catwalk_plate.png", "block/titanium_decor/titanium_catwalk_plate.png"),
        ("block/steel_decor/steel_grating.png", "block/titanium_decor/titanium_grating.png"),
        ("block/infrastructure/steel_plating.png", "block/infrastructure/titanium_plating.png"),
        ("block/infrastructure/steel_bars.png", "block/infrastructure/titanium_bars.png"),
        ("block/infrastructure/steel_door_bottom.png", "block/infrastructure/titanium_door_bottom.png"),
        ("block/infrastructure/steel_door_top.png", "block/infrastructure/titanium_door_top.png"),
    ):
        recolour_file(src, dst, grey_only=("casing" in dst or "door" in dst))

    # FluidTier texture sets (plain + compressed)
    plain_pairs, comp_pairs = [], []
    for folder in ("fluid_tank", "fluid_pipe", "steam_engine"):
        for src in sorted((TEX / "block" / f"steel_{folder}").glob("*.png")):
            plain_pairs.append((src, TEX / "block" / f"titanium_{folder}" / src.name))
        for src in sorted((TEX / "block" / f"compressed_steel_{folder}").glob("*.png")):
            comp_pairs.append((src, TEX / "block" / f"compressed_titanium_{folder}" / src.name))
    recolour_set(plain_pairs)
    recolour_set(comp_pairs)


def mirror_block(src_id, dst_id, extra_replacements=(), has_item=True, model_subdir=None):
    rep = [(src_id, dst_id), *extra_replacements]
    copy_json(ASSETS / "blockstates" / f"{src_id}.json", ASSETS / "blockstates" / f"{dst_id}.json", rep)
    if has_item:
        copy_json(ASSETS / "models/item" / f"{src_id}.json", ASSETS / "models/item" / f"{dst_id}.json", rep)
    copy_json(DATA / "loot_table/blocks" / f"{src_id}.json", DATA / "loot_table/blocks" / f"{dst_id}.json", rep)
    if model_subdir:
        src_dir = ASSETS / "models/block" / model_subdir
        dst_dir = ASSETS / "models/block" / model_subdir.replace(src_id, dst_id)
        for p in sorted(src_dir.rglob("*.json")):
            copy_json(p, dst_dir / p.relative_to(src_dir), rep)
    else:
        src_m = ASSETS / "models/block" / f"{src_id}.json"
        if src_m.exists():
            copy_json(src_m, ASSETS / "models/block" / f"{dst_id}.json", rep)


def generate_assets():
    # Plain item models
    for item in (
        "titanium_sponge", "titanium_ingot", "titanium_nugget", "titanium_sheet",
        "titanium_rod", "titanium_gear", "titanium_bolts", "titanium_spring",
        "titanium_offcuts", "titanium_canister",
    ):
        write_json(ASSETS / "models/item" / f"{item}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{item}"},
        })

    # Sheet block
    mirror_block("steel_sheet_block", "titanium_sheet_block")

    # Fluid tiers (base + compressed)
    fluid_parts = (
        ("fluid_tank", True),
        ("steam_engine", True),
        ("fluid_pipe", True),
        ("encased_fluid_pipe", False),
        ("glass_fluid_pipe", False),
        ("mechanical_pump", True),
        ("smart_fluid_pipe", True),
        ("fluid_valve", True),
    )
    for prefix_src, prefix_dst in (("steel_", "titanium_"), ("compressed_steel_", "compressed_titanium_")):
        for part, has_item in fluid_parts:
            src_id = prefix_src + part
            dst_id = prefix_dst + part
            extra = [("steel_", "titanium_")] if prefix_src == "compressed_steel_" else ()
            mirror_block(src_id, dst_id, extra_replacements=extra, has_item=has_item, model_subdir=src_id)

    # Casing + encased shaft/cogwheels (mirror Cast Iron)
    for suffix in ("casing", "encased_shaft", "encased_cogwheel", "encased_large_cogwheel"):
        src_id = "cast_iron_" + suffix
        dst_id = "titanium_" + suffix
        copy_json(ASSETS / "blockstates" / f"{src_id}.json", ASSETS / "blockstates" / f"{dst_id}.json", [(src_id, dst_id), ("cast_iron_", "titanium_")])
        copy_json(ASSETS / "models/item" / f"{src_id}.json", ASSETS / "models/item" / f"{dst_id}.json", [(src_id, dst_id), ("cast_iron_", "titanium_")])
        copy_json(DATA / "loot_table/blocks" / f"{src_id}.json", DATA / "loot_table/blocks" / f"{dst_id}.json", [(src_id, dst_id)])
        for p in sorted((ASSETS / "models/block").glob(f"{src_id}*.json")):
            copy_json(p, ASSETS / "models/block" / p.name.replace("cast_iron_", "titanium_"), [("cast_iron_", "titanium_")])

    # Hardware storage blocks
    for suffix in ("bolt_keg", "rod_bundle", "gear_crate", "spring_crate"):
        src_id = "steel_" + suffix
        dst_id = "titanium_" + suffix
        copy_json(ASSETS / "blockstates" / f"{src_id}.json", ASSETS / "blockstates" / f"{dst_id}.json", [("steel_", "titanium_")])
        copy_json(ASSETS / "models/item" / f"{src_id}.json", ASSETS / "models/item" / f"{dst_id}.json", [("steel_", "titanium_")])
        copy_json(DATA / "loot_table/blocks" / f"{src_id}.json", DATA / "loot_table/blocks" / f"{dst_id}.json", [("steel_", "titanium_")])
        for p in sorted((ASSETS / "models/block").glob(f"{src_id}*.json")):
            copy_json(p, ASSETS / "models/block" / p.name.replace("steel_", "titanium_"), [("steel_", "titanium_")])

    # Decor: plating (+ slab, stairs, wall), bars, door
    for suffix in ("plating", "plating_slab", "plating_stairs", "plating_wall", "bars", "door"):
        src_id = "steel_" + suffix
        dst_id = "titanium_" + suffix
        copy_json(ASSETS / "blockstates" / f"{src_id}.json", ASSETS / "blockstates" / f"{dst_id}.json", [("steel_", "titanium_")])
        copy_json(ASSETS / "models/item" / f"{src_id}.json", ASSETS / "models/item" / f"{dst_id}.json", [("steel_", "titanium_")])
        copy_json(DATA / "loot_table/blocks" / f"{src_id}.json", DATA / "loot_table/blocks" / f"{dst_id}.json", [("steel_", "titanium_")])
    for p in sorted((ASSETS / "models/block/infrastructure").glob("steel_plating*.json")):
        copy_json(p, ASSETS / "models/block/infrastructure" / p.name.replace("steel_", "titanium_"), [("steel_", "titanium_")])
    for p in sorted((ASSETS / "models/block/infrastructure").glob("steel_bars*.json")):
        copy_json(p, ASSETS / "models/block/infrastructure" / p.name.replace("steel_", "titanium_"), [("steel_", "titanium_")])
    for p in sorted((ASSETS / "models/block/infrastructure").glob("steel_door*.json")):
        copy_json(p, ASSETS / "models/block/infrastructure" / p.name.replace("steel_", "titanium_"), [("steel_", "titanium_")])

    # Decor: catwalk, catwalk_stairs, grating
    for suffix in ("catwalk", "catwalk_stairs", "grating"):
        src_id = "steel_" + suffix
        dst_id = "titanium_" + suffix
        copy_json(ASSETS / "blockstates" / f"{src_id}.json", ASSETS / "blockstates" / f"{dst_id}.json", [("steel_", "titanium_")])
        copy_json(ASSETS / "models/item" / f"{src_id}.json", ASSETS / "models/item" / f"{dst_id}.json", [("steel_", "titanium_")])
        copy_json(DATA / "loot_table/blocks" / f"{src_id}.json", DATA / "loot_table/blocks" / f"{dst_id}.json", [("steel_", "titanium_")])
        for p in sorted((ASSETS / "models/block").glob(f"{src_id}*.json")):
            copy_json(p, ASSETS / "models/block" / p.name.replace("steel_", "titanium_"), [("steel_decor", "titanium_decor"), ("steel_", "titanium_")])

    # Decor: titanium_lamp
    write_json(ASSETS / "blockstates/titanium_lamp.json", {"variants": {"": {"model": f"{MOD}:block/titanium_lamp"}}})
    write_json(ASSETS / "models/block/titanium_lamp.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{MOD}:block/titanium_decor/titanium_lamp"},
    })
    write_json(ASSETS / "models/item/titanium_lamp.json", {"parent": f"{MOD}:block/titanium_lamp"})
    copy_json(DATA / "loot_table/blocks/steel_sheet_block.json", DATA / "loot_table/blocks/titanium_lamp.json", [("steel_sheet_block", "titanium_lamp")])


def main():
    generate_textures()
    generate_assets()
    print("Generated Titanium textures, models, blockstates, and loot tables.")


if __name__ == "__main__":
    main()
