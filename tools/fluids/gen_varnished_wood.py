#!/usr/bin/env python3
"""Fluid Expansion F11a: Varnished wood (planks, stairs, slab) for the 11 wood sets that have planks in 1.21.1.

Usage (from the repo root, needs Pillow):

    python3 tools/fluids/gen_varnished_wood.py [path/to/minecraft_client.jar]

1.21.1 has no pale oak, so the sets are oak, spruce, birch, jungle, acacia, dark_oak, mangrove, cherry, crimson, warped
and bamboo: 33 blocks (the spec's "36" counted a 12th set). Keep WOODS in step with `FluidDecorA.WOODS` in Java.

Owns (a rerun leaves git status clean):
  textures/block/fluids_decor/varnished_<wood>_planks.png (the vanilla planks, darkened, warmed and glossed)
  models/block/fluids_decor/varnished_<wood>_planks{,_slab,_slab_top,_stairs,_stairs_inner,_stairs_outer}.json
  models/item/, blockstates/, loot_table/blocks/ of the 33 blocks
  recipe/dipping/varnish/ (Dip Tank, Varnish: planks 50 mB, stairs 40, slab 25),
  recipe/filling/varnish/ (Spout, same amounts), recipe/stonecutting/varnish/, recipe/crafting/fluids_decor/varnished_*
  tags (block and item planks / wooden_stairs / wooden_slabs, stairs, slabs, mineable/axe) and their lang names.
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from fluids_decor_common import *  # noqa: E402,F401,F403

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

WOODS = ["oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "crimson", "warped", "bamboo"]
AMOUNT = {"planks": 50, "stairs": 40, "slab": 25}
AMBER = (0x8A, 0x4E, 0x12)


def name(wood):
    return " ".join(w.capitalize() for w in wood.split("_"))


def varnish(img):
    """Darker, a touch warmer, and a diagonal gloss streak that tiles."""
    out = Image.new("RGBA", img.size)
    src, dst = img.load(), out.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = src[x, y]
            c = [v * 0.78 * 0.85 + t * 0.15 for v, t in zip((r, g, b), AMBER)]
            d = (x + y) % 16
            if d in (11, 12):
                c = [v + (28 if d == 11 else 14) for v in c]
            dst[x, y] = (min(255, int(c[0])), min(255, int(c[1])), min(255, int(c[2])), 255)
    return out


def ids(wood):
    base = "varnished_%s_planks" % wood
    return base, base[:-len("planks")] + "stairs", base[:-len("planks")] + "slab"


def tex(base):
    return "%s:block/fluids_decor/%s" % (MOD, base)


def mdl(name_):
    return "%s:block/fluids_decor/%s" % (MOD, name_)


def models(jar):
    for wood in WOODS:
        base, st, sl = ids(wood)
        t = tex(base)
        save_tex(varnish(vanilla_image(jar, "textures/block/%s_planks.png" % wood)), "block/fluids_decor/%s.png" % base)
        asset("models/block/fluids_decor/%s.json" % base, {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
        asset("blockstates/%s.json" % base, {"variants": {"": {"model": mdl(base)}}})
        block_item(base, mdl(base))
        loot(base)
        sides = {"bottom": t, "top": t, "side": t}
        asset("models/block/fluids_decor/%s.json" % sl, {"parent": "minecraft:block/slab", "textures": sides})
        asset("models/block/fluids_decor/%s_top.json" % sl, {"parent": "minecraft:block/slab_top", "textures": sides})
        asset("blockstates/%s.json" % sl, {"variants": {
            "type=bottom": {"model": mdl(sl)}, "type=double": {"model": mdl(base)}, "type=top": {"model": mdl(sl + "_top")}}})
        block_item(sl, mdl(sl))
        loot(sl, "slab")
        for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
            asset("models/block/fluids_decor/%s%s.json" % (st, suffix), {"parent": "minecraft:block/" + parent, "textures": sides})
        asset("blockstates/%s.json" % st, vanilla_state(jar, "stone_stairs", [
            ("minecraft:block/stone_stairs", mdl(st))]))
        block_item(st, mdl(st))
        loot(st)


def recipes():
    d, f, s, c = RECIPES / "dipping/varnish", RECIPES / "filling/varnish", RECIPES / "stonecutting/varnish", \
        RECIPES / "crafting/fluids_decor"
    for folder in (d, f, s):
        for old in folder.glob("*.json") if folder.exists() else []:
            old.unlink()
    for old in c.glob("varnished_*.json") if c.exists() else []:
        old.unlink()
    varnish_fluid = lambda n: {"type": "neoforge:single", "fluid": "%s:varnish" % MOD, "amount": n}
    for wood in WOODS:
        base, st, sl = ids(wood)
        vanilla = {base: "minecraft:%s_planks" % wood, st: "minecraft:%s_stairs" % wood, sl: "minecraft:%s_slab" % wood}
        for res, src in vanilla.items():
            kind = "planks" if res == base else "stairs" if res == st else "slab"
            n = AMOUNT[kind]
            write_json(d / (res + ".json"), {
                "type": "%s:dipping" % MOD, "ingredients": [{"item": src}, varnish_fluid(n)],
                "results": [{"id": "%s:%s" % (MOD, res)}], "processing_time": 40})
            write_json(f / (res + ".json"), {
                "type": "create:filling", "ingredients": [{"item": src}, varnish_fluid(n)],
                "results": [{"id": "%s:%s" % (MOD, res)}]})
        for res, count in ((st, 1), (sl, 2)):
            write_json(s / (res + "_from_" + base + ".json"), cut("%s:%s" % (MOD, base), "%s:%s" % (MOD, res), count))
        k = {"B": "%s:%s" % (MOD, base)}
        write_json(c / (st + ".json"), shaped(["B  ", "BB ", "BBB"], k, "%s:%s" % (MOD, st), 4))
        write_json(c / (sl + ".json"), shaped(["BBB"], k, "%s:%s" % (MOD, sl), 6))


def tags():
    b = ["%s:%s" % (MOD, ids(w)[0]) for w in WOODS]
    st = ["%s:%s" % (MOD, ids(w)[1]) for w in WOODS]
    sl = ["%s:%s" % (MOD, ids(w)[2]) for w in WOODS]
    for kind in ("block", "item"):
        t = MC_TAGS / kind
        tag_append(t / "planks.json", b)
        tag_append(t / "wooden_stairs.json", st)
        tag_append(t / "wooden_slabs.json", sl)
    tag_append(MC_TAGS / "block/stairs.json", st)
    tag_append(MC_TAGS / "block/slabs.json", sl)
    tag_append(MC_TAGS / "item/stairs.json", st)
    tag_append(MC_TAGS / "item/slabs.json", sl)
    tag_append(MC_TAGS / "block/mineable/axe.json", b + st + sl)


def lang():
    entries = {}
    for w in WOODS:
        base, st, sl = ids(w)
        entries["block.%s.%s" % (MOD, base)] = "Varnished %s Planks" % name(w)
        entries["block.%s.%s" % (MOD, st)] = "Varnished %s Stairs" % name(w)
        entries["block.%s.%s" % (MOD, sl)] = "Varnished %s Slab" % name(w)
    lang_block(entries)


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    models(jar)
    recipes()
    tags()
    lang()


if __name__ == "__main__":
    main()
