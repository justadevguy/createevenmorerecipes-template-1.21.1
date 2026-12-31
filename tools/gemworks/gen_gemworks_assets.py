#!/usr/bin/env python3
"""Generates Gemworks' assets (chat 1, Lab Diamond): item and block textures, models, blockstates and loot tables.
Needs Pillow.

Usage (from the repo root): python3 tools/gemworks/gen_gemworks_assets.py

Items (textures/item/gemworks/<id>.png + models/item/<id>.json): graphite, industrial_diamond_grit, diamond_seed_plate,
lab_rough_diamond, flawless_lab_rough_diamond (recoloured from the ore line's rough diamond), diamond_sandpaper
(Create's sand paper recoloured).
Blocks: graphite_block (cube; texture, blockstate, models, loot table), hpht_press and cvd_reactor:
  models/block/<id>/block.json  the static machine, models/block/<id>/stub.json  the partial that spins with the shaft,
  models/block/<id>/item.json   both, textures/block/<id>/casing.png, models/item/<id>.json, blockstates/<id>.json,
  loot_table/blocks/<id>.json.
The CVD feed gas and the seed plate are drawn by the block entity renderer. Deterministic (no random), so a run leaves
`git status` clean.
"""

import json
import subprocess
import sys
from pathlib import Path

import gemworks_table as T  # noqa: E402  (HERE is on sys.path when run as a script)

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import (ASSETS, MOD, ROOT, TEXTURES, box, create_texture, minecraft_texture, ramp_colour,  # noqa: E402
                             recolour, save_texture, write_model)

DATA = ROOT / "src/main/resources/data" / MOD
SIDES = ("north", "east", "south", "west")

GRAPHITE = [(0.0, (14, 14, 18)), (0.45, (52, 54, 62)), (0.8, (104, 108, 120)), (1.0, (170, 176, 188))]
GRIT = [(0.0, (60, 120, 140)), (0.5, (170, 225, 240)), (1.0, (250, 255, 255))]
LAB_ROUGH = [(0.0, (30, 100, 128)), (0.5, (110, 214, 236)), (1.0, (232, 252, 255))]
FLAWLESS = [(0.0, (60, 140, 170)), (0.5, (160, 236, 250)), (1.0, (255, 255, 255))]
SANDPAPER = [(0.0, (60, 90, 110)), (0.5, (150, 210, 228)), (1.0, (232, 250, 255))]
GUNMETAL = [(0.0, (20, 22, 28)), (0.5, (66, 72, 84)), (1.0, (128, 136, 150))]
TITANIUM = [(0.0, (34, 36, 48)), (0.5, (108, 114, 134)), (1.0, (190, 196, 218))]

MACHINES = ("hpht_press", "cvd_reactor", "verneuil_furnace", "lapidary_bench")

# ---- Chat 2: lab gem colours (dark, mid, light), the source vanilla textures, the dopant / alumina-line ramps -------------
GEM_RAMPS = {
    "ruby": [(0.0, (70, 0, 14)), (0.5, (210, 24, 48)), (1.0, (255, 150, 160))],
    "sapphire": [(0.0, (8, 18, 96)), (0.5, (44, 84, 224)), (1.0, (176, 206, 255))],
    "topaz": [(0.0, (130, 68, 0)), (0.5, (242, 172, 30)), (1.0, (255, 238, 160))],
    "peridot": [(0.0, (38, 78, 0)), (0.5, (132, 202, 30)), (1.0, (224, 255, 150))],
    "opal": [(0.0, (150, 158, 190)), (0.5, (238, 234, 246)), (1.0, (255, 255, 255))],
}
# Chat 3: the four vanilla gems that can be cut (the lab gems above use their own ramps).
GEM_RAMPS |= {
    "diamond": [(0.0, (14, 96, 112)), (0.5, (82, 214, 208)), (1.0, (232, 255, 252))],
    "emerald": [(0.0, (0, 62, 28)), (0.5, (22, 196, 78)), (1.0, (186, 255, 200))],
    "amethyst": [(0.0, (56, 26, 106)), (0.5, (148, 98, 208)), (1.0, (232, 202, 255))],
    "quartz": [(0.0, (132, 122, 118)), (0.5, (226, 220, 212)), (1.0, (255, 255, 252))],
}
BRASS_BENCH = [(0.0, (22, 44, 50)), (0.5, (58, 116, 122)), (1.0, (150, 200, 204))]
GEM_SOURCE = {"ruby": "item/diamond", "sapphire": "item/diamond", "topaz": "item/emerald", "peridot": "item/quartz",
              "opal": "item/lapis_lazuli"}
BLOCK_SOURCE = {"ruby": "block/diamond_block", "sapphire": "block/diamond_block", "topaz": "block/emerald_block",
                "peridot": "block/emerald_block", "opal": "block/lapis_block"}
OPAL_SPECKS = ((255, 150, 210), (120, 230, 255), (255, 235, 130), (170, 255, 190))
KAOLIN = [(0.0, (176, 170, 156)), (0.5, (226, 222, 210)), (1.0, (252, 250, 244))]
HYDROXIDE = [(0.0, (120, 140, 166)), (0.5, (196, 212, 230)), (1.0, (244, 249, 253))]
ALUMINA = [(0.0, (176, 170, 164)), (0.5, (236, 232, 226)), (1.0, (255, 255, 255))]
KILN = [(0.0, (30, 14, 10)), (0.5, (110, 56, 40)), (1.0, (196, 120, 82))]


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def own_texture(path):
    from PIL import Image
    img = Image.open(TEXTURES / path)
    img.load()
    return img.convert("RGBA")


def hash01(x, y, salt):
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


# ---- Item textures ----------------------------------------------------------------------------------------------------

def tex_graphite():
    return recolour(minecraft_texture("item/iron_ingot"), GRAPHITE)


def tex_grit():
    from PIL import Image
    img = recolour(minecraft_texture("item/gunpowder"), GRIT)
    px = img.load()
    for x, y in ((5, 9), (9, 7), (7, 11), (10, 10)):
        if px[x, y][3]:
            px[x, y] = (255, 255, 255, 255)
    return img


def tex_seed_plate():
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(2, 14):
        for x in range(2, 14):
            edge = x in (2, 13) or y in (2, 13)
            base = (24, 26, 34) if edge else (58, 62, 76)
            if not edge and (x + y) % 4 == 0:
                base = (74, 80, 98)
            px[x, y] = base + (255,)
    # The diamond lattice: a diagonal cross of icy specks and a bright seed in the middle.
    for i in range(4, 12):
        for (x, y) in ((i, i), (i, 15 - i)):
            if (i % 2) == 0:
                px[x, y] = (120, 214, 236, 255)
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[x, y] = (236, 252, 255, 255)
    px[2, 2] = px[13, 2] = px[2, 13] = px[13, 13] = (96, 100, 116, 255)
    return img


def tex_lab_rough():
    img = recolour(own_texture("item/rough_diamond.png"), LAB_ROUGH)
    px = img.load()
    # A tiny dark seed mark on the lower facet tells it from the ore line's rough diamond.
    for y in range(img.height - 1, 0, -1):
        done = False
        for x in range(img.width):
            if px[x, y][3] and not done and x > 4:
                px[x, y] = (20, 70, 96, 255)
                done = True
        if done:
            break
    return img


def tex_flawless_lab_rough():
    img = recolour(own_texture("item/rough_diamond.png"), FLAWLESS)
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            if px[x, y][3] and hash01(x, y, 7) > 0.93:
                px[x, y] = (255, 255, 255, 255)
    return img


def tex_sandpaper():
    return recolour(create_texture("item/sand_paper"), SANDPAPER)


def tex_graphite_block():
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        layer = 0.5 if (y // 3) % 2 == 0 else 0.0
        for x in range(16):
            v = 0.12 + layer * 0.1 + hash01(x, y, 3) * 0.12
            if hash01(x, y, 11) > 0.92:
                v += 0.28
            c = tuple(int(a + (b - a) * min(1.0, v * 1.4)) for a, b in zip((10, 10, 14), (150, 156, 170)))
            px[x, y] = c + (255,)
    return img


def dim(ramp, factor=0.78):
    """A duller copy of a ramp for the rough stones (the cut gem is the bright one)."""
    return [(p, tuple(int(c * factor * 0.85 + 70 * (1 - factor)) for c in col)) for p, col in ramp]


def tex_gem(gem):
    return recolour(minecraft_texture(GEM_SOURCE[gem]), GEM_RAMPS[gem])


def tex_rough(gem, flawless):
    img = recolour(own_texture("item/rough_diamond.png"), GEM_RAMPS[gem] if flawless else dim(GEM_RAMPS[gem]))
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            if px[x, y][3] and hash01(x, y, 7 + len(gem)) > (0.93 if flawless else 0.985):
                px[x, y] = (255, 255, 255, 255)
    return img


def tex_dopant(gem):
    ramp = [(0.0, tuple(c // 3 for c in GEM_RAMPS[gem][1][1])), (0.6, GEM_RAMPS[gem][1][1]), (1.0, GEM_RAMPS[gem][2][1])]
    return recolour(minecraft_texture("item/gunpowder"), ramp)


def tex_gem_block(gem):
    img = recolour(minecraft_texture(BLOCK_SOURCE[gem]), GEM_RAMPS[gem])
    if gem == "opal":
        px = img.load()
        for y in range(img.height):
            for x in range(img.width):
                if hash01(x, y, 5) > 0.9:
                    px[x, y] = OPAL_SPECKS[int(hash01(x, y, 9) * 4) % 4] + (255,)
    return img


# ---- Chat 3: cuts, lenses, kits, lamps, glass ---------------------------------------------------------------------------------

def _canvas():
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    return img, img.load()


def _shade(gem, t):
    return tuple(ramp_colour(GEM_RAMPS[gem], max(0.0, min(1.0, t)))) + (255,)


def tex_cabochon(gem):
    """A smooth oval dome with a soft highlight."""
    img, px = _canvas()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) / 6.2) ** 2 + ((y - 8.0) / 4.6) ** 2
            if d > 1.0:
                continue
            light = 1.0 - (((x - 5.5) / 7.0) ** 2 + ((y - 6.0) / 5.0) ** 2) ** 0.5
            t = 0.25 + 0.7 * light
            if d > 0.72:
                t *= 0.45
            px[x, y] = _shade(gem, t)
    for x, y in ((5, 6), (6, 6), (5, 7)):
        px[x, y] = (255, 255, 255, 255)
    return img


def _brilliant_pixels():
    """(x, y) -> brightness 0..1 of a faceted gem seen from above: flat table, crown, girdle, pavilion point."""
    out = {}
    for y in range(3, 14):
        if y <= 6:
            left, right = 5 - (y - 3), 10 + (y - 3)
        else:
            left = 2 + round((y - 6) * 5 / 7)
            right = 13 - round((y - 6) * 5 / 7)
        for x in range(left, right + 1):
            width = right - left + 1
            frac = (x - left) / max(1, width - 1)
            if y == 3 or y == 13 or x in (left, right):
                t = 0.0
            elif y <= 5:
                t = 0.95 if 0.28 < frac < 0.72 else (0.55 if frac <= 0.28 else 0.75)
            elif y == 6:
                t = 0.25
            else:
                t = 0.8 if abs(frac - 0.5) < 0.12 else (0.35 if frac < 0.5 else 0.6)
            out[(x, y)] = t
    return out


def tex_brilliant(gem, flawless=False):
    img, px = _canvas()
    for (x, y), t in _brilliant_pixels().items():
        px[x, y] = _shade(gem, t + (0.1 if flawless else 0.0))
    if flawless:   # a four-point sparkle in the corner and a white table glint
        for x, y in ((13, 1), (13, 2), (13, 3), (12, 2), (14, 2), (7, 4), (8, 4)):
            px[x, y] = (255, 255, 255, 255)
    return img


def tex_lens(gem):
    """A round ground lens: a grey rim round a glass of the gem's colour."""
    img, px = _canvas()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d > 6.4:
                continue
            if d > 5.2:
                px[x, y] = (58, 66, 78, 255) if (x + y) % 2 else (88, 98, 112, 255)
            else:
                px[x, y] = _shade(gem, 0.9 - d / 9.0)
    for x, y in ((5, 5), (6, 5), (5, 6)):
        px[x, y] = (255, 255, 255, 255)
    return img


def tex_kit(gem):
    """A brass frame holding the lens: the upgrade kit."""
    img, px = _canvas()
    for y in range(3, 13):
        for x in range(1, 15):
            edge = x in (1, 14) or y in (3, 12)
            px[x, y] = (96, 70, 28, 255) if edge else (176, 138, 62, 255)
    for x in (2, 13):
        for y in (4, 11):
            px[x, y] = (230, 214, 150, 255)
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 3.8:
                px[x, y] = (58, 66, 78, 255) if d > 3.0 else _shade(gem, 0.95 - d / 6.0)
    px[6, 6] = (255, 255, 255, 255)
    return img


def tex_lamp(gem):
    """Recoloured glowstone in a dark frame."""
    img = recolour(minecraft_texture("block/glowstone"), [(0.0, GEM_RAMPS[gem][1][1]), (0.55, GEM_RAMPS[gem][2][1]),
                                                           (1.0, (255, 255, 255))])
    px = img.load()
    dark = GEM_RAMPS[gem][0][1]
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            px[x, y] = dark + (255,)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px[x, y] = dark + (255,)
    return img


def tex_glass(gem):
    """A tinted translucent pane with an opaque rim and a diagonal glint."""
    img, px = _canvas()
    mid, light = GEM_RAMPS[gem][1][1], GEM_RAMPS[gem][2][1]
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = mid + (255,)
            elif x in (1, 14) or y in (1, 14):
                px[x, y] = mid + (150,)
            elif (x + y) in (5, 6, 20, 21) and 2 <= x <= 13 and 2 <= y <= 13:
                px[x, y] = light + (200,)
            else:
                px[x, y] = mid + (96,)
    return img


ITEMS = {
    "graphite": tex_graphite,
    "industrial_diamond_grit": tex_grit,
    "diamond_seed_plate": tex_seed_plate,
    "lab_rough_diamond": tex_lab_rough,
    "flawless_lab_rough_diamond": tex_flawless_lab_rough,
    "diamond_sandpaper": tex_sandpaper,
    "kaolin": lambda: recolour(minecraft_texture("item/clay_ball"), KAOLIN),
    "aluminium_hydroxide": lambda: recolour(minecraft_texture("item/gunpowder"), HYDROXIDE),
    "alumina": lambda: recolour(minecraft_texture("item/sugar"), ALUMINA),
}
for _g in T.GEMS:
    ITEMS[_g] = (lambda g=_g: tex_gem(g))
    ITEMS["lab_rough_" + _g] = (lambda g=_g: tex_rough(g, False))
    ITEMS["flawless_lab_rough_" + _g] = (lambda g=_g: tex_rough(g, True))
for _g in T.DOPANT_GEMS:
    ITEMS[_g + "_dopant"] = (lambda g=_g: tex_dopant(g))
for _g in T.CUT_GEMS:
    ITEMS[_g + "_cabochon"] = (lambda g=_g: tex_cabochon(g))
    ITEMS[_g + "_brilliant"] = (lambda g=_g: tex_brilliant(g))
    ITEMS[_g + "_flawless_brilliant"] = (lambda g=_g: tex_brilliant(g, True))
for _g in T.LENS_GEMS:
    ITEMS[_g + "_lens"] = (lambda g=_g: tex_lens(g))
    ITEMS[_g + "_lens_kit"] = (lambda g=_g: tex_kit(g))


# ---- Machine models -----------------------------------------------------------------------------------------------------

def textures(block_id):
    return {
        "casing": "%s:block/%s/casing" % (MOD, block_id),
        "glass": "minecraft:block/glass",
        "axis": "create:block/axis",
        "axis_top": "create:block/axis_top",
        "particle": "%s:block/%s/casing" % (MOD, block_id),
    }


def hpht_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="footing"),
        box([1, 3, 1], [4.5, 12, 4.5], "#casing", name="post_nw"),
        box([11.5, 3, 1], [15, 12, 4.5], "#casing", name="post_ne"),
        box([1, 3, 11.5], [4.5, 12, 15], "#casing", name="post_sw"),
        box([11.5, 3, 11.5], [15, 12, 15], "#casing", name="post_se"),
        # The die: a lower anvil, the pressing chamber between the posts and the upper anvil.
        box([4.5, 3, 4.5], [11.5, 6, 11.5], "#casing", name="lower_anvil"),
        box([5.5, 6, 5.5], [10.5, 8, 10.5], "#casing", name="chamber"),
        box([4.5, 8, 4.5], [11.5, 11, 11.5], "#casing", name="upper_anvil"),
        # Feed hopper on the north face and a heat sleeve on the south face.
        box([5, 4, 0], [11, 9, 1], "#casing", name="hopper"),
        box([5, 4, 15], [11, 9, 16], "#casing", name="sleeve"),
        box([0, 12, 0], [16, 14, 16], "#casing", name="head"),
    ]


def hpht_stub():
    side = [6, 0, 10, 2]
    end = [6, 6, 10, 10]
    axis = {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"}
    return [
        box([6, 14, 6], [10, 16, 10], axis, uv={"north": side, "east": side, "south": side, "west": side,
                                                  "up": end, "down": end}, name="shaft"),
        box([4, 14, 4], [12, 15, 12], "#casing", name="flange"),
    ]


def cvd_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="footing"),
        box([2, 3, 2], [3.5, 13, 3.5], "#casing", name="post_nw"),
        box([12.5, 3, 2], [14, 13, 3.5], "#casing", name="post_ne"),
        box([2, 3, 12.5], [3.5, 13, 14], "#casing", name="post_sw"),
        box([12.5, 3, 12.5], [14, 13, 14], "#casing", name="post_se"),
        box([3.5, 3, 2.5], [12.5, 13, 3], "#glass", name="pane_n", uv=[0, 0, 16, 16]),
        box([3.5, 3, 13], [12.5, 13, 13.5], "#glass", name="pane_s", uv=[0, 0, 16, 16]),
        box([2.5, 3, 3.5], [3, 13, 12.5], "#glass", name="pane_w", uv=[0, 0, 16, 16]),
        box([13, 3, 3.5], [13.5, 13, 12.5], "#glass", name="pane_e", uv=[0, 0, 16, 16]),
        # The substrate stage the seed plate floats over, the gas inlet (west) and the exhaust stack (east).
        box([6, 3, 6], [10, 4.5, 10], "#casing", name="stage"),
        box([0, 6, 6], [2.5, 10, 10], "#casing", name="inlet"),
        box([13.5, 4, 6.5], [16, 7, 9.5], "#casing", name="exhaust"),
        # Plasma coil rings round the vessel and the lid the shaft comes out of.
        box([1.75, 8, 1.75], [14.25, 9, 2.5], "#casing", name="band_n"),
        box([1.75, 8, 13.5], [14.25, 9, 14.25], "#casing", name="band_s"),
        box([1.75, 8, 2.5], [2.5, 9, 13.5], "#casing", name="band_w"),
        box([13.5, 8, 2.5], [14.25, 9, 13.5], "#casing", name="band_e"),
        box([2, 13, 2], [14, 14, 14], "#casing", name="lid"),
    ]


def cvd_stub():
    side = [6, 0, 10, 2]
    end = [6, 6, 10, 10]
    axis = {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"}
    return [
        box([6, 14, 6], [10, 16, 10], axis, uv={"north": side, "east": side, "south": side, "west": side,
                                                  "up": end, "down": end}, name="shaft"),
        box([4.5, 14, 4.5], [11.5, 15, 11.5], "#casing", name="flange"),
    ]


def verneuil_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="footing"),
        # The muffle: a squat ceramic jacket round the flame port, and the tall crystal tube above it.
        box([2, 3, 2], [14, 8, 14], "#casing", name="muffle"),
        box([6, 3, 0], [10, 6, 2], "#casing", name="flame_port_n"),
        box([6, 3, 14], [10, 6, 16], "#casing", name="flame_port_s"),
        box([5, 8, 5], [11, 13, 11], "#glass", name="tube", uv=[0, 0, 16, 16]),
        box([4.5, 8, 4.5], [5, 13, 11.5], "#casing", name="rib_w"),
        box([11, 8, 4.5], [11.5, 13, 11.5], "#casing", name="rib_e"),
        # The powder hopper on the west side and the tapping hammer on the east side.
        box([0, 8, 5.5], [4.5, 12, 10.5], "#casing", name="hopper"),
        box([1, 12, 6.5], [3.5, 14, 9.5], "#casing", name="hopper_lid"),
        box([11.5, 9, 7], [16, 11, 9], "#casing", name="hammer_arm"),
        box([14.5, 7, 6.5], [16, 9, 9.5], "#casing", name="hammer_head"),
        box([0, 13, 0], [16, 14, 16], "#casing", name="head"),
    ]


def verneuil_stub():
    side = [6, 0, 10, 2]
    end = [6, 6, 10, 10]
    axis = {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"}
    return [
        box([6, 14, 6], [10, 16, 10], axis, uv={"north": side, "east": side, "south": side, "west": side,
                                                  "up": end, "down": end}, name="shaft"),
        box([4, 14, 4], [12, 15, 12], "#casing", name="flange"),
    ]


def lapidary_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="footing"),
        # The bench: a low table with a splash guard behind a vertical grinding wheel.
        box([1, 3, 1], [15, 7, 15], "#casing", name="bench"),
        box([1, 7, 1], [15, 11, 3], "#casing", name="splash_guard"),
        box([6.5, 7, 3], [9.5, 12, 8], "#casing", name="wheel_arm"),
        box([2, 7, 5.5], [14, 10.5, 10.5], "#casing", name="wheel", uv=[0, 0, 16, 16]),
        box([4, 7, 10.5], [12, 8.5, 14.5], "#casing", name="tray"),
        box([0, 12, 0], [16, 14, 16], "#casing", name="head"),
    ]


def lapidary_stub():
    return verneuil_stub()


FRAMES = {"lapidary_bench": (lapidary_frame, lapidary_stub, BRASS_BENCH), "hpht_press": (hpht_frame, hpht_stub, GUNMETAL), "cvd_reactor": (cvd_frame, cvd_stub, TITANIUM),
          "verneuil_furnace": (verneuil_frame, verneuil_stub, KILN)}


def model(block_id, elements):
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": textures(block_id),
            "elements": elements}


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


def main():
    for item_id, fn in ITEMS.items():
        save_texture("item/gemworks/" + item_id, fn())
        write_json(ASSETS / "models/item" / (item_id + ".json"),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/gemworks/%s" % (MOD, item_id)}})

    # Graphite block: a plain cube.
    save_texture("block/gemworks/graphite_block", tex_graphite_block())
    write_json(ASSETS / "models/block/gemworks/graphite_block.json",
               {"parent": "minecraft:block/cube_all", "textures": {"all": MOD + ":block/gemworks/graphite_block"}})
    write_json(ASSETS / "blockstates/graphite_block.json",
               {"variants": {"": {"model": MOD + ":block/gemworks/graphite_block"}}})
    write_json(ASSETS / "models/item/graphite_block.json", {"parent": MOD + ":block/gemworks/graphite_block"})
    write_json(DATA / "loot_table/blocks/graphite_block.json", loot("graphite_block"))

    for gem in T.GEMS:
        bid = gem + "_block"
        save_texture("block/gemworks/" + bid, tex_gem_block(gem))
        write_json(ASSETS / "models/block/gemworks" / (bid + ".json"),
                   {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/gemworks/%s" % (MOD, bid)}})
        write_json(ASSETS / "blockstates" / (bid + ".json"), {"variants": {"": {"model": "%s:block/gemworks/%s" % (MOD, bid)}}})
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": "%s:block/gemworks/%s" % (MOD, bid)})
        write_json(DATA / "loot_table/blocks" / (bid + ".json"), loot(bid))

    for gem in T.CUT_GEMS:
        for kind, fn, render in (("lamp", tex_lamp, None), ("glass", tex_glass, "minecraft:translucent")):
            bid = "%s_%s" % (gem, kind)
            save_texture("block/gemworks/" + bid, fn(gem))
            cube = {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/gemworks/%s" % (MOD, bid)}}
            if render:
                cube["render_type"] = render
            write_json(ASSETS / "models/block/gemworks" / (bid + ".json"), cube)
            write_json(ASSETS / "blockstates" / (bid + ".json"), {"variants": {"": {"model": "%s:block/gemworks/%s" % (MOD, bid)}}})
            write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": "%s:block/gemworks/%s" % (MOD, bid)})
            write_json(DATA / "loot_table/blocks" / (bid + ".json"), loot(bid))

    for block_id in MACHINES:
        frame, stub, ramp = FRAMES[block_id]
        write_model("block/%s/block" % block_id, model(block_id, frame()))
        write_model("block/%s/stub" % block_id, model(block_id, stub()))
        write_model("block/%s/item" % block_id, model(block_id, frame() + stub()))
        write_json(ASSETS / "models/item" / (block_id + ".json"), {"parent": "%s:block/%s/item" % (MOD, block_id)})
        save_texture("block/%s/casing" % block_id, recolour(create_texture("block/brass_casing"), ramp))
        write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot(block_id))
        write_json(ASSETS / "blockstates" / (block_id + ".json"),
                   {"variants": {"": {"model": "%s:block/%s/block" % (MOD, block_id)}}})
    subprocess.run([sys.executable, str(ROOT / "tools/tag_add.py"), "mineable/pickaxe", "lapidary_bench"], check=True, cwd=ROOT,
                   stdout=subprocess.DEVNULL)
    print("Wrote the Gemworks textures, models, blockstates and loot tables.")


if __name__ == "__main__":
    main()
