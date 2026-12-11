#!/usr/bin/env python3
"""Fluid Expansion II X2: Polymers + Construction. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x2_polymers.py

Writes (deterministic, a rerun leaves git status clean), all under src/main/resources/:
  textures/block/fluids2/x2/*, textures/item/fluids2/x2/*  (procedural or recoloured)
  models/block/fluids2/x2/*, blockstates, models/item, loot tables of the 4 Molder rows, Layup Table, Foam Sprayer,
    Foam Insulation and the construction decor families (Plaster, Cement, Epoxy, Whitewashed, Fireproofed, Sealed,
    Stabilised Road, Fiberglass)
  recipe/crafting/fluids2/x2/, recipe/stonecutting/fluids2/x2/, recipe/{injection_molding,layup}/fluids2/
  tags (moulds, c:plates/fiberglass, epoxy_floor_targets; appends to pickaxe/axe/slabs/stairs/walls/non_movable)
  lang (one contiguous appended block, keys that are missing)
The block id lists must match fluids2/construction/Construction.java, fluids2/molder/Molding.java and fluids2/foam/Foam.java.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "fluids"))
from workshop_common import (ASSETS, MOD, TEXTURES, box, child_model, minecraft_texture, ramp_colour,  # noqa: E402
                             recolour, save_texture, write_model)
from decor_common import noise  # noqa: E402

from PIL import Image, ImageDraw  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data"
MODID_DATA = DATA / MOD
LANG = ASSETS / "lang/en_us.json"

CASING = "%s:block/infrastructure/bronze_casing" % MOD
SHEET = "%s:block/bronze_sheet_block" % MOD
STEEL_CASING = "%s:block/steel_casing" % MOD
BT = "block/fluids2/x2"      # block textures / models dir
IT = "item/fluids2/x2"       # item textures dir


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def asset(path, data):
    write_json(ASSETS / path, data)


def mod(path):
    return "%s:%s" % (MOD, path)


def btex(name):
    return mod("%s/%s" % (BT, name))


# ---- Ids (must match the Java holders) ------------------------------------------------------------------------------

MOLDERS = ["injection_molder", "compressed_injection_molder", "parallel_injection_molder", "routed_injection_molder"]
MOLDER_MASTERS = ["parallel_injection_molder", "routed_injection_molder"]
MOLDER_LANES = ["parallel_injection_molder_lane", "routed_injection_molder_lane"]
MACHINES = MOLDERS + ["fiberglass_layup_table", "foam_sprayer"]
ITEMS = ["mould_gear", "mould_casing", "mould_bushing", "mould_housing", "nylon_gear", "nylon_bushing", "plastic_housing",
         "acrylic_sheet", "polystyrene_pellets", "polyester_cloth", "glass_fibre_mat", "fiberglass_sheet"]
MOULDS = ["mould_gear", "mould_casing", "mould_bushing", "mould_housing"]

# (full block id, slab, stairs, wall or None, texture name, translucent)
FAMILIES = [
    ("plaster_block", "plaster_slab", "plaster_stairs", "plaster_wall", "plaster", False),
    ("cement_block", "cement_slab", "cement_stairs", "cement_wall", "cement", False),
    ("whitewashed_stone", "whitewashed_stone_slab", "whitewashed_stone_stairs", None, "whitewashed_stone", False),
    ("whitewashed_cobblestone", "whitewashed_cobblestone_slab", "whitewashed_cobblestone_stairs", None,
     "whitewashed_cobblestone", False),
    ("whitewashed_stone_bricks", "whitewashed_stone_brick_slab", "whitewashed_stone_brick_stairs", None,
     "whitewashed_stone_bricks", False),
    ("whitewashed_bricks", "whitewashed_brick_slab", "whitewashed_brick_stairs", None, "whitewashed_bricks", False),
    ("fiberglass_block", "fiberglass_slab", "fiberglass_stairs", None, "fiberglass", True),
]
CUBES = ["epoxy_block", "epoxy_floor", "stabilised_road", "fireproofed_planks", "fireproofed_wool", "sealed_stone",
         "sealed_concrete"]
PILLARS = ["whitewashed_log", "fireproofed_log"]
DECOR = ([f[i] for f in FAMILIES for i in range(4) if f[i]] + CUBES + PILLARS + ["fiberglass_panel", "foam_insulation"])
WOODEN = ["fireproofed_planks", "fireproofed_log", "whitewashed_log"]
BLOCKS = MACHINES + DECOR


# ---- Textures -------------------------------------------------------------------------------------------------------

def pixels(fn, alpha=False):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = fn(x, y)
            px[x, y] = tuple(c) + ((255,) if len(c) == 3 else ())
    return img


def ramp(*colours):
    n = len(colours) - 1
    return [(i / n, c) for i, c in enumerate(colours)]


def lerp(a, b, f):
    return tuple(round(p + (q - p) * f) for p, q in zip(a, b))


def tint(img, rgb, amount):
    """Moves every opaque pixel toward `rgb` by `amount` (0..1), keeping detail and alpha."""
    out = img.convert("RGBA").copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            if p[3]:
                px[x, y] = lerp(p[:3], rgb, amount) + (p[3],)
    return out


def shade(img, rgb):
    """Multiplies every pixel by rgb/255."""
    out = img.convert("RGBA").copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            p = px[x, y]
            px[x, y] = tuple(min(255, round(p[i] * rgb[i] / 255)) for i in range(3)) + (p[3],)
    return out


STEEL_BLUE = [(0.0, (16, 30, 48)), (0.5, (60, 104, 140)), (1.0, (156, 200, 226))]
DARK = [(0.0, (14, 10, 8)), (0.5, (44, 30, 22)), (1.0, (86, 60, 40))]
ORANGE = [(0.0, (60, 24, 6)), (0.5, (196, 98, 24)), (1.0, (250, 180, 90))]
RED = [(0.0, (40, 10, 10)), (0.5, (140, 36, 32)), (1.0, (214, 96, 84))]
MAGENTA = [(0.0, (40, 10, 38)), (0.5, (136, 40, 130)), (1.0, (210, 100, 200))]
YELLOW_STEEL = [(0.0, (40, 36, 12)), (0.5, (170, 150, 50)), (1.0, (240, 226, 140))]
GREEN_FIBRE = [(0.0, (30, 60, 44)), (0.5, (120, 176, 140)), (1.0, (214, 240, 222))]
WASH = (246, 246, 240)


def block_textures():
    steel = Image.open(TEXTURES / "block/steel_casing.png").convert("RGBA")
    save_texture("%s/molder_inside" % BT, recolour(steel, DARK))
    save_texture("%s/molder_band" % BT, recolour(steel, ORANGE))
    save_texture("%s/molder_band_parallel" % BT, recolour(steel, RED))
    save_texture("%s/molder_band_routed" % BT, recolour(steel, MAGENTA))
    save_texture("%s/compressed_molder_body" % BT, recolour(steel, STEEL_BLUE))
    # Layup table top: a green woven mat.
    save_texture("%s/layup_top" % BT, pixels(lambda x, y: ramp_colour(GREEN_FIBRE, 0.35 + 0.4 * ((x + y) % 4 < 2) * ((x - y) % 4 < 2)
                                                                      + (noise(x, y, 3) - 0.5) * 0.25)))
    # Foam Sprayer: the Liquid Sprayer's textures in yellow steel.
    uses = TEXTURES / "block/fluid_expansion/uses"
    for n in ("side", "front"):
        save_texture("%s/foam_sprayer_%s" % (BT, n), recolour(Image.open(uses / ("sprayer_%s.png" % n)).convert("RGBA"),
                                                              YELLOW_STEEL))
    # Foam Insulation: soft (pale, bubbly) and hardened (tan, dense).
    soft = ramp((214, 200, 120), (240, 230, 170), (252, 248, 214))
    hard = ramp((150, 120, 70), (190, 160, 100), (222, 196, 138))
    save_texture("%s/foam_soft" % BT, pixels(lambda x, y: ramp_colour(
        soft, 0.55 + (noise(x, y, 5) - 0.5) * 0.4 + 0.3 * (noise(x // 2, y // 2, 6) > 0.7))))
    save_texture("%s/foam_hard" % BT, pixels(lambda x, y: ramp_colour(
        hard, 0.5 + (noise(x, y, 7) - 0.5) * 0.5 - 0.25 * (noise(x // 2, y // 2, 8) > 0.8))))
    # Plaster, Cement, Epoxy, Stabilised Road.
    plaster = ramp((196, 186, 170), (226, 218, 204), (246, 242, 232))
    save_texture("%s/plaster" % BT, pixels(lambda x, y: ramp_colour(
        plaster, 0.6 + (noise(x, y, 11) - 0.5) * 0.2 + (noise(x // 5, y, 12) - 0.5) * 0.25)))
    cement = ramp((84, 86, 90), (122, 124, 128), (160, 162, 166))
    save_texture("%s/cement" % BT, pixels(lambda x, y: ramp_colour(
        cement, 0.5 + (noise(x, y, 13) - 0.5) * 0.5 - 0.3 * (noise(x, y, 14) > 0.92))))
    epoxy = ramp((150, 82, 18), (212, 128, 36), (250, 186, 96))
    save_texture("%s/epoxy_block" % BT, pixels(lambda x, y: ramp_colour(
        epoxy, 0.55 + (noise(x, y, 15) - 0.5) * 0.15 + 0.25 * (abs((x + y) % 16 - 8) < 1))))
    floor = ramp((170, 140, 40), (222, 190, 70), (248, 228, 130))
    save_texture("%s/epoxy_floor" % BT, pixels(lambda x, y: ramp_colour(
        floor, 0.15 if x in (0, 15) or y in (0, 15) else 0.6 + (noise(x, y, 16) - 0.5) * 0.15 + 0.2 * (x + y in (9, 10)))))
    road = ramp((84, 66, 44), (128, 104, 72), (172, 146, 104))
    save_texture("%s/stabilised_road" % BT, pixels(lambda x, y: ramp_colour(
        road, 0.5 + (noise(x, y, 17) - 0.5) * 0.5 + 0.3 * (noise(x // 2, y // 2, 18) > 0.8))))
    # Whitewashed / sealed / fireproofed: vanilla textures treated.
    for name, src in (("stone", "stone"), ("cobblestone", "cobblestone"), ("stone_bricks", "stone_bricks"),
                      ("bricks", "bricks")):
        save_texture("%s/whitewashed_%s" % (BT, name), tint(minecraft_texture("block/" + src), WASH, 0.62))
    for end, src in (("side", "spruce_log"), ("top", "spruce_log_top")):
        save_texture("%s/whitewashed_log_%s" % (BT, end), tint(minecraft_texture("block/" + src), WASH, 0.55))
    save_texture("%s/fireproofed_planks" % BT, shade(tint(minecraft_texture("block/oak_planks"), (210, 90, 40), 0.35),
                                                    (255, 210, 190)))
    for end, src in (("side", "oak_log"), ("top", "oak_log_top")):
        save_texture("%s/fireproofed_log_%s" % (BT, end),
                     shade(tint(minecraft_texture("block/" + src), (210, 90, 40), 0.3), (255, 215, 195)))
    save_texture("%s/fireproofed_wool" % BT, shade(minecraft_texture("block/light_gray_wool"), (200, 190, 185)))
    save_texture("%s/sealed_stone" % BT, recolour(minecraft_texture("block/stone"), ramp((10, 12, 16), (40, 46, 56), (84, 94, 108))))
    save_texture("%s/sealed_concrete" % BT, recolour(minecraft_texture("block/gray_concrete"),
                                                     ramp((8, 10, 14), (34, 38, 46), (62, 68, 80))))
    # Fiberglass: pale green, translucent weave with a frame.
    def glass(x, y):
        edge = x in (0, 15) or y in (0, 15)
        weave = (x + y) % 4 < 1 or (x - y) % 4 == 0
        c = (150, 204, 168) if edge else (200, 236, 212) if weave else (176, 220, 190)
        return c + ((235,) if edge else (190,) if weave else (96,))
    save_texture("%s/fiberglass" % BT, pixels(glass))


# ---- Item textures (ImageDraw pixel art) ----------------------------------------------------------------------------

def canvas():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    return img, ImageDraw.Draw(img)


def gear(d, cx, cy, r, body, dark, hole=2):
    for dx, dy in ((0, -r - 1), (0, r + 1), (-r - 1, 0), (r + 1, 0), (-r + 1, -r + 1), (r - 1, -r + 1), (-r + 1, r - 1),
                   (r - 1, r - 1)):
        d.rectangle([cx + dx - 1, cy + dy - 1, cx + dx, cy + dy], fill=body)
    d.ellipse([cx - r, cy - r, cx + r - 1, cy + r - 1], fill=body, outline=dark)
    d.ellipse([cx - hole, cy - hole, cx + hole - 1, cy + hole - 1], fill=(0, 0, 0, 0), outline=dark)


def mould(kind):
    img, d = canvas()
    steel, edge, cav = (150, 160, 172), (84, 92, 104), (36, 40, 48)
    d.rectangle([1, 3, 14, 13], fill=steel, outline=edge)
    d.line([2, 4, 13, 4], fill=(210, 218, 228))
    d.rectangle([1, 12, 14, 13], fill=edge)
    if kind == "gear":
        gear(d, 7, 8, 3, cav, cav, 1)
    elif kind == "casing":
        d.rectangle([4, 6, 11, 11], outline=cav)
        d.rectangle([5, 7, 10, 10], outline=cav)
    elif kind == "bushing":
        d.ellipse([4, 5, 11, 12], fill=cav)
        d.ellipse([6, 7, 9, 10], fill=steel)
    else:
        d.rectangle([4, 6, 11, 11], fill=cav)
        d.rectangle([6, 7, 9, 9], fill=steel)
    # plastic stripe on the top edge (the Plastic Sheet in the recipe)
    d.line([2, 2, 13, 2], fill=(226, 230, 236))
    return img


def item_textures():
    cream, cream_d = (238, 232, 214), (170, 160, 136)
    save_texture("%s/mould_gear" % IT, mould("gear"))
    save_texture("%s/mould_casing" % IT, mould("casing"))
    save_texture("%s/mould_bushing" % IT, mould("bushing"))
    save_texture("%s/mould_housing" % IT, mould("housing"))
    img, d = canvas()
    gear(d, 8, 8, 4, cream, cream_d, 2)
    save_texture("%s/nylon_gear" % IT, img)
    img, d = canvas()
    d.ellipse([3, 3, 12, 12], fill=cream, outline=cream_d)
    d.ellipse([6, 6, 9, 9], fill=(0, 0, 0, 0), outline=cream_d)
    save_texture("%s/nylon_bushing" % IT, img)
    img, d = canvas()
    grey, grey_d = (132, 146, 164), (70, 82, 98)
    d.rectangle([2, 5, 13, 13], fill=grey, outline=grey_d)
    d.rectangle([2, 3, 13, 5], fill=(166, 180, 198), outline=grey_d)
    d.rectangle([4, 7, 6, 9], fill=grey_d)
    d.rectangle([9, 7, 11, 9], fill=grey_d)
    d.line([3, 11, 12, 11], fill=grey_d)
    save_texture("%s/plastic_housing" % IT, img)
    img, d = canvas()
    d.polygon([(2, 12), (6, 4), (14, 4), (10, 12)], fill=(176, 226, 240, 190), outline=(110, 170, 190, 230))
    d.line([6, 6, 4, 10], fill=(255, 255, 255, 230))
    save_texture("%s/acrylic_sheet" % IT, img)
    img, d = canvas()
    for x, y in ((4, 5), (9, 4), (12, 8), (6, 9), (10, 12), (3, 12), (7, 6)):
        d.ellipse([x - 1, y - 1, x + 1, y + 1], fill=(246, 246, 250), outline=(180, 184, 196))
    save_texture("%s/polystyrene_pellets" % IT, img)
    img, d = canvas()
    for y in range(4, 13):
        for x in range(2, 14):
            c = (88, 150, 160) if (x + y) % 2 else (116, 180, 190)
            d.point((x, y), fill=c)
    d.line([2, 12, 13, 12], fill=(60, 110, 120))
    d.line([2, 4, 13, 4], fill=(150, 210, 218))
    save_texture("%s/polyester_cloth" % IT, img)
    img, d = canvas()
    for i in range(-12, 16, 3):
        d.line([2 + i, 13, 13 + i, 2], fill=(236, 230, 196))
        d.line([2 - i, 13, 13 - i, 2], fill=(210, 204, 170))
    # clip to a rough square mat
    mask = Image.new("L", (16, 16), 0)
    ImageDraw.Draw(mask).rectangle([2, 2, 13, 13], fill=255)
    img.putalpha(Image.composite(img.getchannel("A"), Image.new("L", (16, 16), 0), mask))
    save_texture("%s/glass_fibre_mat" % IT, img)
    img, d = canvas()
    d.rectangle([2, 4, 13, 12], fill=(170, 214, 186), outline=(96, 150, 118))
    for x in range(3, 13, 2):
        d.line([x, 5, x, 11], fill=(204, 238, 216))
    d.line([2, 5, 13, 5], fill=(226, 248, 234))
    save_texture("%s/fiberglass_sheet" % IT, img)


# ---- Models + blockstates + loot ------------------------------------------------------------------------------------

def molder_model():
    """An injection press: plate, steel body with a clamp frame (open top for the shaft), a side barrel and a hopper."""
    walls = {"north": "#body", "east": "#body", "south": "#body", "west": "#body", "up": "#inside", "down": "#body"}
    e = [
        box([0, 0, 0], [16, 2, 16], "#rim", name="plate"),
        box([1, 2, 1], [15, 11, 15], walls, name="body"),
        box([0.5, 4, 0.5], [15.5, 6, 15.5], "#band", name="hoop"),
        box([0, 11, 0], [16, 13, 2], "#rim", name="rim_n"),
        box([0, 11, 14], [16, 13, 16], "#rim", name="rim_s"),
        box([0, 11, 2], [2, 13, 14], "#rim", name="rim_w"),
        box([14, 11, 2], [16, 13, 14], "#rim", name="rim_e"),
        box([15, 5, 6], [18, 8, 10], "#band", name="barrel"),
        box([-2, 7, 5], [1, 13, 11], "#band", name="hopper"),
    ]
    return {"parent": "minecraft:block/block",
            "textures": {"body": STEEL_CASING, "rim": mod("block/steel_sheet_block"), "band": btex("molder_band"),
                         "inside": btex("molder_inside"), "particle": STEEL_CASING},
            "elements": e}


def layup_model():
    """A low table with a woven mat top, bronze legs and a roller frame (the shaft turns the roller)."""
    e = [box([0, 0, 0], [3, 8, 3], "#leg", name="leg_a"), box([13, 0, 0], [16, 8, 3], "#leg", name="leg_b"),
         box([0, 0, 13], [3, 8, 16], "#leg", name="leg_c"), box([13, 0, 13], [16, 8, 16], "#leg", name="leg_d"),
         box([0, 8, 0], [16, 10, 16], {"north": "#rim", "east": "#rim", "south": "#rim", "west": "#rim", "up": "#top",
                                       "down": "#rim"}, name="top"),
         box([0, 10, 6], [2, 14, 10], "#rim", name="post_w"), box([14, 10, 6], [16, 14, 10], "#rim", name="post_e"),
         box([2, 12, 7], [14, 14, 9], "#leg", name="roller")]
    return {"parent": "minecraft:block/block",
            "textures": {"leg": CASING, "rim": SHEET, "top": btex("layup_top"), "particle": CASING}, "elements": e}


def models():
    base = "%s/injection_molder" % BT
    write_model(base, molder_model())
    write_model("%s/compressed_injection_molder" % BT, child_model(mod(base), {
        "body": btex("compressed_molder_body"), "particle": btex("compressed_molder_body")}))
    for tier in ("parallel", "routed"):
        band = btex("molder_band_%s" % tier)
        write_model("%s/%s_injection_molder" % (BT, tier), child_model(mod(base), {"band": band, "rim": band}))
    write_model("%s/fiberglass_layup_table" % BT, layup_model())
    write_model("%s/foam_sprayer" % BT, child_model(mod("block/fluid_expansion/uses/liquid_sprayer"), {
        "side": btex("foam_sprayer_side"), "front": btex("foam_sprayer_front"), "back": btex("foam_sprayer_side"),
        "particle": btex("foam_sprayer_side")}))
    # Foam Insulation: soft and hardened cubes.
    write_model("%s/foam_insulation_soft" % BT, {"parent": "minecraft:block/cube_all", "textures": {"all": btex("foam_soft")}})
    write_model("%s/foam_insulation" % BT, {"parent": "minecraft:block/cube_all", "textures": {"all": btex("foam_hard")}})


def state(bid, obj):
    asset("blockstates/%s.json" % bid, obj)


def item_model(bid, model):
    asset("models/item/%s.json" % bid, {"parent": model})


def loot(block_id, slab=False):
    entry = {"type": "minecraft:item", "name": mod(block_id)}
    if slab:
        entry["functions"] = [
            {"function": "minecraft:set_count", "count": 2.0, "add": False, "conditions": [{
                "condition": "minecraft:block_state_property", "block": mod(block_id), "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
    write_json(MODID_DATA / ("loot_table/blocks/%s.json" % block_id), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": mod("blocks/%s" % block_id)})


def machine_states():
    for b in MOLDERS + ["fiberglass_layup_table"]:
        model = mod("%s/%s" % (BT, b))
        if b in MOLDER_MASTERS:
            states = {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}
        else:
            states = {"": {"model": model}}
        state(b, {"variants": states})
        item_model(b, model)
        loot(b)
    for lane in MOLDER_LANES:
        model = mod("%s/%s" % (BT, lane[:-len("_lane")]))
        states = {}
        for axis, extra in (("x", {}), ("z", {"y": 90})):
            for positive in ("true", "false"):
                states["axis=%s,positive=%s" % (axis, positive)] = {"model": model, **extra}
        state(lane, {"variants": states})
    # Foam Sprayer: the Liquid Sprayer's facing rotations with our model.
    src = json.loads((ASSETS / "blockstates/liquid_sprayer.json").read_text())
    model = mod("%s/foam_sprayer" % BT)
    out = {}
    for k, v in src["variants"].items():
        out[k] = {**v, "model": model}
    state("foam_sprayer", {"variants": out})
    item_model("foam_sprayer", model)
    loot("foam_sprayer")
    state("foam_insulation", {"variants": {"hardened=false": {"model": mod("%s/foam_insulation_soft" % BT)},
                                           "hardened=true": {"model": mod("%s/foam_insulation" % BT)}}})
    item_model("foam_insulation", mod("%s/foam_insulation" % BT))
    loot("foam_insulation")


def item_assets():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated",
                                          "textures": {"layer0": mod("%s/%s" % (IT, i))}})


# ---- Decor models + blockstates -------------------------------------------------------------------------------------

def m(name):
    return mod("%s/%s" % (BT, name))


def extra(translucent):
    return {"render_type": "minecraft:translucent"} if translucent else {}


def cube_family(full, slab, stairs, wall, tex, translucent):
    t = btex(tex)
    side = {"bottom": t, "top": t, "side": t}
    write_model("%s/%s" % (BT, full), {"parent": "minecraft:block/cube_all", "textures": {"all": t}, **extra(translucent)})
    state(full, {"variants": {"": {"model": m(full)}}})
    item_model(full, m(full))
    loot(full)
    # slab
    write_model("%s/%s" % (BT, slab), {"parent": "minecraft:block/slab", "textures": side, **extra(translucent)})
    write_model("%s/%s_top" % (BT, slab), {"parent": "minecraft:block/slab_top", "textures": side, **extra(translucent)})
    state(slab, {"variants": {"type=bottom": {"model": m(slab)}, "type=top": {"model": m(slab + "_top")},
                              "type=double": {"model": m(full)}}})
    item_model(slab, m(slab))
    loot(slab, slab=True)
    # stairs
    for n, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        write_model("%s/%s%s" % (BT, stairs, n), {"parent": "minecraft:block/" + parent, "textures": side,
                                                    **extra(translucent)})
    variants = {}
    for facing, y in (("east", 0), ("south", 90), ("west", 180), ("north", 270)):
        for half, xrot in (("bottom", 0), ("top", 180)):
            for shape in ("straight", "outer_right", "outer_left", "inner_right", "inner_left"):
                kind = {"straight": "", "outer_right": "_outer", "outer_left": "_outer", "inner_right": "_inner",
                        "inner_left": "_inner"}[shape]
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
                variants["facing=%s,half=%s,shape=%s" % (facing, half, shape)] = v
    state(stairs, {"variants": variants})
    item_model(stairs, m(stairs))
    loot(stairs)
    if wall:
        wt = {"wall": t}
        for n, parent in (("post", "template_wall_post"), ("side", "template_wall_side"),
                          ("side_tall", "template_wall_side_tall")):
            write_model("%s/%s_%s" % (BT, wall, n), {"parent": "minecraft:block/" + parent, "textures": wt})
        write_model("%s/%s_inventory" % (BT, wall), {"parent": "minecraft:block/wall_inventory", "textures": wt})
        parts = [{"when": {"up": "true"}, "apply": {"model": m(wall + "_post")}}]
        for dirn, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            for h, suffix in (("low", "side"), ("tall", "side_tall")):
                apply = {"model": m("%s_%s" % (wall, suffix)), "uvlock": True}
                if y:
                    apply["y"] = y
                parts.append({"when": {dirn: h}, "apply": apply})
        state(wall, {"multipart": parts})
        item_model(wall, m(wall + "_inventory"))
        loot(wall)


def cube_block(bid, tex=None):
    write_model("%s/%s" % (BT, bid), {"parent": "minecraft:block/cube_all", "textures": {"all": btex(tex or bid)}})
    state(bid, {"variants": {"": {"model": m(bid)}}})
    item_model(bid, m(bid))
    loot(bid)


def pillar_block(bid):
    write_model("%s/%s" % (BT, bid), {"parent": "minecraft:block/cube_column",
                                      "textures": {"end": btex(bid + "_top"), "side": btex(bid + "_side")}})
    state(bid, {"variants": {"axis=y": {"model": m(bid)}, "axis=z": {"model": m(bid), "x": 90},
                             "axis=x": {"model": m(bid), "x": 90, "y": 90}}})
    item_model(bid, m(bid))
    loot(bid)


def pane_block():
    t = btex("fiberglass")
    tex = {"pane": t, "edge": t, "particle": t}
    for n in ("post", "side", "side_alt", "noside", "noside_alt"):
        write_model("%s/fiberglass_panel_%s" % (BT, n), {"parent": "minecraft:block/template_glass_pane_" + n,
                                                          "textures": tex, **extra(True)})

    def part(when, model, y=0):
        apply = {"model": m("fiberglass_panel_" + model)}
        if y:
            apply["y"] = y
        out = {"apply": apply}
        if when:
            out["when"] = when
        return out
    state("fiberglass_panel", {"multipart": [
        part(None, "post"), part({"north": "true"}, "side"), part({"east": "true"}, "side", 90),
        part({"south": "true"}, "side_alt"), part({"west": "true"}, "side_alt", 90),
        part({"north": "false"}, "noside"), part({"east": "false"}, "noside_alt"),
        part({"south": "false"}, "noside_alt", 90), part({"west": "false"}, "noside", 270)]})
    asset("models/item/fiberglass_panel.json", {"parent": "minecraft:item/generated", "textures": {"layer0": t}})
    loot("fiberglass_panel")


def decor():
    for full, slab, stairs, wall, tex, translucent in FAMILIES:
        cube_family(full, slab, stairs, wall, tex, translucent)
    for b, tex in (("epoxy_block", None), ("epoxy_floor", None), ("stabilised_road", None),
                   ("fireproofed_planks", None), ("fireproofed_wool", None), ("sealed_stone", None),
                   ("sealed_concrete", None)):
        cube_block(b, tex)
    for b in PILLARS:
        pillar_block(b)
    pane_block()


# ---- Crafting + stonecutting recipes --------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


STEEL_PLATES = tag(mod("gated/plates/steel"))
BRONZE_PLATES = tag(mod("gated/plates/bronze"))
THERMAL = item(mod("thermal_mechanism"))
CHEMICAL = item(mod("chemical_mechanism"))


def shaped(result, pattern, key, count=1, category="misc"):
    return {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern, "key": key,
            "result": {"count": count, "id": mod(result)}}


def shapeless(result, ingredients, count=1, category="misc"):
    return {"type": "minecraft:crafting_shapeless", "category": category, "ingredients": ingredients,
            "result": {"count": count, "id": mod(result)}}


def crafting():
    out = {
        "injection_molder": shaped("injection_molder", ["SMS", "PHP", "SCS"], {
            "S": STEEL_PLATES, "M": CHEMICAL, "P": item("create:fluid_pipe"), "H": item("create:mechanical_press"),
            "C": item(mod("steel_casing"))}),
        "compressed_injection_molder": shaped("compressed_injection_molder", ["TST", "SXS", "RSR"], {
            "T": THERMAL, "S": item(mod("steel_sheet_block")), "X": item(mod("injection_molder")),
            "R": tag(mod("gated/bolts/steel"))}),
        "parallel_injection_molder": shaped("parallel_injection_molder", ["HHH", "SMS", " C "], {
            "H": item(mod("injection_molder")), "M": item(mod("parallel_mechanism")), "S": STEEL_PLATES,
            "C": item(mod("steel_casing"))}),
        "routed_injection_molder": shapeless("routed_injection_molder", [
            item(mod("parallel_injection_molder")), item(mod("logistics_node")), item(mod("logistics_mechanism"))]),
        "fiberglass_layup_table": shaped("fiberglass_layup_table", ["SMS", "RTR", "S S"], {
            "S": BRONZE_PLATES, "M": THERMAL, "R": item("create:shaft"), "T": item("minecraft:white_carpet")}),
        "foam_sprayer": shaped("foam_sprayer", ["SMS", "PXP", "S S"], {
            "S": STEEL_PLATES, "M": CHEMICAL, "P": item("create:fluid_pipe"), "X": item(mod("liquid_sprayer"))}),
        "glass_fibre_mat": shapeless("glass_fibre_mat", [item(mod("slag_wool")), item("minecraft:glass_pane")], 2),
        "plaster_block": shaped("plaster_block", ["GS", "SG"], {"G": item(mod("gypsum")), "S": item("minecraft:sand")}, 4,
                                "building"),
        "cement_block": shaped("cement_block", ["CS", "SC"], {"C": item(mod("cement")), "S": item("minecraft:sand")}, 4,
                               "building"),
        "fiberglass_block": shaped("fiberglass_block", ["SS", "SS"], {"S": item(mod("fiberglass_sheet"))}, 2, "building"),
        "fiberglass_panel": shaped("fiberglass_panel", ["###", "###"], {"#": item(mod("fiberglass_block"))}, 16, "building"),
    }
    for mould, centre in (("mould_gear", "create:cogwheel"), ("mould_casing", "create:andesite_casing"),
                          ("mould_bushing", "create:shaft"), ("mould_housing", "create:copper_casing")):
        out[mould] = shaped(mould, ["PSP", "SXS", "PSP"], {
            "P": item(mod("plastic_sheet")), "S": STEEL_PLATES, "X": item(centre)})
    for full, slab, stairs, wall, _tex, _tr in FAMILIES:
        out[slab] = shaped(slab, ["###"], {"#": item(mod(full))}, 6, "building")
        out[stairs] = shaped(stairs, ["#  ", "## ", "###"], {"#": item(mod(full))}, 4, "building")
        if wall:
            out[wall] = shaped(wall, ["###", "###"], {"#": item(mod(full))}, 6, "building")
    for name, recipe in out.items():
        write_json(MODID_DATA / ("recipe/crafting/fluids2/x2/%s.json" % name), recipe)
    for full, slab, stairs, wall, _tex, _tr in FAMILIES:
        for res, count, ident in ((slab, 2, "slab"), (stairs, 1, "stairs"), (wall, 1, "wall")):
            if res:
                write_json(MODID_DATA / ("recipe/stonecutting/fluids2/x2/%s_from_%s.json" % (res, full)), {
                    "type": "minecraft:stonecutting", "ingredient": item(mod(full)),
                    "result": {"count": count, "id": mod(res)}})
    write_json(MODID_DATA / "recipe/stonecutting/fluids2/x2/epoxy_floor_from_epoxy_block.json", {
        "type": "minecraft:stonecutting", "ingredient": item(mod("epoxy_block")),
        "result": {"count": 1, "id": mod("epoxy_floor")}})


# ---- Machine recipes ------------------------------------------------------------------------------------------------

def fluid_in(fluid, amount):
    return {"type": "neoforge:single", "fluid": mod(fluid), "amount": amount}


# name, processing_time (ticks at 64 RPM), ingredients, results
MOLDING = [
    ("nylon_gear", 200, [fluid_in("nylon_melt", 250), item(mod("mould_gear"))], [{"id": mod("nylon_gear"), "count": 1}]),
    ("nylon_bushing", 200, [fluid_in("nylon_melt", 250), item(mod("mould_bushing"))],
     [{"id": mod("nylon_bushing"), "count": 2}]),
    ("plastic_housing", 300, [fluid_in("polyethylene_melt", 500), item(mod("mould_housing"))],
     [{"id": mod("plastic_housing"), "count": 1}]),
    ("plastic_housing_from_pvc", 300, [fluid_in("pvc_melt", 500), item(mod("mould_housing"))],
     [{"id": mod("plastic_housing"), "count": 1}]),
    ("acrylic_sheet", 300, [fluid_in("polystyrene_melt", 500), item(mod("mould_casing"))],
     [{"id": mod("acrylic_sheet"), "count": 2}]),
    ("polystyrene_pellets", 150, [fluid_in("polystyrene_melt", 250), item(mod("mould_bushing"))],
     [{"id": mod("polystyrene_pellets"), "count": 2}]),
    ("polyester_cloth", 200, [fluid_in("polyester_melt", 250), item(mod("mould_casing"))],
     [{"id": mod("polyester_cloth"), "count": 2}]),
    ("pvc_pipe", 200, [fluid_in("pvc_melt", 250), item(mod("mould_bushing"))], [{"id": mod("pvc_pipe"), "count": 2}]),
    ("rubber_gasket", 150, [fluid_in("pvc_melt", 250), item(mod("mould_casing"))],
     [{"id": mod("rubber_gasket"), "count": 1}]),
]
LAYUP = [
    ("fiberglass_sheet", 300, [item(mod("glass_fibre_mat")), fluid_in("epoxy_resin", 250), fluid_in("epoxy_hardener", 100)],
     [{"id": mod("fiberglass_sheet"), "count": 2}]),
]


def machine_recipes():
    for kind, table in (("injection_molding", MOLDING), ("layup", LAYUP)):
        for name, time, ing, res in table:
            write_json(MODID_DATA / ("recipe/%s/fluids2/%s.json" % (kind, name)), {
                "type": mod(kind), "processing_time": time, "ingredients": ing, "results": res})


# ---- Tags -----------------------------------------------------------------------------------------------------------

def append_tag(path, entries):
    data = json.loads(path.read_text(encoding="utf-8")) if path.exists() else {"values": []}
    for e in entries:
        if e not in data["values"]:
            data["values"].append(e)
    write_json(path, data)


def tags():
    write_json(MODID_DATA / "tags/item/moulds.json", {"values": [mod(i) for i in MOULDS]})
    write_json(DATA / "c/tags/item/plates/fiberglass.json", {"values": [mod("fiberglass_sheet")]})
    append_tag(DATA / "c/tags/item/plates.json", ["#c:plates/fiberglass"])
    write_json(MODID_DATA / "tags/block/epoxy_floor_targets.json", {"values": [
        mod("steel_plating"), "minecraft:smooth_stone", "minecraft:polished_andesite", "minecraft:polished_deepslate"]})
    pick = [b for b in BLOCKS if b not in WOODEN and b not in ("fireproofed_wool", "foam_insulation")]
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in pick + MOLDER_LANES])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(b) for b in WOODEN])
    append_tag(DATA / "create/tags/block/non_movable.json", [mod(b) for b in MOLDER_MASTERS + MOLDER_LANES])
    for kind, idx in (("slabs", 1), ("stairs", 2), ("walls", 3)):
        ids = [mod(f[idx]) for f in FAMILIES if f[idx]]
        append_tag(DATA / ("minecraft/tags/block/%s.json" % kind), ids)
        append_tag(DATA / ("minecraft/tags/item/%s.json" % kind), ids)


# ---- Lang (one contiguous appended block, keys that are missing) ----------------------------------------------------

def title(i):
    return " ".join(w.capitalize() for w in i.split("_"))


NAMES = {
    "injection_molder": "Injection Molder", "compressed_injection_molder": "Compressed Injection Molder",
    "parallel_injection_molder": "Parallel Injection Molder", "routed_injection_molder": "Routed Injection Molder",
    "parallel_injection_molder_lane": "Parallel Injection Molder Lane",
    "routed_injection_molder_lane": "Routed Injection Molder Lane",
    "fiberglass_layup_table": "Fiberglass Layup Table", "foam_sprayer": "Foam Sprayer",
    "foam_insulation": "Foam Insulation", "plaster_block": "Plaster Block", "cement_block": "Cement Block",
    "whitewashed_stone_slab": "Whitewashed Stone Slab", "whitewashed_stone_stairs": "Whitewashed Stone Stairs",
    "whitewashed_stone_brick_slab": "Whitewashed Stone Brick Slab",
    "whitewashed_stone_brick_stairs": "Whitewashed Stone Brick Stairs",
    "whitewashed_brick_slab": "Whitewashed Brick Slab", "whitewashed_brick_stairs": "Whitewashed Brick Stairs",
    "whitewashed_stone_bricks": "Whitewashed Stone Bricks", "whitewashed_bricks": "Whitewashed Bricks",
}


def lang_entries():
    L = {}
    for b in BLOCKS + MOLDER_LANES:
        L["block.%s.%s" % (MOD, b)] = NAMES.get(b, title(b))
    for i in ITEMS:
        L["item.%s.%s" % (MOD, i)] = NAMES.get(i, title(i))

    def tip(b, summary, *pairs):
        k = "block.%s.%s.tooltip." % (MOD, b)
        L[k + "summary"] = summary
        for n, (cond, beh) in enumerate(pairs, 1):
            L[k + "condition%d" % n] = cond
            L[k + "behaviour%d" % n] = beh

    tip("injection_molder",
        "Presses _plastic melts_ into a _mould_ to make gears, bushings, housings, sheets, cloth and pellets. The mould is not used up.",
        ("When powered from the side", "needs at least _16 RPM_; 2 input tanks of 4 buckets and 1 output tank; no heat."),
        ("When fed items", "a mould in the item slots picks the shape: gear, casing, bushing or housing."))
    tip("compressed_injection_molder", "An Injection Molder with _4x the tanks_ and _4x the speed_.",
        ("When powered", "uses 8 times the stress of the plain Molder."))
    tip("parallel_injection_molder", "An _Injection Molder row_: place Lanes beside it to run several recipes at once.",
        ("When powered", "uses 3 times the stress per Lane."))
    tip("routed_injection_molder", "A Parallel Injection Molder with _logistics routing_ to ordered Lanes.",
        ("When powered", "uses 1.5 times the Parallel stress."))
    tip("fiberglass_layup_table",
        "Lays _Glass Fibre Mats_ with _Epoxy Resin_ and _Epoxy Hardener_ into stiff Fiberglass Sheets.",
        ("When powered", "needs a shaft turning at 16 RPM or more; no heat is needed."))
    tip("foam_sprayer",
        "Sprays up to _6 air blocks_ in a line with _Foam Insulation_ that hardens after 10 seconds. Works on _contraptions_.",
        ("When filled with PU Foam Mix", "uses 50 mB per block, one spray every 2 seconds."))
    tip("foam_insulation", "Soft foam you can walk through; it hardens after _10 seconds_ into a solid block.")
    L["createevenmorerecipes.recipe.injection_molding"] = "Injection Molding"
    L["createevenmorerecipes.recipe.layup"] = "Fibreglass Layup"
    L["createevenmorerecipes.jei.molding.mould_kept"] = "The mould is not used up"
    info = "createevenmorerecipes.info.fluids2."
    L[info + "injection_molder"] = ("Fluid + a mould item -> a shaped item, 10 to 15 s at 64 RPM. Moulds (Plastic Sheet + Steel "
                                    "Plates around a Cogwheel, Andesite Casing, Shaft or Copper Casing) are kept. Needs 16 RPM.")
    L[info + "compressed_injection_molder"] = "An Injection Molder with 4x the tank sizes and 4x the speed, 8x the stress."
    L[info + "parallel_injection_molder"] = "A Molder master with Lanes beside it; every Lane molds its own recipe. 3x stress."
    L[info + "routed_injection_molder"] = "A Parallel Molder whose Lanes are fed in order by logistics. 1.5x the Parallel stress."
    L[info + "fiberglass_layup_table"] = ("Glass Fibre Mat + Epoxy Resin 250 + Epoxy Hardener 100 -> 2 Fiberglass Sheets, 15 s at "
                                          "64 RPM. 6 SU per RPM, needs 16 RPM.")
    L[info + "foam_sprayer"] = ("PU Foam Mix, 50 mB per block, fills up to 6 air blocks in front of it with Foam Insulation every "
                                "2 s (4000 mB tank). Foam hardens after 10 s. Works on contraptions.")
    L[info + "foam_insulation"] = "Passable while soft; hardens after 200 ticks into a solid block."
    L[info + "sprayer_modes"] = ("Liquid Sprayer modes: Plaster 250 mB -> Plaster Block, Cement Slurry 250 -> Cement Block, "
                                 "Whitewash 50 -> Whitewashed stone, bricks and logs, Fireproofing Compound 50 -> Fireproofed "
                                 "planks, logs and wool, Waterproof Sealant 50 -> Sealed stone and concrete, Dust Suppressant 50 "
                                 "-> settles dust, Epoxy Resin 250 -> Epoxy Floor on steel plating, smooth stone or polished stone.")
    return L


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in lang_entries().items():
        data.setdefault(k, v)
    write_json(LANG, data)


def main():
    block_textures()
    item_textures()
    models()
    machine_states()
    item_assets()
    decor()
    crafting()
    machine_recipes()
    tags()
    lang()
    print("X2 Polymers: %d blocks, %d items, %d molding, %d layup recipes"
          % (len(BLOCKS), len(ITEMS), len(MOLDING), len(LAYUP)))


if __name__ == "__main__":
    main()
