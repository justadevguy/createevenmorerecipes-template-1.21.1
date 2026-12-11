#!/usr/bin/env python3
"""Fluid Expansion II X4, Line 5 Agrochemistry and Sewage + Line 6 Biorefinery: the Sewage Digester line, the Reverse Osmosis
Unit, the Membrane, the Algae Bioreactor, the Hydrolyzer, the Fertigation Manifold and the Septic Inlet. Never hand-edit what
it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x4_agro.py

Writes (deterministic, a rerun leaves git status clean): textures, models (children of the X1a Kettle model), blockstates,
item models, loot tables, crafting recipes (recipe/crafting/fluids2/), the recipes of the X4 types (`digesting`, `osmosis`,
`algae_growing`, `hydrolyzing`) in recipe/<type>/fluids2/, the mineable/pickaxe and create:non_movable appends, the
`septic_waste` tag and the lang block (appended, keys that are missing).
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

# ---- Algae Bioreactor and Hydrolyzer ---------------------------------------------------------------------------------
ALGAE = ["algae_bioreactor", "compressed_algae_bioreactor"]
HYDROLYZER = ["hydrolyzer"]
FERTIGATION = ["fertigation_manifold"]
SEPTIC = ["septic_inlet"]
SEPTIC_WASTE = ["minecraft:rotten_flesh", "minecraft:spider_eye", "minecraft:fermented_spider_eye",
                "minecraft:poisonous_potato", mod("rich_compost")]
BRONZE_SHEET = "%s:block/bronze_sheet_block" % c.MOD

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

    bronze = Image.open(c.TEXTURES / "block/infrastructure/bronze_casing.png").convert("RGBA")
    save_texture("%s/algae_body" % TEXDIR, recolour(bronze, c.GREEN))
    save_texture("%s/compressed_algae_body" % TEXDIR, recolour(bronze, c.TEAL))
    save_texture("%s/algae_inside" % TEXDIR, recolour(bronze, c.DARK))
    save_texture("%s/hydrolyzer_body" % TEXDIR, recolour(bronze, c.RUST))
    save_texture("%s/hydrolyzer_inside" % TEXDIR, recolour(bronze, c.DARK))

    save_texture("%s/fertigation_body" % TEXDIR, recolour(cast, CAST_GREEN))
    save_texture("%s/septic_body" % TEXDIR, recolour(cast, CAST_BROWN))
    save_texture("%s/septic_inside" % TEXDIR, recolour(cast, c.DARK))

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


    fbody = mod("%s/fertigation_body" % TEXDIR)
    write_model("block/fluids2/fertigation_manifold", {
        "parent": "minecraft:block/block",
        "textures": {"body": fbody, "particle": fbody},
        "elements": [
            c.box([1, 0, 1], [15, 2, 15], "#body", name="base"),
            c.box([0, 2, 6], [16, 8, 10], "#body", name="header_x"),
            c.box([6, 2, 0], [10, 8, 16], "#body", name="header_z"),
            c.box([5, 8, 5], [11, 10, 11], "#body", name="hub"),
        ],
    })
    sbody = mod("%s/septic_body" % TEXDIR)
    sinside = mod("%s/septic_inside" % TEXDIR)
    write_model("block/fluids2/septic_inlet", {
        "parent": "minecraft:block/block",
        "textures": {"body": sbody, "inside": sinside, "particle": sbody},
        "elements": [
            c.box([1, 0, 1], [15, 6, 15], "#body", name="tank"),
            c.box([0, 6, 0], [16, 8, 16], "#body", name="plate"),
            c.box([0, 8, 0], [16, 12, 2], "#body", name="rim_n"),
            c.box([0, 8, 14], [16, 12, 16], "#body", name="rim_s"),
            c.box([0, 8, 2], [2, 12, 14], "#body", name="rim_w"),
            c.box([14, 8, 2], [16, 12, 14], "#body", name="rim_e"),
            c.box([2, 8, 2], [14, 9, 14], "#inside", name="floor"),
        ],
    })

    ainside = mod("%s/algae_inside" % TEXDIR)
    for name, tex in (("algae_bioreactor", "algae_body"), ("compressed_algae_bioreactor", "compressed_algae_body")):
        body = mod("%s/%s" % (TEXDIR, tex))
        write_model("block/fluids2/" + name, child_model(KETTLE, {
            "body": body, "particle": body, "inside": ainside, "rim": BRONZE_SHEET, "band": BRONZE_SHEET}))
    hbody = mod("%s/hydrolyzer_body" % TEXDIR)
    write_model("block/fluids2/hydrolyzer", child_model(KETTLE, {
        "body": hbody, "particle": hbody, "inside": mod("%s/hydrolyzer_inside" % TEXDIR), "rim": BRONZE_SHEET,
        "band": BRONZE_SHEET}))


def blockstates():
    for b in DIG_SINGLE + DIG_MASTERS + OSMOSIS + ALGAE + HYDROLYZER + FERTIGATION + SEPTIC:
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
    bronze_plates = c.tag("createevenmorerecipes:gated/plates/bronze")
    bronze_gear = c.tag("createevenmorerecipes:gated/gears/bronze")
    rivets = item(mod("bronze_rivets"))
    out = {
        "fertigation_manifold": shaped("fertigation_manifold", ["PXP", "TCT", "PPP"], {
            "P": PLATES_CAST, "X": pipe, "T": THERMAL, "C": item(mod("cast_iron_casing"))}),
        "septic_inlet": shaped("septic_inlet", ["PHP", "TCT", "PPP"], {
            "P": PLATES_CAST, "H": item("minecraft:hopper"), "T": THERMAL, "C": item(mod("cast_iron_casing"))}),
        "algae_bioreactor": shaped("algae_bioreactor", ["PTP", "GCG", "PRP"], {
            "P": bronze_plates, "T": THERMAL, "G": item("minecraft:glass"), "C": item("minecraft:cauldron"), "R": rivets}),
        "compressed_algae_bioreactor": shaped("compressed_algae_bioreactor", ["GMG", "SXS", "RSR"], {
            "S": item(mod("bronze_sheet_block")), "X": item(mod("algae_bioreactor")), "M": THERMAL, "G": bronze_gear,
            "R": rivets}),
        "hydrolyzer": shaped("hydrolyzer", ["PTP", "XCX", "PWP"], {
            "P": bronze_plates, "T": THERMAL, "X": pipe, "C": item("minecraft:cauldron"), "W": item("create:whisk")}),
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
ALGAE_RECIPES = [
    ("pond_algae", 1200, [fluid_in("minecraft:water", 250), fluid_in(mod("carbon_dioxide"), 100)],
     [fluid_out("algae_slurry", 100)]),
    ("fed_algae", 1200, [fluid_in("minecraft:water", 250), fluid_in(mod("carbon_dioxide"), 100),
                         fluid_in(mod("npk_solution"), 10)], [fluid_out("algae_slurry", 200)]),
]


def biochar(chance):
    return {"id": mod("biochar"), "count": 1, "chance": chance}


ENZYME = fluid_in(mod("enzyme_solution"), 100)
WATER_250 = fluid_in("minecraft:water", 250)
# name, time, ingredients, results (4 of a crop -> Glucose Solution; roughage leaves a little Biochar)
HYDROLYZING = [
    ("potato", 600, [item("minecraft:potato")] * 4 + [ENZYME, WATER_250], [fluid_out("glucose_solution", 500)]),
    ("wheat", 600, [item("minecraft:wheat")] * 4 + [ENZYME, WATER_250],
     [fluid_out("glucose_solution", 400), biochar(0.25)]),
    ("sugar_cane", 600, [item("minecraft:sugar_cane")] * 4 + [ENZYME, WATER_250],
     [fluid_out("glucose_solution", 300), biochar(0.25)]),
    ("bamboo", 600, [item("minecraft:bamboo")] * 4 + [ENZYME, WATER_250],
     [fluid_out("glucose_solution", 150), biochar(0.5)]),
    ("dried_kelp", 600, [item("minecraft:dried_kelp")] * 4 + [ENZYME, WATER_250],
     [fluid_out("glucose_solution", 200), biochar(0.25)]),
    ("cellulose_pulp", 600, [fluid_in(mod("cellulose_pulp"), 500), ENZYME], [fluid_out("glucose_solution", 500)]),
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
    c.write_recipes("algae_growing", "algae_growing", ALGAE_RECIPES)
    c.write_recipes("hydrolyzing", "hydrolyzing", HYDROLYZING, heated=True)


def tags():
    c.append_pickaxe(DIG_SINGLE + DIG_MASTERS + DIG_LANES + OSMOSIS + ALGAE + HYDROLYZER + FERTIGATION + SEPTIC)
    c.append_non_movable(DIG_SINGLE + OSMOSIS + ALGAE + HYDROLYZER + FERTIGATION + SEPTIC)
    c.write_json(c.MODID_DATA / "tags/item/septic_waste.json", {"values": SEPTIC_WASTE})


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
    L.block("algae_bioreactor", "Algae Bioreactor")
    L.block("compressed_algae_bioreactor", "Compressed Algae Bioreactor")
    L.block("hydrolyzer", "Hydrolyzer")
    L.tip("block", "algae_bioreactor",
          "A glass-sided bronze tank that grows Algae Slurry from Water and Carbon Dioxide. It needs no shaft and no heat, only light.",
          ("When lit", "Light means open sky by day, or a neighbouring block with light level _12_ or more (a lit Discharge Lamp, Glowstone, Sea Lantern or Shroomlight). A run takes 60 s."))
    L.tip("block", "compressed_algae_bioreactor",
          "An Algae Bioreactor that grows 4 times as fast, with 16 bucket tanks.",
          ("When lit", "Needs the same light as the plain one."))
    L.tip("block", "hydrolyzer",
          "A bronze vat that breaks crops and Cellulose Pulp down into Glucose Solution with an Enzyme Solution. It needs a burner below.",
          ("When powered from the top", "Runs at _16 RPM_ or more (8 SU per RPM); a run takes 30 s at 64 RPM."))
    L.block("fertigation_manifold", "Fertigation Manifold")
    L.block("septic_inlet", "Septic Inlet")
    L.tip("block", "fertigation_manifold",
          "A cast iron header that feeds a field from above: NPK Solution bone-meals crops, Soil Conditioner soaks the farmland.",
          ("When fed NPK Solution or Soil Conditioner", "Once a second it treats up to _25_ crops on moist farmland (5 mB each, NPK: a _10%%_ bone meal pulse). It reaches _3_ blocks, or the radius of a wet, turning _Irrigation Pump_ directly below it."))
    L.tip("block", "septic_inlet",
          "A cast iron funnel that digests waste into Sewage: 250 mB for each Rotten Flesh, Spider Eye, Fermented Spider Eye, Poisonous Potato or Rich Compost.",
          ("When fed by hoppers, funnels, belts or a click", "Stops taking waste when its _4000 mB_ tank is full. Pipes take the Sewage out."))
    L["createevenmorerecipes.fertigation.pump_dry"] = "The Irrigation Pump below is dry"
    L["createevenmorerecipes.fertigation.reach"] = "Reach %s blocks, treating %s of %s crops"
    L["createevenmorerecipes.fluids.sprayer.bee_safe"] = "Bee safe: Pesticide spares bees"
    L["createevenmorerecipes.fluids.sprayer.bee_unsafe"] = "Not bee safe: Pesticide kills bees"
    L.info("fertigation_manifold", "Holds 4000 mB of NPK Solution or Soil Conditioner. Each second it treats up to 25 crops on "
                                   "farmland with some moisture in reach (3 blocks, or the radius of a wet, turning Irrigation Pump "
                                   "directly below): NPK Solution gives each a 10%% chance of a bone meal pulse, Soil Conditioner "
                                   "soaks the farmland. 5 mB per crop treated.")
    L.info("septic_inlet", "Waste items (Rotten Flesh, Spider Eye, Fermented Spider Eye, Poisonous Potato, Rich Compost) put in by "
                           "hopper, funnel, belt or a click become 250 mB of Sewage each in a 4000 mB drain-only tank. Nature does "
                           "not produce Sewage; this does.")
    L.info("agro_sprayer", "The Liquid Sprayer takes four Agro fluids: NPK Solution (50 mB, bone meal on a 3x3), Growth Hormone "
                           "(100 mB, two bone meals on a 5x5), Herbicide (50 mB, clears grass, ferns, flowers, saplings and dead "
                           "bushes from a 5x5, crops stay) and Pesticide (100 mB, 6 magic damage to spiders, silverfish and "
                           "endermites in a 5x3x5 box). Pesticide spares bees: a wrench on the sprayer's back face toggles "
                           "'bee safe' (contraption sprayers are always safe).")
    L.info("agro_fuels", "Renewable fuels: Gas Turbine Biogas 5, Butanol 12, Bio Jet Fuel 14 burn ticks per mB. Combustion Engine "
                         "Bio Jet Fuel 38, Butanol 30 (Jet Fuel is 40). Heat Exchanger (Kindled) Bio Jet Fuel 28, Butanol 30 mB "
                         "per 60 ticks of work.")
    L["createevenmorerecipes.algae.needs_light"] = "Needs light"
    L["createevenmorerecipes.recipe.algae_growing"] = "Algae Growing"
    L["createevenmorerecipes.recipe.hydrolyzing"] = "Hydrolysis"
    L.info("algae_bioreactor", "Water 250 + Carbon Dioxide 100 -> 100 Algae Slurry; add 10 NPK Solution for 200. 60 s, no shaft "
                               "and no heat, but light: open sky by day, or a neighbouring block with light level 12 or more.")
    L.info("compressed_algae_bioreactor", "An Algae Bioreactor with 4 times the speed and 16 bucket tanks.")
    L.info("hydrolyzer", "4 Potatoes, Wheat, Sugar Cane, Bamboo or Dried Kelp + 100 Enzyme Solution + 250 Water -> Glucose "
                         "Solution (500 / 400 / 300 / 150 / 200 mB), leaving Biochar at times. Cellulose Pulp 500 + Enzyme 100 -> 500 "
                         "Glucose. Needs a burner below. 30 s at 64 RPM.")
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
    print("Agro X4: %d blocks, %d digesting, %d osmosis, %d algae, %d hydrolyzing recipes"
          % (len(DIG_SINGLE + DIG_MASTERS + OSMOSIS + ALGAE + HYDROLYZER + FERTIGATION + SEPTIC), len(DIGESTING), len(OSMOSIS_RECIPES),
             len(ALGAE_RECIPES), len(HYDROLYZING)))


if __name__ == "__main__":
    main()
