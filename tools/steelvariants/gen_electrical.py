#!/usr/bin/env python3
"""Steel Variants, chat 4: Electrical Steel. The motor coil upgrade, Magnetic Separator, Belt Puller, Electromagnet Crane,
Induction Billet Heater, transformer and pylon decor.

    python3 tools/steelvariants/gen_electrical.py     (after gen_steel_variants.py; needs its Electrical Steel casing art)

Owns: their models, blockstates, item models, loot, crafting and `magnetic_separating` recipes, `#magnetic` item tag,
advancements and lang keys. Java: `steelvariants/`; guide: `guide/systems/steel-variants.md`.
"""
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

sys.path.append(str(g.TOOLS / "frontier"))
import gen_tanning as tan  # noqa: E402

M = g.MOD
TEX = g.ASSETS / "textures"
CASING, SHEET = M + ":block/electrical_steel_casing", M + ":block/electrical_steel_sheet_block"
TEXTURES = {"casing": CASING, "sheet": SHEET, "dark": "minecraft:block/deepslate_bricks",
            "copper": "minecraft:block/copper_block", "red": "minecraft:block/red_concrete",
            "blue": "minecraft:block/blue_concrete", "white": "minecraft:block/white_concrete",
            "hot": "minecraft:block/orange_terracotta", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
            "particle": SHEET}


def box(a, b, tex, name):
    return g.box(a, b, "#" + tex, name=name)


def block_model(elements):
    used = {f["texture"][1:] for e in elements for f in e["faces"].values()} | {"particle"}
    return {"parent": "minecraft:block/block", "textures": {k: v for k, v in TEXTURES.items() if k in used},
            "elements": elements}


# ---- Models ---------------------------------------------------------------------------------------------------------

def puller():
    # Front (north) is the output port; the magnet poles face down at the belt.
    return [box([0, 7, 0], [16, 16, 16], "casing", "body"),
            box([4, 9, -0.25], [12, 14, 0], "dark", "port"),
            box([2, 4, 2], [7, 7, 14], "red", "pole_n"), box([9, 4, 2], [14, 7, 14], "blue", "pole_s")]


def crane():
    return [box([1, 11, 1], [15, 16, 15], "casing", "head"),
            box([3, 9, 3], [13, 11, 13], "copper", "coil"),
            box([7, 4, 7], [9, 9, 9], "dark", "chain"),
            box([3, 2, 3], [13, 4, 13], "sheet", "disc"), box([3, 0, 3], [6, 2, 13], "red", "pole_n"),
            box([10, 0, 3], [13, 2, 13], "blue", "pole_s"),
            box([4, 12, -0.25], [12, 15, 1], "dark", "port")]


def heater():
    # Front (north) and back carry the shaft; the coil rings hang over the belt.
    out = [box([0, 8, 0], [16, 16, 2], "casing", "front"), box([0, 8, 14], [16, 16, 16], "casing", "back"),
           box([0, 8, 2], [2, 16, 14], "casing", "west"), box([14, 8, 2], [16, 16, 14], "casing", "east"),
           box([2, 14, 2], [14, 15, 14], "sheet", "lid")]
    for n, y in enumerate((2, 5)):
        out += [box([2, y, 2], [14, y + 2, 4], "copper", "ring%d_n" % n),
                box([2, y, 12], [14, y + 2, 14], "copper", "ring%d_s" % n),
                box([2, y, 4], [4, y + 2, 12], "copper", "ring%d_w" % n),
                box([12, y, 4], [14, y + 2, 12], "copper", "ring%d_e" % n)]
    out += [box([x, 4, z], [x + 1, 8, z + 1], "dark", "hanger%d" % i)
            for i, (x, z) in enumerate([(2, 2), (13, 2), (2, 13), (13, 13)])]
    return out


def transformer():
    out = [box([1, 0, 1], [15, 2, 15], "dark", "pad"), box([3, 2, 4], [13, 12, 12], "sheet", "tank")]
    for i, x in enumerate((1, 14)):
        out += [box([x, 3, z], [x + 1, 11, z + 1], "casing", "fin%d_%d" % (i, z)) for z in (4, 7, 11)]
    for i, x in enumerate((4, 7, 11)):
        out += [box([x, 12, 7], [x + 1, 16, 9], "white", "bushing%d" % i),
                box([x - 0.5, 13, 6.5], [x + 1.5, 14, 9.5], "white", "skirt%d" % i)]
    return out


def mast():
    out = [box([x, 0, z], [x + 2, 16, z + 2], "sheet", "leg%d" % i)
           for i, (x, z) in enumerate([(3, 3), (11, 3), (3, 11), (11, 11)])]
    for y in (0, 7):
        out += [box([5, y, 3.5], [11, y + 2, 4.5], "casing", "brace%d_n" % y),
                box([5, y, 11.5], [11, y + 2, 12.5], "casing", "brace%d_s" % y),
                box([3.5, y, 5], [4.5, y + 2, 11], "casing", "brace%d_w" % y),
                box([11.5, y, 5], [12.5, y + 2, 11], "casing", "brace%d_e" % y)]
    return out


def crossarm():
    # Upright (axis y); the blockstate tips it over for the horizontal axes. Insulators sit on one side.
    out = [box([5, 0, 5], [11, 16, 11], "sheet", "beam")]
    for i, y in enumerate((1, 12)):
        out += [box([6.5, y, 11], [9.5, y + 3, 14], "white", "insulator%d" % i),
                box([7, y + 0.5, 14], [9, y + 2.5, 16], "copper", "clamp%d" % i)]
    return out


def models():
    for block, elements in (("magnetic_belt_puller", puller()), ("electromagnet_crane", crane()),
                            ("induction_billet_heater", heater())):
        g.write_model("block/%s/block" % block, block_model(elements))
        g.facing_blockstate(block)
        g.block_item(block)
    for block, elements in (("transformer", transformer()), ("pylon_mast", mast()), ("pylon_crossarm", crossarm())):
        g.write_model("block/%s/block" % block, block_model(elements))
        g.block_item(block)
    model = M + ":block/%s/block"
    for block in ("transformer", "pylon_mast"):
        g.write_json(g.ASSETS / ("blockstates/%s.json" % block),
                     {"variants": {"axis=" + a: {"model": model % block} for a in "xyz"}})
    g.write_json(g.ASSETS / "blockstates/pylon_crossarm.json", {"variants": {
        "axis=y": {"model": model % "pylon_crossarm"},
        "axis=x": {"model": model % "pylon_crossarm", "x": 90, "y": 90},
        "axis=z": {"model": model % "pylon_crossarm", "x": 90}}})

    frame = [box([0, 0, 0], [16, 4, 16], "casing", "plinth")]
    frame += [box([x, 4, z], [x + 2, 14, z + 2], "sheet", "post%d" % i)
              for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)])]
    frame += [box([2, 4, 1], [14, 7, 5], "red", "magnetic_bin"), box([2, 4, 11], [14, 7, 15], "blue", "other_bin"),
              box([0, 14, 0], [16, 16, 2], "casing", "beam_n"), box([0, 14, 14], [16, 16, 16], "casing", "beam_s")]
    drum = [tan.shaft([6, 4, 6], [10, 9, 10]), box([3, 9, 5], [13, 15, 11], "copper", "drum"),
            box([2.5, 11, 4.5], [13.5, 13, 11.5], "dark", "drum_band")]
    tan.machine("magnetic_separator", TEXTURES, frame, ("casing", "sheet", "red", "blue"), "drum", drum,
                ("axis", "axis_top", "copper", "dark"))


def coil_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(3, 13):
        for x in range(2, 14):
            edge = x in (2, 13) or y in (3, 12)
            if 5 <= x <= 10:
                px[x, y] = (214, 128, 76, 255) if y % 2 else (150, 82, 46, 255)
            else:
                px[x, y] = (62, 76, 92, 255) if edge else (132, 156, 180, 255)
    dst = TEX / "item/steel_variants/electrical_steel_motor_coil.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)
    g.flat_item("electrical_steel_motor_coil", M + ":item/steel_variants/electrical_steel_motor_coil")


# ---- Data -----------------------------------------------------------------------------------------------------------

PLATE, ROD = "#%s:gated/plates/electrical_steel" % M, "#%s:gated/rods/electrical_steel" % M
MECH, LAM, MAG, CASE = "thermal_mechanism", "electrical_lamination", "ferrite_magnet", "electrical_steel_casing"
WIRE, SHAFT = "copper_wire", "create:shaft"

# id -> (pattern, key, count)
CRAFTING = {
    "electrical_steel_motor_coil": (["LWL", "WIW", "LTL"], {"L": LAM, "W": WIRE, "I": "inductor_coil", "T": MECH}, 1),
    "magnetic_separator": (["PMP", "SRS", "PCP"], {"P": PLATE, "M": MECH, "S": SHAFT, "R": MAG, "C": CASE}, 1),
    "magnetic_belt_puller": (["PMP", "FCF"], {"P": PLATE, "M": MECH, "F": MAG, "C": CASE}, 1),
    "electromagnet_crane": (["LSL", "CMC", "FBF"],
                            {"L": LAM, "S": SHAFT, "C": "minecraft:chain", "M": MECH, "F": MAG, "B": CASE}, 1),
    "induction_billet_heater": (["PSP", "WCW", "LML"],
                                {"P": PLATE, "S": SHAFT, "W": WIRE, "C": CASE, "L": LAM, "M": MECH}, 1),
    "transformer": (["WWW", "PLP", "PPP"], {"W": WIRE, "P": PLATE, "L": LAM}, 2),
    "pylon_mast": (["R R", " R ", "R R"], {"R": ROD}, 6),
    "pylon_crossarm": (["W W", "RRR"], {"W": WIRE, "R": ROD}, 4),
}

# input -> results. Each returns less than the input cost in precision_assembly / component_assembly.
SEPARATING = {
    "servo_motor": ["inductor_coil", MAG, ("planetary_gear_set", 1, 0.5)],
    "stepper_motor": ["inductor_coil", (MAG, 1, 0.5)],
    "inductor_coil": [(WIRE, 1, 0.5)],
    "relay": [("minecraft:iron_nugget", 1, 0.5)],
    "electrical_steel_motor_coil": [(LAM, 2), ("inductor_coil", 1, 0.5)],
}

MAGNETIC = [
    "#c:ingots/iron", "#c:nuggets/iron", "#c:plates/iron", "#c:raw_materials/iron", "#c:ores/iron",
    "#c:storage_blocks/iron", "#c:storage_blocks/raw_iron", "create:crushed_raw_iron",
    *["minecraft:iron_" + x for x in ("pickaxe", "axe", "sword", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots",
                                      "bars", "door", "trapdoor")],
    "minecraft:chain", "minecraft:bucket", "minecraft:rail", "minecraft:minecart", "minecraft:anvil", "minecraft:hopper",
]
# our magnetic metals, every form that has a gated tag (Stainless Steel is not magnetic)
METALS = ["steel", "cast_iron", "electrical_steel", "weathering_steel", "armour_steel", "white_iron", "silal",
          "hardened_steel", "galvanized_iron", "ferrosilicon", "carbon_steel", "wrought_iron"]
FORMS = ["ingots", "nuggets", "plates", "rods", "gears", "bolts", "wires", "springs", "storage_blocks"]


def data():
    for result, (pattern, key, count) in CRAFTING.items():
        g.shaped("crafting/steel_variants/" + result, pattern, key, result, count)
    for source, results in SEPARATING.items():
        g.processing("magnetic_separating", "magnetic_separating/" + source, [source], results, time=100)
    ours = ["#%s:gated/%s/%s" % (M, form, metal) for metal in METALS for form in FORMS
            if (g.DATA / ("tags/item/gated/%s/%s.json" % (form, metal))).exists()]
    g.own_tag("item/magnetic", MAGNETIC + ours)

    blocks = ["magnetic_separator", "magnetic_belt_puller", "electromagnet_crane", "induction_billet_heater", "transformer",
              "pylon_mast", "pylon_crossarm"]
    for block in blocks:
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", blocks)
    g.tag("minecraft:block/needs_iron_tool", blocks)


ADVANCEMENTS = {
    "magnetic_separator": ("magnetic_separator", "placed", "Opposites Attract", "Place a Magnetic Separator"),
    "electromagnet_crane": ("electromagnet_crane", "placed", "Heavy Lifting", "Place an Electromagnet Crane"),
    "motor_coil": ("electrical_steel_motor_coil", "has", "Rewound", "Make an Electrical Steel Motor Coil"),
}


def advancements():
    lang = {}
    for name, (icon, kind, title, description) in ADVANCEMENTS.items():
        key = "advancements.%s.steel_variants.%s" % (M, name)
        lang[key + ".title"], lang[key + ".description"] = title, description
        if kind == "placed":
            criterion = {"trigger": "minecraft:placed_block", "conditions": {"location": [
                {"condition": "minecraft:block_state_property", "block": g.ref(icon)}]}}
        else:
            criterion = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": g.ref(icon)}]}}
        g.write_json(g.DATA / ("advancement/steel_variants/%s.json" % name), {
            "display": {"icon": {"id": g.ref(icon)}, "title": {"translate": key + ".title"},
                        "description": {"translate": key + ".description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "criteria": {"done": criterion}, "requirements": [["done"]], "parent": M + ":steel_variants/electrical_steel"})
    return lang


def lang():
    entries = advancements()
    names = {"magnetic_separator": "Magnetic Separator", "magnetic_belt_puller": "Magnetic Belt Puller",
             "electromagnet_crane": "Electromagnet Crane", "induction_billet_heater": "Induction Billet Heater",
             "transformer": "Transformer", "pylon_mast": "Pylon Mast", "pylon_crossarm": "Pylon Crossarm"}
    for block, name in names.items():
        entries["block.%s.%s" % (M, block)] = name
    entries["item.%s.electrical_steel_motor_coil" % M] = "Electrical Steel Motor Coil"

    def tip(kind, id_, summary, *pairs):
        entries.update(g.tooltip("%s.%s.%s" % (kind, M, id_), summary, *pairs))

    tip("block", "magnetic_separator", "Splits _motors and coils_ back into some of their parts.",
        ("When powered from below", "Takes one component at a time. It always returns _less_ than the component cost."))
    tip("block", "magnetic_belt_puller", "Lifts _magnetic items_ off a belt or depot.",
        ("Two blocks above a belt", "Moves iron and magnetic steel into the inventory it _faces_. Everything else rides on."),
        ("With redstone", "Pauses."))
    tip("block", "electromagnet_crane", "Hoists _magnetic items_ up out of an inventory below.",
        ("When powered from above",
         "Takes up to a stack from the first inventory _within 8 blocks below_ into the inventory it faces."),
        ("With redstone", "Pauses."))
    tip("block", "induction_billet_heater", "Smelts _iron and magnetic steel_ where it lies on a belt.",
        ("Two blocks above a belt, at 64 RPM or more",
         "Heats one item at a time, with furnace and blast furnace recipes. No fuel."))
    tip("item", "electrical_steel_motor_coil", "A Machine Upgrade for Workshop machines.",
        ("Right-click a machine", "_75%% faster_ and 10%% less stress, but it needs _twice_ its minimum speed."))

    entries.update({
        "%s.recipe.magnetic_separating" % M: "Magnetic Separating",
        "%s.upgrade.goggles.motor" % M: "speed %s, stress %s, minimum speed %s%%",
        "%s.info.hardware.upgrade.motor" % M:
            "An Electrical Steel Motor Coil is fitted by right-clicking a Workshop machine. The machine works 75%% faster for 10%% "
            "less stress, but will not run below twice its usual minimum RPM. It takes a slot of its own kind; remove it with "
            "sneak and an empty hand.",
        "%s.info.steel_variants.magnetic_separator" % M:
            "The Magnetic Separator (shaft below, 8 SU per RPM) splits Servo and Stepper Motors, Inductor Coils, Relays and "
            "Motor Coils into some of their parts. It never gives back everything they cost.",
        "%s.info.steel_variants.belt_puller" % M:
            "Place it two blocks above a belt or depot, facing an inventory. Iron, iron goods and magnetic steels are lifted "
            "into that inventory; other items pass. Stainless Steel is not magnetic. A redstone signal pauses it.",
        "%s.info.steel_variants.crane" % M:
            "Shaft in from above (8 SU per RPM). Moves up to a stack of magnetic items from the first inventory within 8 blocks "
            "below into the inventory it faces, every 1280 / RPM ticks (at least 10). A solid block in between stops it.",
        "%s.info.steel_variants.billet_heater" % M:
            "Place it like a Mechanical Press, two blocks above a belt or depot (16 SU per RPM, 64 RPM or more). Magnetic items "
            "with a blasting or smelting recipe are turned one at a time, every 1280 / RPM ticks. Yields are a furnace's.",
    })
    g.lang(entries)


if __name__ == "__main__":
    models()
    coil_texture()
    data()
    lang()
