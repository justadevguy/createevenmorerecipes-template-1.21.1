#!/usr/bin/env python3
"""Fluid Expansion IV chat 2, Biorefinery: Press Cake and PLA Pellets (textures, models), the Mixer / Distillation / Digesting /
Fermenting / Stamping recipes of the line, lang and the advancements (advancement/fluids4/). The frame machines (Oil Expeller,
Transesterifier, Bioplastic Polymerizer) and their recipes come from tools/industry3/gen_industry3_assets.py, the Biorefinery Complex
from tools/multiblocks/gen_multiblocks.py, the six fluids from tools/fluids4/gen_fe4_core.py.
Never hand-edit what it writes; rerun it (idempotent, a rerun leaves git status clean). Needs Pillow.

Usage (from the repo root): python3 tools/fluids4/gen_fe4_bio.py   (after gen_fe4_core.py and gen_fe4_air.py; run tools/gen_ponder_lang.py last)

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
        img.putpixel((x, y), c + (255,))


def press_cake():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    base, light, dark, seed = (122, 92, 52), (150, 118, 70), (84, 60, 32), (206, 190, 120)
    for y in range(3, 13):
        for x in range(2, 14):
            edge = x in (2, 13) or y in (3, 12)
            px(img, x, y, dark if edge else (light if (x + y) % 5 == 0 else base))
    for x, y in ((4, 5), (7, 7), (10, 5), (5, 9), (9, 10), (11, 8), (3, 11)):
        px(img, x, y, seed)
        px(img, x + 1, y, (170, 150, 90))
    return img


def pla_pellets():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    body, shade, shine = (226, 232, 196), (156, 176, 132), (252, 254, 236)
    for cx, cy in ((4, 5), (9, 4), (12, 8), (6, 10), (10, 12), (3, 12)):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            px(img, cx + dx, cy + dy, body)
        px(img, cx, cy + 2, shade)
        px(img, cx + 1, cy + 2, shade)
        px(img, cx + 2, cy, shade)
        px(img, cx + 2, cy + 1, shade)
        px(img, cx, cy, shine)
    return img


def items():
    for name, img in (("press_cake", press_cake()), ("pla_pellets", pla_pellets())):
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

    # Mixer: methoxide, then the oil mix the Transesterifier and the Biorefinery Complex take (one fluid input per frame recipe)
    put("mixing", "methoxide_solution", {"type": "create:mixing", "ingredients": [fl("methanol", 200), fl("lye", 100)],
                                         "results": [fo("methoxide_solution", 300)]})
    put("mixing", "oil_methoxide_mix", {"type": "create:mixing", "ingredients": [fl("plant_oil", 1000), fl("methoxide_solution", 300)],
                                        "results": [fo("oil_methoxide_mix", 1300)]})
    put("mixing", "algae_oil_methoxide_mix", {"type": "create:mixing", "ingredients": [fl("algae_oil", 1000), fl("methoxide_solution", 300)],
                                              "results": [fo("oil_methoxide_mix", 1300)]})
    # Distillation: the crude streams of the Transesterifier (levels: heavy low, light high; as the Plant Oil recipe)
    put("distilling", "crude_biodiesel", {"type": "%s:distilling" % MOD, "heat_requirement": "heated", "processing_time": 200,
                                          "ingredients": [fl("crude_biodiesel", 1000)],
                                          "results": [fo("biodiesel", 950), fo("methanol", 40)], "levels": [3, 8]})
    put("distilling", "crude_glycerin", {"type": "%s:distilling" % MOD, "heat_requirement": "heated", "processing_time": 200,
                                         "ingredients": [fl("crude_glycerin", 1000)],
                                         "results": [fo("glycerin", 700), fo("distilled_water", 200)], "levels": [4, 7]})
    # Sewage Digester: stillage
    put("digesting", "stillage", {"type": "%s:digesting" % MOD, "heat_requirement": "heated", "processing_time": 1200,
                                  "ingredients": [fl("stillage", 1000)], "results": [fo("biogas", 350), fo("digestate", 400)]})
    # Fermentation Vat: press cake ferments like wood pulp
    put("fermenting", "press_cake_mash", {"type": "%s:fermenting" % MOD, "processing_time": 1200,
                                          "ingredients": [{"item": m("press_cake")}] * 4 + [fl("minecraft:water", 1000)],
                                          "results": [fo("mash", 1000), fo("carbon_dioxide", 50)]})
    # Stamping: PLA pellets into Bioplastic Sheet (2 per pellet, as Polyethylene Pellets give Plastic Sheet)
    put("stamping", "bioplastic_sheet", {"type": "%s:stamping" % MOD, "die": m("plate_die"), "processing_time": 1,
                                         "ingredients": [{"item": m("pla_pellets")}], "results": [{"id": m("bioplastic_sheet"), "count": 2}]})


K = MOD + "."
LANG_BLOCK = {
    "item.%sbio.dummy" % K: None,
    "item.%spress_cake" % K: "Press Cake",
    "item.%spress_cake.tooltip.summary" % K: "The pressed solid left when the _Oil Expeller_ squeezes seeds. Ferments with water to _Mash_ in a Fermentation Vat.",
    "item.%spla_pellets" % K: "PLA Pellets",
    "item.%spla_pellets.tooltip.summary" % K: "Bioplastic pellets from _Lactic Acid_ or _Starch Slurry_ in a _Bioplastic Polymerizer_. Stamp them into _Bioplastic Sheet_.",
    K + "info.fluids4.press_cake": "Made by the Oil Expeller (8 seeds give 360 mB Plant Oil and 2 Press Cake; hot-pressed 440 mB). The Biorefinery Complex does the same batch with Parallel Hatches. Four Press Cake and 1000 mB Water ferment to 1000 mB Mash in a Fermentation Vat.",
    K + "info.fluids4.pla_pellets": "Made by the Bioplastic Polymerizer: 1000 mB Lactic Acid gives 8 pellets, 1000 mB Starch Slurry gives 4 (needs a Special segment). The Biorefinery Complex makes 32 pellets from 4000 mB Lactic Acid. Stamping a pellet with a Plate Die gives 2 Bioplastic Sheets.",
    K + "info.fluids4.line": "Biorefinery line: Seed Oil or Algae Oil + Methoxide Solution (Mixer: Methanol 200 + Lye 100) -> Oil-Methoxide Mix 1300 -> Transesterifier -> Crude Biodiesel 1000 + Crude Glycerin 250 -> Distillation -> 950 Biodiesel + 40 Methanol and 700 Glycerin + 200 Distilled Water per 1000. The Fermentation Hall turns Glucose Solution into Lactic Acid (600 per 1000) and Stillage, which a Sewage Digester turns into Biogas.",
}
ADV = [
    ("biorefinery", "root", "own", ["press_cake", "crude_biodiesel_bucket"], "task", "Bio-Barrels",
     "Hold Press Cake or a bucket of Crude Biodiesel"),
    ("biorefinery_complex", "biorefinery", "own", "biorefinery_complex_controller", "goal", "Everything from Seeds",
     "Craft a Biorefinery Complex Controller"),
    ("pla_pellets", "biorefinery_complex", "own", "pla_pellets", "challenge", "Plastic Without Oil",
     "Hold PLA Pellets, made from sugar instead of crude oil"),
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
    LANG_BLOCK.pop("item.%sbio.dummy" % K, None)
    data = json.loads(LANG.read_text(encoding="utf-8"))
    data.update(LANG_BLOCK)
    LANG.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


if __name__ == "__main__":
    advancements()
    items()
    recipes()
    lang()
    print("fluid expansion IV biorefinery: ok")
