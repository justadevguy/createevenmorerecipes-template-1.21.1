#!/usr/bin/env python3
"""Fluid Expansion IV chat 4, Glass, ceramics and fibre: the 8 items (Float Pane, Bisque Tile, Glazed Bisque, Ceramic Tile, Nylon /
Polyester / Glass Filament, Composite Panel: textures, models), the Mixer recipes of the three fluids, the Bisque Tile Compacting row,
the Loom rows for the filaments, a Float Pane optics grinding row, the crafting recipes, lang and the advancements (advancement/fluids4/).
The four frame machines (Glaze Sprayer, Fibre Spinneret, Dye Vat, Composite Press) and the Float Glass Line / Tunnel Kiln rows come
from tools/industry3/gen_industry3_assets.py, the Float Glass Plant from tools/multiblocks/gen_multiblocks.py, the three fluids from
tools/fluids4/gen_fe4_core.py.
Never hand-edit what it writes; rerun it (idempotent, a rerun leaves git status clean). Needs Pillow.

Usage (from the repo root): python3 tools/fluids4/gen_fe4_glass.py   (after gen_fe4_core.py; run tools/gen_ponder_lang.py last)

Numbers quoted in the lang come from the recipes below and the frame / Grand recipes: change them together.
"""

import json
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_fe4_air as air  # noqa: E402  (write_json, m, criteria, jid)

ASSETS, DATA, TEX, LANG, MOD = air.ASSETS, air.DATA, air.TEX, air.LANG, air.MOD
write_json, m = air.write_json, air.m


def new():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def px(img, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        img.putpixel((x, y), tuple(c) + ((255,) if len(c) == 3 else ()))


def rect(img, x0, y0, x1, y1, c):
    for y in range(y0, y1):
        for x in range(x0, x1):
            px(img, x, y, c)


def pane():
    img = new()
    rect(img, 2, 3, 14, 13, (190, 226, 226, 200))
    rect(img, 2, 3, 14, 4, (236, 250, 250, 255))
    rect(img, 2, 12, 14, 13, (120, 164, 168, 255))
    for i in range(5):
        px(img, 4 + i, 10 - i, (250, 255, 255, 255))
        px(img, 8 + i, 10 - i, (230, 248, 248, 235))
    return img


def tile(body, edge, shine, mark=None):
    img = new()
    rect(img, 2, 2, 14, 14, edge)
    rect(img, 3, 3, 13, 13, body)
    for i in range(4):
        px(img, 4 + i, 4, shine)
        px(img, 4, 4 + i, shine)
    if mark:
        rect(img, 6, 6, 10, 10, mark)
        rect(img, 7, 7, 9, 9, edge)
    return img


def skein(base, light, dark):
    img = new()
    for k in range(5):
        for y in range(2, 14):
            x = 3 + k * 2 + (1 if (y // 3 + k) % 2 else 0)
            px(img, x, y, (light, base, dark, base, light)[k])
    rect(img, 2, 7, 14, 9, dark)
    rect(img, 2, 7, 14, 8, base)
    return img


def composite():
    img = new()
    rect(img, 2, 2, 14, 14, (44, 48, 56))
    for y in range(3, 13):
        for x in range(3, 13):
            px(img, x, y, (84, 92, 104) if (x + y) % 2 == 0 else (62, 68, 80))
    for x in range(3, 13):
        px(img, x, 3, (126, 134, 148))
    for y in range(3, 13):
        px(img, 3, y, (126, 134, 148))
    return img


ITEMS = {
    "float_pane": (pane(), "Float Pane", "An optical-grade glass sheet floated on a tin bath. Grind it into _Optic Lenses_.",
                   "Float Glass Line: 1000 mB Molten Glass gives 3 Float Panes (4 with a Special segment, an Annealing Lehr). The Float Glass Plant makes 30 from 8000 mB. One Float Pane, a Quartz Sandpaper and 100 mB Molten Glass grind into 3 Optic Lenses."),
    "bisque_tile": (tile((232, 224, 204), (176, 166, 140), (248, 244, 230)), "Bisque Tile",
                    "A raw porcelain tile pressed from _Porcelain Slip_. Glaze it in a _Glaze Sprayer_.", None),
    "glazed_bisque": (tile((214, 232, 240), (140, 168, 184), (250, 254, 255)), "Glazed Bisque",
                      "A tile coated with _Glaze Slip_. Fire it in a _Tunnel Kiln_.", None),
    "ceramic_tile": (tile((246, 248, 250), (62, 104, 164), (255, 255, 255), (96, 148, 208)), "Ceramic Tile",
                     "A hard glazed tile fired in a _Tunnel Kiln_. Crafts _Decorated Pots_ and _Flower Pots_.",
                     "Ceramic line: Clay Balls, Water and Soda Ash mix into Porcelain Slip, a Compacting press makes Bisque Tiles (2 per 250 mB), a Glaze Sprayer coats 8 tiles with 400 mB Glaze Slip (Silica Sol + Borax + Distilled Water), and a Tunnel Kiln fires 8 into Ceramic Tiles (a Glaze Chamber and superheat make it faster). Ceramic Tiles craft Decorated Pots and Flower Pots."),
    "nylon_filament": (skein((236, 232, 214), (252, 250, 238), (176, 170, 150)), "Nylon Filament",
                       "Nylon drawn through a _Fibre Spinneret_. Weaves into _Synthetic Fabric_.",
                       "Fibre Spinneret: 1000 mB Nylon Melt gives 8 Nylon Filaments (12 with a Draw Roller), Polyester Melt the same of Polyester Filament and Molten Glass of Glass Filament. A Mechanical Loom weaves 4 Nylon Filaments into 2 Synthetic Fabric, 3 Polyester Filaments into 2 Polyester Cloth and 3 Glass Filaments into 2 Glass Fibre Mat. The Float Glass Plant draws 40 from 4000 mB."),
    "polyester_filament": (skein((212, 226, 238), (240, 248, 255), (150, 168, 190)), "Polyester Filament",
                           "Polyester drawn through a _Fibre Spinneret_. Weaves into _Polyester Cloth_.", None),
    "glass_filament": (skein((196, 232, 230), (240, 255, 254), (120, 166, 164)), "Glass Filament",
                       "Molten Glass drawn through a _Fibre Spinneret_. Weaves into a _Glass Fibre Mat_.", None),
    "composite_panel": (composite(), "Composite Panel", "Fiberglass and cloth pressed with _Epoxy Resin_ in a _Composite Press_. Crafts a _Shield_.",
                        "Composite Press: 4 Fiberglass Sheets + 4 Polyester Cloth + 500 mB Epoxy Resin give 4 Composite Panels (6 in an Autoclave Bay with superheat); 2 Sheets + 6 Glass Filaments + 300 mB Epoxy Resin give 3. Six Panels and an Iron Ingot craft a Shield."),
}


def items():
    for name, (img, *_rest) in ITEMS.items():
        out = TEX / "item/fluids4" / (name + ".png")
        out.parent.mkdir(parents=True, exist_ok=True)
        img.save(out)
        write_json(ASSETS / ("models/item/%s.json" % name), {"parent": "minecraft:item/generated",
                   "textures": {"layer0": "%s:item/fluids4/%s" % (MOD, name)}})


def fl(fluid, amount):
    ns = fluid if ":" in fluid else m(fluid)
    return {"type": "neoforge:single", "fluid": ns, "amount": amount}


def recipes():
    def put(folder, name, data):
        write_json(DATA / "recipe" / folder / "fluids4" / (name + ".json"), data)

    def mix(name, ings, res):
        put("mixing", name, {"type": "create:mixing", "ingredients": ings, "results": res})

    def item(i, n=1):
        return [{"item": i if ":" in i else m(i)}] * n

    mix("porcelain_slip", item("minecraft:clay_ball", 4) + [fl("minecraft:water", 500)] + item("soda_ash"),
        [{"id": m("porcelain_slip"), "amount": 500}])
    mix("glaze_slip", [fl("silica_sol", 500)] + item("borax") + [fl("distilled_water", 250)],
        [{"id": m("glaze_slip"), "amount": 750}])
    mix("mordant", item("salt", 2) + item("soda_ash") + [fl("distilled_water", 1000)],
        [{"id": m("mordant"), "amount": 1000}])
    put("compacting", "bisque_tile", {"type": "create:compacting", "ingredients": [fl("porcelain_slip", 250)] + item("minecraft:sand"),
                                      "results": [{"id": m("bisque_tile"), "count": 2}]})

    def weave(name, ing, n, res, count):
        put("weaving", name, {"type": m("weaving"), "ingredients": item(ing, n), "results": [{"id": res, "count": count}],
                              "processing_time": 40})

    weave("synthetic_fabric", "nylon_filament", 4, m("synthetic_fabric"), 2)
    weave("polyester_cloth", "polyester_filament", 3, m("polyester_cloth"), 2)
    weave("glass_fibre_mat", "glass_filament", 3, m("glass_fibre_mat"), 2)
    put("optics_grinding", "float_pane_lens", {"type": m("optics_grinding"), "processing_time": 120,
        "ingredients": item("quartz_sandpaper") + item("float_pane") + [fl("molten_glass", 100)],
        "results": [{"id": m("optic_lens"), "count": 3}]})

    t = {"item": m("ceramic_tile")}
    put("crafting", "ceramic/decorated_pot", {"type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": [" T ", "T T", " T "], "key": {"T": t}, "result": {"id": "minecraft:decorated_pot", "count": 1}})
    put("crafting", "ceramic/flower_pots", {"type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["T T", " T "], "key": {"T": t}, "result": {"id": "minecraft:flower_pot", "count": 2}})
    put("crafting", "composite/shield", {"type": "minecraft:crafting_shaped", "category": "equipment",
        "pattern": ["CIC", "CCC", " C "], "key": {"C": {"item": m("composite_panel")}, "I": {"item": "minecraft:iron_ingot"}},
        "result": {"id": "minecraft:shield", "count": 1}})


K = MOD + "."
LANG_BLOCK = {}
INFO_NAMES = {"float_pane": "float_pane", "ceramic_tile": "ceramic_line", "nylon_filament": "filaments", "composite_panel": "composite_panel"}
for _n, (_img, _title, _tip, _info) in ITEMS.items():
    LANG_BLOCK["item.%s%s" % (K, _n)] = _title
    LANG_BLOCK["item.%s%s.tooltip.summary" % (K, _n)] = _tip
    if _info:
        LANG_BLOCK[K + "info.fluids4." + INFO_NAMES[_n]] = _info
ADV = [
    ("glassworks", "root", "own", ["float_pane", "ceramic_tile"], "task", "Clear as Glass",
     "Hold a Float Pane or a Ceramic Tile"),
    ("float_glass_plant", "glassworks", "own", "float_glass_plant_controller", "goal", "Floating Along",
     "Craft a Float Glass Plant Controller"),
    ("composite", "float_glass_plant", "own", ["composite_panel", "glass_filament"], "challenge", "Pressed for Time",
     "Hold a Composite Panel or a Glass Filament, drawn and pressed from glass and cloth"),
]


def advancements():
    out = DATA / "advancement/fluids4"
    for adv_id, parent, kind, its, frame, title, desc in ADV:
        crit = air.criteria(kind, its)
        icon = (its if isinstance(its, list) else [its])[0]
        data = {"display": {"icon": {"id": air.jid(icon)},
                            "title": {"translate": "advancements.%s.fluids4.%s.title" % (MOD, adv_id)},
                            "description": {"translate": "advancements.%s.fluids4.%s.description" % (MOD, adv_id)},
                            "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
                "criteria": crit, "requirements": [list(crit)], "parent": "%s:fluids4/%s" % (MOD, parent)}
        write_json(out / ("%s.json" % adv_id), data)
        LANG_BLOCK["advancements.%s.fluids4.%s.title" % (MOD, adv_id)] = title
        LANG_BLOCK["advancements.%s.fluids4.%s.description" % (MOD, adv_id)] = desc


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    data.update(LANG_BLOCK)
    LANG.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


if __name__ == "__main__":
    advancements()
    items()
    recipes()
    lang()
    print("fluid expansion IV glass, ceramics and fibre: ok")
