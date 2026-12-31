#!/usr/bin/env python3
"""Frontier FR26-27: textures, models, blockstates, item models and loot tables for Calloy tools, armor and decor.

Usage: python3 tools/frontier/gen_calloy_extras.py
"""

import json
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE))
from workshop_common import ASSETS, TEXTURES, minecraft_texture, save_texture, write_model  # noqa: E402
from gen_calloy import CALLOY, recolour_stretched  # noqa: E402

ROOT = HERE.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


def tools_and_armor():
    for kind in ("sword", "pickaxe", "axe", "shovel", "hoe"):
        src = minecraft_texture("item/iron_" + kind)
        save_texture("item/calloy_" + kind, recolour_stretched(src, CALLOY))
        write_json(ASSETS / ("models/item/calloy_%s.json" % kind), {
            "parent": "minecraft:item/handheld",
            "textures": {"layer0": "%s:item/calloy_%s" % (MOD, kind)},
        })

    for piece in ("helmet", "chestplate", "leggings", "boots"):
        src = minecraft_texture("item/iron_" + piece)
        save_texture("item/calloy_" + piece, recolour_stretched(src, CALLOY))
        write_json(ASSETS / ("models/item/calloy_%s.json" % piece), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "%s:item/calloy_%s" % (MOD, piece)},
        })

    for layer in (1, 2):
        src = minecraft_texture("models/armor/iron_layer_%d" % layer)
        save_texture("models/armor/calloy_layer_%d" % layer, recolour_stretched(src, CALLOY))


def decor():
    # Catwalk textures
    save_texture("block/calloy_catwalk/grate",
                 recolour_stretched(Image.open(TEXTURES / "block/andesite_catwalk/grate.png"), CALLOY))
    save_texture("block/calloy_catwalk/rail",
                 recolour_stretched(Image.open(TEXTURES / "block/andesite_catwalk/rail.png"), CALLOY))

    # Catwalk models & blockstates (copy from andesite_catwalk and replace andesite_catwalk -> calloy_catwalk)
    for part in ("floor", "rail", "item"):
        m = json.loads((ASSETS / ("models/block/andesite_catwalk/%s.json" % part)).read_text())
        text = json.dumps(m).replace("andesite_catwalk", "calloy_catwalk")
        write_model("block/calloy_catwalk/" + part, json.loads(text))
    bs = json.loads((ASSETS / "blockstates/andesite_catwalk.json").read_text())
    write_json(ASSETS / "blockstates/calloy_catwalk.json",
               json.loads(json.dumps(bs).replace("andesite_catwalk", "calloy_catwalk")))
    write_json(ASSETS / "models/item/calloy_catwalk.json", {"parent": "%s:block/calloy_catwalk/item" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_catwalk.json", loot("calloy_catwalk"))

    for kind in ("calloy_catwalk_stairs", "calloy_catwalk_railing"):
        src_kind = kind.replace("calloy_", "andesite_")
        m = json.loads((ASSETS / ("models/block/%s/block.json" % src_kind)).read_text())
        write_model("block/%s/block" % kind, json.loads(json.dumps(m).replace("andesite_catwalk", "calloy_catwalk")))
        bs_k = json.loads((ASSETS / ("blockstates/%s.json" % src_kind)).read_text())
        write_json(ASSETS / ("blockstates/%s.json" % kind),
                   json.loads(json.dumps(bs_k).replace(src_kind, kind)))
        write_json(ASSETS / ("models/item/%s.json" % kind), {"parent": "%s:block/%s/block" % (MOD, kind)})
        write_json(DATA / ("loot_table/blocks/%s.json" % kind), loot(kind))

    # Bars
    save_texture("block/calloy_bars",
                 recolour_stretched(Image.open(TEXTURES / "block/galvanized_iron_bars.png"), CALLOY))
    for part in ("post", "post_ends", "side", "side_alt", "cap", "cap_alt"):
        m = json.loads((ASSETS / ("models/block/galvanized_iron_bars_%s.json" % part)).read_text())
        write_model("block/calloy_bars_" + part,
                    json.loads(json.dumps(m).replace("galvanized_iron_bars", "calloy_bars")))
    bs_bars = json.loads((ASSETS / "blockstates/galvanized_iron_bars.json").read_text())
    write_json(ASSETS / "blockstates/calloy_bars.json",
               json.loads(json.dumps(bs_bars).replace("galvanized_iron_bars", "calloy_bars")))
    write_json(ASSETS / "models/item/calloy_bars.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "%s:block/calloy_bars" % MOD},
    })
    write_json(DATA / "loot_table/blocks/calloy_bars.json", loot("calloy_bars"))

    # Panel
    save_texture("block/calloy_panel", recolour_stretched(Image.open(TEXTURES / "block/steel_polished.png"), CALLOY))
    write_model("block/calloy_panel", {"parent": "minecraft:block/cube_all",
                                       "textures": {"all": "%s:block/calloy_panel" % MOD}})
    write_json(ASSETS / "blockstates/calloy_panel.json", {"variants": {"": {"model": "%s:block/calloy_panel" % MOD}}})
    write_json(ASSETS / "models/item/calloy_panel.json", {"parent": "%s:block/calloy_panel" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_panel.json", loot("calloy_panel"))

    # Grate
    save_texture("block/calloy_grate", recolour_stretched(Image.open(TEXTURES / "block/andesite_decor/grate.png"), CALLOY))
    write_model("block/calloy_grate", {
        "parent": "minecraft:block/cube_all",
        "render_type": "minecraft:cutout",
        "textures": {"all": "%s:block/calloy_grate" % MOD},
    })
    write_json(ASSETS / "blockstates/calloy_grate.json", {"variants": {"": {"model": "%s:block/calloy_grate" % MOD}}})
    write_json(ASSETS / "models/item/calloy_grate.json", {"parent": "%s:block/calloy_grate" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_grate.json", loot("calloy_grate"))


def main():
    tools_and_armor()
    decor()
    print("wrote calloy tools, armor and decor assets")


if __name__ == "__main__":
    main()
