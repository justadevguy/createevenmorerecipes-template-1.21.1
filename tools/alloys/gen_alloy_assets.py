#!/usr/bin/env python3
"""Generates textures, models, blockstates, loot tables, tags, and lang for the 12 Utility Metals.

Usage (from repo root, needs Pillow):
    python3 tools/alloys/gen_alloy_assets.py

Deterministic, so a rerun leaves `git status` clean.
"""

import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
DATA_C = ROOT / "src/main/resources/data/c"
DATA_MC = ROOT / "src/main/resources/data/minecraft"
TEX = ASSETS / "textures"
MOD = "createevenmorerecipes"

GREY_SPREAD = 40

# (id, display_name, 5-stop luminance ramp)
METALS = [
    ("wrought_iron", "Wrought Iron", [
        (0.00, (0x2A, 0x2C, 0x30)),
        (0.25, (0x52, 0x56, 0x5D)),
        (0.55, (0x7B, 0x7F, 0x85)),
        (0.80, (0xA6, 0xAB, 0xB2)),
        (1.00, (0xCF, 0xD4, 0xDB)),
    ]),
    ("pewter", "Pewter", [
        (0.00, (0x38, 0x3E, 0x45)),
        (0.25, (0x67, 0x70, 0x7A)),
        (0.55, (0x9A, 0xA3, 0xAD)),
        (0.80, (0xC5, 0xCD, 0xD6)),
        (1.00, (0xE5, 0xEB, 0xF2)),
    ]),
    ("babbitt_metal", "Babbitt Metal", [
        (0.00, (0x4D, 0x52, 0x59)),
        (0.25, (0x85, 0x8D, 0x97)),
        (0.55, (0xC5, 0xCC, 0xD4)),
        (0.80, (0xE2, 0xE7, 0xED)),
        (1.00, (0xF5, 0xF8, 0xFC)),
    ]),
    ("brazing_alloy", "Brazing Alloy", [
        (0.00, (0x54, 0x32, 0x18)),
        (0.25, (0x96, 0x5C, 0x2E)),
        (0.55, (0xD9, 0x9A, 0x5B)),
        (0.80, (0xF0, 0xC1, 0x88)),
        (1.00, (0xFA, 0xDF, 0xB8)),
    ]),
    ("silicon_bronze", "Silicon Bronze", [
        (0.00, (0x47, 0x29, 0x15)),
        (0.25, (0x80, 0x4E, 0x28)),
        (0.55, (0xB8, 0x78, 0x46)),
        (0.80, (0xD8, 0xA0, 0x6E)),
        (1.00, (0xEE, 0xC6, 0x9B)),
    ]),
    ("spring_steel", "Spring Steel", [
        (0.00, (0x20, 0x26, 0x30)),
        (0.25, (0x3C, 0x46, 0x57)),
        (0.55, (0x5D, 0x6B, 0x7E)),
        (0.80, (0x85, 0x96, 0xAD)),
        (1.00, (0xB4, 0xC3, 0xD6)),
    ]),
    ("tool_steel", "Tool Steel", [
        (0.00, (0x17, 0x1A, 0x20)),
        (0.25, (0x2C, 0x31, 0x3A)),
        (0.55, (0x47, 0x4E, 0x59)),
        (0.80, (0x6B, 0x73, 0x80)),
        (1.00, (0x96, 0x9E, 0xAC)),
    ]),
    ("ferrosilicon", "Ferrosilicon", [
        (0.00, (0x25, 0x29, 0x30)),
        (0.25, (0x46, 0x4D, 0x57)),
        (0.55, (0x6B, 0x73, 0x7D)),
        (0.80, (0x96, 0x9E, 0xA8)),
        (1.00, (0xC0, 0xC8, 0xD2)),
    ]),
    ("nichrome", "Nichrome", [
        (0.00, (0x3D, 0x37, 0x33)),
        (0.25, (0x6E, 0x65, 0x5E)),
        (0.55, (0x9E, 0x94, 0x8C)),
        (0.80, (0xC7, 0xBE, 0xB6)),
        (1.00, (0xE6, 0xDF, 0xD8)),
    ]),
    ("invar", "Invar", [
        (0.00, (0x2A, 0x30, 0x2C)),
        (0.25, (0x50, 0x59, 0x53)),
        (0.55, (0x7B, 0x85, 0x7F)),
        (0.80, (0xA4, 0xAE, 0xA8)),
        (1.00, (0xCD, 0xD6, 0xD0)),
    ]),
    ("constantan", "Constantan", [
        (0.00, (0x4E, 0x2E, 0x20)),
        (0.25, (0x8E, 0x59, 0x40)),
        (0.55, (0xC9, 0x8A, 0x68)),
        (0.80, (0xE5, 0xB4, 0x96)),
        (1.00, (0xF6, 0xD6, 0xC0)),
    ]),
    ("titanium_carbide", "Titanium Carbide", [
        (0.00, (0x14, 0x16, 0x1E)),
        (0.25, (0x26, 0x2A, 0x36)),
        (0.55, (0x3E, 0x44, 0x52)),
        (0.80, (0x64, 0x6C, 0x80)),
        (1.00, (0x94, 0x9E, 0xB5)),
    ]),
    ("ductile_iron", "Ductile Iron", [
        (0.00, (0x1C, 0x20, 0x26)),
        (0.25, (0x32, 0x38, 0x40)),
        (0.55, (0x4A, 0x50, 0x58)),
        (0.80, (0x70, 0x78, 0x84)),
        (1.00, (0x9C, 0xA6, 0xB4)),
    ]),
    ("gunmetal", "Gunmetal", [
        (0.00, (0x2A, 0x1E, 0x14)),
        (0.25, (0x4E, 0x39, 0x26)),
        (0.55, (0x7A, 0x5C, 0x3E)),
        (0.80, (0xA3, 0x84, 0x5E)),
        (1.00, (0xCC, 0xB0, 0x88)),
    ]),
    ("stainless_steel", "Stainless Steel", [
        (0.00, (0x48, 0x50, 0x5A)),
        (0.25, (0x88, 0x92, 0x9E)),
        (0.55, (0xD0, 0xD8, 0xE0)),
        (0.80, (0xE8, 0xEE, 0xF5)),
        (1.00, (0xF8, 0xFB, 0xFF)),
    ]),
    # Industry IV main-line metal (blued steel), not a utility alloy, but it shares the full part set.
    ("carbon_steel", "Carbon Steel", [
        (0.00, (0x12, 0x16, 0x22)),
        (0.25, (0x24, 0x2E, 0x44)),
        (0.55, (0x3C, 0x4C, 0x6C)),
        (0.80, (0x62, 0x76, 0x9A)),
        (1.00, (0x9A, 0xAE, 0xCE)),
    ]),
    # Fortified Steel (gas-nitrided steel): a main-line metal between Steel and Titanium, same part set.
    ("fortified_steel", "Fortified Steel", [
        (0.00, (0x10, 0x20, 0x22)),
        (0.25, (0x20, 0x44, 0x48)),
        (0.55, (0x3E, 0x7A, 0x7A)),
        (0.80, (0x6A, 0xA8, 0xA4)),
        (1.00, (0xA6, 0xD4, 0xCE)),
    ]),
    # Cryosteel (absolute cold): the main-line metal above Blazesteel, pale ice-blue, same part set.
    ("cryosteel", "Cryosteel", [
        (0.00, (0x1E, 0x3A, 0x52)),
        (0.25, (0x4E, 0x84, 0xA8)),
        (0.55, (0xA8, 0xDC, 0xF0)),
        (0.80, (0xD4, 0xF0, 0xFA)),
        (1.00, (0xF4, 0xFC, 0xFF)),
    ]),
    ("electrical_steel", "Electrical Steel", [
        (0.00, (0x22, 0x2A, 0x40)),
        (0.25, (0x3C, 0x4A, 0x6C)),
        (0.55, (0x6C, 0x7F, 0xA8)),
        (0.80, (0x9A, 0xAA, 0xCC)),
        (1.00, (0xC8, 0xD4, 0xEC)),
    ]),
    ("weathering_steel", "Weathering Steel", [
        (0.00, (0x34, 0x1A, 0x10)),
        (0.25, (0x6A, 0x34, 0x20)),
        (0.55, (0xA4, 0x5A, 0x36)),
        (0.80, (0xC4, 0x7E, 0x52)),
        (1.00, (0xE0, 0xAA, 0x80)),
    ]),
    ("armour_steel", "Armour Steel", [
        (0.00, (0x1C, 0x20, 0x18)),
        (0.25, (0x36, 0x3C, 0x2E)),
        (0.55, (0x56, 0x60, 0x4A)),
        (0.80, (0x7E, 0x88, 0x6E)),
        (1.00, (0xAA, 0xB2, 0x98)),
    ]),
    ("white_iron", "White Iron", [
        (0.00, (0x5A, 0x5E, 0x5C)),
        (0.25, (0x90, 0x94, 0x8F)),
        (0.55, (0xC8, 0xCC, 0xC8)),
        (0.80, (0xE2, 0xE6, 0xE2)),
        (1.00, (0xF8, 0xFA, 0xF8)),
    ]),
    ("silal", "Silal", [
        (0.00, (0x2A, 0x1E, 0x1C)),
        (0.25, (0x50, 0x3C, 0x38)),
        (0.55, (0x7A, 0x5E, 0x58)),
        (0.80, (0xA2, 0x84, 0x7C)),
        (1.00, (0xC8, 0xAC, 0xA2)),
    ]),
]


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


def recolour_image(img, ramp, grey_only=False):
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
    lo = min(lums)
    hi = max(lums)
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


def recolour_file(src_rel, dst_rel, ramp, grey_only=False):
    src = TEX / src_rel
    dst = TEX / dst_rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.open(src).convert("RGBA")
    recolour_image(img, ramp, grey_only=grey_only).save(dst)


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def merge_tag(path: Path, new_values: list[str]):
    if path.exists():
        data = json.loads(path.read_text())
    else:
        data = {"values": []}
    existing = set(data.get("values", []))
    for v in new_values:
        if v not in existing:
            data["values"].append(v)
            existing.add(v)
    write_json(path, data)


def simple_loot(block_id: str):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "bonus_rolls": 0,
            "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block_id}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    }


def generate_metal(m_id: str, m_name: str, ramp):
    # 1. Item textures
    item_sources = [
        ("titanium_ingot.png", f"{m_id}_ingot.png", False),
        ("titanium_nugget.png", f"{m_id}_nugget.png", False),
        ("steel_sheet.png", f"{m_id}_sheet.png", False),
        ("steel_rod.png", f"{m_id}_rod.png", False),
        ("steel_gear.png", f"{m_id}_gear.png", False),
        ("steel_bolts.png", f"{m_id}_bolts.png", False),
        ("steel_spring.png", f"{m_id}_spring.png", False),
        ("steel_wire.png", f"{m_id}_wire.png", False),
        ("bronze_bushing.png", f"{m_id}_bushing.png", False),
        ("titanium_offcuts.png", f"{m_id}_offcuts.png", False),
    ]
    for src_name, dst_name, grey in item_sources:
        recolour_file(f"item/{src_name}", f"item/{dst_name}", ramp, grey_only=grey)

    # 2. Block textures
    recolour_file("block/steel_sheet_block.png", f"block/{m_id}_sheet_block.png", ramp, grey_only=False)
    for part, grey in [
        ("bolt_keg_top", True), ("bolt_keg_bottom", True), ("bolt_keg_side", True),
        ("rod_bundle_end", False), ("rod_bundle_side", False),
        ("gear_crate_top", True), ("gear_crate_side", True),
        ("spring_crate_top", True), ("spring_crate_side", True),
        ("wire_spool_end", True), ("wire_spool_side", True),
    ]:
        recolour_file(
            f"block/hardware_storage/steel_{part}.png",
            f"block/hardware_storage/{m_id}_{part}.png",
            ramp,
            grey_only=grey,
        )

    # 3. Item models for all 10 items
    for part in ["ingot", "nugget", "sheet", "rod", "gear", "bolts", "spring", "wire", "bushing", "offcuts"]:
        item_id = f"{m_id}_{part}"
        write_json(ASSETS / f"models/item/{item_id}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{item_id}"},
        })

    # 4. Block models, item models, blockstates, loot tables
    # Sheet block
    sb = f"{m_id}_sheet_block"
    write_json(ASSETS / f"models/block/{sb}.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{MOD}:block/{sb}"},
    })
    write_json(ASSETS / f"models/item/{sb}.json", {"parent": f"{MOD}:block/{sb}"})
    write_json(ASSETS / f"blockstates/{sb}.json", {"variants": {"": {"model": f"{MOD}:block/{sb}"}}})
    write_json(DATA / f"loot_table/blocks/{sb}.json", simple_loot(sb))

    # Bolt keg
    bk = f"{m_id}_bolt_keg"
    write_json(ASSETS / f"models/block/{bk}.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {
            "top": f"{MOD}:block/hardware_storage/{bk}_top",
            "bottom": f"{MOD}:block/hardware_storage/{bk}_bottom",
            "side": f"{MOD}:block/hardware_storage/{bk}_side",
        },
    })
    write_json(ASSETS / f"models/item/{bk}.json", {"parent": f"{MOD}:block/{bk}"})
    write_json(ASSETS / f"blockstates/{bk}.json", {"variants": {"": {"model": f"{MOD}:block/{bk}"}}})
    write_json(DATA / f"loot_table/blocks/{bk}.json", simple_loot(bk))

    # Gear crate & Spring crate
    for crate_kind in ["gear_crate", "spring_crate"]:
        ck = f"{m_id}_{crate_kind}"
        write_json(ASSETS / f"models/block/{ck}.json", {
            "parent": "minecraft:block/cube_column",
            "textures": {
                "end": f"{MOD}:block/hardware_storage/{ck}_top",
                "side": f"{MOD}:block/hardware_storage/{ck}_side",
            },
        })
        write_json(ASSETS / f"models/item/{ck}.json", {"parent": f"{MOD}:block/{ck}"})
        write_json(ASSETS / f"blockstates/{ck}.json", {"variants": {"": {"model": f"{MOD}:block/{ck}"}}})
        write_json(DATA / f"loot_table/blocks/{ck}.json", simple_loot(ck))

    # Rod bundle & Wire spool (pillars)
    for pillar_kind in ["rod_bundle", "wire_spool"]:
        pk = f"{m_id}_{pillar_kind}"
        write_json(ASSETS / f"models/block/{pk}.json", {
            "parent": "minecraft:block/cube_column",
            "textures": {
                "end": f"{MOD}:block/hardware_storage/{pk}_end",
                "side": f"{MOD}:block/hardware_storage/{pk}_side",
            },
        })
        write_json(ASSETS / f"models/block/{pk}_horizontal.json", {
            "parent": "minecraft:block/cube_column_horizontal",
            "textures": {
                "end": f"{MOD}:block/hardware_storage/{pk}_end",
                "side": f"{MOD}:block/hardware_storage/{pk}_side",
            },
        })
        write_json(ASSETS / f"models/item/{pk}.json", {"parent": f"{MOD}:block/{pk}"})
        write_json(ASSETS / f"blockstates/{pk}.json", {
            "variants": {
                "axis=y": {"model": f"{MOD}:block/{pk}"},
                "axis=z": {"model": f"{MOD}:block/{pk}_horizontal", "x": 90},
                "axis=x": {"model": f"{MOD}:block/{pk}_horizontal", "x": 90, "y": 90},
            }
        })
        write_json(DATA / f"loot_table/blocks/{pk}.json", simple_loot(pk))

    # 5. Tags (gated + c)
    tag_forms = [
        ("ingots", f"{m_id}_ingot"),
        ("nuggets", f"{m_id}_nugget"),
        ("plates", f"{m_id}_sheet"),
        ("rods", f"{m_id}_rod"),
        ("gears", f"{m_id}_gear"),
        ("bolts", f"{m_id}_bolts"),
        ("springs", f"{m_id}_spring"),
        ("wires", f"{m_id}_wire"),
        ("bushings", f"{m_id}_bushing"),
        ("storage_blocks", f"{m_id}_sheet_block"),
    ]
    for form, item_id in tag_forms:
        fq = f"{MOD}:{item_id}"
        write_json(DATA / f"tags/item/gated/{form}/{m_id}.json", {"values": [fq]})
        write_json(DATA_C / f"tags/item/{form}/{m_id}.json", {"values": [fq]})


def main():
    hw_parts = []
    pickaxe_blocks = []
    axe_blocks = []
    c_agg = {
        "ingots": [], "nuggets": [], "plates": [], "rods": [],
        "gears": [], "bolts": [], "springs": [], "wires": [], "storage_blocks": [],
    }
    lang_entries = {}

    for m_id, m_name, ramp in METALS:
        generate_metal(m_id, m_name, ramp)

        for part in ["rod", "gear", "bolts", "spring", "wire", "bushing", "offcuts"]:
            hw_parts.append(f"{MOD}:{m_id}_{part}")

        pickaxe_blocks.extend([f"{MOD}:{m_id}_sheet_block", f"{MOD}:{m_id}_rod_bundle"])
        axe_blocks.extend([
            f"{MOD}:{m_id}_bolt_keg",
            f"{MOD}:{m_id}_gear_crate",
            f"{MOD}:{m_id}_spring_crate",
            f"{MOD}:{m_id}_wire_spool",
        ])

        c_agg["ingots"].append(f"#c:ingots/{m_id}")
        c_agg["nuggets"].append(f"#c:nuggets/{m_id}")
        c_agg["plates"].append(f"#c:plates/{m_id}")
        c_agg["rods"].append(f"#c:rods/{m_id}")
        c_agg["gears"].append(f"#c:gears/{m_id}")
        c_agg["bolts"].append(f"#c:bolts/{m_id}")
        c_agg["springs"].append(f"#c:springs/{m_id}")
        c_agg["wires"].append(f"#c:wires/{m_id}")
        c_agg["storage_blocks"].append(f"#c:storage_blocks/{m_id}")

        lang_entries[f"item.{MOD}.{m_id}_ingot"] = f"{m_name} Ingot"
        lang_entries[f"item.{MOD}.{m_id}_nugget"] = f"{m_name} Nugget"
        lang_entries[f"item.{MOD}.{m_id}_sheet"] = f"{m_name} Sheet"
        lang_entries[f"item.{MOD}.{m_id}_rod"] = f"{m_name} Rod"
        lang_entries[f"item.{MOD}.{m_id}_gear"] = f"{m_name} Gear"
        lang_entries[f"item.{MOD}.{m_id}_bolts"] = f"{m_name} Bolts"
        lang_entries[f"item.{MOD}.{m_id}_spring"] = f"{m_name} Spring"
        lang_entries[f"item.{MOD}.{m_id}_wire"] = f"{m_name} Wire"
        lang_entries[f"item.{MOD}.{m_id}_bushing"] = f"{m_name} Bushing"
        lang_entries[f"item.{MOD}.{m_id}_offcuts"] = f"{m_name} Offcuts"
        lang_entries[f"block.{MOD}.{m_id}_sheet_block"] = f"Block of {m_name}"
        lang_entries[f"block.{MOD}.{m_id}_bolt_keg"] = f"{m_name} Bolt Keg"
        lang_entries[f"block.{MOD}.{m_id}_rod_bundle"] = f"{m_name} Rod Bundle"
        lang_entries[f"block.{MOD}.{m_id}_gear_crate"] = f"{m_name} Gear Crate"
        lang_entries[f"block.{MOD}.{m_id}_spring_crate"] = f"{m_name} Spring Crate"
        lang_entries[f"block.{MOD}.{m_id}_wire_spool"] = f"{m_name} Wire Spool"

    merge_tag(DATA / "tags/item/hardware_parts.json", hw_parts)
    merge_tag(DATA / "tags/item/fasteners.json", [f"{MOD}:{m_id}_bolts" for m_id, _, _ in METALS])
    merge_tag(DATA_MC / "tags/block/mineable/pickaxe.json", pickaxe_blocks)
    merge_tag(DATA_MC / "tags/block/mineable/axe.json", axe_blocks)
    for form, vals in c_agg.items():
        if form != "storage_blocks":
            merge_tag(DATA_C / f"tags/item/{form}.json", vals)

    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text())
    lang.update(lang_entries)
    lang_path.write_text(json.dumps(lang, indent=2) + "\n")
    print(f"Generated assets, tags, and lang for {len(METALS)} utility metals.")


if __name__ == "__main__":
    main()
