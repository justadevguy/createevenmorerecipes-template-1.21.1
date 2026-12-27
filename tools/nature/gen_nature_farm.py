#!/usr/bin/env python3
"""Nature update, stage 2: the shaft-driven machines (Crop Harvester, Crop Planter, Tree Planter, Cane Cutter,
Fertilizer Spreader, Irrigation Pump, Animal Breeder, Milker, Shearer, Egg Collector, Apiary, Seed Sorter, Cross-breeder) and their Compressed versions.

Writes models/block/<id>/{block,spin,item}.json (spin = the spinning partial: blades / dibbler), blockstates, item models,
loot tables, the Compressed casing/vessel textures and the four crafting recipes (recipe/crafting/nature/).
Needs Pillow and the cached jars (see tools/workshop/workshop_common.py). Rerun after editing; a run leaves git clean.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (BRONZE, DARK_COPPER, MOD, ROOT, ASSETS, box, child_model, create_texture, minecraft_texture,
                             recolour, save_texture, write_model)  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

COMMON = {"casing": "create:block/andesite_casing", "axis": "create:block/axis", "axis_top": "create:block/axis_top"}


def tex(vessel, **extra):
    return COMMON | {"vessel": "minecraft:block/" + vessel, "particle": "minecraft:block/" + vessel} | extra


TEX = {
    "crop_harvester": tex("stripped_acacia_log", blade="minecraft:block/iron_block"),
    "crop_planter": tex("stripped_birch_log", hopper="minecraft:block/hopper_outside", dibble="minecraft:block/stripped_dark_oak_log"),
    "tree_planter": tex("stripped_spruce_log", hopper="minecraft:block/hopper_outside", dibble="minecraft:block/stripped_oak_log"),
    "cane_cutter": tex("stripped_jungle_log", blade="minecraft:block/copper_block"),
    "fertilizer_spreader": tex("stripped_dark_oak_log", hopper="minecraft:block/hopper_outside", paddle="minecraft:block/bone_block_side"),
    "animal_breeder": tex("stripped_cherry_log", hopper="minecraft:block/hopper_outside", paddle="minecraft:block/hay_block_side"),
    "milker": tex("stripped_birch_log", spout="minecraft:block/white_concrete", fin="minecraft:block/white_wool"),
    "shearer": tex("stripped_oak_log", blade="minecraft:block/iron_block"),
    "egg_collector": tex("stripped_acacia_log", hopper="minecraft:block/hopper_outside", dibble="minecraft:block/yellow_wool"),
    "apiary": tex("stripped_mangrove_log", hopper="minecraft:block/hopper_outside", fin="minecraft:block/honeycomb_block"),
    "seed_sorter": tex("stripped_jungle_log", hopper="minecraft:block/hopper_outside", paddle="minecraft:block/composter_compost"),
    "cross_breeder": tex("stripped_cherry_log", hopper="minecraft:block/hopper_outside", fin="minecraft:block/pink_wool"),
    "irrigation_pump": tex("stripped_warped_stem", spout="minecraft:block/copper_block", fin="minecraft:block/blue_ice"),
}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def cage(top):
    """A plinth, four corner posts and open side rails (see through to the spinning part); `top` adds the lid."""
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 14, z + 2], "#casing", name="post%d" % i))
    e += [
        box([2, 4, 1], [14, 6, 3], "#vessel", name="rail_n"), box([2, 4, 13], [14, 6, 15], "#vessel", name="rail_s"),
        box([1, 4, 2], [3, 6, 14], "#vessel", name="rail_w"), box([13, 4, 2], [15, 6, 14], "#vessel", name="rail_e"),
        box([0, 13, 0], [16, 16, 2], "#casing", name="lid_n"), box([0, 13, 14], [16, 16, 16], "#casing", name="lid_s"),
        box([0, 13, 2], [2, 16, 14], "#casing", name="lid_w"), box([14, 13, 2], [16, 16, 14], "#casing", name="lid_e"),
    ]
    e += top
    return e


def shaft(top=15):
    side, end = [7, 0, 9, 16], [7, 7, 9, 9]
    faces = {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"}
    return [box([7, 4, 7], [9, top, 9], faces,
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")]


def blades():
    """Two crossed rows of upright cutter blades on the shaft."""
    return shaft(12) + [
        box([2, 6, 7.5], [14, 8, 8.5], "#blade", name="cut_x"), box([7.5, 9, 2], [8.5, 11, 14], "#blade", name="cut_z"),
        box([2, 5, 6.5], [3, 9, 9.5], "#blade", name="tip_w"), box([13, 5, 6.5], [14, 9, 9.5], "#blade", name="tip_e"),
        box([6.5, 8, 2], [9.5, 12, 3], "#blade", name="tip_n"), box([6.5, 8, 13], [9.5, 12, 14], "#blade", name="tip_s"),
    ]


def dibbler():
    """A shaft with four downward spikes on a hub: the dibber that pokes the seeds in."""
    e = shaft(12) + [box([5, 6, 5], [11, 8, 11], "#dibble", name="hub")]
    for i, (x, z) in enumerate([(3, 7), (12, 7), (7, 3), (7, 12)]):
        e.append(box([x, 3, z], [x + 1, 8, z + 1], "#dibble", name="spike%d" % i))
    return e


def flinger():
    """A hub with four flat paddles flinging fertilizer outward."""
    e = shaft(12) + [box([6, 6, 6], [10, 8, 10], "#paddle", name="hub")]
    for i, (x0, z0, x1, z1) in enumerate([(1, 7, 6, 9), (10, 7, 15, 9), (7, 1, 9, 6), (7, 10, 9, 15)]):
        e.append(box([x0, 6.5, z0], [x1, 7.5, z1], "#paddle", name="paddle%d" % i))
    return e


def impeller():
    """A hub with four upright fins: the pump impeller."""
    e = shaft(12) + [box([6, 5, 6], [10, 9, 10], "#fin", name="hub")]
    for i, (x0, z0, x1, z1) in enumerate([(2, 7.5, 6, 8.5), (10, 7.5, 14, 8.5), (7.5, 2, 8.5, 6), (7.5, 10, 8.5, 14)]):
        e.append(box([x0, 4, z0], [x1, 10, z1], "#fin", name="fin%d" % i))
    return e


def spout():
    return [box([5, 13, 5], [11, 16, 11], "#spout", name="spout"), box([6, 16, 6], [10, 17, 10], "#spout", name="spout_lip")]


def model(elements, keys, textures):
    return {"parent": "minecraft:block/block", "textures": {k: textures[k] for k in keys} | {"particle": textures["particle"]},
            "elements": elements}


def main():
    hopper = [box([4, 13, 4], [12, 16, 12], "#hopper", name="hopper")]
    specs = {  # id -> (frame top elements, spinning part, frame keys, part keys)
        "crop_harvester": ([], blades(), ("casing", "vessel"), ("axis", "axis_top", "blade")),
        "crop_planter": (hopper, dibbler(), ("casing", "vessel", "hopper"), ("axis", "axis_top", "dibble")),
        "tree_planter": (hopper, dibbler(), ("casing", "vessel", "hopper"), ("axis", "axis_top", "dibble")),
        "cane_cutter": ([], blades(), ("casing", "vessel"), ("axis", "axis_top", "blade")),
        "fertilizer_spreader": (hopper, flinger(), ("casing", "vessel", "hopper"), ("axis", "axis_top", "paddle")),
        "irrigation_pump": (spout(), impeller(), ("casing", "vessel", "spout"), ("axis", "axis_top", "fin")),
        "seed_sorter": (hopper, flinger(), ("casing", "vessel", "hopper"), ("axis", "axis_top", "paddle")),
        "cross_breeder": (hopper, impeller(), ("casing", "vessel", "hopper"), ("axis", "axis_top", "fin")),
        "animal_breeder": (hopper, flinger(), ("casing", "vessel", "hopper"), ("axis", "axis_top", "paddle")),
        "milker": (spout(), impeller(), ("casing", "vessel", "spout"), ("axis", "axis_top", "fin")),
        "shearer": ([], blades(), ("casing", "vessel"), ("axis", "axis_top", "blade")),
        "egg_collector": (hopper, dibbler(), ("casing", "vessel", "hopper"), ("axis", "axis_top", "dibble")),
        "apiary": (hopper, impeller(), ("casing", "vessel", "hopper"), ("axis", "axis_top", "fin")),
    }
    for base, (top, part, frame_keys, part_keys) in specs.items():
        textures = TEX[base]
        frame = cage(top)
        comp = "compressed_" + base
        write_model("block/%s/block" % base, model(frame, frame_keys, textures))
        write_model("block/%s/spin" % base, model(part, part_keys, textures))
        write_model("block/%s/item" % base, model(frame + part, frame_keys + part_keys, textures))
        ctex = {"casing": "%s:block/%s/casing" % (MOD, comp), "vessel": "%s:block/%s/vessel" % (MOD, comp),
                "particle": "%s:block/%s/vessel" % (MOD, comp)}
        for piece, keys in (("block", frame_keys), ("spin", part_keys), ("item", frame_keys + part_keys)):
            swap = {k: ctex[k] for k in keys if k in ctex} | {"particle": ctex["particle"]}
            write_model("block/%s/%s" % (comp, piece), child_model("%s:block/%s/%s" % (MOD, base, piece), swap))
        save_texture("block/%s/casing" % comp, recolour(create_texture("block/andesite_casing"), DARK_COPPER))
        save_texture("block/%s/vessel" % comp, recolour(minecraft_texture("block/" + textures["vessel"].split("block/")[1]), BRONZE))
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

    centres = {"crop_harvester": "minecraft:iron_hoe", "crop_planter": "minecraft:hopper", "tree_planter": "#minecraft:saplings",
               "cane_cutter": "minecraft:shears", "fertilizer_spreader": "minecraft:bone_meal", "irrigation_pump": "create:mechanical_pump",
               "animal_breeder": "minecraft:wheat", "milker": "minecraft:bucket", "shearer": "minecraft:shears",
               "egg_collector": "minecraft:egg", "apiary": "minecraft:beehive",
               "seed_sorter": "minecraft:wheat_seeds", "cross_breeder": "minecraft:golden_carrot"}
    recipes = {}
    for base, centre in centres.items():
        recipes[base] = shaped(["NHN", "SMS", " C "], {
            "N": MOD + ":iron_nails", "H": centre, "S": "create:iron_sheet", "M": MOD + ":andesite_mechanism",
            "C": "create:andesite_casing"}, base)
        recipes["compressed_" + base] = shaped(["GMG", "SXS", "RSR"], {
            "G": MOD + ":bronze_gear", "M": MOD + ":thermal_mechanism", "S": MOD + ":bronze_sheet_block",
            "X": MOD + ":" + base, "R": MOD + ":bronze_rivets"}, "compressed_" + base)
    for name, recipe in recipes.items():
        write_json(DATA / ("recipe/crafting/nature/%s.json" % name), recipe)


if __name__ == "__main__":
    main()
