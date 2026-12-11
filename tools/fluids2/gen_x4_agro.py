#!/usr/bin/env python3
"""Fluid Expansion II X4, Line 5 Agrochemistry and Sewage + Line 6 Biorefinery: the Sewage Digester line, the Reverse Osmosis
Unit, the Membrane, the Algae Bioreactor, the Hydrolyzer, the Fertigation Manifold and the Septic Inlet. Never hand-edit what
it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x4_agro.py

Writes (deterministic, a rerun leaves git status clean): textures, models (children of the X1a Kettle model), blockstates,
item models, loot tables, crafting recipes (recipe/crafting/fluids2/), the recipes of the X4 types (`digesting`, `osmosis`,
`algae_growing`, `hydrolyzing`) in recipe/<type>/fluids2/, the mineable/pickaxe and create:non_movable appends, the
`septic_waste` and `algae_light_sources` tags and the lang block (appended, keys that are missing).
"""

import x5_common as c
from x5_common import (CAST_SHEET, CHEMICAL, PLATES_CAST, PLATES_STEEL, STEEL_SHEET, TEXDIR, THERMAL, asset, child_model,
                       fluid_in, fluid_out, item, item_out, mod, recolour, save_texture, shaped, write_model)

WATER = {"id": "minecraft:water"}

# ---- Sewage Digester -------------------------------------------------------------------------------------------------
DIG_MASTERS = ["parallel_sewage_digester", "routed_sewage_digester"]
DIG_LANES = [m + "_lane" for m in DIG_MASTERS]
DIG_SINGLE = ["sewage_digester", "compressed_sewage_digester"]
# ---- Reverse Osmosis -------------------------------------------------------------------------------------------------
OSMOSIS = ["reverse_osmosis_unit", "compressed_reverse_osmosis_unit"]

KETTLE = mod("block/fluids2/brewing_kettle")
CAST_GREEN = [(0.0, (22, 24, 10)), (0.5, (88, 98, 44)), (1.0, (168, 178, 98))]
CAST_BROWN = [(0.0, (30, 18, 8)), (0.5, (104, 72, 38)), (1.0, (178, 140, 90))]


def textures():
    from PIL import Image
    cast = Image.open(c.TEXTURES / "block/cast_iron_casing.png").convert("RGBA")
    steel = Image.open(c.TEXTURES / "block/steel_casing.png").convert("RGBA")
    save_texture("%s/digester_body" % TEXDIR, recolour(cast, CAST_GREEN))
    save_texture("%s/compressed_digester_body" % TEXDIR, recolour(cast, CAST_BROWN))
    save_texture("%s/digester_inside" % TEXDIR, recolour(cast, c.DARK))
    save_texture("%s/osmosis_body" % TEXDIR, recolour(steel, c.STEEL_BLUE))
    save_texture("%s/compressed_osmosis_body" % TEXDIR, recolour(steel, c.TEAL))
    save_texture("%s/osmosis_inside" % TEXDIR, recolour(steel, c.DARK))

    img = c.new_icon()  # Membrane: a pale blue sheet with a faint grid
    c.rect(img, 2, 2, 13, 13, (170, 214, 230))
    c.rect(img, 2, 2, 13, 2, (214, 238, 246))
    c.rect(img, 2, 13, 13, 13, (112, 158, 182))
    for k in (5, 8, 11):
        c.rect(img, k, 3, k, 12, (128, 176, 198))
        c.rect(img, 3, k, 12, k, (128, 176, 198))
    c.save_item("membrane", img)


def models():
    inside = mod("%s/digester_inside" % TEXDIR)
    body = mod("%s/digester_body" % TEXDIR)
    write_model("block/fluids2/sewage_digester", child_model(KETTLE, {
        "body": body, "particle": body, "inside": inside, "rim": CAST_SHEET, "band": CAST_SHEET}))
    cbody = mod("%s/compressed_digester_body" % TEXDIR)
    write_model("block/fluids2/compressed_sewage_digester", child_model(KETTLE, {
        "body": cbody, "particle": cbody, "inside": inside, "rim": CAST_SHEET, "band": CAST_SHEET}))
    for tier in ("parallel", "routed"):
        band = mod("%s/kettle_band_%s" % (TEXDIR, tier))
        write_model("block/fluids2/%s_sewage_digester" % tier, child_model(KETTLE, {
            "body": body, "particle": body, "inside": inside, "band": band, "rim": band}))
    oinside = mod("%s/osmosis_inside" % TEXDIR)
    obody = mod("%s/osmosis_body" % TEXDIR)
    write_model("block/fluids2/reverse_osmosis_unit", child_model(KETTLE, {
        "body": obody, "particle": obody, "inside": oinside, "rim": STEEL_SHEET, "band": STEEL_SHEET}))
    cobody = mod("%s/compressed_osmosis_body" % TEXDIR)
    write_model("block/fluids2/compressed_reverse_osmosis_unit", child_model(KETTLE, {
        "body": cobody, "particle": cobody, "inside": oinside, "rim": STEEL_SHEET, "band": STEEL_SHEET}))


def blockstates():
    for b in DIG_SINGLE + DIG_MASTERS + OSMOSIS:
        model = mod("block/fluids2/%s" % b)
        if b in DIG_MASTERS:
            states = {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}
        else:
            states = {"": {"model": model}}
        asset("blockstates/%s.json" % b, {"variants": states})
        asset("models/item/%s.json" % b, {"parent": model})
        c.write_loot(b)
    for lane in DIG_LANES:
        model = mod("block/fluids2/%s" % lane[:-len("_lane")])
        states = {}
        for axis, extra in (("x", {}), ("z", {"y": 90})):
            for positive in ("true", "false"):
                states["axis=%s,positive=%s" % (axis, positive)] = {"model": model, **extra}
        asset("blockstates/%s.json" % lane, {"variants": states})


def crafting():
    cast_gear = c.tag("createevenmorerecipes:gated/gears/cast_iron")
    cast_flange = c.tag("createevenmorerecipes:gated/flanges/cast_iron")
    steel_gear = c.tag("createevenmorerecipes:gated/gears/steel")
    steel_bolt = c.tag("createevenmorerecipes:gated/bolts/steel")
    pipe = item("create:fluid_pipe")
    out = {
        "sewage_digester": shaped("sewage_digester", ["PTP", "XCX", "PPP"], {
            "P": PLATES_CAST, "T": THERMAL, "X": pipe, "C": item("minecraft:cauldron")}),
        "compressed_sewage_digester": shaped("compressed_sewage_digester", ["GMG", "SXS", "FSF"], {
            "G": cast_gear, "M": THERMAL, "S": item(mod("cast_iron_sheet_block")), "X": item(mod("sewage_digester")),
            "F": cast_flange}),
        "parallel_sewage_digester": shaped("parallel_sewage_digester", ["HHH", "SMS", " C "], {
            "H": item(mod("sewage_digester")), "M": item(mod("parallel_mechanism")), "S": PLATES_CAST,
            "C": item(mod("cast_iron_casing"))}),
        "routed_sewage_digester": c.shapeless("routed_sewage_digester", [
            item(mod("parallel_sewage_digester")), item(mod("logistics_node")), item(mod("logistics_mechanism"))]),
        "reverse_osmosis_unit": shaped("reverse_osmosis_unit", ["SMS", "TXT", "SSS"], {
            "S": PLATES_STEEL, "M": CHEMICAL, "T": pipe, "X": item(mod("membrane"))}),
        "compressed_reverse_osmosis_unit": shaped("compressed_reverse_osmosis_unit", ["GMG", "SXS", "BSB"], {
            "G": steel_gear, "M": THERMAL, "S": item(mod("steel_sheet_block")), "X": item(mod("reverse_osmosis_unit")),
            "B": steel_bolt}),
        "membrane": c.shapeless("membrane", [item(mod("plastic_sheet")), item(mod("plastic_sheet")),
                                             item(mod("nylon_bushing"))]),
    }
    return out


# name, processing_time (ticks at full speed), ingredients, results
DIGESTING = [
    ("sewage", 1200, [fluid_in(mod("sewage"), 1000)], [fluid_out("biogas", 300), fluid_out("digestate", 500)]),
    ("manure_slurry", 1200, [fluid_in(mod("manure_slurry"), 1000)],
     [fluid_out("biogas", 400), fluid_out("digestate", 400)]),
    ("rich_compost", 900, [item(mod("rich_compost")), item(mod("rich_compost")), item(mod("rich_compost")),
                           item(mod("rich_compost")), fluid_in("minecraft:water", 500)],
     [fluid_out("biogas", 200), fluid_out("digestate", 250)]),
]
MEMBRANE = item(mod("membrane"))
OSMOSIS_RECIPES = [
    ("seawater", 400, [fluid_in(mod("seawater"), 1000), MEMBRANE], [dict(WATER, amount=600), fluid_out("brine", 400)]),
    ("brackish_water", 400, [fluid_in(mod("brackish_water"), 1000), MEMBRANE],
     [dict(WATER, amount=800), fluid_out("brine", 200)]),
    ("mineral_water", 200, [fluid_in("minecraft:water", 1000), item(mod("salt"))], [fluid_out("mineral_water", 1000)]),
]


def machine_recipes():
    c.write_recipes("digesting", "digesting", DIGESTING, heated=True)
    c.write_recipes("osmosis", "osmosis", OSMOSIS_RECIPES)


def tags():
    c.append_pickaxe(DIG_SINGLE + DIG_MASTERS + DIG_LANES + OSMOSIS)
    c.append_non_movable(DIG_SINGLE + OSMOSIS)


def lang_entries():
    L = c.Lang()
    L.block("sewage_digester", "Sewage Digester")
    L.block("compressed_sewage_digester", "Compressed Sewage Digester")
    L.block("parallel_sewage_digester", "Parallel Sewage Digester")
    L.block("parallel_sewage_digester_lane", "Parallel Sewage Digester")
    L.block("routed_sewage_digester", "Routed Sewage Digester")
    L.block("routed_sewage_digester_lane", "Routed Sewage Digester")
    L.block("reverse_osmosis_unit", "Reverse Osmosis Unit")
    L.block("compressed_reverse_osmosis_unit", "Compressed Reverse Osmosis Unit")
    L.item("membrane", "Membrane")
    L.tip("block", "sewage_digester",
          "A cast iron digester: Sewage or Manure Slurry ferments into Biogas and a Digestate that fertilizes. It needs a burner below.",
          ("When powered from the top", "Runs at _16 RPM_ or more (8 SU per RPM); a run takes 60 s at 64 RPM. Two output tanks."))
    L.tip("block", "compressed_sewage_digester",
          "A Sewage Digester that digests 4 times as fast, with 16 bucket tanks.",
          ("When powered from the top", "Runs at _16 RPM_ or more."))
    L.tip("block", "parallel_sewage_digester",
          "A row of three Sewage Digesters: place the master and it grows two lanes beside it.",
          ("When powered from the top", "Runs at _16 RPM_ or more; the three lanes share the master's shaft."))
    L.tip("block", "routed_sewage_digester",
          "A Parallel Sewage Digester whose lanes can each be routed to a different recipe.",
          ("When powered from the top", "Runs at _16 RPM_ or more."))
    L.tip("block", "reverse_osmosis_unit",
          "Presses seawater through a Membrane: fresh Water and a Brine. Salt turns Water into Mineral Water.",
          ("When powered from the top", "Runs at _16 RPM_ or more (16 SU per RPM); a run takes 20 s at 64 RPM. The Membrane wears 1 per 8 mB."))
    L.tip("block", "compressed_reverse_osmosis_unit",
          "A Reverse Osmosis Unit that works 4 times as fast, with 16 bucket tanks.",
          ("When powered from the top", "Runs at _16 RPM_ or more."))
    L.tip("item", "membrane", "A thin polymer film for the Reverse Osmosis Unit. Lasts for 8000 mB of seawater.",
          ("When in a Reverse Osmosis Unit", "Is not used up by a run, it only wears."))
    L["createevenmorerecipes.recipe.digesting"] = "Digesting"
    L["createevenmorerecipes.recipe.osmosis"] = "Reverse Osmosis"
    L.info("sewage_digester", "Digests Sewage (1000 mB -> 300 Biogas + 500 Digestate), Manure Slurry (1000 -> 400 Biogas + 400 "
                              "Digestate) or 4 Rich Compost + 500 Water (-> 200 Biogas + 250 Digestate) over 60 s. Needs a "
                              "burner below. Biogas runs a Gas Turbine; Digestate is a fertilizer base.")
    L.info("compressed_sewage_digester", "A Sewage Digester with 4 times the speed and 16 bucket tanks.")
    L.info("parallel_sewage_digester", "Three Sewage Digesters in a row on one shaft (3x the stress).")
    L.info("routed_sewage_digester", "A Parallel Sewage Digester with routable lanes (1.5x more stress).")
    L.info("reverse_osmosis_unit", "Seawater 1000 + Membrane -> 600 Water + 400 Brine; Brackish Water 1000 + Membrane -> 800 Water + "
                                   "200 Brine; Water 1000 + Salt -> Mineral Water. 16 RPM, 16 SU per RPM, 20 s. The Membrane wears 1 "
                                   "per 8 mB of input and is kept between runs.")
    L.info("compressed_reverse_osmosis_unit", "A Reverse Osmosis Unit with 4 times the speed and 16 bucket tanks.")
    L.info("membrane", "Made from 2 Plastic Sheets and a Nylon Bushing. 1000 durability: it filters 8000 mB, then it is gone.")
    return L


def main():
    textures()
    models()
    blockstates()
    c.write_crafting(crafting())
    machine_recipes()
    tags()
    c.write_lang(lang_entries())
    print("Agro X4: %d digester blocks, %d osmosis blocks, %d digesting + %d osmosis recipes"
          % (len(DIG_SINGLE + DIG_MASTERS), len(OSMOSIS), len(DIGESTING), len(OSMOSIS_RECIPES)))


if __name__ == "__main__":
    main()
