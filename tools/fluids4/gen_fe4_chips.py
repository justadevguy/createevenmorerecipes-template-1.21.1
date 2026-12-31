#!/usr/bin/env python3
"""Fluid Expansion IV chat 3, Electronics chemistry: the 13 items (Borax, Silicon Lump, Polysilicon Rod, the wafer chain, Microchip,
Logic Chip: textures, models), the Mixer recipes of the seven fluids, the wafer saw, an Acid Etching row, the chip crafting recipes,
lang and the advancements (advancement/fluids4/). The five frame machines and their recipes (also the Evaporation Hall Borax row) come
from tools/industry3/gen_industry3_assets.py, the Semiconductor Fab from tools/multiblocks/gen_multiblocks.py, the seven fluids from
tools/fluids4/gen_fe4_core.py.
Never hand-edit what it writes; rerun it (idempotent, a rerun leaves git status clean). Needs Pillow.

Usage (from the repo root): python3 tools/fluids4/gen_fe4_chips.py   (after gen_fe4_core.py; run tools/gen_ponder_lang.py last)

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


def px(img, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        img.putpixel((x, y), tuple(c) + (255,))


def disc(body, edge, shine, marks=()):
    """A wafer: a disc with a flat edge, an optional pattern of marks (x, y, colour)."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(14):
        for x in range(16):
            d = (x - 7.5) ** 2 + (y - 8.0) ** 2
            if d <= 36:
                px(img, x, y, edge if d > 26 else body)
    for x, y in ((5, 4), (6, 3), (5, 5)):
        px(img, x, y, shine)
    for x, y, c in marks:
        px(img, x, y, c)
    return img


def grid(c, step=3):
    return [(x, y, c) for x in range(4, 12) for y in range(4, 13) if x % step == 0 or y % step == 0]


def fill(c):
    return [(x, y, c) for x in range(5, 11) for y in range(5, 11)]


def chip(body, pin, mark):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(4, 12):
        for x in range(4, 12):
            px(img, x, y, body)
    for i in (5, 7, 9, 11):
        for a, b in ((2, 3), (13, 12)):
            px(img, i, a, pin)
            px(img, i, b, pin)
            px(img, a, i, pin)
            px(img, b, i, pin)
    for x, y in ((5, 5), (6, 5), (5, 6)):
        px(img, x, y, mark)
    return img


def lump(base, light, dark):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(4, 13):
        for x in range(3, 14):
            if (x - 8) ** 2 / 30 + (y - 8.5) ** 2 / 17 <= 1:
                px(img, x, y, light if (x + y) % 4 == 0 else (dark if y > 10 or x < 5 else base))
    return img


def rod(base, light, dark):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for i in range(12):
        for t, c in enumerate((dark, base, light)):
            px(img, 2 + i, 12 - i + (t - 1), c)
    return img


def borax_img():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for cx, cy in ((3, 3), (9, 3), (5, 8), (10, 9), (3, 12)):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1), (1, 2)):
            px(img, cx + dx, cy + dy, (238, 240, 244) if dx + dy < 2 else (178, 186, 204))
    return img


ITEMS = {
    "borax": (borax_img(), "Borax", "Boron salt evaporated from _Deep Brine_ in an Evaporation Hall. Mixed with _Dry Hydrogen_ it makes _Diborane_.",
              "Made in an Evaporation Hall: 4000 mB Deep Brine gives 2 Borax and 800 mB Distilled Water (needs a Special segment). A Mixer turns 1 Borax and 500 mB Dry Hydrogen into 400 mB Diborane."),
    "silicon_lump": (lump((92, 100, 118), (140, 150, 170), (58, 64, 78)), "Silicon Lump",
                     "Silicon reduced from sand or _Silica Sol_ with _Coke_ in a _Siemens Reactor_.", None),
    "polysilicon_rod": (rod((176, 182, 196), (222, 226, 238), (112, 118, 134)), "Polysilicon Rod",
                        "High-purity silicon grown from _Trichlorosilane_ in a _Siemens Reactor_. Saw it into _Silicon Wafers_.",
                        "Grown in a Siemens Reactor: 1000 mB Trichlorosilane gives 2 rods and 600 mB Hydrochloric Acid (3 rods and 500 mB with a Special segment). A Mechanical Saw cuts one rod into 4 Silicon Wafers."),
    "silicon_wafer": (disc((150, 158, 176), (104, 112, 130), (226, 232, 244)), "Silicon Wafer",
                      "A thin disc of polysilicon, the base of the chip line. Coat it with _Photoresist_ or grow an epitaxial layer on it.",
                      "Electronics line: Sand + Coke -> Silicon Lump (Siemens Reactor) -> Trichlorosilane (Hydrochloric Acid) -> Polysilicon Rod -> saw -> Silicon Wafer -> Photoresist Coater -> Lithography Cell (Neon, Krypton or Xenon) -> Wet Etch Bench (develop, then etch) -> Doping Chamber (Phosphine or Diborane). A Semiconductor Fab dices doped wafers into Microchips and Logic Chips; only the Fab makes them."),
    "coated_wafer": (disc((150, 158, 176), (104, 112, 130), (226, 232, 244), fill((176, 76, 52))),
                     "Coated Wafer", "A wafer spun with _Photoresist_. Expose it in a _Lithography Cell_.", None),
    "exposed_wafer": (disc((150, 158, 176), (104, 112, 130), (226, 232, 244), fill((216, 120, 92)) + grid((248, 214, 150))),
                      "Exposed Wafer", "A coated wafer lit by an excimer laser. Develop it on a _Wet Etch Bench_.", None),
    "patterned_wafer": (disc((150, 158, 176), (104, 112, 130), (226, 232, 244), grid((176, 76, 52))),
                        "Patterned Wafer", "A wafer with its pattern developed in the resist. Etch it in a buffered oxide etch.", None),
    "etched_wafer": (disc((120, 130, 152), (84, 92, 112), (200, 210, 228), grid((60, 66, 82))),
                     "Etched Wafer", "A wafer with the pattern etched in. Dope it with _Phosphine_ or _Diborane_.", None),
    "n_doped_wafer": (disc((96, 140, 150), (64, 100, 112), (186, 226, 232), grid((52, 84, 92))),
                      "N-Doped Wafer", "An etched wafer doped with _Phosphine_ (n-type). Diced into chips in a _Semiconductor Fab_.", None),
    "p_doped_wafer": (disc((150, 112, 150), (108, 76, 112), (232, 196, 232), grid((84, 52, 88))),
                      "P-Doped Wafer", "An etched wafer doped with _Diborane_ (p-type). Diced into chips in a _Semiconductor Fab_.", None),
    "epitaxial_wafer": (disc((176, 196, 150), (124, 144, 104), (236, 248, 214), fill((206, 224, 178))),
                        "Epitaxial Wafer", "A wafer with a silane-grown crystal layer. The base of the _Logic Chip_.", None),
    "microchip": (chip((52, 60, 76), (206, 190, 120), (150, 170, 210)), "Microchip",
                  "Diced from an n-type and a p-type wafer in a _Semiconductor Fab_. Crafts _Repeaters_, _Comparators_ and _Observers_ in bulk.",
                  "Only the Semiconductor Fab makes it: 4 N-Doped + 4 P-Doped Wafers, 1 Golden Sheet and 300 mB Argon give 16 Microchips. One Microchip crafts 4 Repeaters, 4 Comparators or 4 Observers (with the usual stone, quartz and redstone)."),
    "logic_chip": (chip((40, 46, 66), (230, 214, 140), (232, 130, 130)), "Logic Chip",
                   "A dense chip from epitaxial and doped wafers, diced in a _Semiconductor Fab_. Crafts _Daylight Detectors_.",
                   "Only the Semiconductor Fab makes it: 2 Epitaxial + 3 N-Doped + 3 P-Doped Wafers and 1 Golden Sheet with 300 mB Argon give 4 Logic Chips. One Logic Chip crafts 2 Daylight Detectors."),
}


def items():
    for name, (img, *_rest) in ITEMS.items():
        out = TEX / "item/fluids4" / (name + ".png")
        out.parent.mkdir(parents=True, exist_ok=True)
        img.save(out)
        write_json(ASSETS / ("models/item/%s.json" % name), {"parent": "minecraft:item/generated",
                   "textures": {"layer0": "%s:item/fluids4/%s" % (MOD, name)}})


def fl(fluid, amount):
    return {"type": "neoforge:single", "fluid": m(fluid), "amount": amount}


def fo(fluid, amount):
    return {"id": m(fluid), "amount": amount}


def recipes():
    def put(folder, name, data):
        write_json(DATA / "recipe" / folder / "fluids4" / (name + ".json"), data)

    def mix(name, ings, res, heat=False):
        data = {"type": "create:mixing", "ingredients": ings, "results": res}
        if heat:
            data["heat_requirement"] = "heated"
        put("mixing", name, data)

    mix("photoresist", [fl("epoxy_resin", 500), fl("acetone", 500)], [fo("photoresist", 1000)])
    mix("photoresist_isopropanol", [fl("epoxy_resin", 500), fl("isopropanol", 600)], [fo("photoresist", 1000)])
    mix("developer_solution", [fl("lye", 100), fl("distilled_water", 900)], [fo("developer_solution", 1000)])
    mix("buffered_oxide_etch", [fl("hydrofluoric_acid", 500), fl("ammonia", 500)], [fo("buffered_oxide_etch", 1000)])
    mix("phosphine", [fl("phosphoric_acid", 500), fl("dry_hydrogen", 500)], [fo("phosphine", 300)], True)
    mix("diborane", [{"item": m("borax")}, fl("dry_hydrogen", 500)], [fo("diborane", 400)], True)
    mix("silane", [fl("trichlorosilane", 500), fl("dry_hydrogen", 500)], [fo("silane", 500)], True)
    # Saw: one rod gives 4 wafers
    put("cutting", "silicon_wafers", {"type": "create:cutting", "ingredients": [{"item": m("polysilicon_rod")}],
                                      "processing_time": 100, "results": [{"id": m("silicon_wafer"), "count": 4}]})
    # Acid Etching: one wafer at a time, in the Acid Etcher (the Wet Etch Bench does 8 at once)
    put("acid_etching", "patterned_wafer_etch", {"type": "%s:acid_etching" % MOD,
                                                 "ingredients": [{"item": m("patterned_wafer")}, fl("etching_acid", 100)],
                                                 "results": [{"id": m("etched_wafer"), "count": 1}], "processing_time": 60})

    # Chips in redstone parts (stretch): the gain is parts, no metal comes back
    def shapeless(name, ings, result, count):
        put("crafting", "chips/" + name, {"type": "minecraft:crafting_shapeless", "category": "redstone",
                                          "ingredients": ings, "result": {"id": result, "count": count}})

    stone, red, qz = {"item": "minecraft:stone"}, {"item": "minecraft:redstone"}, {"item": "minecraft:quartz"}
    mc = {"item": m("microchip")}
    shapeless("repeaters", [mc, red, red, stone, stone, stone], "minecraft:repeater", 4)
    shapeless("comparators", [mc, red, red, red, qz, stone, stone, stone], "minecraft:comparator", 4)
    shapeless("observers", [mc, red, red, qz] + [{"item": "minecraft:cobblestone"}] * 5, "minecraft:observer", 4)
    put("crafting", "chips/daylight_detectors", {"type": "minecraft:crafting_shaped", "category": "redstone",
        "pattern": ["GGG", "QCQ", "SSS"],
        "key": {"G": {"item": "minecraft:glass"}, "Q": {"item": "minecraft:quartz"}, "C": {"item": m("logic_chip")},
                "S": {"tag": "minecraft:wooden_slabs"}},
        "result": {"id": "minecraft:daylight_detector", "count": 2}})


K = MOD + "."
LANG_BLOCK = {}
for _n, (_img, _title, _tip, _info) in ITEMS.items():
    LANG_BLOCK["item.%s%s" % (K, _n)] = _title
    LANG_BLOCK["item.%s%s.tooltip.summary" % (K, _n)] = _tip
    if _info:
        LANG_BLOCK[K + "info.fluids4." + ("chip_line" if _n == "silicon_wafer" else _n)] = _info
ADV = [
    ("electronics", "root", "own", ["silicon_wafer", "polysilicon_rod"], "task", "Sand to Silicon",
     "Hold a Polysilicon Rod or a Silicon Wafer"),
    ("semiconductor_fab", "electronics", "own", "semiconductor_fab_controller", "goal", "The Fab",
     "Craft a Semiconductor Fab Controller"),
    ("microchip", "semiconductor_fab", "own", ["microchip", "logic_chip"], "challenge", "Chip Off the Old Block",
     "Hold a Microchip or a Logic Chip, diced in a Semiconductor Fab"),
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
    print("fluid expansion IV electronics: ok")
