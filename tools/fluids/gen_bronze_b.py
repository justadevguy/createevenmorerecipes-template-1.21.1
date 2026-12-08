#!/usr/bin/env python3
"""Generates the Fluid Expansion F3b assets and data: the Bronze machines B5-B8 (Settling Tank, Inline Fluid Mixer,
Dip Tank, Vulcanizer). Never hand-edit the output.

Usage (from the repo root): python3 tools/fluids/gen_bronze_b.py

Writes (all under src/main/resources/):
- assets/createevenmorerecipes/models/block/<id>/block.json for the four machines, built from Create's fluid tank
  window model (Settling Tank) and boxes in the Bronze textures that already exist (bronze_casing, bronze_sheet_block,
  bronze_fluid_tank/*); models/item/<id>.json; blockstates/<id>.json (Mixer by `axis`, Dip Tank by `facing`);
  data/.../loot_table/blocks/<id>.json
- data/createevenmorerecipes/tags/fluid/pickling_acids.json
- data/createevenmorerecipes/recipe/{settling,blending,dipping,vulcanizing}/ and recipe/crafting/fluids/<machine>.json
  (the spec's recipes of these four types; the pickling recipes are one per copper input). F8's generator takes these dirs
  over later, so keep them exactly as specced.
Needs only the standard library (no textures are written: the Bronze ones are reused).
"""

import json
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, CREATE_JARS, MOD, ROOT, box, write_model  # noqa: E402

DATA = ROOT / "src/main/resources/data" / MOD
TEX = {
    "casing": "%s:block/infrastructure/bronze_casing" % MOD,
    "sheet": "%s:block/bronze_sheet_block" % MOD,
    "tank": "%s:block/bronze_fluid_tank/fluid_tank" % MOD,
    "top": "%s:block/bronze_fluid_tank/fluid_tank_top" % MOD,
    "window": "%s:block/bronze_fluid_tank/fluid_tank_window" % MOD,
    "inner": "%s:block/bronze_fluid_tank/fluid_tank_inner" % MOD,
    "window_single": "%s:block/bronze_fluid_tank/fluid_tank_window_single" % MOD,
}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


def block_model(block_id, elements, textures, cutout=False):
    model = {"parent": "minecraft:block/block", "textures": {**textures, "particle": textures["particle"]},
             "elements": elements}
    if cutout:
        model["render_type"] = "minecraft:cutout_mipped"
    write_model("block/%s/block" % block_id, model)


def finish(block_id, variants):
    write_json(ASSETS / "blockstates" / (block_id + ".json"), {"variants": variants})
    write_json(ASSETS / "models/item" / (block_id + ".json"), {"parent": "%s:block/%s/block" % (MOD, block_id)})
    write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot(block_id))


def single(block_id):
    return {"": {"model": "%s:block/%s/block" % (MOD, block_id)}}


def create_model_elements(path):
    with zipfile.ZipFile(CREATE_JARS[-1]) as z, z.open("assets/create/models/block/%s.json" % path) as f:
        return json.load(f)["elements"]


# ---- Settling Tank --------------------------------------------------------------------------------------------------

def settling_tank():
    elements = create_model_elements("fluid_tank/block_single_window")
    # Two spigots poke out of the front and the back (the output tanks' side), and a bronze band rings the middle.
    elements.append(box([6, 3, -2], [10, 6, 0], "#sheet", name="spigot_front"))
    elements.append(box([6, 3, 16], [10, 6, 18], "#sheet", name="spigot_back"))
    elements.append(box([7, 5, -3], [9, 6, -2], "#sheet", name="spigot_front_lip"))
    elements.append(box([7, 5, 18], [9, 6, 19], "#sheet", name="spigot_back_lip"))
    textures = {"0": TEX["top"], "1": TEX["tank"], "3": TEX["window"], "4": TEX["inner"], "5": TEX["window_single"],
                "sheet": TEX["sheet"], "particle": TEX["tank"]}
    block_model("settling_tank", elements, textures, cutout=True)
    finish("settling_tank", single("settling_tank"))


# ---- Inline Fluid Mixer ---------------------------------------------------------------------------------------------

def inline_fluid_mixer():
    e = [
        box([4, 0, 4], [12, 16, 12], "#sheet", name="body"),
        # Inlet end (negative axis end, bottom for axis y): a wide flange. Outlet end (top): a thinner collar.
        box([2.5, 0, 2.5], [13.5, 2, 13.5], "#casing", name="inlet_flange"),
        box([3, 14, 3], [13, 16, 13], "#casing", name="outlet_flange"),
        box([5.5, 15, 5.5], [10.5, 16.2, 10.5], "#tank", name="outlet_lip"),
        # The four side inlets, each a stub with a collar.
        box([0, 5.5, 5.5], [4, 10.5, 10.5], "#sheet", name="inlet_west"),
        box([12, 5.5, 5.5], [16, 10.5, 10.5], "#sheet", name="inlet_east"),
        box([5.5, 5.5, 0], [10.5, 10.5, 4], "#sheet", name="inlet_north"),
        box([5.5, 5.5, 12], [10.5, 10.5, 16], "#sheet", name="inlet_south"),
        box([0, 5, 5], [1.5, 11, 11], "#casing", name="collar_west"),
        box([14.5, 5, 5], [16, 11, 11], "#casing", name="collar_east"),
        box([5, 5, 0], [11, 11, 1.5], "#casing", name="collar_north"),
        box([5, 5, 14.5], [11, 11, 16], "#casing", name="collar_south"),
        # A whisk-hub band around the middle.
        box([3, 6.5, 3], [13, 9.5, 13], "#casing", name="mixing_band"),
    ]
    textures = {"sheet": TEX["sheet"], "casing": TEX["casing"], "tank": TEX["tank"], "particle": TEX["sheet"]}
    block_model("inline_fluid_mixer", e, textures)
    mid = "%s:block/inline_fluid_mixer/block" % MOD
    finish("inline_fluid_mixer", {
        "axis=y": {"model": mid},
        "axis=z": {"model": mid, "x": 90},
        "axis=x": {"model": mid, "x": 90, "y": 90},
    })


# ---- Dip Tank -------------------------------------------------------------------------------------------------------

def dip_tank():
    e = [
        box([0, 0, 0], [16, 5, 16], "#casing", name="base"),
        box([0, 5, 0], [16, 15, 2], "#tank", name="wall_n"),
        box([0, 5, 14], [16, 15, 16], "#tank", name="wall_s"),
        box([0, 5, 2], [2, 15, 14], "#tank", name="wall_w"),
        box([14, 5, 2], [16, 15, 14], "#tank", name="wall_e"),
        box([0, 14, 0], [16, 15.5, 16], "#sheet", faces=("up",), name="rim_cap"),
        # The exit chute on the facing (north) side: a trough through the wall.
        box([4, 4, -3], [12, 6, 2], "#sheet", name="chute_floor"),
        box([4, 6, -3], [5.5, 9, 2], "#sheet", name="chute_wall_w"),
        box([10.5, 6, -3], [12, 9, 2], "#sheet", name="chute_wall_e"),
        # A little arm that holds the dunking rack.
        box([13, 15, 13], [15, 18, 15], "#sheet", name="rack_post"),
    ]
    textures = {"casing": TEX["casing"], "tank": TEX["tank"], "sheet": TEX["sheet"], "particle": TEX["casing"]}
    block_model("dip_tank", e, textures)
    mid = "%s:block/dip_tank/block" % MOD
    finish("dip_tank", {
        "facing=north": {"model": mid},
        "facing=east": {"model": mid, "y": 90},
        "facing=south": {"model": mid, "y": 180},
        "facing=west": {"model": mid, "y": 270},
    })


# ---- Vulcanizer -----------------------------------------------------------------------------------------------------

def vulcanizer():
    e = [
        box([0, 0, 0], [16, 3, 16], "#casing", name="base"),
        # An open-topped pressure vessel (the pool of latex shows from above) with a bolted flange.
        box([1, 3, 1], [15, 12, 3], "#tank", name="wall_n"),
        box([1, 3, 13], [15, 12, 15], "#tank", name="wall_s"),
        box([1, 3, 3], [3, 12, 13], "#tank", name="wall_w"),
        box([13, 3, 3], [15, 12, 13], "#tank", name="wall_e"),
        box([3, 3, 3], [13, 4, 13], "#sheet", faces=("up",), name="floor"),
        box([0, 12, 0], [16, 14, 16], "#casing", faces=("north", "east", "south", "west", "down"), name="flange"),
        box([0, 12, 0], [16, 14, 3], "#casing", faces=("up",), name="flange_top_n"),
        box([0, 12, 13], [16, 14, 16], "#casing", faces=("up",), name="flange_top_s"),
        box([0, 12, 3], [3, 14, 13], "#casing", faces=("up",), name="flange_top_w"),
        box([13, 12, 3], [16, 14, 13], "#casing", faces=("up",), name="flange_top_e"),
        # A pressure gauge / relief stack on a corner and a feed pipe on the lid edge.
        box([12, 14, 12], [15, 16, 15], "#sheet", name="relief_stack"),
        box([1, 14, 1], [4, 15, 4], "#sheet", name="gauge_post"),
    ]
    textures = {"casing": TEX["casing"], "tank": TEX["tank"], "sheet": TEX["sheet"], "particle": TEX["casing"]}
    block_model("vulcanizer", e, textures)
    finish("vulcanizer", single("vulcanizer"))


# ---- Data -----------------------------------------------------------------------------------------------------------

def fluid(fid, amount):
    return {"type": "neoforge:single", "fluid": fid, "amount": amount}


def fluid_tag(tag, amount):
    return {"type": "neoforge:tag", "tag": tag, "amount": amount}


def item(iid):
    return {"item": iid}


def tag(tid):
    return {"tag": tid}


def fres(fid, amount):
    return {"id": fid, "amount": amount}


def ires(iid, count=1):
    return {"id": iid} if count == 1 else {"id": iid, "count": count}


def recipe(rtype, name, ingredients, results, time=None, heat=None):
    r = {"type": "%s:%s" % (MOD, rtype)}
    if heat:
        r["heat_requirement"] = heat
    r["ingredients"] = ingredients
    r["results"] = results
    if time:
        r["processing_time"] = time
    write_json(DATA / "recipe" / rtype / (name + ".json"), r)


def crafting(name, pattern, key):
    write_json(DATA / "recipe/crafting/fluids" / (name + ".json"), {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"count": 1, "id": "%s:%s" % (MOD, name)}})


def recipes():
    m = lambda n: "%s:%s" % (MOD, n)  # noqa: E731
    # Settling
    recipe("settling", "seawater", [fluid(m("seawater"), 1000)], [fres(m("brine"), 600), fres("minecraft:water", 400)], 600)
    recipe("settling", "crude_oil_knockout", [fluid(m("crude_oil"), 1000)],
           [fres(m("crude_oil"), 900), fres(m("brine"), 100)], 600)
    recipe("settling", "milk_cream", [fluid_tag("c:milk", 1000)], [fres(m("cream"), 250), fres("minecraft:water", 700)], 1200)
    recipe("settling", "spent_oil_sludge", [fluid(m("spent_oil"), 1000)],
           [fres(m("spent_oil"), 800), ires(m("oil_sludge"))], 1200)
    # Blending (the amounts are the ratio)
    recipe("blending", "coolant", [fluid(m("distilled_water"), 750), fluid(m("glycerin"), 250)], [fres(m("coolant"), 1000)])
    recipe("blending", "gear_oil", [fluid(m("base_oil"), 500), fluid(m("plant_oil"), 500)], [fres(m("gear_oil"), 1000)])
    # Dipping
    recipe("dipping", "rubberised_canvas", [item(m("waterproof_canvas")), fluid(m("latex"), 100)],
           [ires(m("rubberised_canvas"))], 40)
    waxed = ["", "waxed_"]
    states = ["", "exposed_", "weathered_", "oxidized_"]
    families = {"copper_block": None, "cut_copper": None, "cut_copper_stairs": None, "cut_copper_slab": None,
                "chiseled_copper": None, "copper_grate": None, "copper_bulb": None, "copper_door": None,
                "copper_trapdoor": None}
    for family in families:
        # copper_block is "copper" with a state prefix ("exposed_copper"), but the plain / waxed ones keep "_block".
        base = "copper" if family == "copper_block" else family
        plain = family
        for w in waxed:
            for s in states:
                if w == "" and s == "":
                    continue
                iid = "minecraft:" + w + (s + base if s else plain)
                recipe("dipping", "pickling_" + iid.split(":")[1], [item(iid), fluid_tag("%s:pickling_acids" % MOD, 25)],
                       [ires("minecraft:" + plain)], 40)
    write_json(DATA / "tags/fluid/pickling_acids.json", {"values": [
        m("sulfuric_acid"), m("flowing_sulfuric_acid"), m("hydrochloric_acid"), m("flowing_hydrochloric_acid")]})
    # Vulcanizing
    recipe("vulcanizing", "rubber_from_latex", [fluid(m("latex"), 250), tag("%s:sulfur" % MOD)],
           [ires(m("rubber"), 2)], 200, "heated")
    recipe("vulcanizing", "rubber_from_synthetic", [item(m("synthetic_rubber_blend")), item(m("synthetic_rubber_blend")),
                                                   tag("%s:sulfur" % MOD)], [ires(m("rubber"), 3)], 200, "heated")
    # Crafting (every Bronze machine has a Thermal Mechanism)
    mech = item(m("thermal_mechanism"))
    plates = tag("c:plates/bronze")
    crafting("settling_tank", ["PMP", "T T"], {"P": plates, "M": mech, "T": item("create:fluid_tank")})
    crafting("inline_fluid_mixer", ["FPF", "WMF"],
             {"F": item("create:fluid_pipe"), "P": plates, "W": item("create:whisk"), "M": mech})
    crafting("dip_tank", ["PMP", "DT "], {"P": plates, "M": mech, "D": item("create:item_drain"), "T": item("create:fluid_tank")})
    crafting("vulcanizer", ["PMP", "PBP"], {"P": plates, "M": mech, "B": item("minecraft:blast_furnace")})


def main():
    settling_tank()
    inline_fluid_mixer()
    dip_tank()
    vulcanizer()
    recipes()
    print("Wrote the Settling Tank, Inline Fluid Mixer, Dip Tank and Vulcanizer assets and their recipes.")


if __name__ == "__main__":
    main()
