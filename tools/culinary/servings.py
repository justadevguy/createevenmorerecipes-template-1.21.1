"""Placeable foods of foods_table.py (the "servings" option; gen_foods.py calls this): models, blockstate, textures, item model, loot,
names and JEI page of the whole cake, giant bar or feast. Java: culinary/Servings."""

import sys

from PIL import Image

import genlib as g

SHAPES = {"cake": ((1, 1), (15, 15), 8), "bar": ((1, 2), (15, 14), 3)}  # (x0, z0), (x1, z1), height
HOW = {"cake": ("7 slices", "Right-click to eat a slice, or cut one off with a Cake Knife."),
       "bar": ("7 squares", "Right-click to eat a square, or cut one off with a Cake Knife."),
       "feast": ("6 servings", "Right-click to eat a serving, or take one with a Dinner Plate.")}


def check(name, food, opts, old, old_files):
    """Stops on a bad line; returns the block's id."""
    block = opts.get("block")
    if opts["servings"] not in HOW or not block or block == name:
        sys.exit('%s: servings are "cake", "bar" or "feast", and "block" is the id of the whole (not the serving\'s)' % name)
    if not food:
        sys.exit("%s: a serving needs a food value" % name)
    state = g.ASSETS / ("blockstates/%s.json" % block)
    if state.exists() and str(state.relative_to(g.ROOT)) not in old_files:
        sys.exit("%s: %s is already a block of the mod" % (name, block))
    return block


def textures(block, colours):
    base, accent, topping = colours
    top = g.noise(topping, len(block))
    for i, (x, y) in enumerate(((3, 3), (11, 4), (7, 8), (4, 12), (12, 11))):
        g.rect(top, x, y, x + 2, y + 2, g.shade(accent, 1.0 + 0.05 * i))
    side = g.noise(base, len(block) + 1)
    g.rect(side, 0, 8, 16, 10, topping)  # the icing runs over the edge: rows 8.. are the top of an 8 pixel high side
    inside = g.noise(base, len(block) + 2)
    g.rect(inside, 0, 8, 16, 9, topping)
    g.rect(inside, 0, 12, 16, 13, accent)
    out = {}
    for part, image in (("top", top), ("side", side), ("inside", inside)):
        out[part] = "block/culinary/%s_%s" % (block, part)
        g.save_texture(out[part], image)
    return out


def box(low, high, faces):
    return {"from": list(low), "to": list(high), "faces": {f: {"texture": t} for f, t in faces.items()}}


def models(block, shape, tex):
    """(blockstate variants, files)."""
    variants, files = {}, []
    refs = {k: g.ref(v) for k, v in tex.items()}
    refs["particle"] = refs["side"]
    sides = ("north", "south", "east", "west")
    for n in range(7 if shape != "feast" else 6):
        if shape == "feast":
            key, name = "servings=%d" % (n + 1), "servings%d" % (n + 1)
            dish = box((1, 0, 1), (15, 4, 15), {**{f: "#dish" for f in sides}, "up": "#dish", "down": "#dish"})
            food = box((2, 4, 2), (14, 5 + n, 14), {**{f: "#side" for f in sides}, "up": "#top"})
            elements, extra = [dish, food], {"dish": "minecraft:block/quartz_block_side"}
        else:
            (x0, z0), (x1, z1), height = SHAPES[shape]
            key, name = "bites=%d" % n, "bites%d" % n
            faces = {**{f: "#side" for f in sides}, "up": "#top", "down": "#side"}
            if n:
                faces["west"] = "#inside"
            elements, extra = [box((x0 + 2 * n, 0, z0), (x1, height, z1), faces)], {}
        path = "block/%s/%s" % (block, name)
        g.write_model(path, {"parent": "minecraft:block/block", "textures": {**refs, **extra}, "elements": elements})
        files.append(g.ASSETS / ("models/%s.json" % path))
        variants[key] = {"model": g.ref(path)}
    return variants, files


def loot(block, shape):
    """The block drops only while nothing is eaten from it."""
    state = {"servings": "6"} if shape == "feast" else {"bites": "0"}
    g.write_json(g.DATA / ("loot_table/blocks/%s.json" % block), {"type": "minecraft:block", "pools": [{
        "rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": g.ref(block)}],
        "conditions": [{"condition": "minecraft:block_state_property", "block": g.ref(block), "properties": state},
                       {"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (g.MOD, block)})


def write(name, opts, colours):
    """Returns (files, lang keys) of one placeable food."""
    block, shape = opts["block"], opts["servings"]
    tex = textures(block, colours)
    variants, files = models(block, shape, tex)
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": variants})
    g.block_item(block, g.ref("block/%s/%s" % (block, "servings6" if shape == "feast" else "bites0")))
    loot(block, shape)
    files += [g.ASSETS / ("textures/%s.png" % t) for t in tex.values()]
    files += [g.ASSETS / ("blockstates/%s.json" % block), g.ASSETS / ("models/item/%s.json" % block),
              g.DATA / ("loot_table/blocks/%s.json" % block)]
    shown = opts.get("block_name", " ".join(w.capitalize() for w in block.split("_")))
    count, how = HOW[shape]
    keys = {"block.%s.%s" % (g.MOD, block): shown,
            "block.%s.%s.tooltip.summary" % (g.MOD, block): "Place it: _%s_." % count,
            "%s.info.item.%s" % (g.MOD, block): "%s: place it on a solid block for %s. %s" % (shown, count, how)}
    return files, keys
