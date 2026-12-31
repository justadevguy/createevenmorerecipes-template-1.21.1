#!/usr/bin/env python3
"""Generates the Logistics Extensions update's blocks (guide/systems/logistics-extensions.md).

Chat 1 builds the framework and the vault extensions: Vault Stack I / II / III, Vault Filter, Vault Lock, Vault Magnet
I / II / III and Vault Ledger (package `logext/`, holder `LogExt`). Chat 3 adds the Stock Link extensions (Link Filter, Reserve,
Gate, Quota, Ledger, Address). Chat 2 adds the Vault Label, Void, Tidy, Ejector and
Overflow and the Extension Copier item (an item: texture, model, recipe and lang only, no blockstate or loot).
Chat 5 adds the Link Alarm, Gauge Guard and Readout Gauge plates, the Compressed Hub (a full cube with a `powered` state:
`compressed_hub` and `compressed_hub_on` textures) and the eight Extension Rack decor blocks (`extension_rack_*`, cubes and
one pillar; crafted from the casing, the others by stonecutting).

Usage (repo root, needs Pillow):

    python3 tools/logext/gen_logext.py

Writes, for every block in BLOCKS:
  * textures/block/logext/<id>_front.png (a framed plate with the family's symbol; the Lock has an `_on` face too);
  * models/block/logext/block.json (the 3-deep plate, host to the north) and one child model per block, blockstates
    (facing, plus powered for the Lock), item models (the front texture as a flat icon);
  * loot tables, crafting recipes (`recipe/crafting/logext/`), the `advancement/logext/` tab, the mineable/pickaxe
    entries (through tools/tag_add.py) and the lang block (through tools/lang_add.py).
Everything is deterministic: a rerun leaves `git status` clean. The numbers in the lang texts (stack x2 / x4 / x8, magnet
radius 3 / 5 / 8, scan every 10 ticks, 8 items, ledger 8 rows every 20 ticks, ejector 16 items / 4 drops every 20 ticks and
8 dropped items cap, tidy once per 20 ticks) are copied from VaultStackBlockEntity, VaultMagnetBlockEntity,
VaultLedgerBlockEntity, VaultEjectorBlockEntity and VaultTidyBlockEntity: change them together. Later chats of the update add their blocks to
BLOCKS here.
"""

import json
import subprocess
import sys
from pathlib import Path

from PIL import Image

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data"
MOD = "createevenmorerecipes"

# ---------------------------------------------------------------------------------------------------------------------
# Blocks: id, family (symbol), display name, tier (0 = none, 1-3 pips), frame colours dark -> light
# ---------------------------------------------------------------------------------------------------------------------

IRON = [(0x4a, 0x4f, 0x55), (0x72, 0x79, 0x80), (0x9a, 0xa2, 0xaa), (0xc6, 0xcd, 0xd3)]
STEEL = [(0x2c, 0x42, 0x5e), (0x45, 0x66, 0x8f), (0x62, 0x8a, 0xbf), (0x8c, 0xb2, 0xdf)]
TITAN = [(0x14, 0x4f, 0x4a), (0x1f, 0x7d, 0x74), (0x35, 0xb0, 0xa3), (0x6b, 0xdc, 0xcf)]
BRASS = [(0x6b, 0x4f, 0x12), (0x9c, 0x7a, 0x22), (0xd1, 0xa9, 0x3a), (0xec, 0xca, 0x58)]
RED = [(0x5a, 0x1a, 0x14), (0x8a, 0x2a, 0x20), (0xc0, 0x42, 0x34), (0xe8, 0x70, 0x5a)]
LEDGER = [(0x2a, 0x40, 0x3a), (0x3f, 0x62, 0x58), (0x5c, 0x8c, 0x7e), (0x86, 0xb8, 0xa8)]
VOID = [(0x2a, 0x14, 0x3a), (0x4a, 0x24, 0x66), (0x6e, 0x3a, 0x96), (0x96, 0x60, 0xc0)]
ORANGE = [(0x6b, 0x3a, 0x12), (0x9c, 0x5c, 0x22), (0xd1, 0x82, 0x3a), (0xec, 0xa0, 0x58)]
SKY = [(0x1a, 0x3a, 0x5a), (0x2e, 0x62, 0x94), (0x4a, 0x90, 0xd0), (0x7a, 0xbc, 0xf0)]

BLOCKS = [
    ("vault_stack_i", "stack", "Vault Stack I", 1, IRON),
    ("vault_stack_ii", "stack", "Vault Stack II", 2, STEEL),
    ("vault_stack_iii", "stack", "Vault Stack III", 3, TITAN),
    ("vault_filter", "filter", "Vault Filter", 0, BRASS),
    ("vault_lock", "lock", "Vault Lock", 0, RED),
    ("vault_magnet_i", "magnet", "Vault Magnet I", 1, IRON),
    ("vault_magnet_ii", "magnet", "Vault Magnet II", 2, STEEL),
    ("vault_magnet_iii", "magnet", "Vault Magnet III", 3, TITAN),
    ("vault_ledger", "ledger", "Vault Ledger", 0, LEDGER),
    ("vault_label", "label", "Vault Label", 0, LEDGER),
    ("vault_void", "void", "Vault Void", 0, VOID),
    ("vault_tidy", "tidy", "Vault Tidy", 0, BRASS),
    ("vault_ejector", "ejector", "Vault Ejector", 0, ORANGE),
    ("vault_overflow", "overflow", "Vault Overflow", 0, TITAN),
    ("link_filter", "linkfilter", "Link Filter", 0, SKY),
    ("link_reserve", "reserve", "Link Reserve", 0, BRASS),
    ("link_gate", "gate", "Link Gate", 0, RED),
    ("link_quota", "quota", "Link Quota", 0, ORANGE),
    ("link_ledger", "linkledger", "Link Ledger", 0, LEDGER),
    ("link_address", "address", "Link Address", 0, TITAN),
    ("gauge_gate", "gaugegate", "Gauge Gate", 0, RED),
    ("gauge_eco", "eco", "Gauge Eco", 0, TITAN),
    ("gauge_dial", "dial", "Gauge Dial", 0, ORANGE),
    ("gauge_output", "output", "Gauge Output", 0, BRASS),
    ("gauge_ledger", "gaugeledger", "Gauge Ledger", 0, LEDGER),
    ("gauge_priority", "priority", "Gauge Priority", 0, VOID),
    ("link_alarm", "alarm", "Link Alarm", 0, ORANGE),
    ("gauge_guard", "guard", "Gauge Guard", 0, SKY),
    ("readout_gauge", "readout", "Extension Readout Gauge", 0, LEDGER),
]

HUB = "compressed_hub"
RACK = ["casing", "plating", "panel", "grate", "vent", "lamp", "pillar", "cabinet"]
RACK_NAMES = {"casing": "Casing", "plating": "Plating", "panel": "Panel", "grate": "Grate", "vent": "Vent",
              "lamp": "Lamp", "pillar": "Pillar", "cabinet": "Cabinet"}

# Blocks whose state has `powered` (a LogExtLockBlock) but the same picture either way.
POWERED_SAME = {"vault_tidy", "vault_ejector", "link_ledger", "gauge_ledger"}
# Families with an open and a closed picture (a `powered` state): family -> (open symbol, closed symbol).
LOCKISH = {"lock": ("lock_open", "lock_closed"), "gate": ("gate_open", "gate_closed"),
          "gaugegate": ("gate_open", "gate_closed")}
COPIER = "extension_copier"

PANEL = (0x1c, 0x24, 0x28)
ICON = (0xe6, 0xf0, 0xf2)
ICON_ON = (0x9a, 0xf0, 0x9a)
ICON_OFF = (0xff, 0xa0, 0x90)

SYMBOLS = {
    "stack": ["...##...", "..####..", "...##...", "########", "........", "########", "........", "########"],
    "filter": ["########", "########", ".######.", "..####..", "...##...", "...##...", "...##...", "...##..."],
    "lock_closed": ["..####..", ".##..##.", ".##..##.", "########", "########", "###..###", "########", "########"],
    "lock_open": ["..####..", ".##..##.", ".##.....", ".##.....", "########", "###..###", "###..###", "########"],
    "magnet": [".######.", "########", "##....##", "##....##", "##....##", "##....##", "##....##", "##....##"],
    "ledger": ["#.######", "........", "#.######", "........", "#.####..", "........", "#.######", "........"],
    "label": ["########", "#......#", "#.####.#", "#.#..#.#", "#.####.#", "#......#", "########", "........"],
    "void": ["..####..", ".#....#.", "#..##..#", "#.#..#.#", "#.#..#.#", "#..##..#", ".#....#.", "..####.."],
    "tidy": ["......##", ".....###", "....####", "...#####", "..######", ".#######", "########", "########"],
    "ejector": ["...##...", "..####..", ".######.", "...##...", "...##...", "...##...", "########", "########"],
    "overflow": ["#......#", "#......#", "#......#", "#......#", "#.####.#", "########", "..####..", "...##..."],
    "linkfilter": ["########", "########", ".######.", "..####..", "...##...", "...##...", "...##...", "...##..."],
    "reserve": ["#......#", "#......#", "#......#", "#......#", "........", "########", "########", "########"],
    "gate_open": ["#......#", "#......#", "#......#", "#......#", "#......#", "#......#", "#......#", "########"],
    "gate_closed": ["########", "#......#", "########", "#......#", "########", "#......#", "########", "#......#"],
    "quota": ["..####..", ".#.##.#.", "#..##..#", "#..###.#", "#......#", "#......#", ".#....#.", "..####.."],
    "linkledger": ["#.######", "........", "#.######", "........", "#.####..", "........", "#.######", "........"],
    "address": ["########", "##....##", "#.#..#.#", "#..##..#", "#......#", "#......#", "#......#", "########"],
    "eco": ["########", ".#....#.", "..#..#..", "...##...", "...##...", "..#..#..", ".#....#.", "########"],
    "dial": ["..####..", ".#....#.", "#...#..#", "#..#...#", "#.#....#", "#......#", ".#....#.", "..####.."],
    "output": ["....###.", "...###..", "..###...", ".######.", "...###..", "..###...", ".###....", ".##....."],
    "gaugeledger": ["#.######", "........", "#.######", "........", "#.####..", "........", "#.######", "........"],
    "priority": ["...##...", "..####..", ".##..##.", "#......#", "...##...", "..####..", ".##..##.", "#......#"],
    "alarm": ["...##...", "..####..", ".######.", ".######.", ".######.", "########", "........", "...##..."],
    "guard": ["########", "########", "##.##.##", "##.##.##", ".##..##.", "..####..", "...##...", "........"],
    "readout": ["..####..", ".#....#.", "#......#", "#..##..#", "#.#.#..#", "#......#", ".######.", "........"],
    "hub": ["#..##..#", "........", "#..##..#", "..####..", "..####..", "#..##..#", "........", "#..##..#"],
    "copier": ["..####..", ".#....#.", ".#.##.#.", ".#.##.#.", "########", "#......#", "#.####.#", "########"],
}


def texture(symbol, tier, frame, icon=ICON):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge == 0:
                c = frame[0]
            elif edge == 1:
                c = frame[3] if (x + y) < 15 else frame[1]
            elif edge == 2:
                c = frame[2] if (x + y) < 15 else frame[1]
            else:
                c = PANEL
            px[x, y] = c + (255,)
    for r, row in enumerate(SYMBOLS[symbol]):
        for c, ch in enumerate(row):
            if ch == "#":
                px[4 + c, 3 + r] = icon + (255,)
    # tier pips under the symbol
    for i in range(tier):
        px[6 + i * 2 - (tier - 1), 12] = frame[3] + (255,)
        px[6 + i * 2 - (tier - 1) + 1, 12] = frame[3] + (255,)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px[x, y] = frame[0] + (255,)
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


# ---------------------------------------------------------------------------------------------------------------------
# Assets
# ---------------------------------------------------------------------------------------------------------------------

def loot(bid):
    write_json(DATA / MOD / ("loot_table/blocks/%s.json" % bid), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, bid)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, bid),
    })


def write_assets():
    write_json(ASSETS / "models/block/logext/block.json", {
        "parent": "block/block",
        "render_type": "minecraft:cutout",
        "textures": {"side": "create:block/brass_casing", "front": "create:block/brass_casing",
                     "particle": "create:block/brass_casing"},
        "elements": [{
            "name": "Plate (host to the north, 3 deep)",
            "from": [0, 0, 0], "to": [16, 16, 3],
            "faces": {
                "north": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "north"},
                "south": {"uv": [0, 0, 16, 16], "texture": "#front"},
                "east": {"uv": [13, 0, 16, 16], "texture": "#side"},
                "west": {"uv": [0, 0, 3, 16], "texture": "#side"},
                "up": {"uv": [0, 0, 16, 3], "texture": "#side"},
                "down": {"uv": [0, 13, 16, 16], "texture": "#side"},
            },
        }],
    })
    rot = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    for bid, family, _, tier, frame in BLOCKS:
        tex_dir = ASSETS / "textures/block/logext"
        tex_dir.mkdir(parents=True, exist_ok=True)

        def model(name, face):
            write_json(ASSETS / ("models/block/logext/%s.json" % name), {
                "parent": "%s:block/logext/block" % MOD,
                "textures": {"front": "%s:block/logext/%s" % (MOD, face), "side": "create:block/brass_casing",
                             "particle": "create:block/brass_casing"},
            })

        if family in LOCKISH:
            texture(LOCKISH[family][0], tier, frame, ICON_ON).save(tex_dir / (bid + "_front.png"))
            texture(LOCKISH[family][1], tier, frame, ICON_OFF).save(tex_dir / (bid + "_on_front.png"))
            model(bid, bid + "_front")
            model(bid + "_on", bid + "_on_front")
            variants = {}
            for f, r in rot.items():
                variants["facing=%s,powered=false" % f] = dict({"model": "%s:block/logext/%s" % (MOD, bid)}, **r)
                variants["facing=%s,powered=true" % f] = dict({"model": "%s:block/logext/%s_on" % (MOD, bid)}, **r)
            write_json(ASSETS / ("blockstates/%s.json" % bid), {"variants": variants})
        else:
            texture(family, tier, frame).save(tex_dir / (bid + "_front.png"))
            model(bid, bid + "_front")
            if bid in POWERED_SAME:
                variants = {}
                for f, r in rot.items():
                    for pw in ("false", "true"):
                        variants["facing=%s,powered=%s" % (f, pw)] = dict({"model": "%s:block/logext/%s" % (MOD, bid)}, **r)
                write_json(ASSETS / ("blockstates/%s.json" % bid), {"variants": variants})
            else:
                write_json(ASSETS / ("blockstates/%s.json" % bid), {"variants": {
                    "facing=%s" % f: dict({"model": "%s:block/logext/%s" % (MOD, bid)}, **r) for f, r in rot.items()}})
        write_json(ASSETS / ("models/item/%s.json" % bid), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "%s:block/logext/%s_front" % (MOD, bid)},
        })
        loot(bid)
    # The Compressed Hub: a cube with a closed / open indicator (the same picture for both mode readings; powered is the input)
    tex_dir = ASSETS / "textures/block/logext"
    cube_texture("hub", STEEL, ICON).save(tex_dir / (HUB + ".png"))
    cube_texture("hub", STEEL, ICON_ON).save(tex_dir / (HUB + "_on.png"))
    for suffix in ("", "_on"):
        write_json(ASSETS / ("models/block/logext/%s%s.json" % (HUB, suffix)), {
            "parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/logext/%s%s" % (MOD, HUB, suffix)}})
    write_json(ASSETS / ("blockstates/%s.json" % HUB), {"variants": {
        "powered=false": {"model": "%s:block/logext/%s" % (MOD, HUB)},
        "powered=true": {"model": "%s:block/logext/%s_on" % (MOD, HUB)}}})
    write_json(ASSETS / ("models/item/%s.json" % HUB), {"parent": "%s:block/logext/%s" % (MOD, HUB)})
    loot(HUB)
    # The Extension Rack decor
    for name in RACK:
        bid = "extension_rack_" + name
        if name == "pillar":
            rack_texture("pillar_side").save(tex_dir / (bid + "_side.png"))
            rack_texture("pillar_end").save(tex_dir / (bid + "_end.png"))
            write_json(ASSETS / ("models/block/logext/%s.json" % bid), {
                "parent": "minecraft:block/cube_column",
                "textures": {"end": "%s:block/logext/%s_end" % (MOD, bid), "side": "%s:block/logext/%s_side" % (MOD, bid)}})
            write_json(ASSETS / ("blockstates/%s.json" % bid), {"variants": {
                "axis=y": {"model": "%s:block/logext/%s" % (MOD, bid)},
                "axis=z": {"model": "%s:block/logext/%s" % (MOD, bid), "x": 90},
                "axis=x": {"model": "%s:block/logext/%s" % (MOD, bid), "x": 90, "y": 90}}})
        else:
            rack_texture(name).save(tex_dir / (bid + ".png"))
            write_json(ASSETS / ("models/block/logext/%s.json" % bid), {
                "parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/logext/%s" % (MOD, bid)}})
            write_json(ASSETS / ("blockstates/%s.json" % bid), {"variants": {
                "": {"model": "%s:block/logext/%s" % (MOD, bid)}}})
        write_json(ASSETS / ("models/item/%s.json" % bid), {"parent": "%s:block/logext/%s" % (MOD, bid)})
        loot(bid)
    # The Extension Copier item
    copier_frame = BRASS
    texture("copier", 0, copier_frame).save(ASSETS / ("textures/item/%s.png" % COPIER))
    write_json(ASSETS / ("models/item/%s.json" % COPIER), {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "%s:item/%s" % (MOD, COPIER)},
    })


def cube_texture(symbol, frame, icon):
    """A full-face cube texture: a framed panel (like the plates) with a bigger symbol."""
    img = texture(symbol, 0, frame, icon)
    px = img.load()
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14), (7, 1), (8, 1), (7, 14), (8, 14), (1, 7), (1, 8), (14, 7), (14, 8)):
        px[x, y] = frame[2] + (255,)
    return img


def rack_texture(kind):
    """The Extension Rack decor textures: logistics-blue sheet metal with a different pattern each."""
    base, mid, light, dark = SKY[1], SKY[2], SKY[3], SKY[0]
    img = Image.new("RGBA", (16, 16), base + (255,))
    px = img.load()

    def put(x, y, c):
        px[x, y] = c + (255,)

    def frame(inner):
        for i in range(16):
            for c in (0, 15):
                put(i, c, dark)
                put(c, i, dark)
        for i in range(1, 15):
            put(i, 1, light)
            put(1, i, light)
            put(i, 14, mid if inner else dark)
            put(14, i, mid if inner else dark)

    if kind == "casing":
        frame(True)
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            put(x, y, light)
            put(x + 1, y, dark)
            put(x, y + 1, dark)
    elif kind == "plating":
        for y in range(16):
            for x in range(16):
                c = mid if y % 4 in (1, 2) else base
                put(x, y, dark if y % 4 == 0 else c)
        for y in range(1, 16, 4):
            for x in range(16):
                put(x, y, light)
    elif kind == "panel":
        frame(False)
        for y in range(4, 12):
            for x in range(4, 12):
                put(x, y, dark if x in (4, 11) or y in (4, 11) else mid)
    elif kind == "grate":
        for y in range(16):
            for x in range(16):
                hole = x % 4 in (1, 2) and y % 4 in (1, 2)
                put(x, y, (0x0c, 0x14, 0x1c) if hole else mid)
        frame(False)
    elif kind == "vent":
        frame(True)
        for y in range(3, 13, 2):
            for x in range(3, 13):
                put(x, y, (0x0c, 0x14, 0x1c))
                put(x, y + 1, dark if y + 1 < 13 else base)
    elif kind == "lamp":
        for y in range(16):
            for x in range(16):
                put(x, y, (0xf4, 0xe6, 0x9c))
        for i in range(16):
            for c in (0, 15):
                put(i, c, SKY[3])
                put(c, i, SKY[3])
        for i in range(1, 15):
            for c in (1, 14):
                put(i, c, (0xff, 0xf6, 0xc8))
                put(c, i, (0xff, 0xf6, 0xc8))
        for i in range(4, 12):
            put(i, 8, (0xd8, 0xc0, 0x6a))
            put(8, i, (0xd8, 0xc0, 0x6a))
    elif kind == "pillar_side":
        for y in range(16):
            for x in range(16):
                put(x, y, mid if x in (4, 5, 10, 11) else base)
        for y in range(16):
            for x in (0, 15):
                put(x, y, dark)
            for x in (3, 6, 9, 12):
                put(x, y, dark)
        for y in range(0, 16, 5):
            for x in range(16):
                put(x, y, light)
    elif kind == "pillar_end":
        frame(False)
        for y in range(16):
            for x in range(16):
                d = (x - 7.5) ** 2 + (y - 7.5) ** 2
                if 14 <= d <= 30:
                    put(x, y, light if d < 22 else dark)
                elif d < 14:
                    put(x, y, mid)
    elif kind == "cabinet":
        frame(True)
        for y0 in (3, 9):
            for y in range(y0, y0 + 4):
                for x in range(3, 13):
                    put(x, y, dark if y in (y0, y0 + 3) or x in (3, 12) else mid)
            for x in (6, 7, 8, 9):
                put(x, y0 + 2, light)
    return img


# ---------------------------------------------------------------------------------------------------------------------
# Recipes (Logistics Mechanism gate; the higher tiers add gated plates, which carry the Thermal gate)
# ---------------------------------------------------------------------------------------------------------------------

def write_recipes():
    folder = DATA / MOD / "recipe/crafting/logext"
    mech = item("%s:logistics_mechanism" % MOD)
    casing = item("create:brass_casing")
    steel = tag("%s:gated/plates/steel" % MOD)
    titan = tag("%s:gated/plates/titanium" % MOD)

    def shapeless(bid, ingredients, category="misc"):
        write_json(folder / ("%s.json" % bid), {
            "type": "minecraft:crafting_shapeless", "category": category,
            "ingredients": ingredients,
            "result": {"id": "%s:%s" % (MOD, bid), "count": 1},
        })

    def own(bid):
        return item("%s:%s" % (MOD, bid))

    shapeless("vault_stack_i", [mech, casing, item("minecraft:barrel")])
    shapeless("vault_stack_ii", [own("vault_stack_i"), mech, steel, steel])
    shapeless("vault_stack_iii", [own("vault_stack_ii"), mech, titan, titan])
    shapeless("vault_filter", [mech, casing, item("create:filter")])
    shapeless("vault_lock", [mech, casing, item("minecraft:iron_bars"), item("minecraft:redstone")], "redstone")
    shapeless("vault_magnet_i", [mech, casing, item("minecraft:ender_pearl"), item("minecraft:iron_ingot")])
    shapeless("vault_magnet_ii", [own("vault_magnet_i"), mech, steel, steel, item("minecraft:ender_pearl")])
    shapeless("vault_magnet_iii", [own("vault_magnet_ii"), mech, titan, titan, item("minecraft:ender_eye")])
    shapeless("vault_ledger", [mech, casing, item("minecraft:comparator"), item("create:electron_tube")], "redstone")
    shapeless("vault_label", [mech, casing, item("minecraft:item_frame")])
    shapeless("vault_void", [mech, casing, steel, item("minecraft:magma_block")])
    shapeless("vault_tidy", [mech, casing, item("minecraft:hopper"), item("minecraft:redstone")], "redstone")
    shapeless("vault_ejector", [mech, casing, item("minecraft:dropper"), item("create:chute")], "redstone")
    shapeless("vault_overflow", [mech, casing, item("minecraft:hopper"), item("minecraft:cauldron")])
    # Link Filter / Link Gate each have one extra item so they do not clash with Vault Filter / Vault Lock.
    shapeless("link_filter", [mech, casing, item("create:filter"), item("create:electron_tube")])
    shapeless("link_reserve", [mech, casing, item("minecraft:chest")])
    shapeless("link_gate", [mech, casing, item("minecraft:iron_bars"), item("minecraft:redstone_torch")], "redstone")
    shapeless("link_quota", [mech, casing, item("minecraft:clock"), item("create:electron_tube")])
    shapeless("link_ledger", [mech, casing, item("minecraft:comparator"), item("minecraft:paper")], "redstone")
    shapeless("link_address", [mech, casing, item("create:package_filter"), item("create:brass_sheet")])
    shapeless("gauge_gate", [mech, casing, item("minecraft:iron_bars"), item("minecraft:lever")], "redstone")
    shapeless("gauge_eco", [mech, casing, item("minecraft:clock"), item("minecraft:repeater")], "redstone")
    shapeless("gauge_dial", [mech, casing, item("minecraft:comparator"), item("create:analog_lever")], "redstone")
    shapeless("gauge_output", [mech, casing, item("minecraft:redstone_torch"), item("minecraft:comparator")], "redstone")
    shapeless("gauge_ledger", [mech, casing, item("minecraft:comparator"), item("minecraft:book")], "redstone")
    shapeless("gauge_priority", [mech, casing, item("create:precision_mechanism"), item("minecraft:gold_ingot")])
    shapeless(COPIER, [mech, item("create:brass_sheet"), item("create:clipboard")])
    # Chat 5. The Hub is the only recipe here with a Thermal Mechanism (and, through the gated Steel plates, the Steel gate).
    shapeless("link_alarm", [mech, casing, item("minecraft:bell"), item("minecraft:redstone")], "redstone")
    shapeless("gauge_guard", [mech, casing, item("minecraft:shield"), item("minecraft:barrel")])
    shapeless("readout_gauge", [mech, casing, item("minecraft:comparator"), item("minecraft:spyglass")], "redstone")
    shapeless(HUB, [item("%s:thermal_mechanism" % MOD), mech, casing, steel, steel, item("minecraft:comparator")], "redstone")
    # Extension Rack: the casing is crafted, every other piece is cut from it (1:1, and back to the casing).
    write_json(folder / "extension_rack_casing.json", {
        "type": "minecraft:crafting_shapeless", "category": "building",
        "ingredients": [casing, item("minecraft:iron_ingot")],
        "result": {"id": "%s:extension_rack_casing" % MOD, "count": 2},
    })
    write_json(folder / "extension_rack_lamp.json", {
        "type": "minecraft:crafting_shapeless", "category": "building",
        "ingredients": [own("extension_rack_casing"), item("minecraft:glowstone_dust")],
        "result": {"id": "%s:extension_rack_lamp" % MOD, "count": 1},
    })
    cut = DATA / MOD / "recipe/stonecutting/logext"
    for name in RACK:
        if name in ("casing", "lamp"):
            continue
        write_json(cut / ("extension_rack_%s.json" % name), {
            "type": "minecraft:stonecutting", "ingredient": own("extension_rack_casing"),
            "result": {"id": "%s:extension_rack_%s" % (MOD, name), "count": 1}})
    for name in RACK:
        if name == "casing":
            continue
        write_json(cut / ("extension_rack_casing_from_%s.json" % name), {
            "type": "minecraft:stonecutting", "ingredient": own("extension_rack_" + name),
            "result": {"id": "%s:extension_rack_casing" % MOD, "count": 1}})


# ---------------------------------------------------------------------------------------------------------------------
# Advancements (tab `logext`; all watch the inventory)
# ---------------------------------------------------------------------------------------------------------------------

def write_advancements():
    folder = DATA / MOD / "advancement/logext"

    def adv(name, icon, parent, items, frame="task", background=None):
        data = {"display": {
            "icon": {"id": icon},
            "title": {"translate": "advancements.%s.logext.%s.title" % (MOD, name)},
            "description": {"translate": "advancements.%s.logext.%s.description" % (MOD, name)},
            "frame": frame, "show_toast": True, "announce_to_chat": parent is not None, "hidden": False}}
        if background:
            data["display"]["background"] = background
        if parent:
            data["parent"] = "%s:logext/%s" % (MOD, parent)
        data["criteria"] = {"has_item": {"trigger": "minecraft:inventory_changed",
                                         "conditions": {"items": [{"items": items}]}}}
        data["requirements"] = [["has_item"]]
        write_json(folder / ("%s.json" % name), data)

    allitems = ["%s:%s" % (MOD, b[0]) for b in BLOCKS] + ["%s:%s" % (MOD, COPIER), "%s:%s" % (MOD, HUB)]
    adv("root", "%s:vault_stack_i" % MOD, None, allitems, background="minecraft:textures/block/terracotta.png")
    adv("stack", "%s:vault_stack_iii" % MOD, "root", ["%s:vault_stack_iii" % MOD], frame="goal")
    adv("lock", "%s:vault_lock" % MOD, "root", ["%s:vault_lock" % MOD])
    adv("magnet", "%s:vault_magnet_iii" % MOD, "root", ["%s:vault_magnet_ii" % MOD, "%s:vault_magnet_iii" % MOD], frame="goal")
    adv("ledger", "%s:vault_ledger" % MOD, "root", ["%s:vault_ledger" % MOD])
    adv("label", "%s:vault_label" % MOD, "root", ["%s:vault_label" % MOD])
    adv("void", "%s:vault_void" % MOD, "root", ["%s:vault_void" % MOD])
    adv("tidy", "%s:vault_tidy" % MOD, "root", ["%s:vault_tidy" % MOD])
    adv("ejector", "%s:vault_ejector" % MOD, "root", ["%s:vault_ejector" % MOD, "%s:vault_overflow" % MOD])
    adv("link", "%s:link_filter" % MOD, "root", ["%s:link_filter" % MOD, "%s:link_address" % MOD])
    adv("rationing", "%s:link_quota" % MOD, "root", ["%s:link_reserve" % MOD, "%s:link_quota" % MOD])
    adv("closing", "%s:link_gate" % MOD, "root", ["%s:link_gate" % MOD])
    adv("books", "%s:link_ledger" % MOD, "root", ["%s:link_ledger" % MOD])
    adv("paused", "%s:gauge_gate" % MOD, "root", ["%s:gauge_gate" % MOD])
    adv("eco", "%s:gauge_eco" % MOD, "root", ["%s:gauge_eco" % MOD])
    adv("dial", "%s:gauge_dial" % MOD, "root", ["%s:gauge_dial" % MOD, "%s:gauge_output" % MOD])
    adv("orderbook", "%s:gauge_ledger" % MOD, "root", ["%s:gauge_ledger" % MOD])
    adv("priority", "%s:gauge_priority" % MOD, "root", ["%s:gauge_priority" % MOD], frame="goal")
    adv("copier", "%s:%s" % (MOD, COPIER), "root", ["%s:%s" % (MOD, COPIER)], frame="goal")
    adv("alarm", "%s:link_alarm" % MOD, "root", ["%s:link_alarm" % MOD])
    adv("guard", "%s:gauge_guard" % MOD, "root", ["%s:gauge_guard" % MOD])
    adv("readout", "%s:readout_gauge" % MOD, "root", ["%s:readout_gauge" % MOD])
    adv("hub", "%s:%s" % (MOD, HUB), "root", ["%s:%s" % (MOD, HUB)], frame="goal")
    adv("rack", "%s:extension_rack_casing" % MOD, "root", ["%s:extension_rack_%s" % (MOD, n) for n in RACK])


# ---------------------------------------------------------------------------------------------------------------------
# Tags and lang
# ---------------------------------------------------------------------------------------------------------------------

def write_tags():
    ids = ["%s:%s" % (MOD, b[0]) for b in BLOCKS] + ["%s:%s" % (MOD, HUB)] + ["%s:extension_rack_%s" % (MOD, n) for n in RACK]
    subprocess.run([sys.executable, str(ROOT / "tools/tag_add.py"), "mineable/pickaxe"] + ids, check=True,
                   stdout=subprocess.DEVNULL)


GAUGE_WHERE = "A Factory Gauge (also the Advanced and Parallel gauges): it acts on every panel of the gauge block"

TEXTS = {
    "stack": ("Bolts onto a _vault_ and makes every slot of it hold _%s_ times as many items.",
              "Any vault, on any block of the multiblock: Create's own and every metal vault",
              "Slots hold _x%s_ of the item's stack size (%s of a 64-stack). Items that do not stack stay single. "
              "Several Vault Stacks on one vault: the best one counts. Taking the extension off keeps what is inside, "
              "but the vault takes no more until it is under the normal size again."),
    "filter": ("Bolts onto a _vault_ and keeps unwanted items out. Put an item or a filter in the ghost slot.",
               "Any vault, on any block of the multiblock",
               "The vault only takes in what the filter lets through: an item, a Filter or an Attribute Filter. An empty "
               "filter takes everything; several Vault Filters add up. Items already inside stay."),
    "lock": ("Bolts onto a _vault_ and, while it is _powered_, stops anything coming out of it.",
             "Any vault, on any block of the multiblock",
             "While powered, hoppers, chutes, Packagers, Stock Keepers and arms find the vault empty. Inserting still works. "
             "Any powered Vault Lock locks the whole multiblock."),
    "magnet": ("Bolts onto a _vault_ and pulls the _items lying around_ it straight into the vault.",
               "Any vault, on any block of the multiblock",
               "Every _10_ ticks it takes up to _8_ item entities within _%s_ blocks of the plate (nearest first). "
               "The vault's own rules apply: a Vault Filter keeps unwanted items on the ground, a full vault leaves the rest."),
    "ledger": ("Bolts onto a _vault_ and counts what it holds: a comparator signal and a Display Link list.",
               "Any vault, on any block of the multiblock",
               "Adds up the vault once a second and keeps the _8_ biggest item kinds. Comparator: how full the vault is "
               "(counting a Vault Stack's bigger slots). A Display Link shows the counts, goggles list them."),
    "label": ("Bolts onto a _vault_ and draws what it holds on its face: an item and the count.",
              "Any vault, on any block of the multiblock",
              "Shows the item the vault holds most of, with its count. Put an item or a filter in the ghost slot to count that "
              "instead (a filter counts every item it lets through). Counts once a second."),
    "void": ("Bolts onto a _vault_ and _destroys_ the chosen item once the vault has no room left for it.",
             "Any vault, on any block of the multiblock",
             "Choose an item in the ghost slot (an empty slot destroys nothing). Only what a hopper, chute or Packager is "
             "trying to put in is destroyed, and only when the whole vault has no room for it: nothing inside is touched, and an "
             "item a Vault Filter turns away is never destroyed. A Vault Overflow gets first pick of what does not fit."),
    "tidy": ("Bolts onto a _vault_ and sorts it when the redstone signal _turns on_.",
             "Any vault, on any block of the multiblock",
             "Merges stacks of the same kind (up to the slot size, a Vault Stack's bigger slots count) and lays everything out "
             "by item id from the first slot. Nothing is lost or made. At most one sort per second."),
    "ejector": ("Bolts onto a _vault_ and pushes items out of it into the inventory or open space _in front_ of the plate.",
                "Any vault, on any block of the multiblock",
                "Every second it moves one kind of item: up to _16_ into an inventory in front, or up to _4_ dropped into open space "
                "there (drops need an item in the ghost slot, and stop while 8 items already lie in front). A redstone signal "
                "pauses it; a powered Vault Lock stops it too."),
    "overflow": ("Bolts onto a _vault_ and passes what does not fit on to the inventory _in front_ of the plate.",
                 "Any vault, on any block of the multiblock",
                 "Only items that were turned away because the whole vault has no room for them are forwarded; nothing inside "
                 "is moved. Chain it into a second vault or a chest. Two Overflows facing each other cannot loop."),
    "linkfilter": ("Bolts onto a _Stock Link_ and makes it answer only for the items you choose. Put an item or a filter in the ghost slot.",
                   "A Stock Link, Priority Link or Reserve Link (so also a Compressed Packager it sits on)",
                   "The link only offers and sends what the filter lets through: an item, a Filter or an Attribute Filter. An empty "
                   "filter answers for everything; several Link Filters add up."),
    "reserve": ("Bolts onto a _Stock Link_ and keeps a number of every item _out of reach_ of requests.",
                "A Stock Link, Priority Link or Reserve Link (so also a Compressed Packager it sits on)",
                "The link offers and sends its stock minus the reserve for every item kind: _8_ to _512_ in steps of 8, set by "
                "scrolling on the plate (default 64). Several Link Reserves: the biggest counts."),
    "gate": ("Bolts onto a _Stock Link_ and shuts it while it is _powered_.",
             "A Stock Link, Priority Link or Reserve Link (so also a Compressed Packager it sits on)",
             "A shut link offers nothing and sends nothing, so the network answers from its other links. Create caches a network's "
             "stock for a second, so a Stock Keeper may need that long to notice. Any shut Link Gate shuts the link."),
    "quota": ("Bolts onto a _Stock Link_ and caps how many items it sends _per minute_.",
              "A Stock Link, Priority Link or Reserve Link (so also a Compressed Packager it sits on)",
              "Once the minute's quota is used up, requests go to the network's other links. The minute starts with the first item "
              "sent. The quota is _16_ to _1024_ items in steps of 16, set by scrolling on the plate (default 128). What is left is also "
              "the most the link offers of any item. Several Link Quotas: the smallest amount left counts."),
    "linkledger": ("Bolts onto a _Stock Link_ and keeps score of what it sends: a count per item and a comparator signal.",
                   "A Stock Link, Priority Link or Reserve Link (so also a Compressed Packager it sits on)",
                   "Counts what the link promised to requests: the _32_ biggest item kinds are kept and the top _8_ shown by a Display Link "
                   "and the goggles. The comparator gives _15_ for 2 seconds after every send. A redstone signal turning on clears the ledger."),
    "address": ("Bolts onto a _Stock Link_ and makes it answer only requests with a matching _address_. Put a Package Filter or a Logistics Filter in the ghost slot.",
                "A Stock Link, Priority Link or Reserve Link (so also a Compressed Packager it sits on)",
                "A Package Filter matches the address on it (Create's wildcards work); a Logistics Filter allows or blocks addresses like a "
                "Logistics Node. An empty slot answers every address; several Link Addresses add up. The link still shows its stock to "
                "everyone: only what it sends is limited."),
    "gaugegate": ("Bolts onto a _Factory Gauge_ and pauses its requests while it is _powered_.",
                  "%s",
                  "While powered, no panel of the gauge sends a request or a restock order, like a Redstone Link pointed at the gauge. "
                  "The gauge still checks its stock, so its light and outputs stay right. Any powered Gauge Gate pauses the gauge."),
    "eco": ("Bolts onto a _Factory Gauge_ and makes it check its stock _less often_ while it has what it needs.",
            "%s",
            "A gauge checks its network's stock every tick. While its target is covered (in stock, or promised and on its way) a gauge "
            "with a Gauge Eco checks only every _1_ to _10_ seconds (scroll on the plate, default 2). A short gauge still checks every tick, "
            "so requests are not delayed. Goggles count the checks saved."),
    "dial": ("Bolts onto a _Factory Gauge_ and lets an _analog redstone signal_ set its target.",
             "%s",
             "Signal 15 = the full amount set on the plate (scroll, _1_ to _100_, default 64), signal 0 = target 0 (the gauge rests), in "
             "proportion between. The amount is in the gauge's own unit (items or stacks). The Dial owns the target: one set by hand is "
             "put back within a second."),
    "output": ("Bolts onto a _Factory Gauge_ and gives out a _redstone signal_ for its state.",
               "%s",
               "Choose on the plate: _Satisfied_ (every panel has its target in stock), _Short_ (a panel is missing items and nothing on "
               "its way covers it) or _Requesting_ (a delivery is on its way). Gives 15 on every side but the one against the gauge (so it never pauses its own gauge) and to a comparator; "
               "looks twice a second."),
    "gaugeledger": ("Bolts onto a _Factory Gauge_ and keeps score of its _requests_: a count per item and a comparator signal.",
                    "%s",
                    "Counts every request and restock order the gauge sends and the items each one promised (_16_ item kinds kept, the top "
                    "_8_ shown by a Display Link and the goggles). The comparator gives _15_ for 2 seconds after a request. A redstone signal "
                    "turning on clears it."),
    "priority": ("Bolts onto a _Factory Gauge_ and makes it _request first_ when gauges compete for the same items.",
                 "%s",
                 "Priority _1_ to _10_ (scroll on the plate, default 5; a gauge without one is 0). While the gauge is short and nothing on its "
                 "way covers it, the inputs of one request are held back from every gauge of lower priority on the same network. A restocker "
                 "holds back what it is missing. Equal priorities do not hold back from each other."),
    "alarm": ("Bolts onto a _Stock Link_ and gives a _redstone signal_ while the stock of a chosen item runs low.",
              "A Stock Link, Priority Link or Reserve Link (so also a Compressed Packager it sits on)",
              "Two boxes on the plate: put an item or a filter in the ghost slot (a filter adds up everything it lets through) and scroll the "
              "threshold, _16_ to _1024_ in steps of 16 (default 64). While the packager holds less than that, the plate gives 15 on every "
              "side but the one against the link (a powered link would switch itself off) and to a comparator. It reads the packager's real stock once a second, before any Link Reserve or Link Quota. "
              "An empty ghost slot gives no alarm."),
    "guard": ("Bolts onto a _Factory Gauge_ and holds a panel's requests back while sending one would be pointless.",
              "%s",
              "A panel waits while the items it has already promised reach the limit on the plate (_16_ to _1024_, default 128), or, on a "
              "restocker, while the inventory it fills has no room for its item. The other panels of the block carry on, and stock is "
              "still checked. Each panel is judged every half second. Several Gauge Guards: any one can hold a panel."),
    "readout": ("Bolts onto a _vault_, _Stock Link_ or _Factory Gauge_ and gives a _comparator signal_ for what it does.",
                "Any vault, Stock Link or Factory Gauge",
                "Vault: how full it is (a Vault Stack's bigger slots count). Stock Link: how many item kinds it offers right now, through its "
                "Link Filter, Gate, Reserve and Quota (15 for 15 or more). Gauge: how many of its panels that have an item have it in stock, "
                "as a share of 15. Read once a second; a Display Link shows the reading as text."),
}
for _f in ("gaugegate", "eco", "dial", "output", "gaugeledger", "priority", "guard"):
    TEXTS[_f] = (TEXTS[_f][0], TEXTS[_f][1] % GAUGE_WHERE, TEXTS[_f][2])


HUB_TEXT = ("Serves up to _5_ hosts touching it, of any kind, and shuts them all with one redstone signal.",
            "A vault, a Stock Link or a Factory Gauge on up to five of its sides",
            "While shut, vaults give nothing out (like a Vault Lock), Stock Links offer and send nothing (like a Link Gate) and Factory "
            "Gauges send no requests (like a Gauge Gate). Scroll on the Hub to shut it while it has a signal or while it has none. "
            "The comparator gives 3 for every host served; goggles list them.",
            "Compressed",
            "One Hub replaces up to five plates, but it only shuts and opens: filters, quotas and the other plates still need their own block.")

COPIER_TEXT = ("Copies the _ghost filter settings_ of a Logistics Extension and pastes them onto others.",
               "Right-click an extension to copy it, another to paste. Sneak-click an extension to copy again, sneak-click in "
               "the air to clear.")


def write_lang():
    lang = {}
    for bid, family, name, tier, _ in BLOCKS:
        k = "block.%s.%s" % (MOD, bid)
        summary, where, behaviour = TEXTS[family]
        lang[k] = name
        if family == "stack":
            mult = 2 ** tier
            lang[k + ".tooltip.summary"] = summary % mult
            lang[k + ".tooltip.behaviour1"] = behaviour % (mult, 64 * mult)
        elif family == "magnet":
            radius = (3, 5, 8)[tier - 1]
            lang[k + ".tooltip.summary"] = summary
            lang[k + ".tooltip.behaviour1"] = behaviour % radius
        else:
            lang[k + ".tooltip.summary"] = summary
            lang[k + ".tooltip.behaviour1"] = behaviour
        lang[k + ".tooltip.condition1"] = where
        if family == "void":
            lang[k + ".tooltip.condition2"] = "Warning"
            lang[k + ".tooltip.behaviour2"] = "Destroyed items are gone for good. Choose the item carefully."
        if family == "magnet":
            lang[k + ".tooltip.condition2"] = "Sable"
            lang[k + ".tooltip.behaviour2"] = "Works on a Sable sub-level too: the search follows the moving vault."
    hub_key = "block.%s.%s" % (MOD, HUB)
    lang[hub_key] = "Compressed Hub"
    lang[hub_key + ".tooltip.summary"] = HUB_TEXT[0]
    lang[hub_key + ".tooltip.condition1"] = HUB_TEXT[1]
    lang[hub_key + ".tooltip.behaviour1"] = HUB_TEXT[2]
    lang[hub_key + ".tooltip.condition2"] = HUB_TEXT[3]
    lang[hub_key + ".tooltip.behaviour2"] = HUB_TEXT[4]
    for name in RACK:
        lang["block.%s.extension_rack_%s" % (MOD, name)] = "Extension Rack " + RACK_NAMES[name]
    lang.update({
        "createevenmorerecipes.logext.on": "On: %s",
        "createevenmorerecipes.logext.not_attached": "Not attached: needs %s",
        "createevenmorerecipes.logext.host.vault": "a vault (any metal, any block of the multiblock)",
        "createevenmorerecipes.logext.host.link": "a Stock Link",
        "createevenmorerecipes.logext.host.gauge": "a Factory Gauge",
        "createevenmorerecipes.logext.host.any": "a vault, a Stock Link or a Factory Gauge",
        "createevenmorerecipes.logext.alarm.label": "Alarm below",
        "createevenmorerecipes.logext.alarm.choose": "Choose an item to watch",
        "createevenmorerecipes.logext.alarm.low": "%s: only %s in stock, alarm below %s",
        "createevenmorerecipes.logext.alarm.ok": "%s: %s in stock (alarm below %s)",
        "createevenmorerecipes.logext.guard.label": "Hold at promised items",
        "createevenmorerecipes.logext.guard.clear": "Not holding anything (limit %s promised)",
        "createevenmorerecipes.logext.guard.holding": "Holding: %s panels with too many promised, %s with a full target (limit %s)",
        "createevenmorerecipes.logext.readout.vault": "Vault %s%% full: signal %s",
        "createevenmorerecipes.logext.readout.link": "Offers %s item kinds: signal %s",
        "createevenmorerecipes.logext.readout.gauge": "%s of %s panels satisfied: signal %s",
        "createevenmorerecipes.logext.readout.none": "Nothing to read",
        "createevenmorerecipes.logext.hub.label": "Shut while",
        "createevenmorerecipes.logext.hub.mode.shut_on_signal": "Powered",
        "createevenmorerecipes.logext.hub.mode.shut_without_signal": "Not powered",
        "createevenmorerecipes.logext.hub.serving": "Serving %s of %s hosts",
        "createevenmorerecipes.logext.hub.shut": "Shut: vaults locked, links closed, gauges paused",
        "createevenmorerecipes.logext.hub.open": "Open",
        "createevenmorerecipes.display_source.compressed_hub": "Compressed Hub",
        "createevenmorerecipes.logext.display.idle": "Not attached",
        "createevenmorerecipes.logext.display.on": "On: %s",
        "createevenmorerecipes.logext.stack.goggles": "Slots hold x%s as many items",
        "createevenmorerecipes.logext.stack.beaten": "A better Vault Stack counts: x%s",
        "createevenmorerecipes.logext.stack.readout": "Slots x%s",
        "createevenmorerecipes.logext.filter.any": "Takes everything in (empty filter)",
        "createevenmorerecipes.logext.filter.item": "Takes in: %s",
        "createevenmorerecipes.logext.lock.locked": "Locked: nothing comes out",
        "createevenmorerecipes.logext.lock.open": "Open",
        "createevenmorerecipes.logext.magnet.goggles": "Range %s blocks, up to %s items every %s s",
        "createevenmorerecipes.logext.magnet.range": "Range %s blocks",
        "createevenmorerecipes.logext.ledger.full": "Vault %s%% full",
        "createevenmorerecipes.logext.ledger.empty": "Nothing inside",
        "createevenmorerecipes.logext.label.shows": "Showing %s x %s",
        "createevenmorerecipes.logext.label.empty": "Nothing to show",
        "createevenmorerecipes.logext.void.none": "Nothing chosen: destroys nothing",
        "createevenmorerecipes.logext.void.item": "Destroys %s when the vault has no room",
        "createevenmorerecipes.logext.void.destroyed": "Destroyed so far: %s",
        "createevenmorerecipes.logext.tidy.goggles": "Sorts the vault when the signal turns on",
        "createevenmorerecipes.logext.tidy.idle": "Not sorted yet",
        "createevenmorerecipes.logext.tidy.done": "Last sort: %s stacks",
        "createevenmorerecipes.logext.ejector.paused": "Paused by redstone",
        "createevenmorerecipes.logext.ejector.inventory": "Pushes up to %s items a second into the inventory in front",
        "createevenmorerecipes.logext.ejector.drops": "Drops up to %s items a second in front",
        "createevenmorerecipes.logext.ejector.needs_filter": "Nothing in front takes items: choose an item to drop",
        "createevenmorerecipes.logext.ejector.item": "Moves: %s",
        "createevenmorerecipes.logext.overflow.ready": "Passes surplus items on to the inventory in front",
        "createevenmorerecipes.logext.overflow.none": "Nothing in front takes items",
        "createevenmorerecipes.logext.linkfilter.any": "Answers for every item (empty filter)",
        "createevenmorerecipes.logext.linkfilter.item": "Answers for: %s",
        "createevenmorerecipes.logext.address.any": "Answers every address",
        "createevenmorerecipes.logext.address.only": "Answers requests for: %s",
        "createevenmorerecipes.logext.address.list": "Address rules: %s",
        "createevenmorerecipes.logext.reserve.label": "Reserve",
        "createevenmorerecipes.logext.reserve.readout": "Keeps %s of each item back",
        "createevenmorerecipes.logext.reserve.goggles": "Keeps %s of each item back",
        "createevenmorerecipes.logext.gate.shut": "Shut: the link does not answer",
        "createevenmorerecipes.logext.gate.open": "Open",
        "createevenmorerecipes.logext.quota.label": "Items per minute",
        "createevenmorerecipes.logext.quota.readout": "Sent %s of %s this minute",
        "createevenmorerecipes.logext.quota.goggles": "Sent %s of %s items this minute",
        "createevenmorerecipes.logext.linkledger.total": "Sent so far: %s items",
        "createevenmorerecipes.logext.linkledger.empty": "Nothing sent yet",
        "createevenmorerecipes.display_source.link_ledger": "Link Ledger",
        "createevenmorerecipes.logext.gaugegate.shut": "Shut: the gauge sends no requests",
        "createevenmorerecipes.logext.gaugegate.open": "Open",
        "createevenmorerecipes.logext.eco.label": "Check interval while covered",
        "createevenmorerecipes.logext.eco.every": "Checks stock every %s s while covered",
        "createevenmorerecipes.logext.eco.saved": "Stock checks saved: %s",
        "createevenmorerecipes.logext.dial.label": "Target at full signal",
        "createevenmorerecipes.logext.dial.readout": "Signal %s: target %s of %s",
        "createevenmorerecipes.logext.output.label": "Signal when",
        "createevenmorerecipes.logext.output.mode.satisfied": "Satisfied",
        "createevenmorerecipes.logext.output.mode.short": "Short",
        "createevenmorerecipes.logext.output.mode.requesting": "Requesting",
        "createevenmorerecipes.logext.output.on": "Signal on: %s",
        "createevenmorerecipes.logext.output.off": "Signal off (on when: %s)",
        "createevenmorerecipes.logext.gaugeledger.total": "Requests: %s, items promised: %s",
        "createevenmorerecipes.logext.gaugeledger.empty": "No requests yet",
        "createevenmorerecipes.logext.priority.label": "Priority",
        "createevenmorerecipes.logext.priority.readout": "Priority %s (a plain gauge is 0)",
        "createevenmorerecipes.logext.priority.held": "Holding back %s items",
        "createevenmorerecipes.display_source.gauge_ledger": "Gauge Ledger",
        "createevenmorerecipes.logext.copier.empty": "Right-click an extension to copy its settings",
        "createevenmorerecipes.logext.copier.holds": "Holds the settings of: %s",
        "createevenmorerecipes.logext.copier.copied": "Copied the settings of %s",
        "createevenmorerecipes.logext.copier.nothing": "%s has no settings to copy",
        "createevenmorerecipes.logext.copier.pasted": "Pasted the settings onto %s",
        "createevenmorerecipes.logext.copier.no_match": "%s has nothing to paste onto",
        "createevenmorerecipes.logext.copier.cleared": "Cleared the copied settings",
        "item.createevenmorerecipes.%s" % COPIER: "Extension Copier",
        "item.createevenmorerecipes.%s.tooltip.summary" % COPIER: COPIER_TEXT[0],
        "item.createevenmorerecipes.%s.tooltip.condition1" % COPIER: "Right-click an extension",
        "item.createevenmorerecipes.%s.tooltip.behaviour1" % COPIER: COPIER_TEXT[1],
        "createevenmorerecipes.display_source.logext": "Logistics Extension",
        "createevenmorerecipes.display_source.vault_ledger": "Vault Ledger",
        # JEI info pages
        "createevenmorerecipes.info.logext.general1": "A Logistics Extension is a thin plate you bolt onto a vault, a Stock Link or a Factory Gauge. "
            "It changes what the host does and needs no shaft and no stress. Place it against the host; it works from the moment it touches it.",
        "createevenmorerecipes.info.logext.general2": "Made with a Logistics Mechanism and a Brass Casing; the second and third tiers add Steel or Titanium plates. "
            "Goggles show the host and the extension's reading, and a Display Link can read it.",
        "createevenmorerecipes.info.logext.vault_stack": "A Vault Stack makes every slot of the vault hold 2x / 4x / 8x the item's stack size (Stack I / II / III), "
            "so 128 / 256 / 512 of a 64-stack. Items that do not stack stay single. Several on one vault: the best counts.",
        "createevenmorerecipes.info.logext.vault_filter": "A Vault Filter has a ghost slot: the vault only takes in what it lets through (items, Filters, Attribute Filters). "
            "Empty means everything; several Vault Filters add up. Items already inside stay.",
        "createevenmorerecipes.info.logext.vault_lock": "While a Vault Lock is powered, nothing can be taken out of the vault: hoppers, chutes, Packagers and arms see it empty. "
            "Inserting still works. It fits any vault, Create's own and the metal ones.",
        "createevenmorerecipes.info.logext.vault_magnet": "A Vault Magnet takes the items lying within 3 / 5 / 8 blocks (Magnet I / II / III) straight into the vault, "
            "up to 8 items every 10 ticks, nearest first. A Vault Filter keeps unwanted items on the ground.",
        "createevenmorerecipes.info.logext.vault_ledger": "A Vault Ledger adds the vault up once a second: comparator signal = how full it is, a Display Link lists the 8 biggest item kinds, "
            "goggles show them too.",
        "createevenmorerecipes.info.logext.vault_label": "A Vault Label draws an item and its count on its face: the item the vault holds most of, "
            "or the one chosen in its ghost slot (a filter counts everything it lets through). It counts once a second.",
        "createevenmorerecipes.info.logext.vault_void": "A Vault Void destroys the chosen item when it arrives and the whole vault has no room for it. "
            "An empty slot destroys nothing, nothing inside is touched, and an item a Vault Filter turns away is not destroyed. "
            "A Vault Overflow gets first pick of what does not fit.",
        "createevenmorerecipes.info.logext.vault_tidy": "A Vault Tidy sorts the vault when its redstone signal turns on: stacks are merged up to the slot size "
            "and laid out by item id from the first slot. At most one sort per second.",
        "createevenmorerecipes.info.logext.vault_ejector": "A Vault Ejector moves one kind of item a second out of the vault: up to 16 into the inventory in front, "
            "or up to 4 dropped into open space there (drops need an item in the ghost slot and stop while 8 items lie in front). "
            "Redstone pauses it.",
        "createevenmorerecipes.info.logext.vault_overflow": "A Vault Overflow passes the items the vault has no room for on to the inventory in front of its plate. "
            "Nothing inside is moved, and two Overflows facing each other cannot loop.",
        "createevenmorerecipes.info.logext.link_filter": "A Link Filter has a ghost slot: the Stock Link only offers and sends what it lets through (items, Filters, Attribute Filters). "
            "Empty means everything; several Link Filters add up. Works on Priority and Reserve Links too.",
        "createevenmorerecipes.info.logext.link_reserve": "A Link Reserve keeps 8 to 512 of every item (scroll on the plate, default 64) out of reach of requests: "
            "the link offers and sends its stock minus the reserve. Several: the biggest counts.",
        "createevenmorerecipes.info.logext.link_gate": "A powered Link Gate shuts the Stock Link: it offers and sends nothing, so the network answers from its other links. "
            "Create caches network stock for a second, so changes show up with that delay.",
        "createevenmorerecipes.info.logext.link_quota": "A Link Quota caps what the Stock Link sends to 16 to 1024 items per minute (scroll on the plate, default 128); "
            "when it is used up, requests go to other links. The minute starts with the first item sent.",
        "createevenmorerecipes.info.logext.link_ledger": "A Link Ledger counts what the Stock Link sends: the 32 biggest item kinds are kept, the top 8 shown by a Display Link and the goggles. "
            "The comparator gives 15 for 2 seconds after every send; a redstone signal turning on clears it.",
        "createevenmorerecipes.info.logext.link_address": "A Link Address makes the Stock Link answer only requests with a matching address: put a Package Filter (Create's wildcards work) "
            "or a Logistics Filter in the ghost slot. Empty answers every address; what the link offers is not hidden.",
        "createevenmorerecipes.info.logext.gauge_gate": "A powered Gauge Gate pauses the Factory Gauge: no panel of it sends a request or a restock order. "
            "It acts on every panel of the gauge block, the Advanced and Parallel gauges too.",
        "createevenmorerecipes.info.logext.gauge_eco": "A Gauge Eco makes the gauge check its stock only every 1 to 10 seconds (scroll, default 2) while its target is covered, "
            "instead of every tick. A short gauge still checks every tick. The goggles count the checks saved.",
        "createevenmorerecipes.info.logext.gauge_dial": "A Gauge Dial sets the gauge's target from an analog redstone signal: 15 = the full amount on the plate (1 to 100, default 64), "
            "0 = nothing, in proportion between, in the gauge's own unit. A target set by hand is put back within a second.",
        "createevenmorerecipes.info.logext.gauge_output": "A Gauge Output gives a redstone signal of 15 while the gauge is Satisfied, Short (nothing on its way covers it) "
            "or Requesting (a delivery is on its way), chosen on the plate. It looks twice a second.",
        "createevenmorerecipes.info.logext.gauge_ledger": "A Gauge Ledger counts the gauge's requests and the items they promised (16 kinds kept, top 8 shown by a Display Link and the goggles). "
            "The comparator gives 15 for 2 seconds after a request; a redstone signal turning on clears it.",
        "createevenmorerecipes.info.logext.gauge_priority": "A Gauge Priority gives the gauge a priority of 1 to 10 (default 5; plain gauges are 0). While it is short, the inputs of one request "
            "are held back from lower-priority gauges on the same network, so it requests first. Equal priorities share.",
        "createevenmorerecipes.info.logext.link_alarm": "A Link Alarm gives a redstone signal while the Stock Link's packager holds less than a threshold of the chosen item "
            "(ghost slot, an item or a filter; threshold 16 to 1024 by scrolling, default 64). It reads the real stock once a second, before any Reserve or Quota.",
        "createevenmorerecipes.info.logext.gauge_guard": "A Gauge Guard holds a panel's requests back while the items it has promised reach a limit (16 to 1024, default 128) "
            "or, on a restocker, while the inventory it fills is full for its item. The other panels carry on; stock is still checked.",
        "createevenmorerecipes.info.logext.readout_gauge": "An Extension Readout Gauge gives a comparator signal for any host: how full a vault is, how many item kinds a Stock Link offers right now, "
            "or how many of a gauge's panels have their item in stock (as a share of 15). Read once a second.",
        "createevenmorerecipes.info.logext.compressed_hub": "A Compressed Hub touches up to five hosts, of any kind, and shuts them all together while it is powered (or, scrolled the other way, "
            "while it is not): vaults give nothing out, Stock Links answer nothing, Factory Gauges send no requests. Its comparator gives 3 per host served.",
        "createevenmorerecipes.info.logext.extension_rack": "Extension Rack blocks are decor in the logistics blue: casing, plating, panel, grate, vent, lamp, pillar and cabinet. "
            "Craft the casing from a Brass Casing and an Iron Ingot, then cut the others from it at a Stonecutter (and back).",
        "createevenmorerecipes.info.logext.extension_copier": "The Extension Copier copies the ghost filter settings of a Logistics Extension and pastes them onto others. "
            "Right-click to copy or paste, sneak-click to copy again, sneak-click in the air to clear.",
        # Advancements
        "advancements.createevenmorerecipes.logext.root.title": "Logistics Extensions",
        "advancements.createevenmorerecipes.logext.root.description": "Bolt a plate onto a vault and change what it does",
        "advancements.createevenmorerecipes.logext.stack.title": "Deep Pockets",
        "advancements.createevenmorerecipes.logext.stack.description": "Build a Vault Stack III: every slot holds eight times as much",
        "advancements.createevenmorerecipes.logext.lock.title": "Keyholder",
        "advancements.createevenmorerecipes.logext.lock.description": "Build a Vault Lock and keep a vault shut with a redstone signal",
        "advancements.createevenmorerecipes.logext.magnet.title": "Spring Cleaning",
        "advancements.createevenmorerecipes.logext.magnet.description": "Build a Vault Magnet II and let the vault tidy the floor",
        "advancements.createevenmorerecipes.logext.ledger.title": "Counting the Stock",
        "advancements.createevenmorerecipes.logext.ledger.description": "Build a Vault Ledger and read what the vault holds",
        "advancements.createevenmorerecipes.logext.label.title": "Well Labelled",
        "advancements.createevenmorerecipes.logext.label.description": "Build a Vault Label and see what is inside without opening anything",
        "advancements.createevenmorerecipes.logext.void.title": "Into the Void",
        "advancements.createevenmorerecipes.logext.void.description": "Build a Vault Void: what does not fit is simply gone",
        "advancements.createevenmorerecipes.logext.tidy.title": "Everything in Its Place",
        "advancements.createevenmorerecipes.logext.tidy.description": "Build a Vault Tidy and sort a vault with one pulse",
        "advancements.createevenmorerecipes.logext.ejector.title": "Overflowing",
        "advancements.createevenmorerecipes.logext.ejector.description": "Build a Vault Ejector or a Vault Overflow and move items out of a vault",
        "advancements.createevenmorerecipes.logext.link.title": "Picky Seller",
        "advancements.createevenmorerecipes.logext.link.description": "Build a Link Filter or a Link Address and make a Stock Link choosy",
        "advancements.createevenmorerecipes.logext.rationing.title": "Rationing",
        "advancements.createevenmorerecipes.logext.rationing.description": "Build a Link Reserve or a Link Quota and stop a Stock Link giving everything away",
        "advancements.createevenmorerecipes.logext.closing.title": "Closing Time",
        "advancements.createevenmorerecipes.logext.closing.description": "Build a Link Gate and shut a Stock Link with a redstone signal",
        "advancements.createevenmorerecipes.logext.books.title": "Balancing the Books",
        "advancements.createevenmorerecipes.logext.books.description": "Build a Link Ledger and see what a Stock Link has sent",
        "advancements.createevenmorerecipes.logext.paused.title": "Hold Your Horses",
        "advancements.createevenmorerecipes.logext.paused.description": "Build a Gauge Gate and pause a Factory Gauge with a redstone signal",
        "advancements.createevenmorerecipes.logext.eco.title": "Energy Saver",
        "advancements.createevenmorerecipes.logext.eco.description": "Build a Gauge Eco and let a satisfied gauge rest",
        "advancements.createevenmorerecipes.logext.dial.title": "Turn the Dial",
        "advancements.createevenmorerecipes.logext.dial.description": "Build a Gauge Dial or a Gauge Output and wire a Factory Gauge into redstone",
        "advancements.createevenmorerecipes.logext.orderbook.title": "Order Book",
        "advancements.createevenmorerecipes.logext.orderbook.description": "Build a Gauge Ledger and count what a Factory Gauge has asked for",
        "advancements.createevenmorerecipes.logext.priority.title": "First in Line",
        "advancements.createevenmorerecipes.logext.priority.description": "Build a Gauge Priority and let one gauge request before the others",
        "advancements.createevenmorerecipes.logext.alarm.title": "Wake-Up Call",
        "advancements.createevenmorerecipes.logext.alarm.description": "Build a Link Alarm and get a signal when a stock runs low",
        "advancements.createevenmorerecipes.logext.guard.title": "Sensible Limits",
        "advancements.createevenmorerecipes.logext.guard.description": "Build a Gauge Guard and stop a gauge over-ordering",
        "advancements.createevenmorerecipes.logext.readout.title": "Reading the Room",
        "advancements.createevenmorerecipes.logext.readout.description": "Build an Extension Readout Gauge and read any host with a comparator",
        "advancements.createevenmorerecipes.logext.hub.title": "Grand Central",
        "advancements.createevenmorerecipes.logext.hub.description": "Build a Compressed Hub and control a vault, a link and a gauge with one signal",
        "advancements.createevenmorerecipes.logext.rack.title": "Server Room",
        "advancements.createevenmorerecipes.logext.rack.description": "Collect every piece of the Extension Rack decor set",
        "advancements.createevenmorerecipes.logext.copier.title": "Copy That",
        "advancements.createevenmorerecipes.logext.copier.description": "Craft an Extension Copier and set up many plates at once",
    })
    subprocess.run([sys.executable, str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(lang), text=True,
                   check=True, stdout=subprocess.DEVNULL)


if __name__ == "__main__":
    write_assets()
    write_recipes()
    write_advancements()
    write_tags()
    write_lang()
    print("Logistics Extensions: %d plates, the Hub and %d rack blocks written" % (len(BLOCKS), len(RACK)))
