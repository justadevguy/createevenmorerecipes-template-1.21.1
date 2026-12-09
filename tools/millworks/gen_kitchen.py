#!/usr/bin/env python3
"""Generates the Millworks M3 Kitchen assets and recipes (Cooking Range, Pressure Cooker, Rendering Vat, Tallow, Soap).

Usage (from the repo root): python3 tools/millworks/gen_kitchen.py   (needs Pillow; a rerun leaves git status clean)

Writes:
- textures/block/millworks/{cast_iron_plate,cooking_range_{front,front_lit,side,top},pressure_gauge_face,rendering_fat}.png
  (drawn in the Cast Iron palette), textures/item/millworks/{tallow,soap}.png, textures/gui/cooking_range.png
- models/block/<id>/..., models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json for
  cooking_range (+ lit), pressure_cooker (+ shaft partial), rendering_vat (+ shaft partial)
- recipe/pressure_cooking/*, recipe/rendering/*, recipe/mixing/millworks/soap, recipe/crafting/millworks/*
Tallow's furnace fuel entry is written by tools/workshop/gen_coke_oven.py (it owns the data map). Lang is hand-written.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, save_texture, write_model  # noqa: E402

DATA = ROOT / "src/main/resources/data" / MOD
RECIPES = DATA / "recipe"

# Cast Iron graphite palette.
G0, G1, G2, G3 = (0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


# ---- Textures -------------------------------------------------------------------------------------------------------

def plate(seed, size=16):
    """Hammered cast iron: graphite noise with a darker 1 px edge and a rivet in each corner."""
    from PIL import Image
    rng = random.Random(seed)
    img = Image.new("RGBA", (size, size))
    px = img.load()
    for y in range(size):
        for x in range(size):
            px[x, y] = rng.choice([G1, G1, G2, G1, G2, G3 if rng.random() < 0.15 else G2]) + (255,)
    for i in range(size):
        for edge in ((i, 0), (i, size - 1), (0, i), (size - 1, i)):
            px[edge] = G0 + (255,)
    for cx, cy in ((2, 2), (size - 3, 2), (2, size - 3), (size - 3, size - 3)):
        px[cx, cy] = G3 + (255,)
        px[cx + 1, cy + 1] = G0 + (255,)
    return img


def range_front(lit):
    """The oven door: a plate with a framed window and a handle; the lit window glows orange."""
    img = plate(11)
    px = img.load()
    glass = [(0xE0, 0x7A, 0x1F), (0xF2, 0xA8, 0x3A), (0xFF, 0xD0, 0x70)] if lit else [(0x10, 0x10, 0x12), (0x18, 0x19, 0x1C), (0x22, 0x23, 0x27)]
    for y in range(4, 11):
        for x in range(3, 13):
            px[x, y] = glass[0 if y > 8 else 1 if y > 6 else 2 if lit else 1] + (255,)
    for x in range(2, 14):
        px[x, 3] = G3 + (255,)
        px[x, 11] = G0 + (255,)
    for y in range(3, 12):
        px[2, y] = G3 + (255,)
        px[13, y] = G0 + (255,)
    for x in range(4, 12):
        px[x, 13] = G3 + (255,)
        px[x, 14] = G0 + (255,)
    for x in range(1, 15):
        px[x, 1] = G3 + (255,)
    return img


def range_top():
    """The hob: four round plates on a plate."""
    img = plate(13)
    px = img.load()
    for cx, cy in ((4, 4), (11, 4), (4, 11), (11, 11)):
        for y in range(16):
            for x in range(16):
                d = (x - cx + 0.5) ** 2 + (y - cy + 0.5) ** 2
                if d <= 7.5:
                    px[x, y] = G0 + (255,) if d > 5.5 else G1 + (255,) if d > 2.0 else G2 + (255,)
    return img


def gauge_face():
    """A pressure gauge: a cream dial in an iron frame, with a needle and ticks."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), G1 + (255,))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = (x - 7.5) ** 2 + (y - 7.5) ** 2
            if d <= 36:
                px[x, y] = (0xE9, 0xE2, 0xC8, 255) if d <= 30 else G3 + (255,)
    for i in range(0, 5):
        px[3 + i * 2, 4 + abs(i - 2)] = (0x7A, 0x2A, 0x20, 255)
    for k in range(5):
        px[7 + k // 2 + (k % 2), 7 - k] = (0x1E, 0x1F, 0x22, 255)
    px[7, 8] = G0 + (255,)
    px[8, 8] = G0 + (255,)
    return img


def fat_surface():
    """Rendering fat: a pale yellow-cream surface with little bubbles."""
    from PIL import Image
    rng = random.Random(21)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    base = [(0xD9, 0xC9, 0x8A), (0xE4, 0xD6, 0x9C), (0xCB, 0xB8, 0x74)]
    for y in range(16):
        for x in range(16):
            px[x, y] = rng.choice(base) + (255,)
    for _ in range(7):
        x, y = rng.randint(1, 14), rng.randint(1, 14)
        px[x, y] = (0xF6, 0xEE, 0xCC, 255)
        px[x + 1, y] = (0xB0, 0x9A, 0x58, 255)
    return img


def item_icon(kind):
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    if kind == "tallow":
        # A lump of pale fat, lit from the top left.
        rng = random.Random(5)
        for y in range(16):
            for x in range(16):
                dx, dy = (x - 7.5) / 6.0, (y - 9.0) / 4.6
                d = dx * dx + dy * dy
                if d <= 1.0:
                    tone = 0 if d > 0.8 else 2 if (dx + dy) < -0.6 else 1
                    px[x, y] = [(0xC9, 0xB5, 0x80), (0xE8, 0xDB, 0xAE), (0xF8, 0xF1, 0xD2)][tone] + (255,)
        for _ in range(5):
            x, y = rng.randint(4, 11), rng.randint(7, 11)
            if px[x, y][3]:
                px[x, y] = (0xB7, 0xA2, 0x6C, 255)
        for y in range(15, 0, -1):
            for x in range(16):
                if px[x, y][3] == 0 and px[x, y - 1][3] > 0:
                    px[x, y] = (0x7E, 0x6D, 0x44, 255)
    else:
        # A bar of soap, tilted slightly, pale blue-green with a shine.
        for y in range(5, 12):
            for x in range(2, 14):
                edge = x in (2, 13) or y in (5, 11)
                px[x, y] = (0x6F, 0xA9, 0x9F, 255) if edge else (0xB5, 0xE3, 0xD8, 255)
        for x in range(4, 9):
            px[x, 7] = (0xF2, 0xFF, 0xFB, 255)
        for x in range(2, 14):
            px[x, 12] = (0x4C, 0x7F, 0x76, 255)
        for x in (6, 7, 8, 9):
            px[x, 9] = (0x8C, 0xC4, 0xB8, 255)
    return img


def gui():
    """The Cooking Range screen: panel and slots (176x166) plus the filled arrow (176,0) and the lit flame (176,16)."""
    from PIL import Image
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    px = img.load()
    light, mid, dark, black = (0xFF, 0xFF, 0xFF), (0xC6, 0xC6, 0xC6), (0x55, 0x55, 0x55), (0x37, 0x37, 0x37)
    for y in range(166):
        for x in range(176):
            px[x, y] = mid + (255,)
    for i in range(176):
        px[i, 0] = black + (255,)
        px[i, 165] = black + (255,)
        px[i, 1] = light + (255,)
        px[i, 164] = dark + (255,)
    for i in range(166):
        px[0, i] = black + (255,)
        px[175, i] = black + (255,)
        px[1, i] = light + (255,)
        px[174, i] = dark + (255,)

    def slot(x, y):
        for j in range(-1, 17):
            for i in range(-1, 17):
                px[x + i, y + j] = (0x8B, 0x8B, 0x8B, 255)
        for i in range(-1, 17):
            px[x + i, y - 1] = black + (255,)
            px[x - 1, y + i] = black + (255,)
            px[x + i, y + 16] = light + (255,)
            px[x + 16, y + i] = light + (255,)

    for row in range(2):
        for col in range(3):
            slot(36 + col * 18, 17 + row * 18)
            slot(116 + col * 18, 17 + row * 18)
    slot(8, 17)
    slot(8, 53)
    for row in range(3):
        for col in range(9):
            slot(8 + col * 18, 84 + row * 18)
    for col in range(9):
        slot(8 + col * 18, 142)

    def arrow(ox, oy, colour):
        for y in range(16):
            for x in range(22):
                shaft = 5 <= y <= 10 and x <= 14
                head = x >= 14 and abs(y - 7.5) <= (22 - x) * 0.95
                if shaft or head:
                    px[ox + x, oy + y] = colour + (255,)

    arrow(92, 27, dark)
    arrow(176, 0, (0xE8, 0x83, 0x00))

    def flame(ox, oy, colour_fn):
        for y in range(14):
            for x in range(14):
                half = 6.5 * (1 - abs(y - 8) / 8.0) if y >= 3 else (y + 1) * 0.8
                if abs(x - 6.5) <= max(0.0, half - (0.0 if y > 4 else 0.5)):
                    px[ox + x, oy + y] = colour_fn(y, x) + (255,)

    flame(9, 36, lambda y, x: (0x4A, 0x4A, 0x4A))
    flame(176, 16, lambda y, x: (0xFF, 0xD0, 0x40) if y > 9 and abs(x - 6.5) < 2.5 else (0xE8, 0x83, 0x00) if y > 5 else (0xD2, 0x3C, 0x10))
    return img


def textures():
    save_texture("block/millworks/cast_iron_plate", plate(7))
    save_texture("block/millworks/cooking_range_side", plate(9))
    save_texture("block/millworks/cooking_range_front", range_front(False))
    save_texture("block/millworks/cooking_range_front_lit", range_front(True))
    save_texture("block/millworks/cooking_range_top", range_top())
    save_texture("block/millworks/pressure_gauge_face", gauge_face())
    save_texture("block/millworks/rendering_fat", fat_surface())
    save_texture("item/millworks/tallow", item_icon("tallow"))
    save_texture("item/millworks/soap", item_icon("soap"))
    save_texture("gui/cooking_range", gui())


# ---- Models, blockstates, loot ---------------------------------------------------------------------------------------

def tex(name):
    return "%s:block/millworks/%s" % (MOD, name)


SHAFT_TEXTURES = {"axis": "create:block/axis", "axis_top": "create:block/axis_top", "particle": tex("cast_iron_plate")}


def shaft_elements():
    return [box([6, 0, 6], [10, 3, 10], {"north": "#axis", "east": "#axis", "south": "#axis", "west": "#axis",
                                          "up": "#axis_top", "down": "#axis_top"},
                uv={"north": [6, 0, 10, 16], "east": [6, 0, 10, 16], "south": [6, 0, 10, 16], "west": [6, 0, 10, 16],
                    "up": [6, 6, 10, 10], "down": [6, 6, 10, 10]}, name="shaft")]


def range_models():
    for lit in (False, True):
        front = "#front_lit" if lit else "#front"
        faces = {"north": front, "south": "#side", "east": "#side", "west": "#side", "up": "#top", "down": "#side"}
        write_model("block/cooking_range/block" + ("_lit" if lit else ""), {
            "parent": "minecraft:block/block",
            "textures": {"front": tex("cooking_range_front"), "front_lit": tex("cooking_range_front_lit"),
                         "side": tex("cooking_range_side"), "top": tex("cooking_range_top"),
                         "particle": tex("cooking_range_side")},
            "elements": [box([0, 0, 0], [16, 16, 16], faces)]})
    write_model("item/cooking_range", {"parent": "%s:block/cooking_range/block" % MOD})


def cooker_elements():
    p = "#plate"
    e = [box([1, 3, 1], [15, 12, 15], p, name="body"),
         box([0, 12, 0], [16, 14, 16], p, name="lid"),
         box([6, 14, 6], [10, 16, 10], p, name="knob"),
         box([0, 4, 5], [1, 11, 11], p, name="clamp_w"), box([15, 4, 5], [16, 11, 11], p, name="clamp_e"),
         box([1, 3, 1], [15, 4, 15], p, name="band")]
    # The gauge sits on the front (north) face; the front is -z.
    e.append(box([5, 6, -0.5], [11, 12, 1], {"north": "#gauge", "east": p, "south": p, "west": p, "up": p, "down": p},
                 uv={"north": [0, 0, 16, 16]}, name="gauge"))
    return e


def vat_elements():
    p = "#plate"
    e = [box([0, 3, 0], [16, 5, 16], p, name="floor"),
         box([0, 5, 0], [16, 14, 2], p, name="wall_n"), box([0, 5, 14], [16, 14, 16], p, name="wall_s"),
         box([0, 5, 2], [2, 14, 14], p, name="wall_w"), box([14, 5, 2], [16, 14, 14], p, name="wall_e"),
         box([2, 5, 2], [14, 11, 14], "#fat", faces=("up",), name="fat"),
         box([0, 14, 0], [16, 15, 2], p, name="rim_n"), box([0, 14, 14], [16, 15, 16], p, name="rim_s"),
         box([0, 14, 2], [2, 15, 14], p, name="rim_w"), box([14, 14, 2], [16, 15, 14], p, name="rim_e"),
         # A tap on the front (north) face.
         box([6, 6, -1], [10, 9, 0], p, name="tap")]
    return e


def machine_models(block_id, elements, extra_textures):
    textures_ = {"plate": tex("cast_iron_plate"), "particle": tex("cast_iron_plate"), **extra_textures}
    frame = {"parent": "minecraft:block/block", "textures": textures_, "elements": elements}
    write_model("block/%s/block" % block_id, frame)
    write_model("block/%s/shaft" % block_id, {"parent": "minecraft:block/block", "textures": SHAFT_TEXTURES,
                                              "elements": shaft_elements()})
    write_model("block/%s/item" % block_id, {"parent": "minecraft:block/block", "textures": {**textures_, **SHAFT_TEXTURES},
                                             "elements": elements + shaft_elements()})
    write_model("item/%s" % block_id, {"parent": "%s:block/%s/item" % (MOD, block_id)})


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}


def blockstates():
    variants = {}
    for facing, y in TURNS.items():
        for lit in ("false", "true"):
            v = {"model": "%s:block/cooking_range/block%s" % (MOD, "_lit" if lit == "true" else "")}
            if y:
                v["y"] = y
            variants["facing=%s,lit=%s" % (facing, lit)] = v
    write_json(ASSETS / "blockstates/cooking_range.json", {"variants": variants})
    for block_id in ("pressure_cooker", "rendering_vat"):
        variants = {}
        for facing, y in TURNS.items():
            v = {"model": "%s:block/%s/block" % (MOD, block_id)}
            if y:
                v["y"] = y
            variants["facing=" + facing] = v
        write_json(ASSETS / ("blockstates/%s.json" % block_id), {"variants": variants})


def loot(block_id):
    write_json(DATA / ("loot_table/blocks/%s.json" % block_id), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id)})


def models():
    range_models()
    machine_models("pressure_cooker", cooker_elements(), {"gauge": tex("pressure_gauge_face")})
    machine_models("rendering_vat", vat_elements(), {"fat": tex("rendering_fat")})
    blockstates()
    for block_id in ("cooking_range", "pressure_cooker", "rendering_vat"):
        loot(block_id)
    for item in ("tallow", "soap"):
        write_json(ASSETS / ("models/item/%s.json" % item),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/millworks/%s" % (MOD, item)}})


# ---- Recipes ---------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def water(amount):
    return {"type": "neoforge:single", "fluid": "minecraft:water", "amount": amount}


def result(i, count=1, chance=None):
    r = {"id": i}
    if count != 1:
        r["count"] = count
    if chance is not None:
        r["chance"] = chance
    return r


def processing(kind, name, ingredients, results, time, heat="heated"):
    recipe = {"type": "%s:%s" % (MOD, kind)}
    if heat:
        recipe["heat_requirement"] = heat
    recipe.update({"processing_time": time, "ingredients": ingredients, "results": results})
    write_json(RECIPES / kind / (name + ".json"), recipe)


def cooker_recipes():
    mc = lambda i: "minecraft:" + i
    processing("pressure_cooking", "rabbit_stew", [item(mc("rabbit")), item(mc("carrot")), item(mc("bowl")), water(250)],
               [result(mc("rabbit_stew"))], 100)
    processing("pressure_cooking", "mushroom_stew", [item(mc("brown_mushroom")), item(mc("red_mushroom")), item(mc("bowl")), water(100)],
               [result(mc("mushroom_stew"))], 60)
    processing("pressure_cooking", "beetroot_soup", [item(mc("beetroot")), item(mc("beetroot")), item(mc("bowl")), water(100)],
               [result(mc("beetroot_soup"))], 80)
    processing("pressure_cooking", "bone_broth", [item(mc("bone")), water(250)], [result(mc("bone_meal"), 6)], 100)
    processing("pressure_cooking", "tenderised_leather", [item(mc("rotten_flesh")), item(mc("rotten_flesh")), water(250)],
               [result(mc("leather"))], 200)
    for meat in ("beef", "porkchop", "chicken", "mutton", "rabbit", "cod", "salmon"):
        processing("pressure_cooking", "bulk_" + meat, [item(mc(meat))] * 3 + [water(100)], [result(mc("cooked_" + meat), 3)], 60)
    soap = item("%s:soap" % MOD)
    processing("pressure_cooking", "laundry_wool", [soap, tag("minecraft:wool"), water(100)], [result(mc("white_wool"))], 40, None)
    processing("pressure_cooking", "laundry_carpet", [soap, tag("minecraft:wool_carpets"), water(100)], [result(mc("white_carpet"))], 40, None)
    processing("pressure_cooking", "laundry_bed", [soap, tag("minecraft:beds"), water(100)], [result(mc("white_bed"))], 40, None)


def rendering_recipes():
    mc = lambda i: "minecraft:" + i
    tallow = "%s:tallow" % MOD
    processing("rendering", "tallow_from_rotten_flesh", [item(mc("rotten_flesh"))] * 4 + [water(100)],
               [result(tallow), result(mc("leather"), chance=0.5)], 160)
    processing("rendering", "tallow_from_bone", [item(mc("bone"))] * 2 + [water(100)],
               [result(tallow), result(mc("bone_meal"), 4)], 120)
    for meat in ("beef", "porkchop", "mutton"):
        processing("rendering", "tallow_from_" + meat, [item(mc(meat))] * 2 + [water(100)], [result(tallow, 2)], 100)


def other_recipes():
    tallow = "%s:tallow" % MOD
    write_json(RECIPES / "mixing/millworks/soap.json", {
        "type": "create:mixing", "heat_requirement": "heated",
        "ingredients": [item(tallow), item(tallow), item("minecraft:kelp"), water(250)],
        "results": [result("%s:soap" % MOD, 2)]})
    cast = {"S": tag("createevenmorerecipes:gated/plates/cast_iron"), "I": tag("createevenmorerecipes:gated/ingots/cast_iron")}

    def shaped(name, pattern, key, out, count=1):
        write_json(RECIPES / ("crafting/millworks/%s.json" % name), {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": out}})

    shaped("tallow_candle", ["S", "T"], {"S": item("minecraft:string"), "T": item(tallow)}, "minecraft:candle", 2)
    shaped("cooking_range", ["SSS", "IFI", "III"], {**cast, "F": item("minecraft:smoker")}, "%s:cooking_range" % MOD)
    shaped("pressure_cooker", ["CGC", "C C", "CKC"],
           {"C": cast["S"], "G": item("%s:pressure_gauge" % MOD), "K": item("create:basin")}, "%s:pressure_cooker" % MOD)
    shaped("rendering_vat", ["C C", "CTC", "CKC"],
           {"C": cast["S"], "T": item("create:fluid_tank"), "K": item("create:basin")}, "%s:rendering_vat" % MOD)


def main():
    textures()
    models()
    cooker_recipes()
    rendering_recipes()
    other_recipes()
    print("Kitchen assets and recipes written.")


if __name__ == "__main__":
    main()
