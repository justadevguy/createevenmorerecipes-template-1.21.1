#!/usr/bin/env python3
"""Deep Freeze chat 6 generator: Permafrost set, Cryo Insulation set, Rime Crystal decor and the Frost Vent.

Usage (repo root, needs Pillow):  python3 tools/deepfreeze/gen_decor.py     (a rerun must leave `git status` clean)

Java: `deepfreeze/DeepFreezeDecor` (25 blocks). This script owns, for those ids:
  textures/block/deepfreeze_decor/, textures/item/deepfreeze_decor/cryo_hatch_door.png, models/block/deepfreeze_decor/,
  models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json,
  recipe/crafting/deepfreeze/decor/ and recipe/stonecutting/deepfreeze/decor/,
  entries in mineable/pickaxe, slabs, stairs, walls, doors, advancement/deepfreeze/{permafrost_mason,sealed_vault,crystal_light}.json,
  lang (block names, tooltips, JEI info pages permafrost / cryo_insulation / rime_decor / frost_vent).
Hand-copied numbers (lang, JEI, guide): recipe yields, light levels (lantern 14, cluster 7, lamp 15).
"""
from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "fluids"))
import decor_common as dc  # noqa: E402
from gen_f1_blocks import mix, noise, ramp  # noqa: E402
from PIL import Image  # noqa: E402

MOD = dc.MOD
ASSETS, DATA, ROOT = dc.ASSETS, dc.DATA, dc.ROOT
D = "deepfreeze_decor"
BT = ASSETS / "textures/block" / D
LANG: dict[str, str] = {}

STONE = [(0.0, (0x30, 0x3C, 0x50)), (0.4, (0x58, 0x6C, 0x88)), (0.75, (0x88, 0xA4, 0xC0)), (1.0, (0xC4, 0xDC, 0xEC))]
PERMA = [(0.0, (0x2A, 0x24, 0x28)), (0.4, (0x4A, 0x44, 0x4C)), (0.75, (0x6C, 0x70, 0x84)), (1.0, (0xA8, 0xC0, 0xD8))]
RIME = [(0.0, (0x78, 0x98, 0xB4)), (0.5, (0xB4, 0xD0, 0xE4)), (0.8, (0xDC, 0xEE, 0xF8)), (1.0, (0xFA, 0xFF, 0xFF))]
GLACIAL = [(0.0, (0x1C, 0x4C, 0x7C)), (0.4, (0x38, 0x80, 0xB8)), (0.75, (0x68, 0xB8, 0xE0)), (1.0, (0xB8, 0xEC, 0xFC))]
PLATE = [(0.0, (0x12, 0x1A, 0x2A)), (0.4, (0x2C, 0x46, 0x68)), (0.75, (0x58, 0x84, 0xB0)), (1.0, (0x9C, 0xC8, 0xE8))]
FOAM = [(0.0, (0x9C, 0xB4, 0xC8)), (0.5, (0xD4, 0xE6, 0xF2)), (1.0, (0xFA, 0xFD, 0xFF))]
GLOW = [(0.0, (0x40, 0xA0, 0xD0)), (0.5, (0xA0, 0xE4, 0xFC)), (1.0, (0xF4, 0xFF, 0xFF))]

# (id, variant id for slab/stairs/wall, display name, variant display name)
SETS = [("frosted_cobble", "frosted_cobble", "Frosted Cobble", "Frosted Cobble"),
        ("permafrost", "permafrost", "Permafrost", "Permafrost"),
        ("rime_bricks", "rime_brick", "Rime Bricks", "Rime Brick"),
        ("glacial_bricks", "glacial_brick", "Glacial Bricks", "Glacial Brick")]


def img(fn, size=16, alpha=False):
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0) if alpha else (0, 0, 0, 255))
    px = im.load()
    for y in range(size):
        for x in range(size):
            c = fn(x, y)
            if c is not None:
                px[x, y] = tuple(c) + (255,)
    return im


def save(im, name):
    BT.mkdir(parents=True, exist_ok=True)
    im.save(BT / f"{name}.png")


# ---- textures -------------------------------------------------------------------------------------------------------------

def tex_frosted_cobble():
    def f(x, y):
        # rounded cobbles: cells of ~5 px, mortar at the borders, frost on the top rows
        cx, cy = (x + (y // 5 % 2) * 2) // 5, y // 5
        edge = (x + (y // 5 % 2) * 2) % 5 == 4 or y % 5 == 4
        base = ramp(STONE, 0.35 + noise("fc", cx, cy) * 0.3 + (noise("fcn", x, y) - 0.5) * 0.12)
        if edge:
            base = ramp(STONE, 0.05 + noise("fce", x, y) * 0.1)
        if y % 5 == 0 and not edge and noise("fcf", x, y) > 0.35:
            base = mix(base, (0xF0, 0xFA, 0xFF), 0.7)
        return base
    return img(f)


def tex_permafrost():
    def f(x, y):
        t = 0.3 + (noise("pf", x, y) - 0.5) * 0.4 + noise("pfb", x // 3, y // 3) * 0.15
        c = ramp(PERMA, t)
        if noise("pfi", x, y) > 0.86:
            c = ramp(RIME, 0.5 + noise("pfj", x, y) * 0.4)
        return c
    return img(f)


def bricks(name, pal, light, mortar):
    def f(x, y):
        row = y // 4
        off = 0 if row % 2 == 0 else 4
        if y % 4 == 3 or (x + off) % 8 == 7:
            return ramp(pal, mortar + noise(name + "m", x, y) * 0.1)
        return ramp(pal, light + (noise(name, x // 2 + row, y) - 0.5) * 0.3 + (0.08 if y % 4 == 0 else 0))
    return img(f)


def tex_casing():
    def f(x, y):
        border = x in (0, 15) or y in (0, 15)
        inner = x in (1, 14) or y in (1, 14)
        bolt = (x in (3, 12) and y in (3, 12))
        if border:
            return ramp(PLATE, 0.05)
        if inner:
            return ramp(PLATE, 0.8)
        if bolt:
            return ramp(PLATE, 0.95)
        return ramp(PLATE, 0.4 + (noise("cas", x, y) - 0.5) * 0.12 + (0.1 if x == 2 or y == 2 else 0))
    return img(f)


def tex_panel():
    def f(x, y):
        grid = x % 8 == 0 or y % 8 == 0
        return ramp(FOAM, 0.15 if grid else 0.55 + (noise("pan", x, y) - 0.5) * 0.3)
    return img(f)


def tex_lamp():
    def f(x, y):
        if x in (0, 15) or y in (0, 15):
            return ramp(PLATE, 0.1)
        if x in (1, 14) or y in (1, 14) or ((x in (7, 8) or y in (7, 8)) and not (4 <= x <= 11 and 4 <= y <= 11)):
            return ramp(PLATE, 0.8)
        d = max(abs(x - 7.5), abs(y - 7.5))
        return ramp(GLOW, 1.0 if d <= 2.5 else 0.6 if d <= 4.5 else 0.25)
    return img(f)


def door_tex(top):
    def f(x, y):
        if x in (0, 15) or (y == 0 and top) or (y == 15 and not top):
            return ramp(PLATE, 0.08)
        if x in (1, 14):
            return ramp(PLATE, 0.8)
        if top and 4 <= x <= 11 and 3 <= y <= 11:  # porthole
            return ramp(GLOW, 0.3 + (y - 3) * 0.05) if 5 <= x <= 10 and 4 <= y <= 10 else ramp(PLATE, 0.9)
        if not top and x in (11, 12) and 6 <= y <= 8:  # handle
            return ramp(PLATE, 0.98)
        if not top and (y in (4, 11) or 3 <= y <= 12 and x in (3, 4) and False):
            return ramp(PLATE, 0.2)
        return ramp(PLATE, 0.42 + (noise("dr", x, y + (0 if top else 16)) - 0.5) * 0.12)
    return img(f)


def tex_door_item():
    top, bottom = door_tex(True), door_tex(False)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(2, 14):
            src = top if y < 8 else bottom
            sy = (y * 2) % 16
            im.putpixel((x, y), src.getpixel((x, sy)))
    return im


def tex_vent_top():
    def f(x, y):
        if x in (0, 15) or y in (0, 15):
            return ramp(PLATE, 0.1)
        if 2 <= x <= 13 and 2 <= y <= 13:
            return ramp(PLATE, 0.04) if y % 3 != 0 else ramp(GLOW, 0.2 + noise("vt", x, y) * 0.2)
        return ramp(PLATE, 0.7)
    return img(f)


def tex_vent_side():
    def f(x, y):
        if x in (0, 15) or y in (0, 15):
            return ramp(PLATE, 0.1)
        if 3 <= y <= 12 and 2 <= x <= 13 and y % 3 == 0:
            return ramp(PLATE, 0.03)
        return ramp(PLATE, 0.4 + (noise("vs", x, y) - 0.5) * 0.12 + (0.1 if x == 1 else 0))
    return img(f)


def tex_cluster():
    def f(x, y):
        # three crystal spikes
        for cx, top, w in ((8, 1, 2), (4, 6, 1), (12, 8, 1)):
            if y >= top and abs(x - cx) <= (w if y > top + 2 else max(0, w - 1)):
                t = 0.35 + (x - cx + w) * 0.18 + noise("cl", x, y) * 0.15
                return ramp(RIME, t)
        return None
    return img(f, alpha=True)


def tex_lantern():
    def f(x, y):
        if x in (0, 15) or y in (0, 15):
            return ramp(PLATE, 0.15)
        if 2 <= x <= 13 and 2 <= y <= 13:
            d = max(abs(x - 7.5), abs(y - 7.5))
            return ramp(GLOW, 1.0 if d <= 2.5 else 0.65 if d <= 4.5 else 0.35)
        return ramp(PLATE, 0.7)
    return img(f)


def glass_tex(mirror):
    def f(x, y):
        edge = x in (0, 15) or y in (0, 15)
        if mirror:
            if edge:
                return (0xE8, 0xEC, 0xF0)
            return mix((0xB8, 0xC0, 0xCC), (0xF4, 0xF8, 0xFC), ((x + y) % 14) / 14)
        return (0xDC, 0xF4, 0xFF) if edge else (0xA8 + noise("ig", x, y) * 12, 0xDC, 0xF8) if (x + y) % 9 == 0 else None
    # translucent panes: keep alpha
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y in range(16):
        for x in range(16):
            c = f(x, y)
            edge = x in (0, 15) or y in (0, 15)
            if c is not None:
                px[x, y] = tuple(int(v) for v in c) + (255 if (edge or mirror) else 150,)
            else:
                px[x, y] = (0xC8, 0xE8, 0xF8, 70 if not mirror else 200)
    return im


# ---- assets ---------------------------------------------------------------------------------------------------------------

def m(path):
    return f"{MOD}:block/{D}/{path}"


def cube(bid, tex, render=None):
    model = {"parent": "minecraft:block/cube_all", "textures": {"all": m(tex)}}
    if render:
        model["render_type"] = f"minecraft:{render}"
    dc.write_json(ASSETS / f"models/block/{D}/{bid}.json", model)
    dc.write_json(ASSETS / f"blockstates/{bid}.json", {"variants": {"": {"model": m(bid)}}})
    dc.item_model(bid, m(bid))
    dc.loot(bid)


def stone_variants(base, variant, tex):
    t = {"bottom": m(tex), "top": m(tex), "side": m(tex)}
    mod = ASSETS / f"models/block/{D}"
    slab, stairs, wall = f"{variant}_slab", f"{variant}_stairs", f"{variant}_wall"
    dc.write_json(mod / f"{slab}.json", {"parent": "minecraft:block/slab", "textures": t})
    dc.write_json(mod / f"{slab}_top.json", {"parent": "minecraft:block/slab_top", "textures": t})
    dc.write_json(ASSETS / f"blockstates/{slab}.json", {"variants": {
        "type=bottom": {"model": m(slab)}, "type=top": {"model": m(slab + "_top")}, "type=double": {"model": m(base)}}})
    dc.item_model(slab, m(slab))
    for n, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        dc.write_json(mod / f"{stairs}{n}.json", {"parent": f"minecraft:block/{parent}", "textures": t})
    variants = {}
    for facing, y in (("east", 0), ("south", 90), ("west", 180), ("north", 270)):
        for half, xrot in (("bottom", 0), ("top", 180)):
            for shape in ("straight", "outer_right", "outer_left", "inner_right", "inner_left"):
                kind = {"straight": "", "outer_right": "_outer", "outer_left": "_outer",
                        "inner_right": "_inner", "inner_left": "_inner"}[shape]
                off = {"straight": 0, "outer_right": 0, "outer_left": -90, "inner_right": 0, "inner_left": -90}[shape]
                if half == "top":
                    off = {"straight": 0, "outer_right": 90, "outer_left": 0, "inner_right": 90, "inner_left": 0}[shape]
                v = {"model": m(stairs + kind)}
                if xrot:
                    v["x"] = xrot
                yy = (y + off) % 360
                if yy:
                    v["y"] = yy
                if xrot or yy:
                    v["uvlock"] = True
                variants[f"facing={facing},half={half},shape={shape}"] = v
    dc.write_json(ASSETS / f"blockstates/{stairs}.json", {"variants": variants})
    dc.item_model(stairs, m(stairs))
    wt = {"wall": m(tex)}
    for n, parent in (("post", "template_wall_post"), ("side", "template_wall_side"), ("side_tall", "template_wall_side_tall")):
        dc.write_json(mod / f"{wall}_{n}.json", {"parent": f"minecraft:block/{parent}", "textures": wt})
    dc.write_json(mod / f"{wall}_inventory.json", {"parent": "minecraft:block/wall_inventory", "textures": wt})
    mp = [{"when": {"up": "true"}, "apply": {"model": m(wall + "_post")}}]
    for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for h, mdl in (("low", "side"), ("tall", "side_tall")):
            apply = {"model": m(f"{wall}_{mdl}"), "uvlock": True}
            if y:
                apply["y"] = y
            mp.append({"when": {d: h}, "apply": apply})
    dc.write_json(ASSETS / f"blockstates/{wall}.json", {"multipart": mp})
    dc.item_model(wall, m(wall + "_inventory"))
    dc.loot(stairs)
    dc.loot(wall)
    dc.loot(slab, "slab")


def pane(bid, tex):
    mod = ASSETS / f"models/block/{D}"
    t = {"pane": m(tex), "edge": m(tex)}
    for part, parent in (("post", "template_glass_pane_post"), ("side", "template_glass_pane_side"),
                         ("side_alt", "template_glass_pane_side_alt"), ("noside", "template_glass_pane_noside"),
                         ("noside_alt", "template_glass_pane_noside_alt")):
        dc.write_json(mod / f"{bid}_{m_part(part)}.json",
                      {"parent": f"minecraft:block/{parent}", "render_type": "minecraft:translucent", "textures": t})

    def part(when, model, y=0):
        apply = {"model": m(f"{bid}_{model}")}
        if y:
            apply["y"] = y
        return {"when": when, "apply": apply}

    mp = [{"apply": {"model": m(f"{bid}_post")}},
          part({"north": "true"}, "side"), part({"east": "true"}, "side", 90), part({"south": "true"}, "side_alt"),
          part({"west": "true"}, "side_alt", 90), part({"north": "false"}, "noside"), part({"east": "false"}, "noside_alt"),
          part({"south": "false"}, "noside_alt", 90), part({"west": "false"}, "noside", 270)]
    dc.write_json(ASSETS / f"blockstates/{bid}.json", {"multipart": mp})
    dc.write_json(ASSETS / f"models/item/{bid}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": m(tex)}})
    dc.loot(bid)


def m_part(p):
    return p


def box(frm, to, tex):
    return {"from": frm, "to": to, "faces": {d: {"texture": tex} for d in ("down", "up", "north", "south", "east", "west")}}


def assets() -> None:
    textures = {"frosted_cobble": tex_frosted_cobble(), "permafrost": tex_permafrost(),
                "rime_bricks": bricks("rb", RIME, 0.62, 0.15), "glacial_bricks": bricks("gb", GLACIAL, 0.55, 0.1),
                "cryo_insulation_casing": tex_casing(), "cryo_insulation_panel_block": tex_panel(), "cryo_lamp": tex_lamp(),
                "cryo_hatch_door_top": door_tex(True), "cryo_hatch_door_bottom": door_tex(False),
                "frost_vent_top": tex_vent_top(), "frost_vent_side": tex_vent_side(),
                "rime_crystal_cluster": tex_cluster(), "rime_lantern": tex_lantern(),
                "insulated_glass_pane": glass_tex(False), "mirror_glass_pane": glass_tex(True)}
    for name, im in textures.items():
        save(im, name)
    item_dir = ASSETS / "textures/item" / D
    item_dir.mkdir(parents=True, exist_ok=True)
    tex_door_item().save(item_dir / "cryo_hatch_door.png")

    for base, variant, *_ in SETS:
        cube(base, base)
        stone_variants(base, variant, base)
    cube("cryo_insulation_casing", "cryo_insulation_casing")
    cube("cryo_insulation_panel_block", "cryo_insulation_panel_block")
    cube("cryo_lamp", "cryo_lamp")

    # Frost Vent: cube with its own top
    dc.write_json(ASSETS / f"models/block/{D}/frost_vent.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"top": m("frost_vent_top"), "side": m("frost_vent_side"), "bottom": m("frost_vent_side")}})
    dc.write_json(ASSETS / "blockstates/frost_vent.json", {"variants": {"": {"model": m("frost_vent")}}})
    dc.item_model("frost_vent", m("frost_vent"))
    dc.loot("frost_vent")

    # Hatch door: the Cryosteel Door's blockstate and models on our textures
    src = ASSETS / "blockstates/cryosteel_door.json"
    text = src.read_text().replace("block/infrastructure/cryosteel_door", f"block/{D}/cryo_hatch_door")
    (ASSETS / "blockstates/cryo_hatch_door.json").write_text(text)
    for p in sorted((ASSETS / "models/block/infrastructure").glob("cryosteel_door_*_*.json")):
        if p.name in ("cryosteel_door_top.json", "cryosteel_door_bottom.json"):
            continue
        out = p.read_text()
        out = out.replace("block/infrastructure/cryosteel_door_top", f"block/{D}/cryo_hatch_door_top")
        out = out.replace("block/infrastructure/cryosteel_door_bottom", f"block/{D}/cryo_hatch_door_bottom")
        (ASSETS / f"models/block/{D}/{p.name.replace('cryosteel_door', 'cryo_hatch_door')}").write_text(out)
    # blockstate paths point at block/<D>/cryo_hatch_door_<part>; models live in models/block/<D>/
    dc.write_json(ASSETS / "models/item/cryo_hatch_door.json", {
        "parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{D}/cryo_hatch_door"}})
    loot = (DATA / "loot_table/blocks/cryosteel_door.json").read_text().replace("cryosteel_door", "cryo_hatch_door")
    (DATA / "loot_table/blocks/cryo_hatch_door.json").write_text(loot)

    # Rime decor: cluster and lantern are small models with a cutout texture
    t = m("rime_crystal_cluster")
    dc.write_json(ASSETS / f"models/block/{D}/rime_crystal_cluster.json", {
        "parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": {"all": t, "particle": t},
        "elements": [box([6, 0, 6], [10, 13, 10], "#all"), box([3, 0, 4], [6, 8, 7], "#all"), box([10, 0, 9], [13, 9, 12], "#all")]})
    dc.write_json(ASSETS / "blockstates/rime_crystal_cluster.json", {"variants": {"": {"model": m("rime_crystal_cluster")}}})
    dc.item_model("rime_crystal_cluster", m("rime_crystal_cluster"))
    dc.loot("rime_crystal_cluster")
    t = m("rime_lantern")
    dc.write_json(ASSETS / f"models/block/{D}/rime_lantern.json", {
        "parent": "minecraft:block/block", "textures": {"all": t, "particle": t},
        "elements": [box([4, 0, 4], [12, 10, 12], "#all"), box([6, 10, 6], [10, 12, 10], "#all")]})
    dc.write_json(ASSETS / "blockstates/rime_lantern.json", {"variants": {"": {"model": m("rime_lantern")}}})
    dc.item_model("rime_lantern", m("rime_lantern"))
    dc.loot("rime_lantern")
    pane("insulated_glass_pane", "insulated_glass_pane")
    pane("mirror_glass_pane", "mirror_glass_pane")


# ---- recipes / tags / advancements -----------------------------------------------------------------------------------------

def recipes() -> None:
    c = DATA / "recipe/crafting/deepfreeze/decor"
    s = DATA / "recipe/stonecutting/deepfreeze/decor"
    dc.shaped(c / "frosted_cobble.json", ["CCC", "CRC", "CCC"], {"C": "minecraft:cobblestone", "R": "rime_dust"}, "frosted_cobble", 8)
    dc.shaped(c / "permafrost.json", ["FP", "PF"], {"F": "frosted_cobble", "P": "minecraft:packed_ice"}, "permafrost", 4)
    dc.shaped(c / "rime_bricks.json", ["PP", "PP"], {"P": "permafrost"}, "rime_bricks", 4)
    dc.shaped(c / "glacial_bricks.json", ["RR", "RI"], {"R": "rime_bricks", "I": "minecraft:blue_ice"}, "glacial_bricks", 3)
    for base, variant, *_ in SETS:
        dc.shaped(c / f"{variant}_slab.json", ["###"], {"#": base}, f"{variant}_slab", 6)
        dc.shaped(c / f"{variant}_stairs.json", ["#  ", "## ", "###"], {"#": base}, f"{variant}_stairs", 4)
        dc.shaped(c / f"{variant}_wall.json", ["###", "###"], {"#": base}, f"{variant}_wall", 6)
        dc.cutting(s / f"{variant}_slab_from_{base}.json", base, f"{variant}_slab", 2)
        dc.cutting(s / f"{variant}_stairs_from_{base}.json", base, f"{variant}_stairs", 1)
        dc.cutting(s / f"{variant}_wall_from_{base}.json", base, f"{variant}_wall", 1)
    dc.cutting(s / "rime_bricks_from_permafrost.json", "permafrost", "rime_bricks", 1)
    dc.shaped(c / "cryo_insulation_panel_block.json", ["PP", "PP"], {"P": "cryo_insulation_panel"}, "cryo_insulation_panel_block", 2)
    dc.shaped(c / "cryo_insulation_casing.json", ["BP", "PB"], {"B": "cryo_insulation_panel_block", "P": "permafrost"},
              "cryo_insulation_casing", 2)
    dc.shaped(c / "cryo_hatch_door.json", ["BB", "BB", "BB"], {"B": "cryo_insulation_panel_block"}, "cryo_hatch_door", 3, "redstone")
    dc.shapeless(c / "cryo_lamp.json", ["insulated_glass", "rime_crystal", "cryo_insulation_panel_block"], "cryo_lamp", 1)
    dc.shaped(c / "rime_crystal_cluster.json", ["RR", "RR"], {"R": "rime_crystal"}, "rime_crystal_cluster", 1, "misc")
    dc.shaped(c / "rime_lantern.json", ["NNN", "NRN", "NNN"], {"N": "minecraft:iron_nugget", "R": "rime_crystal"}, "rime_lantern", 1, "misc")
    dc.shaped(c / "insulated_glass_pane.json", ["###", "###"], {"#": "insulated_glass"}, "insulated_glass_pane", 16)
    dc.shaped(c / "mirror_glass_pane.json", ["###", "###"], {"#": "mirror_glass"}, "mirror_glass_pane", 16)
    dc.shaped(c / "frost_vent.json", ["BBB", "PRP", "PPP"], {"B": "minecraft:iron_bars", "P": "permafrost", "R": "rime_crystal"},
              "frost_vent", 1, "misc")


def all_blocks():
    out = []
    for base, variant, *_ in SETS:
        out += [base, f"{variant}_slab", f"{variant}_stairs", f"{variant}_wall"]
    return out + ["cryo_insulation_casing", "cryo_insulation_panel_block", "cryo_hatch_door", "cryo_lamp", "rime_crystal_cluster",
                  "rime_lantern", "insulated_glass_pane", "mirror_glass_pane", "frost_vent"]


def tags() -> None:
    """Through tools/tag_add.py: it keeps each file sorted, which the Industry II / Extensions generators also do (fixed point)."""
    def add(tag, ids):
        subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), tag, *ids], check=True, cwd=ROOT, stdout=subprocess.DEVNULL)

    blocks = all_blocks()
    add("mineable/pickaxe", [b for b in blocks if b not in ("insulated_glass_pane", "mirror_glass_pane")])
    add(str(dc.MC_TAGS / "slabs.json"), [f"{v}_slab" for _, v, *_ in SETS])
    add(str(dc.MC_TAGS / "stairs.json"), [f"{v}_stairs" for _, v, *_ in SETS])
    add(str(dc.MC_TAGS / "walls.json"), [f"{v}_wall" for _, v, *_ in SETS])
    add(str(dc.MC_TAGS / "doors.json"), ["cryo_hatch_door"])
    # the Extensions and Industry II generators sort the pickaxe tag with a plain sort: end on that fixed point
    pick = dc.MC_TAGS / "mineable/pickaxe.json"
    data = json.loads(pick.read_text())
    data["values"].sort()
    pick.write_text(json.dumps(data, indent=2) + "\n")


def advancement(aid, parent, icon, title, desc):
    dc.write_json(DATA / f"advancement/deepfreeze/{aid}.json", {
        "parent": f"{MOD}:deepfreeze/{parent}",
        "display": {"icon": {"id": f"{MOD}:{icon}"},
                    "title": {"translate": f"advancements.{MOD}.deepfreeze.{aid}.title"},
                    "description": {"translate": f"advancements.{MOD}.deepfreeze.{aid}.description"},
                    "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [f"{MOD}:{icon}"]}]}}}})
    LANG[f"advancements.{MOD}.deepfreeze.{aid}.title"] = title
    LANG[f"advancements.{MOD}.deepfreeze.{aid}.description"] = desc


def advancements() -> None:
    advancement("permafrost_mason", "chilled_mechanism", "glacial_bricks", "Cold Masonry",
                "Cut Frosted Cobble into Permafrost, Rime Bricks and Glacial Bricks.")
    advancement("sealed_vault", "chilled_mechanism", "cryo_insulation_casing", "Sealed Vault",
                "Craft a Cryo Insulation Casing from Insulation Panel Blocks and Permafrost.")
    advancement("crystal_light", "cryo_crystallizer", "rime_lantern", "Cold Light",
                "Craft a Rime Lantern around a Rime Crystal.")


def lang() -> None:
    for base, variant, name, vname in SETS:
        LANG[f"block.{MOD}.{base}"] = name
        LANG[f"block.{MOD}.{variant}_slab"] = f"{vname} Slab"
        LANG[f"block.{MOD}.{variant}_stairs"] = f"{vname} Stairs"
        LANG[f"block.{MOD}.{variant}_wall"] = f"{vname} Wall"
    names = {"cryo_insulation_casing": "Cryo Insulation Casing", "cryo_insulation_panel_block": "Cryo Insulation Panel Block",
             "cryo_lamp": "Cryo Lamp", "rime_crystal_cluster": "Rime Crystal Cluster", "rime_lantern": "Rime Lantern",
             "insulated_glass_pane": "Insulated Glass Pane", "mirror_glass_pane": "Mirror Glass Pane", "frost_vent": "Frost Vent"}
    for bid, n in names.items():
        LANG[f"block.{MOD}.{bid}"] = n
    LANG[f"block.{MOD}.cryo_hatch_door"] = "Cryo Hatch Door"
    LANG[f"item.{MOD}.cryo_hatch_door"] = "Cryo Hatch Door"
    s = lambda bid, text: LANG.__setitem__(f"block.{MOD}.{bid}.tooltip.summary", text)  # noqa: E731
    s("frosted_cobble", "Cobblestone dusted with _Rime Dust_: the first stone of the Permafrost set.")
    s("permafrost", "Frozen ground: Frosted Cobble pressed with Packed Ice.")
    s("rime_bricks", "Pale bricks cut from Permafrost.")
    s("glacial_bricks", "Deep blue bricks: Rime Bricks fused with Blue Ice.")
    s("cryo_insulation_casing", "A plain wall of insulation plates for cold rooms and machine housings.")
    s("cryo_insulation_panel_block", "Four _Cryo Insulation Panels_ pressed into a block.")
    s("cryo_hatch_door", "An airtight door with a porthole.")
    s("cryo_lamp", "A cold, bright lamp (light 15).")
    s("rime_crystal_cluster", "A cluster of _Rime Crystals_ that glows faintly (light 7).")
    s("rime_lantern", "A lantern with a _Rime Crystal_ at its heart (light 14).")
    s("insulated_glass_pane", "A thin pane of Insulated Glass.")
    s("mirror_glass_pane", "A thin pane of Mirror Glass.")
    s("frost_vent", "Puffs cold fog and snowflakes upwards. Looks only: it makes no cold and uses no power.")
    LANG[f"{MOD}.info.deepfreeze.permafrost"] = (
        "The Permafrost set: 8 Cobblestone around a Rime Dust make 8 Frosted Cobble; 2 Frosted Cobble and 2 Packed Ice make 4 "
        "Permafrost; 4 Permafrost make 4 Rime Bricks; 3 Rime Bricks and a Blue Ice make 3 Glacial Bricks. Each stone has a slab, "
        "stairs and wall (crafting or stonecutter); Permafrost also cuts into Rime Bricks.")
    LANG[f"{MOD}.info.deepfreeze.cryo_insulation"] = (
        "The Cryo Insulation set: 4 Cryo Insulation Panels make 2 Panel Blocks; 2 Panel Blocks and 2 Permafrost make 2 Casings; "
        "6 Panel Blocks make 3 Hatch Doors; a Panel Block, Insulated Glass and a Rime Crystal make a Cryo Lamp (light 15).")
    LANG[f"{MOD}.info.deepfreeze.rime_decor"] = (
        "Rime Crystal decor: 4 Rime Crystals make a Cluster (light 7); a Rime Crystal ringed by 8 Iron Nuggets makes a Lantern "
        "(light 14); 6 Insulated Glass or Mirror Glass make 16 panes.")
    LANG[f"{MOD}.info.deepfreeze.frost_vent"] = (
        "3 Iron Bars, 4 Permafrost and a Rime Crystal make a Frost Vent: it blows cold fog and snowflakes from its top (client "
        "particles only, no power and no cold).")


def main() -> None:
    assets()
    recipes()
    tags()
    advancements()
    lang()
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)
    print(f"Generated Deep Freeze decor: {len(all_blocks())} blocks, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
