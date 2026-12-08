#!/usr/bin/env python3
"""Generates the Quartz update's Q2 decor: textures, models, blockstates, item models, loot tables and recipes of the
134 decor blocks (14 each for the nine new quartz types, 8 for Rose). Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_quartz_decor.py [path/to/minecraft_client.jar]

Blocks per base B (smoky_quartz, frost_quartz, citrine, storm_quartz, ender_quartz, verdant_quartz, ember_quartz,
black_onyx, prismatic_quartz): B_block, B_bricks, B_tiles, small_B_tiles, B_pillar, B_lamp, B_stairs, B_slab, B_wall,
B_brick_stairs / _slab / _wall, B_tile_stairs / _slab. Rose (Create owns the block, tiles, small tiles and lamp):
rose_quartz_bricks, rose_quartz_pillar, rose_quartz_stairs / _slab / _wall, rose_quartz_brick_stairs / _slab / _wall.
Ids and the spec are in guide/systems/quartz.md ("Q2 Decor").

Textures (textures/block/quartz_decor/, owned by this script):
  block side / top   <- Create's palettes/rose_quartz_side / _top
  bricks             <- vanilla quartz_bricks           pillar / pillar_top <- vanilla quartz_pillar / _top
  tiles / small tiles<- Create's palettes/rose_quartz_tiles / small_rose_quartz_tiles
  lamp / lamp_on     <- Create's rose_quartz_lamp / rose_quartz_lamp_powered (the lit one lifted brighter)
Each is recoloured onto the type's colour ramp (the one of gen_quartz_assets.py: luminance onto dark -> colour ->
near-white; Onyx dark with a purple sheen; Prismatic hue-cycled along the diagonal). Rose's bricks and pillar recolour
the vanilla textures onto the palette of Create's rose quartz block (its own distinct colours, sorted by luminance).

Writes under src/main/resources: assets/createevenmorerecipes/{textures/block/quartz_decor, models/block,
models/item, blockstates}, data/createevenmorerecipes/loot_table/blocks and recipe/{crafting,stonecutting}/quartz_decor.
The textures and the two recipe dirs are wiped first, so stale files go; models, blockstates and loot tables are
rewritten in place (their names are fixed by the ids). A rerun leaves `git status` clean.
"""

import json
import shutil
import sys
import zipfile
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_quartz_assets as qa  # noqa: E402  (ramps, recolour, TYPES, jar paths; importing writes nothing)

ROOT = qa.ROOT
ASSETS = qa.ASSETS
DATA = qa.DATA
MOD = qa.MOD
TEX_DIR = ASSETS / "textures/block/quartz_decor"
TEX = MOD + ":block/quartz_decor/"
CREATE_SIDE = "create:block/palettes/rose_quartz_side"
CREATE_TOP = "create:block/palettes/rose_quartz_top"
CREATE_BLOCK_MODEL = "create:block/rose_quartz_block"

# Ids of the nine new types in guide order (key in gen_quartz_assets.TYPES -> base name).
BASES = {t.key: t.p for t in qa.TYPES if t.key != "rose"}
POLISHED = {t.key: t.polished for t in qa.TYPES}
INFUSED = {t.key: t.infused for t in qa.TYPES}


def full(item_id):
    return item_id if ":" in item_id else MOD + ":" + item_id


# --------------------------------------------------------------------------------------------------------------------
# Source images and ramps
# --------------------------------------------------------------------------------------------------------------------

_cache = {}


def source(name):
    """A texture of the client jar ("mc:block/quartz_bricks") or of the Create jar ("create:block/rose_quartz_lamp")."""
    if name in _cache:
        return _cache[name]
    ns, path = name.split(":", 1)
    if ns == "mc":
        jar, member = CLIENT_JAR, "assets/minecraft/textures/%s.png" % path
    else:
        jar, member = qa.CREATE_JARS[-1], "assets/create/textures/%s.png" % path
    with zipfile.ZipFile(jar) as z, z.open(member) as f:
        img = Image.open(f)
        img.load()
    _cache[name] = img.convert("RGBA")
    return _cache[name]


CLIENT_JAR = qa.CLIENT_JAR


def rose_palette_ramp():
    """The distinct colours of Create's rose quartz block side texture as a ramp, spread by rank over 0..1."""
    img = source("create:block/palettes/rose_quartz_side")
    cols = sorted({p[:3] for p in img.getdata() if p[3] > 0}, key=qa.luminance)
    n = len(cols)
    ramp = [(i / (n - 1), c) for i, c in enumerate(cols)]
    return lambda x, y: ramp


def ramp_fn(key, lift=0.0):
    if key == "rose":
        return rose_palette_ramp()
    t = next(t for t in qa.TYPES if t.key == key)
    return qa.ramp_for(t, lift=lift)


def tex(name, img):
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    img.save(TEX_DIR / (name + ".png"))


def write_textures():
    shutil.rmtree(TEX_DIR, ignore_errors=True)
    for key, base in list(BASES.items()) + [("rose", "rose_quartz")]:
        fn = ramp_fn(key)
        tex(base + "_bricks", qa.recolour(source("mc:block/quartz_bricks"), fn))
        tex(base + "_pillar", qa.recolour(source("mc:block/quartz_pillar"), fn))
        tex(base + "_pillar_top", qa.recolour(source("mc:block/quartz_pillar_top"), fn))
        if key == "rose":
            continue
        tex(base + "_side", qa.recolour(source("create:block/palettes/rose_quartz_side"), fn))
        tex(base + "_top", qa.recolour(source("create:block/palettes/rose_quartz_top"), fn))
        tex(base + "_tiles", qa.recolour(source("create:block/palettes/rose_quartz_tiles"), fn))
        tex("small_" + base + "_tiles", qa.recolour(source("create:block/palettes/small_rose_quartz_tiles"), fn))
        tex(base + "_lamp", qa.recolour(source("create:block/rose_quartz_lamp"), fn))
        tex(base + "_lamp_on", qa.recolour(source("create:block/rose_quartz_lamp_powered"), ramp_fn(key, 0.35)))


# --------------------------------------------------------------------------------------------------------------------
# JSON helpers
# --------------------------------------------------------------------------------------------------------------------

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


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


# --------------------------------------------------------------------------------------------------------------------
# Models and blockstates
# --------------------------------------------------------------------------------------------------------------------

def cube_all(bid, texture):
    model("block/" + bid, {"parent": "minecraft:block/cube_all", "textures": {"all": texture}})
    blockstate(bid, {"variants": {"": {"model": mdl(bid)}}})
    item_model(bid, mdl(bid))
    loot(bid)


def cube_column(bid, side, top):
    model("block/" + bid, {"parent": "minecraft:block/cube_column", "textures": {"end": top, "side": side}})
    blockstate(bid, {"variants": {"": {"model": mdl(bid)}}})
    item_model(bid, mdl(bid))
    loot(bid)


def pillar(bid, side, top):
    t = {"end": top, "side": side}
    model("block/" + bid, {"parent": "minecraft:block/cube_column", "textures": t})
    model("block/" + bid + "_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": t})
    blockstate(bid, {"variants": {"axis=y": {"model": mdl(bid)},
                                  "axis=z": {"model": mdl(bid + "_horizontal"), "x": 90},
                                  "axis=x": {"model": mdl(bid + "_horizontal"), "x": 90, "y": 90}}})
    item_model(bid, mdl(bid))
    loot(bid)


def lamp(bid, off, on):
    model("block/" + bid, {"parent": "minecraft:block/cube_all", "textures": {"all": off}})
    model("block/" + bid + "_on", {"parent": "minecraft:block/cube_all", "textures": {"all": on}})
    blockstate(bid, {"variants": {"lit=false": {"model": mdl(bid)}, "lit=true": {"model": mdl(bid + "_on")}}})
    item_model(bid, mdl(bid))
    loot(bid)


def stairs(bid, side, top):
    t = {"bottom": top, "top": top, "side": side}
    model("block/" + bid, {"parent": "minecraft:block/stairs", "textures": t})
    model("block/" + bid + "_inner", {"parent": "minecraft:block/inner_stairs", "textures": t})
    model("block/" + bid + "_outer", {"parent": "minecraft:block/outer_stairs", "textures": t})
    stairs_blockstate(bid)
    item_model(bid, mdl(bid))
    loot(bid)


def slab(bid, side, top, double_model):
    t = {"bottom": top, "top": top, "side": side}
    model("block/" + bid, {"parent": "minecraft:block/slab", "textures": t})
    model("block/" + bid + "_top", {"parent": "minecraft:block/slab_top", "textures": t})
    blockstate(bid, {"variants": {"type=bottom": {"model": mdl(bid)}, "type=double": {"model": double_model},
                                  "type=top": {"model": mdl(bid + "_top")}}})
    item_model(bid, mdl(bid))
    loot(bid, double_slab=True)


def wall(bid, texture):
    t = {"wall": texture}
    for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"),
                           ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")):
        model("block/" + bid + suffix, {"parent": "minecraft:block/" + parent, "textures": t})
    wall_blockstate(bid)
    item_model(bid, mdl(bid + "_inventory"))
    loot(bid)


def write_blocks():
    for key, b in BASES.items():
        side, top = TEX + b + "_side", TEX + b + "_top"
        bricks, tiles = TEX + b + "_bricks", TEX + b + "_tiles"
        cube_column(b + "_block", side, top)
        cube_all(b + "_bricks", bricks)
        cube_all(b + "_tiles", tiles)
        cube_all("small_" + b + "_tiles", TEX + "small_" + b + "_tiles")
        pillar(b + "_pillar", TEX + b + "_pillar", TEX + b + "_pillar_top")
        lamp(b + "_lamp", TEX + b + "_lamp", TEX + b + "_lamp_on")
        stairs(b + "_stairs", side, top)
        slab(b + "_slab", side, top, mdl(b + "_block"))
        wall(b + "_wall", side)
        stairs(b + "_brick_stairs", bricks, bricks)
        slab(b + "_brick_slab", bricks, bricks, mdl(b + "_bricks"))
        wall(b + "_brick_wall", bricks)
        stairs(b + "_tile_stairs", tiles, tiles)
        slab(b + "_tile_slab", tiles, tiles, mdl(b + "_tiles"))
    b = "rose_quartz"
    bricks = TEX + b + "_bricks"
    cube_all(b + "_bricks", bricks)
    pillar(b + "_pillar", TEX + b + "_pillar", TEX + b + "_pillar_top")
    stairs(b + "_stairs", CREATE_SIDE, CREATE_TOP)
    slab(b + "_slab", CREATE_SIDE, CREATE_TOP, CREATE_BLOCK_MODEL)
    wall(b + "_wall", CREATE_SIDE)
    stairs(b + "_brick_stairs", bricks, bricks)
    slab(b + "_brick_slab", bricks, bricks, mdl(b + "_bricks"))
    wall(b + "_brick_wall", bricks)


# --------------------------------------------------------------------------------------------------------------------
# Recipes
# --------------------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": full(i)}


def short(i):
    return i.split(":")[-1]


def shaped(rid, pattern, key, result, count):
    write_json(DATA / "recipe/crafting/quartz_decor" / (rid + ".json"), {
        "type": "minecraft:crafting_shaped", "category": "building", "pattern": pattern,
        "key": {k: item(v) for k, v in key.items()}, "result": {"count": count, "id": "%s:%s" % (MOD, result)}})


def shapeless(rid, ingredients, result_id, count):
    write_json(DATA / "recipe/crafting/quartz_decor" / (rid + ".json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item(i) for i in ingredients],
        "result": {"count": count, "id": full(result_id)}})


def cut(result, source_id, count=1):
    write_json(DATA / "recipe/stonecutting/quartz_decor" / ("%s_from_%s_stonecutting.json" % (result, short(source_id))), {
        "type": "minecraft:stonecutting", "ingredient": item(source_id),
        "result": {"id": "%s:%s" % (MOD, result), "count": count}})


def shapes(base_item, stairs_id, slab_id, wall_id):
    shaped(stairs_id, ["#  ", "## ", "###"], {"#": base_item}, stairs_id, 4)
    shaped(slab_id, ["###"], {"#": base_item}, slab_id, 6)
    if wall_id:
        shaped(wall_id, ["###", "###"], {"#": base_item}, wall_id, 6)


def write_recipes():
    for d in ("crafting", "stonecutting"):
        shutil.rmtree(DATA / "recipe" / d / "quartz_decor", ignore_errors=True)
    for key, b in BASES.items():
        infused, polished = INFUSED[key], POLISHED[key]
        block, bricks, tiles, small = b + "_block", b + "_bricks", b + "_tiles", "small_" + b + "_tiles"
        pillar_id, lamp_id = b + "_pillar", b + "_lamp"
        # Block, bricks, tiles, pillar, lamp.
        shaped(block, ["##", "##"], {"#": infused}, block, 1)
        shapeless(short(infused) + "_from_" + block, [block], infused, 4)
        shaped(bricks, ["##", "##"], {"#": block}, bricks, 4)
        shaped(tiles, ["##", "##"], {"#": polished}, tiles, 4)
        shaped(pillar_id, ["#", "#"], {"#": block}, pillar_id, 2)
        shaped(lamp_id, [" P ", "PGP", " P "], {"P": polished, "G": "minecraft:glowstone_dust"}, lamp_id, 1)
        # Stairs, slabs, walls.
        shapes(block, b + "_stairs", b + "_slab", b + "_wall")
        shapes(bricks, b + "_brick_stairs", b + "_brick_slab", b + "_brick_wall")
        shapes(tiles, b + "_tile_stairs", b + "_tile_slab", None)
        # Stonecutting: block -> everything, bricks -> brick set, tiles -> small tiles and tile set.
        for r, n in ((b + "_stairs", 1), (b + "_slab", 2), (b + "_wall", 1), (bricks, 1), (pillar_id, 1),
                     (b + "_brick_stairs", 1), (b + "_brick_slab", 2), (b + "_brick_wall", 1)):
            cut(r, block, n)
        for r, n in ((b + "_brick_stairs", 1), (b + "_brick_slab", 2), (b + "_brick_wall", 1)):
            cut(r, bricks, n)
        cut(small, tiles)
        for r, n in ((b + "_tile_stairs", 1), (b + "_tile_slab", 2)):
            cut(r, tiles, n)
        for r, n in ((tiles, 1), (small, 1), (b + "_tile_stairs", 1), (b + "_tile_slab", 2)):
            cut(r, polished, n)
    # Rose: Create owns the block, tiles, small tiles and lamp, so only the bricks / pillar / stairs set is ours.
    b, block = "rose_quartz", "create:rose_quartz_block"
    bricks, pillar_id = b + "_bricks", b + "_pillar"
    shaped(bricks, ["##", "##"], {"#": block}, bricks, 4)
    shaped(pillar_id, ["#", "#"], {"#": block}, pillar_id, 2)
    shapes(block, b + "_stairs", b + "_slab", b + "_wall")
    shapes(bricks, b + "_brick_stairs", b + "_brick_slab", b + "_brick_wall")
    for r, n in ((b + "_stairs", 1), (b + "_slab", 2), (b + "_wall", 1), (bricks, 1), (pillar_id, 1),
                 (b + "_brick_stairs", 1), (b + "_brick_slab", 2), (b + "_brick_wall", 1)):
        cut(r, block, n)
    for r, n in ((b + "_brick_stairs", 1), (b + "_brick_slab", 2), (b + "_brick_wall", 1)):
        cut(r, bricks, n)


if __name__ == "__main__":
    if len(sys.argv) > 1:
        CLIENT_JAR = Path(sys.argv[1])
    write_textures()
    write_blocks()
    write_recipes()
