#!/usr/bin/env python3
"""Generates the Quartz update's Q0 assets: textures, models, blockstates and loot tables. Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_quartz_assets.py [path/to/minecraft_client.jar]

Sources (the Minecraft client jar from the Gradle cache, and the Create jar):
  vanilla item/quartz              -> the 8 infused quartzes (+ Cinder Quartz with cinder flecks)
  create item/polished_rose_quartz -> the 9 polished quartzes (not Rose)
  create item/electron_tube        -> the 9 tubes (only the rose-coloured bulb pixels are recoloured)
  vanilla item/amethyst_shard      -> 10 grown quartzes and 10 flawless ones (brighter, with sparkles)
  vanilla block/budding_amethyst + the 3 buds + cluster -> 11 budding blocks and 44 bud / cluster blocks
  drawn: the 7 Tuning Crystals (a brass frame around a crystal in the type colour)
Recolouring maps each opaque pixel's luminance (stretched to the source's own min/max) onto a ramp built from the
type colour (dark -> colour -> near-white), so the source shading survives. Onyx stays dark with a faint purple sheen,
Prismatic cycles its hue across the image, Nether Quartz uses the vanilla quartz palette. No random: pixels are picked
from a hash, so a rerun leaves git status clean.

Writes under src/main/resources: assets/createevenmorerecipes/{textures/item/quartz, textures/block/quartz,
models/item, models/block, blockstates} and data/createevenmorerecipes/loot_table/blocks.
"""

import colorsys
import glob
import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
CREATE_JARS = glob.glob(str(Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create/create-1.21.1/*/*/create-1.21.1-*[0-9].jar"))

WHITE = (255, 255, 255)
BRASS = [(110, 80, 20), (176, 136, 40), (214, 176, 70), (236, 208, 120)]
BRASS_OUTLINE = (58, 40, 10)

written = []


def hexc(s):
    s = s.lstrip("#")
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def mix(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def scale(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c)


# --------------------------------------------------------------------------------------------------------------------
# The types (see guide/systems/quartz.md)
# --------------------------------------------------------------------------------------------------------------------

class QType:
    def __init__(self, key, colour, infused, polished, tube, p, budding, tuning=None):
        self.key = key
        self.colour = hexc(colour)
        self.infused = infused          # item id (namespaced) of the infused quartz
        self.polished = polished
        self.tube = tube
        self.p = p
        self.budding = budding
        self.tuning = tuning
        self.name = infused.split(":")[-1]   # grown_<name> / flawless_<name>
        # Rose's infused quartz is Create's and Ember's already has a texture: neither is generated here.
        self.is_new_infused = infused.startswith(MOD + ":") and key != "ember"


TYPES = [
    QType("rose", "#E07A95", "create:rose_quartz", "create:polished_rose_quartz", "create:electron_tube",
          "rose_quartz", "budding_rose_quartz", "rose_tuning_crystal"),
    QType("smoky", "#5E524B", MOD + ":smoky_quartz", "polished_smoky_quartz", "smoky_tube", "smoky_quartz",
          "budding_smoky_quartz", "smoky_tuning_crystal"),
    QType("frost", "#9FDDF0", MOD + ":frost_quartz", "polished_frost_quartz", "frost_tube", "frost_quartz",
          "budding_frost_quartz", "frost_tuning_crystal"),
    QType("citrine", "#F0B83C", MOD + ":citrine", "polished_citrine", "citrine_tube", "citrine", "budding_citrine"),
    QType("storm", "#6C8FE0", MOD + ":storm_quartz", "polished_storm_quartz", "storm_tube", "storm_quartz",
          "budding_storm_quartz"),
    QType("ender", "#2A9D86", MOD + ":ender_quartz", "polished_ender_quartz", "ender_tube", "ender_quartz",
          "budding_ender_quartz", "ender_tuning_crystal"),
    QType("verdant", "#6DBE45", MOD + ":verdant_quartz", "polished_verdant_quartz", "verdant_tube", "verdant_quartz",
          "budding_verdant_quartz", "verdant_tuning_crystal"),
    QType("ember", "#E2622B", MOD + ":ember_quartz", "polished_ember_quartz", "ember_tube", "ember_quartz",
          "budding_ember_quartz"),
    QType("onyx", "#2A2530", MOD + ":black_onyx", "polished_black_onyx", "onyx_tube", "black_onyx",
          "budding_black_onyx", "onyx_tuning_crystal"),
    QType("prismatic", "#E8E0F0", MOD + ":prismatic_quartz", "polished_prismatic_quartz", "prismatic_tube",
          "prismatic_quartz", "budding_prismatic_quartz", "prismatic_tuning_crystal"),
]
NETHER_P = "nether_quartz"
NETHER_BUDDING = "budding_nether_quartz"
NETHER_DROP = "minecraft:quartz"

NETHER_RAMP = [(0.0, hexc("#6F5D5A")), (0.3, hexc("#897B73")), (0.55, hexc("#B6A48E")), (0.8, hexc("#DDD4C6")),
               (1.0, hexc("#F7F5F2"))]
ONYX_RAMP = [(0.0, hexc("#0B090E")), (0.35, hexc("#1A1620")), (0.72, hexc("#2A2530")), (0.9, hexc("#4A3F5E")),
             (1.0, hexc("#7D6C9C"))]


def local(item_id):
    return item_id.split(":")[-1]


# --------------------------------------------------------------------------------------------------------------------
# Ramps and recolouring
# --------------------------------------------------------------------------------------------------------------------

def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def make_ramp(c, lift=0.0):
    """Dark -> colour (at 0.72, where most of a quartz's pixels sit) -> near-white highlight.
    `lift` brightens the whole ramp (flawless gems) and raises the dark end."""
    c = mix(c, WHITE, lift)
    return [(0.0, scale(c, 0.25 + lift * 0.9)), (0.35, scale(c, 0.6 + lift * 0.3)), (0.72, c),
            (0.9, mix(c, WHITE, 0.5)), (1.0, mix(c, WHITE, 0.85))]


_prism_cache = {}


def prism_ramp(x, y, lift=0.0):
    """A ramp whose colour cycles hue along the diagonal of the image."""
    k = ((x + y) % 31, lift)
    if k not in _prism_cache:
        r, g, b = colorsys.hsv_to_rgb(k[0] / 31.0, 0.55, 0.93)
        _prism_cache[k] = make_ramp((round(r * 255), round(g * 255), round(b * 255)), lift=lift)
    return _prism_cache[k]


def ramp_for(t, lift=0.0):
    """A callable (x, y) -> ramp for a type (or for the nether palette when t is None)."""
    if t is None:
        return lambda x, y: NETHER_RAMP
    if t.key == "prismatic":
        return lambda x, y: prism_ramp(x, y, lift)
    if t.key == "onyx":
        ramp = [(p, mix(c, WHITE, lift * 0.5)) for p, c in ONYX_RAMP]
        return lambda x, y: ramp
    ramp = make_ramp(t.colour, lift=lift)
    return lambda x, y: ramp


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def recolour(img, ramp_fn, pick=None):
    """Luminance (stretched to the picked pixels' min/max) onto a per-pixel ramp. Unpicked pixels are kept."""
    img = img.convert("RGBA")
    src = img.load()
    lums = [luminance(src[x, y]) for y in range(img.height) for x in range(img.width)
            if src[x, y][3] > 0 and (pick is None or pick(src[x, y]))]
    lo, hi = min(lums), max(lums)
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                continue
            if pick is not None and not pick(p):
                px[x, y] = p
                continue
            px[x, y] = ramp_colour(ramp_fn(x, y), (luminance(p) - lo) / ((hi - lo) or 1.0)) + (p[3],)
    return out


def noise(x, y, salt=0):
    """A repeatable 0..1 value per pixel."""
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def interior(img):
    """Opaque pixels whose four neighbours are opaque too."""
    px = img.load()
    out = []
    for y in range(1, img.height - 1):
        for x in range(1, img.width - 1):
            if all(px[x + dx, y + dy][3] > 0 for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1))):
                out.append((x, y))
    return out


def spread(cands, n, salt, gap):
    picks = []
    for x, y in sorted(cands, key=lambda c: noise(c[0], c[1], salt)):
        if all(abs(x - a) + abs(y - b) >= gap for a, b in picks):
            picks.append((x, y))
        if len(picks) == n:
            break
    return picks


# --------------------------------------------------------------------------------------------------------------------
# Special looks
# --------------------------------------------------------------------------------------------------------------------

def is_bulb(p):
    """The rose-coloured pixels of Create's electron tube (the greys and pure white stay)."""
    return max(p[:3]) - min(p[:3]) > 20


def cinder(base):
    """Vanilla quartz, warmed and dulled, with dark red / orange cinder flecks on its body."""
    img = base.convert("RGBA")
    px = img.load()
    for y in range(16):
        for x in range(16):
            p = px[x, y]
            if p[3]:
                px[x, y] = (round(p[0] * 0.88), round(p[1] * 0.80), round(p[2] * 0.74), p[3])
    colours = [(90, 26, 16), (226, 98, 43), (60, 20, 16), (255, 150, 60), (140, 40, 20), (226, 98, 43), (90, 26, 16)]
    for (x, y), c in zip(spread(interior(img), 7, 5, 3), colours):
        px[x, y] = c + (255,)
    return img


def sparkle(img, t):
    """White sparkles on a flawless gem: its brightest source pixels go white and a four-point star sits in the
    empty top-left corner."""
    img = img.copy()
    px = img.load()
    star = mix(ramp_for(t)(3, 3)[2][1], WHITE, 0.7)
    cx, cy = 3, 3
    for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        if px[cx + dx, cy + dy][3] == 0:
            px[cx + dx, cy + dy] = star + (200,)
    px[cx, cy] = WHITE + (255,)
    return img


def whiten_highlights(img, src):
    px, sp = img.load(), src.load()
    for y in range(16):
        for x in range(16):
            if sp[x, y][3] and luminance(sp[x, y]) > 0.9:
                px[x, y] = WHITE + (sp[x, y][3],)


def tuning_crystal(t):
    """A small octagonal brass frame holding a faceted crystal in the type colour."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    ramp_fn = ramp_for(t, 0.05)
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, y - cy
            m, s = max(abs(dx), abs(dy)), abs(dx) + abs(dy)
            if m > 6.5 or s > 9.5:
                continue
            if m > 5.5 or s > 8.5:
                px[x, y] = BRASS_OUTLINE + (255,)
            elif m > 4.5 or s > 6.5:
                shade = 3 if dx + dy < -2.5 else (2 if dx + dy < 2.5 else 1)
                px[x, y] = BRASS[shade] + (255,)
            else:
                px[x, y] = (34, 28, 20, 255)   # dark backing
    # the crystal: a hexagonal prism lit from the left, with tapered tips
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, y - cy
            edge = abs(dx) + abs(dy) * 0.5
            if abs(dx) <= 2.5 and abs(dy) <= 4.5 and edge <= 4.2:
                tt = 0.85 if dx < -1 else (0.72 if dx < 0.5 else (0.55 if dx < 1.5 else 0.3))
                if edge > 3.6:
                    tt *= 0.8            # darker facet edges at the tips
                px[x, y] = ramp_colour(ramp_fn(x, y), tt) + (255,)
    for hx, hy in ((6, 5), (6, 6)):
        px[hx, hy] = ramp_colour(ramp_fn(hx, hy), 1.0) + (255,)
    px[9, 10] = ramp_colour(ramp_fn(9, 10), 0.12) + (255,)
    return img


# --------------------------------------------------------------------------------------------------------------------
# Writers
# --------------------------------------------------------------------------------------------------------------------

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")
    written.append(path)


def write_png(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)
    written.append(path)


def item_texture(name, img):
    write_png(img, ASSETS / "textures/item/quartz" / (name + ".png"))
    write_json(ASSETS / "models/item" / (name + ".json"),
               {"parent": "minecraft:item/generated", "textures": {"layer0": MOD + ":item/quartz/" + name}})


# Vanilla amethyst_cluster's blockstate rotations (waterlogged is ignored: the models do not depend on it).
FACING = {
    "facing=down": {"x": 180},
    "facing=east": {"x": 90, "y": 90},
    "facing=north": {"x": 90},
    "facing=south": {"x": 90, "y": 180},
    "facing=up": {},
    "facing=west": {"x": 90, "y": 270},
}


def substitute(node, mapping):
    if isinstance(node, dict):
        return {k: substitute(v, mapping) for k, v in node.items()}
    if isinstance(node, list):
        return [substitute(v, mapping) for v in node]
    if isinstance(node, str):
        return mapping.get(node, node)
    return node


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    mc = zipfile.ZipFile(jar)
    create = zipfile.ZipFile(sorted(CREATE_JARS)[-1])

    def mc_img(rel):
        return Image.open(io.BytesIO(mc.read("assets/minecraft/textures/" + rel + ".png"))).convert("RGBA")

    def create_img(rel):
        return Image.open(io.BytesIO(create.read("assets/create/textures/" + rel + ".png"))).convert("RGBA")

    quartz = mc_img("item/quartz")
    polished_src = create_img("item/polished_rose_quartz")
    tube_src = create_img("item/electron_tube")
    shard = mc_img("item/amethyst_shard")

    # ---- items ----
    for t in TYPES:
        fn = ramp_for(t)
        if t.is_new_infused:
            item_texture(t.name, recolour(quartz, fn))
        if t.key != "rose":
            item_texture(local(t.polished), recolour(polished_src, fn))
            item_texture(local(t.tube), recolour(tube_src, fn, pick=is_bulb))
        item_texture("grown_" + t.name, recolour(shard, fn))
        flawless = recolour(shard, ramp_for(t, 0.12))
        whiten_highlights(flawless, shard)
        item_texture("flawless_" + t.name, sparkle(flawless, t))
        if t.tuning:
            item_texture(t.tuning, tuning_crystal(t))
    item_texture("cinder_quartz", cinder(quartz))

    # ---- blocks ----
    patterns = ["small_%s_bud", "medium_%s_bud", "large_%s_bud", "%s_cluster"]
    vanilla_blocks = ["small_amethyst_bud", "medium_amethyst_bud", "large_amethyst_bud", "amethyst_cluster"]
    budding_src = mc_img("block/budding_amethyst")
    growth_src = [mc_img("block/" + n) for n in vanilla_blocks]

    groups = [(t, t.p, t.budding, t.infused) for t in TYPES]
    groups.append((None, NETHER_P, NETHER_BUDDING, NETHER_DROP))

    def tex(name):
        return MOD + ":block/quartz/" + name

    for t, p, budding, drop in groups:
        fn = ramp_for(t)
        # budding block: cube_all, a plain blockstate, drops itself
        write_png(recolour(budding_src, fn), ASSETS / "textures/block/quartz" / (budding + ".png"))
        write_json(ASSETS / "models/block" / (budding + ".json"),
                   {"parent": "minecraft:block/cube_all", "textures": {"all": tex(budding)}})
        write_json(ASSETS / "blockstates" / (budding + ".json"),
                   {"variants": {"": {"model": MOD + ":block/" + budding}}})
        write_json(ASSETS / "models/item" / (budding + ".json"), {"parent": MOD + ":block/" + budding})
        write_json(DATA / "loot_table/blocks" / (budding + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": MOD + ":" + budding}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": MOD + ":blocks/" + budding})

        # buds and cluster: the vanilla amethyst models, loot and item models with our ids
        for pattern, vname, vtex in zip(patterns, vanilla_blocks, growth_src):
            bid = pattern % p
            write_png(recolour(vtex, fn), ASSETS / "textures/block/quartz" / (bid + ".png"))
            write_json(ASSETS / "models/block" / (bid + ".json"),
                       {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
                        "textures": {"cross": tex(bid)}})
            write_json(ASSETS / "blockstates" / (bid + ".json"),
                       {"variants": {k: dict({"model": MOD + ":block/" + bid}, **v) for k, v in FACING.items()}})
            item = json.loads(mc.read("assets/minecraft/models/item/%s.json" % vname))
            item["textures"]["layer0"] = tex(bid)
            write_json(ASSETS / "models/item" / (bid + ".json"), item)
            loot = json.loads(mc.read("data/minecraft/loot_table/blocks/%s.json" % vname))
            loot = substitute(loot, {"minecraft:" + vname: MOD + ":" + bid, "minecraft:amethyst_shard": drop,
                                     "minecraft:blocks/" + vname: MOD + ":blocks/" + bid})
            write_json(DATA / "loot_table/blocks" / (bid + ".json"), loot)

    print("wrote %d files" % len(written))


if __name__ == "__main__":
    main()
