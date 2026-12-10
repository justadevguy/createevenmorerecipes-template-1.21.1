#!/usr/bin/env python3
"""Oil Works S3: textures, models, blockstates, loot tables, recipes, tag entries and lang of the Vacuum Segment,
the Vacuum Pump, the Jerrycan and the Fuel Pump. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/oilworks/gen_ow_fuel.py

Writes (all idempotent, a rerun leaves `git status` clean):
  textures/block/oilworks/vacuum_segment_{side,cap,top}  Distillation Segment textures on a violet-steel ramp with teal
                                                         valve bands; vacuum_pump_{casing,blade}, fuel_pump_{body,base,
                                                         screen}; textures/item/oilworks/jerrycan (drawn)
  models: block/vacuum_segment/{single,bottom,middle,top}, block/vacuum_pump/{block,rotor,item}, block/fuel_pump/block,
          item models of the four; blockstates; loot tables of the three blocks
  recipes: crafting/oilworks/{vacuum_segment,vacuum_pump,jerrycan,fuel_pump}, distilling/oilworks/{fuel_oil,bitumen}_vacuum
  data/minecraft/tags/block/mineable/pickaxe.json: the three blocks appended at the end (only if missing)
  lang: keys appended as ONE contiguous block at the end of en_us.json (a key that exists is updated in place)
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, recolour, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

RES = ROOT / "src/main/resources"
DATA = RES / "data" / MOD
LANG = ASSETS / "lang/en_us.json"
BLOCK_TEX = ASSETS / "textures/block"
SEG_DIR = BLOCK_TEX / "distillation"

# Violet steel (vacuum), teal (impeller) and Cast Iron red (Fuel Pump): position 0..1 of the source's luminance.
VACUUM = [(0.0, (26, 20, 40)), (0.3, (62, 52, 92)), (0.65, (112, 100, 156)), (1.0, (198, 188, 230))]
TEAL = [(0.0, (14, 40, 44)), (0.35, (34, 104, 110)), (0.7, (64, 170, 172)), (1.0, (170, 232, 228))]
CAST_RED = [(0.0, (34, 14, 12)), (0.35, (96, 34, 28)), (0.7, (158, 58, 44)), (1.0, (214, 120, 98))]
DARK_IRON = [(0.0, (14, 12, 12)), (0.5, (40, 36, 36)), (1.0, (92, 86, 84))]
BAND_BRIGHT = (70, 214, 200)
BAND_DARK = (30, 120, 120)
BAND_ROWS = {5: BAND_BRIGHT, 6: BAND_DARK, 10: BAND_BRIGHT, 11: BAND_DARK}

BLOCKS = ["vacuum_segment", "vacuum_pump", "fuel_pump"]


def mix(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


# ---- Textures -------------------------------------------------------------------------------------------------------

def textures():
    for name in ("side", "cap", "top"):
        img = recolour(Image.open(SEG_DIR / f"segment_{name}.png"), VACUUM)
        if name == "side":
            px = img.load()
            for y, colour in BAND_ROWS.items():
                for x in range(3, 13):
                    r, g, b, a = px[x, y]
                    if a:
                        px[x, y] = mix((r, g, b), colour, 0.85) + (a,)
        save_texture(f"block/oilworks/vacuum_segment_{name}", img)

    steel = Image.open(BLOCK_TEX / "steel_casing.png")
    save_texture("block/oilworks/vacuum_pump_casing", recolour(steel, VACUUM))
    save_texture("block/oilworks/vacuum_pump_blade", recolour(steel, TEAL))

    cast = Image.open(BLOCK_TEX / "cast_iron_casing.png")
    save_texture("block/oilworks/fuel_pump_body", recolour(cast, CAST_RED))
    save_texture("block/oilworks/fuel_pump_base", recolour(cast, DARK_IRON))

    # Display window: dark glass in a grey frame with an amber fill bar.
    frame_colour = (60, 60, 64, 255)
    screen = Image.new("RGBA", (16, 16), (18, 20, 22, 255))
    px = screen.load()
    for i in range(16):
        px[i, 0] = px[i, 15] = px[0, i] = px[15, i] = frame_colour
    for y in range(3, 13):
        for x in range(3, 13):
            px[x, y] = (224, 160, 32, 255) if y >= 7 else (46, 36, 14, 255)
    save_texture("block/oilworks/fuel_pump_screen", screen)

    jerrycan()


def jerrycan():
    """A 16x16 olive jerrycan: body with a cross stamp, a handle arch and a red-capped spout."""
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = out.load()
    outline, body, light, dark = (30, 38, 18, 255), (86, 104, 48, 255), (122, 144, 70, 255), (58, 72, 32, 255)
    for y in range(5, 15):
        for x in range(2, 14):
            px[x, y] = body
    for x in range(2, 14):
        px[x, 5] = px[x, 14] = outline
    for y in range(5, 15):
        px[2, y] = px[13, y] = outline
    for x in range(3, 13):
        px[x, 6] = light
        px[x, 13] = dark
    for y in range(6, 14):
        px[3, y] = light
        px[12, y] = dark
    for i in range(6):
        px[4 + i, 7 + i] = dark
        px[9 - i, 7 + i] = dark
    # Handle arch on the left, spout with a red cap on the right.
    for x, y in ((4, 4), (4, 3), (5, 2), (6, 2), (7, 2), (8, 3), (8, 4)):
        px[x, y] = outline
    for x, y in ((10, 4), (11, 4), (10, 3), (11, 3)):
        px[x, y] = (150, 150, 154, 255)
    for x in (10, 11):
        px[x, 2] = (200, 40, 36, 255)
        px[x, 1] = outline
    for x, y in ((9, 2), (12, 2), (9, 3), (12, 3)):
        px[x, y] = outline
    save_texture("item/oilworks/jerrycan", out)


# ---- Models ---------------------------------------------------------------------------------------------------------

def models():
    tex = f"{MOD}:block/oilworks/vacuum_segment_"
    for shape in ("single", "bottom", "middle", "top"):
        write_model(f"block/vacuum_segment/{shape}", {
            "parent": f"{MOD}:block/distillation_segment/{shape}",
            "textures": {"particle": tex + "side", "side": tex + "side", "cap": tex + "cap", "top": tex + "top"},
        })
    write_json(ASSETS / "blockstates/vacuum_segment.json", {"variants": {
        f"shape={s}": {"model": f"{MOD}:block/vacuum_segment/{s}"} for s in ("single", "bottom", "middle", "top")}})
    write_json(ASSETS / "models/item/vacuum_segment.json", {"parent": f"{MOD}:block/vacuum_segment/single"})

    # Vacuum Pump: the Item Vacuum's open frame in violet steel, with a two-stage teal impeller.
    pump_tex = {"casing": f"{MOD}:block/oilworks/vacuum_pump_casing", "blade": f"{MOD}:block/oilworks/vacuum_pump_blade",
                "axis": "create:block/axis", "axis_top": "create:block/axis_top",
                "particle": f"{MOD}:block/oilworks/vacuum_pump_casing"}
    frame = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        frame.append(box([x, 3, z], [x + 3, 13, z + 3], "#casing", name="post%d" % i))
    frame.append(box([0, 13, 0], [16, 16, 16], "#casing", name="top"))
    frame += [
        box([3, 7, 0.5], [13, 9, 1.5], "#casing", name="bar_n"),
        box([3, 7, 14.5], [13, 9, 15.5], "#casing", name="bar_s"),
        box([0.5, 7, 3], [1.5, 9, 13], "#casing", name="bar_w"),
        box([14.5, 7, 3], [15.5, 9, 13], "#casing", name="bar_e"),
    ]

    def tilted(frm, to, axis, angle, origin, name):
        e = box(frm, to, "#blade", name=name)
        e["rotation"] = {"angle": angle, "axis": axis, "origin": origin}
        return e

    side, end = [6, 0, 10, 16], [6, 6, 10, 10]
    rotor = [
        box([6, 0, 6], [10, 13, 10],
            {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        box([5, 4, 5], [11, 12, 11], "#blade", name="hub"),
    ]
    for tag, level, angle in (("lo", 5.0, 22.5), ("hi", 11.0, -22.5)):
        rotor += [
            tilted([10, level - 0.4, 6], [14, level + 0.4, 10], "x", angle, [12, level, 8], "blade_e_" + tag),
            tilted([2, level - 0.4, 6], [6, level + 0.4, 10], "x", -angle, [4, level, 8], "blade_w_" + tag),
            tilted([6, level - 0.4, 2], [10, level + 0.4, 6], "z", angle, [8, level, 4], "blade_n_" + tag),
            tilted([6, level - 0.4, 10], [10, level + 0.4, 14], "z", -angle, [8, level, 12], "blade_s_" + tag),
        ]

    def model(elements, keys):
        textures_ = {k: pump_tex[k] for k in keys} | {"particle": pump_tex["particle"]}
        return {"parent": "minecraft:block/block", "textures": textures_, "elements": elements}

    write_model("block/vacuum_pump/block", model(frame, ("casing",)))
    write_model("block/vacuum_pump/rotor", model(rotor, ("blade", "axis", "axis_top")))
    write_model("block/vacuum_pump/item", model(frame + rotor, ("casing", "blade", "axis", "axis_top")))
    write_json(ASSETS / "blockstates/vacuum_pump.json", {"variants": {"": {"model": f"{MOD}:block/vacuum_pump/block"}}})
    write_json(ASSETS / "models/item/vacuum_pump.json", {"parent": f"{MOD}:block/vacuum_pump/item"})

    # Fuel Pump: a red Cast Iron pillar with a base and head, two display windows and a nozzle stub on each side.
    fp_tex = {"body": f"{MOD}:block/oilworks/fuel_pump_body", "base": f"{MOD}:block/oilworks/fuel_pump_base",
              "screen": f"{MOD}:block/oilworks/fuel_pump_screen", "particle": f"{MOD}:block/oilworks/fuel_pump_body"}
    elements = [
        box([2, 0, 2], [14, 2, 14], "#base", name="plinth"),
        box([3, 2, 3], [13, 14, 13], "#body", name="body"),
        box([2, 14, 2], [14, 16, 14], "#base", name="head"),
        box([4, 6, 2.9], [12, 12, 3], "#screen", faces=("north",), name="screen_n"),
        box([4, 6, 13], [12, 12, 13.1], "#screen", faces=("south",), name="screen_s"),
        box([13, 4, 6], [15, 8, 10], "#base", name="nozzle_e"),
        box([1, 4, 6], [3, 8, 10], "#base", name="nozzle_w"),
    ]
    write_model("block/fuel_pump/block", {"parent": "minecraft:block/block", "textures": fp_tex, "elements": elements})
    write_json(ASSETS / "blockstates/fuel_pump.json", {"variants": {"": {"model": f"{MOD}:block/fuel_pump/block"}}})
    write_json(ASSETS / "models/item/fuel_pump.json", {"parent": f"{MOD}:block/fuel_pump/block"})

    write_json(ASSETS / "models/item/jerrycan.json", {"parent": "minecraft:item/generated",
                                                      "textures": {"layer0": f"{MOD}:item/oilworks/jerrycan"}})


def loot_tables():
    for b in BLOCKS:
        write_json(DATA / f"loot_table/blocks/{b}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": f"{MOD}:{b}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": f"{MOD}:blocks/{b}",
        })


def pickaxe_tag():
    p = RES / "data/minecraft/tags/block/mineable/pickaxe.json"
    data = json.loads(p.read_text())
    for b in BLOCKS:
        if f"{MOD}:{b}" not in data["values"]:
            data["values"].append(f"{MOD}:{b}")
    p.write_text(json.dumps(data, indent=2) + "\n")


# ---- Recipes --------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def shaped(name, pattern, key):
    write_json(DATA / f"recipe/crafting/oilworks/{name}.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"count": 1, "id": f"{MOD}:{name}"}})


def distilling(name, source, results, levels, item_results=(), item_levels=()):
    out = [{"id": f"{MOD}:{f}", "amount": a} for f, a in results]
    out += [{"id": i, "chance": c} for i, c in item_results]
    data = {
        "type": f"{MOD}:distilling",
        "heat_requirement": "heated",
        "vacuum": True,
        "processing_time": 200,
        "ingredients": [{"type": "neoforge:single", "fluid": f"{MOD}:{source}", "amount": 1000}],
        "results": out,
        "levels": levels,
    }
    if item_levels:
        data["item_levels"] = list(item_levels)
    write_json(DATA / f"recipe/distilling/oilworks/{name}.json", data)


def recipes():
    steel = tag(f"{MOD}:gated/plates/steel")
    cast = tag(f"{MOD}:gated/plates/cast_iron")
    shaped("vacuum_segment", ["SDS", "BPB"],
           {"S": steel, "D": item(f"{MOD}:distillation_segment"), "B": item("minecraft:iron_bars"),
            "P": item("create:fluid_pipe")})
    shaped("vacuum_pump", ["SPS", "SCS", " K "],
           {"S": steel, "P": item("create:propeller"), "C": item(f"{MOD}:steel_casing"), "K": item("create:shaft")})
    shaped("jerrycan", [" N ", "SBS", "SSS"],
           {"N": item("minecraft:iron_nugget"), "S": tag("c:plates/iron"), "B": item("minecraft:bucket")})
    shaped("fuel_pump", ["PCP", "PTP", "PRP"],
           {"P": cast, "C": item(f"{MOD}:cast_iron_fluid_pipe"), "T": item(f"{MOD}:cast_iron_fluid_tank"),
            "R": item("minecraft:comparator")})

    distilling("fuel_oil_vacuum", "fuel_oil", [("asphalt_binder", 250), ("lube_cut", 300), ("diesel", 150)],
               [1, 2, 4], [(f"{MOD}:paraffin_wax", 0.25)], [3])
    distilling("bitumen_vacuum", "bitumen", [("asphalt_binder", 600), ("lube_cut", 150)], [1, 2])


# ---- Lang -----------------------------------------------------------------------------------------------------------

LANG_BLOCK = {
    "block.createevenmorerecipes.vacuum_segment": "Vacuum Segment",
    "block.createevenmorerecipes.vacuum_segment.tooltip.summary": "A _Distillation Column segment_ that lets the column run _vacuum_ recipes (Lube Cut, Asphalt Binder) while a _Vacuum Pump_ spins beside it.",
    "block.createevenmorerecipes.vacuum_segment.tooltip.condition1": "Stacked in a column, a Vacuum Pump beside it",
    "block.createevenmorerecipes.vacuum_segment.tooltip.behaviour1": "Vacuum recipes only run in a column with a Vacuum Segment whose pump turns at _32 RPM_ or more. Other recipes are unaffected. It also holds _8,000 mB_ of its own level, like any segment.",
    "block.createevenmorerecipes.vacuum_pump": "Vacuum Pump",
    "block.createevenmorerecipes.vacuum_pump.tooltip.summary": "A _kinetic_ pump that evacuates the _Vacuum Segment_ next to it. It needs _32 RPM_ and costs _16 su_ per RPM.",
    "block.createevenmorerecipes.vacuum_pump.tooltip.condition1": "Shaft below, beside a Vacuum Segment",
    "block.createevenmorerecipes.vacuum_pump.tooltip.behaviour1": "While it turns at 32 RPM or faster the segment counts as under vacuum. Below that, or overstressed, the vacuum is lost and the column stops its vacuum recipe.",
    "createevenmorerecipes.oilworks.vacuum_pump.running": "Pump running: vacuum held",
    "createevenmorerecipes.oilworks.vacuum_pump.too_slow": "Too slow: needs %s RPM",
    "createevenmorerecipes.oilworks.vacuum_pump.no_segment": "No Vacuum Segment beside it",
    "createevenmorerecipes.oilworks.vacuum_segment.holding": "Vacuum held",
    "createevenmorerecipes.oilworks.vacuum_segment.slow": "Pump too slow: needs %s RPM",
    "createevenmorerecipes.oilworks.vacuum_segment.no_pump": "No running Vacuum Pump beside it (%s RPM)",
    "createevenmorerecipes.distillation.needs_vacuum": "Needs a running Vacuum Segment",
    "createevenmorerecipes.distillation.vacuum_on": "Vacuum: held",
    "createevenmorerecipes.distillation.vacuum_off": "Vacuum: none",
    "createevenmorerecipes.display_source.distillation_column.needs_vacuum": "Needs vacuum",
    "createevenmorerecipes.recipe.distilling.vacuum": "Vacuum",
    "item.createevenmorerecipes.jerrycan": "Jerrycan",
    "item.createevenmorerecipes.jerrycan.tooltip.summary": "A _2,000 mB_ can for _liquid fuels_ (Gasoline, Diesel, Kerosene, Jet Fuel, Biodiesel, LPG and more). It also feeds a _Combustion Engine_ directly.",
    "item.createevenmorerecipes.jerrycan.tooltip.condition1": "Right-click a block with a tank",
    "item.createevenmorerecipes.jerrycan.tooltip.behaviour1": "Gives up to 500 mB into the block. _Sneak_ and right-click to take 500 mB from the block instead.",
    "item.createevenmorerecipes.jerrycan.tooltip.condition2": "In a Combustion Engine's item slot",
    "item.createevenmorerecipes.jerrycan.tooltip.behaviour2": "The engine drains it 50 mB at a time and the empty can pops out.",
    "createevenmorerecipes.jerrycan.empty": "Empty (%s mB)",
    "createevenmorerecipes.jerrycan.contents": "%s: %s / %s mB",
    "createevenmorerecipes.jerrycan.usage": "Right-click: give %1$s mB. Sneak: take %1$s mB.",
    "block.createevenmorerecipes.fuel_pump": "Fuel Pump",
    "block.createevenmorerecipes.fuel_pump.tooltip.summary": "A Cast Iron _fuel dispenser_ that stores _4,000 mB_ of liquid fuel from pipes. Fill _Jerrycans_ and buckets from it.",
    "block.createevenmorerecipes.fuel_pump.tooltip.condition1": "Piped in",
    "block.createevenmorerecipes.fuel_pump.tooltip.behaviour1": "Accepts only fuels a Jerrycan can carry, and only from pipes: nothing flows out of it. A comparator reads its fill level.",
    "block.createevenmorerecipes.fuel_pump.tooltip.condition2": "Right-click with a Jerrycan or bucket",
    "block.createevenmorerecipes.fuel_pump.tooltip.behaviour2": "Fills the container from the tank, or empties the container into it.",
    "createevenmorerecipes.display_source.fuel_pump": "Fuel Pump",
    "createevenmorerecipes.display_source.fuel_pump.mode": "Show",
    "createevenmorerecipes.display_source.fuel_pump.mode.amount": "Fuel and amount",
    "createevenmorerecipes.display_source.fuel_pump.mode.percent": "Fill percentage",
    "createevenmorerecipes.display_source.fuel_pump.amount": "%s: %s / %s mB",
    "createevenmorerecipes.display_source.fuel_pump.percent": "%s%%",
    "createevenmorerecipes.display_source.fuel_pump.empty": "Empty",
    "createevenmorerecipes.info.fluids.vacuum_segment": "A Distillation Column segment (Steel, Distillation Segment, Iron Bars, Fluid Pipe). With a Vacuum Pump turning at 32 RPM or more beside it, the column runs recipes marked Vacuum: Fuel Oil -> Asphalt Binder 250, Lube Cut 300, Diesel 150 (25%% Paraffin Wax); Bitumen -> Asphalt Binder 600, Lube Cut 150. Works in Compressed Columns too.",
    "createevenmorerecipes.info.fluids.vacuum_pump": "Kinetic: 16 SU per RPM, shaft below, must be 32 RPM or faster and stand next to a Vacuum Segment. Overstress or a slow shaft drops the vacuum and the column waits.",
    "createevenmorerecipes.info.fluids.jerrycan": "Holds 2,000 mB of one liquid fuel (Kerosene, Fuel Oil, Diesel, Gasoline, Premium Gasoline, Jet Fuel, Biodiesel, LPG, Methanol, Ethanol). Right-click a tank to give 500 mB, sneak and right-click to take 500 mB. A Combustion Engine burns straight from one in its item slot.",
    "createevenmorerecipes.info.fluids.fuel_pump": "Cast Iron fuel station: 4,000 mB, fill-only from pipes, only Jerrycan fuels. Right-click with a Jerrycan or bucket to fill it (or empty it back in). Goggles, a Display Link and a comparator show the level.",
}


def lang():
    data = json.loads(LANG.read_text())
    for k, v in LANG_BLOCK.items():
        data[k] = v  # an existing key keeps its place, a new one goes at the end
    LANG.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def main():
    textures()
    models()
    loot_tables()
    pickaxe_tag()
    recipes()
    lang()
    print("Wrote the Oil Works S3 assets, recipes and lang.")


if __name__ == "__main__":
    main()
