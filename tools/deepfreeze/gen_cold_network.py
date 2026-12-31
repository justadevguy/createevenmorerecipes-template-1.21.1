#!/usr/bin/env python3
"""Deep Freeze chat 2 generator: the cold network (Cold Manifold, Compressed Cold Plate, Frost Sensor, Ice Chest).

Usage (repo root, needs Pillow):  python3 tools/deepfreeze/gen_cold_network.py     (a rerun must leave `git status` clean)

Java: `deepfreeze/{ColdManifoldBlock,CompressedColdPlateBlock,FrostSensorBlock,IceChestBlock,IceChestBlockEntity,ColdNetwork}`.
This script owns, per block (cold_manifold, compressed_cold_plate, frost_sensor, ice_chest):
  textures/block/<id>/<level>.png, models/block/<id>/<level>.json, models/item/<id>.json, blockstates/<id>.json,
  loot_table/blocks/<id>.json, recipe/crafting/deepfreeze/<id>.json, mineable/pickaxe tag entries,
  advancement/deepfreeze/{cold_manifold,compressed_cold_plate,frost_sensor,ice_chest}.json, their lang and JEI info text.
Mechanism use (gates.json "cold" patterns): Cold Manifold, Frost Sensor and Ice Chest hold a Chilled Mechanism, the Compressed
Cold Plate a Frozen Mechanism (a Cold Plate + 4x tanks). Hand-copied numbers (lang, JEI, guide): 8 hops, 16000 mB, signals
0/3/7/11/15, Ice 1200 t / Packed Ice 4800 t / Blue Ice 12000 t (chilled), Dry Ice 3600 t (frozen), 6 slots.
"""
from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "fluids"))
sys.path.insert(0, str(HERE.parent / "cryosteel"))
from gen_f1_blocks import FROST, STEEL, VENT, GRAPHITE, loot, mix, noise, plate, ramp  # noqa: E402
from gen_cryosteel import ASSETS, DATA, MOD, REC, ROOT, TEX, item, m, tag, write_json  # noqa: E402
from PIL import Image  # noqa: E402

LANG: dict[str, str] = {}
LEVELS = list(VENT)  # none, chilled, frozen, cryogenic, absolute (the shared `cold` property)
BLOCKS = ["cold_manifold", "compressed_cold_plate", "frost_sensor", "ice_chest"]
DARK = (0x16, 0x1A, 0x20)
# Compressed plate: a darker, bluer steel than the Cold Plate
DEEP = [(0.0, (0x16, 0x1E, 0x2C)), (0.4, (0x2E, 0x3E, 0x58)), (0.75, (0x4A, 0x5E, 0x7E)), (1.0, (0x78, 0x90, 0xB4))]
ICEBOX = [(0.0, (0x2A, 0x4A, 0x66)), (0.4, (0x6C, 0xA4, 0xCC)), (0.75, (0xA8, 0xD8, 0xF0)), (1.0, (0xE4, 0xF8, 0xFF))]


def glow(level: str, x: int, y: int, name: str) -> tuple:
    return mix(DARK, VENT[level], 0.7 + noise(name, x, y) * 0.3)


def frost(img: Image.Image, level: str) -> Image.Image:
    px = img.load()
    amount = FROST[level]
    if amount:
        for y in range(16):
            for x in range(16):
                edge = min(x, y, 15 - x, 15 - y)
                if edge < 6 and noise("frost", x, y) < amount * (1.0 - edge / 6.0) * 2.4:
                    px[x, y] = mix(px[x, y][:3], (0xF0, 0xFA, 0xFF), 0.7) + (255,)
    return img


def manifold(level: str) -> Image.Image:
    img = plate("cold_manifold", STEEL)
    px = img.load()
    for y in range(16):
        for x in range(16):
            horizontal = 6 <= y <= 9
            vertical = 6 <= x <= 9
            if not (horizontal or vertical) or min(x, y, 15 - x, 15 - y) == 0:
                continue
            core = 7 <= y <= 8 if horizontal and not vertical else 7 <= x <= 8 if vertical and not horizontal else True
            px[x, y] = (glow(level, x, y, "man") if core else mix(DARK, VENT[level], 0.25)) + (255,)
    return frost(img, level)


def compressed(level: str) -> Image.Image:
    img = plate("compressed_cold_plate", DEEP)
    px = img.load()
    for row in (2, 6, 10):  # three wide vent slots in a recessed frame, two more rows than the plate's thin lines
        for y in (row, row + 1, row + 2):
            for x in range(2, 14):
                edge = y in (row, row + 2)
                px[x, y] = (mix(DARK, VENT[level], 0.3) if edge else glow(level, x, y, "comp")) + (255,)
    for x in range(2, 14):
        px[x, 14] = ramp(DEEP, 0.9) + (255,)  # a bright lip along the bottom
    return frost(img, level)


def sensor(level: str) -> Image.Image:
    img = plate("frost_sensor", GRAPHITE)
    px = img.load()
    for y in range(3, 13):  # the gauge window
        for x in range(3, 13):
            px[x, y] = (0x0C, 0x10, 0x14, 255)
    lit = LEVELS.index(level)
    for bar in range(4):  # four bars, left to right, one per cold level
        height = 2 + bar * 2
        for y in range(11 - height, 11):
            for x in (4 + bar * 2, 5 + bar * 2):
                px[x, y] = (glow(level, x, y, "bar") if bar < lit else (0x26, 0x2C, 0x34)) + (255,)
    return img


def chest(level: str) -> Image.Image:
    img = plate("ice_chest", ICEBOX)
    px = img.load()
    for x in range(1, 15):  # lid line
        px[x, 5] = ramp(ICEBOX, 0.05) + (255,)
        px[x, 6] = ramp(ICEBOX, 0.95) + (255,)
    for y in (6, 7, 8):  # latch
        for x in (7, 8):
            px[x, y] = ramp(ICEBOX, 0.12) + (255,)
    if level != "none":  # a cold glow in the latch
        px[7, 7] = px[8, 7] = VENT[level] + (255,)
    return img


DRAW = {"cold_manifold": manifold, "compressed_cold_plate": compressed, "frost_sensor": sensor, "ice_chest": chest}


def assets() -> None:
    for block, draw in DRAW.items():
        for level in LEVELS:
            out = TEX.parent / "block" / block / f"{level}.png"
            out.parent.mkdir(parents=True, exist_ok=True)
            # the Ice Chest only ever shows none / chilled / frozen (ice and dry ice); the rest reuse the frozen look
            draw("frozen" if block == "ice_chest" and level in ("cryogenic", "absolute") else level).save(out)
            write_json(ASSETS / "models/block" / block / f"{level}.json", {
                "parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/{block}/{level}"}})
        write_json(ASSETS / "models/item" / f"{block}.json", {"parent": f"{MOD}:block/{block}/none"})
        prop = "sensed" if block == "frost_sensor" else "cold"  # the sensor's own property, the rest share `cold`
        variants = {f"{prop}={level}": {"model": f"{MOD}:block/{block}/{level}"} for level in LEVELS}
        write_json(ASSETS / "blockstates" / f"{block}.json", {"variants": variants})
        write_json(DATA / "loot_table/blocks" / f"{block}.json", loot(block))


def recipes() -> None:
    def shaped(name, pattern, key, count=1):
        write_json(REC / "crafting/deepfreeze" / f"{name}.json", {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": m(name)}})
    steel = tag("gated/plates/steel")
    # Chilled-gate machines
    shaped("cold_manifold", ["SPS", "FCF", "SPS"],
           {"S": steel, "P": item("minecraft:packed_ice"), "F": item("create:fluid_pipe"), "C": item("chilled_mechanism")}, 2)
    shaped("frost_sensor", ["SKS", "RCR", "SSS"],
           {"S": steel, "K": item("minecraft:comparator"), "R": item("minecraft:redstone"), "C": item("chilled_mechanism")})
    shaped("ice_chest", ["SPS", "PXP", "SCS"],
           {"S": steel, "P": item("minecraft:packed_ice"), "X": item("minecraft:chest"), "C": item("chilled_mechanism")})
    # Frozen-gate: a Cold Plate with 4x the tanks
    shaped("compressed_cold_plate", ["SBS", "BPB", "SFS"],
           {"S": steel, "B": item("minecraft:blue_ice"), "P": item("cold_plate"), "F": item("frozen_mechanism")})


def tags() -> None:
    subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), "mineable/pickaxe", *BLOCKS], check=True, cwd=ROOT,
                   stdout=subprocess.DEVNULL)


def advancements() -> None:
    def adv(name, title, desc, parent, frame="task"):
        d = {"parent": parent,
             "display": {"icon": {"id": m(name)},
                         "title": {"translate": f"advancements.{MOD}.deepfreeze.{name}.title"},
                         "description": {"translate": f"advancements.{MOD}.deepfreeze.{name}.description"},
                         "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
             "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                       "conditions": {"items": [{"items": [m(name)]}]}}}}
        write_json(DATA / "advancement/deepfreeze" / f"{name}.json", d)
        LANG[f"advancements.{MOD}.deepfreeze.{name}.title"] = title
        LANG[f"advancements.{MOD}.deepfreeze.{name}.description"] = desc
    chilled, frozen = f"{MOD}:deepfreeze/chilled_mechanism", f"{MOD}:deepfreeze/frozen_mechanism"
    adv("cold_manifold", "Cold Pipeline", "Craft a Cold Manifold to carry a Cold Plate's cold down a line.", chilled)
    adv("frost_sensor", "Frost Watch", "Craft a Frost Sensor: redstone and comparator output by the cold beside it.", chilled)
    adv("ice_chest", "Cold Storage", "Craft an Ice Chest, a cold source that burns Ice and Dry Ice.", chilled)
    adv("compressed_cold_plate", "Deep Chill Reserve", "Craft a Compressed Cold Plate with 16,000 mB tanks.", frozen)


def lang() -> None:
    names = {"cold_manifold": "Cold Manifold", "compressed_cold_plate": "Compressed Cold Plate",
             "frost_sensor": "Frost Sensor", "ice_chest": "Ice Chest"}
    for bid, name in names.items():
        LANG[f"block.{MOD}.{bid}"] = name
        LANG[f"{MOD}.display_source.{bid}"] = name
    t = lambda bid, kind, text: LANG.__setitem__(f"block.{MOD}.{bid}.tooltip.{kind}", text)  # noqa: E731
    t("cold_manifold", "summary", "Carries the cold of a _Cold Plate_ down a line of manifolds, up to 8 blocks away.")
    t("cold_manifold", "condition1", "Next to a Cold Plate, Ice Chest or another Manifold")
    t("cold_manifold", "behaviour1", "A machine beside the line sees the strongest cold at its source, and its demand drains that "
      "plate. A manifold takes cold only from one closer to the source, so a cut line empties at once. Up to 8 blocks from the source.")
    t("compressed_cold_plate", "summary", "A _Cold Plate_ with four times the tanks: 16,000 mB in, 16,000 mB out.")
    t("compressed_cold_plate", "condition1", "Next to a machine that needs cold")
    t("compressed_cold_plate", "behaviour1", "Takes and returns the same fluids at the same rate as the Cold Plate; only the tanks are bigger.")
    t("frost_sensor", "summary", "Gives _redstone_ by the cold beside it: none 0, chilled 3, frozen 7, cryogenic 11, absolute 15.")
    t("frost_sensor", "condition1", "Next to a Cold Plate, Cold Manifold, Ice Chest or Cryogenic Trap")
    t("frost_sensor", "behaviour1", "The comparator output is the same number. A Display Link shows the level.")
    t("ice_chest", "summary", "An item-fed _cold source_: burns Ice, Packed Ice and Blue Ice (chilled) or Dry Ice (frozen).")
    t("ice_chest", "condition1", "Next to a machine that needs cold (or a Cold Manifold carrying it)")
    t("ice_chest", "behaviour1", "Right-click with fuel to load its 6 slots, with an empty hand to take it all back. It only burns "
      "while a machine asks for cold. Ice lasts 60 s, Packed Ice 240 s, Blue Ice 600 s, Dry Ice 180 s.")
    LANG[f"{MOD}.ice_chest.burn"] = "Burning: %s s"
    LANG[f"{MOD}.ice_chest.items"] = "Fuel: %s"
    LANG[f"{MOD}.display_source.deepfreeze.cold"] = "Cold: %s"
    LANG[f"{MOD}.display_source.deepfreeze.hops"] = "Hops: %s / %s"
    LANG[f"{MOD}.display_source.deepfreeze.signal"] = "Signal: %s"
    LANG[f"{MOD}.display_source.deepfreeze.burn"] = "Burning: %s s"
    LANG[f"{MOD}.display_source.deepfreeze.items"] = "Fuel: %s"
    LANG[f"{MOD}.info.deepfreeze.cold_manifold"] = (
        "Crafted with a Chilled Mechanism. Put it next to a Cold Plate (or Ice Chest) and chain more manifolds: every block of "
        "the line shows the plate's cold level (up to 8 blocks), so a machine beside it runs as if the plate were there. "
        "A machine's demand reaches the plate through the line, so the plate drains only while something works. A manifold "
        "takes cold only from a block closer to the source; cut the line and it empties at once.")
    LANG[f"{MOD}.info.deepfreeze.compressed_cold_plate"] = (
        "Crafted from a Cold Plate, Blue Ice, Steel Plates and a Frozen Mechanism (so it is Thermal gated too). The same "
        "fluids, drain and return as the Cold Plate, with 16,000 mB tanks instead of 4000.")
    LANG[f"{MOD}.info.deepfreeze.frost_sensor"] = (
        "Crafted with a Chilled Mechanism and a Comparator. Reads the best Cold Plate, Cold Manifold, Ice Chest or Cryogenic "
        "Trap on its six sides: none 0, chilled 3, frozen 7, cryogenic 11, absolute 15 redstone, also as comparator output. "
        "A Display Link shows the level.")
    LANG[f"{MOD}.info.deepfreeze.ice_chest"] = (
        "Crafted with a Chilled Mechanism and a Chest. Six slots of fuel: Ice (60 s), Packed Ice (240 s) and Blue Ice "
        "(600 s) give chilled cold, Dry Ice (180 s) gives frozen. It burns only while a machine beside it (or beside a Cold "
        "Manifold line it feeds) asks for cold, best fuel first. Nothing comes out of it but your hand; hoppers can only insert.")


def main() -> None:
    assets()
    recipes()
    tags()
    advancements()
    lang()
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)
    print(f"Generated cold network: {len(BLOCKS)} blocks, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
