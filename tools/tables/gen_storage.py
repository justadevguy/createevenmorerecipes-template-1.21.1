#!/usr/bin/env python3
"""Writes the storage and display blocks of storage_table.py (format there): lines of storagekit/StorageKit."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from storage_table import STORAGE  # noqa: E402
from travel_art import clone  # noqa: E402
from tables_common import METALS, TURN, Owned, check_keys, g, names, one, said, title, ponder, write_text  # noqa: E402
import art  # noqa: E402

JAVA = g.JAVA / "storagekit/GeneratedStorage.java"
TEX = "block/storage/"
SHAPES = ("crate", "case", "shelf", "plinth")
HOW = {"crate": "on its front", "case": "behind glass", "shelf": "on its boards", "plinth": "on top"}


def rack(owned, e):
    """A Racking Bay of its own size: lanes of one item type each, `depth` stacks a lane."""
    uid, key = e["id"], "block.%s.%s" % (g.MOD, e["id"])
    check_keys(e, {"id", "shape", "lanes", "depth", "colour", "craft", "info"}, {"name", "map"})
    if not 1 <= e["lanes"] <= 16 or not 1 <= e["depth"] <= 64:
        sys.exit("%s: 1 to 16 lanes of 1 to 64 stacks" % uid)
    owned.new(uid, e, key)
    clone(owned, "racking_bay", uid, e["colour"], True)
    pattern, keys, *count = e["craft"]
    g.shaped("crafting/storage/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
    owned.file(g.RECIPES / ("crafting/storage/%s.json" % uid))
    holds = "%d lanes of one item type, %d stacks each." % (e["lanes"], e["depth"])
    owned.lang({key: e.get("name", title(uid)), **g.tooltip(key, e["info"], ("When placed", holds)),
                **g.info(uid, "%s %s" % (e["info"], holds))})


def shows(e):
    if "shows" in e:
        return e["shows"]
    if e["shape"] == "crate" or e.get("window"):
        return 0, 0
    wide = next(n for n in range(1, 9) if n * n >= e["slots"])
    return wide, -(-e["slots"] // wide)


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "slots", "shape", "look", "craft", "info"}, {"window", "shows", "only", "limit", "tool", "name", "map", "ponder", "code"})
    if e["shape"] not in SHAPES:
        sys.exit("%s: shapes are %s" % (uid, " ".join(SHAPES)))
    if not 1 <= e["slots"] <= 54 or e.get("window") and e["slots"] % 9:
        sys.exit("%s: 1 to 54 slots, full rows of 9 with a window" % uid)
    columns, rows = shows(e)
    if columns * rows > 16 or not e.get("window") and columns * rows > e["slots"]:
        sys.exit("%s: shows at most 16 items, and no more places than slots" % uid)
    if isinstance(e["look"][0], str) and e["look"][0] not in METALS:
        sys.exit("%s: materials are %s or an RGB" % (uid, " ".join(METALS)))
    if not 1 <= e.get("limit", 64) <= 64 or e.get("tool", "pickaxe") not in ("pickaxe", "axe"):
        sys.exit("%s: limit is 1 to 64, tool pickaxe or axe" % uid)
    if e.get("only", "").startswith("#"):
        ns, path = one(e["only"])[1:].split(":")
        near = g.RES_DATA / ns / "tags/item" / (path + ".json")
        if ns == g.MOD and not near.exists():
            sys.exit("%s: no item tag %s" % (uid, e["only"]))


def elements(e):
    """Facing north."""
    shape = e["shape"]
    if shape == "case":
        glass = [((1, 3, 1), (15, 14, 1.5)), ((1, 3, 14.5), (15, 14, 15)), ((1, 3, 1.5), (1.5, 14, 14.5)), ((14.5, 3, 1.5), (15, 14, 14.5))]
        posts = [((x, 3, z), (x + 2, 14, z + 2), "#side") for x in (0, 14) for z in (0, 14)]
        return [((0, 0, 0), (16, 3, 16), "#side"), ((0, 14, 0), (16, 16, 16), "#side"), *posts, *((a, b, "#glass") for a, b in glass)]
    if shape == "shelf":
        columns, rows = shows(e)
        cell = 12 / max(columns, rows, 1)
        boards = [8 + (r - rows / 2) * cell for r in range(1, rows)]
        return [((0, 0, 14), (16, 16, 16), "#front"), ((0, 0, 0), (16, 1.5, 14), "#side"), ((0, 14.5, 4), (16, 16, 14), "#side"),
                ((0, 1.5, 0), (1.5, 16, 4), "#side"), ((14.5, 1.5, 0), (16, 16, 4), "#side"),
                ((0, 1.5, 4), (1.5, 14.5, 14), "#side"), ((14.5, 1.5, 4), (16, 14.5, 14), "#side"),
                *(((1.5, y - 0.5, 4), (14.5, y + 0.5, 14), "#side") for y in boards)]
    return [((1, 0, 1), (15, 3, 15), "#side"), ((3, 3, 3), (13, 13, 13), "#front"), ((1, 13, 1), (15, 16, 15), "#side")]


def imports(rows):
    wanted = ["com.more_recipes.even_more_recipes.indlog.floor.IndFloor"] * ("IndFloor." in rows) \
        + ["net.minecraft.world.level.material.MapColor"] * bool(rows)
    return "".join("\nimport %s;" % name for name in wanted) + "\n" * bool(wanted)


def java():
    rows = ""
    for e in STORAGE:
        if e["shape"] == "rack":
            rows += '        IndFloor.rack("%s", %d, %d, MapColor.%s);\n' % (e["id"], e["lanes"], e["depth"], e.get("map", "COLOR_GRAY"))
            continue
        only = '"%s"' % one(e["only"]) if "only" in e else "null"
        if only != "null" and ":" not in only:
            only = '"%s"' % g.ref(e["only"])
        code = e.get("code")  # own classes: (package.under.ours, BlockClass, BlockEntityClass)
        extra = ", com.more_recipes.even_more_recipes.%s.%s::new, com.more_recipes.even_more_recipes.%s.%s::new" % (e["code"][0], e["code"][1], e["code"][0], e["code"][2]) if code else ""
        rows += '        StorageKit.storage("%s", new StorageSpec(%d, %d, %s, %s, StorageSpec.Look.%s, %d, %d), MapColor.%s%s);\n' % (
            e["id"], e["slots"], e.get("limit", 64), str(bool(e.get("window"))).lower(), only, e["shape"].upper(), *shows(e), e.get("map", "METAL"),
            extra)
    return """package com.more_recipes.even_more_recipes.storagekit;
%s
/** Generated by tools/tables/gen_storage.py: never edit by hand, add an entry to tools/tables/storage_table.py instead. */
public final class GeneratedStorage {

    private GeneratedStorage() {}

    /** Registers everything; called once by {@link StorageKit#init}. */
    static void init() {
%s    }
}
""" % (imports(rows), rows)


def main():
    owned, known = Owned(HERE / "generated_storage.json", __file__, g.TOOLS / "art.py"), names()
    for e in STORAGE:
        if e["shape"] == "rack":
            rack(owned, e)
            continue
        check(e)
        uid, label, key = e["id"], e.get("name", title(e["id"])), "block.%s.%s" % (g.MOD, e["id"])
        owned.new(uid, e, key)
        base, accent = METALS.get(e["look"][0], e["look"][0]) if isinstance(e["look"][0], str) else e["look"][0], e["look"][1]
        plain = art.plate(base, 3)
        for part, img in {"side": art.casing(base, accent, False), "front": plain}.items():
            g.save_texture("%s%s_%s" % (TEX, uid, part), img)
            owned.file(g.ASSETS / ("textures/%s%s_%s.png" % (TEX, uid, part)))
        ref = {p: "%s:%s%s_%s" % (g.MOD, TEX, uid, p) for p in ("side", "front")}
        if e["shape"] == "crate":
            model = {"parent": "minecraft:block/orientable", "textures": {"top": ref["side"], "side": ref["side"], "front": ref["front"]}}
        else:
            model = {"parent": "minecraft:block/block", "textures": {**ref, "particle": ref["side"]}, "elements": [g.box(*b) for b in elements(e)]}
            if e["shape"] == "case":
                model["textures"]["glass"], model["render_type"] = "minecraft:block/glass", "minecraft:cutout"
        g.write_model("block/%s/block" % uid, model)
        g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"variants": {
            "facing=%s" % side: {"model": "%s:block/%s/block" % (g.MOD, uid), **TURN[side]} for side in ("north", "east", "south", "west")}})
        g.block_item(uid)
        g.loot(uid)
        owned.tag("minecraft:block/mineable/" + e.get("tool", "pickaxe"), uid)
        pattern, keys, *count = e["craft"]
        g.shaped("crafting/storage/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
        owned.file(g.ASSETS / ("models/block/%s/block.json" % uid), g.ASSETS / ("blockstates/%s.json" % uid),
                   g.ASSETS / ("models/item/%s.json" % uid), g.DATA / ("loot_table/blocks/%s.json" % uid),
                   g.RECIPES / ("crafting/storage/%s.json" % uid))
        columns, rows = shows(e)
        limit = e.get("limit", 64)
        holds = "Holds %d stacks" % e["slots"] if limit == 64 else "Holds %d x %d items" % (e["slots"], limit) if limit > 1 else \
            "Holds %d item%s" % (e["slots"], "s" * (e["slots"] > 1))
        if "only" in e:
            holds += ", only " + said(one(e["only"]), known)
        if columns * rows:
            holds += ", and shows %s %s" % ("them" if columns * rows >= e["slots"] else "the first %d" % (columns * rows), HOW[e["shape"]])
        use = "Click it to open it." if e.get("window") else "Click it with an item to put it in, with an empty hand to take the last one out."
        owned.lang({key: label, **g.tooltip(key, e["info"], ("When placed", holds + ".")),
                    **g.info(uid, "%s %s. %s Funnels and arms work with it, and a comparator reads how full it is." % (e["info"], holds, use))})
    write_text(JAVA, java())
    print("%d storage blocks, %d removed" % (len(STORAGE), owned.finish()))

    ponder()  # their Ponder scenes (ponder_tables.py)

if __name__ == "__main__":
    main()
