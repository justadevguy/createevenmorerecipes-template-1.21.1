#!/usr/bin/env python3
"""Steel Variants, chat 7: Silal. The Forge Hearths, Ember Oven, Heat Recovery Grate, Hot Item Conveyor, heat bricks and
the two stoves.

    python3 tools/steelvariants/gen_silal.py && python3 tools/decor/gen_decor.py     (after gen_steel_variants.py)

Owns: their textures, models, blockstates, item models, loot, crafting recipes, advancements and lang keys. Java:
`steelvariants/Silal`; guide: `guide/systems/steel-variants.md`.
"""
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

M = g.MOD
TEX = g.ASSETS / "textures/block/silal_machines"
MODELS = g.ASSETS / "models"
CASING, SHEET = M + ":block/silal_casing", M + ":block/silal_sheet_block"
BLOCKS = ["forge_hearth", "compressed_forge_hearth", "ember_oven", "heat_recovery_grate", "hot_item_conveyor",
          "silal_pot_belly_stove", "silal_range_stove"]
FACINGS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))

DARK, METAL, LIGHT = (44, 34, 30), (112, 88, 76), (150, 122, 104)
GLOW = {"off": (26, 20, 18), "on": (232, 120, 36), "white": (255, 222, 150)}


def texture(name, draw):
    rng = random.Random(name)
    img = Image.new("RGBA", (16, 16), METAL + (255,))
    draw(ImageDraw.Draw(img))
    px = img.load()
    for y in range(16):
        for x in range(16):
            r, gr, b, a = px[x, y]
            v = rng.randint(-6, 6)
            px[x, y] = tuple(max(0, min(255, c + v)) for c in (r, gr, b)) + (a,)
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))
    return "%s:block/silal_machines/%s" % (M, name)


def frame(d):
    d.rectangle([0, 0, 15, 15], outline=LIGHT)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        d.point((x, y), DARK)


def mouth(glow):
    def draw(d):
        frame(d)
        d.rectangle([3, 6, 12, 12], fill=DARK)
        d.rectangle([4, 7, 11, 11], fill=GLOW[glow])
        for x in (6, 9):
            d.line([x, 7, x, 11], DARK)
    return draw


def slots(glow, step=3):
    def draw(d):
        frame(d)
        for y in range(3, 13, step):
            d.rectangle([3, y, 12, y + 1], fill=GLOW[glow])
    return draw


def bands(d):
    frame(d)
    for y in (4, 11):
        d.line([1, y, 14, y], LIGHT)
        d.line([1, y + 1, 14, y + 1], DARK)


def chain(d):
    d.rectangle([0, 0, 15, 15], fill=DARK)
    d.rectangle([0, 0, 1, 15], fill=LIGHT)
    d.rectangle([14, 0, 15, 15], fill=LIGHT)
    for y in range(1, 16, 5):
        d.line([2, y + 2, 7, y], METAL)
        d.line([8, y, 13, y + 2], METAL)


def cube(name, top, side, bottom=SHEET):
    g.write_json(MODELS / ("block/%s.json" % name), {"parent": "minecraft:block/cube_bottom_top",
                                                     "textures": {"top": top, "side": side, "bottom": bottom}})


def states(block, variants):
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": variants})


def hearths():
    for block, glow_row in (("forge_hearth", 3), ("compressed_forge_hearth", 2)):
        sides = {k: texture("%s_side_%s" % (block, k), mouth(k)) for k in GLOW}
        tops = {k: texture("%s_top_%s" % (block, k), slots(k, glow_row)) for k in GLOW}
        for k, suffix in (("off", ""), ("on", "_lit"), ("white", "_seething")):
            cube(block + suffix, tops[k], sides[k])
        model = "%s:block/%s" % (M, block)
        states(block, {"blaze=" + v: {"model": model + s} for v, s in
                       (("none", ""), ("smouldering", ""), ("fading", "_lit"), ("kindled", "_lit"), ("seething", "_seething"))})
        g.block_item(block, model)


def workers():
    for block, painter, top_painter in (("ember_oven", mouth, lambda k: bands),
                                        ("heat_recovery_grate", lambda k: bands, lambda k: slots(k, 3))):
        for suffix, k in (("", "off"), ("_lit", "on")):
            cube(block + suffix, texture("%s_top%s" % (block, suffix), top_painter(k)),
                 texture("%s_side%s" % (block, suffix), painter(k)))
        model = "%s:block/%s" % (M, block)
        states(block, {"lit=false": {"model": model}, "lit=true": {"model": model + "_lit"}})
        g.block_item(block, model)


def box(frm, to, texture_key):
    return {"from": frm, "to": to, "faces": {f: {"texture": texture_key}
                                             for f in ("north", "south", "east", "west", "up", "down")}}


def element_model(name, textures, elements):
    g.write_json(MODELS / ("block/%s.json" % name), {"parent": "minecraft:block/block", "textures": textures,
                                                     "elements": elements})


def facing_states(block, lit):
    variants = {}
    for side, y in FACINGS:
        turn = {"y": y} if y else {}
        for suffix, key in ((("", ",lit=false"), ("_lit", ",lit=true")) if lit else (("", ""),)):
            variants["facing=%s%s" % (side, key)] = {"model": "%s:block/%s%s" % (M, block, suffix), **turn}
    states(block, variants)
    g.block_item(block, "%s:block/%s" % (M, block))


def conveyor():
    block = "hot_item_conveyor"
    belt = texture("conveyor_chain", chain)
    trough = box([0, 0, 0], [16, 11, 16], "#casing")
    trough["faces"]["up"]["texture"] = "#chain"
    rails = [box([x, 11, 0], [x + 1, 12, 16], "#sheet") for x in (0, 15)]
    element_model(block, {"casing": CASING, "sheet": SHEET, "chain": belt, "particle": SHEET}, [trough, *rails])
    facing_states(block, False)


def stoves():
    for suffix, k in (("", "off"), ("_lit", "on")):
        door = texture("stove_door" + suffix, mouth(k))
        body = texture("stove_body", bands)
        tex = {"door": door, "body": body, "sheet": SHEET, "particle": body}

        def fronted(frm, to):
            e = box(frm, to, "#body")
            e["faces"]["north"]["texture"] = "#door"
            return e

        element_model("silal_pot_belly_stove" + suffix, tex, [
            *[box([x, 0, z], [x + 2, 2, z + 2], "#sheet") for x in (3, 11) for z in (3, 11)],
            fronted([2, 2, 2], [14, 12, 14]), box([3, 12, 3], [13, 13, 13], "#sheet"), box([6, 13, 9], [10, 16, 13], "#sheet")])
        element_model("silal_range_stove" + suffix, tex, [
            fronted([0, 0, 0], [16, 13, 16]), box([0, 13, 0], [16, 14, 16], "#sheet"),
            box([2, 14, 2], [7, 15, 7], "#body"), box([9, 14, 2], [14, 15, 7], "#body"), box([0, 14, 13], [16, 16, 16], "#sheet")])
    for block in ("silal_pot_belly_stove", "silal_range_stove"):
        facing_states(block, True)


def items():
    for name, k in (("silal_heat_brick", None), ("glowing_silal_heat_brick", "on"), ("white_hot_silal_heat_brick", "white")):
        face = {None: METAL, "on": (214, 104, 44), "white": GLOW["white"]}[k]
        img = Image.new("RGBA", (16, 16))
        d = ImageDraw.Draw(img)
        d.polygon([(1, 7), (5, 4), (14, 4), (10, 7)], fill=tuple(min(255, c + 30) for c in face))
        d.rectangle([1, 7, 10, 12], fill=face)
        d.polygon([(10, 7), (14, 4), (14, 9), (10, 12)], fill=tuple(max(0, c - 35) for c in face))
        for x in (3, 6, 8):
            d.line([x, 8, x, 11], DARK)
        path = g.ASSETS / ("textures/item/%s.png" % name)
        img.save(path)
        g.write_json(MODELS / ("item/%s.json" % name),
                     {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/%s" % (M, name)}})


PLATE, BAR, CASE, MECH = "#%s:gated/plates/silal" % M, "silal_grate_bar", "silal_casing", "thermal_mechanism"

CRAFTING = {
    "forge_hearth": (["PBP", "FCF", "PMP"], {"P": PLATE, "B": BAR, "F": "firebricks", "C": CASE, "M": MECH}, 1),
    "compressed_forge_hearth": (["BBB", "SHS", " M "], {"B": BAR, "S": "silal_sheet_block", "H": "forge_hearth", "M": MECH}, 1),
    "ember_oven": (["BBB", "FCF", "PMP"], {"P": PLATE, "B": BAR, "F": "firebricks", "C": CASE, "M": MECH}, 1),
    "heat_recovery_grate": (["BBB", "PCP", " M "], {"P": PLATE, "B": BAR, "C": CASE, "M": MECH}, 1),
    "hot_item_conveyor": (["BBB", "PCP"], {"P": PLATE, "B": "create:shaft", "C": CASE}, 4),
    "silal_heat_brick": (["FF", "FB"], {"F": "firebricks", "B": BAR}, 4),
    "silal_pot_belly_stove": (["PBP", "P P", "PBP"], {"P": PLATE, "B": BAR}, 1),
    "silal_range_stove": (["BBB", "PFP", "PPP"], {"P": PLATE, "B": BAR, "F": "minecraft:furnace"}, 1),
}


def data():
    for result, (pattern, key, count) in CRAFTING.items():
        g.shaped("crafting/steel_variants/" + result, pattern, key, result, count)
    for block in BLOCKS:
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", BLOCKS)
    g.tag("minecraft:block/needs_iron_tool", BLOCKS)


ADVANCEMENTS = {
    "forge_hearth": ("Banked Fires", "Place a Forge Hearth"),
    "ember_oven": ("Heat to Go", "Place an Ember Oven"),
}


def advancements():
    lang = {}
    for name, (title, description) in ADVANCEMENTS.items():
        key = "advancements.%s.steel_variants.%s" % (M, name)
        lang[key + ".title"], lang[key + ".description"] = title, description
        g.write_json(g.DATA / ("advancement/steel_variants/%s.json" % name), {
            "display": {"icon": {"id": g.ref(name)}, "title": {"translate": key + ".title"},
                        "description": {"translate": key + ".description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "criteria": {"done": {"trigger": "minecraft:placed_block", "conditions": {"location": [
                {"condition": "minecraft:block_state_property", "block": g.ref(name)}]}}},
            "requirements": [["done"]], "parent": M + ":steel_variants/silal"})
    return lang


def lang():
    entries = advancements()
    for block, name in {"forge_hearth": "Forge Hearth", "compressed_forge_hearth": "Compressed Forge Hearth",
                        "ember_oven": "Ember Oven", "heat_recovery_grate": "Heat Recovery Grate",
                        "hot_item_conveyor": "Hot Item Conveyor", "silal_pot_belly_stove": "Silal Pot-Belly Stove",
                        "silal_range_stove": "Silal Range Stove"}.items():
        entries["block.%s.%s" % (M, block)] = name
    for item, name in {"silal_heat_brick": "Silal Heat Brick", "glowing_silal_heat_brick": "Glowing Silal Heat Brick",
                       "white_hot_silal_heat_brick": "White-Hot Silal Heat Brick"}.items():
        entries["item.%s.%s" % (M, item)] = name

    def tip(id_, summary, *pairs):
        entries.update(g.tooltip("block.%s.%s" % (M, id_), summary, *pairs))

    tip("forge_hearth", "Silal that _stores heat_ for later.",
        ("Over a heat source", "Charges, and passes the heat up."),
        ("Without one", "Spends stored heat only while the work above needs it."))
    tip("compressed_forge_hearth", "Stores _eight times_ as much heat.",
        ("Over a heat source", "Charges eight times as fast."))
    tip("ember_oven", "Soaks _Silal Heat Bricks_ until they glow.",
        ("Over a heat source", "Glowing bricks; Superheat gives White-Hot ones."))
    tip("heat_recovery_grate", "Gets the heat back out of a _hot brick_.",
        ("Beside a Forge Hearth", "Charges it and returns the cold brick."))
    tip("hot_item_conveyor", "A heat-proof _drag chain_ for dropped items.",
        ("When powered from below", "Drags items along and fills the inventory at its end."))
    tip("silal_pot_belly_stove", "A _decorative_ stove.", ("Right-click with an empty hand", "Lights or puts out the fire."))
    tip("silal_range_stove", "A _decorative_ kitchen range.", ("Right-click with an empty hand", "Lights or puts out the fire."))
    entries.update({
        "%s.forge_hearth.heat" % M: "Stored heat: %s / %s s",
        "%s.forge_hearth.superheat" % M: "Stored superheat: %s / %s s",
        "%s.heat_brick.progress" % M: "Progress: %s%% (%s in, %s out)",
        "%s.info.steel_variants.forge_hearth" % M:
            "Put the Forge Hearth on a Blaze Burner or heater and a Basin, machine or boiler on the Hearth. It passes the "
            "heat up and stores 120 s of heat (Compressed: 960 s) and 60 s of superheat (480 s). With the source gone it "
            "gives that back, only while the work above needs it. It does not charge from another Hearth.",
        "%s.info.steel_variants.heat_bricks" % M:
            "The Ember Oven bakes a Silal Heat Brick for 30 s over a heat source: Superheated the whole time gives a "
            "White-Hot brick, otherwise a Glowing one. A Heat Recovery Grate beside a Forge Hearth cools a brick in 5 s "
            "and adds 20 s of heat (White-Hot: superheat) to the Hearth, handing back the cold brick.",
        "%s.info.steel_variants.hot_item_conveyor" % M:
            "The Hot Item Conveyor (shaft below, 2 SU per RPM) drags dropped items the way it faces, faster with more "
            "speed, and puts them into the inventory after its last segment, such as an Ember Oven or a Grate.",
    })
    g.lang(entries)


if __name__ == "__main__":
    hearths()
    workers()
    conveyor()
    stoves()
    items()
    data()
    lang()
