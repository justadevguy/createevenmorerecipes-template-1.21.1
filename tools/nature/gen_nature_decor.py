#!/usr/bin/env python3
"""Nature update, stage 6: the decor blocks Scarecrow, Bird Bath and Bee Box: models, blockstates, item models, loot tables and
crafting recipes (recipe/crafting/nature/{scarecrow,bird_bath,bee_box}.json). Vanilla textures only. Rerun after editing."""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import MOD, ROOT, ASSETS, box, write_model  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def faces_all(tex):
    return tex


def scarecrow():
    hay = {"north": "#hay_side", "east": "#hay_side", "south": "#hay_side", "west": "#hay_side", "up": "#hay_top", "down": "#hay_top"}
    pump = {"north": "#pumpkin", "east": "#pumpkin_side", "south": "#pumpkin_side", "west": "#pumpkin_side", "up": "#pumpkin_top", "down": "#pumpkin_top"}
    return {"textures": {"wood": "minecraft:block/stripped_oak_log", "hay_side": "minecraft:block/hay_block_side",
                         "hay_top": "minecraft:block/hay_block_top", "pumpkin": "minecraft:block/carved_pumpkin",
                         "pumpkin_side": "minecraft:block/pumpkin_side", "pumpkin_top": "minecraft:block/pumpkin_top",
                         "particle": "minecraft:block/hay_block_side"},
            "elements": [box([7, 0, 7], [9, 12, 9], "#wood", name="post"), box([1, 9, 7.5], [15, 10.5, 8.5], "#wood", name="arms"),
                         box([5, 3, 5], [11, 10, 11], hay, uv=None, name="body"), box([4.5, 11, 4.5], [11.5, 18, 11.5], pump, name="head"),
                         box([0, 8, 7], [2, 11, 9], hay, name="hand_w"), box([14, 8, 7], [16, 11, 9], hay, name="hand_e")]}


def bird_bath():
    return {"textures": {"stone": "minecraft:block/stone_bricks", "water": "minecraft:block/light_blue_concrete",
                         "particle": "minecraft:block/stone_bricks"},
            "elements": [box([5, 0, 5], [11, 2, 11], "#stone", name="foot"), box([6.5, 2, 6.5], [9.5, 10, 9.5], "#stone", name="stem"),
                         box([2, 10, 2], [14, 13, 14], "#stone", name="bowl"),
                         box([3, 12.5, 3], [13, 12.6, 13], {"up": "#water"}, faces=("up",), name="water")]}


def bee_box():
    return {"textures": {"planks": "minecraft:block/dark_oak_planks", "lid": "minecraft:block/stripped_spruce_log",
                         "slit": "minecraft:block/black_concrete", "particle": "minecraft:block/dark_oak_planks"},
            "elements": [box([2, 0, 2], [14, 10, 14], "#planks", name="body"), box([1, 10, 1], [15, 12, 15], "#lid", name="lid"),
                         box([6, 2, 1.9], [10, 4, 2], "#slit", faces=("south", "north"), name="slit"),
                         box([1, 0, 1], [3, 2, 3], "#planks", name="leg0"), box([13, 0, 1], [15, 2, 3], "#planks", name="leg1"),
                         box([1, 0, 13], [3, 2, 15], "#planks", name="leg2"), box([13, 0, 13], [15, 2, 15], "#planks", name="leg3")]}


def main():
    for name, builder in (("scarecrow", scarecrow), ("bird_bath", bird_bath), ("bee_box", bee_box)):
        spec = builder()
        write_model("block/" + name, {"parent": "minecraft:block/block"} | spec)
        write_json(ASSETS / ("models/item/%s.json" % name), {"parent": "%s:block/%s" % (MOD, name)})
        write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": {"": {"model": "%s:block/%s" % (MOD, name)}}})
        write_json(DATA / ("loot_table/blocks/%s.json" % name), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, name)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "%s:blocks/%s" % (MOD, name)})

    def shaped(pattern, key, res):
        return {"type": "minecraft:crafting_shaped", "category": "building", "pattern": pattern,
                "key": {k: {"item": v} for k, v in key.items()}, "result": {"count": 1, "id": "%s:%s" % (MOD, res)}}
    write_json(DATA / "recipe/crafting/nature/scarecrow.json", shaped(["P", "H", "S"], {
        "P": "minecraft:carved_pumpkin", "H": "minecraft:hay_block", "S": "minecraft:stick"}, "scarecrow"))
    write_json(DATA / "recipe/crafting/nature/bird_bath.json", shaped(["BBB", " S ", " S "], {
        "B": "minecraft:stone_bricks", "S": "minecraft:stone_brick_slab"}, "bird_bath"))
    write_json(DATA / "recipe/crafting/nature/bee_box.json", shaped(["PPP", "PHP", "PPP"], {
        "P": "minecraft:dark_oak_planks", "H": "minecraft:honeycomb"}, "bee_box"))


if __name__ == "__main__":
    main()
