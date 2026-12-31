#!/usr/bin/env python3
"""Writes the hand-worked benches of benches_table.py (format there): lines of benchkit/GeneratedBenches."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from benches_table import BENCHES  # noqa: E402
from tables_common import Owned, check_keys, dishes, fill_marks, g, names, one, said, title  # noqa: E402

JAVA = g.JAVA / "benchkit/GeneratedBenches.java"
# A table: a thick top on four legs
MODEL = [((0, 11, 0), (16, 14, 16), "#top")] + [((x, 0, z), (x + 3, 11, z + 3), "#side") for x in (1, 12) for z in (1, 12)] \
    + [((2, 5, 2), (14, 6, 14), "#side")]


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "look", "craft", "info"}, {"strokes", "tool", "recipes", "name", "map"})
    if not 1 <= e.get("strokes", 4) <= 32 or len(e["look"]) != 2:
        sys.exit("%s: strokes is 1 to 32, look is (top texture, side texture)" % uid)
    for name, ins, results in e.get("recipes", ()):
        if not 1 <= len(ins) <= 4 or not 1 <= len(results) <= 4:
            sys.exit("%s/%s: 1 to 4 ingredients and results" % (uid, name))


def main():
    owned, rows, known = Owned(HERE / "generated_benches.json", __file__), [], names()
    for e in BENCHES:
        check(e)
        uid, key = e["id"], "block.%s.%s" % (g.MOD, e["id"])
        owned.new(uid, e, key)
        label, strokes, tool = e.get("name", title(uid)), e.get("strokes", 4), e.get("tool")
        foods = dishes(uid)
        if not foods and not e.get("recipes"):
            sys.exit('%s: no job: give "recipes", or dishes of kind "%s" in foods_table.py' % (uid, uid))
        needs = "null" if tool is None else '"%s%s"' % ("#" if tool.startswith("#") else "", g.ref(tool.lstrip("#")))
        rows.append('        BenchKit.bench("%s", %d, %s, MapColor.%s);' % (uid, strokes, needs, e.get("map", "WOOD")))
        g.write_model("block/%s/block" % uid, {"parent": "minecraft:block/block", "textures": {
            "top": e["look"][0], "side": e["look"][1], "particle": e["look"][1]}, "elements": [g.box(*b) for b in MODEL]})
        g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"variants": {
            "facing=%s" % side: {"model": "%s:block/%s/block" % (g.MOD, uid), **({"y": y} if y else {})}
            for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        g.block_item(uid)
        g.loot(uid)
        owned.file(g.ASSETS / ("models/block/%s/block.json" % uid), g.ASSETS / ("blockstates/%s.json" % uid),
                   g.ASSETS / ("models/item/%s.json" % uid), g.DATA / ("loot_table/blocks/%s.json" % uid))
        owned.tag("minecraft:block/mineable/axe", uid)
        pattern, keys = e["craft"]
        g.shaped("crafting/benches/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid)
        owned.file(g.RECIPES / ("crafting/benches/%s.json" % uid))
        for name, ins, results in e.get("recipes", ()):
            path = "%s/benches/%s" % (uid, name)
            g.processing(uid, path, ins, results)
            owned.file(g.RECIPES / (path + ".json"))
        how = "Right-click to lay ingredients on it, then %d times %s to make the dish. Sneak with an empty hand to take them back." % (
            strokes, "with %s" % said(tool, known) if tool else "with an empty hand")
        owned.lang({key: label, "%s.recipe.%s" % (g.MOD, uid): label, **g.tooltip(key, e["info"], ("When used", how)),
                    **g.info(uid, e["info"] + " " + how)})
    fill_marks(JAVA, rows)
    print("%d benches, %d removed" % (len(BENCHES), owned.finish()))


if __name__ == "__main__":
    main()
