#!/usr/bin/env python3
"""Generate textures, models, blockstates, loot tables, and crafting recipes for the Hardware & Fasteners Expansion."""

from __future__ import annotations

import json
import pathlib
from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parents[2]
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "createevenmorerecipes"
DATA = RES / "data" / "createevenmorerecipes"
MODID = "createevenmorerecipes"

METALS = {
    "iron": ((185, 190, 196), (130, 136, 144), (225, 228, 232)),
    "bronze": ((196, 146, 84), (138, 96, 48), (232, 186, 118)),
    "steel": ((96, 106, 118), (62, 70, 80), (136, 148, 162)),
    "titanium": ((210, 218, 226), (156, 168, 182), (240, 246, 252)),
    "cast_iron": ((74, 76, 82), (46, 48, 54), (108, 110, 118)),
    "blazesteel": ((146, 56, 132), (88, 30, 84), (242, 142, 58)),
    "red_alloy": ((184, 52, 48), (124, 30, 28), (228, 86, 78)),
}


def write_json(path: pathlib.Path, obj: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def save_png(path: pathlib.Path, img: Image.Image) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def loot_self(block_id: str) -> None:
    write_json(
        DATA / "loot_table" / "blocks" / f"{block_id}.json",
        {
            "type": "minecraft:block",
            "pools": [
                {
                    "rolls": 1,
                    "entries": [{"type": "minecraft:item", "name": f"{MODID}:{block_id}"}],
                    "conditions": [{"condition": "minecraft:survives_explosion"}],
                }
            ],
        },
    )


def item_block_model(block_id: str) -> None:
    write_json(ASSETS / "models" / "item" / f"{block_id}.json", {"parent": f"{MODID}:block/{block_id}"})


def item_generated_model(item_id: str, tex: str) -> None:
    write_json(
        ASSETS / "models" / "item" / f"{item_id}.json",
        {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/hardware_expansion/{tex}"}},
    )


def make_metal_tex(name: str, style: str, metal: str) -> None:
    base, dark, light = METALS[metal]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    if style == "truss":
        # Open frame with diagonal cross-brace
        d.rectangle([0, 0, 15, 1], fill=base)
        d.rectangle([0, 14, 15, 15], fill=dark)
        d.rectangle([0, 0, 1, 15], fill=base)
        d.rectangle([14, 0, 15, 15], fill=dark)
        for i in range(2, 14):
            d.point((i, i), fill=light)
            d.point((15 - i, i), fill=base)
        for x, y in [(1, 1), (14, 1), (1, 14), (14, 14)]:
            d.point((x, y), fill=light)
    elif style == "catwalk":
        d.rectangle([0, 0, 15, 15], fill=base)
        d.rectangle([0, 0, 15, 0], fill=light)
        d.rectangle([0, 15, 15, 15], fill=dark)
        d.rectangle([0, 0, 0, 15], fill=light)
        d.rectangle([15, 0, 15, 15], fill=dark)
        for x in range(2, 15, 4):
            for y in range(2, 15, 4):
                d.point((x, y), fill=light)
                d.point((x + 1, y + 1), fill=dark)
    elif style == "grate":
        d.rectangle([0, 0, 15, 15], fill=dark)
        for x in range(1, 15, 3):
            for y in range(1, 15, 3):
                d.rectangle([x, y, x + 1, y + 1], fill=(0, 0, 0, 0))
        d.rectangle([0, 0, 15, 0], fill=light)
        d.rectangle([0, 0, 0, 15], fill=light)
    elif style == "ballast":
        d.rectangle([0, 0, 15, 15], fill=dark)
        for y in range(0, 16, 2):
            for x in range(0, 16, 2):
                c = base if (x + y) % 4 == 0 else (light if (x * 3 + y) % 7 == 0 else dark)
                d.rectangle([x, y, x + 1, y + 1], fill=c)
        d.rectangle([0, 0, 15, 15], outline=light)
    elif style == "casing":
        d.rectangle([0, 0, 15, 15], fill=base)
        d.rectangle([1, 1, 14, 14], outline=dark)
        d.rectangle([3, 3, 12, 12], fill=dark)
        d.rectangle([4, 4, 11, 11], fill=base)
        for x, y in [(2, 2), (13, 2), (2, 13), (13, 13)]:
            d.point((x, y), fill=light)

    save_png(ASSETS / "textures" / "block" / "hardware_expansion" / f"{name}.png", img)


def make_item_tex(name: str, kind: str, metal: str) -> None:
    base, dark, light = METALS[metal]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    if kind == "satchel":
        d.rectangle([3, 4, 12, 13], fill=(132, 82, 44), outline=(72, 42, 20))
        d.rectangle([4, 3, 11, 6], fill=(158, 102, 58), outline=(72, 42, 20))
        d.rectangle([7, 7, 8, 9], fill=(214, 168, 72))
    elif kind == "boots":
        d.rectangle([3, 5, 6, 12], fill=base, outline=dark)
        d.rectangle([3, 11, 8, 13], fill=dark)
        d.rectangle([9, 5, 12, 12], fill=base, outline=dark)
        d.rectangle([9, 11, 14, 13], fill=dark)
        # spring coils on ankles
        d.line([(3, 8), (6, 8)], fill=light)
        d.line([(9, 8), (12, 8)], fill=light)
    elif kind == "lance":
        for i in range(3, 13):
            d.point((i, 15 - i), fill=dark)
            d.point((i + 1, 15 - i), fill=base)
        d.rectangle([11, 2, 14, 5], fill=light)
        d.point((13, 3), fill=(255, 220, 120))
        d.rectangle([2, 11, 5, 14], fill=(60, 62, 68))
    elif kind == "rod":
        for i in range(3, 13):
            d.point((i, 15 - i), fill=base)
            d.point((i + 1, 15 - i), fill=light)
        d.point((12, 3), fill=(255, 200, 120))
    elif kind == "pack":
        d.rectangle([2, 4, 13, 12], fill=base, outline=dark)
        d.rectangle([4, 6, 11, 10], fill=light)
        d.rectangle([6, 2, 9, 4], fill=dark)

    save_png(ASSETS / "textures" / "item" / "hardware_expansion" / f"{name}.png", img)


def gen_structural() -> None:
    for metal in ("iron", "bronze", "steel", "titanium"):
        # Truss
        tid = f"{metal}_rod_truss"
        make_metal_tex(tid, "truss", metal)
        write_json(ASSETS / "blockstates" / f"{tid}.json", {"variants": {"": {"model": f"{MODID}:block/{tid}"}}})
        write_json(
            ASSETS / "models" / "block" / f"{tid}.json",
            {
                "parent": "minecraft:block/block",
                "render_type": "minecraft:cutout",
                "textures": {"all": f"{MODID}:block/hardware_expansion/{tid}", "particle": f"{MODID}:block/hardware_expansion/{tid}"},
                "elements": [
                    {
                        "from": [2, 0, 2],
                        "to": [14, 16, 14],
                        "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")},
                    }
                ],
            },
        )
        item_block_model(tid)
        loot_self(tid)

        # Catwalk (iron and bronze only: steel and titanium catwalks are Industry / Titanium decor blocks)
        if metal in ("iron", "bronze"):
            cid = f"{metal}_catwalk"
            make_metal_tex(cid, "catwalk", metal)
            write_json(ASSETS / "blockstates" / f"{cid}.json", {"variants": {"": {"model": f"{MODID}:block/{cid}"}}})
            write_json(
                ASSETS / "models" / "block" / f"{cid}.json",
                {
                    "parent": "minecraft:block/block",
                    "textures": {"all": f"{MODID}:block/hardware_expansion/{cid}", "particle": f"{MODID}:block/hardware_expansion/{cid}"},
                    "elements": [
                        {
                            "from": [0, 0, 0],
                            "to": [16, 2, 16],
                            "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")},
                        }
                    ],
                },
            )
            item_block_model(cid)
            loot_self(cid)

        # Grate walkway
        gid = f"{metal}_grate_walkway"
        make_metal_tex(gid, "grate", metal)
        write_json(ASSETS / "blockstates" / f"{gid}.json", {"variants": {"": {"model": f"{MODID}:block/{gid}"}}})
        write_json(
            ASSETS / "models" / "block" / f"{gid}.json",
            {
                "parent": "minecraft:block/block",
                "render_type": "minecraft:cutout",
                "textures": {"all": f"{MODID}:block/hardware_expansion/{gid}", "particle": f"{MODID}:block/hardware_expansion/{gid}"},
                "elements": [
                    {
                        "from": [0, 0, 0],
                        "to": [16, 2, 16],
                        "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")},
                    }
                ],
            },
        )
        item_block_model(gid)
        loot_self(gid)

    # Collars
    for cid, metal in (("pipe_clamp", "bronze"), ("shaft_collar", "cast_iron")):
        make_metal_tex(cid, "casing", metal)
        write_json(
            ASSETS / "blockstates" / f"{cid}.json",
            {
                "variants": {
                    "axis=y": {"model": f"{MODID}:block/{cid}"},
                    "axis=z": {"model": f"{MODID}:block/{cid}", "x": 90},
                    "axis=x": {"model": f"{MODID}:block/{cid}", "x": 90, "y": 90},
                }
            },
        )
        write_json(
            ASSETS / "models" / "block" / f"{cid}.json",
            {
                "parent": "minecraft:block/block",
                "textures": {"all": f"{MODID}:block/hardware_expansion/{cid}", "particle": f"{MODID}:block/hardware_expansion/{cid}"},
                "elements": [
                    {
                        "from": [3, 4, 3],
                        "to": [13, 12, 13],
                        "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")},
                    }
                ],
            },
        )
        item_block_model(cid)
        loot_self(cid)


def gen_kinetic() -> None:
    # Reinforced Chain Drive (all ChainDriveBlock states map cleanly to casing model)
    make_metal_tex("reinforced_chain_drive", "casing", "steel")
    write_json(
        ASSETS / "blockstates" / "reinforced_chain_drive.json",
        {
            "variants": {
                "axis=x": {"model": f"{MODID}:block/reinforced_chain_drive", "y": 90},
                "axis=y": {"model": f"{MODID}:block/reinforced_chain_drive", "x": 90},
                "axis=z": {"model": f"{MODID}:block/reinforced_chain_drive"},
            }
        },
    )
    # ChainDriveBlock has axis, part, connected_along_first_axis -> use multipart or catch-all? Use variants with "" fallback? No, MC requires exact match or multipart!
    # Multipart works for ANY extra properties without listing combinations!
    write_json(
        ASSETS / "blockstates" / "reinforced_chain_drive.json",
        {
            "multipart": [
                {"when": {"axis": "z"}, "apply": {"model": f"{MODID}:block/reinforced_chain_drive"}},
                {"when": {"axis": "x"}, "apply": {"model": f"{MODID}:block/reinforced_chain_drive", "y": 90}},
                {"when": {"axis": "y"}, "apply": {"model": f"{MODID}:block/reinforced_chain_drive", "x": 90}},
            ]
        },
    )
    write_json(
        ASSETS / "models" / "block" / "reinforced_chain_drive.json",
        {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MODID}:block/hardware_expansion/reinforced_chain_drive"}},
    )
    item_block_model("reinforced_chain_drive")
    loot_self("reinforced_chain_drive")

    # Pillow Block Bearing & Spring Chain Tensioner
    for bid, metal in (("pillow_block_bearing", "cast_iron"), ("spring_chain_tensioner", "bronze")):
        make_metal_tex(bid, "casing", metal)
        write_json(
            ASSETS / "blockstates" / f"{bid}.json",
            {
                "variants": {
                    "axis=y": {"model": f"{MODID}:block/{bid}"},
                    "axis=z": {"model": f"{MODID}:block/{bid}", "x": 90},
                    "axis=x": {"model": f"{MODID}:block/{bid}", "x": 90, "y": 90},
                }
            },
        )
        write_json(
            ASSETS / "models" / "block" / f"{bid}.json",
            {
                "parent": "minecraft:block/block",
                "textures": {"all": f"{MODID}:block/hardware_expansion/{bid}", "particle": f"{MODID}:block/hardware_expansion/{bid}"},
                "elements": [
                    {
                        "from": [2, 2, 2],
                        "to": [14, 14, 14],
                        "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")},
                    }
                ],
            },
        )
        item_block_model(bid)
        loot_self(bid)

    # Torsion Spring Accumulators
    for metal in ("iron", "steel", "titanium"):
        tid = f"{metal}_torsion_accumulator"
        make_metal_tex(tid, "casing", metal)
        write_json(
            ASSETS / "blockstates" / f"{tid}.json",
            {
                "multipart": [
                    {"when": {"facing": "north"}, "apply": {"model": f"{MODID}:block/{tid}"}},
                    {"when": {"facing": "south"}, "apply": {"model": f"{MODID}:block/{tid}", "y": 180}},
                    {"when": {"facing": "west"}, "apply": {"model": f"{MODID}:block/{tid}", "y": 270}},
                    {"when": {"facing": "east"}, "apply": {"model": f"{MODID}:block/{tid}", "y": 90}},
                    {"when": {"facing": "up"}, "apply": {"model": f"{MODID}:block/{tid}", "x": 270}},
                    {"when": {"facing": "down"}, "apply": {"model": f"{MODID}:block/{tid}", "x": 90}},
                ]
            },
        )
        write_json(
            ASSETS / "models" / "block" / f"{tid}.json",
            {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MODID}:block/hardware_expansion/{tid}"}},
        )
        item_block_model(tid)
        loot_self(tid)

    # Mechanical Hinge
    make_metal_tex("mechanical_hinge", "casing", "iron")
    write_json(
        ASSETS / "blockstates" / "mechanical_hinge.json",
        {
            "multipart": [
                {"when": {"facing": "north", "open": "false"}, "apply": {"model": f"{MODID}:block/mechanical_hinge"}},
                {"when": {"facing": "east", "open": "false"}, "apply": {"model": f"{MODID}:block/mechanical_hinge", "y": 90}},
                {"when": {"facing": "south", "open": "false"}, "apply": {"model": f"{MODID}:block/mechanical_hinge", "y": 180}},
                {"when": {"facing": "west", "open": "false"}, "apply": {"model": f"{MODID}:block/mechanical_hinge", "y": 270}},
                {"when": {"facing": "north", "open": "true"}, "apply": {"model": f"{MODID}:block/mechanical_hinge", "y": 90}},
                {"when": {"facing": "east", "open": "true"}, "apply": {"model": f"{MODID}:block/mechanical_hinge", "y": 180}},
                {"when": {"facing": "south", "open": "true"}, "apply": {"model": f"{MODID}:block/mechanical_hinge", "y": 270}},
                {"when": {"facing": "west", "open": "true"}, "apply": {"model": f"{MODID}:block/mechanical_hinge"}},
            ]
        },
    )
    write_json(
        ASSETS / "models" / "block" / "mechanical_hinge.json",
        {
            "parent": "minecraft:block/block",
            "textures": {"all": f"{MODID}:block/hardware_expansion/mechanical_hinge", "particle": f"{MODID}:block/hardware_expansion/mechanical_hinge"},
            "elements": [
                {
                    "from": [0, 0, 0],
                    "to": [16, 16, 3],
                    "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")},
                }
            ],
        },
    )
    item_block_model("mechanical_hinge")
    loot_self("mechanical_hinge")


def gen_wiring() -> None:
    for wid, metal in (("wire_post", "bronze"), ("red_alloy_wire_post", "red_alloy")):
        make_metal_tex(wid, "casing", metal)
        write_json(ASSETS / "blockstates" / f"{wid}.json", {"variants": {"": {"model": f"{MODID}:block/{wid}"}}})
        write_json(
            ASSETS / "models" / "block" / f"{wid}.json",
            {
                "parent": "minecraft:block/block",
                "textures": {"all": f"{MODID}:block/hardware_expansion/{wid}", "particle": f"{MODID}:block/hardware_expansion/{wid}"},
                "elements": [
                    {"from": [6, 0, 6], "to": [10, 12, 10], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")}},
                    {"from": [5, 11, 5], "to": [11, 14, 11], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")}},
                ],
            },
        )
        item_block_model(wid)
        loot_self(wid)

    # Spring-Return Switch
    make_metal_tex("spring_return_switch", "casing", "iron")
    write_json(
        ASSETS / "blockstates" / "spring_return_switch.json",
        {
            "multipart": [
                {"when": {"facing": "north"}, "apply": {"model": f"{MODID}:block/spring_return_switch"}},
                {"when": {"facing": "east"}, "apply": {"model": f"{MODID}:block/spring_return_switch", "y": 90}},
                {"when": {"facing": "south"}, "apply": {"model": f"{MODID}:block/spring_return_switch", "y": 180}},
                {"when": {"facing": "west"}, "apply": {"model": f"{MODID}:block/spring_return_switch", "y": 270}},
            ]
        },
    )
    write_json(
        ASSETS / "models" / "block" / "spring_return_switch.json",
        {
            "parent": "minecraft:block/block",
            "textures": {"all": f"{MODID}:block/hardware_expansion/spring_return_switch", "particle": f"{MODID}:block/hardware_expansion/spring_return_switch"},
            "elements": [
                {"from": [3, 0, 3], "to": [13, 3, 13], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")}},
                {"from": [6, 3, 6], "to": [10, 6, 10], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")}},
            ],
        },
    )
    item_block_model("spring_return_switch")
    loot_self("spring_return_switch")

    # Ratchet Dial
    make_metal_tex("ratchet_dial", "casing", "bronze")
    write_json(
        ASSETS / "blockstates" / "ratchet_dial.json",
        {
            "multipart": [
                {"when": {"facing": "north"}, "apply": {"model": f"{MODID}:block/ratchet_dial"}},
                {"when": {"facing": "east"}, "apply": {"model": f"{MODID}:block/ratchet_dial", "y": 90}},
                {"when": {"facing": "south"}, "apply": {"model": f"{MODID}:block/ratchet_dial", "y": 180}},
                {"when": {"facing": "west"}, "apply": {"model": f"{MODID}:block/ratchet_dial", "y": 270}},
            ]
        },
    )
    write_json(
        ASSETS / "models" / "block" / "ratchet_dial.json",
        {
            "parent": "minecraft:block/block",
            "textures": {"all": f"{MODID}:block/hardware_expansion/ratchet_dial", "particle": f"{MODID}:block/hardware_expansion/ratchet_dial"},
            "elements": [
                {"from": [3, 0, 3], "to": [13, 5, 13], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")}},
            ],
        },
    )
    item_block_model("ratchet_dial")
    loot_self("ratchet_dial")

    # Spring Bumper & Launch Pad
    for pid, metal in (("spring_bumper", "cast_iron"), ("spring_launch_pad", "titanium")):
        make_metal_tex(pid, "casing", metal)
        write_json(ASSETS / "blockstates" / f"{pid}.json", {"variants": {"": {"model": f"{MODID}:block/{pid}"}}})
        write_json(
            ASSETS / "models" / "block" / f"{pid}.json",
            {
                "parent": "minecraft:block/block",
                "textures": {"all": f"{MODID}:block/hardware_expansion/{pid}", "particle": f"{MODID}:block/hardware_expansion/{pid}"},
                "elements": [
                    {"from": [1, 0, 1], "to": [15, 6, 15], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")}},
                ],
            },
        )
        item_block_model(pid)
        loot_self(pid)


def gen_tools_and_offcuts() -> None:
    make_item_tex("hardware_satchel", "satchel", "bronze")
    item_generated_model("hardware_satchel", "hardware_satchel")

    for metal in ("iron", "steel", "titanium"):
        bid = f"{metal}_spring_boots"
        make_item_tex(bid, "boots", metal)
        item_generated_model(bid, bid)

    make_item_tex("thermal_lance", "lance", "blazesteel")
    item_generated_model("thermal_lance", "thermal_lance")

    make_item_tex("brazing_rod", "rod", "bronze")
    item_generated_model("brazing_rod", "brazing_rod")

    make_item_tex("fastener_maintenance_pack", "pack", "steel")
    item_generated_model("fastener_maintenance_pack", "fastener_maintenance_pack")

    # Blazesteel Immersion Rod
    make_metal_tex("blazesteel_immersion_rod", "casing", "blazesteel")
    write_json(
        ASSETS / "blockstates" / "blazesteel_immersion_rod.json",
        {
            "variants": {
                "axis=y": {"model": f"{MODID}:block/blazesteel_immersion_rod"},
                "axis=z": {"model": f"{MODID}:block/blazesteel_immersion_rod", "x": 90},
                "axis=x": {"model": f"{MODID}:block/blazesteel_immersion_rod", "x": 90, "y": 90},
            }
        },
    )
    write_json(
        ASSETS / "models" / "block" / "blazesteel_immersion_rod.json",
        {
            "parent": "minecraft:block/block",
            "textures": {"all": f"{MODID}:block/hardware_expansion/blazesteel_immersion_rod", "particle": f"{MODID}:block/hardware_expansion/blazesteel_immersion_rod"},
            "elements": [
                {"from": [6, 0, 6], "to": [10, 16, 10], "faces": {f: {"uv": [0, 0, 16, 16], "texture": "#all"} for f in ("north", "south", "east", "west", "up", "down")}},
            ],
        },
    )
    item_block_model("blazesteel_immersion_rod")
    loot_self("blazesteel_immersion_rod")

    # Ballast blocks
    for metal in ("iron", "cast_iron", "titanium"):
        bid = f"{metal}_ballast"
        make_metal_tex(bid, "ballast", metal)
        write_json(ASSETS / "blockstates" / f"{bid}.json", {"variants": {"": {"model": f"{MODID}:block/{bid}"}}})
        write_json(
            ASSETS / "models" / "block" / f"{bid}.json",
            {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MODID}:block/hardware_expansion/{bid}"}},
        )
        item_block_model(bid)
        loot_self(bid)


def shaped(name: str, pattern: list[str], key: dict[str, dict], result: str, count: int = 1) -> None:
    write_json(
        DATA / "recipe" / "crafting" / "hardware" / "expansion" / f"{name}.json",
        {
            "type": "minecraft:crafting_shaped",
            "category": "misc",
            "pattern": pattern,
            "key": key,
            "result": {"id": f"{MODID}:{result}", "count": count},
        },
    )


def shapeless(name: str, ingredients: list[dict], result: str, count: int = 1) -> None:
    write_json(
        DATA / "recipe" / "crafting" / "hardware" / "expansion" / f"{name}.json",
        {
            "type": "minecraft:crafting_shapeless",
            "category": "misc",
            "ingredients": ingredients,
            "result": {"id": f"{MODID}:{result}", "count": count},
        },
    )


def it(id_str: str) -> dict:
    return {"item": id_str if ":" in id_str else f"{MODID}:{id_str}"}


def tg(tag_str: str) -> dict:
    return {"tag": tag_str if ":" in tag_str else f"{MODID}:{tag_str}"}


def gen_recipes() -> None:
    rods = {
        "iron": it("iron_rod"),
        "bronze": tg("gated/rods/bronze"),
        "steel": tg("gated/rods/steel"),
        "titanium": tg("gated/rods/titanium"),
    }
    fasteners = {
        "iron": it("iron_nails"),
        "bronze": it("bronze_rivets"),
        "steel": tg("gated/bolts/steel"),
        "titanium": tg("gated/bolts/titanium"),
    }
    plates = {
        "iron": tg("c:plates/iron"),
        "bronze": tg("gated/plates/bronze"),
        "steel": tg("gated/plates/steel"),
        "titanium": tg("gated/plates/titanium"),
    }

    for metal in ("iron", "bronze", "steel", "titanium"):
        shaped(f"{metal}_rod_truss", ["RFR", "F F", "RFR"], {"R": rods[metal], "F": fasteners[metal]}, f"{metal}_rod_truss", 4)
        if metal in ("iron", "bronze"):
            shaped(f"{metal}_catwalk", ["PFP", "R R"], {"P": plates[metal], "F": fasteners[metal], "R": rods[metal]}, f"{metal}_catwalk", 4)
        shaped(f"{metal}_grate_walkway", ["RFR", "P P"], {"R": rods[metal], "F": fasteners[metal], "P": plates[metal]}, f"{metal}_grate_walkway", 4)

    shaped("pipe_clamp", [" B ", "RPR", " B "], {"B": it("bronze_rivets"), "R": rods["bronze"], "P": tg("gated/plates/bronze")}, "pipe_clamp", 4)
    shaped("shaft_collar", [" B ", "RFR", " B "], {"B": tg("gated/bolts/steel"), "R": rods["iron"], "F": tg("gated/flanges/cast_iron")}, "shaft_collar", 4)

    shaped("reinforced_chain_drive", [" B ", "RCR", " S "], {"B": it("bronze_bushing"), "R": it("reinforced_chain"), "C": it("create:andesite_casing"), "S": tg("gated/bolts/steel")}, "reinforced_chain_drive", 2)
    shaped("spring_chain_tensioner", [" S ", "RCR", " B "], {"S": tg("c:springs/iron"), "R": rods["bronze"], "C": it("create:shaft"), "B": it("bronze_bushing")}, "spring_chain_tensioner", 2)
    shaped("pillow_block_bearing", [" B ", "FSF", " B "], {"B": it("steel_ball_bearing"), "F": tg("gated/flanges/cast_iron"), "S": it("create:shaft")}, "pillow_block_bearing", 2)

    shaped("iron_torsion_accumulator", ["RSR", "GBG", "RCR"], {"R": rods["iron"], "S": tg("c:springs/iron"), "G": tg("c:gears/brass"), "B": it("bronze_bushing"), "C": it("create:andesite_casing")}, "iron_torsion_accumulator")
    shaped("steel_torsion_accumulator", ["RSR", "GBG", "RCR"], {"R": rods["steel"], "S": tg("gated/springs/steel"), "G": tg("gated/gears/steel"), "B": it("steel_ball_bearing"), "C": it("create:brass_casing")}, "steel_torsion_accumulator")
    shaped("titanium_torsion_accumulator", ["RSR", "GBG", "RCR"], {"R": rods["titanium"], "S": tg("gated/springs/titanium"), "G": tg("gated/gears/titanium"), "B": it("steel_ball_bearing"), "C": it("create:railway_casing")}, "titanium_torsion_accumulator")

    shaped("mechanical_hinge", ["NRN", "P P", "NRN"], {"N": it("iron_nails"), "R": rods["iron"], "P": plates["iron"]}, "mechanical_hinge", 2)

    shaped("wire_post", [" W ", " R ", " B "], {"W": tg("c:wires/copper"), "R": rods["bronze"], "B": it("bronze_rivets")}, "wire_post", 4)
    shaped("red_alloy_wire_post", [" W ", " R ", " B "], {"W": it("red_alloy_wire"), "R": rods["steel"], "B": tg("gated/bolts/steel")}, "red_alloy_wire_post", 4)
    shaped("spring_return_switch", [" S ", "NPN", " W "], {"S": tg("c:springs/iron"), "N": it("iron_nails"), "P": plates["iron"], "W": tg("c:wires/copper")}, "spring_return_switch", 2)
    shaped("ratchet_dial", [" G ", "BRB", " W "], {"G": tg("c:gears/brass"), "B": it("bronze_rivets"), "R": rods["bronze"], "W": tg("c:wires/copper")}, "ratchet_dial", 2)

    shaped("spring_bumper", ["SFS", "RPR"], {"S": tg("c:springs/iron"), "F": tg("gated/flanges/cast_iron"), "R": it("bronze_rivets"), "P": plates["iron"]}, "spring_bumper", 2)
    shaped("spring_launch_pad", ["STS", "RPR"], {"S": tg("gated/springs/titanium"), "T": rods["titanium"], "R": fasteners["titanium"], "P": plates["titanium"]}, "spring_launch_pad")

    shaped("hardware_satchel", ["LNL", "RCR", "LLL"], {"L": it("minecraft:leather"), "N": it("iron_nails"), "R": it("bronze_rivets"), "C": it("minecraft:chest")}, "hardware_satchel")
    shaped("iron_spring_boots", ["P P", "S S", "B B"], {"P": plates["iron"], "S": tg("c:springs/iron"), "B": it("bronze_bushing")}, "iron_spring_boots")
    shaped("steel_spring_boots", ["P P", "S S", "B B"], {"P": plates["steel"], "S": tg("gated/springs/steel"), "B": it("steel_ball_bearing")}, "steel_spring_boots")
    shaped("titanium_spring_boots", ["P P", "S S", "B B"], {"P": plates["titanium"], "S": tg("gated/springs/titanium"), "B": it("steel_ball_bearing")}, "titanium_spring_boots")

    shaped("thermal_lance", ["  R", " PR", "B  "], {"R": tg("gated/rods/blazesteel"), "P": tg("gated/plates/blazesteel"), "B": tg("gated/bolts/steel")}, "thermal_lance")
    shaped("blazesteel_immersion_rod", [" B ", " R ", " B "], {"B": tg("gated/plates/blazesteel"), "R": tg("gated/rods/blazesteel")}, "blazesteel_immersion_rod")

    shapeless("brazing_rod", [it("copper_offcuts"), it("gold_offcuts"), it("brass_offcuts"), it("bronze_rod")], "brazing_rod", 2)
    shapeless("fastener_maintenance_pack", [it("iron_nails"), it("bronze_rivets"), tg("gated/bolts/steel"), it("bronze_bushing")], "fastener_maintenance_pack", 2)

    for metal in ("iron", "cast_iron", "titanium"):
        offcut = it(f"{metal}_offcuts")
        shaped(f"{metal}_ballast", ["OOO", "OOO", "OOO"], {"O": offcut}, f"{metal}_ballast")


def main() -> None:
    gen_structural()
    gen_kinetic()
    gen_wiring()
    gen_tools_and_offcuts()
    gen_recipes()
    print("Generated Hardware Expansion assets and recipes.")


if __name__ == "__main__":
    main()
