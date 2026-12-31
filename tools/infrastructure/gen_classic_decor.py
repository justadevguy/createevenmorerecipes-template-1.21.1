#!/usr/bin/env python3
"""Generates Infrastructure stage I9 (Classic Decor: Bronze and Cast Iron): textures, models, blockstates, item
models, loot tables and recipes.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_classic_decor.py [path/to/minecraft_client.jar]

Owns (a rerun leaves git status clean):
  textures/block/infrastructure/{riveted_bronze_plating,bronze_*,cast_iron_checker_plate,cast_iron_*}.png
  textures/item/infrastructure/{bronze,cast_iron}_{chain,door}.png
  models/block/infrastructure/*, models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json (23 blocks)
  recipe/crafting/infrastructure/decor/classic/, recipe/stonecutting/infrastructure/decor/classic/

Palettes: Bronze #5D330F > #754112 > #A45916 > #D6945A > #D5B08F; Cast Iron graphite #1E1F22 > #3B3D42 > #55585E >
#7A7E86. Chains, the vanilla blockstates of stairs / walls / doors / trapdoors / panes and the vanilla chain textures
come from the Minecraft client jar (recoloured / copied with our model names), so the jar must match 1.21.1.
"""

import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "foundry"))
import gen_material_textures as gm  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
TEX = gm.TEX
MOD = "createevenmorerecipes"

BRONZE = gm.evenly("#5D330F", "#754112", "#A45916", "#D6945A", "#D5B08F")
GRAPHITE = gm.GRAPHITE
LAMP = gm.evenly("#C98A1E", "#F2B63A", "#FFE27A", "#FFF5C2")
LAMP_OFF = gm.evenly("#2A221A", "#3C3126", "#54463A")
ramp_colour, noise, blank, put = gm.ramp_colour, gm.noise, gm.blank, gm.put

TIERS = {"bronze": BRONZE, "cast_iron": GRAPHITE}
PLATING = {"bronze": "riveted_bronze_plating", "cast_iron": "cast_iron_checker_plate"}


def save_tex(img, rel):
    path = TEX / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def asset(rel, obj):
    write_json(ASSETS / rel, obj)


def tex(name):
    return "%s:block/infrastructure/%s" % (MOD, name)


def mdl(name):
    return "%s:block/infrastructure/%s" % (MOD, name)


# ---------------------------------------------------------------------------------------------------------------
# Textures
# ---------------------------------------------------------------------------------------------------------------

def rivet(px, x, y, ramp, size=2):
    """A domed rivet: lit top-left, shadowed bottom-right."""
    if size == 1:
        put(px, x, y, ramp_colour(ramp, 0.95))
        return
    put(px, x, y, ramp_colour(ramp, 0.98))
    put(px, x + 1, y, ramp_colour(ramp, 0.72))
    put(px, x, y + 1, ramp_colour(ramp, 0.72))
    put(px, x + 1, y + 1, ramp_colour(ramp, 0.12))


def panel(ramp, salt, base=0.45):
    """A bevelled square plate: lit top / left edge, dark bottom / right edge, a little grain."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = base + (noise(x, y, salt) - 0.5) * 0.1
            if x == 0 or y == 0:
                t = 0.74
            elif x == 15 or y == 15:
                t = 0.08
            elif x == 1 or y == 1:
                t += 0.1
            elif x == 14 or y == 14:
                t -= 0.1
            put(px, x, y, ramp_colour(ramp, t))
    return img


def plating_bronze():
    img = panel(BRONZE, 101)
    px = img.load()
    for i in range(1, 15):          # cross seams between four plates
        for (x, y) in ((7, i), (i, 7)):
            put(px, x, y, ramp_colour(BRONZE, 0.12))
        for (x, y) in ((8, i), (i, 8)):
            put(px, x, y, ramp_colour(BRONZE, 0.62))
    for (x, y) in ((2, 2), (12, 2), (2, 12), (12, 12), (5, 5), (9, 5), (5, 9), (9, 9)):
        rivet(px, x, y, BRONZE)
    return img


def checker_plate():
    """A raised diamond tread: 8 px diamonds, lit on the upper-left slopes, in a bevelled frame."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            u, v = x % 8 - 3.5, y % 8 - 3.5
            d = abs(u) + abs(v)
            t = 0.3 + (noise(x, y, 111) - 0.5) * 0.08
            if d <= 3.1:
                t = 0.78 if (u + v) < 0 else 0.55
                if d < 1.2:
                    t = 0.68
            elif d <= 4.1:
                t = 0.14
            if x == 0 or y == 0:
                t = 0.8
            elif x == 15 or y == 15:
                t = 0.06
            put(px, x, y, ramp_colour(GRAPHITE, t))
    return img


def bars(ramp, salt):
    """Two bars (columns 7 lit, 8 shadow) with collars; the vanilla models only show these columns."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in (7, 8):
            t = (0.62 if x == 7 else 0.28) + (noise(x, y, salt) - 0.5) * 0.14
            if y in (3, 12):
                t += 0.24
            if y in (0, 15):
                t -= 0.12
            put(px, x, y, ramp_colour(ramp, t))
    for y in (3, 12):                # a collar one px wider at each band
        put(px, 6, y, ramp_colour(ramp, 0.8))
        put(px, 9, y, ramp_colour(ramp, 0.15))
    return img


def door_half(ramp, salt, top):
    """A plated door half: bevelled frame, a centre seam, rivets; the top half has a dark vision slit, the bottom a
    kick plate and the handle."""
    img = panel(ramp, salt, 0.44)
    px = img.load()
    for y in range(1, 15):
        put(px, 7, y, ramp_colour(ramp, 0.1))
        put(px, 8, y, ramp_colour(ramp, 0.62))
    if top:
        for y in range(4, 8):        # vision slit
            for x in range(3, 13):
                if x in (7, 8):
                    continue
                edge = x in (3, 12) or y in (4, 7)
                put(px, x, y, ramp_colour(ramp, 0.35 if edge else 0.03))
        for (x, y) in ((2, 10), (12, 10), (2, 13)):
            rivet(px, x, y, ramp)
        rivet(px, 12, 13, ramp)
    else:
        for y in range(9, 15):       # kick plate
            for x in range(2, 14):
                if x in (7, 8):
                    continue
                put(px, x, y, ramp_colour(ramp, 0.62 if y == 9 else 0.3 if y == 14 else 0.5))
        for (x, y) in ((2, 2), (12, 2), (2, 11), (12, 11)):
            rivet(px, x, y, ramp)
        put(px, 11, 4, ramp_colour(ramp, 0.9))      # handle
        put(px, 12, 4, ramp_colour(ramp, 0.9))
        put(px, 11, 5, ramp_colour(ramp, 0.4))
        put(px, 12, 5, ramp_colour(ramp, 0.15))
    return img


def door_item(ramp, salt):
    """The door icon: a plated slab with a slit window and a handle, on transparency."""
    img = blank()
    px = img.load()
    for y in range(1, 15):
        for x in range(4, 12):
            t = 0.46 + (noise(x, y, salt) - 0.5) * 0.1
            if x == 4 or y == 1:
                t = 0.78
            elif x == 11 or y == 14:
                t = 0.08
            elif y in (7, 8):
                t = 0.15 if y == 7 else 0.6
            put(px, x, y, ramp_colour(ramp, t))
    for x in range(6, 10):
        put(px, x, 3, ramp_colour(ramp, 0.1))
        put(px, x, 4, ramp_colour(ramp, 0.03))
        put(px, x, 5, ramp_colour(ramp, 0.4))
    put(px, 9, 9, ramp_colour(ramp, 0.95))
    put(px, 9, 10, ramp_colour(ramp, 0.3))
    put(px, 6, 12, ramp_colour(ramp, 0.9))
    return img


def trapdoor(ramp, salt):
    """A strapped hatch: frame, two cross straps with rivets, a dark gap grid between them, hinge plates on one edge."""
    img = panel(ramp, salt, 0.4)
    px = img.load()
    for y in range(1, 15):
        for x in range(1, 15):
            if y in (4, 5, 10, 11):
                t = 0.7 if y in (4, 10) else 0.3
                put(px, x, y, ramp_colour(ramp, t))
            elif (x + y) % 4 == 0:
                put(px, x, y, ramp_colour(ramp, 0.2))
    for (x, y) in ((2, 4), (13, 4), (2, 10), (13, 10)):
        rivet(px, x, y, ramp, 1)
    for y in range(1, 15):           # hinge side
        put(px, 14, y, ramp_colour(ramp, 0.55))
    return img


def metal_panel(ramp, salt):
    """Plain bevelled metal with a lighter mid band (lamp frames, brackets, bench ends)."""
    img = panel(ramp, salt, 0.46)
    px = img.load()
    for x in range(1, 15):
        put(px, x, 7, ramp_colour(ramp, 0.66))
        put(px, x, 8, ramp_colour(ramp, 0.24))
    for (x, y) in ((2, 2), (12, 2), (2, 12), (12, 12)):
        rivet(px, x, y, ramp)
    return img


def lamp_glow(on):
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 7.5
            n = (noise(x, y, 141) - 0.5) * 0.08
            if on:
                t = 1.0 - d * 0.75 + n
                if x in (7, 8) or y in (7, 8):
                    t -= 0.22
                put(px, x, y, ramp_colour(LAMP, t))
            else:
                t = 0.7 - d * 0.5 + n
                if x in (7, 8) or y in (7, 8):
                    t -= 0.25
                put(px, x, y, ramp_colour(LAMP_OFF, t))
    return img


def pillar_bronze():
    """A smooth round column (shading across the visible columns 4-11) with riveted rings."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            u = (x - 4) / 8.0
            t = 0.86 - 0.7 * min(1.0, max(0.0, u)) + (noise(x, y, 151) - 0.5) * 0.08
            if y in (0, 15):
                t -= 0.25
            elif y in (1, 8):
                t += 0.14
            elif y in (7, 14):
                t -= 0.14
            put(px, x, y, ramp_colour(BRONZE, t))
    for x in (5, 8, 10):
        for y in (3, 11):
            put(px, x, y, ramp_colour(BRONZE, 0.95))
            put(px, x + 1 if x < 10 else x, y + 1, ramp_colour(BRONZE, 0.1))
    return img


def pillar_cast():
    """A fluted column: two 4 px flutes across the visible columns 4-11, a light edge and a dark groove each."""
    img = blank()
    px = img.load()
    shade = (0.16, 0.78, 0.6, 0.34)
    for y in range(16):
        for x in range(16):
            t = shade[(x - 4) % 4] + (noise(x, y, 161) - 0.5) * 0.08
            if y in (0, 15):
                t -= 0.2
            put(px, x, y, ramp_colour(GRAPHITE, t))
    return img


def pillar_cap(ramp, salt):
    """Capital / base mouldings: rows 0-3 and 13-15 carry ridges, the rest is plain plate."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.46 + (noise(x, y, salt) - 0.5) * 0.1
            if y in (0, 13):
                t = 0.8
            elif y in (3, 15):
                t = 0.1
            elif y in (1, 14):
                t = 0.62
            elif y == 2:
                t = 0.3
            if x in (0, 15):
                t -= 0.12
            put(px, x, y, ramp_colour(ramp, t))
    return img


def porthole():
    """A bronze plate with a round glass port: a bevelled ring, translucent glass with a glint, corner rivets."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            d = (dx * dx + dy * dy) ** 0.5
            if d <= 4.6:
                a = 120 + int(noise(x, y, 171) * 24)
                r, g, b = 168, 212, 226
                if (dx + dy) < -3.2 and d > 1.5:
                    r, g, b, a = 236, 248, 252, 190              # glint on the upper left
                px[x, y] = (r, g, b, a)
                continue
            t = 0.46 + (noise(x, y, 172) - 0.5) * 0.1
            if d <= 5.8:
                t = 0.14 if (dx + dy) < 0 else 0.84              # rim: the inner lip is shadowed top-left
            elif d <= 7.0:
                t = 0.86 if (dx + dy) < 0 else 0.3
            elif x == 0 or y == 0:
                t = 0.72
            elif x == 15 or y == 15:
                t = 0.08
            put(px, x, y, ramp_colour(BRONZE, t))
    for (x, y) in ((1, 1), (13, 1), (1, 13), (13, 13)):
        rivet(px, x, y, BRONZE)
    return img


def porthole_pane():
    """A glass pane inside a thin bronze frame (1 px all round), with a glint."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            frame = x in (0, 15) or y in (0, 15)
            if frame:
                t = 0.74 if (x == 0 or y == 0) else 0.2
                put(px, x, y, ramp_colour(BRONZE, t))
                continue
            a = 110 + int(noise(x, y, 181) * 24)
            r, g, b = 168, 212, 226
            if (x + y) in (7, 8, 9) and 2 <= x <= 8:
                r, g, b, a = 236, 248, 252, 180
            px[x, y] = (r, g, b, a)
    for (x, y) in ((1, 1), (14, 1), (1, 14), (14, 14)):
        put(px, x, y, ramp_colour(BRONZE, 0.95))
    return img


def pane_edge():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            put(px, x, y, ramp_colour(BRONZE, 0.52 + (noise(x, y, 191) - 0.5) * 0.1))
    return img


def bollard_side():
    """A round post: cylindrical shading across the visible columns 5-10, reflective amber band, collars."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            u = (x - 5) / 6.0
            t = 0.85 - 0.75 * min(1.0, max(0.0, u)) + (noise(x, y, 201) - 0.5) * 0.08
            if y in (0, 15):
                t -= 0.2
            elif y in (1, 13):
                t += 0.12
            put(px, x, y, ramp_colour(GRAPHITE, t))
            if y in (4, 5):
                u2 = min(1.0, max(0.0, (x - 5) / 6.0))
                put(px, x, y, ramp_colour(LAMP, 0.75 - 0.5 * u2))
    return img


def bollard_top():
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            d = (dx * dx + dy * dy) ** 0.5
            t = 0.5 + (noise(x, y, 211) - 0.5) * 0.08
            if 2.6 < d <= 3.4:
                t = 0.2
            elif d > 3.4:
                t = 0.7 if (dx + dy) < 0 else 0.3
            put(px, x, y, ramp_colour(GRAPHITE, t))
    return img


def chain_tex(src, ramp):
    return gm.recolour(src, ramp)


# ---------------------------------------------------------------------------------------------------------------
# Models, blockstates, loot, recipes
# ---------------------------------------------------------------------------------------------------------------

FACES = ("down", "up", "north", "south", "west", "east")


def box(frm, to, texture, faces=None, up_down=None):
    f = {}
    for name in (faces or FACES):
        use = up_down if (up_down and name in ("up", "down")) else texture
        f[name] = {"texture": use}
    return {"from": frm, "to": to, "faces": f}


def element_model(name, textures, elements, render_type="minecraft:cutout"):
    obj = {"parent": "minecraft:block/block"}
    if render_type:
        obj["render_type"] = render_type
    obj["textures"] = textures
    obj["elements"] = elements
    asset("models/block/infrastructure/%s.json" % name, obj)


def block_item(block_id, parent_name=None, display=None):
    obj = {"parent": mdl(parent_name or block_id)}
    if display:
        obj["display"] = display
    asset("models/item/%s.json" % block_id, obj)


def generated_item(item_id, texture):
    asset("models/item/%s.json" % item_id, {"parent": "minecraft:item/generated", "textures": {"layer0": texture}})


def loot(block_id, kind="self"):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}
    if kind == "slab":
        entry["functions"] = [
            {"function": "minecraft:set_count", "count": 2.0, "add": False, "conditions": [{
                "condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block_id),
                "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
        pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry]}
    elif kind == "door":
        entry["conditions"] = [{"condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block_id),
                                "properties": {"half": "lower"}}]
        pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
                "conditions": [{"condition": "minecraft:survives_explosion"}]}
    else:
        pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
                "conditions": [{"condition": "minecraft:survives_explosion"}]}
    write_json(DATA / ("loot_table/blocks/%s.json" % block_id), {
        "type": "minecraft:block", "pools": [pool], "random_sequence": "%s:blocks/%s" % (MOD, block_id)})


def vanilla_state(jar, vanilla_name, replacements):
    with zipfile.ZipFile(jar) as z:
        text = z.read("assets/minecraft/blockstates/%s.json" % vanilla_name).decode()
    for old, new in replacements:
        text = text.replace(old, new)
    return json.loads(text)


def plating_set(jar, tier):
    """The plating block and its slab / stairs / wall: models, blockstates, item models, loot."""
    base = PLATING[tier]
    t = tex(base)
    asset("models/block/infrastructure/%s.json" % base, {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
    asset("blockstates/%s.json" % base, {"variants": {"": {"model": mdl(base)}}})
    block_item(base)
    loot(base)
    # slab
    sl = base + "_slab"
    sides = {"bottom": t, "top": t, "side": t}
    asset("models/block/infrastructure/%s.json" % sl, {"parent": "minecraft:block/slab", "textures": sides})
    asset("models/block/infrastructure/%s_top.json" % sl, {"parent": "minecraft:block/slab_top", "textures": sides})
    asset("blockstates/%s.json" % sl, {"variants": {
        "type=bottom": {"model": mdl(sl)}, "type=double": {"model": mdl(base)}, "type=top": {"model": mdl(sl + "_top")}}})
    block_item(sl)
    loot(sl, "slab")
    # stairs
    st = base + "_stairs"
    for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
        asset("models/block/infrastructure/%s%s.json" % (st, suffix), {"parent": "minecraft:block/" + parent, "textures": sides})
    asset("blockstates/%s.json" % st, vanilla_state(jar, "stone_stairs", [
        ("minecraft:block/stone_stairs", "%s:block/infrastructure/%s" % (MOD, st))]))
    block_item(st)
    loot(st)
    # wall
    wl = base + "_wall"
    wt = {"wall": t}
    for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"),
                           ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")):
        asset("models/block/infrastructure/%s%s.json" % (wl, suffix), {"parent": "minecraft:block/" + parent, "textures": wt})
    asset("blockstates/%s.json" % wl, vanilla_state(jar, "cobblestone_wall", [
        ("minecraft:block/cobblestone_wall_", "%s:block/infrastructure/%s_" % (MOD, wl))]))
    block_item(wl, wl + "_inventory")
    loot(wl)


def bars_set(tier, ramp, salt):
    bid = tier + "_bars"
    t = tex(bid)
    for m in ("post", "post_ends", "side", "side_alt", "cap", "cap_alt"):
        asset("models/block/infrastructure/%s_%s.json" % (bid, m), {
            "parent": "minecraft:block/iron_bars_%s" % m, "render_type": "minecraft:cutout_mipped",
            "textures": {"particle": t, "bars": t, "edge": t}})

    def part(model, when=None, y=0):
        apply = {"model": mdl("%s_%s" % (bid, model))}
        if y:
            apply["y"] = y
        entry = {"apply": apply}
        if when:
            entry["when"] = when
        return entry

    n, e, s, w = "north", "east", "south", "west"
    asset("blockstates/%s.json" % bid, {"multipart": [
        part("post_ends"),
        part("post", {e: "false", n: "false", s: "false", w: "false"}),
        part("cap", {e: "false", n: "true", s: "false", w: "false"}),
        part("cap", {e: "true", n: "false", s: "false", w: "false"}, 90),
        part("cap_alt", {e: "false", n: "false", s: "true", w: "false"}),
        part("cap_alt", {e: "false", n: "false", s: "false", w: "true"}, 90),
        part("side", {n: "true"}), part("side", {e: "true"}, 90),
        part("side_alt", {s: "true"}), part("side_alt", {w: "true"}, 90)]})
    generated_item(bid, t)
    loot(bid)


def pane_set(jar):
    bid = "bronze_porthole_pane"
    pane, edge = tex("bronze_porthole_pane"), tex("bronze_porthole_pane_edge")
    for m in ("post", "side", "side_alt", "noside", "noside_alt"):
        asset("models/block/infrastructure/%s_%s.json" % (bid, m), {
            "parent": "minecraft:block/template_glass_pane_%s" % m, "render_type": "minecraft:translucent",
            "textures": {"pane": pane, "edge": edge}})
    asset("blockstates/%s.json" % bid, vanilla_state(jar, "glass_pane", [
        ("minecraft:block/glass_pane_", "%s:block/infrastructure/%s_" % (MOD, bid))]))
    generated_item(bid, pane)
    loot(bid)


def chain_set(tier):
    bid = tier + "_chain"
    t = tex(bid)
    asset("models/block/infrastructure/%s.json" % bid, {
        "parent": "minecraft:block/chain", "render_type": "minecraft:cutout", "textures": {"particle": t, "all": t}})
    asset("blockstates/%s.json" % bid, {"variants": {
        "axis=x": {"model": mdl(bid), "x": 90, "y": 90},
        "axis=y": {"model": mdl(bid)},
        "axis=z": {"model": mdl(bid), "x": 90}}})
    generated_item(bid, "%s:item/infrastructure/%s" % (MOD, bid))
    loot(bid)


def door_set(jar, tier):
    bid = tier + "_door"
    names = []
    for half in ("bottom", "top"):
        for hinge in ("left", "right"):
            for suffix in ("", "_open"):
                name = "%s_%s_%s%s" % (bid, half, hinge, suffix)
                names.append(name)
                asset("models/block/infrastructure/%s.json" % name, {
                    "parent": "minecraft:block/door_%s_%s%s" % (half, hinge, suffix), "render_type": "minecraft:cutout",
                    "textures": {"top": tex(bid + "_top"), "bottom": tex(bid + "_bottom")}})
    asset("blockstates/%s.json" % bid, vanilla_state(jar, "iron_door", [
        ("minecraft:block/iron_door_", "%s:block/infrastructure/%s_" % (MOD, bid))]))
    generated_item(bid, "%s:item/infrastructure/%s" % (MOD, bid))
    loot(bid, "door")


def trapdoor_set(jar):
    bid = "bronze_trapdoor"
    for m in ("bottom", "top", "open"):
        asset("models/block/infrastructure/%s_%s.json" % (bid, m), {
            "parent": "minecraft:block/template_trapdoor_%s" % m, "render_type": "minecraft:cutout",
            "textures": {"texture": tex(bid)}})
    asset("blockstates/%s.json" % bid, vanilla_state(jar, "iron_trapdoor", [
        ("minecraft:block/iron_trapdoor_", "%s:block/infrastructure/%s_" % (MOD, bid))]))
    block_item(bid, bid + "_bottom")
    loot(bid)


def cage_lamp_set():
    bid = "bronze_cage_lamp"
    for hanging, dy in ((False, 0), (True, 3)):
        for lit in (True, False):
            glow = "#glow"
            els = [
                box([4, dy, 4], [12, 2 + dy, 12], "#metal"),
                box([5, 2 + dy, 5], [11, 10 + dy, 11], glow),
                box([4, 2 + dy, 4], [5, 10 + dy, 5], "#metal"),
                box([11, 2 + dy, 4], [12, 10 + dy, 5], "#metal"),
                box([4, 2 + dy, 11], [5, 10 + dy, 12], "#metal"),
                box([11, 2 + dy, 11], [12, 10 + dy, 12], "#metal"),
                box([4, 10 + dy, 4], [12, 12 + dy, 12], "#metal"),
            ]
            if hanging:
                els.append(box([6, 12 + dy, 6], [10, 13 + dy, 10], "#metal"))
                els.append(box([7, 13 + dy, 7], [9, 16, 9], "#metal"))
            else:
                els.append(box([6, 12, 6], [10, 13, 10], "#metal"))
                els.append(box([7, 13, 7], [9, 15, 9], "#metal"))
            name = "%s%s%s" % (bid, "_hanging" if hanging else "", "" if lit else "_off")
            element_model(name, {"particle": tex(bid), "metal": tex(bid),
                                 "glow": tex(bid + ("_glow" if lit else "_glow_off"))}, els)
    asset("blockstates/%s.json" % bid, {"variants": {
        "hanging=false,lit=true": {"model": mdl(bid)},
        "hanging=false,lit=false": {"model": mdl(bid + "_off")},
        "hanging=true,lit=true": {"model": mdl(bid + "_hanging")},
        "hanging=true,lit=false": {"model": mdl(bid + "_hanging_off")}}})
    block_item(bid)
    loot(bid)


def wall_lamp_set():
    bid = "cast_iron_wall_lamp"
    els = [
        box([4, 2, 14], [12, 14, 16], "#metal"),
        box([7, 6, 12], [9, 10, 14], "#metal"),
        box([5, 3, 7], [11, 5, 13], "#metal"),
        box([6, 5, 8], [10, 11, 12], "#glow"),
        box([5, 5, 7], [6, 11, 8], "#metal"), box([10, 5, 7], [11, 11, 8], "#metal"),
        box([5, 5, 12], [6, 11, 13], "#metal"), box([10, 5, 12], [11, 11, 13], "#metal"),
        box([5, 11, 7], [11, 13, 13], "#metal"),
    ]
    element_model(bid, {"particle": tex(bid), "metal": tex(bid), "glow": tex(bid + "_glow")}, els)
    asset("blockstates/%s.json" % bid, {"variants": {
        "facing=%s" % f: ({"model": mdl(bid)} | ({"y": y} if y else {}))
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    block_item(bid)
    loot(bid)


def pillar_set(tier, ramp, shaft_tex):
    bid = tier + "_pillar"
    textures = {"particle": tex(shaft_tex), "shaft": tex(shaft_tex), "cap": tex(bid + "_cap")}

    def shaft(y0, y1):
        return box([4, y0, 4], [12, y1, 12], "#shaft", up_down="#cap")

    base = box([3, 0, 3], [13, 3, 13], "#cap")
    cap = box([3, 13, 3], [13, 16, 13], "#cap")
    parts = {"single": [base, shaft(3, 13), cap], "bottom": [base, shaft(3, 16)], "middle": [shaft(0, 16)],
             "top": [shaft(0, 13), cap]}
    for part, els in parts.items():
        element_model("%s_%s" % (bid, part), textures, els)
    asset("blockstates/%s.json" % bid, {"variants": {"part=%s" % p: {"model": mdl("%s_%s" % (bid, p))} for p in parts}})
    block_item(bid, bid + "_single")
    loot(bid)


def bracket_set():
    bid = "cast_iron_bracket"
    m = "#metal"
    els = [box([6, 3, 14], [10, 16, 16], m), box([6, 13, 3], [10, 16, 14], m)]
    for i in range(5):               # a stepped diagonal brace from the arm tip down to the plate
        z0 = 4 + 2 * i
        y1 = 13 - 2 * i
        els.append(box([7, y1 - 2, z0], [9, y1, z0 + 2], m))
    element_model(bid, {"particle": tex(bid), "metal": tex(bid)}, els)
    asset("blockstates/%s.json" % bid, {"variants": {
        "facing=%s" % f: ({"model": mdl(bid)} | ({"y": y} if y else {}))
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    block_item(bid)
    loot(bid)


def bollard_set():
    bid = "cast_iron_bollard"
    side, top = "#side", "#top"
    els = [
        box([4, 0, 4], [12, 1, 12], side, up_down=top),
        box([5, 1, 5], [11, 13, 11], side, up_down=top),
        box([5, 13, 5], [11, 14, 11], side, up_down=top),
    ]
    element_model(bid, {"particle": tex(bid), "side": tex(bid), "top": tex(bid + "_top")}, els, "minecraft:cutout")
    asset("blockstates/%s.json" % bid, {"variants": {"": {"model": mdl(bid)}}})
    block_item(bid)
    loot(bid)


def bench_set():
    bid = "cast_iron_bench"
    iron, wood = "#iron", "#wood"
    els = [
        box([1, 0, 3], [3, 6, 13], iron), box([13, 0, 3], [15, 6, 13], iron),
        box([0, 0, 2], [4, 1, 14], iron), box([12, 0, 2], [16, 1, 14], iron),   # foot plates
        box([3, 3, 7], [13, 4, 9], iron),                                       # tie rod
        box([0, 6, 2], [16, 8, 5], wood), box([0, 6, 6.5], [16, 8, 9.5], wood), box([0, 6, 11], [16, 8, 14], wood),
    ]
    element_model(bid, {"particle": tex(bid), "iron": tex(bid), "wood": "%s:block/treated_planks" % MOD}, els)
    asset("blockstates/%s.json" % bid, {"variants": {
        "facing=%s" % f: ({"model": mdl(bid)} | ({"y": y} if y else {}))
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    block_item(bid)
    loot(bid)


def porthole_set():
    bid = "bronze_porthole"
    asset("models/block/infrastructure/%s.json" % bid, {
        "parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent", "textures": {"all": tex(bid)}})
    asset("blockstates/%s.json" % bid, {"variants": {"": {"model": mdl(bid)}}})
    block_item(bid)
    loot(bid)


# ---------------------------------------------------------------------------------------------------------------
# Recipes
# ---------------------------------------------------------------------------------------------------------------

RECIPES = DATA / "recipe/crafting/infrastructure/decor/classic"
CUTTING = DATA / "recipe/stonecutting/infrastructure/decor/classic"


def ing(spec):
    """'#createevenmorerecipes:gated/plates/bronze' is a tag, anything else an item id (no namespace means this mod)."""
    if spec.startswith("#"):
        return {"tag": spec[1:]}
    return {"item": spec if ":" in spec else "%s:%s" % (MOD, spec)}


def shaped(rid, pattern, key, result, count, category="building"):
    write_json(RECIPES / (rid + ".json"), {
        "type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
        "key": {k: ing(v) for k, v in key.items()}, "result": {"count": count, "id": "%s:%s" % (MOD, result)}})


def shapeless(rid, ingredients, result, count, category="building"):
    write_json(RECIPES / (rid + ".json"), {
        "type": "minecraft:crafting_shapeless", "category": category,
        "ingredients": [ing(i) for i in ingredients], "result": {"count": count, "id": "%s:%s" % (MOD, result)}})


def cutting(base, result, count):
    write_json(CUTTING / ("%s_from_%s.json" % (result, base)), {
        "type": "minecraft:stonecutting", "ingredient": ing(base), "result": {"count": count, "id": "%s:%s" % (MOD, result)}})


def recipes():
    for tier, plate, ingot in (("bronze", "#createevenmorerecipes:gated/plates/bronze", "#createevenmorerecipes:gated/ingots/bronze"),
                               ("cast_iron", "#createevenmorerecipes:gated/plates/cast_iron", "#createevenmorerecipes:gated/ingots/cast_iron")):
        base = PLATING[tier]
        if tier == "bronze":
            shaped(base, ["PR", "RP"], {"P": plate, "R": "bronze_rivets"}, base, 4)
        else:
            shaped(base, ["PP", "PP"], {"P": plate}, base, 4)
        shaped(base + "_slab", ["###"], {"#": base}, base + "_slab", 6)
        shaped(base + "_stairs", ["#  ", "## ", "###"], {"#": base}, base + "_stairs", 4)
        shaped(base + "_wall", ["###", "###"], {"#": base}, base + "_wall", 6)
        cutting(base, base + "_slab", 2)
        cutting(base, base + "_stairs", 1)
        cutting(base, base + "_wall", 1)
        shaped(tier + "_door", ["##", "##", "##"], {"#": plate}, tier + "_door", 3, "redstone")
        shaped(tier + "_pillar", ["P", "I", "P"], {"P": plate, "I": ingot}, tier + "_pillar", 3)
    shaped("bronze_bars", ["###", "###"], {"#": "#createevenmorerecipes:gated/ingots/bronze"}, "bronze_bars", 16)
    shaped("bronze_porthole_pane", ["###", "###"], {"#": "bronze_porthole"}, "bronze_porthole_pane", 16)
    shaped("bronze_chain", ["R", "R"], {"R": "#createevenmorerecipes:gated/rods/bronze"}, "bronze_chain", 2)
    shaped("cast_iron_chain", ["N", "I", "N"], {"N": "#createevenmorerecipes:gated/nuggets/cast_iron", "I": "#createevenmorerecipes:gated/ingots/cast_iron"}, "cast_iron_chain", 1)
    shaped("bronze_trapdoor", ["##", "##"], {"#": "#createevenmorerecipes:gated/plates/bronze"}, "bronze_trapdoor", 1, "redstone")
    shapeless("bronze_cage_lamp", ["minecraft:lantern", "bronze_bars", "#createevenmorerecipes:gated/plates/bronze"], "bronze_cage_lamp", 2, "misc")
    shapeless("cast_iron_wall_lamp", ["minecraft:lantern", "cast_iron_bars", "#createevenmorerecipes:gated/plates/cast_iron"], "cast_iron_wall_lamp", 2, "misc")
    shaped("cast_iron_bracket", ["PP", " P"], {"P": "#createevenmorerecipes:gated/plates/cast_iron"}, "cast_iron_bracket", 4)
    shaped("cast_iron_bollard", ["F", "I", "I"], {"F": "#createevenmorerecipes:gated/flanges/cast_iron", "I": "#createevenmorerecipes:gated/ingots/cast_iron"}, "cast_iron_bollard", 2)
    shaped("cast_iron_bench", ["TTT", "F F"], {"T": "treated_planks", "F": "#createevenmorerecipes:gated/flanges/cast_iron"}, "cast_iron_bench", 1)
    shaped("bronze_porthole", ["RPR", "PGP", "RPR"], {"R": "bronze_rivets", "P": "#createevenmorerecipes:gated/plates/bronze", "G": "minecraft:glass"},
           "bronze_porthole", 4)


# ---------------------------------------------------------------------------------------------------------------

def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else gm.CLIENT_JAR
    with zipfile.ZipFile(jar) as z:
        vchain = Image.open(io.BytesIO(z.read("assets/minecraft/textures/block/chain.png"))).convert("RGBA")
        vchain_item = Image.open(io.BytesIO(z.read("assets/minecraft/textures/item/chain.png"))).convert("RGBA")

    b = "block/infrastructure/"
    save_tex(plating_bronze(), b + "riveted_bronze_plating.png")
    save_tex(checker_plate(), b + "cast_iron_checker_plate.png")
    save_tex(bars(BRONZE, 121), b + "bronze_bars.png")
    save_tex(porthole_pane(), b + "bronze_porthole_pane.png")
    save_tex(pane_edge(), b + "bronze_porthole_pane_edge.png")
    save_tex(porthole(), b + "bronze_porthole.png")
    for tier, ramp in TIERS.items():
        save_tex(chain_tex(vchain, ramp), b + tier + "_chain.png")
        save_tex(chain_tex(vchain_item, ramp), "item/infrastructure/%s_chain.png" % tier)
        salt = 131 if tier == "bronze" else 136
        save_tex(door_half(ramp, salt, True), b + tier + "_door_top.png")
        save_tex(door_half(ramp, salt + 1, False), b + tier + "_door_bottom.png")
        save_tex(door_item(ramp, salt + 2), "item/infrastructure/%s_door.png" % tier)
        save_tex(pillar_cap(ramp, salt + 3), b + tier + "_pillar_cap.png")
    save_tex(pillar_bronze(), b + "bronze_pillar.png")
    save_tex(pillar_cast(), b + "cast_iron_pillar.png")
    save_tex(trapdoor(BRONZE, 141), b + "bronze_trapdoor.png")
    save_tex(metal_panel(BRONZE, 142), b + "bronze_cage_lamp.png")
    save_tex(lamp_glow(True), b + "bronze_cage_lamp_glow.png")
    save_tex(lamp_glow(False), b + "bronze_cage_lamp_glow_off.png")
    save_tex(metal_panel(GRAPHITE, 143), b + "cast_iron_wall_lamp.png")
    save_tex(lamp_glow(True), b + "cast_iron_wall_lamp_glow.png")
    save_tex(metal_panel(GRAPHITE, 144), b + "cast_iron_bracket.png")
    save_tex(bollard_side(), b + "cast_iron_bollard.png")
    save_tex(bollard_top(), b + "cast_iron_bollard_top.png")
    save_tex(metal_panel(GRAPHITE, 145), b + "cast_iron_bench.png")

    plating_set(jar, "bronze")
    plating_set(jar, "cast_iron")
    bars_set("bronze", BRONZE, 121)
    pane_set(jar)
    porthole_set()
    chain_set("bronze")
    chain_set("cast_iron")
    door_set(jar, "bronze")
    door_set(jar, "cast_iron")
    trapdoor_set(jar)
    cage_lamp_set()
    wall_lamp_set()
    pillar_set("bronze", BRONZE, "bronze_pillar")
    pillar_set("cast_iron", GRAPHITE, "cast_iron_pillar")
    bracket_set()
    bollard_set()
    bench_set()
    recipes()


if __name__ == "__main__":
    main()
