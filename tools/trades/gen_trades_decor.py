"""Trades chat 11: six decor sets (stairs, slabs and walls of existing Trades blocks, three candelabra).

Writes blockstates, models, loot tables, crafting recipes, the stairs / slabs / walls tags (block + item), the `trades_items` tag, lang and
two advancements of the `trades/` tree. Reuses the stairs / slab / wall writers of `tools/frontier/gen_andesite_decor.py`. Mirrored by
`trades/tiers/TradeDecor.java` (its `family(...)` rows): change both. Never hand-edit what it writes.

The tool tags are not written here: run `python3 tools/tag_add.py` for the printed ids (mineable/pickaxe: masonry, mosaics, plates;
mineable/hoe: bales; mineable/shovel: cob). Usage (repo root): python3 tools/trades/gen_trades_decor.py
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
from trades_common import MOD, MODID_DATA, append_tag, build_advancements, mod, write_json, write_lang  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box as uv_box  # noqa: E402

TEX = MOD + ":block/trades/"
MC = dec.MC_TAGS

# (base id, name, (side texture, top texture), wall?, tool tag)
FAMILIES = [
    ("straw_bale", "Straw Bale", ("straw_bale", "straw_bale_top"), False, "hoe"),
    ("fodder_bale", "Fodder Bale", ("fodder_bale", "fodder_bale_top"), False, "hoe"),
    ("cob", "Cob", ("cob", "cob"), True, "shovel"),
    ("wattle_and_daub", "Wattle and Daub", ("wattle_and_daub", "wattle_and_daub"), True, "shovel"),
    ("terracotta_mosaic", "Terracotta Mosaic", ("terracotta_mosaic", "terracotta_mosaic"), False, "pickaxe"),
    ("ceramic_mosaic", "Ceramic Mosaic", ("ceramic_mosaic", "ceramic_mosaic"), False, "pickaxe"),
    ("smalti_mosaic", "Smalti Mosaic", ("smalti_mosaic", "smalti_mosaic"), False, "pickaxe"),
    ("harlequin_mosaic", "Harlequin Mosaic", ("harlequin_mosaic", "harlequin_mosaic"), False, "pickaxe"),
    ("mortared_bricks", "Mortared Bricks", ("mortared_bricks", "mortared_bricks"), True, "pickaxe"),
    ("mortared_stone", "Mortared Stone", ("mortared_stone", "mortared_stone"), True, "pickaxe"),
    ("riveted_plate", "Riveted Plate", ("riveted_plate", "riveted_plate"), True, "pickaxe"),
    ("boiler_plate", "Boiler Plate", ("boiler_plate", "boiler_plate"), True, "pickaxe"),
]
# (id, name, metal block texture, ingot)
CANDELABRA = [
    ("copper_candelabra", "Copper Candelabrum", "minecraft:block/copper_block", "minecraft:copper_ingot"),
    ("iron_candelabra", "Iron Candelabrum", "minecraft:block/iron_block", "minecraft:iron_ingot"),
    ("gold_candelabra", "Gold Candelabrum", "minecraft:block/gold_block", "minecraft:gold_ingot"),
]


def shaped(rid, pattern, key, result, count):
    write_json(MODID_DATA / "recipe/crafting/trades_decor" / (rid + ".json"), {
        "type": "minecraft:crafting_shaped", "category": "building", "pattern": pattern,
        "key": {k: {"item": v} for k, v in key.items()}, "result": {"count": count, "id": result}})


def family(base, name, tex, wall):
    side, top = TEX + tex[0], TEX + tex[1]
    t = {"bottom": top, "top": top, "side": side}
    ids = []
    stairs, slab, wl = base + "_stairs", base + "_slab", base + "_wall"
    dec.model("block/" + stairs, {"parent": "minecraft:block/stairs", "textures": t})
    dec.model("block/" + stairs + "_inner", {"parent": "minecraft:block/inner_stairs", "textures": t})
    dec.model("block/" + stairs + "_outer", {"parent": "minecraft:block/outer_stairs", "textures": t})
    dec.stairs_blockstate(stairs)
    dec.item_model(stairs, dec.mdl(stairs))
    dec.loot(stairs)
    dec.model("block/" + slab, {"parent": "minecraft:block/slab", "textures": t})
    dec.model("block/" + slab + "_top", {"parent": "minecraft:block/slab_top", "textures": t})
    dec.blockstate(slab, {"variants": {"type=bottom": {"model": dec.mdl(slab)}, "type=double": {"model": dec.mdl(base)},
                                       "type=top": {"model": dec.mdl(slab + "_top")}}})
    dec.item_model(slab, dec.mdl(slab))
    dec.loot(slab, double_slab=True)
    shaped(stairs, ["A  ", "AA ", "AAA"], {"A": mod(base)}, mod(stairs), 4)
    shaped(slab, ["AAA"], {"A": mod(base)}, mod(slab), 6)
    ids += [stairs, slab]
    if wall:
        for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"),
                               ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")):
            dec.model("block/" + wl + suffix, {"parent": "minecraft:block/" + parent, "textures": {"wall": side}})
        dec.wall_blockstate(wl)
        dec.item_model(wl, dec.mdl(wl + "_inventory"))
        dec.loot(wl)
        shaped(wl, ["AAA", "AAA"], {"A": mod(base)}, mod(wl), 6)
        ids.append(wl)
    return ids


def box(frm, to, tex):
    return {"from": frm, "to": to, "faces": {f: {"texture": tex} for f in ("north", "south", "east", "west", "up", "down")}}


def candle(x):
    """One candle standing on the arm at `x`: the vanilla texture only draws a 2 px strip (side 8..14, top 6..8, wick 5..6)."""
    side, top = [0, 8, 2, 11.5], [0, 6, 2, 8]
    body = uv_box([x - 1, 10.5, 7], [x + 1, 14, 9], "#candle", uv={
        **{f: side for f in ("north", "east", "south", "west")}, "up": top, "down": top})
    wick = [uv_box([x - 0.5, 14, 8], [x + 0.5, 15, 8], "#candle", faces=("north", "south"), uv=[0, 5, 1, 6])
            | {"rotation": {"angle": angle, "axis": "y", "origin": [x, 14, 8]}} for angle in (45, -45)]
    return [body, *wick]


def candelabrum(cid, metal_tex, ingot):
    elements = [box([5, 0, 6], [11, 2, 10], "#metal"), box([7.25, 2, 7.25], [8.75, 10, 8.75], "#metal"),
                box([3, 9, 7.25], [13, 10.5, 8.75], "#metal"),
                *(e for x in (4, 8, 12) for e in candle(x))]
    dec.model("block/" + cid, {"parent": "minecraft:block/block", "textures": {"metal": metal_tex, "candle": "minecraft:block/candle_lit", "particle": metal_tex},
                               "elements": elements})
    dec.blockstate(cid, {"variants": {"": {"model": dec.mdl(cid)}}})
    dec.item_model(cid, dec.mdl(cid))
    dec.loot(cid)
    shaped(cid, ["CCC", " I ", " I "], {"C": "minecraft:candle", "I": ingot}, mod(cid), 1)


def lang(names, tree_ids):
    L = {}
    B = "block." + MOD + "."
    for base, name, _tex, wall, _tool in FAMILIES:
        for kind, label, text in (("stairs", "Stairs", "stairs"), ("slab", "Slab", "slab"), ("wall", "Wall", "wall")):
            if kind == "wall" and not wall:
                continue
            L[B + base + "_" + kind] = "%s %s" % (name, label)
            L[B + base + "_" + kind + ".tooltip.summary"] = "A %s of _%s_: decor, crafted from the block." % (text, name)
    for cid, name, _t, _i in CANDELABRA:
        L[B + cid] = name
        L[B + cid + ".tooltip.summary"] = "Three candles on a metal stand: a standing light source (_light 12_), no burning down."
    L.update(build_advancements([
        ("decor_sets", "root", "own", tree_ids, "task", "Trim and Trappings", "Craft stairs, a slab or a wall of a Trades block"),
        ("candelabra", "root", "place", [c[0] for c in CANDELABRA], "task", "Candlelit Supper", "Place a candelabrum"),
    ]))
    return L


def main():
    ids = []
    for base, name, tex, wall, tool in FAMILIES:
        ids += family(base, name, tex, wall)
    for cid, _name, metal, ingot in CANDELABRA:
        candelabrum(cid, metal, ingot)
    cids = [c[0] for c in CANDELABRA]
    stairs = [mod(i) for i in ids if i.endswith("_stairs")]
    slabs = [mod(i) for i in ids if i.endswith("_slab")]
    walls = [mod(i) for i in ids if i.endswith("_wall")]
    for kind, values in (("stairs", stairs), ("slabs", slabs), ("walls", walls)):
        for side in ("block", "item"):
            append_tag(MC / side / (kind + ".json"), values)
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ids + cids])
    write_lang(lang(ids, [mod(i) for i in ids if i.endswith("_stairs")]))
    for tool in ("pickaxe", "hoe", "shovel"):
        group = [mod(b + s) for b, _n, _t, w, tl in FAMILIES if tl == tool for s in ("_stairs", "_slab") + (("_wall",) if w else ())]
        if tool == "pickaxe":
            group += [mod(c) for c in cids]
        print("python3 tools/tag_add.py mineable/%s %s" % (tool, " ".join(group)))
    print("trades chat 11: %d decor blocks + %d candelabra written" % (len(ids), len(cids)))


if __name__ == "__main__":
    main()
