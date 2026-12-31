#!/usr/bin/env python3
"""Small Items (components), chat 5: decor blocks (Pillow + stdlib).

Run from the repo root:  python3 tools/components/gen_decor.py   (a rerun changes nothing)
Blocks (ids in `components/decor/ComponentDecor.java`, `comp_table.DECOR_IDS`): circuit_panel, circuit_panel_stairs, circuit_panel_slab,
circuit_panel_tiles, fibre_lamp (light level 15).
Writes (all generated, never hand-edit): textures/block/components/decor_*.png, models, blockstates, item models, loot tables (slab
drops 2 when double), recipes `recipe/crafting/components_decor/` and `recipe/stonecutting/components_decor/`, tag entries
(`mineable/pickaxe`, block / item `stairs` and `slabs`), the advancement `components/circuit_panel`, lang keys (tools/lang_add.py).
The recipes consume Bare PCBs and Fibre Optic Strands (machine-made parts that return nothing).
"""
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "smallparts"))
sys.path.insert(0, str(HERE.parent / "fluids"))
import comp_table as T  # noqa: E402
import gen_components as G  # noqa: E402
import gen_components_assets as C  # noqa: E402
import gen_smallparts_extras as X  # noqa: E402
import decor_common as D  # noqa: E402

ROOT = HERE.parent.parent
MOD = T.MOD
ASSETS, DATA = C.ASSETS, C.DATA
TEX = MOD + ":block/components/"
RES = ROOT / "src/main/resources"

NAMES = {"circuit_panel": "Circuit Panel", "circuit_panel_stairs": "Circuit Panel Stairs", "circuit_panel_slab": "Circuit Panel Slab",
         "circuit_panel_tiles": "Circuit Panel Tiles", "fibre_lamp": "Fibre Lamp"}
BLURB = {"circuit_panel": "A wall of green circuit board with copper traces and gold pads.",
         "circuit_panel_stairs": "Stairs of Circuit Panel.", "circuit_panel_slab": "A slab of Circuit Panel.",
         "circuit_panel_tiles": "Circuit Panel in a grid of neat tiles.",
         "fibre_lamp": "A bright lamp of fibre optic strands: light level 15."}


def panel_texture():
    im = X.new()
    for y in range(16):
        for x in range(16):
            X.put(im, x, y, C.GREEN[1] if (x * 3 + y * 5) % 7 else C.GREEN[2])
    traces = (((1, 3), (9, 3)), ((9, 3), (9, 8)), ((9, 8), (14, 8)), ((2, 11), (7, 11)), ((7, 11), (7, 14)), ((12, 2), (12, 5)))
    for (x1, y1), (x2, y2) in traces:
        C.rect(im, x1, y1, x2, y2, C.COPPER[3])
    for x, y in ((1, 3), (14, 8), (2, 11), (7, 14), (12, 2)):
        C.rect(im, x - 1, y - 1, x + 1, y + 1, C.GOLD[3])
        X.put(im, x, y, C.GOLD[1])
    C.rect(im, 0, 0, 15, 0, C.GREEN[3])
    C.rect(im, 0, 15, 15, 15, C.GREEN[0])
    return im


def tiles_texture():
    im = X.new()
    for ty in range(2):
        for tx in range(2):
            x0, y0 = tx * 8, ty * 8
            C.rect(im, x0, y0, x0 + 7, y0 + 7, C.GREEN[0])
            C.rect(im, x0 + 1, y0 + 1, x0 + 6, y0 + 6, C.GREEN[2])
            C.rect(im, x0 + 1, y0 + 1, x0 + 6, y0 + 1, C.GREEN[3])
            C.rect(im, x0 + 3, y0 + 3, x0 + 4, y0 + 4, C.GOLD[3])
    return im


def lamp_texture():
    im = X.new()
    for y in range(16):
        for x in range(16):
            X.put(im, x, y, C.CYAN[3] if (x + y) % 3 else C.CYAN[4])
    for k in range(16):
        X.put(im, k, k, C.WHITE[4])
        X.put(im, 15 - k, k, C.WHITE[4])
    C.rect(im, 0, 0, 15, 0, C.CYAN[2])
    C.rect(im, 0, 15, 15, 15, C.CYAN[2])
    C.rect(im, 0, 0, 0, 15, C.CYAN[2])
    C.rect(im, 15, 0, 15, 15, C.CYAN[2])
    return im


def mdl(name):
    return "%s:block/components/%s" % (MOD, name)


def blocks():
    tex = ASSETS / "textures/block/components"
    for name, img in (("decor_circuit_panel", panel_texture()), ("decor_circuit_panel_tiles", tiles_texture()),
                      ("decor_fibre_lamp", lamp_texture())):
        X.write_bytes(tex / (name + ".png"), X.png(img))
    models = ASSETS / "models/block/components"
    cubes = {"circuit_panel": "decor_circuit_panel", "circuit_panel_tiles": "decor_circuit_panel_tiles", "fibre_lamp": "decor_fibre_lamp"}
    for bid, t in cubes.items():
        D.write_json(models / (bid + ".json"), {"parent": "minecraft:block/cube_all", "textures": {"all": TEX + t}})
        D.write_json(ASSETS / "blockstates" / (bid + ".json"), {"variants": {"": {"model": mdl(bid)}}})
        D.item_model(bid, mdl(bid))
        D.loot(bid)
    t = {"bottom": TEX + "decor_circuit_panel", "top": TEX + "decor_circuit_panel", "side": TEX + "decor_circuit_panel"}
    for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        D.write_json(models / ("circuit_panel_stairs" + suffix + ".json"), {"parent": "minecraft:block/" + parent, "textures": t})
    variants = {}
    for facing, y in {"east": 0, "south": 90, "west": 180, "north": 270}.items():
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                if half == "bottom":
                    yy = (y - 90) % 360 if shape.endswith("left") else y
                else:
                    yy = (y + 90) % 360 if shape.endswith("right") else y
                entry = {"model": mdl("circuit_panel_stairs" + ("" if shape == "straight" else "_" + shape.split("_")[0]))}
                if half == "top":
                    entry["x"] = 180
                if yy:
                    entry["y"] = yy
                if half == "top" or yy:
                    entry["uvlock"] = True
                variants["facing=%s,half=%s,shape=%s" % (facing, half, shape)] = entry
    D.write_json(ASSETS / "blockstates/circuit_panel_stairs.json", {"variants": variants})
    D.item_model("circuit_panel_stairs", mdl("circuit_panel_stairs"))
    D.loot("circuit_panel_stairs")
    D.write_json(models / "circuit_panel_slab.json", {"parent": "minecraft:block/slab", "textures": t})
    D.write_json(models / "circuit_panel_slab_top.json", {"parent": "minecraft:block/slab_top", "textures": t})
    D.write_json(ASSETS / "blockstates/circuit_panel_slab.json", {"variants": {
        "type=bottom": {"model": mdl("circuit_panel_slab")}, "type=double": {"model": mdl("circuit_panel")},
        "type=top": {"model": mdl("circuit_panel_slab_top")}}})
    D.item_model("circuit_panel_slab", mdl("circuit_panel_slab"))
    D.loot("circuit_panel_slab", "slab")


def recipes():
    crafting = DATA / "recipe/crafting/components_decor"
    cutting = DATA / "recipe/stonecutting/components_decor"
    D.shaped(crafting / "circuit_panel.json", ["PP", "PP"], {"P": "bare_pcb"}, "circuit_panel", 4)
    D.shaped(crafting / "circuit_panel_tiles.json", ["PP", "PP"], {"P": "circuit_panel"}, "circuit_panel_tiles", 4)
    D.shaped(crafting / "circuit_panel_stairs.json", ["#  ", "## ", "###"], {"#": "circuit_panel"}, "circuit_panel_stairs", 4)
    D.shaped(crafting / "circuit_panel_slab.json", ["###"], {"#": "circuit_panel"}, "circuit_panel_slab", 6)
    D.shaped(crafting / "fibre_lamp.json", ["FGF", "GLG", "FGF"],
             {"F": "fibre_optic_strand", "G": "minecraft:glass", "L": "minecraft:glowstone"}, "fibre_lamp", 2)
    D.cutting(cutting / "circuit_panel_stairs_from_circuit_panel.json", "circuit_panel", "circuit_panel_stairs", 1)
    D.cutting(cutting / "circuit_panel_slab_from_circuit_panel.json", "circuit_panel", "circuit_panel_slab", 2)
    D.cutting(cutting / "circuit_panel_tiles_from_circuit_panel.json", "circuit_panel", "circuit_panel_tiles", 1)
    D.cutting(cutting / "circuit_panel_from_circuit_panel_tiles.json", "circuit_panel_tiles", "circuit_panel", 1)


def tags():
    D.tag_append(RES / "data/minecraft/tags/block/stairs.json", [MOD + ":circuit_panel_stairs"])
    D.tag_append(RES / "data/minecraft/tags/block/slabs.json", [MOD + ":circuit_panel_slab"])
    D.tag_append(RES / "data/minecraft/tags/item/stairs.json", [MOD + ":circuit_panel_stairs"]) if (RES / "data/minecraft/tags/item/stairs.json").exists() else None
    D.tag_append(RES / "data/minecraft/tags/item/slabs.json", [MOD + ":circuit_panel_slab"]) if (RES / "data/minecraft/tags/item/slabs.json").exists() else None


def advancement():
    crit = {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "%s:%s" % (MOD, i)}]}} for i in T.DECOR_IDS}
    return G.advancement("circuit_panel", "circuit_panel", (crit, [list(crit)]), "circuit_board")


def lang():
    kv = []
    for bid, name in NAMES.items():
        kv += [("block.%s.%s" % (MOD, bid), name), ("block.%s.%s.tooltip.summary" % (MOD, bid), BLURB[bid])]
    kv += [("advancements.%s.components.circuit_panel.title" % MOD, "Printed Walls"),
           ("advancements.%s.components.circuit_panel.description" % MOD, "Obtain a Circuit Panel or a Fibre Lamp: decor made of bare PCBs and fibre optics")]
    out = subprocess.run([sys.executable, str(ROOT / "tools/lang_add.py")] + ["%s=%s" % p for p in kv], capture_output=True, text=True)
    print(out.stdout.strip().splitlines()[-1] if out.stdout.strip() else out.stderr.strip())
    return out.returncode


def main():
    blocks()
    recipes()
    tags()
    G.write_json(DATA / "advancement/components/circuit_panel.json", advancement())
    rc = lang()
    print("gen_decor: %d blocks" % len(T.DECOR_IDS))
    return rc


if __name__ == "__main__":
    sys.exit(main())
