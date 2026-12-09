#!/usr/bin/env python3
"""Generates the Coke Oven line's textures, models, blockstates, loot tables and recipes (Workshop stage 5).

Usage (from the repo root): python3 tools/workshop/gen_coke_oven.py

Textures (textures/block/, textures/item/): dark soot bricks (recoloured vanilla bricks), steel-grey Compressed bricks,
the controller's door in three states (unformed, formed, lit; drawn), the valves (a bronze or steel port on the
bricks), Coke and the Coke Block (recoloured coal), Treated Planks (tar-dark oak planks) and the Treated Wood Casing
with its connected sheet (Create's andesite casing through the same ramp).
Models/blockstates: everything for the oven blocks, Coke Block, Treated Planks, Casing, and the stairs/slab/fence/
fence gate of Treated Wood (vanilla's oak models and blockstates, copied with their names and planks texture swapped).
Loot tables: every block drops itself (double slabs two).
Recipes (THE OUTPUT IS GENERATED, do not hand-edit): the oven, valve and Treated Wood crafting recipes in
recipe/crafting/, the coking recipes in recipe/coking/, and the Create-type recipes in recipe/<type>/workshop/ that
belong to this stage (Treated Planks filling and mixing, the casing's item application, Coke steel).
Needs Pillow (textures only).
"""

import json
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (ASSETS, CLIENT_JAR, MOD, ROOT, TEXTURES, create_texture, luminance, minecraft_texture,
                             ramp_colour, recolour, save_texture, write_model)

DATA = ROOT / "src/main/resources/data" / MOD
RECIPES = DATA / "recipe"
BLOCKSTATES = ASSETS / "blockstates"
LOOT = DATA / "loot_table/blocks"

SOOT = [(0.0, (16, 12, 11)), (0.5, (50, 38, 34)), (1.0, (100, 80, 70))]
STEEL_BRICK = [(0.0, (26, 28, 34)), (0.5, (66, 72, 82)), (1.0, (124, 134, 146))]
COKE = [(0.0, (20, 22, 28)), (0.45, (68, 74, 86)), (0.8, (138, 148, 162)), (1.0, (214, 222, 232))]
TAR_WOOD = [(0.0, (12, 14, 10)), (0.5, (42, 38, 24)), (1.0, (84, 72, 46))]

OVEN_BLOCKS = ["coke_oven_bricks", "compressed_coke_oven_bricks", "coke_oven_controller", "compressed_coke_oven_controller",
               "coke_oven_valve", "compressed_coke_oven_valve", "coke_block", "treated_planks", "treated_wood_casing"]


# ---- Textures -----------------------------------------------------------------------------------------------------

def fixed_recolour(img, ramp, lo, hi):
    """Like workshop_common.recolour but with a given luminance range (so a plain tile and its connected sheet match)."""
    from PIL import Image
    out = Image.new("RGBA", img.size)
    src, px = img.load(), out.load()
    span = (hi - lo) or 1.0
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            px[x, y] = (0, 0, 0, 0) if p[3] == 0 else ramp_colour(ramp, (luminance(p) - lo) / span) + (p[3],)
    return out


def lum_range(img):
    lums = [luminance(p) for p in img.getdata() if p[3] > 0]
    return min(lums), max(lums)


def bricks_texture(compressed):
    if not compressed:
        return recolour(minecraft_texture("block/bricks"), SOOT)
    img = recolour(minecraft_texture("block/deepslate_bricks"), STEEL_BRICK)
    px = img.load()
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14), (7, 7), (8, 8)):
        px[x, y] = (176, 186, 198, 255)
    return img


def rect(px, x0, y0, x1, y1, colour):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = colour + (255,)


def door(compressed, state):
    """The controller's front: bricks with an iron door, a window slit and a grate; state is unformed/formed/lit."""
    img = bricks_texture(compressed).copy()
    px = img.load()
    frame = (110, 118, 130) if compressed else (84, 78, 74)
    frame_dark = (52, 56, 64) if compressed else (40, 36, 34)
    rect(px, 3, 2, 12, 14, frame)
    rect(px, 4, 3, 11, 14, frame_dark)
    # Window slit.
    if state == "unformed":
        slit, glow = (22, 20, 22), None
    elif state == "formed":
        slit, glow = (112, 38, 18), None
    else:
        slit, glow = (255, 176, 48), (255, 236, 130)
    rect(px, 5, 4, 10, 6, (14, 12, 14))
    rect(px, 5, 5, 10, 5, slit)
    if glow:
        rect(px, 6, 5, 9, 5, glow)
    # Grate: slats with the fire showing between them.
    for i, y in enumerate(range(8, 13)):
        if i % 2 == 0:
            rect(px, 5, y, 10, y, (60, 56, 56))
        elif state == "lit":
            rect(px, 5, y, 10, y, (230, 110, 24))
        elif state == "formed":
            rect(px, 5, y, 10, y, (70, 26, 16))
        else:
            rect(px, 5, y, 10, y, (22, 20, 22))
    # Handle.
    px[11, 9] = (196, 160, 96, 255)
    px[11, 10] = (150, 118, 66, 255)
    return img


def valve_texture(compressed):
    img = bricks_texture(compressed).copy()
    px = img.load()
    ring = [(0.0, (92, 100, 112)), (1.0, (196, 206, 218))] if compressed else [(0.0, (96, 56, 20)), (1.0, (214, 150, 76))]
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 5.4:
                t = 0.5 + ((x - 7.5) * -0.08 + (y - 7.5) * -0.12)
                px[x, y] = ramp_colour(ring, t) + (255,)
            if d <= 3.2:
                px[x, y] = (16, 12, 10, 255)
            if d <= 3.2 and x < 8 and y < 8:
                px[x, y] = (30, 24, 20, 255)
    return img


def textures():
    for compressed in (False, True):
        prefix = "compressed_" if compressed else ""
        save_texture("block/%scoke_oven_bricks" % prefix, bricks_texture(compressed))
        for state in ("unformed", "formed", "lit"):
            save_texture("block/%scoke_oven_controller_%s" % (prefix, state), door(compressed, state))
        save_texture("block/%scoke_oven_valve" % prefix, valve_texture(compressed))
    save_texture("item/coke", recolour(minecraft_texture("item/coal"), COKE))
    save_texture("block/coke_block", recolour(minecraft_texture("block/coal_block"), COKE))
    save_texture("block/treated_planks", recolour(minecraft_texture("block/oak_planks"), TAR_WOOD))
    plain = create_texture("block/andesite_casing")
    connected = create_texture("block/andesite_casing_connected")
    lo, hi = lum_range(connected)
    save_texture("block/treated_wood_casing", fixed_recolour(plain, TAR_WOOD, lo, hi))
    save_texture("block/treated_wood_casing_connected", fixed_recolour(connected, TAR_WOOD, lo, hi))


# ---- Models, blockstates, loot ------------------------------------------------------------------------------------

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def cube_all(block, texture):
    write_model("block/" + block, {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/%s" % (MOD, texture)}})
    write_json(BLOCKSTATES / (block + ".json"), {"variants": {"": {"model": "%s:block/%s" % (MOD, block)}}})
    item_block(block)


def item_block(block):
    write_json(ASSETS / "models/item" / (block + ".json"), {"parent": "%s:block/%s" % (MOD, block)})


def loot(block, double_slab=False):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}
    conditions = []
    if double_slab:
        entry["functions"] = [
            {"function": "minecraft:set_count", "add": False, "count": 2.0, "conditions": [
                {"condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block), "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
    else:
        conditions = [{"condition": "minecraft:survives_explosion"}]
    write_json(LOOT / (block + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry], "conditions": conditions}],
        "random_sequence": "%s:blocks/%s" % (MOD, block)})


def controller(compressed):
    prefix = "compressed_" if compressed else ""
    block = prefix + "coke_oven_controller"
    for state in ("unformed", "formed", "lit"):
        write_model("block/%s_%s" % (block, state), {
            "parent": "minecraft:block/cube",
            "textures": {
                "particle": "%s:block/%scoke_oven_bricks" % (MOD, prefix),
                "down": "%s:block/%scoke_oven_bricks" % (MOD, prefix), "up": "%s:block/%scoke_oven_bricks" % (MOD, prefix),
                "east": "%s:block/%scoke_oven_bricks" % (MOD, prefix), "south": "%s:block/%scoke_oven_bricks" % (MOD, prefix),
                "west": "%s:block/%scoke_oven_bricks" % (MOD, prefix),
                "north": "%s:block/%s_%s" % (MOD, block, state)}})
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for formed in ("false", "true"):
            for lit in ("false", "true"):
                state = "lit" if lit == "true" else "formed" if formed == "true" else "unformed"
                v = {"model": "%s:block/%s_%s" % (MOD, block, state)}
                if y:
                    v["y"] = y
                variants["facing=%s,formed=%s,lit=%s" % (facing, formed, lit)] = v
    write_json(BLOCKSTATES / (block + ".json"), {"variants": variants})
    write_json(ASSETS / "models/item" / (block + ".json"), {"parent": "%s:block/%s_formed" % (MOD, block)})
    loot(block)


def convert(obj):
    """Vanilla oak models/blockstates -> ours: oak_planks is our planks texture/model, every other oak_ name becomes treated_."""
    text = json.dumps(obj)
    text = text.replace("minecraft:block/oak_planks", "%s:block/treated_planks" % MOD)
    text = text.replace("minecraft:block/oak_", "%s:block/treated_" % MOD)
    return json.loads(text)


def treated_wood():
    cube_all("treated_planks", "treated_planks")
    cube_all("treated_wood_casing", "treated_wood_casing")
    with zipfile.ZipFile(CLIENT_JAR) as z:
        def vanilla(path):
            return json.loads(z.read(path))
        for block in ("stairs", "slab", "fence", "fence_gate"):
            write_json(BLOCKSTATES / ("treated_%s.json" % block), convert(vanilla("assets/minecraft/blockstates/oak_%s.json" % block)))
        for model in ("stairs", "stairs_inner", "stairs_outer", "slab", "slab_top", "fence_post", "fence_side", "fence_inventory",
                      "fence_gate", "fence_gate_open", "fence_gate_wall", "fence_gate_wall_open"):
            write_model("block/treated_" + model, convert(vanilla("assets/minecraft/models/block/oak_%s.json" % model)))
    for block in ("stairs", "slab", "fence_gate"):
        item_block("treated_" + block)
    write_json(ASSETS / "models/item/treated_fence.json", {"parent": "%s:block/treated_fence_inventory" % MOD})
    for block in ("planks", "stairs", "fence", "fence_gate", "wood_casing"):
        loot("treated_" + block)
    loot("treated_slab", double_slab=True)


def models():
    for compressed in (False, True):
        prefix = "compressed_" if compressed else ""
        cube_all(prefix + "coke_oven_bricks", prefix + "coke_oven_bricks")
        loot(prefix + "coke_oven_bricks")
        cube_all(prefix + "coke_oven_valve", prefix + "coke_oven_valve")
        loot(prefix + "coke_oven_valve")
        controller(compressed)
    cube_all("coke_block", "coke_block")
    loot("coke_block")
    write_json(ASSETS / "models/item/coke.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/coke" % MOD}})
    treated_wood()


# ---- Recipes ------------------------------------------------------------------------------------------------------

def item(id_):
    return {"item": id_}


def tag(id_):
    return {"tag": id_}


def result(id_, count=None, amount=None, chance=None):
    r = {"id": id_}
    if count:
        r["count"] = count
    if amount:
        r["amount"] = amount
    if chance is not None:
        r["chance"] = chance
    return r


def fluid(id_, amount):
    return {"type": "neoforge:single", "fluid": id_, "amount": amount}


def shaped(name, pattern, key, out, count=1):
    write_json(RECIPES / "crafting" / (name + ".json"), {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"count": count, "id": MOD + ":" + out}})


def shapeless(name, ingredients, out, count=1):
    write_json(RECIPES / "crafting" / (name + ".json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
        "result": {"count": count, "id": MOD + ":" + out}})


def create_recipe(type_, name, body):
    write_json(RECIPES / type_ / "workshop" / (name + ".json"), {"type": "create:" + type_, **body})


def recipes():
    # The oven.
    shaped("coke_oven_bricks", ["SC", "CS"], {"S": item(MOD + ":slag_bricks"), "C": item("minecraft:clay_ball")},
           "coke_oven_bricks", 2)
    shaped("coke_oven_controller", ["BUB", "CFC", "CCC"],
           {"B": tag("createevenmorerecipes:gated/plates/bronze"), "U": item(MOD + ":bronze_bushing"), "C": item(MOD + ":coke_oven_bricks"), "F": item("minecraft:blast_furnace")},
           "coke_oven_controller")
    shapeless("coke_oven_valve", [item(MOD + ":coke_oven_bricks"), item("create:fluid_pipe"), tag("createevenmorerecipes:gated/plates/bronze"),
                                  item(MOD + ":bronze_bushing")],
              "coke_oven_valve")
    shaped("compressed_coke_oven_bricks", ["BBB", "BSB", "BBB"],
           {"B": item(MOD + ":coke_oven_bricks"), "S": item(MOD + ":steel_sheet_block")}, "compressed_coke_oven_bricks", 8)
    shaped("compressed_coke_oven_controller", ["SSS", "BXB", "GTG"],
           {"S": item(MOD + ":steel_sheet_block"), "T": tag("createevenmorerecipes:gated/bolts/steel"), "B": item(MOD + ":compressed_coke_oven_bricks"),
            "X": item(MOD + ":coke_oven_controller"), "G": item(MOD + ":steel_gear")}, "compressed_coke_oven_controller")
    shapeless("compressed_coke_oven_valve", [item(MOD + ":coke_oven_valve"), item(MOD + ":compressed_coke_oven_bricks"),
                                             item(MOD + ":steel_sheet_block"), tag("createevenmorerecipes:gated/bolts/steel")],
              "compressed_coke_oven_valve")
    # Coke.
    shaped("coke_block", ["CCC", "CCC", "CCC"], {"C": tag("c:coal_coke")}, "coke_block")
    shapeless("coke_from_block", [item(MOD + ":coke_block")], "coke", 9)

    coking = RECIPES / "coking"
    # (name, ingredient, item results, Creosote mB, Coke Oven Gas mB (0 = none), ticks)
    for name, ingredient, items, mb, gas, time in (
            ("coal", item("minecraft:coal"), [result(MOD + ":coke")], 250, 100, 600),
            ("charcoal", item("minecraft:charcoal"), [result(MOD + ":coke")], 100, 0, 600),
            ("logs", tag("minecraft:logs_that_burn"), [result("minecraft:charcoal")], 250, 0, 400),
            ("coal_block", item("minecraft:coal_block"), [result(MOD + ":coke_block")], 2250, 900, 5400)):
        fluids = [result(MOD + ":creosote", amount=mb)]
        if gas:
            fluids.append(result(MOD + ":coke_oven_gas", amount=gas))
        write_json(coking / (name + ".json"), {
            "type": MOD + ":coking", "ingredients": [ingredient],
            "results": items + fluids, "processing_time": time})
    # Steel with Coke (superheated like the coal recipe).
    create_recipe("mixing", "steel_ingot_from_coke", {
        "ingredients": [tag("c:ingots/iron"), tag("c:ingots/iron"), tag("c:coal_coke")],
        "results": [result(MOD + ":steel_ingot")], "heat_requirement": "superheated"})

    # Treated Wood.
    create_recipe("filling", "treated_planks", {
        "ingredients": [tag("minecraft:planks"), fluid(MOD + ":creosote", 50)],
        "results": [result(MOD + ":treated_planks")]})
    create_recipe("mixing", "treated_planks", {
        "ingredients": [tag("minecraft:planks")] * 8 + [fluid(MOD + ":creosote", 400)],
        "results": [result(MOD + ":treated_planks", count=8)]})
    create_recipe("item_application", "treated_wood_casing", {
        "ingredients": [item(MOD + ":treated_planks"), item("create:andesite_alloy")],
        "results": [result(MOD + ":treated_wood_casing")]})
    create_recipe("cutting", "treated_slab", {
        "ingredients": [item(MOD + ":treated_planks")], "processing_time": 50,
        "results": [result(MOD + ":treated_slab", count=2)]})
    create_recipe("cutting", "treated_stairs", {
        "ingredients": [item(MOD + ":treated_planks")], "processing_time": 50,
        "results": [result(MOD + ":treated_stairs")]})
    planks = {"P": item(MOD + ":treated_planks")}
    shaped("treated_stairs", ["P  ", "PP ", "PPP"], planks, "treated_stairs", 4)
    shaped("treated_slab", ["PPP"], planks, "treated_slab", 6)
    shaped("treated_fence", ["PSP", "PSP"], {**planks, "S": tag("c:rods/wooden")}, "treated_fence", 3)
    shaped("treated_fence_gate", ["SPS", "SPS"], {**planks, "S": tag("c:rods/wooden")}, "treated_fence_gate")

    # Coke burns for twice as long as coal (a Block of Coke as long as ten Coke).
    # The data map is shared with other stages (Dried Peat): merge our entries, never overwrite the file.
    fuels_path = DATA.parent / "neoforge/data_maps/item/furnace_fuels.json"
    fuels = json.loads(fuels_path.read_text()) if fuels_path.exists() else {"values": {}}
    fuels["values"].update({MOD + ":coke": {"burn_time": 3200}, MOD + ":coke_block": {"burn_time": 32000}})
    # Millworks M3 Kitchen: Tallow burns 800 ticks.
    fuels["values"][MOD + ":tallow"] = {"burn_time": 800}
    write_json(fuels_path, fuels)


def main():
    textures()
    models()
    recipes()
    print("Coke Oven assets and recipes written.")


if __name__ == "__main__":
    main()
