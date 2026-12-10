#!/usr/bin/env python3
"""Nature update, stage 6: the advancement tree `nature/` (data/createevenmorerecipes/advancement/nature/*.json) and its lang
keys (`advancements.createevenmorerecipes.nature.<id>.title` / `.description` in en_us.json, rewritten in place).

Each advancement is a `place` (placed_block of a block) or an `own` (inventory_changed holding an item); the root takes any
of several items. Ids never change, only parents. Rerun after editing; a run leaves git status clean.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
MOD = "createevenmorerecipes"
OUT = ROOT / "src/main/resources/data" / MOD / "advancement/nature"
LANG = ROOT / "src/main/resources/assets" / MOD / "lang/en_us.json"

# id, parent (or None), kind ("place"/"own"), item id(s), frame, title, description
TREE = [
    ("root", None, "own", ["basic_fertilizer", "loam", "crop_harvester", "sawmill"], "task", "Back to Nature",
     "Make a Fertilizer, Loam, a Crop Harvester or a Sawmill: the machines are about to take over the farm"),
    ("loam", "root", "place", "loam", "task", "Good Soil", "Place Loam: Composted Soil, sand and clay, and a plant's favourite bed"),
    ("phosphate_fertilizer", "root", "own", "phosphate_fertilizer", "task", "Bones in Acid",
     "Digest Bone Meal in Sulfuric Acid into Phosphate Fertilizer"),
    ("guano", "phosphate_fertilizer", "own", "guano", "goal", "The Good Stuff",
     "Tumble Guano in a Composter Drum: the strongest fertilizer, worth six Bone Meals"),
    ("crop_harvester", "root", "place", "crop_harvester", "task", "Let the Machine Reap", "Place a Crop Harvester and stand back"),
    ("crop_planter", "crop_harvester", "place", "crop_planter", "task", "Plant and Forget", "Place a Crop Planter next to a harvester"),
    ("compressed_crop_harvester", "crop_planter", "place", "compressed_crop_harvester", "goal", "Combine Harvester",
     "Place a Compressed Crop Harvester: 16 crops a second over a 15 by 15 field"),
    ("tree_planter", "crop_planter", "place", "tree_planter", "task", "Forestry", "Place a Tree Planter and let a forest grow in rows"),
    ("cane_cutter", "crop_planter", "place", "cane_cutter", "task", "Cane Work", "Place a Cane Cutter: sugar cane, bamboo and cactus, cut above the base"),
    ("fertilizer_spreader", "crop_planter", "place", "fertilizer_spreader", "task", "Muck Spreader",
     "Place a Fertilizer Spreader that feeds every plant around it"),
    ("guano_pack", "fertilizer_spreader", "own", "guano_pack", "goal", "Fertile Ground",
     "Make a Guano Pack: twice the jobs for a farming machine"),
    ("irrigation_pump", "crop_planter", "place", "irrigation_pump", "task", "Dry Spell? What Dry Spell?",
     "Place an Irrigation Pump beside water and keep a huge field moist"),
    ("mushroom_cellar", "root", "place", "mushroom_cellar", "task", "Fungus Among Us", "Place a Mushroom Cellar"),
    ("kelp_tank", "root", "place", "kelp_tank", "task", "Underwater Farm", "Place a Kelp Tank and grow water plants in bulk"),
    ("sawmill", "root", "place", "sawmill", "task", "Lumberjack's Dream", "Place a Sawmill: 6 planks and Sawdust from every log"),
    ("bioplastic_sheet", "sawmill", "own", "bioplastic_sheet", "goal", "Plastic Tree",
     "Make a Bioplastic Sheet from Wood Pulp and Glycerin"),
    ("particle_board", "sawmill", "own", "particle_board", "task", "Chipboard Chic", "Press Sawdust and Plant Oil into Particle Board"),
    ("animal_breeder", "root", "place", "animal_breeder", "task", "Barn Automation", "Place an Animal Breeder"),
    ("milker", "animal_breeder", "place", "milker", "task", "Got Milk?", "Place a Milker and pipe the milk away"),
    ("cheese", "milker", "own", "cheese", "task", "Aged to Perfection", "Age milk and Salt into Cheese"),
    ("shearer", "animal_breeder", "place", "shearer", "task", "Baa-ber Shop", "Place a Shearer"),
    ("egg_collector", "animal_breeder", "place", "egg_collector", "task", "Sunny Side Up", "Place an Egg Collector"),
    ("apiary", "animal_breeder", "place", "apiary", "task", "The Bees' Knees", "Place an Apiary and feed the hives with Sugar"),
    ("royal_jelly", "apiary", "own", "royal_jelly", "goal", "Fit for a Queen", "Collect Royal Jelly from an Apiary"),
    ("seed_sorter", "crop_planter", "place", "seed_sorter", "task", "Picking Winners", "Place a Seed Sorter and find the hardy seeds"),
    ("cross_breeder", "seed_sorter", "place", "cross_breeder", "task", "Selective Breeding", "Place a Cross-breeder"),
    ("prize_crop", "cross_breeder", "vigor", ["wheat_seeds", "beetroot_seeds", "melon_seeds", "pumpkin_seeds", "carrot", "potato"],
     "challenge", "Prize Crop", "Breed a seed up to vigor 5 with Royal Jelly"),
]


def jid(i):
    return i if ":" in i else "%s:%s" % (MOD, i)


def criteria(kind, items):
    items = items if isinstance(items, list) else [items]
    out = {}
    for item in items:
        if kind == "place":
            out[item] = {"trigger": "minecraft:placed_block", "conditions": {"location": [
                {"condition": "minecraft:block_state_property", "block": jid(item)}]}}
        elif kind == "own":
            out[item] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": jid(item)}]}}
        else:  # vigor 5 seed (any of the listed crops)
            out[item] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{
                "items": "minecraft:" + item, "components": {"%s:vigor" % MOD: 5}}]}}
    return out


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    lang = json.loads(LANG.read_text())
    wanted = {}
    for adv_id, parent, kind, items, frame, title, desc in TREE:
        crit = criteria(kind, items)
        icon = (items if isinstance(items, list) else [items])[0]
        icon_id = ("minecraft:" + icon) if kind == "vigor" else jid(icon)
        data = {
            "display": {
                "icon": {"id": icon_id},
                "title": {"translate": "advancements.%s.nature.%s.title" % (MOD, adv_id)},
                "description": {"translate": "advancements.%s.nature.%s.description" % (MOD, adv_id)},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "criteria": crit,
            "requirements": [list(crit)],
        }
        if parent:
            data["parent"] = "%s:nature/%s" % (MOD, parent)
        else:
            data["display"]["background"] = "minecraft:textures/block/dirt.png"
        (OUT / ("%s.json" % adv_id)).write_text(json.dumps(data, indent=2) + "\n")
        wanted["advancements.%s.nature.%s.title" % (MOD, adv_id)] = title
        wanted["advancements.%s.nature.%s.description" % (MOD, adv_id)] = desc
    # Update the keys where they already are (so other generators' block order is untouched), drop stale ones, append new ones.
    prefix = "advancements.%s.nature." % MOD
    lang = {k: wanted.get(k, v) for k, v in lang.items() if not k.startswith(prefix) or k in wanted}
    lang.update({k: v for k, v in wanted.items() if k not in lang})
    LANG.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n")


if __name__ == "__main__":
    main()
