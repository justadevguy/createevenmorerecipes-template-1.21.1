#!/usr/bin/env python3
"""Fluid Expansion II X7: the recipes of FE2 on EXISTING machine types, plus the rule checks.

Usage (repo root, stdlib only): python3 tools/fluids2/gen_fe2_recipes.py

Owns (never hand-edit; a rerun rewrites the files it owns, deletes stale ones listed in fe2_recipes_manifest.txt):
recipes of EXISTING types under `recipe/<type>/fluids2/` (other stage generators write other files in the same dirs).

Checks (exit 1): every item id of this mod used by a recipe has an item model; every fluid id is a vanilla fluid or has a
fluid_type lang key; no recipe outputs a metal item or molten metal; only Bulk Fluxing eats Blazesteel; no loop
between two FE2 fluids (a fluid reachable from itself through single recipes of this generator).
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/fluids2"))
import fe2_drinks  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
RECIPES = DATA / "recipe"
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
MOD = "createevenmorerecipes"
SUB = "fluids2"


DYES = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
        "blue", "brown", "green", "red", "black"]


def m(n):
    return "%s:%s" % (MOD, n)


def fl(fid, amount):
    return {"type": "neoforge:single", "fluid": fid, "amount": amount}


def it(iid, n=1):
    return [{"item": iid}] * n


def tg(tag):
    return {"tag": tag}


def fr(fid, amount):
    return {"id": fid, "amount": amount}


def ir(iid, count=1, chance=None):
    r = {"id": iid}
    if count != 1:
        r["count"] = count
    if chance is not None:
        r["chance"] = chance
    return r


WANTED = {}


def put(rtype, name, data):
    path = RECIPES / rtype / SUB / (name + ".json")
    assert path not in WANTED, path
    WANTED[path] = data


def proc(rtype, name, ingredients, results, time=None, heat=None, **extra):
    r = {"type": rtype if ":" in rtype else "%s:%s" % (MOD, rtype)}
    r.update(extra)
    if heat:
        r["heat_requirement"] = heat
    r["ingredients"] = ingredients
    r["results"] = results
    if time:
        r["processing_time"] = time
    put(rtype.split(":")[-1], name, r)


ZEOLITE = {"item": m("zeolite_catalyst")}


def column(name, fluid_in, outs, items=(), heat="heated", **extra):
    """Distilling Column, 1000 mB in; outs = (fluid, mB, level)."""
    results = [fr(m(f), a) for f, a, _ in outs] + list(items)
    kw = dict(extra)
    kw["levels"] = [lv for _, _, lv in outs]
    proc("distilling", name, [fl(fluid_in, 1000)], results, 200, heat, **kw)


# ---- Line 1 Brewery / Cellar -----------------------------------------------------------------------------------------
def brewery():
    for fluid, item in fe2_drinks.DRINK_ITEMS.items():
        bottle, container = item
        # Spout fills a container with 250 mB (the Beverage Tap serves the same amount)
        proc("create:filling", fluid + "_" + bottle.split(":")[-1],
             it(container) + [fl(m(fluid), 250)], [ir(m(bottle))])
    # the yeast culture every fermentation needs (1 per 1000 mB)
    proc("fermenting", "yeast_culture", it("minecraft:sugar", 2) + [fl("minecraft:water", 1000)],
         [fr(m("yeast_culture"), 1000)], 1200)
    proc("fermenting", "beer", [fl(m("wort"), 1000), fl(m("yeast_culture"), 100)],
         [fr(m("beer"), 800), fr(m("carbon_dioxide"), 100)], 1800)
    proc("fermenting", "berry_wine", [fl(m("berry_juice"), 1000), fl(m("yeast_culture"), 100)],
         [fr(m("berry_wine"), 800), fr(m("carbon_dioxide"), 100)], 2400)
    proc("fermenting", "glow_wine", [fl(m("glow_berry_juice"), 1000), fl(m("yeast_culture"), 100)],
         [fr(m("glow_wine"), 800), fr(m("carbon_dioxide"), 100)], 2400)
    proc("fermenting", "ethanol_from_molasses", [fl(m("molasses"), 500), fl(m("yeast_culture"), 100)],
         [fr(m("ethanol"), 400), fr(m("carbon_dioxide"), 150)], 2400)
    # Molasses: the second centrifuge stage of the sugar syrup
    proc("centrifuging", "molasses_from_sugar_syrup", [fl(m("sugar_syrup"), 1000)],
         [fr(m("molasses"), 400), ir("minecraft:sugar", 2)], 200)
    # Pot Still: beer gives a little ethanol (the whiskey / vodka base); Vodka is charcoal filtered
    proc("pot_distilling", "ethanol_from_beer", [fl(m("beer"), 1000)], [fr(m("ethanol"), 250)], 300, "heated")
    proc("create:mixing", "vodka", [fl(m("ethanol"), 500), fl(m("distilled_water"), 500)] + it(m("biochar")),
         [fr(m("vodka"), 1000)])
    proc("create:mixing", "starch_slurry", it("minecraft:potato", 4) + [fl("minecraft:water", 1000)],
         [fr(m("starch_slurry"), 1000)])


# ---- Line 2 Polymers & Resins ----------------------------------------------------------------------------------------
def polymers():
    proc("reacting", "styrene", [fl(m("benzene"), 500), fl(m("ethylene"), 500)], [fr(m("styrene"), 500)], 200,
         "superheated", catalyst=ZEOLITE)
    proc("polymerizing", "polystyrene", [fl(m("styrene"), 1000)], [ir(m("polystyrene_pellets"), 4)], 200, "heated")
    proc("steam_cracking", "butadiene_from_naphtha", [fl(m("naphtha"), 1000), fl(m("distilled_water"), 250)],
         [fr(m("butadiene"), 200), fr(m("ethylene"), 250)], 200, "superheated")
    proc("reacting", "acrylic_monomer", [fl(m("propylene"), 500), fl(m("oxygen"), 500)], [fr(m("acrylic_monomer"), 500)],
         200, "superheated", catalyst=ZEOLITE)
    proc("polymerizing", "acrylic_sheet", [fl(m("acrylic_monomer"), 500)], [ir(m("acrylic_sheet"), 2)], 200, "heated")
    proc("reacting", "nylon_melt", [fl(m("butadiene"), 500), fl(m("ammonia"), 500)], [fr(m("nylon_melt"), 500)], 200,
         "heated")
    proc("reacting", "polyester_melt", [fl(m("ethylene_glycol"), 500), fl(m("benzene"), 250)],
         [fr(m("polyester_melt"), 500)], 200, "heated")
    proc("crucible_smelting", "polyethylene_melt", it(m("polyethylene_pellets"), 4), [fr(m("polyethylene_melt"), 1000)],
         100, "heated")
    proc("crucible_smelting", "polystyrene_melt", it(m("polystyrene_pellets"), 4), [fr(m("polystyrene_melt"), 1000)],
         100, "heated")
    proc("crucible_smelting", "pvc_melt", it(m("pvc_resin"), 2) + [], [fr(m("pvc_melt"), 500)], 100, "heated")
    proc("reacting", "plasticizer", [fl(m("phenol"), 250), fl(m("plant_oil"), 250)], [fr(m("plasticizer"), 500)], 200,
         "heated")
    proc("reacting", "epoxy_resin", [fl(m("phenol"), 250), fl(m("chlorine"), 250), fl(m("glycerin"), 250)],
         [fr(m("epoxy_resin"), 500)], 200, "heated")
    proc("reacting", "epoxy_hardener", [fl(m("ammonia"), 250), fl(m("ethylene"), 250)], [fr(m("epoxy_hardener"), 500)],
         200, "heated")
    proc("reacting", "methyl_chloride", [fl(m("methanol"), 500), fl(m("hydrochloric_acid"), 500)],
         [fr(m("methyl_chloride"), 500)], 200, "heated")
    proc("reacting", "silicone_oil", [fl(m("methyl_chloride"), 500)] + it(m("quartz_grit"), 2),
         [fr(m("silicone_oil"), 500)], 200, "superheated")
    proc("create:mixing", "pu_foam_mix", [fl(m("glycerin"), 250), fl(m("plasticizer"), 250)] + it(m("soap")),
         [fr(m("pu_foam_mix"), 500)])


# ---- Line 3 Paints & Finishes, Line 7 Solvents -----------------------------------------------------------------------
def paints_and_solvents():
    proc("create:mixing", "primer", [fl(m("varnish"), 500), fl(m("whitewash"), 250)] + it("minecraft:bone_meal", 2),
         [fr(m("primer"), 750)])
    proc("create:mixing", "clear_lacquer", [fl(m("turpentine"), 500), fl(m("thinner"), 250)] + it(m("rosin")),
         [fr(m("clear_lacquer"), 750)])
    for c in DYES:
        proc("create:mixing", c + "_paint", [fl(m("primer"), 250), fl(m("thinner"), 250), {"item": "minecraft:%s_dye" % c}],
             [fr(m(c + "_paint"), 500)])
    proc("create:mixing", "thinner", [fl(m("acetone"), 500), fl(m("ethyl_acetate"), 500)], [fr(m("thinner"), 1000)])
    proc("reacting", "isopropanol", [fl(m("propylene"), 500), fl("minecraft:water", 500)], [fr(m("isopropanol"), 500)],
         200, "heated", catalyst=ZEOLITE)
    proc("reacting", "acetone", [fl(m("isopropanol"), 1000)], [fr(m("acetone"), 750), fr(m("crude_hydrogen"), 250)], 200,
         "superheated", catalyst=ZEOLITE)
    proc("reacting", "diethyl_ether", [fl(m("ethanol"), 1000), fl(m("sulfuric_acid"), 250)], [fr(m("diethyl_ether"), 500)],
         200, "heated")
    proc("reacting", "ethyl_acetate", [fl(m("ethanol"), 500), fl(m("acetic_acid"), 500)], [fr(m("ethyl_acetate"), 750)],
         200, "heated")
    column("naphtha_hexane", m("naphtha"), [("hexane", 300, 4), ("petroleum_gas", 150, 8)])
    proc("reacting", "ethylene_glycol", [fl(m("ethylene"), 500), fl(m("oxygen"), 250), fl("minecraft:water", 500)],
         [fr(m("ethylene_glycol"), 500)], 200, "heated", catalyst=ZEOLITE)
    proc("create:mixing", "antifreeze", [fl(m("ethylene_glycol"), 500), fl("minecraft:water", 500)],
         [fr(m("antifreeze"), 1000)])
    proc("create:mixing", "degreaser", [fl(m("lye"), 250), fl(m("hexane"), 250)] + it(m("soap")),
         [fr(m("degreaser"), 500)])


# ---- Line 4 Construction ---------------------------------------------------------------------------------------------
def construction():
    proc("create:mixing", "lime_water", it("minecraft:calcite") + [fl("minecraft:water", 500)],
         [fr(m("lime_water"), 500)], None, "heated")
    proc("create:mixing", "quicklime_slurry", it("minecraft:calcite", 2) + [fl("minecraft:water", 500)],
         [fr(m("quicklime_slurry"), 500)], None, "heated")
    proc("create:mixing", "plaster", [fl(m("quicklime_slurry"), 500)] + [tg("c:sands")] * 2 + it(m("gypsum")),
         [fr(m("plaster"), 1000)])
    proc("create:mixing", "cement_slurry", it(m("cement")) + [tg("c:sands"), fl("minecraft:water", 500)],
         [fr(m("cement_slurry"), 500)])
    proc("create:mixing", "grout", it(m("cement")) + [tg("c:sands"), fl(m("latex"), 250)], [fr(m("grout"), 500)])
    proc("create:mixing", "waterproof_sealant", [fl(m("bitumen"), 500), fl(m("silicone_oil"), 250)],
         [fr(m("waterproof_sealant"), 750)])
    proc("create:mixing", "fireproofing_compound", it(m("gypsum"), 2) + [fl(m("phosphoric_acid"), 250)],
         [fr(m("fireproofing_compound"), 500)])
    proc("create:mixing", "whitewash", it(m("salt")) + [fl(m("lime_water"), 500)], [fr(m("whitewash"), 500)])
    proc("create:mixing", "dust_suppressant", [fl(m("glycerin"), 250), fl("minecraft:water", 750)] + it(m("soap")),
         [fr(m("dust_suppressant"), 1000)])
    proc("create:mixing", "acid_wash", [fl(m("phosphoric_acid"), 250), fl(m("hydrochloric_acid"), 250)],
         [fr(m("acid_wash"), 500)])


# ---- Line 5 Agrochemistry (the Digester / Osmosis lines belong to X4) ---------------------------------------------------
def agro():
    proc("reacting", "phosphoric_acid_from_guano", it(m("guano"), 2) + [fl(m("sulfuric_acid"), 250)],
         [fr(m("phosphoric_acid"), 250), ir(m("gypsum"))], 200, "heated")
    proc("reacting", "phosphoric_acid_from_bone_meal", it("minecraft:bone_meal", 2) + [fl(m("sulfuric_acid"), 250)],
         [fr(m("phosphoric_acid"), 100), ir(m("gypsum"))], 200, "heated")
    proc("reacting", "urea_solution", [fl(m("ammonia"), 500), fl(m("carbon_dioxide"), 500)],
         [fr(m("urea_solution"), 500)], 200, "heated")
    # A Basin: the Lye Leacher turns the same Wood Ash and water into Lye.
    proc("create:mixing", "potash_brine", it(m("wood_ash")) + [fl("minecraft:water", 250)],
         [fr(m("potash_brine"), 250)], 200)
    proc("reacting", "ammonium_sulfate_solution", [fl(m("ammonia"), 500), fl(m("sulfuric_acid"), 250)],
         [fr(m("ammonium_sulfate_solution"), 750)], 200)
    proc("reacting", "npk_solution",
         [fl(m("urea_solution"), 500), fl(m("phosphoric_acid"), 500), fl(m("potash_brine"), 500)],
         [fr(m("npk_solution"), 1500)], 200)
    proc("create:mixing", "soil_conditioner", [fl(m("digestate"), 500), fl(m("lime_water"), 500)],
         [fr(m("soil_conditioner"), 1000)])
    proc("reacting", "growth_hormone", [fl(m("plant_oil"), 250), fl(m("ammonia"), 250)] + it(m("biochar")),
         [fr(m("growth_hormone"), 500)], 200, "heated")
    proc("reacting", "pesticide", [fl(m("chlorine"), 250), fl(m("benzene"), 250)], [fr(m("pesticide"), 500)], 200, "heated")
    proc("reacting", "herbicide", [fl(m("phenol"), 250), fl(m("chlorine"), 250)], [fr(m("herbicide"), 500)], 200,
         "heated")
    proc("create:mixing", "manure_slurry", it(m("rich_compost"), 2) + [fl("minecraft:water", 1000)],
         [fr(m("manure_slurry"), 1000)])
    proc("create:mixing", "sewage", [fl(m("manure_slurry"), 500), fl("minecraft:water", 500)] + it(m("soap")),
         [fr(m("sewage"), 1000)])
    proc("create:mixing", "greywater", [fl("minecraft:water", 750)] + it(m("soap")), [fr(m("greywater"), 750)])
    proc("create:mixing", "brackish_water", [fl(m("seawater"), 500), fl("minecraft:water", 500)],
         [fr(m("brackish_water"), 1000)])


# ---- Line 6 Biorefinery (Hydrolyzer / Algae Bioreactor are X4) -----------------------------------------------------------
def biorefinery():
    proc("create:mixing", "cellulose_pulp", it(m("wood_pulp"), 4) + [fl("minecraft:water", 1000)],
         [fr(m("cellulose_pulp"), 1000)])
    proc("create:mixing", "lignin_liquor", it(m("wood_pulp"), 2) + [fl(m("lye"), 250)], [fr(m("lignin_liquor"), 500)], None,
         "heated")
    proc("fermenting", "butanol", [fl(m("glucose_solution"), 1000), fl(m("yeast_culture"), 100)],
         [fr(m("butanol"), 400), fr(m("carbon_dioxide"), 200)], 2400)
    proc("fermenting", "enzyme_solution", it("minecraft:brown_mushroom", 2) + [fl(m("yeast_culture"), 250), fl("minecraft:water", 250)],
         [fr(m("enzyme_solution"), 500)], 1800)
    proc("centrifuging", "algae_oil", [fl(m("algae_slurry"), 1000)],
         [fr(m("algae_oil"), 250), fr("minecraft:water", 700)], 200)
    proc("hydrotreating", "bio_jet_fuel", [fl(m("algae_oil"), 500), fl(m("crude_hydrogen"), 500)],
         [fr(m("bio_jet_fuel"), 500)], 200, "superheated", catalyst=ZEOLITE)


# ---- X5 fluids on existing machines (Propellants, Nether, Pharmacy, Mining, Rocket-ready oxidisers) ------------------------
def x5_fluids():
    mix = "create:mixing"
    proc(mix, "saline_solution", it(m("salt")) + [fl(m("distilled_water"), 500)], [fr(m("saline_solution"), 500)])
    proc(mix, "antiseptic_isopropanol", [fl(m("isopropanol"), 250), fl("minecraft:water", 750)], [fr(m("antiseptic"), 1000)])
    proc(mix, "antiseptic_vodka", [fl(m("vodka"), 250), fl("minecraft:water", 750)], [fr(m("antiseptic"), 1000)])
    proc(mix, "liquid_light", it("minecraft:glowstone_dust") + [fl(m("acetic_acid"), 250)], [fr(m("liquid_light"), 250)])
    proc(mix, "nether_brine", it("minecraft:netherrack") + [fl(m("lye"), 250), fl("minecraft:water", 250)],
         [fr(m("nether_brine"), 500)])
    proc(mix, "napalm", it(m("soap")) + it(m("rubber")) + [fl(m("gasoline"), 500)], [fr(m("napalm"), 500)], None, "heated")
    proc(mix, "greek_fire", it(m("sulfur")) + it(m("rosin")) + [fl(m("naphtha"), 500)], [fr(m("greek_fire"), 500)], None,
         "heated")
    proc(mix, "flare_mix", it(m("rosin")) + it(m("sulfur")) + [fl(m("rocket_kerosene"), 250)], [fr(m("flare_mix"), 500)])
    proc(mix, "smoke_mix", it(m("rosin")) + [fl(m("potash_brine"), 250)], [fr(m("smoke_mix"), 500)])
    proc(mix, "bentonite_slurry", it("minecraft:clay_ball", 2) + [fl("minecraft:water", 500)], [fr(m("bentonite_slurry"), 500)])
    proc(mix, "proppant_slurry", [tg("c:sands")] * 2 + [fl("minecraft:water", 500), fl(m("plant_oil"), 100)],
         [fr(m("proppant_slurry"), 500)])
    proc("reacting", "fracking_fluid",
         [fl("minecraft:water", 700), fl(m("bentonite_slurry"), 200), fl(m("acid_wash"), 100)], [fr(m("fracking_fluid"), 1000)], 100)
    proc(mix, "hydraulic_fluid", [fl(m("base_oil"), 950), fl(m("silicone_oil"), 50)], [fr(m("hydraulic_fluid"), 1000)])
    proc(mix, "synthetic_hydraulic_fluid", [fl(m("synthetic_lubricant"), 750), fl(m("ethylene_glycol"), 250)],
         [fr(m("synthetic_hydraulic_fluid"), 1000)])
    # rocket-ready oxidisers / fuels (the Rocket update consumes them)
    proc("hydrotreating", "rocket_kerosene", [fl(m("kerosene"), 1000), fl(m("crude_hydrogen"), 100)],
         [fr(m("rocket_kerosene"), 900)], 200, "superheated", catalyst=ZEOLITE)
    proc("reacting", "hydrogen_peroxide", [fl(m("crude_hydrogen"), 500), fl(m("oxygen"), 500)],
         [fr(m("hydrogen_peroxide"), 500)], 200)
    proc("reacting", "hydrazine", [fl(m("ammonia"), 500), fl(m("hydrogen_peroxide"), 500)], [fr(m("hydrazine"), 500)], 200,
         "heated")
    proc("reacting", "hypergolic_fuel", [fl(m("hydrazine"), 500), fl(m("methanol"), 500)], [fr(m("hypergolic_fuel"), 750)], 200)
    proc("reacting", "ammonium_perchlorate_slurry", [fl(m("chlorine"), 250), fl(m("ammonia"), 250), fl(m("lye"), 250)],
         [fr(m("ammonium_perchlorate_slurry"), 500)], 200, "heated")
    proc("reacting", "anfo_emulsion", it(m("ammonium_nitrate")) + [fl(m("diesel"), 500)], [fr(m("anfo_emulsion"), 500)], 200)
    # cryogenic liquids on the Cryo Chiller
    proc("chilling", "liquid_hydrogen", [fl(m("dry_hydrogen"), 2000)], [fr(m("liquid_hydrogen"), 500)], 300, cold="cryogenic")
    proc("chilling", "liquid_methane", [fl(m("natural_gas"), 2000)], [fr(m("liquid_methane"), 500)], 300, cold="cryogenic")
    proc("chilling", "liquid_helium", [fl(m("helium"), 2000)], [fr(m("liquid_helium"), 500)], 300, cold="cryogenic")
    # nether / end / experience
    proc("crucible_smelting", "magma_slurry", it("minecraft:magma_block"), [fr(m("magma_slurry"), 500)], 200, "superheated")
    proc("crucible_smelting", "liquid_experience", it("minecraft:experience_bottle"), [fr(m("liquid_experience"), 70)], 100,
         "heated")
    proc("autoclaving", "dragons_breath", [fl(m("ender_vapor"), 500)] + it("minecraft:blaze_powder"),
         [fr(m("dragons_breath"), 250)], 200, "heated")


# ---- X3 on existing machines: noble gases, neon tubes, paints on the Dip Tank -----------------------------------------------
DIP_FAMILIES = [("wool", "minecraft:wool", "minecraft:%s_wool"), ("carpet", "minecraft:wool_carpets", "minecraft:%s_carpet"),
                ("bed", "minecraft:beds", "minecraft:%s_bed"), ("banner", "minecraft:banners", "minecraft:%s_banner"),
                ("candle", "minecraft:candles", "minecraft:%s_candle"),
                ("concrete_powder", None, "minecraft:%s_concrete_powder"), ("glass", None, "minecraft:%s_stained_glass"),
                ("terracotta", None, "minecraft:%s_terracotta")]


def x3_gases_and_paints():
    # Noble Gas Column: cold gas column on the Argon bleed of liquid air
    proc("distilling", "noble_gases", [fl(m("argon"), 2000)],
         [fr(m("neon"), 150), fr(m("krypton"), 80), fr(m("xenon"), 40), fr(m("argon"), 1500)], 300, None,
         cold="cryogenic", levels=[2, 4, 6, 8])
    # Glass Tube (glassblowing) and the gas-filled tubes (Spout); a dye recipe tints a white tube
    proc("glassblowing", "glass_tube", it("minecraft:glass"), [ir(m("glass_tube"), 4)], 80, "superheated")
    proc("create:filling", "neon_tube_white", it(m("glass_tube")) + [fl(m("neon"), 100)], [ir(m("neon_tube_white"))])
    proc("create:filling", "neon_tube_krypton", it(m("glass_tube")) + [fl(m("krypton"), 100)], [ir(m("neon_tube_krypton"))])
    proc("create:filling", "neon_tube_xenon", it(m("glass_tube")) + [fl(m("xenon"), 100)], [ir(m("neon_tube_xenon"))])
    proc("create:filling", "krypton_glass", it("minecraft:glass") + [fl(m("krypton"), 250)], [ir(m("krypton_glass"))])
    for c in DYES:
        if c == "white":
            continue
        put("crafting", "neon_tube_" + c, {
            "type": "minecraft:crafting_shapeless", "category": "building",
            "ingredients": [{"item": m("neon_tube_white")}, {"item": "minecraft:%s_dye" % c}],
            "result": {"id": m("neon_tube_" + c)}})
    # Dip Tank: 250 mB of a paint recolours the item (a tag of every colour in, the colour out)
    for c in DYES:
        for fam, tag, target in DIP_FAMILIES:
            src = {"tag": tag} if tag else {"item": target % "white"}
            if tag is None and c == "white":
                continue
            proc("dipping", "paint_%s_%s" % (fam, c), [src, fl(m(c + "_paint"), 250)], [ir(target % c)], 40)


def taps():
    # Tree Tap (data-driven): the two Nether stems give their saps (a Nether wood needs no leaves, so 20 mB each).
    for wood, sap in (("crimson", "crimson_sap"), ("warped", "warped_sap")):
        put("tree_tapping", sap, {"type": "%s:tree_tapping" % MOD, "log": "#minecraft:%s_stems" % wood,
                                  "result": {"id": "%s:%s" % (MOD, sap), "amount": 20}})


def build():
    taps()
    brewery()
    polymers()
    paints_and_solvents()
    construction()
    agro()
    biorefinery()
    x5_fluids()
    x3_gases_and_paints()


# ---- checks ---------------------------------------------------------------------------------------------------------
def fluid_ids():
    lang = json.loads((ASSETS / "lang/en_us.json").read_text())
    return {k.split(".")[-1] for k in lang if k.startswith("fluid_type.%s." % MOD)}


METALS = ("ingot", "nugget", "raw_", "molten_", "_sheet", "plate")


def check():
    errors = []
    fluids = fluid_ids()
    models = {p.stem for p in (ASSETS / "models/item").glob("*.json")}
    for path, r in WANTED.items():
        text = json.dumps(r)
        rt = r["type"].split(":")[1]
        if r["type"].startswith(MOD + ":") and not (RECIPES / rt).is_dir():
            errors.append("%s: unknown recipe type %s" % (path.name, r["type"]))
        body = dict(r)
        body.pop("type")
        for chunk in json.dumps(body).split('"')[1::2]:
            if chunk.startswith(MOD + ":"):
                n = chunk.split(":")[1]
                if n in fluids or n in models or n in ("zeolite_catalyst",):
                    continue
                if n.startswith("flowing_") or n.startswith("#"):
                    continue
                errors.append("%s: unknown id %s" % (path.name, chunk))
        for res in r.get("results", []) + ([r["result"]] if "result" in r else []):
            rid = res.get("id", "")
            if any(rid.endswith(s) for s in ("_ingot", "_nugget")) or rid.startswith(m("molten_")):
                errors.append("%s: metal result %s" % (path.name, rid))
        if "blazesteel" in text and r["type"] != m("fluxing"):
            errors.append("%s: blazesteel outside Bulk Fluxing" % path.name)
    # loop check: edges input fluid -> result fluid over this generator's recipes
    edges = {}
    for r in WANTED.values():
        ins = [i["fluid"].split(":")[1] for i in r.get("ingredients", []) if isinstance(i, dict) and "fluid" in i]
        outs = [o["id"].split(":")[1] for o in r.get("results", []) if "amount" in o]
        for a in ins:
            for b in outs:
                if a != b:
                    edges.setdefault(a, set()).add(b)
    for start in list(edges):
        seen, stack = set(), list(edges[start])
        while stack:
            n = stack.pop()
            if n == start:
                errors.append("fluid loop through " + start)
                break
            if n in seen:
                continue
            seen.add(n)
            stack.extend(edges.get(n, ()))
    return errors


MANIFEST = ROOT / "tools/fluids2/fe2_recipes_manifest.txt"


def write():
    # only files this generator wrote earlier may be deleted (other stages write into the same fluids2/ dirs)
    old = MANIFEST.read_text().split() if MANIFEST.exists() else []
    for rel in old:
        f = ROOT / rel
        if f not in WANTED and f.exists():
            f.unlink()
            if not any(f.parent.iterdir()):
                f.parent.rmdir()
    MANIFEST.write_text("\n".join(sorted(str(p.relative_to(ROOT)) for p in WANTED)) + "\n")
    for path, data in WANTED.items():
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(data, indent=2) + "\n")


if __name__ == "__main__":
    build()
    errs = check()
    if errs:
        for e in sorted(set(errs)):
            print("ERROR", e)
        sys.exit(1)
    write()
    print("%d recipes" % len(WANTED))
