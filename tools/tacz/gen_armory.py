#!/usr/bin/env python3
"""Armory update generator (TaCZ): machines, tools, parts, recipes, weapons, advancements, lang.

Usage (repo root): python3 tools/tacz/gen_armory.py     (run after gen_tacz_arsenal.py; it must leave git status clean)

Sections (each a function called from main):
  machines()   12 machine blockstates/models/textures/loot/item models/crafting recipes, mineable tag, lang
  tools()      the six Rifling Dies / End Mills: textures, models, tags, lang, crafting recipes
See guide/systems/tacz.md ("Armory") and guide/generated-files.md.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "workshop"))
from gen_tacz_arsenal import (ASSETS, DATA, PALETTES, RES, TACZ_PACK, draw_grenade_icon, draw_knife_icon,  # noqa: E402
                              load_tacz_json, strip_json_comments, tint_image, write_json)
import armory_data as AD  # noqa: E402
from workshop_common import MOD, TEXTURES, box, recolour, save_texture, write_model  # noqa: E402

ROOT_JAVA = HERE.parent.parent / "src/main/java/com/more_recipes/even_more_recipes/tacz/armory"
LANG_PATH = ASSETS / "lang" / "en_us.json"
SIDES = ("north", "east", "south", "west")

STEEL = [(0.0, (30, 34, 42)), (0.5, (98, 106, 120)), (1.0, (192, 201, 213))]
DARK_COPPER = [(0.0, (30, 15, 10)), (0.5, (86, 46, 28)), (1.0, (140, 88, 60))]


def ramp_of(rgb):
    r, g, b = rgb
    return [(0.0, (r // 5, g // 5, b // 5)), (0.5, (r // 2, g // 2, b // 2)), (1.0, (min(255, r + 40), min(255, g + 40), min(255, b + 40)))]


# id -> (name, accent rgb, centre ingredient of the base recipe, summary, condition, behaviour, extra)
MACHINES = {
    "rifling_bench": ("Rifling Bench", (200, 205, 215), {"tag": "createevenmorerecipes:gated/rods/tool_steel"},
                      "Cuts the spiral grooves into _barrel blanks_ with a Rifling Die: barrels, shrouds and gas tubes.",
                      "When powered from below, with a Rifling Die fitted",
                      "Each run wears the _die_ by one use. Set the _filter_ to pick the part. Takes Cutting Fluid."),
    "receiver_mill": ("Receiver Mill", (150, 160, 175), {"tag": "createevenmorerecipes:gated/plates/tool_steel"},
                      "Mills _receivers_, bolt groups and trigger groups out of plate with an End Mill.",
                      "When powered from below, with an End Mill fitted",
                      "Each run wears the _end mill_ by one use. Set the _filter_ to pick the part. Takes Cutting Fluid."),
    "furniture_press": ("Furniture Press", (160, 110, 60), {"item": "createevenmorerecipes:varnish_bucket"},
                        "Presses _stocks_, grips and handguards from wood, rubber and PVC.",
                        "When powered from below",
                        "_Varnish_ or _Latex_ piped in finishes the parts that call for it. Set the _filter_ to pick the part."),
    "optics_bench": ("Optics Bench", (110, 190, 235), {"tag": "createevenmorerecipes:gated/rods/titanium"},
                     "Grinds _lenses_ from Molten Glass and assembles scope tubes and reticle modules.",
                     "When powered from below",
                     "_Molten Glass_ piped in is cast into lens blanks. Set the _filter_ to pick the part."),
    "ordnance_filling_station": ("Ordnance Filling Station", (230, 140, 50), {"tag": "createevenmorerecipes:gated/plates/pewter"},
                                 "Fills _grenade shells_ and casings with a fluid to make a live grenade.",
                                 "When powered from below",
                                 "The fluid decides the grenade: _Chlorine_ tear gas, _Gasoline_ napalm, and more. 4 buckets of tank."),
    "forge_fold_anvil": ("Forge-Fold Anvil", (255, 120, 40), {"tag": "createevenmorerecipes:gated/plates/hardened_steel"},
                         "Folds and forges _blades_, guards and hafts from layered steel.",
                         "When powered from the top, with a Heated block below",
                         "Without heat nothing runs and nothing is used. Set the _filter_ to pick the part."),
}


def load_lang():
    return json.loads(LANG_PATH.read_text())


def save_lang(lang):
    LANG_PATH.write_text(json.dumps(lang, indent=2) + "\n")


def merge_tag(path: Path, values, replace=False):
    """Union-merges values into a tag file (keeps what other generators and hand edits put there)."""
    existed = path.exists()
    cur = json.loads(path.read_text()) if existed else {"replace": replace, "values": []}
    for v in values:
        if v not in cur["values"]:
            cur["values"].append(v)
    write_json(path, cur)


def machine_models(kind_id: str, accent, heat: bool):
    """Static frame (no spinning part): footing ring, posts, table, back panel, a kind-specific feature on the table."""
    def tex(compressed):
        base = f"{MOD}:block/{kind_id}"
        return {"casing": f"{base}/casing" if not compressed else f"{MOD}:block/compressed_{kind_id}/casing",
                "panel": f"{base}/panel" if not compressed else f"{MOD}:block/compressed_{kind_id}/panel",
                "axis": "create:block/axis", "axis_top": "create:block/axis_top"}
    for compressed in (False, True):
        name = f"compressed_{kind_id}" if compressed else kind_id
        e = []
        e += [box([0, 0, 0], [16, 3, 6], "#casing", faces=("north", "east", "west", "up", "down"), name="footing_n"),
              box([0, 0, 10], [16, 3, 16], "#casing", faces=("east", "south", "west", "up", "down"), name="footing_s"),
              box([0, 0, 6], [6, 3, 10], "#casing", faces=("north", "south", "west", "up", "down"), name="footing_w"),
              box([10, 0, 6], [16, 3, 10], "#casing", faces=("north", "south", "east", "up", "down"), name="footing_e")]
        for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
            e.append(box([x, 3, z], [x + 3, 13, z + 3], "#casing", name=f"post{i}"))
        e += [box([3, 3, 3], [13, 5, 13], "#casing", faces=SIDES + ("up",), name="table"),
              box([3, 3, 0], [13, 13, 2], "#panel", name="back_wall"),
              box([0, 13, 0], [16, 16, 3], "#casing", name="ring_n"), box([0, 13, 13], [16, 16, 16], "#casing", name="ring_s"),
              box([0, 13, 3], [3, 16, 13], "#casing", name="ring_w"), box([13, 13, 3], [16, 16, 13], "#casing", name="ring_e")]
        # Kind feature, all on the table (y 5..12): a long rod, a spindle, a press plate, a lens, a shell, an anvil.
        feat = {"rifling_bench": [box([2, 5, 7], [14, 8, 9], "#panel", name="barrel_blank")],
                "receiver_mill": [box([7, 5, 7], [9, 13, 9], "#panel", name="spindle"), box([5, 9, 5], [11, 10, 11], "#panel", name="cutter")],
                "furniture_press": [box([4, 5, 4], [12, 7, 12], "#panel", name="bed"), box([4, 10, 4], [12, 12, 12], "#panel", name="ram")],
                "optics_bench": [box([5, 5, 5], [11, 6, 11], "#panel", name="lap"), box([6, 6, 6], [10, 9, 10], "#panel", name="lens")],
                "ordnance_filling_station": [box([5, 5, 5], [11, 11, 11], "#panel", name="shell"), box([7, 11, 7], [9, 13, 9], "#panel", name="nozzle")],
                "forge_fold_anvil": [box([4, 5, 5], [12, 8, 11], "#panel", name="anvil_body"), box([2, 8, 6], [14, 10, 10], "#panel", name="anvil_face")]}[kind_id]
        e += feat
        if compressed:
            for i, (x, z) in enumerate([(0.5, 0.5), (14.5, 0.5), (0.5, 14.5), (14.5, 14.5)]):
                e.append(box([x, 13, z], [x + 1, 16.5, z + 1], "#panel", name=f"stud{i}"))
        shaft_y = ([13, 16] if heat else [0, 3])
        e.append(box([6, shaft_y[0], 6], [10, shaft_y[1], 10],
                     {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"},
                     uv={"north": [6, 0, 10, 16], "east": [6, 0, 10, 16], "south": [6, 0, 10, 16], "west": [6, 0, 10, 16],
                         "up": [6, 6, 10, 10], "down": [6, 6, 10, 10]}, name="shaft"))
        t = tex(compressed)
        model = {"parent": "minecraft:block/block", "textures": t | {"particle": t["casing"]}, "elements": e}
        write_model(f"block/{name}/block", model)
        write_json(ASSETS / "blockstates" / f"{name}.json", {"variants": {"": {"model": f"{MOD}:block/{name}/block"}}})
        write_json(ASSETS / "models" / "item" / f"{name}.json", {"parent": f"{MOD}:block/{name}/block"})


def machine_textures(kind_id: str, accent):
    from PIL import Image
    sheet = Image.open(TEXTURES / "block/steel_sheet_block.png").convert("RGBA")
    for compressed, ramp in ((False, STEEL), (True, DARK_COPPER)):
        name = f"compressed_{kind_id}" if compressed else kind_id
        save_texture(f"block/{name}/casing", recolour(sheet, ramp))
        panel = recolour(sheet, ramp_of(accent))
        px = panel.load()
        for y in range(2, 6):
            for x in range(3, 13):
                px[x, y] = (8, 14, 18, 255) if (x + y) % 6 else accent + (255,)
        save_texture(f"block/{name}/panel", panel)


def machines(lang):
    kinds = list(MACHINES)
    for kind_id in kinds:
        name, accent, centre, summary, cond, behaviour = MACHINES[kind_id]
        heat = kind_id == "forge_fold_anvil"
        machine_textures(kind_id, accent)
        machine_models(kind_id, accent, heat)
        for compressed in (False, True):
            mid = f"compressed_{kind_id}" if compressed else kind_id
            write_json(DATA / "loot_table" / "blocks" / f"{mid}.json", {
                "type": "minecraft:block",
                "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                           "entries": [{"type": "minecraft:item", "name": f"{MOD}:{mid}"}],
                           "conditions": [{"condition": "minecraft:survives_explosion"}]}],
                "random_sequence": f"{MOD}:blocks/{mid}"})
            if compressed:
                write_json(DATA / "recipe" / "crafting" / "armory" / f"{mid}.json", {
                    "type": "minecraft:crafting_shaped", "category": "misc",
                    "pattern": ["GMG", "SXS", "RSR"],
                    "key": {"S": {"item": f"{MOD}:bronze_sheet_block"}, "X": {"item": f"{MOD}:{kind_id}"},
                            "M": {"item": f"{MOD}:thermal_mechanism"}, "G": {"tag": f"{MOD}:gated/gears/bronze"},
                            "R": {"item": f"{MOD}:bronze_rivets"}},
                    "result": {"count": 1, "id": f"{MOD}:{mid}"}})
            else:
                write_json(DATA / "recipe" / "crafting" / "armory" / f"{mid}.json", {
                    "type": "minecraft:crafting_shaped", "category": "misc",
                    "pattern": ["BRB", "GMG", "BCB"],
                    "key": {"B": {"item": f"{MOD}:steel_sheet_block"}, "R": centre,
                            "G": {"tag": f"{MOD}:gated/gears/steel"}, "M": {"item": f"{MOD}:kinetic_mechanism"},
                            "C": {"item": f"{MOD}:steel_casing"}},
                    "result": {"count": 1, "id": f"{MOD}:{mid}"}})
            lang[f"block.{MOD}.{mid}"] = ("Compressed " if compressed else "") + name
            lang[f"block.{MOD}.{mid}.tooltip.summary"] = (
                (f"A _{name}_ that works _twice as fast_, up to _16 runs_ per cycle, with 8x the stress and a bigger tank. " if compressed else summary + " ")
                .strip())
            lang[f"block.{MOD}.{mid}.tooltip.condition1"] = cond
            lang[f"block.{MOD}.{mid}.tooltip.behaviour1"] = behaviour if not compressed else f"Takes _8x_ the stress of a {name}."
    merge_tag(RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "pickaxe.json",
              [f"{MOD}:{p}{k}" for k in kinds for p in ("", "compressed_")])
    lang[f"{MOD}.armory.needs_heat"] = "Needs a Heated block below"
    lang[f"{MOD}.armory.no_tool"] = "No tool fitted"
    lang[f"{MOD}.armory.tool"] = "Tool: %s (%s/%s uses left)"
    lang[f"{MOD}.armory.any"] = "Makes: the first recipe that fits"
    lang[f"{MOD}.armory.making"] = "Makes: %s"
    lang[f"{MOD}.armory.tool_hint"] = "Fits the tool slot of an Armory machine; wears 1 use per run."
    for k in ("rifling_bench", "receiver_mill", "furniture_press", "optics_bench", "ordnance_filling", "forge_folding"):
        pass


def furniture(lang):
    """Weapon Rack (wall plate, four pegs) and Armory Workbench (repair bench): models, blockstates, loot, recipes, lang."""
    wood, steel = "#wood", "#steel"
    rack = [box([0, 0, 13], [16, 16, 16], wood, name="plate"),
            box([0, 7, 12], [16, 9, 13], steel, name="rail_mid"),
            box([0, 0, 12], [16, 2, 13], steel, name="rail_low"),
            box([0, 14, 12], [16, 16, 13], steel, name="rail_high")]
    for x in (3, 11):
        for y in (4, 11):
            rack.append(box([x - 1, y - 1, 11], [x + 1, y + 1, 13], steel, name="peg"))
    write_model("block/weapon_rack", {"parent": "minecraft:block/block",
                                      "textures": {"wood": "minecraft:block/dark_oak_planks", "steel": f"{MOD}:block/steel_sheet_block",
                                                   "particle": "minecraft:block/dark_oak_planks"},
                                      "elements": rack})
    write_json(ASSETS / "blockstates" / "weapon_rack.json", {"variants": {
        f"facing={d}": {"model": f"{MOD}:block/weapon_rack", "y": y}
        for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    bench = [box([0, 0, 0], [3, 10, 3], steel, name="leg"), box([13, 0, 0], [16, 10, 3], steel, name="leg"),
             box([0, 0, 13], [3, 10, 16], steel, name="leg"), box([13, 0, 13], [16, 10, 16], steel, name="leg"),
             box([1, 3, 1], [15, 5, 15], steel, name="shelf"),
             box([0, 10, 0], [16, 14, 16], wood, name="top"),
             box([2, 14, 2], [6, 15, 14], steel, name="vise_jaw"),
             box([9, 14, 9], [14, 16, 14], steel, name="anvil_block")]
    write_model("block/armory_workbench", {"parent": "minecraft:block/block",
                                           "textures": {"wood": "minecraft:block/dark_oak_planks", "steel": f"{MOD}:block/steel_sheet_block",
                                                        "particle": f"{MOD}:block/steel_sheet_block"},
                                           "elements": bench})
    write_json(ASSETS / "blockstates" / "armory_workbench.json", {"variants": {"": {"model": f"{MOD}:block/armory_workbench"}}})
    for bid in ("weapon_rack", "armory_workbench"):
        write_json(ASSETS / "models" / "item" / f"{bid}.json", {"parent": f"{MOD}:block/{bid}"})
        write_json(DATA / "loot_table" / "blocks" / f"{bid}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{bid}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": f"{MOD}:blocks/{bid}"})
    write_json(DATA / "recipe" / "crafting" / "armory" / "weapon_rack.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SPS", "BBB", "SPS"],
        "key": {"S": {"tag": "minecraft:planks"}, "P": {"item": f"{MOD}:pistol_grip"},
                "B": {"tag": f"{MOD}:gated/bolts/steel"}},
        "result": {"count": 1, "id": f"{MOD}:weapon_rack"}})
    write_json(DATA / "recipe" / "crafting" / "armory" / "armory_workbench.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["PPP", "SHS", "SBS"],
        "key": {"P": {"tag": "minecraft:planks"}, "S": {"item": f"{MOD}:steel_sheet_block"},
                "H": {"item": f"{MOD}:rail_segment"}, "B": {"item": f"{MOD}:steel_casing"}},
        "result": {"count": 1, "id": f"{MOD}:armory_workbench"}})
    merge_tag(RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "axe.json", [f"{MOD}:weapon_rack"])
    merge_tag(RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "pickaxe.json", [f"{MOD}:armory_workbench"])
    lang[f"block.{MOD}.weapon_rack"] = "Weapon Rack"
    lang[f"block.{MOD}.weapon_rack.tooltip.summary"] = "A wall rack for _four_ guns, melee weapons or grenades, shown on the wall."
    lang[f"block.{MOD}.weapon_rack.tooltip.condition1"] = "When clicked with a weapon"
    lang[f"block.{MOD}.weapon_rack.tooltip.behaviour1"] = "Hangs it on the rack. An _empty hand_ takes the last one back."
    lang[f"block.{MOD}.armory_workbench"] = "Armory Workbench"
    lang[f"block.{MOD}.armory_workbench.tooltip.summary"] = "A repair bench for Armory weapons, Rifling Dies and End Mills."
    lang[f"block.{MOD}.armory_workbench.tooltip.condition1"] = "When clicked with a worn item, holding its repair material in the _off hand_"
    lang[f"block.{MOD}.armory_workbench.tooltip.behaviour1"] = "Uses one material to restore _25%%_ of the item's durability."


TOOLS = [  # id, name, metal, gated tag, palette ramp, kind tag
    ("steel_rifling_die", "Steel Rifling Die", "steel", "rifling_dies", STEEL, 512),
    ("tool_steel_rifling_die", "Tool-Steel Rifling Die", "tool_steel", "rifling_dies", [(0.0, (20, 26, 40)), (0.5, (80, 94, 120)), (1.0, (160, 178, 205))], 1536),
    ("carbide_rifling_die", "Carbide Rifling Die", "titanium_carbide", "rifling_dies", [(0.0, (40, 44, 60)), (0.5, (130, 140, 170)), (1.0, (225, 232, 250))], 4096),
    ("steel_end_mill", "Steel End Mill", "steel", "mill_cutters", STEEL, 512),
    ("tool_steel_end_mill", "Tool-Steel End Mill", "tool_steel", "mill_cutters", [(0.0, (20, 26, 40)), (0.5, (80, 94, 120)), (1.0, (160, 178, 205))], 1536),
    ("carbide_end_mill", "Carbide End Mill", "titanium_carbide", "mill_cutters", [(0.0, (40, 44, 60)), (0.5, (130, 140, 170)), (1.0, (225, 232, 250))], 4096),
    # Deep Freeze chat 4: made at the Cryogenic Treater from a Carbide tool (tools/deepfreeze/gen_arsenal.py), never crafted
    ("cryo_treated_rifling_die", "Cryo-Treated Rifling Die", "cryosteel", "rifling_dies", [(0.0, (30, 58, 82)), (0.5, (78, 132, 168)), (1.0, (232, 248, 255))], 8192),
    ("cryo_treated_end_mill", "Cryo-Treated End Mill", "cryosteel", "mill_cutters", [(0.0, (30, 58, 82)), (0.5, (78, 132, 168)), (1.0, (232, 248, 255))], 8192),
]
NOT_CRAFTED = {"cryo_treated_rifling_die", "cryo_treated_end_mill"}


def tool_icon(kind_tag: str, ramp):
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    lo, mid, hi = (ramp[0][1] + (255,)), (ramp[1][1] + (255,)), (ramp[2][1] + (255,))
    if kind_tag == "rifling_dies":   # a die block with a spiral-grooved bore
        for y in range(3, 13):
            for x in range(3, 13):
                px[x, y] = mid
        for i in range(3, 13):
            px[i, 3] = hi
            px[3, i] = hi
            px[i, 12] = lo
            px[12, i] = lo
        for y in range(5, 11):
            for x in range(5, 11):
                px[x, y] = (10, 10, 14, 255)
        for i in range(6):
            px[5 + i, 5 + (i % 6)] = hi
    else:                              # an end mill: a shank and a fluted head
        for y in range(1, 7):
            for x in (7, 8):
                px[x, y] = mid
        for y in range(7, 15):
            for x in range(6, 10):
                px[x, y] = hi if (x + y) % 3 == 0 else (mid if (x + y) % 3 == 1 else lo)
    return img


def tools(lang):
    for tid, name, metal, ktag, ramp, uses in TOOLS:
        img = tool_icon(ktag, ramp)
        (ASSETS / "textures" / "item").mkdir(parents=True, exist_ok=True)
        img.save(ASSETS / "textures" / "item" / f"{tid}.png")
        write_json(ASSETS / "models" / "item" / f"{tid}.json", {
            "parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{tid}"}})
        lang[f"item.{MOD}.{tid}"] = name
        lang[f"item.{MOD}.{tid}.tooltip.summary"] = f"Fits an Armory machine's tool slot. Lasts _{uses} runs_ and can be repaired with {metal.replace('_', ' ')} bolts at a Trip Anvil."
    for ktag in ("rifling_dies", "mill_cutters"):
        write_json(DATA / "tags" / "item" / f"{ktag}.json", {"replace": False,
                   "values": [f"{MOD}:{t[0]}" for t in TOOLS if t[3] == ktag]})
    merge_tag(RES / "data" / "minecraft" / "tags" / "item" / "enchantable" / "durability.json", [f"#{MOD}:rifling_dies", f"#{MOD}:mill_cutters"])
    # Crafting: a body of the metal with a bolt of it
    for tid, name, metal, ktag, ramp, uses in TOOLS:
        if tid in NOT_CRAFTED:
            continue
        pattern = (["PBP", "PRP", " P "] if ktag == "rifling_dies" else [" P ", "PRP", " R "])
        write_json(DATA / "recipe" / "crafting" / "armory" / f"{tid}.json", {
            "type": "minecraft:crafting_shaped", "category": "equipment", "pattern": pattern,
            "key": {"P": {"tag": f"{MOD}:gated/plates/{metal}"}, "R": {"tag": f"{MOD}:gated/rods/{metal}"}}
                   | ({"B": {"tag": f"{MOD}:gated/bolts/{metal}"}} if ktag == "rifling_dies" else {}),
            "result": {"count": 1, "id": f"{MOD}:{tid}"}})



# ---- Parts ------------------------------------------------------------------------------------------------------------

PAL = dict(PALETTES) | {
    "copper": ((196, 112, 74), (132, 66, 40), (240, 160, 120)),
    "plastic": ((214, 214, 206), (150, 150, 144), (246, 246, 240)),
    "rubber": ((52, 52, 56), (28, 28, 32), (90, 90, 98)),
    "glass": ((170, 214, 236), (96, 150, 184), (230, 248, 255)),
    "quartz": ((236, 232, 224), (176, 170, 160), (255, 252, 246)),
    "diamond": ((96, 224, 224), (44, 156, 164), (200, 255, 255)),
    "leather": ((148, 86, 48), (96, 52, 26), (190, 124, 78)),
    "titanium": ((178, 184, 196), (118, 124, 138), (230, 236, 246)),
}


def draw_shape(shape: str, mat: str, accent: str):
    from PIL import Image, ImageDraw
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    m, dk, hi = PAL[mat]
    am, ad, ah = PAL[accent]
    if shape == "barrel":
        d.rectangle([1, 6, 14, 9], fill=m, outline=dk); d.line([2, 7, 13, 7], fill=hi); d.rectangle([13, 7, 14, 8], fill=dk)
        d.line([4, 6, 4, 9], fill=am); d.line([8, 6, 8, 9], fill=am)
    elif shape == "barrel_long":
        d.rectangle([0, 7, 15, 9], fill=m, outline=dk); d.line([1, 8, 14, 8], fill=hi)
        for x in (3, 6, 9, 12):
            d.line([x, 6, x, 6], fill=am); d.line([x, 10, x, 10], fill=am)
    elif shape == "tube":
        d.rectangle([2, 4, 13, 11], fill=m, outline=dk); d.line([3, 5, 12, 5], fill=hi); d.rectangle([2, 6, 4, 9], fill=am, outline=ad)
        d.rectangle([11, 6, 13, 9], fill=am, outline=ad)
    elif shape == "frame":
        d.rectangle([2, 4, 13, 9], fill=m, outline=dk); d.line([3, 5, 12, 5], fill=hi); d.rectangle([4, 6, 8, 7], fill=dk)
        d.rectangle([9, 9, 12, 13], fill=m, outline=dk); d.rectangle([5, 9, 7, 11], outline=am)
    elif shape == "group":
        d.rectangle([3, 5, 12, 10], fill=m, outline=dk); d.ellipse([5, 6, 9, 10], fill=am, outline=ad)
        d.line([10, 6, 12, 6], fill=hi); d.line([6, 11, 6, 13], fill=dk)
    elif shape == "shell":
        d.ellipse([3, 3, 12, 12], fill=m, outline=dk); d.line([5, 6, 9, 5], fill=hi); d.rectangle([6, 1, 9, 3], fill=am, outline=ad)
    elif shape == "fuze":
        d.rectangle([5, 5, 10, 13], fill=m, outline=dk); d.rectangle([6, 2, 9, 5], fill=am, outline=ad); d.line([6, 8, 9, 8], fill=hi)
        d.point((7, 10), fill=ah)
    elif shape == "stock":
        d.polygon([(1, 4), (14, 5), (14, 11), (1, 13)], fill=m, outline=dk); d.line([2, 6, 13, 6], fill=hi); d.rectangle([12, 6, 14, 10], fill=am)
    elif shape == "grip":
        d.polygon([(5, 2), (11, 2), (10, 14), (4, 14)], fill=m, outline=dk)
        for y in (5, 8, 11):
            d.line([5, y, 10, y], fill=hi)
    elif shape == "rail":
        d.rectangle([1, 6, 14, 9], fill=m, outline=dk)
        for x in range(2, 14, 3):
            d.rectangle([x, 4, x + 1, 6], fill=am, outline=ad)
    elif shape == "lens":
        d.ellipse([3, 3, 12, 12], fill=m, outline=dk); d.ellipse([5, 5, 9, 9], fill=hi); d.point((6, 6), fill=(255, 255, 255, 255))
        d.arc([2, 2, 13, 13], 0, 360, fill=am)
    elif shape == "blade":
        d.polygon([(2, 13), (3, 11), (12, 2), (14, 3), (5, 13)], fill=m, outline=dk); d.line([4, 11, 12, 3], fill=hi)
        d.rectangle([2, 12, 4, 14], fill=am, outline=ad)
    elif shape == "head":
        d.rectangle([2, 3, 13, 8], fill=m, outline=dk); d.line([3, 4, 12, 4], fill=hi); d.rectangle([6, 8, 9, 12], fill=am, outline=ad)
    elif shape == "guard":
        d.rectangle([2, 6, 13, 9], fill=m, outline=dk); d.rectangle([6, 4, 9, 11], fill=am, outline=ad); d.line([3, 7, 12, 7], fill=hi)
    elif shape == "haft":
        d.polygon([(2, 14), (3, 12), (13, 2), (14, 4), (4, 14)], fill=m, outline=dk)
        for t in range(3):
            d.line([4 + t * 3, 11 - t * 3, 6 + t * 3, 13 - t * 3], fill=am)
    elif shape == "chain":
        for i, (x, y) in enumerate([(2, 9), (6, 6), (10, 3), (5, 11), (9, 8)]):
            d.rectangle([x, y, x + 3, y + 2], outline=m if i % 2 else dk)
    return img


def parts(lang):
    ids = {p[0] for p in AD.PARTS}
    java = (ROOT_JAVA / "Armory.java").read_text()
    declared = set(re.findall(r'"([a-z_]+)"', java.split("PART_IDS")[1].split(");")[0]))
    if declared != ids:
        raise SystemExit("Armory.PART_IDS differs from armory_data.PARTS: %s" % sorted(declared ^ ids))
    recipes_by_machine: dict[str, list] = {}
    for pid, name, machine, shape, mat, accent, desc, ingr, fluid, count, ticks, rare in AD.PARTS:
        draw_shape(shape, mat, accent).save(ASSETS / "textures" / "item" / f"{pid}.png")
        write_json(ASSETS / "models" / "item" / f"{pid}.json", {
            "parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{pid}"}})
        lang[f"item.{MOD}.{pid}"] = name
        lang[f"item.{MOD}.{pid}.tooltip.summary"] = desc + f" Made at the _{MACHINES[machine][0]}_."
        ingredients = []
        for spec, n in ingr:
            ingredients += [spec] * n
        if fluid:
            ingredients.append({"type": "neoforge:single", "fluid": f"{MOD}:{fluid[0]}", "amount": fluid[1]})
        write_json(DATA / "recipe" / AD.RECIPE[machine] / f"{pid}.json", {
            "type": f"{MOD}:{AD.RECIPE[machine]}", "processing_time": ticks, "ingredients": ingredients,
            "results": [{"id": f"{MOD}:{pid}", "count": count}]})
    write_json(DATA / "tags" / "item" / "armory_parts.json", {"replace": False, "values": [f"{MOD}:{p[0]}" for p in AD.PARTS]})
    write_json(DATA / "tags" / "item" / "masterwork_parts.json", {"replace": False, "values": [f"{MOD}:{p[0]}" for p in AD.PARTS if p[11]]})


def weapons(lang):
    """Guns (+ masterworks), attachment kits, special ammo, grenades and melee, all built from machine parts."""
    if not TACZ_PACK.exists():
        print(f"Skipping Armory weapons: {TACZ_PACK} not found.")
        return
    part_ids = {p[0] for p in AD.PARTS}
    java = (ROOT_JAVA / "Armory.java").read_text()
    for name, rows in (("GUN_IDS", AD.GUNS), ("ATTACHMENT_IDS", AD.ATTACH)):
        declared = re.findall(r'"([a-z_0-9]+)"', java.split(name + " = List.of(")[1].split(");")[0])
        if declared != [r[0] for r in rows]:
            raise SystemExit("Armory.%s differs from armory_data" % name)

    def mats(parts):
        for spec, n in parts:
            if spec.get("item", "").split(":")[-1] in part_ids or "tag" in spec or spec["item"].startswith(("tacz:", "minecraft:")) \
                    or spec["item"].split(":")[-1] in ("rifle_cartridge_pack", "smokeless_powder"):
                continue
            raise SystemExit("unknown part %s" % spec)
        return [{"item": spec, "count": n} for spec, n in parts]

    # Guns
    for sort, (gid, name, desc, gtype, base, pal_name, dmg, rpm, rounds, ignite, pierce, parts) in enumerate(AD.GUNS, start=100):
        pal = PALETTES[pal_name][0]
        write_json(DATA / "index" / "guns" / f"{gid}.json", {
            "name": f"{MOD}.gun.{gid}.name", "display": f"{MOD}:{gid}_display", "data": f"{MOD}:{gid}_data",
            "tooltip": f"{MOD}.gun.{gid}.desc", "type": gtype, "item_type": "modern_kinetic", "sort": sort})
        lang[f"{MOD}.gun.{gid}.name"] = name
        lang[f"{MOD}.gun.{gid}.desc"] = desc
        gdata = load_tacz_json(f"data/tacz/data/guns/{base}_data.json")
        gdata["rpm"] = rpm
        gdata["ammo_amount"] = rounds
        if "bullet" in gdata:
            gdata["bullet"]["damage"] = dmg
            gdata["bullet"]["ignite"] = ignite
            gdata["bullet"]["pierce"] = pierce
        write_json(DATA / "data" / "guns" / f"{gid}_data.json", gdata)
        gdisp = load_tacz_json(f"assets/tacz/display/guns/{base}_display.json")
        for kind, strength in (("uv", 0.55), ("hud", 0.45), ("slot", 0.45)):
            src = TACZ_PACK / "assets" / "tacz" / "textures" / "gun" / kind / f"{base}.png"
            if src.exists():
                tint_image(src, ASSETS / "textures" / "gun" / kind / f"{gid}.png", pal, strength)
                gdisp["texture" if kind == "uv" else kind] = f"{MOD}:gun/{kind}/{gid}"
        write_json(ASSETS / "display" / "guns" / f"{gid}_display.json", gdisp)
        write_json(DATA / "recipe" / "gunsmith" / f"{gid}.json", {
            "type": "tacz:gun_smith_table_crafting", "materials": mats(parts),
            "result": {"type": "gun", "group": gtype, "id": f"{MOD}:{gid}"}})

    # Attachment kits
    tag_add: dict[str, list[str]] = {}
    for sort, (aid, name, desc, atype, base, pal_name, tags, parts) in enumerate(AD.ATTACH, start=100):
        pal = PALETTES[pal_name][0]
        write_json(DATA / "index" / "attachments" / f"{aid}.json", {
            "name": f"{MOD}.attachment.{aid}.name", "display": f"{MOD}:{aid}_display", "data": f"{MOD}:{aid}_data",
            "tooltip": f"{MOD}.attachment.{aid}.desc", "type": atype, "sort": sort})
        lang[f"{MOD}.attachment.{aid}.name"] = name
        lang[f"{MOD}.attachment.{aid}.desc"] = desc
        write_json(DATA / "data" / "attachments" / f"{aid}_data.json", load_tacz_json(f"data/tacz/data/attachments/{base}_data.json"))
        adisp = load_tacz_json(f"assets/tacz/display/attachments/{base}_display.json")
        for key, folder, strength in (("texture", "uv", 0.55), ("slot", "slot", 0.45)):
            rel = adisp.get(key, "")
            if rel.startswith("tacz:"):
                src = TACZ_PACK / "assets" / "tacz" / "textures" / (rel.split(":", 1)[1] + ".png")
                if src.exists():
                    tint_image(src, ASSETS / "textures" / "attachment" / folder / f"{aid}.png", pal, strength)
                    adisp[key] = f"{MOD}:attachment/{folder}/{aid}"
        write_json(ASSETS / "display" / "attachments" / f"{aid}_display.json", adisp)
        write_json(DATA / "recipe" / "gunsmith" / f"{aid}.json", {
            "type": "tacz:gun_smith_table_crafting", "materials": mats(parts),
            "result": {"type": "attachment", "group": atype, "id": f"{MOD}:{aid}"}})
        for t in tags:
            tag_add.setdefault(t, []).append(f"{MOD}:{aid}")
    for tname, ids in tag_add.items():
        out = RES / "data" / "tacz" / "tacz_tags" / "attachments" / f"{tname}.json"
        cur = json.loads(out.read_text()) if out.exists() else json.loads(strip_json_comments(
            (TACZ_PACK / "data" / "tacz" / "tacz_tags" / "attachments" / f"{tname}.json").read_text()))
        write_json(out, list(dict.fromkeys(list(cur) + ids)))

    # Special ammo
    for aid, group, ammo, count, materials in AD.AMMO:
        write_json(DATA / "recipe" / "gunsmith" / f"{aid}.json", {
            "type": "tacz:gun_smith_table_crafting", "materials": mats(materials),
            "result": {"type": "ammo", "group": group, "id": ammo, "count": count}})

    # Grenades: Ordnance Filling Station
    for gid, name, desc, body, band, fuze, fluid, extra, ticks in AD.GRENADES:
        draw_grenade_icon(ASSETS / "textures" / "item" / f"{gid}.png", body, band)
        write_json(ASSETS / "models" / "item" / f"{gid}.json", {
            "parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{gid}"}})
        lang[f"item.{MOD}.{gid}"] = name
        lang[f"tooltip.{MOD}.{gid}"] = desc
        lang[f"item.{MOD}.{gid}.tooltip.summary"] = desc + " Filled at the _Ordnance Filling Station_."
        ingredients = [AD.I("grenade_shell"), AD.I(fuze)]
        for pid, n in extra:
            ingredients += [AD.I(pid)] * n
        ingredients.append({"type": "neoforge:single", "fluid": f"{MOD}:{fluid[0]}", "amount": fluid[1]})
        write_json(DATA / "recipe" / "ordnance_filling" / f"{gid}.json", {
            "type": f"{MOD}:ordnance_filling", "processing_time": ticks, "ingredients": ingredients,
            "results": [{"id": f"{MOD}:{gid}", "count": 2}]})

    # Melee: crafted from forge-folded parts
    for mid, name, blade, hilt, accent, desc, pattern, key in AD.MELEE:
        draw_knife_icon(ASSETS / "textures" / "item" / f"{mid}.png", blade, hilt, accent)
        write_json(ASSETS / "models" / "item" / f"{mid}.json", {
            "parent": "minecraft:item/handheld", "textures": {"layer0": f"{MOD}:item/{mid}"}})
        lang[f"item.{MOD}.{mid}"] = name
        lang[f"tooltip.{MOD}.{mid}"] = desc
        lang[f"item.{MOD}.{mid}.tooltip.summary"] = desc
        write_json(DATA / "recipe" / "crafting" / "armory" / f"{mid}.json", {
            "type": "minecraft:crafting_shaped", "pattern": pattern,
            "key": {k: {"item": f"{MOD}:{v}"} for k, v in key.items()},
            "result": {"id": f"{MOD}:{mid}", "count": 1}})

    # Sword tag union
    sw = RES / "data" / "minecraft" / "tags" / "item" / "swords.json"
    merge_tag(sw, [f"{MOD}:{m[0]}" for m in AD.MELEE])
    print("Generated Armory weapons.")


def jei_lang(lang):
    titles = {"rifling": "Rifling", "receiver_milling": "Receiver Milling", "furniture_pressing": "Furniture Pressing",
              "optics_grinding": "Optics Grinding", "ordnance_filling": "Ordnance Filling", "forge_folding": "Forge Folding"}
    for rn, t in titles.items():
        lang[f"{MOD}.recipe.{rn}"] = t
    lang[f"{MOD}.jei.armory.time"] = "%s s"
    lang[f"{MOD}.info.tacz_armory.tools"] = ("The Rifling Bench and Receiver Mill cut with a tool you place in the machine: a Rifling Die or an End Mill. "
        "Steel lasts 512 cuts, Tool Steel 1536, Carbide 4096 and Cryo-Treated 8192. Right-click with the tool, or sneak with an empty hand to take it back. Maintenance Cutting Fluid slows the wear.")
    lang[f"{MOD}.info.tacz_armory.forge"] = "The Forge-Fold Anvil folds and forges blades, heads and hafts. It needs heat from a Blaze Burner or other heater underneath, and works faster the hotter that is."
    lang[f"{MOD}.info.tacz_armory.filling"] = ("The Ordnance Filling Station turns a Grenade Shell, a fuze and a fluid into a finished grenade (two per run): "
        "Tear Gas (Chlorine), Napalm (Gasoline), Smoke (Pyroligneous Acid), Cluster (Petroleum Gas), Shaped Charge (Nitric Acid) and Concussion (Nitrogen).")


def advancements(lang):
    """tacz_armory/: root, one per machine-part milestone, masterwork, grenade and the worn-tool award (given by Java)."""
    def item_adv(adv, icon, title, desc, items, parent="root", frame="goal"):
        # A TaCZ gun is no item of its own: it is tacz:modern_kinetic_gun with the gun's id in custom_data.
        guns = {g[0] for g in AD.GUNS}
        gun = lambda i: {"GunId": f"{MOD}:{i}"}
        shown = {"id": "tacz:modern_kinetic_gun", "components": {"minecraft:custom_data": gun(icon)}} if icon in guns else {"id": f"{MOD}:{icon}"}
        if items[0] in guns:  # any one of the guns: one criterion each
            criteria = {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [
                {"items": "tacz:modern_kinetic_gun", "predicates": {"minecraft:custom_data": gun(i)}}]}} for i in items}
        else:
            criteria = {"has": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [f"{MOD}:{i}" for i in items]}]}}}
        write_json(DATA / "advancement" / "tacz_armory" / f"{adv}.json", {
            "parent": f"{MOD}:tacz_armory/{parent}",
            "display": {"icon": shown, "frame": frame, "show_toast": True, "announce_to_chat": True,
                        "title": {"translate": f"advancements.{MOD}.tacz_armory.{adv}.title"},
                        "description": {"translate": f"advancements.{MOD}.tacz_armory.{adv}.description"}},
            "criteria": criteria, **({"requirements": [list(criteria)]} if len(criteria) > 1 else {})})
        lang[f"advancements.{MOD}.tacz_armory.{adv}.title"] = title
        lang[f"advancements.{MOD}.tacz_armory.{adv}.description"] = desc

    write_json(DATA / "advancement" / "tacz_armory" / "root.json", {
        "display": {"icon": {"id": f"{MOD}:rifling_bench"}, "frame": "task", "show_toast": True, "announce_to_chat": True,
                    "background": "minecraft:textures/block/smooth_stone.png",
                    "title": {"translate": f"advancements.{MOD}.tacz_armory.root.title"},
                    "description": {"translate": f"advancements.{MOD}.tacz_armory.root.description"}},
        "criteria": {"has": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [
            {"items": [f"{MOD}:rifling_bench", f"{MOD}:receiver_mill", f"{MOD}:furniture_press", f"{MOD}:optics_bench",
                       f"{MOD}:ordnance_filling_station", f"{MOD}:forge_fold_anvil"]}]}}}})
    lang[f"advancements.{MOD}.tacz_armory.root.title"] = "The Armory"
    lang[f"advancements.{MOD}.tacz_armory.root.description"] = "Build an Armory machine: the Rifling Bench, Receiver Mill, Furniture Press, Optics Bench, Ordnance Filling Station or Forge-Fold Anvil."
    item_adv("first_barrel", "short_rifled_barrel", "Cut and Rifled", "Rifle a barrel at the Rifling Bench.",
             ["short_rifled_barrel", "long_rifled_barrel", "smoothbore_barrel"])
    item_adv("first_receiver", "rifle_receiver", "Milled from Solid", "Mill a receiver at the Receiver Mill.",
             ["pistol_frame", "carbine_receiver", "rifle_receiver"], parent="first_barrel")
    item_adv("rare_part", "heavy_fluted_barrel", "Masterwork Material", "Make a masterwork part: a heavy barrel, heavy receiver, precision lens or masterwork blade.",
             [p[0] for p in AD.PARTS if p[11]], parent="first_receiver", frame="challenge")
    item_adv("first_weapon", "machined_pdw", "Machine-Made", "Assemble a gun from machine-made parts at the Gun Smith Table.",
             [g[0] for g in AD.GUNS if not g[0].startswith("masterwork")], parent="first_receiver")
    item_adv("masterwork_weapon", "masterwork_carbine", "Masterwork", "Assemble a masterwork firearm.",
             [g[0] for g in AD.GUNS if g[0].startswith("masterwork")], parent="first_weapon", frame="challenge")
    item_adv("edged", "damascus_katana", "Folded a Thousand Times", "Craft a blade or bludgeon from forge-folded parts.",
             [m[0] for m in AD.MELEE], parent="root")
    item_adv("filled", "tear_gas_grenade", "Ordnance Officer", "Fill a grenade at the Ordnance Filling Station.",
             [g[0] for g in AD.GRENADES], parent="root")
    write_json(DATA / "advancement" / "tacz_armory" / "worn_tool.json", {
        "parent": f"{MOD}:tacz_armory/root",
        "display": {"icon": {"id": f"{MOD}:carbide_end_mill"}, "frame": "task", "show_toast": True, "announce_to_chat": True,
                    "title": {"translate": f"advancements.{MOD}.tacz_armory.worn_tool.title"},
                    "description": {"translate": f"advancements.{MOD}.tacz_armory.worn_tool.description"}},
        "criteria": {"done": {"trigger": "minecraft:impossible"}}})
    lang[f"advancements.{MOD}.tacz_armory.worn_tool.title"] = "Worn Through"
    lang[f"advancements.{MOD}.tacz_armory.worn_tool.description"] = "Wear out a rifling die or end mill. They are consumables: keep spares."


def main():
    lang = load_lang()
    machines(lang)
    furniture(lang)
    tools(lang)
    parts(lang)
    weapons(lang)
    advancements(lang)
    jei_lang(lang)
    save_lang(lang)
    print("Generated Armory assets, data and lang.")


if __name__ == "__main__":
    main()
