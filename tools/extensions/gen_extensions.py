#!/usr/bin/env python3
"""Generates the Extensions update's blocks (guide/systems/extensions.md): the Press, Mixer, Millstone, Deployer and Saw
and Drill Extensions (chat 1) and the Crushing Wheel, Mechanical Arm, Pump, Burner Bellows, Mechanical Crafter and
Workshop Machine Extensions (chat 2), each in a base and a Thermal tier.

Chat 3 adds the Compressed Extension (+ Thermal tier; assets, tag and loot like every extension, recipes and lang here),
the Extension Clutch (one model per STAGE 0-3) and the Extension Gauge (dial plate on the Service Gauge's model).

Usage (repo root, needs Pillow):

    python3 tools/extensions/gen_extensions.py

Writes, for the 22 blocks `<kind>_extension` and `thermal_<kind>_extension`:
  * textures/block/extension/<id>_front.png (a plate with the host's symbol; brass frame, bronze frame for Thermal);
  * models/block/extension/block.json (the Fan Extension's body with a plain front) and one child model per block,
    blockstates (facing, as the Fan Extension), item models;
  * loot tables, crafting recipes (host + Brass Casing + Thermal Mechanism; Thermal = base + Thermal Mechanism + Forged
    Bronze Sheet Block, as the Thermal Fan Extension), the mineable/pickaxe tag entries;
  * the lang block of the update (names, tooltips, goggles, Display Source), through tools/lang_add.py.
The Fan Extension and Thermal Fan Extension keep their own hand-written assets. Everything is deterministic: a rerun
leaves `git status` clean. The numbers in the lang texts (boost 1.5 / 2 / 3, Thermal 2.25 / 3 / 4.5, stress 2 / 4 / 6,
Thermal 4 / 8 / 12) are copied from ExtensionBlockEntity, the Bellows' fuel economy (1.25 / 1.5 / 2, Thermal 1.625 / 2 /
2.75) and the Crushing Wheel's bonus-output chance (1.1 / 1.2 / 1.4, Thermal 1.25 / 1.4 / 1.5) from MachineBuffs: change
them together.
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
# What each kind is (host item(s), lang texts)
# ---------------------------------------------------------------------------------------------------------------------

KINDS = [
    # key, display name, host items, host name, where (condition text), what it speeds up
    ("press", "Press Extension", ["create:mechanical_press"], "Mechanical Press",
     "On the top or a side of a Mechanical Press (not a shaft end or the underside)", "the press's strokes"),
    ("mixer", "Mixer Extension", ["create:mechanical_mixer"], "Mechanical Mixer",
     "On the top or a side of a Mechanical Mixer (not its underside)", "the mixer's stirring"),
    ("millstone", "Millstone Extension", ["create:millstone"], "Millstone",
     "On a side of a Millstone (not the top or the bottom)", "the millstone's grinding"),
    ("deployer", "Deployer Extension", ["create:deployer"], "Deployer",
     "On any face of a Deployer except its shaft ends and its pole", "the deployer's work cycle"),
    ("cutter", "Saw and Drill Extension", ["create:mechanical_saw", "create:mechanical_drill"], "Mechanical Saw or Drill",
     "On any face of a Mechanical Saw or Drill except its shaft ends and its working end", "the saw's cutting and the drill's breaking",
     {"label3": "Blade",
      "b3": "Right-click with a _Carbon Steel Saw Blade_ to fit it: _x1.25_ the boost for _x1.25_ the stress. Sneak and click with an empty hand to take it out.",
      "tb3": "Right-click with a _Carbon Steel Saw Blade_ to fit it: _x1.25_ the boost for _x1.25_ the stress. Sneak and click with an empty hand to take it out."}),
    # Chat 2: the specialty hosts. The optional last element overrides lang text (see write_lang).
    ("crusher", "Crushing Wheel Extension", ["create:crushing_wheel"], "Crushing Wheel",
     "On the rim of a Crushing Wheel (not its axle ends)", "the wheel's crushing",
     {"label3": "Bonus output",
      "b3": "Also raises the chance of every bonus output _1.1x / 1.2x / 1.4x_ (capped at 1.5x with other buffs). Never on a recipe with a metal output.",
      "tb3": "Also raises the chance of every bonus output _1.25x / 1.4x / 1.5x_. Never on a recipe with a metal output."}),
    ("arm", "Mechanical Arm Extension", ["create:mechanical_arm"], "Mechanical Arm",
     "On a side of a Mechanical Arm (not its top or its mounting face). Also fits the Advanced Mechanical Arm, not the Dual arms",
     "the arm's movements between its interaction points"),
    ("pump", "Pump Extension", ["create:mechanical_pump"], "Mechanical Pump",
     "On a side of a Mechanical Pump (not the pipe ends). Also fits the Bronze, Steel and Compressed pumps",
     "the pump's pressure, and so how much fluid it moves"),
    ("bellows", "Burner Bellows Extension", ["create:blaze_burner"], "Blaze Burner or other heater",
     "On any face of a heater (Blaze Burner, Lava Heater, Coke Firebox, ...) except the top of a Blaze Burner",
     "its fuel lasting longer",
     {"summary": "Bolts onto a _Blaze Burner or other heater_ and makes its fuel last longer using extra kinetic stress. Shaft input on the back.",
      "tsummary": "A _forged_ Burner Bellows Extension: it stretches the fuel _1.5x_ further than the plain one, for _twice_ the stress.",
      "b1": "Fuel lasts _1.25x_ longer below 128 RPM, _1.5x_ from 128 and _2x_ from 256 RPM. It multiplies with Fuel Economy, but fuel never lasts more than _4x_ as long (the Ember Lining counts).",
      "tb1": "Fuel lasts _1.625x_ longer below 128 RPM, _2x_ from 128 and _2.75x_ from 256 RPM, never more than _4x_ with Fuel Economy and the Ember Lining.",
      "label3": "Heat",
      "b3": "Never changes the heat level: Superheated and Ultra still come only from the fuel itself.",
      "tb3": "Never changes the heat level: Superheated and Ultra still come only from the fuel itself."}),
    ("crafter", "Mechanical Crafter Extension", ["create:mechanical_crafter"], "Mechanical Crafter",
     "On a side of a Mechanical Crafter (not its front or its shaft end)", "the crafter's countdown"),
    ("machine", "Workshop Machine Extension", ["createevenmorerecipes:bellows"], "machine of this mod",
     "On any face of a kinetic machine of this mod (Centrifuge, Autoclave, Reactor, Stamping Press, Trip Hammer, ...) except its shaft ends. Not on Parallel row machines",
     "the machine's work"),
]

# 8x8 symbols drawn in the middle of the front plate ('#' = symbol).
SYMBOLS = {
    "press": ["########", "########", "..####..", "...##...", "...##...", "...##...", "########", "########"],
    "mixer": [".#.##.#.", ".#.##.#.", ".#.##.#.", ".#.##.#.", "..####..", "...##...", "...##...", "...##..."],
    "millstone": ["..####..", ".######.", "###..###", "###..###", "###..###", "###..###", ".######.", "..####.."],
    "deployer": ["...##...", "...##...", "...##...", ".######.", ".######.", "...##...", "...##...", "...##..."],
    "cutter": [".#.##.#.", "#.####.#", ".######.", "###..###", "###..###", ".######.", "#.####.#", ".#.##.#."],
    "crusher": ["#..##..#", ".#.##.#.", "..####..", "########", "########", "..####..", ".#.##.#.", "#..##..#"],
    "arm": ["......##", ".....##.", "....##..", "...##...", "..##....", ".##.....", "##......", "########"],
    "pump": ["........", "########", "##....##", "#..##..#", "#..##..#", "##....##", "########", "........"],
    "bellows": ["...##...", "..####..", "...##...", "########", ".######.", "########", ".######.", "..####.."],
    "crafter": ["##.##.##", "##.##.##", "........", "##.##.##", "##.##.##", "........", "##.##.##", "##.##.##"],
    "machine": ["..#..#..", ".######.", "########", "###..###", "###..###", "########", ".######.", "..#..#.."],
    # Compressed: one core with four arms (one shaft, many hosts)
    "compressed": ["...##...", "...##...", "..####..", "########", "########", "..####..", "...##...", "...##..."],
}

# Every extension block that has the plain front plate (the Compressed Extension is not in KINDS: its recipes and lang differ).
ASSET_KINDS = [k[0] for k in KINDS] + ["compressed"]

FRAME = {
    False: [(0x6b, 0x4f, 0x12), (0x9c, 0x7a, 0x22), (0xd1, 0xa9, 0x3a), (0xec, 0xca, 0x58)],
    True: [(0x4a, 0x1e, 0x0c), (0x7e, 0x3a, 0x14), (0xb8, 0x62, 0x24), (0xe8, 0x90, 0x3c)],
}
PANEL = {False: (0x24, 0x22, 0x1c), True: (0x2c, 0x1a, 0x12)}
ICON = {False: (0xf6, 0xe2, 0x9a), True: (0xff, 0xcf, 0x8a)}


def front(kind, thermal):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    frame = FRAME[thermal]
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
                c = PANEL[thermal]
            px[x, y] = c + (255,)
    for r, row in enumerate(SYMBOLS[kind]):
        for c, ch in enumerate(row):
            if ch == "#":
                px[4 + c, 4 + r] = ICON[thermal] + (255,)
    # four rivets in the frame corners
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px[x, y] = frame[0] + (255,)
    return img


def block_id(kind, thermal):
    return ("thermal_" if thermal else "") + kind + "_extension"


# ---------------------------------------------------------------------------------------------------------------------
# File writers
# ---------------------------------------------------------------------------------------------------------------------

def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


def write_assets():
    base_model = json.loads((ASSETS / "models/block/fan_extension/block.json").read_text(encoding="utf-8"))
    elements = base_model["elements"][2:]  # drop the grille and its backing plate
    for element in elements:
        if element["name"] == "Body":
            element["name"] = "Body (plain front plate)"
            element["faces"]["north"] = {"uv": [0, 0, 16, 16], "texture": "#front", "cullface": "north"}
    write_json(ASSETS / "models/block/extension/block.json", {
        "parent": "block/block",
        "render_type": "minecraft:cutout",
        "textures": {"casing": "create:block/brass_casing", "front": "create:block/brass_casing",
                     "opening": "create:block/brass_gearbox", "particle": "create:block/brass_casing"},
        "elements": elements,
    })
    rot = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    for kind in ASSET_KINDS:
        for thermal in (False, True):
            bid = block_id(kind, thermal)
            tex = front(kind, thermal)
            dest = ASSETS / ("textures/block/extension/%s_front.png" % bid)
            dest.parent.mkdir(parents=True, exist_ok=True)
            tex.save(dest)
            casing = "%s:block/thermal_fan_extension/casing" % MOD if thermal else "create:block/brass_casing"
            opening = "%s:block/thermal_fan_extension/opening" % MOD if thermal else "create:block/brass_gearbox"
            write_json(ASSETS / ("models/block/extension/%s.json" % bid), {
                "parent": "%s:block/extension/block" % MOD,
                "textures": {"casing": casing, "front": "%s:block/extension/%s_front" % (MOD, bid),
                             "opening": opening, "particle": casing},
            })
            write_json(ASSETS / ("blockstates/%s.json" % bid), {"variants": {
                "facing=%s" % f: dict({"model": "%s:block/extension/%s" % (MOD, bid)}, **r) for f, r in rot.items()}})
            write_json(ASSETS / ("models/item/%s.json" % bid), {"parent": "%s:block/extension/%s" % (MOD, bid)})
            write_json(DATA / MOD / ("loot_table/blocks/%s.json" % bid), {
                "type": "minecraft:block",
                "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                           "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, bid)}],
                           "conditions": [{"condition": "minecraft:survives_explosion"}]}],
                "random_sequence": "%s:blocks/%s" % (MOD, bid),
            })


def clutch_texture(stage):
    """Brass-framed plate with three rising bars (a signal meter): the first `stage` bars are lit."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    frame = FRAME[False]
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
                c = PANEL[False]
            px[x, y] = c + (255,)
    for i in range(3):
        height = 3 + 2 * i
        color = ICON[False] if i < stage else (0x4a, 0x44, 0x34)
        for x in range(4 + 3 * i, 6 + 3 * i):
            for y in range(12 - height, 12):
                px[x, y] = color + (255,)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px[x, y] = frame[0] + (255,)
    return img


def gauge_face(on):
    """The Extension Gauge's dial: a half circle of ticks with a needle; the powered face has a red lamp."""
    img = Image.new("RGBA", (16, 16), (0x2a, 0x26, 0x1e, 255))
    px = img.load()
    for x in range(16):
        for y in range(16):
            if min(x, y, 15 - x, 15 - y) == 0:
                px[x, y] = (0x9c, 0x7a, 0x22, 255)
    ticks = [(3, 10), (3, 7), (4, 5), (6, 4), (9, 4), (11, 5), (12, 7), (12, 10)]
    for x, y in ticks:
        px[x, y] = (0xf6, 0xe2, 0x9a, 255)
    for x, y in ((7, 9), (8, 8), (9, 7)):  # the needle, pointing up and to the right
        px[x, y] = (0xff, 0xcf, 0x8a, 255)
    px[7, 10] = px[8, 10] = (0x9c, 0x7a, 0x22, 255)
    lamp = (0xff, 0x3a, 0x2a, 255) if on else (0x5a, 0x1c, 0x16, 255)
    for x, y in ((7, 12), (8, 12), (7, 13), (8, 13)):
        px[x, y] = lamp
    return img


def write_extras():
    """The Extension Clutch (a block per STAGE) and the Extension Gauge."""
    cube = {"parent": "minecraft:block/cube_all"}
    for stage in range(4):
        dest = ASSETS / ("textures/block/extension/clutch_stage%d.png" % stage)
        dest.parent.mkdir(parents=True, exist_ok=True)
        clutch_texture(stage).save(dest)
        write_json(ASSETS / ("models/block/extension/clutch_stage%d.json" % stage), dict(
            cube, textures={"all": "%s:block/extension/clutch_stage%d" % (MOD, stage)}))
    write_json(ASSETS / "blockstates/extension_clutch.json", {"variants": {
        "stage=%d" % n: {"model": "%s:block/extension/clutch_stage%d" % (MOD, n)} for n in range(4)}})
    write_json(ASSETS / "models/item/extension_clutch.json", {"parent": "%s:block/extension/clutch_stage3" % MOD})
    write_json(DATA / MOD / "loot_table/blocks/extension_clutch.json", loot("extension_clutch"))

    for on in (False, True):
        name = "extension_gauge_face" + ("_on" if on else "")
        dest = ASSETS / ("textures/block/extension/%s.png" % name)
        dest.parent.mkdir(parents=True, exist_ok=True)
        gauge_face(on).save(dest)
    write_json(ASSETS / "models/block/extension_gauge.json", {
        "parent": "%s:block/service_gauge" % MOD,
        "textures": {"face": "%s:block/extension/extension_gauge_face" % MOD}})
    write_json(ASSETS / "models/block/extension_gauge_on.json", {
        "parent": "%s:block/service_gauge_on" % MOD,
        "textures": {"face": "%s:block/extension/extension_gauge_face_on" % MOD}})
    gauge_rot = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
                 "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
    variants = {}
    for facing, rot in gauge_rot.items():
        for powered in (False, True):
            model = "%s:block/extension_gauge%s" % (MOD, "_on" if powered else "")
            variants["facing=%s,powered=%s" % (facing, str(powered).lower())] = dict({"model": model}, **rot)
    write_json(ASSETS / "blockstates/extension_gauge.json", {"variants": variants})
    write_json(ASSETS / "models/item/extension_gauge.json", {"parent": "%s:item/service_gauge" % MOD,
        "textures": {"face": "%s:block/extension/extension_gauge_face" % MOD}})
    write_json(DATA / MOD / "loot_table/blocks/extension_gauge.json", loot("extension_gauge"))


def loot(bid):
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, bid)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, bid),
    }


def item(i):
    return {"item": i}


def write_recipes():
    folder = DATA / MOD / "recipe/crafting/extensions"
    mech = item("%s:thermal_mechanism" % MOD)
    for kind, _, hosts, *_ in KINDS:
        for n, host in enumerate(hosts):
            name = "%s_extension" % kind + ("" if n == 0 else "_from_%s" % host.split(":")[1])
            write_json(folder / ("%s.json" % name), {
                "type": "minecraft:crafting_shapeless", "category": "misc",
                "ingredients": [item(host), item("create:brass_casing"), mech],
                "result": {"id": "%s:%s_extension" % (MOD, kind), "count": 1},
            })
        write_json(folder / ("thermal_%s_extension.json" % kind), {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item("%s:%s_extension" % (MOD, kind)), mech, item("%s:forged_bronze_sheet_block" % MOD)],
            "result": {"id": "%s:thermal_%s_extension" % (MOD, kind), "count": 1},
        })
    # Chat 3. Compressed Extension: a Workshop Machine Extension (the generic one) between four mechanisms and two forged
    # bronze blocks; the Thermal tier is built like every Thermal extension.
    write_json(folder / "compressed_extension.json", {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": [" F ", "TET", " F "],
        "key": {"F": item("%s:forged_bronze_sheet_block" % MOD), "T": mech, "E": item("%s:machine_extension" % MOD)},
        "result": {"id": "%s:compressed_extension" % MOD, "count": 1},
    })
    write_json(folder / "thermal_compressed_extension.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [item("%s:compressed_extension" % MOD), mech, item("%s:forged_bronze_sheet_block" % MOD)],
        "result": {"id": "%s:thermal_compressed_extension" % MOD, "count": 1},
    })
    write_json(folder / "extension_clutch.json", {
        "type": "minecraft:crafting_shapeless", "category": "redstone",
        "ingredients": [item("create:brass_casing"), item("minecraft:comparator"), item("minecraft:redstone")],
        "result": {"id": "%s:extension_clutch" % MOD, "count": 1},
    })
    write_json(folder / "extension_gauge.json", {
        "type": "minecraft:crafting_shapeless", "category": "redstone",
        "ingredients": [item("create:brass_casing"), item("minecraft:comparator"), item("create:electron_tube")],
        "result": {"id": "%s:extension_gauge" % MOD, "count": 1},
    })


def write_advancements():
    """The Extensions advancement tab (advancement/extensions/). Craft-type ones watch the inventory; Hooked Up, Full
    Throttle and One Drive, Five Hosts are granted by code (criterion `done`, see ExtensionBlockEntity.milestones)."""
    folder = DATA / MOD / "advancement/extensions"
    all_items = ["%s:fan_extension" % MOD, "%s:thermal_fan_extension" % MOD]
    thermal_items = ["%s:thermal_fan_extension" % MOD]
    for kind in ASSET_KINDS:
        for thermal in (False, True):
            all_items.append("%s:%s" % (MOD, block_id(kind, thermal)))
            if thermal:
                thermal_items.append("%s:%s" % (MOD, block_id(kind, thermal)))

    def adv(name, icon, parent, items=None, frame="task", background=None):
        data = {
            "display": {
                "icon": {"id": icon},
                "title": {"translate": "advancements.%s.extensions.%s.title" % (MOD, name)},
                "description": {"translate": "advancements.%s.extensions.%s.description" % (MOD, name)},
                "frame": frame, "show_toast": True, "announce_to_chat": parent is not None, "hidden": False,
            },
        }
        if background:
            data["display"]["background"] = background
        if parent:
            data["parent"] = "%s:extensions/%s" % (MOD, parent)
        if items:
            data["criteria"] = {"has_item": {"trigger": "minecraft:inventory_changed",
                                             "conditions": {"items": [{"items": items}]}}}
            data["requirements"] = [["has_item"]]
        else:
            data["criteria"] = {"done": {"trigger": "minecraft:impossible"}}
            data["requirements"] = [["done"]]
        write_json(folder / ("%s.json" % name), data)

    adv("root", "%s:machine_extension" % MOD, None, all_items, background="minecraft:textures/block/terracotta.png")
    adv("thermal", "%s:thermal_machine_extension" % MOD, "root", thermal_items)
    adv("hooked_up", "%s:press_extension" % MOD, "root")
    adv("full_throttle", "%s:thermal_press_extension" % MOD, "hooked_up", frame="goal")
    adv("compressed", "%s:compressed_extension" % MOD, "hooked_up", ["%s:compressed_extension" % MOD,
                                                                      "%s:thermal_compressed_extension" % MOD])
    adv("one_drive", "%s:thermal_compressed_extension" % MOD, "compressed", frame="challenge")
    adv("clutch", "%s:extension_clutch" % MOD, "root", ["%s:extension_clutch" % MOD])
    adv("gauge", "%s:extension_gauge" % MOD, "root", ["%s:extension_gauge" % MOD])


def write_tags():
    path = DATA / "minecraft/tags/block/mineable/pickaxe.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    for kind in ASSET_KINDS:
        for thermal in (False, True):
            entry = "%s:%s" % (MOD, block_id(kind, thermal))
            if entry not in data["values"]:
                data["values"].append(entry)
    for entry in ("%s:extension_clutch" % MOD, "%s:extension_gauge" % MOD):
        if entry not in data["values"]:
            data["values"].append(entry)
    data["values"].sort()  # the Industry II generator sorts this file too: stay a fixed point of both
    write_json(path, data)


def write_lang_chat3(lang):
    """Compressed Extension, Extension Clutch, Extension Gauge, their goggles, Display Source, JEI info pages and
    advancements. Numbers: boost 1.5 / 2 / 3 (Thermal 2.25 / 3 / 4.5) and stress 2 / 4 / 6 (Thermal 4 / 8 / 12) from
    ExtensionBlockEntity, the Compressed stress share 0.75 (1.5 / 3 / 4.5, Thermal 3 / 6 / 9) and five hosts from
    CompressedExtensionBlockEntity, the Clutch stages from ExtensionClutchBlock.stageFor, the Gauge signal from
    ExtensionGaugeBlockEntity.signalFor."""
    c = "block.%s.compressed_extension" % MOD
    t = "block.%s.thermal_compressed_extension" % MOD
    lang.update({
        c: "Compressed Extension",
        c + ".tooltip.summary": "One shaft drives _up to five machines_ at once: any side except the shaft input can touch a host of any extension kind (Press, Mixer, Millstone, Deployer, Saw, Drill, Crushing Wheel, Arm, Pump, Crafter, heater or Workshop machine).",
        c + ".tooltip.condition1": "Hosts",
        c + ".tooltip.behaviour1": "Every host gets what a plain extension would give: _1.5x_ below 128 RPM, _2x_ from 128 and _3x_ from 256 RPM, inside its own speed cap.",
        c + ".tooltip.condition2": "Stress",
        c + ".tooltip.behaviour2": "_1.5 / 3 / 4.5_ stress per RPM for every host it reaches: a quarter less than separate extensions.",
        c + ".tooltip.condition3": "Limits",
        c + ".tooltip.behaviour3": "Encased Fans keep their own Fan Extension, and Parallel row machines refuse extensions.",
        t: "Thermal Compressed Extension",
        t + ".tooltip.summary": "A _forged_ Compressed Extension: _1.5x_ the boost of the plain one on every host, for _twice_ the stress.",
        t + ".tooltip.condition1": "Hosts",
        t + ".tooltip.behaviour1": "Boosts every host _2.25x_ below 128 RPM, _3x_ from 128 and _4.5x_ from 256 RPM, inside its speed cap.",
        t + ".tooltip.condition2": "Stress",
        t + ".tooltip.behaviour2": "_3 / 6 / 9_ stress per RPM for every host it reaches.",
        t + ".tooltip.condition3": "Limits",
        t + ".tooltip.behaviour3": "Encased Fans keep their own Fan Extension, and Parallel row machines refuse extensions.",
        "block.%s.extension_clutch" % MOD: "Extension Clutch",
        "block.%s.extension_clutch.tooltip.summary" % MOD: "Touch it to an _Extension_ (any side, a Fan Extension too) and give it redstone: the signal holds the extension's stage down.",
        "block.%s.extension_clutch.tooltip.condition1" % MOD: "Redstone",
        "block.%s.extension_clutch.tooltip.behaviour1" % MOD: "Signal _0_ disengages the extension (no boost, no stress), _1 to 5_ allow stage 1, _6 to 10_ stage 2 and _11 to 15_ stage 3, which is no limit. With several clutches touching it, the lowest counts.",
        "block.%s.extension_clutch.tooltip.condition2" % MOD: "Use",
        "block.%s.extension_clutch.tooltip.behaviour2" % MOD: "Saves stress and lets a circuit choose which machines run boosted.",
        "block.%s.extension_gauge" % MOD: "Extension Gauge",
        "block.%s.extension_gauge.tooltip.summary" % MOD: "Place it _on a machine_ to read the boost an extension gives it. Goggles show the boost and the speed against the cap.",
        "block.%s.extension_gauge.tooltip.condition1" % MOD: "Comparator",
        "block.%s.extension_gauge.tooltip.behaviour1" % MOD: "Reads the extension factor: _5_ for x1.5, _7_ for x2, _8_ for x2.25, _10_ for x3 and _15_ for x4.5. 0 without an extension.",
        "block.%s.extension_gauge.tooltip.condition2" % MOD: "Redstone",
        "block.%s.extension_gauge.tooltip.behaviour2" % MOD: "Emits a signal while the machine's buffs add up to more than its speed cap, so some of the boost is wasted. Never on a heater.",
        "block.%s.extension_gauge.tooltip.condition3" % MOD: "Display Link",
        "block.%s.extension_gauge.tooltip.behaviour3" % MOD: "A Display Link can show the host, the boost and the speed against the cap.",
        "tooltip.createevenmorerecipes.extension.host.compressed": "machines on its five open sides",
        "tooltip.createevenmorerecipes.extension.compressed.hosts": "Hosts: %s / %s",
        "tooltip.createevenmorerecipes.extension.compressed.host": "%s: x%s",
        "tooltip.createevenmorerecipes.extension.clutch": "Clutch: held to stage %s / %s",
        "tooltip.createevenmorerecipes.extension.clutch_off": "Clutch: disengaged",
        "createevenmorerecipes.display_source.extension.hosts": "Hosts: %s / %s",
        "createevenmorerecipes.extension_gauge.idle": "Not on a machine",
        "createevenmorerecipes.extension_gauge.none": "%s has no extension",
        "createevenmorerecipes.extension_gauge.boost": "%s boost: x%s",
        "createevenmorerecipes.extension_gauge.fuel": "%s fuel lasts: x%s longer",
        "createevenmorerecipes.extension_gauge.speed": "Speed: x%s (cap x%s)",
        "createevenmorerecipes.extension_gauge.capped": "At the cap: x%2$s (boost wasted)",
        "createevenmorerecipes.display_source.extension_gauge": "Extension Gauge",
        "createevenmorerecipes.display_source.extension_gauge.mode": "Show",
        "createevenmorerecipes.display_source.extension_gauge.mode.all": "Everything",
        "createevenmorerecipes.display_source.extension_gauge.mode.boost": "Boost only",
        "createevenmorerecipes.display_source.extension_gauge.mode.speed": "Speed only",
        "createevenmorerecipes.display_source.extension_gauge.idle": "Not on a machine",
        "createevenmorerecipes.display_source.extension_gauge.host": "On: %s",
        "createevenmorerecipes.display_source.extension_gauge.boost": "Boost x%s",
        "createevenmorerecipes.display_source.extension_gauge.speed": "Speed x%s / x%s",
        # JEI info pages (compat/jei/ExtensionInfo)
        "createevenmorerecipes.info.extension.general1": "An Extension bolts onto the side of a host machine and, driven by a shaft on its back, makes it work faster. The shaft's RPM sets the stage: below 128, 128 to 255, 256 and up.",
        "createevenmorerecipes.info.extension.general2": "Boost 1.5x / 2x / 3x (Thermal 2.25x / 3x / 4.5x) for 2 / 4 / 6 stress per RPM (Thermal 4 / 8 / 12). It counts inside the machine's speed cap (4x, up to 6x with Heat Sinks and the other cap raisers); with two extensions on one host the larger counts.",
        "createevenmorerecipes.info.extension.general3": "Hosts: Mechanical Press, Mixer, Millstone, Deployer, Saw and Drill, Crushing Wheel, Mechanical Arm, Pump, Mechanical Crafter, heaters (fuel economy instead of speed) and this mod's Workshop machines. Parallel row machines refuse extensions. Goggles show the stage and the boost.",
        "createevenmorerecipes.info.extension.bellows": "A heater's extension is fuel economy, not speed: the fuel lasts 1.25x / 1.5x / 2x as long (Thermal 1.625x / 2x / 2.75x), never past 4x together with Fuel Economy and the Ember Lining. It never changes the heat level, so Ultra heat still comes only from the fuel itself.",
        "createevenmorerecipes.info.extension.crusher": "On a Crushing Wheel it also raises the chance of every bonus output (1.1x / 1.2x / 1.4x, Thermal 1.25x / 1.4x / 1.5x, with the other buffs at most 1.5x). Recipes with a metal output are never boosted.",
        "createevenmorerecipes.info.extension.cutter": "A Saw and Drill Extension takes one Carbon Steel Saw Blade (Industry IV: made in the Edge Grinder): right-click it with the blade and the boost and the stress both rise 1.25x (plain 1.875x / 2.5x / 3.75x for 2.5 / 5 / 7.5 stress per RPM, Thermal 2.8125x / 3.75x / 5.625x for 5 / 10 / 15). Sneak and click with an empty hand to take the blade back; breaking the extension drops it. The boost still counts inside the machine's speed cap.",
        "createevenmorerecipes.info.extension.compressed": "One shaft for up to five hosts on the five sides that are not the shaft input, any mix of kinds except Encased Fans. Each host gets the plain boost; the stress is 1.5 / 3 / 4.5 per RPM for every host reached (Thermal 3 / 6 / 9). Built from a Workshop Machine Extension, four Thermal Mechanisms and two Forged Bronze Sheet Blocks.",
        "createevenmorerecipes.info.extension.clutch": "Touch an Extension Clutch to an extension and power it: signal 0 disengages the extension (no boost, no stress), 1 to 5 allow stage 1, 6 to 10 stage 2 and 11 to 15 stage 3 (no limit). The lowest touching clutch counts. It works on Fan Extensions and Compressed Extensions too.",
        "createevenmorerecipes.info.extension.gauge": "Put an Extension Gauge on a machine. Comparators read the extension factor (x1.5 = 5, x2 = 7, x2.25 = 8, x3 = 10, x4.5 = 15); it emits redstone while the machine's buffs add up to more than its speed cap. A Display Link shows the host, the boost and the speed against the cap.",
        # Advancements (advancement/extensions/)
        "advancements.createevenmorerecipes.extensions.root.title": "Extensions",
        "advancements.createevenmorerecipes.extensions.root.description": "Bolt an extension onto a machine and let a shaft make it work faster",
        "advancements.createevenmorerecipes.extensions.thermal.title": "Forged Boost",
        "advancements.createevenmorerecipes.extensions.thermal.description": "Forge a Thermal extension: 1.5x the boost for twice the stress",
        "advancements.createevenmorerecipes.extensions.hooked_up.title": "Hooked Up",
        "advancements.createevenmorerecipes.extensions.hooked_up.description": "Run an extension on a host so that it is boosted",
        "advancements.createevenmorerecipes.extensions.full_throttle.title": "Full Throttle",
        "advancements.createevenmorerecipes.extensions.full_throttle.description": "Drive an extension at 256 RPM or more, its top stage",
        "advancements.createevenmorerecipes.extensions.compressed.title": "Compressed Boost",
        "advancements.createevenmorerecipes.extensions.compressed.description": "Craft a Compressed Extension",
        "advancements.createevenmorerecipes.extensions.one_drive.title": "One Drive, Five Hosts",
        "advancements.createevenmorerecipes.extensions.one_drive.description": "Boost five machines at once with a single Compressed Extension",
        "advancements.createevenmorerecipes.extensions.clutch.title": "Declutched",
        "advancements.createevenmorerecipes.extensions.clutch.description": "Craft an Extension Clutch to choose by redstone which extensions run",
        "advancements.createevenmorerecipes.extensions.gauge.title": "Reading the Dial",
        "advancements.createevenmorerecipes.extensions.gauge.description": "Craft an Extension Gauge to read the boost a machine gets",
    })


def write_lang():
    lang = {}
    for kind, name, _, host, where, what, *rest in KINDS:
        extra = rest[0] if rest else {}
        for thermal in (False, True):
            k = "block.%s.%s" % (MOD, block_id(kind, thermal))
            lang[k] = ("Thermal " if thermal else "") + name
            if thermal:
                lang[k + ".tooltip.summary"] = extra.get("tsummary", (
                    "A _forged_ %s: it speeds up %s _1.5x harder_ than the plain one, for _twice_ the stress." % (name, what)))
                lang[k + ".tooltip.behaviour1"] = extra.get("tb1", (
                    "Boosts the host _2.25x_ below 128 RPM, _3x_ from 128 and _4.5x_ from 256 RPM, inside the machine's speed cap."))
                lang[k + ".tooltip.behaviour2"] = "Costs _4 / 8 / 12_ stress per RPM, in the same speed tiers."
                if "tb3" in extra:
                    lang[k + ".tooltip.behaviour3"] = extra["tb3"]
            else:
                lang[k + ".tooltip.summary"] = extra.get("summary", (
                    "Bolts onto a _%s_ and speeds up %s using extra kinetic stress. Shaft input on the back." % (host, what)))
                lang[k + ".tooltip.behaviour1"] = extra.get("b1", (
                    "Boosts the host _1.5x_ below 128 RPM, _2x_ from 128 and _3x_ from 256 RPM. It multiplies with Lubrication "
                    "and the other Maintenance buffs, but never past the machine's speed cap."))
                lang[k + ".tooltip.behaviour2"] = "Costs _2 / 4 / 6_ stress per RPM, in the same speed tiers."
                if "b3" in extra:
                    lang[k + ".tooltip.behaviour3"] = extra["b3"]
            lang[k + ".tooltip.condition1"] = where
            lang[k + ".tooltip.condition2"] = "Stress"
            if "label3" in extra:
                lang[k + ".tooltip.condition3"] = extra["label3"]
    write_lang_chat3(lang)
    lang.update({
        "tooltip.createevenmorerecipes.extension.speedup": "%s speed: x%s",
        "tooltip.createevenmorerecipes.extension.cap": "Counts inside the machine's speed cap",
        "tooltip.createevenmorerecipes.extension.not_attached": "Not attached to %s",
        "tooltip.createevenmorerecipes.extension.host.fan": "the side of an Encased Fan",
        "tooltip.createevenmorerecipes.extension.host.press": "a Mechanical Press",
        "tooltip.createevenmorerecipes.extension.host.mixer": "a Mechanical Mixer",
        "tooltip.createevenmorerecipes.extension.host.millstone": "a Millstone",
        "tooltip.createevenmorerecipes.extension.host.deployer": "a Deployer",
        "tooltip.createevenmorerecipes.extension.host.cutter": "a Mechanical Saw or Drill",
        "tooltip.createevenmorerecipes.extension.host.crusher": "a Crushing Wheel",
        "tooltip.createevenmorerecipes.extension.host.arm": "a Mechanical Arm",
        "tooltip.createevenmorerecipes.extension.host.pump": "a Mechanical Pump",
        "tooltip.createevenmorerecipes.extension.host.bellows": "a heater (Blaze Burner, Lava Heater, ...)",
        "tooltip.createevenmorerecipes.extension.host.crafter": "a Mechanical Crafter",
        "tooltip.createevenmorerecipes.extension.host.machine": "a machine of this mod",
        "tooltip.createevenmorerecipes.extension.burn": "%s fuel lasts: x%s longer",
        "tooltip.createevenmorerecipes.extension.heat": "Never changes the heat level",
        "tooltip.createevenmorerecipes.extension.chance": "Bonus output chance: x%s (not on metal recipes)",
        "tooltip.createevenmorerecipes.extension.blade": "Carbon Steel Saw Blade fitted: boost and stress x1.25",
        "createevenmorerecipes.maintenance.goggles.extension.burn": "Bellows: fuel lasts x%s longer",
        "createevenmorerecipes.maintenance.goggles.extension.chance": "Extension: bonus outputs x%s (no metal)",
        "createevenmorerecipes.maintenance.goggles.extension": "Extension: x%s speed",
        "createevenmorerecipes.display_source.extension": "Extension",
        "createevenmorerecipes.display_source.extension.mode": "Show",
        "createevenmorerecipes.display_source.extension.mode.all": "Everything",
        "createevenmorerecipes.display_source.extension.mode.boost": "Boost only",
        "createevenmorerecipes.display_source.extension.mode.status": "Status only",
        "createevenmorerecipes.display_source.extension.boost": "Boost x%s",
        "createevenmorerecipes.display_source.extension.host": "On: %s",
        "createevenmorerecipes.display_source.extension.stage": "Stage %s / %s",
        "createevenmorerecipes.display_source.extension.boosting": "Boosting",
        "createevenmorerecipes.display_source.extension.stopped": "Stopped",
        "createevenmorerecipes.display_source.extension.not_attached": "Not attached",
    })
    subprocess.run([sys.executable, str(ROOT / "tools/lang_add.py"), "--after", "tooltip.createevenmorerecipes.fan_extension",
                    "-f", "-"], input=json.dumps(lang), text=True, check=True, stdout=subprocess.DEVNULL)


if __name__ == "__main__":
    write_assets()
    write_extras()
    write_recipes()
    write_advancements()
    write_tags()
    write_lang()
    print("Extensions: %d blocks written" % (len(ASSET_KINDS) * 2 + 2))
