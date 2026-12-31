#!/usr/bin/env python3
"""Fluid Expansion IV chat 5, decor: Ceramic Tile Block (+ slab, stairs, wall), Checkered Ceramic Tiles, Float Glass (+ pane) and
Process Pipework: textures, models, blockstates, item models, loot tables, crafting and stonecutting recipes, tag entries and lang.
Never hand-edit what it writes; rerun it (a rerun leaves git status clean). Needs Pillow and the Minecraft client jar (the stairs
blockstate is copied from vanilla, like gen_fe3_decor.py). The Java side is fluids4/decor/Fe4Decor.

Usage (from the repo root): python3 tools/fluids4/gen_fe4_decor.py
"""

import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "fluids"))
from fluids_decor_common import *  # noqa: E402,F401,F403

D = "block/fluids4/decor/"
CERAMIC = [(0xBE, 0xC6, 0xD2), (0xDC, 0xE4, 0xEE), (0xEE, 0xF3, 0xF8), (0xFC, 0xFD, 0xFF)]
BLUE = [(0x1E, 0x3C, 0x78), (0x2E, 0x5A, 0xA8), (0x4C, 0x80, 0xD0), (0x86, 0xB0, 0xEC)]
STEEL = [(0x2A, 0x2E, 0x36), (0x4A, 0x52, 0x60), (0x76, 0x82, 0x94), (0xB4, 0xC0, 0xD0)]
PIPE = [(0x4A, 0x2E, 0x14), (0x8E, 0x56, 0x24), (0xC8, 0x86, 0x3C), (0xF0, 0xBC, 0x74)]


def t(name):
    return "%s:%s%s" % (MOD, D, name)


def mdl(name):
    return "%s:block/fluids4/decor/%s" % (MOD, name)


def ceramic_tile(rng, colours):
    """A glazed tile: 8x8 tiles with a grout line and a soft glaze highlight; `colours` is the 4-step ramp."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = colours[2 if rng.random() > 0.2 else 1]
            if x % 8 == 0 or y % 8 == 0:
                c = colours[0]
            elif x % 8 == 1 or y % 8 == 1:
                c = colours[3]
            px[x, y] = c + (255,)
    return img


def checkered():
    rng = random.Random(42)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            ramp = BLUE if (x // 8 + y // 8) % 2 else CERAMIC
            c = ramp[2 if rng.random() > 0.2 else 1]
            if x % 8 == 0 or y % 8 == 0:
                c = ramp[0]
            elif x % 8 == 1 or y % 8 == 1:
                c = ramp[3]
            px[x, y] = c + (255,)
    return img


def float_glass():
    """Flawless flat glass: a thin bright edge, a faint tint and one diagonal glint."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            glint = (x + y) in (7, 8, 9) and 3 <= x <= 12
            px[x, y] = (214, 240, 252, 235) if edge else (248, 253, 255, 200) if glint else (206, 232, 244, 54)
    return img


def pipework():
    """Dark steel with three copper-coloured pipes, flange rings and bolts."""
    rng = random.Random(43)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = STEEL[1 if rng.random() > 0.25 else 0] + (255,)
    for row in (2, 7, 12):
        for x in range(16):
            for k, shade in enumerate((1, 2, 3, 2)):
                px[x, row + k] = PIPE[shade] + (255,)
            px[x, row - 1] = PIPE[0] + (255,) if row > 0 else px[x, row - 1]
        for ring in (3, 12):
            for k in range(-1, 5):
                if 0 <= row + k < 16:
                    px[ring, row + k] = STEEL[3] + (255,)
                    px[ring + 1, row + k] = STEEL[2] + (255,)
    for x, y in ((0, 0), (15, 0), (0, 15), (15, 15)):
        px[x, y] = STEEL[3] + (255,)
    return img


def cube(name, tex):
    asset("models/block/fluids4/decor/%s.json" % name, {"parent": "minecraft:block/cube_all", "textures": {"all": t(tex)}})
    asset("blockstates/%s.json" % name, {"variants": {"": {"model": mdl(name)}}})
    block_item(name, mdl(name))
    loot(name)


def ceramic_set():
    sides = {"bottom": t("ceramic_tile_block"), "top": t("ceramic_tile_block"), "side": t("ceramic_tile_block")}
    asset("models/block/fluids4/decor/ceramic_tile_slab.json", {"parent": "minecraft:block/slab", "textures": sides})
    asset("models/block/fluids4/decor/ceramic_tile_slab_top.json", {"parent": "minecraft:block/slab_top", "textures": sides})
    asset("blockstates/ceramic_tile_slab.json", {"variants": {"type=bottom": {"model": mdl("ceramic_tile_slab")},
        "type=double": {"model": mdl("ceramic_tile_block")}, "type=top": {"model": mdl("ceramic_tile_slab_top")}}})
    block_item("ceramic_tile_slab", mdl("ceramic_tile_slab"))
    loot("ceramic_tile_slab", "slab")
    for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        asset("models/block/fluids4/decor/ceramic_tile_stairs%s.json" % suffix, {"parent": "minecraft:block/" + parent, "textures": sides})
    asset("blockstates/ceramic_tile_stairs.json", vanilla_state(CLIENT_JAR, "stone_stairs", [
        ("minecraft:block/stone_stairs", mdl("ceramic_tile_stairs")), ("minecraft:block/inner_stone_stairs", mdl("ceramic_tile_stairs_inner")),
        ("minecraft:block/outer_stone_stairs", mdl("ceramic_tile_stairs_outer"))]))
    block_item("ceramic_tile_stairs", mdl("ceramic_tile_stairs"))
    loot("ceramic_tile_stairs")
    wt = {"wall": t("ceramic_tile_block")}
    for n, parent in (("post", "template_wall_post"), ("side", "template_wall_side"), ("side_tall", "template_wall_side_tall")):
        asset("models/block/fluids4/decor/ceramic_tile_wall_%s.json" % n, {"parent": "minecraft:block/" + parent, "textures": wt})
    asset("models/block/fluids4/decor/ceramic_tile_wall_inventory.json", {"parent": "minecraft:block/wall_inventory", "textures": wt})
    parts = [{"when": {"up": "true"}, "apply": {"model": mdl("ceramic_tile_wall_post")}}]
    for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for height, name in (("low", "side"), ("tall", "side_tall")):
            apply = {"model": mdl("ceramic_tile_wall_" + name), "uvlock": True}
            if y:
                apply["y"] = y
            parts.append({"when": {side: height}, "apply": apply})
    asset("blockstates/ceramic_tile_wall.json", {"multipart": parts})
    block_item("ceramic_tile_wall", mdl("ceramic_tile_wall_inventory"))
    loot("ceramic_tile_wall")


def glass_pane():
    tex = t("float_glass")
    asset("models/block/fluids4/decor/float_glass.json", {"parent": "minecraft:block/cube_all", "textures": {"all": tex},
                                                          "render_type": "minecraft:translucent"})
    asset("blockstates/float_glass.json", {"variants": {"": {"model": mdl("float_glass")}}})
    block_item("float_glass", mdl("float_glass"))
    loot("float_glass")
    textures = {"pane": tex, "edge": tex, "particle": tex}
    for n in ("post", "side", "side_alt", "noside", "noside_alt"):
        asset("models/block/fluids4/decor/float_glass_pane_%s.json" % n, {
            "parent": "minecraft:block/template_glass_pane_" + n, "textures": textures, "render_type": "minecraft:translucent"})

    def part(when, model, y=0):
        apply = {"model": mdl("float_glass_pane_" + model)}
        if y:
            apply["y"] = y
        out = {"apply": apply}
        if when:
            out["when"] = when
        return out

    asset("blockstates/float_glass_pane.json", {"multipart": [
        part(None, "post"), part({"north": "true"}, "side"), part({"east": "true"}, "side", 90),
        part({"south": "true"}, "side_alt"), part({"west": "true"}, "side_alt", 90),
        part({"north": "false"}, "noside"), part({"east": "false"}, "noside_alt"),
        part({"south": "false"}, "noside_alt", 90), part({"west": "false"}, "noside", 270)]})
    asset("models/item/float_glass_pane.json", {"parent": "minecraft:item/generated", "textures": {"layer0": tex}})
    loot("float_glass_pane")


def recipes():
    c = RECIPES / "crafting/fluids4/decor"
    i = lambda n: "%s:%s" % (MOD, n)  # noqa: E731
    write_json(c / "ceramic_tile_block.json", shaped(["TT", "TT"], {"T": i("ceramic_tile")}, i("ceramic_tile_block"), 4))
    write_json(c / "ceramic_tile_slab.json", shaped(["BBB"], {"B": i("ceramic_tile_block")}, i("ceramic_tile_slab"), 6))
    write_json(c / "ceramic_tile_stairs.json", shaped(["B  ", "BB ", "BBB"], {"B": i("ceramic_tile_block")}, i("ceramic_tile_stairs"), 4))
    write_json(c / "ceramic_tile_wall.json", shaped(["BBB", "BBB"], {"B": i("ceramic_tile_block")}, i("ceramic_tile_wall"), 6))
    write_json(c / "checkered_ceramic_tiles.json", shaped(["BD", "DB"], {"B": i("ceramic_tile_block"), "D": {"tag": "c:dyes/blue"}},
                                                           i("checkered_ceramic_tiles"), 4))
    write_json(c / "float_glass.json", shaped(["PP", "PP"], {"P": i("float_pane")}, i("float_glass"), 4))
    write_json(c / "float_glass_pane.json", shaped(["GGG", "GGG"], {"G": i("float_glass")}, i("float_glass_pane"), 16))
    write_json(c / "process_pipework.json", shaped(["FSF", "S S", "FSF"], {"F": "create:fluid_pipe", "S": {"tag": MOD + ":gated/plates/steel"}},
                                                   i("process_pipework"), 4))
    s = RECIPES / "stonecutting/fluids4/decor"
    write_json(s / "ceramic_tile_slab_from_block.json", cut(i("ceramic_tile_block"), i("ceramic_tile_slab"), 2))
    write_json(s / "ceramic_tile_stairs_from_block.json", cut(i("ceramic_tile_block"), i("ceramic_tile_stairs"), 1))
    write_json(s / "ceramic_tile_wall_from_block.json", cut(i("ceramic_tile_block"), i("ceramic_tile_wall"), 1))


def tags():
    ids = [f"{MOD}:{n}" for n in ("ceramic_tile_block", "ceramic_tile_slab", "ceramic_tile_stairs", "ceramic_tile_wall",
                                  "checkered_ceramic_tiles", "float_glass", "float_glass_pane", "process_pipework")]
    pick = MC_TAGS / "block/mineable/pickaxe.json"
    tag_append(pick, [ids[0], ids[1], ids[2], ids[3], ids[4], ids[7]])
    obj = json.loads(pick.read_text())
    obj["values"] = sorted(obj["values"])  # other generators sort this file
    write_json(pick, obj)
    tag_append(MC_TAGS / "block/slabs.json", [ids[1]])
    tag_append(MC_TAGS / "item/slabs.json", [ids[1]])
    tag_append(MC_TAGS / "block/stairs.json", [ids[2]])
    tag_append(MC_TAGS / "item/stairs.json", [ids[2]])
    tag_append(MC_TAGS / "block/walls.json", [ids[3]])
    tag_append(MC_TAGS / "item/walls.json", [ids[3]])
    c_tags = RES / "data/c/tags"
    for kind in ("block", "item"):
        tag_append(c_tags / kind / "glass_blocks.json", [ids[5]])
        tag_append(c_tags / kind / "glass_blocks/colorless.json", [ids[5]])
        tag_append(c_tags / kind / "glass_panes.json", [ids[6]])
        tag_append(c_tags / kind / "glass_panes/colorless.json", [ids[6]])


ADV = ("decor", "glassworks", ["ceramic_tile_block", "checkered_ceramic_tiles", "float_glass", "float_glass_pane", "process_pipework"],
       "Plant Finish", "Hold Ceramic Tile Blocks, Float Glass or Process Pipework")


def advancement():
    """One task under the Glassworks advancement (chat 4): any piece of the chat 5 decor."""
    adv_id, parent, items, title, desc = ADV
    crit = {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "%s:%s" % (MOD, i)}]}} for i in items}
    write_json(DATA / ("advancement/fluids4/%s.json" % adv_id), {
        "display": {"icon": {"id": "%s:%s" % (MOD, items[0])},
                    "title": {"translate": "advancements.%s.fluids4.%s.title" % (MOD, adv_id)},
                    "description": {"translate": "advancements.%s.fluids4.%s.description" % (MOD, adv_id)},
                    "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "parent": "%s:fluids4/%s" % (MOD, parent), "criteria": crit, "requirements": [list(crit)]})


def lang():
    K = MOD + "."
    lang_block({
        "advancements.%s.fluids4.decor.title" % MOD: ADV[3],
        "advancements.%s.fluids4.decor.description" % MOD: ADV[4],
        "block.%s.ceramic_tile_block" % MOD: "Ceramic Tile Block",
        "block.%s.ceramic_tile_slab" % MOD: "Ceramic Tile Slab",
        "block.%s.ceramic_tile_stairs" % MOD: "Ceramic Tile Stairs",
        "block.%s.ceramic_tile_wall" % MOD: "Ceramic Tile Wall",
        "block.%s.checkered_ceramic_tiles" % MOD: "Checkered Ceramic Tiles",
        "block.%s.float_glass" % MOD: "Float Glass",
        "block.%s.float_glass_pane" % MOD: "Float Glass Pane",
        "block.%s.process_pipework" % MOD: "Process Pipework",
        K + "info.fluids4.ceramic_decor": "Glazed white tiles for a laboratory or plant floor: four Ceramic Tiles from the Tunnel Kiln make four Ceramic Tile Blocks, then slabs, stairs and walls (also in the Stonecutter); two blocks and two Blue Dye make Checkered Ceramic Tiles.",
        K + "info.fluids4.float_glass": "Flawless clear glass: four Float Panes from the Float Glass Line or Plant make four Float Glass, and six Float Glass make sixteen panes. No krypton needed; Krypton Glass is the tinted one.",
        K + "info.fluids4.process_pipework": "A wall of dark Steel with copper pipe runs and flanges, for the back of a process line. Four Fluid Pipes and four Steel plates make four blocks.",
    })


if __name__ == "__main__":
    rng = random.Random(41)
    save_tex(ceramic_tile(rng, CERAMIC), D + "ceramic_tile_block.png")
    save_tex(checkered(), D + "checkered_ceramic_tiles.png")
    save_tex(float_glass(), D + "float_glass.png")
    save_tex(pipework(), D + "process_pipework.png")
    cube("ceramic_tile_block", "ceramic_tile_block")
    cube("checkered_ceramic_tiles", "checkered_ceramic_tiles")
    cube("process_pipework", "process_pipework")
    ceramic_set()
    glass_pane()
    recipes()
    tags()
    advancement()
    lang()
    print("ok: fluid expansion IV decor (8 blocks)")
