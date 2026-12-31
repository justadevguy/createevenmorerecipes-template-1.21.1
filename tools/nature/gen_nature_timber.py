#!/usr/bin/env python3
"""Nature update, stage 3 (Timber and plant materials): Sawmill + Compressed Sawmill and the plant materials.

Writes: Sawmill models / blockstates / item models / loot tables / Compressed textures / crafting recipes; textures and
models of sawdust, plant_fibre, wood_pulp, bioplastic_sheet, particle_board, bioplastic_block (+ blockstates, loot);
recipe/sawmilling/ (one per log type), recipe/crushing/nature/, recipe/weaving/plant_fibre_string.json,
recipe/mixing/nature/{wood_pulp_from_sawdust,wood_pulp_from_fibre,bioplastic_sheet}.json,
recipe/pressing/nature/paper_from_pulp.json, recipe/compacting/nature/particle_board.json,
recipe/fermenting/wood_mash.json, recipe/crafting/nature/{bioplastic_block,bioplastic_sheets}.json.
Needs Pillow and the cached jars. Rerun after editing; a run leaves git status clean.
"""
import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (BRONZE, DARK_COPPER, MOD, ROOT, ASSETS, box, child_model, create_texture, minecraft_texture,
                             recolour, save_texture, write_model)  # noqa: E402

from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
COMMON = {"casing": "create:block/andesite_casing", "axis": "create:block/axis", "axis_top": "create:block/axis_top"}
TEX = COMMON | {"bed": "minecraft:block/stripped_oak_log", "blade": "minecraft:block/iron_block",
                "particle": "minecraft:block/stripped_oak_log"}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


# ---- Textures ---------------------------------------------------------------------------------------------------------

def heap(palette, seed, flecks):
    """A small heap of grains: dark rim, mid body, light top."""
    dark, mid, light = palette
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(5, 14):
        half = int(2 + (y - 5) * 0.7)
        for x in range(8 - half, 8 + half):
            t = rnd.random()
            px[x, y] = (light if (y < 8 and t > 0.5) else mid if t > 0.25 else dark) + (255,)
    for _ in range(flecks):
        x, y = rnd.randrange(3, 13), rnd.randrange(7, 13)
        if px[x, y][3]:
            px[x, y] = light + (255,)
    return img


def strands(palette, seed):
    """Loose wavy fibre strands lying across the item."""
    dark, mid, light = palette
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(seed)
    for i in range(7):
        y0 = 3 + i * 2
        phase = rnd.random() * 6
        tone = (light, mid, dark)[i % 3]
        for x in range(2, 14):
            y = y0 + (1 if int((x + phase) / 3) % 2 else 0)
            if 0 <= y < 16:
                px[x, y] = tone + (255,)
    return img


def lump(palette, seed):
    dark, mid, light = palette
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(4, 13):
        for x in range(3, 13):
            d = ((x - 7.5) ** 2) / 24 + ((y - 8) ** 2) / 14
            if d <= 1:
                px[x, y] = (light if d < 0.35 and rnd.random() > 0.4 else mid if rnd.random() > 0.2 else dark) + (255,)
    return img


def sheet(palette, seed):
    dark, mid, light = palette
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(3, 14):
        for x in range(3, 14):
            edge = x in (3, 13) or y in (3, 13)
            px[x, y] = (dark if edge else light if (x + y) % 5 == 0 else mid) + (230,)
    return img


def chips(palette, seed, count):
    dark, mid, light = palette
    img = Image.new("RGBA", (16, 16), mid + (255,))
    px = img.load()
    rnd = random.Random(seed)
    for _ in range(count):
        x, y, w = rnd.randrange(16), rnd.randrange(16), rnd.randrange(1, 4)
        tone = rnd.choice((dark, light))
        for dx in range(w):
            px[(x + dx) % 16, y] = tone + (255,)
    return img


def panel(palette, seed):
    dark, mid, light = palette
    img = Image.new("RGBA", (16, 16), mid + (255,))
    px = img.load()
    for i in range(16):
        for j in range(16):
            if i in (0, 15) or j in (0, 15):
                px[i, j] = dark + (255,)
            elif (i + j) % 7 == 0:
                px[i, j] = light + (255,)
    return img


# ---- Sawmill models ---------------------------------------------------------------------------------------------------

def shaft(top):
    side, end = [7, 0, 9, 16], [7, 7, 9, 9]
    faces = {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"}
    return [box([7, 4, 7], [9, top, 9], faces,
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")]


def frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 14, z + 2], "#casing", name="post%d" % i))
    e += [box([2, 4, 3], [14, 6, 5], "#bed", name="rail_a"), box([2, 4, 11], [14, 6, 13], "#bed", name="rail_b"),
          box([0, 13, 0], [16, 16, 2], "#casing", name="lid_n"), box([0, 13, 14], [16, 16, 16], "#casing", name="lid_s"),
          box([0, 13, 2], [2, 16, 14], "#casing", name="lid_w"), box([14, 13, 2], [16, 16, 14], "#casing", name="lid_e")]
    return e


def blade():
    """A roughly round saw disc (three overlapping plates) with four teeth."""
    e = shaft(11) + [box([4, 8, 2], [12, 9, 14], "#blade", name="disc_a"), box([2, 8, 4], [14, 9, 12], "#blade", name="disc_b"),
                     box([3, 8, 3], [13, 9, 13], "#blade", name="disc_c")]
    for i, (x, z) in enumerate([(7, 1), (7, 14), (1, 7), (14, 7)]):
        e.append(box([x, 8, z], [x + 1, 9, z + 1], "#blade", name="tooth%d" % i))
    return e


def model(elements, keys):
    return {"parent": "minecraft:block/block", "textures": {k: TEX[k] for k in keys} | {"particle": TEX["particle"]},
            "elements": elements}


def main():
    # Sawmill
    fr, part = frame(), blade()
    fk, pk = ("casing", "bed"), ("axis", "axis_top", "blade")
    write_model("block/sawmill/block", model(fr, fk))
    write_model("block/sawmill/spin", model(part, pk))
    write_model("block/sawmill/item", model(fr + part, fk + pk))
    ctex = {"casing": "%s:block/compressed_sawmill/casing" % MOD, "bed": "%s:block/compressed_sawmill/bed" % MOD,
            "particle": "%s:block/compressed_sawmill/bed" % MOD}
    for piece, keys in (("block", fk), ("spin", pk), ("item", fk + pk)):
        swap = {k: ctex[k] for k in keys if k in ctex} | {"particle": ctex["particle"]}
        write_model("block/compressed_sawmill/%s" % piece, child_model("%s:block/sawmill/%s" % (MOD, piece), swap))
    save_texture("block/compressed_sawmill/casing", recolour(create_texture("block/andesite_casing"), DARK_COPPER))
    save_texture("block/compressed_sawmill/bed", recolour(minecraft_texture("block/stripped_oak_log"), BRONZE))
    for block in ("sawmill", "compressed_sawmill"):
        write_json(ASSETS / ("blockstates/%s.json" % block), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, block)}}})
        write_json(ASSETS / ("models/item/%s.json" % block), {"parent": "%s:block/%s/item" % (MOD, block)})
        loot(block)

    # Materials
    items = {
        "sawdust": heap(((150, 118, 74), (206, 170, 116), (238, 212, 160)), 31, 6),
        "plant_fibre": strands(((92, 112, 52), (140, 160, 78), (196, 202, 120)), 32),
        "wood_pulp": lump(((138, 126, 108), (186, 174, 152), (222, 214, 194)), 33),
        "bioplastic_sheet": sheet(((84, 140, 96), (146, 204, 150), (206, 238, 200)), 34),
    }
    for name, img in items.items():
        save_texture("item/" + name, img)
        write_json(ASSETS / ("models/item/%s.json" % name), {"parent": "minecraft:item/generated",
                                                              "textures": {"layer0": "%s:item/%s" % (MOD, name)}})
    blocks = {
        "particle_board": chips(((140, 108, 66), (196, 160, 104), (224, 196, 146)), 35, 70),
        "bioplastic_block": panel(((70, 120, 84), (140, 196, 148), (196, 232, 196)), 36),
    }
    for name, img in blocks.items():
        save_texture("block/" + name, img)
        write_json(ASSETS / ("models/block/%s.json" % name), {"parent": "minecraft:block/cube_all",
                                                               "textures": {"all": "%s:block/%s" % (MOD, name)}})
        write_json(ASSETS / ("models/item/%s.json" % name), {"parent": "%s:block/%s" % (MOD, name)})
        write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": {"": {"model": "%s:block/%s" % (MOD, name)}}})
        loot(name)

    recipes()


def loot(block):
    write_json(DATA / ("loot_table/blocks/%s.json" % block), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block)})


# ---- Recipes ----------------------------------------------------------------------------------------------------------

def item(i):
    return {"tag": i[1:]} if i.startswith("#") else {"item": i}


def result(i, count=1, key="count"):
    out = {"id": i}
    if count != 1:
        out[key] = count
    return out


def recipes():
    ns = lambda i: i if ":" in i else "%s:%s" % (MOD, i)  # noqa: E731
    water = lambda n: {"type": "neoforge:single", "amount": n, "fluid": "minecraft:water"}  # noqa: E731

    # Sawmill: every log type. (log, wood) leave Sawdust x2, (stripped) x1; 6 planks, 4 for bamboo; nothing makes logs.
    woods = [("oak", "log", "wood"), ("spruce", "log", "wood"), ("birch", "log", "wood"), ("jungle", "log", "wood"),
             ("acacia", "log", "wood"), ("dark_oak", "log", "wood"), ("mangrove", "log", "wood"), ("cherry", "log", "wood"),
             ("crimson", "stem", "hyphae"), ("warped", "stem", "hyphae")]
    for w, log, wood in woods:
        planks = "minecraft:%s_planks" % w
        for src, dust, time in (("%s_%s" % (w, log), 2, 80), ("%s_%s" % (w, wood), 2, 80),
                                ("stripped_%s_%s" % (w, log), 1, 60), ("stripped_%s_%s" % (w, wood), 1, 60)):
            write_json(DATA / ("recipe/sawmilling/%s.json" % src), {
                "type": MOD + ":sawmilling", "ingredients": [item("minecraft:" + src)],
                "results": [result(planks, 6), result(MOD + ":sawdust", dust)], "processing_time": time})
    for src, dust in (("bamboo_block", 2), ("stripped_bamboo_block", 1)):
        write_json(DATA / ("recipe/sawmilling/%s.json" % src), {
            "type": MOD + ":sawmilling", "ingredients": [item("minecraft:" + src)],
            "results": [result("minecraft:bamboo_planks", 4), result(MOD + ":sawdust", dust)], "processing_time": 60})

    # Plant Fibre: crushed reeds and vines (Crushing Wheel, NOT the Millstone: Create's own milling recipes of Sugar Cane / Fern / Short Grass
    # (Sugar, Seeds, Dye) take the same input there; see tools/check_recipe_conflicts.py).
    fibre = MOD + ":plant_fibre"
    for src, n, extra in (("sugar_cane", 2, None), ("bamboo", 1, None), ("kelp", 1, None), ("vine", 1, None),
                          ("short_grass", 1, 0.5), ("fern", 1, 0.5)):
        results = [result(fibre, n)]
        if extra:
            results = [result(fibre, n), {"id": fibre, "chance": extra}]
        write_json(DATA / ("recipe/crushing/nature/%s.json" % src), {
            "type": "create:crushing", "ingredients": [item("minecraft:" + src)], "results": results, "processing_time": 100})
    write_json(DATA / "recipe/weaving/plant_fibre_string.json", {
        "type": MOD + ":weaving", "ingredients": [item(fibre)] * 3, "results": [result("minecraft:string", 2)],
        "processing_time": 40})

    # Pulp, paper, bioplastic.
    pulp, sawdust = MOD + ":wood_pulp", MOD + ":sawdust"
    write_json(DATA / "recipe/mixing/nature/wood_pulp_from_sawdust.json", {
        "type": "create:mixing", "ingredients": [item(sawdust)] * 4 + [water(250)], "results": [result(pulp, 2)]})
    write_json(DATA / "recipe/mixing/nature/wood_pulp_from_fibre.json", {
        "type": "create:mixing", "ingredients": [item(fibre)] * 4 + [water(250)], "results": [result(pulp, 3)]})
    write_json(DATA / "recipe/pressing/nature/paper_from_pulp.json", {
        "type": "create:pressing", "ingredients": [item(pulp)], "results": [result("minecraft:paper")]})
    write_json(DATA / "recipe/mixing/nature/bioplastic_sheet.json", {
        "type": "create:mixing", "heat_requirement": "heated",
        "ingredients": [item(pulp)] * 3 + [{"type": "neoforge:single", "amount": 100, "fluid": MOD + ":glycerin"}],
        "results": [result(MOD + ":bioplastic_sheet", 2)]})
    write_json(DATA / "recipe/fermenting/wood_mash.json", {
        "type": MOD + ":fermenting", "processing_time": 1200, "ingredients": [item(pulp)] * 4 + [water(1000)],
        "results": [{"id": MOD + ":mash", "amount": 1000}, {"id": MOD + ":carbon_dioxide", "amount": 50}]})

    # Blocks.
    write_json(DATA / "recipe/compacting/nature/particle_board.json", {
        "type": "create:compacting",
        "ingredients": [item(sawdust)] * 8 + [{"type": "neoforge:single", "amount": 100, "fluid": MOD + ":plant_oil"}],
        "results": [result(MOD + ":particle_board", 4)]})
    write_json(DATA / "recipe/crafting/nature/bioplastic_block.json", {
        "type": "minecraft:crafting_shaped", "category": "building", "pattern": ["BBB", "BBB", "BBB"],
        "key": {"B": item(MOD + ":bioplastic_sheet")}, "result": {"count": 1, "id": MOD + ":bioplastic_block"}})
    write_json(DATA / "recipe/crafting/nature/bioplastic_sheets.json", {
        "type": "minecraft:crafting_shapeless", "category": "building", "ingredients": [item(MOD + ":bioplastic_block")],
        "result": {"count": 9, "id": MOD + ":bioplastic_sheet"}})

    # Sawmill crafting.
    def shaped(pattern, key, res):
        return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                "key": {k: item(v) for k, v in key.items()}, "result": {"count": 1, "id": "%s:%s" % (MOD, res)}}
    write_json(DATA / "recipe/crafting/nature/sawmill.json", shaped(["NHN", "SMS", " C "], {
        "N": MOD + ":iron_nails", "H": "create:mechanical_saw", "S": "create:iron_sheet", "M": MOD + ":andesite_mechanism",
        "C": "create:andesite_casing"}, "sawmill"))
    write_json(DATA / "recipe/crafting/nature/compressed_sawmill.json", shaped(["GMG", "SXS", "RSR"], {
        "G": MOD + ":bronze_gear", "M": MOD + ":thermal_mechanism", "S": MOD + ":bronze_sheet_block",
        "X": MOD + ":sawmill", "R": MOD + ":bronze_rivets"}, "compressed_sawmill"))


if __name__ == "__main__":
    main()
