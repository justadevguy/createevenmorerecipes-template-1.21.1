#!/usr/bin/env python3
"""Generates the Frontier FR18 assets and recipes: Andesite Alloy decor.

Usage (from the repo root): python3 tools/frontier/gen_andesite_decor.py

Blocks (ids in `AndesiteDecor.java`): andesite_alloy_bricks / _brick_stairs / _brick_slab / _brick_wall,
small_andesite_alloy_bricks, andesite_alloy_tiles / _tile_stairs / _tile_slab, andesite_alloy_pillar, andesite_alloy_grate.
Writes: the textures textures/block/andesite_decor/*.png (drawn with Pillow in the tone ladder of Create's
block/andesite_block texture, seeded), models (cube, stairs, slab, wall via vanilla parents, pillar, grate with
cutout), blockstates, item models, loot tables (slabs drop 2 when double), the mineable / walls / stairs / slabs /
frontier_items tag entries (appended, never duplicated), the crafting and stonecutting recipes
(recipe/{crafting,stonecutting}/frontier/) and the advancement frontier/andesite_decor. The lang block is hand-added.
A rerun leaves git status clean.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, create_texture, luminance, write_model  # noqa: E402

from PIL import Image  # noqa: E402

RES = ASSETS.parent.parent
DATA = RES / "data" / MOD
MC_TAGS = RES / "data" / "minecraft" / "tags"
TEX = "%s:block/andesite_decor/" % MOD

# ---- Tone ladder: the distinct colours of Create's andesite_block texture, darkest to lightest ------------------------
_tones = sorted(set(p[:3] for p in create_texture("block/andesite_block").getdata()), key=luminance)
assert len(_tones) == 13, _tones
D0, D1, D2, D3, M0, M1, M2, M3, L0, L1, L2, L3, L4 = _tones


# ---- JSON helpers ---------------------------------------------------------------------------------------------------

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def add_tag_values(path, values):
    tag = json.loads(path.read_text()) if path.exists() else {"values": []}
    for v in values:
        if v not in tag["values"]:
            tag["values"].append(v)
    write_json(path, tag)


# ---- Textures -------------------------------------------------------------------------------------------------------

def noisy(rnd, tones, weights=None):
    return rnd.choices(tones, weights=weights)[0]


def new_image():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0)), None


def brick_texture(seed, row_h, brick_w, stagger):
    """Running-bond bricks: each cell is brick_w x row_h with mortar on its right column and bottom row."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(16):
        row, cy = divmod(y, row_h)
        shift = stagger if row % 2 else 0
        for x in range(16):
            col, cx = divmod((x + shift) % 16, brick_w)
            if cx == brick_w - 1 or cy == row_h - 1:
                c = noisy(rnd, [D1, D2, D3], [3, 3, 1]) if cx != brick_w - 1 or cy != row_h - 1 else D0
            else:
                base = noisy(rnd, [M2, M3, L0, L1], [3, 4, 3, 1])
                # Per-brick tint so neighbours differ a little.
                tint = (row * 7 + col * 3 + seed) % 3
                if tint == 0:
                    base = M2 if base == M3 else base
                if cy == 0:
                    base = L1 if rnd.random() < 0.7 else L2
                elif cx == 0:
                    base = L0 if rnd.random() < 0.7 else L1
                elif cy == row_h - 2 or cx == brick_w - 2:
                    base = M1 if rnd.random() < 0.7 else M0
                c = base
            px[x, y] = c + (255,)
    return img


def tiles_texture(seed):
    """2x2 bevelled square tiles with a recessed centre and mortar between them."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            cx, cy = x % 8, y % 8
            if cx == 7 or cy == 7:
                c = D1 if rnd.random() < 0.6 else D2
            elif cx == 0 or cy == 0:
                c = L2 if rnd.random() < 0.7 else L3
            elif cx == 6 or cy == 6:
                c = M1 if rnd.random() < 0.7 else M0
            elif 2 <= cx <= 4 and 2 <= cy <= 4:
                # Recessed centre: lit on the lower right, shaded on the upper left.
                if cx == 2 or cy == 2:
                    c = M0
                elif cx == 4 or cy == 4:
                    c = L1
                else:
                    c = M3
            else:
                c = noisy(rnd, [M2, M3, L0], [3, 4, 2])
            px[x, y] = c + (255,)
    return img


# Column and row tone ladders of the pillar's fluted shaft and its trim bands.
_PILLAR_COLS = [D1, L2, L0, M2, M1, D3, D2, M2, M3, L1, L0, M2, M1, D3, M0, D1]
_PILLAR_ROWS = {0: D1, 1: L2, 2: M0, 13: L0, 14: M0, 15: D1}


def pillar_side_texture(seed):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            if y in _PILLAR_ROWS:
                c = _PILLAR_ROWS[y]
                if y in (1, 13) and rnd.random() < 0.3:
                    c = L3 if y == 1 else L1
            else:
                c = _PILLAR_COLS[x]
                if c in (M2, M3, L0) and rnd.random() < 0.25:
                    c = rnd.choice([M2, M3, L0])
            px[x, y] = c + (255,)
    return img


def pillar_top_texture(seed):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            d = min(x, y, 15 - x, 15 - y)
            if d == 0:
                c = D1
            elif d == 1:
                c = L2 if (x == 1 or y == 1) else M0
            elif d in (2, 3):
                c = noisy(rnd, [M2, M3, L0], [3, 4, 2])
            elif d == 4:
                c = M0 if (x == 4 or y == 4) else L1
            else:
                c = noisy(rnd, [M1, M2, M3], [3, 3, 1])
            px[x, y] = c + (255,)
    for (x, y) in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[x, y] = (L4 if (x, y) == (7, 7) else D3 if (x, y) == (8, 8) else L1) + (255,)
    return img


def grate_texture(seed):
    """A 2x2 grid of 5x5 openings in a 2px frame and 2px cross bars; rivets where the bars cross."""
    bars = {0, 1, 7, 8, 14, 15}
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(seed)

    def solid(x, y):
        return x < 0 or y < 0 or x > 15 or y > 15 or x in bars or y in bars

    for y in range(16):
        for x in range(16):
            if not solid(x, y):
                continue
            above, below, left, right = solid(x, y - 1), solid(x, y + 1), solid(x - 1, y), solid(x + 1, y)
            if not above or not left:
                c = L2 if rnd.random() < 0.7 else L1
            elif not below or not right:
                c = D3 if rnd.random() < 0.7 else D2
            else:
                c = noisy(rnd, [M2, M3, L0, M1], [3, 4, 2, 2])
            px[x, y] = c + (255,)
    for (x, y), c in (((7, 7), L4), ((8, 7), L1), ((7, 8), L1), ((8, 8), D2),
                      ((0, 0), L3), ((15, 0), L2), ((0, 15), L2), ((15, 15), D2)):
        px[x, y] = c + (255,)
    return img


def write_textures():
    out = ASSETS / "textures" / "block" / "andesite_decor"
    out.mkdir(parents=True, exist_ok=True)
    brick_texture(11, 4, 8, 4).save(out / "bricks.png")
    brick_texture(23, 4, 4, 2).save(out / "small_bricks.png")
    tiles_texture(37).save(out / "tiles.png")
    pillar_side_texture(41).save(out / "pillar.png")
    pillar_top_texture(43).save(out / "pillar_top.png")
    grate_texture(53).save(out / "grate.png")


# ---- Models, blockstates, loot tables -------------------------------------------------------------------------------

BRICKS, BRICK_STAIRS, BRICK_SLAB, BRICK_WALL = ("andesite_alloy_bricks", "andesite_alloy_brick_stairs",
                                                "andesite_alloy_brick_slab", "andesite_alloy_brick_wall")
SMALL = "small_andesite_alloy_bricks"
TILES, TILE_STAIRS, TILE_SLAB = "andesite_alloy_tiles", "andesite_alloy_tile_stairs", "andesite_alloy_tile_slab"
PILLAR, GRATE = "andesite_alloy_pillar", "andesite_alloy_grate"
ALL = [BRICKS, BRICK_STAIRS, BRICK_SLAB, BRICK_WALL, SMALL, TILES, TILE_STAIRS, TILE_SLAB, PILLAR, GRATE]

CUBES = {BRICKS: "bricks", SMALL: "small_bricks", TILES: "tiles"}
# (base block id, texture name) of each stairs / slab / wall.
STAIRS = {BRICK_STAIRS: (BRICKS, "bricks"), TILE_STAIRS: (TILES, "tiles")}
SLABS = {BRICK_SLAB: (BRICKS, "bricks"), TILE_SLAB: (TILES, "tiles")}
WALLS = {BRICK_WALL: (BRICKS, "bricks")}


def blockstate(bid, obj):
    write_json(ASSETS / "blockstates" / (bid + ".json"), obj)


def model(path, obj):
    write_json(ASSETS / "models" / (path + ".json"), obj)


def item_model(bid, parent):
    model("item/" + bid, {"parent": parent})


def mdl(name):
    return "%s:block/%s" % (MOD, name)


def stairs_blockstate(bid):
    base = {"east": 0, "south": 90, "west": 180, "north": 270}
    variants = {}
    for facing, y in base.items():
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                left = shape.endswith("left")
                if half == "bottom":
                    yy = (y - 90) % 360 if left else y
                else:
                    yy = (y + 90) % 360 if shape.endswith("right") else y
                m = bid + ("" if shape == "straight" else "_" + shape.split("_")[0])
                entry = {"model": mdl(m)}
                if half == "top":
                    entry["x"] = 180
                if yy:
                    entry["y"] = yy
                if half == "top" or yy:
                    entry["uvlock"] = True
                variants["facing=%s,half=%s,shape=%s" % (facing, half, shape)] = entry
    blockstate(bid, {"variants": variants})


def wall_blockstate(bid):
    parts = [{"when": {"up": "true"}, "apply": {"model": mdl(bid + "_post")}}]
    for kind, suffix in (("low", "_side"), ("tall", "_side_tall")):
        for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            apply = {"model": mdl(bid + suffix), "uvlock": True}
            if y:
                apply["y"] = y
            parts.append({"when": {side: kind}, "apply": apply})
    blockstate(bid, {"multipart": parts})


def loot(bid, double_slab=False):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, bid)}
    cond = [{"condition": "minecraft:survives_explosion"}]
    if double_slab:
        entry["functions"] = [
            {"function": "minecraft:set_count", "add": False, "count": 2.0, "conditions": [
                {"condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, bid),
                 "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
        cond = []
    write_json(DATA / "loot_table" / "blocks" / (bid + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry], "conditions": cond}],
        "random_sequence": "%s:blocks/%s" % (MOD, bid)})


def write_blocks():
    for bid, tex in CUBES.items():
        model("block/" + bid, {"parent": "minecraft:block/cube_all", "textures": {"all": TEX + tex}})
        blockstate(bid, {"variants": {"": {"model": mdl(bid)}}})
        item_model(bid, mdl(bid))
        loot(bid)
    for bid, (base, tex) in STAIRS.items():
        t = {"bottom": TEX + tex, "top": TEX + tex, "side": TEX + tex}
        model("block/" + bid, {"parent": "minecraft:block/stairs", "textures": t})
        model("block/" + bid + "_inner", {"parent": "minecraft:block/inner_stairs", "textures": t})
        model("block/" + bid + "_outer", {"parent": "minecraft:block/outer_stairs", "textures": t})
        stairs_blockstate(bid)
        item_model(bid, mdl(bid))
        loot(bid)
    for bid, (base, tex) in SLABS.items():
        t = {"bottom": TEX + tex, "top": TEX + tex, "side": TEX + tex}
        model("block/" + bid, {"parent": "minecraft:block/slab", "textures": t})
        model("block/" + bid + "_top", {"parent": "minecraft:block/slab_top", "textures": t})
        blockstate(bid, {"variants": {"type=bottom": {"model": mdl(bid)}, "type=double": {"model": mdl(base)},
                                       "type=top": {"model": mdl(bid + "_top")}}})
        item_model(bid, mdl(bid))
        loot(bid, double_slab=True)
    for bid, (base, tex) in WALLS.items():
        t = {"wall": TEX + tex}
        for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"),
                               ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")):
            model("block/" + bid + suffix, {"parent": "minecraft:block/" + parent, "textures": t})
        wall_blockstate(bid)
        item_model(bid, mdl(bid + "_inventory"))
        loot(bid)
    # Pillar (rotated pillar: axis y / z / x).
    model("block/" + PILLAR, {"parent": "minecraft:block/cube_column",
                              "textures": {"end": TEX + "pillar_top", "side": TEX + "pillar"}})
    model("block/" + PILLAR + "_horizontal", {"parent": "minecraft:block/cube_column_horizontal",
                                              "textures": {"end": TEX + "pillar_top", "side": TEX + "pillar"}})
    blockstate(PILLAR, {"variants": {"axis=y": {"model": mdl(PILLAR)},
                                      "axis=z": {"model": mdl(PILLAR + "_horizontal"), "x": 90},
                                      "axis=x": {"model": mdl(PILLAR + "_horizontal"), "x": 90, "y": 90}}})
    item_model(PILLAR, mdl(PILLAR))
    loot(PILLAR)
    # Grate: see-through, so cutout; waterlogged keeps the same model.
    model("block/" + GRATE, {"parent": "minecraft:block/cube_all", "render_type": "minecraft:cutout",
                             "textures": {"all": TEX + "grate"}})
    blockstate(GRATE, {"variants": {"": {"model": mdl(GRATE)}}})
    item_model(GRATE, mdl(GRATE))
    loot(GRATE)


# ---- Tags -----------------------------------------------------------------------------------------------------------

def write_tags():
    ids = ["%s:%s" % (MOD, b) for b in ALL]
    add_tag_values(MC_TAGS / "block" / "mineable" / "pickaxe.json", ids)
    add_tag_values(DATA / "tags" / "item" / "frontier_items.json", ids)
    for kind, group in (("stairs", STAIRS), ("slabs", SLABS), ("walls", WALLS)):
        v = ["%s:%s" % (MOD, b) for b in group]
        add_tag_values(MC_TAGS / "block" / (kind + ".json"), v)
        add_tag_values(MC_TAGS / "item" / (kind + ".json"), v)


# ---- Recipes --------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": i if ":" in i else "%s:%s" % (MOD, i)}


def shaped(rid, pattern, key, result, count):
    write_json(DATA / "recipe" / "crafting" / "frontier" / (rid + ".json"), {
        "type": "minecraft:crafting_shaped", "category": "building", "pattern": pattern,
        "key": {k: item(v) for k, v in key.items()},
        "result": {"count": count, "id": "%s:%s" % (MOD, result)}})


def cut(result, source, count=1):
    src = source.split(":")[-1]
    write_json(DATA / "recipe" / "stonecutting" / "frontier" / ("%s_from_%s.json" % (result, src)), {
        "type": "minecraft:stonecutting", "ingredient": item(source),
        "result": {"id": "%s:%s" % (MOD, result), "count": count}})


def write_recipes():
    alloy = {"#": "create:andesite_alloy"}
    shaped(BRICKS, ["##", "##"], alloy, BRICKS, 4)
    shaped(SMALL, ["##", "##"], {"#": BRICKS}, SMALL, 4)
    shaped(TILES, ["##", "##"], {"#": SMALL}, TILES, 4)
    for base, stairs, slab, wall in ((BRICKS, BRICK_STAIRS, BRICK_SLAB, BRICK_WALL), (TILES, TILE_STAIRS, TILE_SLAB, None)):
        shaped(stairs, ["#  ", "## ", "###"], {"#": base}, stairs, 4)
        shaped(slab, ["###"], {"#": base}, slab, 6)
        if wall:
            shaped(wall, ["###", "###"], {"#": base}, wall, 6)
    shaped(PILLAR, ["#", "#"], {"#": BRICKS}, PILLAR, 2)
    shaped(GRATE, [" # ", "# #", " # "], {"#": BRICKS}, GRATE, 4)

    block = "create:andesite_alloy_block"
    counts = {BRICK_SLAB: 2, TILE_SLAB: 2}
    for r in ALL:
        cut(r, block, counts.get(r, 1))
    for r in (BRICK_STAIRS, BRICK_SLAB, BRICK_WALL, SMALL, TILES, PILLAR, GRATE):
        cut(r, BRICKS, counts.get(r, 1))
    for r in (BRICKS, TILES):
        cut(r, SMALL)
    for r in (TILE_STAIRS, TILE_SLAB, BRICKS, SMALL):
        cut(r, TILES, counts.get(r, 1))


def write_advancement():
    write_json(DATA / "advancement" / "frontier" / "andesite_decor.json", {
        "display": {
            "icon": {"id": "%s:%s" % (MOD, BRICKS)},
            "title": {"translate": "advancements.%s.frontier.andesite_decor.title" % MOD},
            "description": {"translate": "advancements.%s.frontier.andesite_decor.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "parent": "%s:frontier/andesite_mechanism" % MOD,
        "criteria": {"got_it": {"trigger": "minecraft:inventory_changed", "conditions": {
            "items": [{"items": ["%s:%s" % (MOD, b) for b in ALL]}]}}},
        "requirements": [["got_it"]]})


if __name__ == "__main__":
    write_textures()
    write_blocks()
    write_tags()
    write_recipes()
    write_advancement()
