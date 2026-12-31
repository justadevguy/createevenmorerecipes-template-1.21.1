#!/usr/bin/env python3
"""Oil Works S1: the five process units (Fluid Catalytic Cracker, Delayed Coker, Desalter, Amine Treater, Fuel Blending
Tank), their Compressed tiers and the Parallel / Routed rows of the Cracker and the Blending Tank. Never hand-edit what
it writes.

Usage (from the repo root, needs Pillow; Create's jar must be in the Gradle cache): python3 tools/oilworks/gen_ow_units.py

Owns (all under src/main/resources/):
  assets/createevenmorerecipes/textures/block/oilworks/units/*.png
  assets/createevenmorerecipes/models/block/oilworks/units/*.json, models/item/<id>.json, blockstates/<id>.json
  data/createevenmorerecipes/loot_table/blocks/<id>.json (the lanes have none)
  data/createevenmorerecipes/recipe/crafting/oilworks/<id>.json
  data/createevenmorerecipes/recipe/{catalytic_cracking,delayed_coking,desalting,amine_treating,fuel_blending}/oilworks/*.json
  appends (idempotently) to data/minecraft/tags/block/mineable/pickaxe.json and needs_iron_tool.json
  lang: one contiguous block of new keys at the end of en_us.json (setdefault, so a rerun changes nothing)
The ids Compressed / Parallel / Routed follow the Fluid Expansion machine tiers (guide/systems/fluid-expansion.md F10).
Petroleum Coke (`createevenmorerecipes:petroleum_coke`) is registered by Oil Works S4, not here.
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, create_texture, recolour, save_texture  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
LANG = ASSETS / "lang/en_us.json"

STEEL = [(0.0, (32, 34, 38)), (0.35, (53, 57, 63)), (0.65, (69, 74, 82)), (1.0, (154, 166, 184))]
CAST_IRON = [(0.0, (30, 31, 34)), (0.35, (59, 61, 66)), (0.65, (85, 88, 94)), (1.0, (122, 126, 134))]
COMPRESSED = [(0.0, (22, 26, 36)), (0.4, (44, 52, 74)), (0.75, (78, 92, 124)), (1.0, (140, 164, 206))]
RED = [(0.0, (40, 10, 10)), (0.5, (140, 36, 32)), (1.0, (214, 96, 84))]
MAGENTA = [(0.0, (40, 10, 38)), (0.5, (136, 40, 130)), (1.0, (210, 100, 200))]

# id, title, material (steel / cast_iron), accent colour, row (Parallel + Routed) or not
UNITS = [
    ("fluid_catalytic_cracker", "Fluid Catalytic Cracker", "steel", (232, 120, 32), True),
    ("delayed_coker", "Delayed Coker", "cast_iron", (150, 40, 28), False),
    ("desalter", "Desalter", "cast_iron", (96, 170, 226), False),
    ("amine_treater", "Amine Treater", "steel", (70, 190, 110), False),
    ("fuel_blending_tank", "Fuel Blending Tank", "steel", (236, 196, 64), True),
]
TIER_RAMPS = {"parallel": RED, "routed": MAGENTA}

TEX = "block/oilworks/units"


# ---- Helpers ----------------------------------------------------------------------------------------------------------

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def tref(name):
    return f"{MOD}:{TEX}/{name}"


def mref(name):
    return f"{MOD}:block/oilworks/units/{name}"


def loot(block):
    write_json(DATA / f"loot_table/blocks/{block}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"{MOD}:blocks/{block}",
    })


def tag_append(path, ids):
    obj = json.loads(path.read_text())
    for i in ids:
        if i not in obj["values"]:
            obj["values"].append(i)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def side_image(base, accent, unit):
    """The casing with two bands in the accent colour; each unit adds its own marks (rivets, stripes, bolts)."""
    img = base.copy()
    px = img.load()

    def blend(x, y, k):
        r, g, b, a = px[x, y]
        px[x, y] = (int(r * (1 - k) + accent[0] * k), int(g * (1 - k) + accent[1] * k), int(b * (1 - k) + accent[2] * k), a)

    for y in list(range(3, 5)) + list(range(11, 13)):
        for x in range(16):
            blend(x, y, 0.6)
    if unit == "fluid_catalytic_cracker":      # vertical riser pipes
        for x in (3, 4, 11, 12):
            for y in range(5, 11):
                blend(x, y, 0.35)
    elif unit == "delayed_coker":              # a dark charred stripe
        for y in range(6, 10):
            for x in range(16):
                r, g, b, a = px[x, y]
                px[x, y] = (r // 3, g // 3, b // 3, a)
    elif unit == "desalter":                   # electrode dots
        for x in (2, 6, 10, 14):
            blend(x, 7, 0.8)
            blend(x, 8, 0.8)
    elif unit == "amine_treater":              # column of bolts
        for y in (6, 8, 10):
            for x in (1, 14):
                blend(x, y, 0.9)
    elif unit == "fuel_blending_tank":         # paddle marks
        for x in range(4, 12):
            blend(x, 7, 0.5)
        blend(7, 6, 0.8); blend(8, 8, 0.8)
    return img


def cube_model(name, top, side):
    write_json(ASSETS / f"models/block/oilworks/units/{name}.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"top": tref(top), "bottom": tref(top), "side": tref(side), "particle": tref(side)},
    })


def state(bid, obj):
    write_json(ASSETS / f"blockstates/{bid}.json", obj)


def item_model(bid):
    write_json(ASSETS / f"models/item/{bid}.json", {"parent": mref(bid)})


def row_states(bid):
    """Master (axis) and lane (axis + positive) blockstates; the model is a plain cube, y 90 on the Z axis."""
    model = mref(bid)
    state(bid, {"variants": {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}})
    lane = {}
    for axis, extra in (("x", {}), ("z", {"y": 90})):
        for positive in ("true", "false"):
            lane[f"axis={axis},positive={positive}"] = {"model": model, **extra}
    state(bid + "_lane", {"variants": lane})


# ---- Assets -----------------------------------------------------------------------------------------------------------

def build_assets():
    casing = create_texture("block/andesite_casing")
    ramps = {"steel": STEEL, "cast_iron": CAST_IRON}
    tops = {m: recolour(casing, r) for m, r in ramps.items()}
    comp_base = recolour(casing, COMPRESSED)
    save_texture(f"{TEX}/steel_top", tops["steel"])
    save_texture(f"{TEX}/cast_iron_top", tops["cast_iron"])
    save_texture(f"{TEX}/compressed_top", comp_base)
    blocks, lanes = [], []
    for uid, _, material, accent, row in UNITS:
        base_side = side_image(tops[material], accent, uid)
        comp_side = side_image(comp_base, accent, uid)
        save_texture(f"{TEX}/{uid}_side", base_side)
        save_texture(f"{TEX}/compressed_{uid}_side", comp_side)
        cube_model(uid, f"{material}_top", f"{uid}_side")
        cube_model(f"compressed_{uid}", "compressed_top", f"compressed_{uid}_side")
        for bid in (uid, f"compressed_{uid}"):
            state(bid, {"variants": {"": {"model": mref(bid)}}})
            item_model(bid)
            blocks.append(bid)
        if row:
            for tier, ramp in TIER_RAMPS.items():
                bid = f"{tier}_{uid}"
                save_texture(f"{TEX}/{bid}_side", recolour(base_side, ramp))
                save_texture(f"{TEX}/{bid}_top", recolour(tops[material], ramp))
                cube_model(bid, f"{bid}_top", f"{bid}_side")
                row_states(bid)
                item_model(bid)
                blocks.append(bid)
                lanes.append(bid + "_lane")
    for b in blocks:
        loot(b)
    tag_append(MC_TAGS / "mineable/pickaxe.json", [f"{MOD}:{b}" for b in blocks + lanes])
    tag_append(MC_TAGS / "needs_iron_tool.json", [f"{MOD}:{b}" for b in blocks + lanes])
    return blocks, lanes


# ---- Crafting recipes -------------------------------------------------------------------------------------------------

def it(x):
    return {"item": x if ":" in x else f"{MOD}:{x}"}


def tg(x):
    return {"tag": x if ":" in x else f"{MOD}:{x}"}


def crafting(name, body, result):
    write_json(DATA / f"recipe/crafting/oilworks/{name}.json", {**body, "category": "misc",
                                                                  "result": {"id": f"{MOD}:{result}", "count": 1}})


def shaped(name, pattern, key):
    crafting(name, {"type": "minecraft:crafting_shaped", "pattern": pattern, "key": key}, name)


def build_crafting():
    st = tg("gated/plates/steel")
    ci = tg("gated/plates/cast_iron")
    cm = it("chemical_mechanism")
    tm = it("thermal_mechanism")
    pm = it("parallel_mechanism")
    lm = it("logistics_mechanism")
    steel_gear, ci_gear = tg("gated/gears/steel"), tg("gated/gears/cast_iron")

    # Steel units contain the Chemical Mechanism; Cast Iron units are gated through Cast Iron plates (+ Thermal Mechanism).
    shaped("fluid_catalytic_cracker", ["SMS", "STS", "SFS"],
           {"S": st, "M": cm, "T": it("steel_fluid_tank"), "F": it("zeolite_catalyst")})
    shaped("fuel_blending_tank", ["SMS", "PTK", " S "],
           {"S": st, "M": cm, "P": it("create:fluid_pipe"), "T": it("steel_fluid_tank"), "K": it("create:shaft")})
    shaped("amine_treater", ["SMS", "PTP", "S S"],
           {"S": st, "M": cm, "P": it("create:fluid_pipe"), "T": it("steel_fluid_tank")})
    shaped("desalter", ["CMC", "PTK", " C "],
           {"C": ci, "M": tm, "P": it("create:fluid_pipe"), "T": it("cast_iron_fluid_tank"), "K": it("create:shaft")})
    shaped("delayed_coker", ["CMC", "CTC", "CPC"],
           {"C": ci, "M": tm, "T": it("cast_iron_fluid_tank"), "P": it("cast_iron_fluid_pipe")})

    graded = {"steel": ("steel_sheet_block", cm, steel_gear), "cast_iron": ("cast_iron_sheet_block", tm, ci_gear)}
    for uid, _, material, _, row in UNITS:
        sheet, mech, gear = graded[material]
        shaped(f"compressed_{uid}", ["GMG", "SBS", "GSG"],
               {"G": gear, "M": mech, "S": it(sheet), "B": it(uid)})
        if row:
            shaped(f"parallel_{uid}", ["BBB", "SMS", " C "],
                   {"B": it(uid), "S": st, "M": pm, "C": it("steel_casing")})
            crafting(f"routed_{uid}", {"type": "minecraft:crafting_shapeless",
                                       "ingredients": [it(f"parallel_{uid}"), it("logistics_node"), lm]},
                     f"routed_{uid}")


# ---- Process recipes --------------------------------------------------------------------------------------------------

def fl(fluid, amount):
    return {"type": "neoforge:single", "fluid": fluid if ":" in fluid else f"{MOD}:{fluid}", "amount": amount}


def fo(fluid, amount):
    return {"id": f"{MOD}:{fluid}", "amount": amount}


def io(item, count):
    return {"id": f"{MOD}:{item}", "count": count}


ZEOLITE = {"item": f"{MOD}:zeolite_catalyst"}
# Coked catalyst fines, burnt clean again in the Catalyst Regenerator (Oil Expansion chat 10).
SPENT = {"id": f"{MOD}:spent_catalyst", "chance": 0.1}

# kind -> [(name, time, heat or None, catalyst?, [ingredients], [results])]
RECIPES = {
    "catalytic_cracking": [
        ("fuel_oil", 240, "superheated", True, [fl("fuel_oil", 1000)],
         [fo("gasoline", 450), fo("petroleum_gas", 200), fo("propylene", 100), fo("diesel", 200), io("petroleum_coke", 1), SPENT]),
        ("heavy_crude", 240, "superheated", True, [fl("heavy_crude", 1000)],
         [fo("gasoline", 300), fo("diesel", 250), fo("fuel_oil", 250), io("petroleum_coke", 2), SPENT]),
        ("shale_oil", 240, "superheated", True, [fl("shale_oil", 1000)],
         [fo("gasoline", 350), fo("diesel", 250), io("petroleum_coke", 1), SPENT]),
    ],
    "delayed_coking": [
        ("bitumen", 600, "superheated", False, [fl("bitumen", 1000)],
         [io("petroleum_coke", 6), fo("diesel", 150), fo("naphtha", 100)]),
        ("coal_tar", 600, "superheated", False, [fl("coal_tar", 1000)],
         [io("petroleum_coke", 4), fo("benzene", 100), fo("fuel_gas", 100)]),
        ("asphalt_binder", 600, "superheated", False, [fl("asphalt_binder", 1000)],
         [io("petroleum_coke", 8), fo("naphtha", 150)]),
        # Oil Sludge is an item (ChemRecipe takes fluid ingredients only), so Spent Oil stands in for it.
        ("spent_oil", 600, "superheated", False, [fl("spent_oil", 4000), fl("minecraft:water", 1000)],
         [io("petroleum_coke", 2)]),
    ],
    "desalting": [
        ("crude_oil", 200, None, False, [fl("crude_oil", 1000), fl("minecraft:water", 200)],
         [fo("desalted_crude", 950), fo("brine", 200)]),
        ("heavy_crude", 200, None, False, [fl("heavy_crude", 1000), fl("minecraft:water", 200)],
         [fo("desalted_crude", 900), fo("brine", 200)]),
        ("sour_crude", 200, None, False, [fl("sour_crude", 1000), fl("minecraft:water", 200)],
         [fo("desalted_crude", 900), fo("brine", 200)]),
    ],
    "amine_treating": [
        ("sweeten", 160, None, False, [fl("sour_gas", 1000), fl("lean_amine", 500)],
         [fo("natural_gas", 900), fo("rich_amine", 500)]),
        ("regenerate", 200, "heated", False, [fl("rich_amine", 500)],
         [fo("lean_amine", 480), fo("hydrogen_sulfide", 80)]),
    ],
    # The Blending Tank has two fill tanks, so a three-part blend is split into one recipe per additive.
    "fuel_blending": [
        ("premium_gasoline_alkylate", 120, None, False, [fl("gasoline", 900), fl("alkylate", 100)],
         [fo("premium_gasoline", 1000)]),
        ("premium_gasoline_octane_booster", 120, None, False, [fl("gasoline", 900), fl("octane_booster", 100)],
         [fo("premium_gasoline", 1000)]),
        ("premium_gasoline_reformate", 120, None, False, [fl("reformate", 500), fl("gasoline", 500)],
         [fo("premium_gasoline", 1000)]),
        ("jet_fuel", 120, None, False, [fl("kerosene", 900), fl("cetane_improver", 100)], [fo("jet_fuel", 1000)]),
        ("winter_diesel", 120, None, False, [fl("diesel", 900), fl("kerosene", 100)], [fo("diesel", 1000)]),
    ],
}


def build_recipes():
    for kind, recipes in RECIPES.items():
        for name, time, heat, catalyst, ingredients, results in recipes:
            body = {"type": f"{MOD}:{kind}"}
            if catalyst:
                body["catalyst"] = ZEOLITE
            if heat:
                body["heat_requirement"] = heat
            body["ingredients"] = ingredients
            body["results"] = results
            body["processing_time"] = time
            write_json(DATA / f"recipe/{kind}/oilworks/{name}.json", body)


# ---- Lang (one contiguous block at the end of en_us.json) -------------------------------------------------------------

SUMMARY = {
    "fluid_catalytic_cracker": "Cracks _Fuel Oil_, _Heavy Crude_ and _Shale Oil_ into Gasoline, Diesel, Petroleum Gas, Propylene and _Petroleum Coke_ over a _Zeolite Catalyst_. Needs _Superheated_ heat below.",
    "delayed_coker": "A Cast Iron drum heated from below (_Superheated_) that cooks Bitumen, Coal Tar, Asphalt Binder and Spent Oil into _Petroleum Coke_ and light fuels. Slow (600 ticks).",
    "desalter": "Washes Crude Oil, Heavy Crude and Sour Crude with Water into _Desalted Crude_ and Brine. Needs at least _32 RPM_.",
    "amine_treater": "Sweetens _Sour Gas_ into Natural Gas with Lean Amine, then regenerates the Rich Amine with heat (_Heated_) into Lean Amine and Hydrogen Sulfide.",
    "fuel_blending_tank": "Blends base fuels with additives into _Premium Gasoline_, _Jet Fuel_ and Winter Diesel: one base fuel and one additive per recipe.",
}
COMPRESSED_NOTE = "A _2x faster_ %s with 8x tank capacity."
TIER_NOTE = {
    "parallel": "Three-lane %s row on one shaft, each lane with its own tanks and burner.",
    "routed": "Three-lane %s row with per-lane _package routing_ (catalyst in, coke out).",
}
INFO = {
    "fluid_catalytic_cracker": "Kinetic (24 SU/RPM, 64 RPM base) with a top shaft, a Superheated burner below and a Zeolite Catalyst (wears 1 per run). 1000 mB in 240 ticks: Fuel Oil gives Gasoline 450, Petroleum Gas 200, Propylene 100, Diesel 200 and 1 Petroleum Coke; Heavy Crude gives Gasoline 300, Diesel 250, Fuel Oil 250 and 2 Coke; Shale Oil gives Gasoline 350, Diesel 250 and 1 Coke. Tanks 4000 mB. Compressed runs 2x faster with 8x tanks (192 SU/RPM). Parallel and Routed rows hold three crackers on one shaft (72 SU/RPM, Routed 108); a Routed lane takes addressed packages of catalyst and packs its coke.",
    "delayed_coker": "No shaft: a Cast Iron drum on a Superheated burner. 600 ticks per run: Bitumen gives 6 Petroleum Coke, Diesel 150 and Naphtha 100; Coal Tar 4 Coke, Benzene 100 and Fuel Gas 100; Asphalt Binder 8 Coke and Naphtha 150; 4000 mB Spent Oil with 1000 mB Water gives 2 Coke. Compressed runs 2x faster with 8x tanks.",
    "desalter": "Kinetic (8 SU/RPM) and it needs at least 32 RPM (64 RPM base speed, 200 ticks per run). 1000 mB Crude Oil with 200 mB Water gives Desalted Crude 950 and Brine 200; Heavy Crude and Sour Crude give Desalted Crude 900 and Brine 200. The Column gets 15%% more from Desalted Crude. Compressed runs 2x faster with 8x tanks (64 SU/RPM).",
    "amine_treater": "No shaft, burner below. Sweetening (160 ticks, no heat): Sour Gas 1000 mB and Lean Amine 500 give Natural Gas 900 and Rich Amine 500. Regenerating (200 ticks, Heated burner): Rich Amine 500 gives Lean Amine 480 and Hydrogen Sulfide 80. Pipe the Rich Amine into a second Treater (or the same one, once emptied). Compressed runs 2x faster with 8x tanks.",
    "fuel_blending_tank": "Kinetic (12 SU/RPM, 64 RPM base, 120 ticks per run, no heat), two 4000 mB fill tanks. Premium Gasoline: Gasoline 900 with Alkylate 100 or Octane Booster 100, or Reformate 500 with Gasoline 500; Jet Fuel: Kerosene 900 and Cetane Improver 100; Diesel 1000 from Diesel 900 and Kerosene 100. Compressed runs 2x faster with 8x tanks (96 SU/RPM). Parallel and Routed rows hold three tanks on one shaft (36 SU/RPM, Routed 54).",
}
RECIPE_TITLES = {
    "catalytic_cracking": "Catalytic Cracking",
    "delayed_coking": "Delayed Coking",
    "desalting": "Desalting",
    "amine_treating": "Amine Treating",
    "fuel_blending": "Fuel Blending",
}


def build_lang():
    keys = {}
    for uid, title, _, _, row in UNITS:
        keys[f"block.{MOD}.{uid}"] = title
        keys[f"block.{MOD}.{uid}.tooltip.summary"] = SUMMARY[uid]
        keys[f"block.{MOD}.compressed_{uid}"] = f"Compressed {title}"
        keys[f"block.{MOD}.compressed_{uid}.tooltip.summary"] = COMPRESSED_NOTE % title
        if row:
            for tier in TIER_RAMPS:
                name = f"{tier.capitalize()} {title}"
                keys[f"block.{MOD}.{tier}_{uid}"] = name
                keys[f"block.{MOD}.{tier}_{uid}.tooltip.summary"] = TIER_NOTE[tier] % title
                keys[f"block.{MOD}.{tier}_{uid}_lane"] = name
        keys[f"createevenmorerecipes.info.fluids.{uid}"] = INFO[uid]
    for kind, title in RECIPE_TITLES.items():
        keys[f"createevenmorerecipes.recipe.{kind}"] = title
    keys["createevenmorerecipes.oilworks.desalter.min_rpm"] = "Needs at least %s RPM"
    lang = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in keys.items():
        lang.setdefault(k, v)
    LANG.write_text(json.dumps(lang, indent=2) + "\n", encoding="utf-8")


def main():
    blocks, lanes = build_assets()
    build_crafting()
    build_recipes()
    build_lang()
    n = sum(len(v) for v in RECIPES.values())
    print(f"oilworks units: {len(blocks)} blocks + {len(lanes)} lanes, {n} process recipes")


if __name__ == "__main__":
    main()
