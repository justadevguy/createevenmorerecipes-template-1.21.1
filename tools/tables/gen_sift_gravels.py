#!/usr/bin/env python3
"""Writes the sifting gravels of sift_gravels_table.py (format there): lines of workshop/gravel/GeneratedGravels, art, models, loot,
source recipe, tags, advancement and lang. Then runs the generators that pick a gravel up: Rock Breaker and sifting recipes."""

import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent / "workshop")]
from sift_gravels_table import GRAVELS  # noqa: E402
from tables_common import Owned, check_keys, fill_marks, g, inputs, title  # noqa: E402
from gen_gravels import gravel_gradient  # noqa: E402

JAVA = g.JAVA / "workshop/gravel/GeneratedGravels.java"
ROCKS = g.DATA / "advancement/workshop/rock_collection.json"
TOOLTIP = ("summary", "condition1", "behaviour1", "condition2", "behaviour2")  # written by gen_sifter_recipes


def main():
    owned, rows = Owned(HERE / "generated_sift_gravels.json", __file__), []
    for e in GRAVELS:
        check_keys(e, {"id", "stone", "dust", "from", "metals"}, {"drops", "mesh", "time", "lava", "map", "name"})
        uid, key = e["id"], "block.%s.%s" % (g.MOD, e["id"])
        if not uid.endswith("_gravel"):
            sys.exit("%s: a gravel id ends in _gravel" % uid)
        owned.new(uid, e, key)
        rows.append('        gravel("%s", 0x%06X, MapColor.%s);' % (uid, e["dust"], e.get("map", "STONE")))
        ns, path = e["stone"].split(":")
        load = {"minecraft": g.minecraft_texture, "create": g.create_texture}[ns]
        g.save_texture("block/" + uid, gravel_gradient(g.minecraft_texture("block/gravel"), load(path)))
        g.write_model("block/" + uid, {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/%s" % (g.MOD, uid)}})
        g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"variants": {"": {"model": "%s:block/%s" % (g.MOD, uid)}}})
        g.block_item(uid, "%s:block/%s" % (g.MOD, uid))
        g.loot(uid)
        how, *used = e["from"]
        if how in ("milling", "crushing"):
            g.processing("create:" + how, "%s/%s" % (how, uid), inputs(used), [uid], time=250)
        elif how == "compacting":
            g.processing("create:compacting", "compacting/" + uid, inputs(used), [(uid, 2)])
        else:
            sys.exit("%s: from is milling, crushing or compacting" % uid)
        owned.file(g.ASSETS / ("textures/block/%s.png" % uid), g.ASSETS / ("models/block/%s.json" % uid),
                   g.ASSETS / ("blockstates/%s.json" % uid), g.ASSETS / ("models/item/%s.json" % uid),
                   g.DATA / ("loot_table/blocks/%s.json" % uid), g.RECIPES / ("%s/%s.json" % (how, uid)))
        if how != "compacting":
            owned.file(g.RECIPES / ("rock_breaking/%s.json" % uid))
        owned.tag("item/sifting/gravels", uid)
        owned.tag("minecraft:block/mineable/shovel", uid)
        owned.json(ROCKS, "criteria", uid, {"trigger": "minecraft:inventory_changed",
                                            "conditions": {"items": [{"items": g.ref(uid)}]}})
        owned.json(ROCKS, "requirements", [uid])
        owned.lang({key: e.get("name", title(uid))})
        owned.current["lang"] += ["%s.tooltip.%s" % (key, part) for part in TOOLTIP]
    fill_marks(JAVA, rows)
    print("%d gravels, %d removed" % (len(GRAVELS), owned.finish()))
    for script in ("sifting/gen_gravel_supply.py", "workshop/gen_sifter_recipes.py"):
        subprocess.run([sys.executable, str(g.TOOLS / script)], check=True)


if __name__ == "__main__":
    main()
