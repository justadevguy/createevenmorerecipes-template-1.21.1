#!/usr/bin/env python3
"""Generates the Redstone Synthesis item textures and item models (19 items, see guide/systems/redstone.md).

Usage (repo root, needs Pillow): python3 tools/redstone/gen_redstone_assets.py [path/to/minecraft_client.jar]

Textures are recoloured vanilla / mod textures (luminance mapped onto a colour ramp, so the source shading survives) or
small hand-drawn pixel maps. Output is deterministic. The fluids need no textures: slurry / molten / gas fluids share
tinted textures (OreProcessingClient#registerTinted), so `red_vapor` (a slurry like `fuel_gas`) needs nothing either.
"""
import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX = ASSETS / "textures/item"
OUT = TEX / "redstone"
MODELS = ASSETS / "models/item"
JAR = Path(sys.argv[1]) if len(sys.argv) > 1 else Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
ZIP = zipfile.ZipFile(JAR)


def vanilla(name):
    return Image.open(io.BytesIO(ZIP.read(f"assets/minecraft/textures/item/{name}.png"))).convert("RGBA")


def own(name):
    return Image.open(TEX / f"{name}.png").convert("RGBA")


def hexc(v):
    return ((v >> 16) & 255, (v >> 8) & 255, v & 255)


def ramp(base, dark=0.45, light=1.35, hi=0.35):
    """Dark -> base -> light ramp around a base colour (light also leans toward white by `hi`)."""
    b = hexc(base) if isinstance(base, int) else base
    d = tuple(int(c * dark) for c in b)
    m = b
    l = tuple(min(255, int(c * light + (255 - c * light) * hi * 0.5)) if c * light < 255 else 255 for c in b)
    return [(0.0, d), (0.5, m), (1.0, l)]


def sample(r, t):
    for (p0, c0), (p1, c1) in zip(r, r[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0
            return tuple(int(round(c0[i] + (c1[i] - c0[i]) * f)) for i in range(3))
    return r[-1][1]


def recolor(img, r):
    img = img.copy()
    px = img.load()
    lums = [(0.299 * px[x, y][0] + 0.587 * px[x, y][1] + 0.114 * px[x, y][2]) for x in range(16) for y in range(16) if px[x, y][3] > 0]
    lo, hi = min(lums), max(lums)
    for x in range(16):
        for y in range(16):
            p = px[x, y]
            if p[3] == 0:
                continue
            l = 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]
            t = (l - lo) / (hi - lo) if hi > lo else 0.5
            px[x, y] = sample(r, t) + (p[3],)
    return img


def paint(img, pts, color):
    px = img.load()
    for x, y in pts:
        px[x, y] = color + (255,)
    return img


def drawn(rows, palette):
    """rows: 16 strings of 16 chars; '.' is transparent; palette maps char -> (r, g, b)."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = palette[ch] + (255,)
    return img


def outline(img, color):
    """Rim of opaque pixels touching transparency (4-neighbour) painted `color`."""
    src = img.copy().load()
    px = img.load()
    for x in range(16):
        for y in range(16):
            if src[x, y][3] == 0:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if not (0 <= nx < 16 and 0 <= ny < 16) or src[nx, ny][3] == 0:
                    px[x, y] = color + (255,)
                    break
    return img


def grid(img, color, alpha=0.55):
    """Facet lines: a diamond cross pattern blended over opaque pixels."""
    px = img.load()
    for x in range(16):
        for y in range(16):
            p = px[x, y]
            if p[3] and ((x + y) % 5 == 0 or (x - y) % 5 == 0) and x % 2 == 0:
                px[x, y] = tuple(int(p[i] * (1 - alpha) + color[i] * alpha) for i in range(3)) + (255,)
    return img


RED = 0xC81010
GEM = ramp((200, 16, 16), 0.35, 1.45, 0.4)
LATTICE_BASE = recolor(vanilla("emerald"), ramp((190, 18, 22), 0.3, 1.5, 0.45))


def lattice():
    return grid(LATTICE_BASE.copy(), (255, 150, 150), 0.5)


def charged():
    img = recolor(vanilla("emerald"), ramp((235, 40, 30), 0.35, 1.5, 0.5))
    grid(img, (255, 230, 120), 0.6)
    paint(img, [(2, 3), (13, 5), (12, 13), (3, 12)], (255, 235, 70))
    paint(img, [(1, 7), (14, 9)], (255, 250, 160))
    return img


def supercharged():
    img = recolor(vanilla("emerald"), [(0.0, (230, 60, 50)), (0.5, (255, 150, 120)), (1.0, (255, 255, 255))])
    grid(img, (255, 255, 235), 0.65)
    paint(img, [(7, 7), (8, 7), (7, 8), (8, 8)], (255, 255, 255))
    paint(img, [(6, 7), (9, 8), (7, 6), (8, 9)], (255, 240, 220))
    paint(img, [(1, 3), (14, 4), (13, 13), (2, 13), (0, 8), (15, 7)], (90, 170, 255))
    paint(img, [(2, 2), (13, 3), (14, 12)], (190, 225, 255))
    return img


def stabilized():
    img = lattice()
    # silver rim: replace the dark outline with quicksilver, a lighter highlight on the upper left
    outline(img, (200, 204, 212))
    px = img.load()
    for x in range(16):
        for y in range(16):
            if px[x, y][3] and px[x, y][:3] == (200, 204, 212) and x + y < 14:
                px[x, y] = (236, 238, 244, 255)
    return img


def cinnabar_flakes():
    rows = [
        "................",
        "................",
        "....ss..........",
        "...sRRs....g....",
        "..sRrRRs..gGg...",
        "..sRRRs....g....",
        "...ss...........",
        "........ssss....",
        ".gg....sRrRRs...",
        "gGGg...sRRRRs...",
        ".gg.....ssss.s..",
        "...........sRs..",
        "..ssss.....sRs..",
        ".sRrRRs..g..ss..",
        "..sRRs..gGg.....",
        "...ss....g......",
    ]
    pal = {"R": hexc(0xC2343F), "r": (236, 110, 120), "s": (110, 24, 34), "g": (96, 96, 102), "G": (150, 150, 156)}
    return drawn(rows, pal)


def vermilion_cake():
    rows = [
        "................",
        "................",
        "................",
        "....oooooooo....",
        "..ooRRRrRRRRoo..",
        ".oRRRRRDRRRRRRo.",
        ".oRrRRRDRRRRRRo.",
        "oRRRRDDRRRDRRRRo",
        "oRRRRDRRRRDRrRRo",
        "oRRRRRRDDDDRRRRo",
        ".oRRDDDRRRRRRRo.",
        ".oRRRRRRRRRRRRo.",
        "..oddddddddddo..",
        "....oooooooo....",
        "................",
        "................",
    ]
    pal = {"R": hexc(0xD4402E), "r": (240, 110, 80), "D": (130, 36, 26), "o": (90, 22, 16), "d": (150, 40, 28)}
    return drawn(rows, pal)


def purified_cinnabar():
    rows = [
        "................",
        "......oooo......",
        ".....oWwRro.....",
        "....oWwRRRRo....",
        "...oWwRRRRRDo...",
        "..oWwRRRRRDDo...",
        "..oWRRRRRRDDo...",
        "..oRRRRRRRDDo...",
        "..oRRRRRRDDo....",
        "...oRRRRRDDo....",
        "...oRRRRDDo.....",
        "....oRRRDo......",
        ".....oRDo.......",
        "......oo........",
        "................",
        "................",
    ]
    pal = {"R": hexc(0xD0202E), "r": (236, 90, 100), "D": (130, 12, 28), "o": (70, 6, 18), "W": (255, 255, 255), "w": (255, 190, 195)}
    return drawn(rows, pal)


def red_silt():
    return recolor(vanilla("clay_ball"), ramp(0xA65A45, 0.4, 1.3, 0.2))


def red_silt_brick():
    return recolor(vanilla("brick"), ramp(0xA65A45, 0.4, 1.35, 0.2))


def signal_amalgam():
    img = recolor(vanilla("raw_iron"), [(0.0, (96, 100, 112)), (0.5, (178, 182, 194)), (1.0, (238, 240, 248))])
    px = img.load()
    opaque = [(x, y) for y in range(16) for x in range(16) if px[x, y][3]]
    # sparse, deterministic glints: every 7th/11th opaque pixel in scan order
    paint(img, [p for i, p in enumerate(opaque) if i % 9 == 4], (214, 40, 44))
    paint(img, [p for i, p in enumerate(opaque) if i % 13 == 7], (250, 214, 60))
    return img


def seed_crystal():
    rows = [
        "................",
        "................",
        "................",
        "................",
        ".......o........",
        "......oWo.......",
        ".....oWRRo......",
        ".....oRRDo......",
        "....oWRRRDo.....",
        "....oRRRRDo.....",
        ".....oRRDo......",
        "......oDo.......",
        ".......o........",
        "................",
        "................",
        "................",
    ]
    pal = {"R": (230, 40, 44), "D": (150, 14, 26), "o": (80, 6, 14), "W": (255, 200, 190)}
    img = drawn(rows, pal)
    # faint glow around the crystal
    px = img.load()
    for x, y in [(6, 7), (10, 8), (5, 9), (11, 9), (8, 3), (8, 13), (7, 11), (9, 11)]:
        if px[x, y][3] == 0:
            px[x, y] = (255, 90, 80, 110)
    return img


def shard():
    img = recolor(vanilla("prismarine_shard"), [(0.0, (90, 6, 14)), (0.5, (200, 22, 30)), (1.0, (255, 120, 110))])
    return img


# id -> builder
ITEMS = {
    "red_rock_grit": lambda: recolor(own("iron_ore_dust"), ramp(0x9E3B2E, 0.4, 1.35, 0.15)),
    "cinnabar_flakes": cinnabar_flakes,
    "vermilion_powder": lambda: recolor(vanilla("redstone"), [(0.0, (110, 28, 14)), (0.5, (227, 66, 52)), (1.0, (255, 150, 90))]),
    "washed_vermilion": lambda: paint(recolor(vanilla("redstone"), [(0.0, (60, 12, 12)), (0.5, (150, 34, 30)), (1.0, (230, 90, 70))]),
                                      [(6, 6), (7, 5), (8, 7)], (255, 230, 220)),
    "vermilion_cake": vermilion_cake,
    "fine_vermilion": lambda: recolor(vanilla("sugar"), [(0.0, (190, 50, 36)), (0.5, (240, 80, 58)), (1.0, (255, 170, 140))]),
    "cinnabar_concentrate": lambda: recolor(own("redstone_concentrate"), ramp(0xB0303A, 0.4, 1.35, 0.2)),
    "purified_cinnabar": purified_cinnabar,
    "sulfur": lambda: recolor(vanilla("glowstone_dust"), [(0.0, (150, 130, 20)), (0.5, (232, 210, 58)), (1.0, (255, 250, 150))]),
    "red_silt": red_silt,
    "red_silt_brick": red_silt_brick,
    "signal_amalgam": signal_amalgam,
    "redstone_seed_crystal": seed_crystal,
    "raw_redstone_crystal": lambda: recolor(vanilla("amethyst_shard"), ramp(RED, 0.3, 1.5, 0.4)),
    "faceted_redstone_lattice": lattice,
    "charged_redstone_lattice": charged,
    "supercharged_redstone_lattice": supercharged,
    "stabilized_redstone_lattice": stabilized,
    "redstone_lattice_shard": shard,
}


def write(path, data, binary=False):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(data)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    MODELS.mkdir(parents=True, exist_ok=True)
    for name, build in ITEMS.items():
        img = build()
        assert img.size == (16, 16), name
        img.save(OUT / f"{name}.png", optimize=False)
        model = {"parent": "minecraft:item/generated", "textures": {"layer0": f"createevenmorerecipes:item/redstone/{name}"}}
        write(MODELS / f"{name}.json", json.dumps(model, indent=2) + "\n")
    print(f"wrote {len(ITEMS)} item textures and models")


if __name__ == "__main__":
    main()
