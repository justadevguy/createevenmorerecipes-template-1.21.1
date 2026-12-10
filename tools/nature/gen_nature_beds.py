#!/usr/bin/env python3
"""Nature update, stage 2: the Mushroom Cellar and the Kelp Tank (and their Compressed versions).

Writes models/block/<id>/{block,spin,item}.json, blockstates, item models, loot tables, the Compressed casing/wall textures,
the crafting recipes (recipe/crafting/nature/), and every growing recipe: recipe/cellar_growing/ and recipe/tank_growing/.
Needs Pillow and the cached jars. Rerun after editing; a run leaves git status clean.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (BRONZE, DARK_COPPER, MOD, ROOT, ASSETS, box, child_model, create_texture, minecraft_texture,
                             recolour, save_texture, write_model)  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
COMMON = {"casing": "create:block/andesite_casing", "axis": "create:block/axis", "axis_top": "create:block/axis_top"}
TEX = {
    "mushroom_cellar": COMMON | {"wall": "minecraft:block/stripped_dark_oak_log", "bed": "minecraft:block/mycelium_top",
                                 "fan": "minecraft:block/iron_block", "particle": "minecraft:block/stripped_dark_oak_log"},
    "kelp_tank": COMMON | {"wall": "minecraft:block/glass", "water": "minecraft:block/light_blue_stained_glass",
                           "paddle": "minecraft:block/dark_prismarine", "particle": "minecraft:block/prismarine_bricks"},
}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def shaft(top):
    side, end = [7, 0, 9, 16], [7, 7, 9, 9]
    faces = {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"}
    return [box([7, 4, 7], [9, top, 9], faces,
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")]


def cellar_frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    e += [box([1, 4, 1], [15, 14, 2], "#wall", name="wall_n"), box([1, 4, 14], [15, 14, 15], "#wall", name="wall_s"),
          box([1, 4, 2], [2, 14, 14], "#wall", name="wall_w"), box([14, 4, 2], [15, 14, 14], "#wall", name="wall_e"),
          box([2, 4, 2], [14, 8, 14], {"up": "#bed"}, faces=("up",), name="bed")]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 16, z + 2], "#casing", name="post%d" % i))
    e += [box([2, 14, 2], [14, 16, 5], "#casing", name="slat_n"), box([2, 14, 11], [14, 16, 14], "#casing", name="slat_s")]
    return e


def cellar_fan():
    return shaft(13) + [box([3, 10, 7.5], [13, 11, 8.5], "#fan", name="fan_x"), box([7.5, 11, 3], [8.5, 12, 13], "#fan", name="fan_z")]


def tank_frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 16, z + 2], "#casing", name="post%d" % i))
    e += [box([2, 4, 1], [14, 16, 2], "#wall", name="glass_n"), box([2, 4, 14], [14, 16, 15], "#wall", name="glass_s"),
          box([1, 4, 2], [2, 16, 14], "#wall", name="glass_w"), box([14, 4, 2], [15, 16, 14], "#wall", name="glass_e"),
          box([2.5, 4, 2.5], [13.5, 12, 13.5], "#water", name="water"), box([0, 14, 2], [16, 16, 14], "#casing", name="lid_x")]
    return e


def tank_wheel():
    e = shaft(13) + [box([6, 6, 6], [10, 8, 10], "#paddle", name="hub")]
    for i, (x0, z0, x1, z1) in enumerate([(2, 7.5, 6, 8.5), (10, 7.5, 14, 8.5), (7.5, 2, 8.5, 6), (7.5, 10, 8.5, 14)]):
        e.append(box([x0, 5, z0], [x1, 9, z1], "#paddle", name="blade%d" % i))
    return e


def model(elements, keys, tex, glass=False):
    out = {"parent": "minecraft:block/block", "textures": {k: tex[k] for k in keys} | {"particle": tex["particle"]},
           "elements": elements}
    if glass:
        out = {"parent": out["parent"], "render_type": "minecraft:translucent"} | {k: v for k, v in out.items() if k != "parent"}
    return out


def main():
    specs = {
        "mushroom_cellar": (cellar_frame(), cellar_fan(), ("casing", "wall", "bed"), ("axis", "axis_top", "fan"), False, "stripped_dark_oak_log"),
        "kelp_tank": (tank_frame(), tank_wheel(), ("casing", "wall", "water"), ("axis", "axis_top", "paddle"), True, "dark_prismarine"),
    }
    for base, (frame, part, frame_keys, part_keys, glass, wall_tex) in specs.items():
        tex = TEX[base]
        comp = "compressed_" + base
        write_model("block/%s/block" % base, model(frame, frame_keys, tex, glass))
        write_model("block/%s/spin" % base, model(part, part_keys, tex))
        write_model("block/%s/item" % base, model(frame + part, frame_keys + part_keys, tex, glass))
        ctex = {"casing": "%s:block/%s/casing" % (MOD, comp), "particle": "%s:block/%s/casing" % (MOD, comp)}
        if not glass:
            ctex["wall"] = "%s:block/%s/wall" % (MOD, comp)
        for piece, keys in (("block", frame_keys), ("spin", part_keys), ("item", frame_keys + part_keys)):
            swap = {k: ctex[k] for k in keys if k in ctex} | {"particle": ctex["particle"]}
            write_model("block/%s/%s" % (comp, piece), child_model("%s:block/%s/%s" % (MOD, base, piece), swap))
        save_texture("block/%s/casing" % comp, recolour(create_texture("block/andesite_casing"), DARK_COPPER))
        if not glass:
            save_texture("block/%s/wall" % comp, recolour(minecraft_texture("block/" + wall_tex), BRONZE))
        for block in (base, comp):
            write_json(ASSETS / ("blockstates/%s.json" % block), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, block)}}})
            write_json(ASSETS / ("models/item/%s.json" % block), {"parent": "%s:block/%s/item" % (MOD, block)})
            write_json(DATA / ("loot_table/blocks/%s.json" % block), {
                "type": "minecraft:block",
                "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                           "conditions": [{"condition": "minecraft:survives_explosion"}]}],
                "random_sequence": "%s:blocks/%s" % (MOD, block)})

    def item(i):
        return {"tag": i[1:]} if i.startswith("#") else {"item": i}

    def shaped(pattern, key, result):
        return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                "key": {k: item(v) for k, v in key.items()}, "result": {"count": 1, "id": "%s:%s" % (MOD, result)}}

    for base, centre in (("mushroom_cellar", "minecraft:mycelium"), ("kelp_tank", "create:fluid_tank")):
        write_json(DATA / ("recipe/crafting/nature/%s.json" % base), shaped(["NHN", "SMS", " C "], {
            "N": MOD + ":iron_nails", "H": centre, "S": "create:iron_sheet", "M": MOD + ":andesite_mechanism",
            "C": "create:andesite_casing"}, base))
        write_json(DATA / ("recipe/crafting/nature/compressed_%s.json" % base), shaped(["GMG", "SXS", "RSR"], {
            "G": MOD + ":bronze_gear", "M": MOD + ":thermal_mechanism", "S": MOD + ":bronze_sheet_block",
            "X": MOD + ":" + base, "R": MOD + ":bronze_rivets"}, "compressed_" + base))

    # ---- Growing recipes: each result holds more of the stock than the recipe takes (no loops, nothing from nothing).
    water = {"type": "neoforge:single", "amount": 250, "fluid": "minecraft:water"}

    def recipe(kind, name, ins, outs, time, fluid=None):
        ingredients = [{"item": i} for i in ins] + ([fluid] if fluid else [])
        write_json(DATA / ("recipe/%s/%s.json" % (kind, name)), {
            "type": "%s:%s" % (MOD, kind), "ingredients": ingredients,
            "results": [{"id": o, "count": n} for o, n in outs], "processing_time": time})

    rich = MOD + ":rich_compost"
    for mushroom, n, t in (("brown_mushroom", 4, 200), ("red_mushroom", 4, 200), ("crimson_fungus", 3, 240), ("warped_fungus", 3, 240)):
        recipe("cellar_growing", mushroom, ["minecraft:" + mushroom, rich], [("minecraft:" + mushroom, n)], t)
    for mushroom in ("brown_mushroom", "red_mushroom"):
        recipe("cellar_growing", mushroom + "_bone_meal", ["minecraft:" + mushroom, "minecraft:bone_meal", "minecraft:bone_meal"],
               [("minecraft:" + mushroom, 3)], 160)
    for crop, n, t in (("kelp", 3, 160), ("sea_pickle", 2, 200), ("seagrass", 3, 140), ("bamboo", 3, 160), ("lily_pad", 2, 160),
                       ("sugar_cane", 3, 160), ("cactus", 3, 200), ("sweet_berries", 3, 200)):
        recipe("tank_growing", crop, ["minecraft:" + crop], [("minecraft:" + crop, n)], t, water)


if __name__ == "__main__":
    main()
