#!/usr/bin/env python3
"""Generates the Hardware update's part item textures and its 17 storage block textures.

Usage (from the repo root, needs Pillow):

    python3 tools/hardware/gen_part_textures.py

A. Items (textures/item/), written first because section B reads some of them:
  copper_wire / gold_wire        from item/steel_wire.png recoloured onto the colours of item/copper_offcuts.png /
                                 item/gold_offcuts.png.
  brass_gear                     from item/bronze_gear.png recoloured onto item/brass_offcuts.png's colours.
  iron_spring / steel_spring     drawn: a diagonal coil of six turns, colours of item/iron_rod.png / item/steel_rod.png.
  bronze_bushing                 drawn: a thick sleeve with a hole, colours of item/bronze_rod.png.
  steel_ball_bearing             drawn: outer race, eight balls, inner race, colours of item/steel_rod.png.
  steel_bolts                    drawn: three hex-head bolts with threads, colours of item/steel_rod.png.
B. Storage blocks (textures/block/hardware_storage/), a shared spruce-like wood palette defined below, metal colours
   taken from each part's own item texture:
  <metal>_<part>_keg_{side,top,bottom}   iron_nail_keg, bronze_rivet_keg, steel_bolt_keg
  <metal>_wire_spool_{side,end}          copper / gold / steel
  <metal>_rod_bundle_{side,end}          iron / bronze / steel / blazesteel
  <metal>_<gear|spring>_crate_{side,top} iron, bronze, steel, hardened_steel, brass gear crates; iron, steel spring crates

Sources are committed PNGs of this mod and everything is deterministic (a hash, no random), so a rerun changes nothing.
"""

import math
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
TEX = ROOT / "src/main/resources/assets/createevenmorerecipes/textures"
ITEMS = TEX / "item"
OUT = TEX / "block/hardware_storage"


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def colours_of(path):
    img = Image.open(path).convert("RGBA")
    return sorted({p[:3] for p in img.getdata() if p[3] > 0}, key=luminance)


def ramp_from_image(path):
    cs = colours_of(path)
    return [(i / (len(cs) - 1), c) for i, c in enumerate(cs)]


def pick(cs, n):
    """n colours spread evenly over a darkest-first list."""
    return [cs[round(i * (len(cs) - 1) / (n - 1))] for i in range(n)]


def recolour(img, ramp):
    img = img.convert("RGBA")
    lums = [luminance(p) for p in img.getdata() if p[3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size)
    src, px = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            px[x, y] = (0, 0, 0, 0) if p[3] == 0 else ramp_colour(ramp, (luminance(p) - lo) / span) + (p[3],)
    return out


def noise(x, y, salt=0):
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def new_image(fill=(0, 0, 0, 0)):
    return Image.new("RGBA", (16, 16), fill)


def put(px, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        px[x, y] = tuple(c[:3]) + (255,)


def rect(px, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            put(px, x, y, c)


def mix(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def save(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


# ---------------------------------------------------------------------------------------------------------------
# Palettes: 4 colours darkest first (d, m, l, h)
# ---------------------------------------------------------------------------------------------------------------
METAL = {
    "iron": pick(colours_of(ITEMS / "iron_rod.png"), 4),
    "steel": pick(colours_of(ITEMS / "steel_rod.png"), 4),
    "bronze": pick(colours_of(ITEMS / "bronze_rod.png"), 4),
    "copper": pick(colours_of(ITEMS / "copper_offcuts.png"), 4),
    "gold": pick(colours_of(ITEMS / "gold_offcuts.png"), 4),
    "brass": pick(colours_of(ITEMS / "brass_offcuts.png"), 4),
}
OUTLINE = (24, 20, 18)

# Spruce-like wood: darkest first
WOOD = [(58, 42, 24), (86, 63, 36), (104, 78, 47), (121, 91, 54), (140, 106, 63)]


# ---------------------------------------------------------------------------------------------------------------
# A. Items
# ---------------------------------------------------------------------------------------------------------------
def make_wire(metal):
    src = Image.open(ITEMS / "steel_wire.png")
    return recolour(src, ramp_from_image(ITEMS / f"{metal}_offcuts.png"))


def make_brass_gear():
    return recolour(Image.open(ITEMS / "bronze_gear.png"), ramp_from_image(ITEMS / "brass_offcuts.png"))


def make_bushing():
    d, m, l, h = METAL["bronze"]
    img = new_image()
    px = img.load()

    def ell(x, y, cx, cy, rx, ry):
        return ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2 <= 1.0

    for y in range(16):
        for x in range(16):
            top = ell(x, y, 8, 5.0, 6.5, 3.8)
            bot = ell(x, y, 8, 10.0, 6.5, 3.8)
            body = (y + 0.5 >= 5.0 and y + 0.5 <= 10.0 and abs(x + 0.5 - 8) <= 6.5)
            if top or bot or body:
                # shading across the sleeve: bright on the left, dark on the right
                u = (x + 0.5 - 8) / 6.5
                c = h if u < -0.55 else l if u < -0.1 else m if u < 0.45 else d
                if ell(x, y, 8, 5.0, 6.5, 3.8):
                    c = h if u < -0.2 else l
                put(px, x, y, c)
    # hole through the top face: dark bore with its far wall lit
    for y in range(16):
        for x in range(16):
            if ell(x, y, 8, 5.0, 3.6, 2.4):
                put(px, x, y, OUTLINE if y + 0.5 < 5.8 else mix(d, m, 0.6))
    return outline(img, OUTLINE)


def outline(img, c):
    """A one pixel dark outline around the opaque pixels (drawn into the transparent neighbours)."""
    src = img.load()
    out = img.copy()
    op = out.load()
    for y in range(16):
        for x in range(16):
            if src[x, y][3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and src[nx, ny][3]:
                        op[x, y] = c + (255,)
                        break
    return out


def make_ball_bearing():
    d, m, l, h = METAL["steel"]
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            r = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if r > 7.0:
                continue
            if r < 1.9:
                put(px, x, y, OUTLINE)            # bore
            elif r < 3.3:
                put(px, x, y, l if (x + y) % 5 else h)  # inner race
            elif r < 4.9:
                put(px, x, y, d)                  # ball track, dark between the balls
            elif r < 6.4:
                put(px, x, y, m if x + y > 15 else l)   # outer race
            else:
                put(px, x, y, d)                  # outer edge
    for k in range(8):
        a = k * math.pi / 4 + math.pi / 8
        cx, cy = 8 + 4.1 * math.cos(a), 8 + 4.1 * math.sin(a)
        bx, by = int(round(cx - 0.5)), int(round(cy - 0.5))
        for dx in (0, 1):
            for dy in (0, 1):
                put(px, bx + dx, by + dy, l)
        put(px, bx, by, h)
        put(px, bx + 1, by + 1, m)
    # inner bore edge ring
    for y in range(16):
        for x in range(16):
            r = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if 1.9 <= r < 2.5:
                put(px, x, y, m)
    return outline(img, OUTLINE)


def make_bolts():
    d, m, l, h = METAL["steel"]
    img = new_image()
    px = img.load()
    for x0, y0 in ((0, 1), (6, 4), (11, 1)):
        w = 4
        # hex head: 2 rows, with the corners cut
        rect(px, x0 + 1, y0, x0 + w - 2, y0, h)
        rect(px, x0, y0 + 1, x0 + w - 1, y0 + 1, l)
        put(px, x0, y0 + 1, m)
        rect(px, x0, y0 + 2, x0 + w - 1, y0 + 2, m)
        rect(px, x0 + 1, y0 + 3, x0 + w - 2, y0 + 3, d)
        # threaded shank, 2 wide, alternating thread rows
        for i in range(8):
            yy = y0 + 4 + i
            put(px, x0 + 1, yy, l if i % 2 == 0 else m)
            put(px, x0 + 2, yy, m if i % 2 == 0 else d)
        put(px, x0 + 1, y0 + 12, d)
        put(px, x0 + 2, y0 + 12, d)
    return outline(img, OUTLINE)


def make_spring2(metal):
    d, m, l, h = METAL[metal]
    img = new_image()
    px = img.load()
    # Five turns of a coil seen from the side. Each front stroke is a two pixel thick diagonal rising to the right;
    # a dark back stroke at the right end drops to the start of the next turn, so the whole reads as a helix.
    for k in range(5):
        y = 2 + 3 * k
        for i in range(10):
            x = 3 + i
            yy = y + 3 - (i * 3 + 4) // 9
            put(px, x, yy, h if i in (1, 2) else l)
            put(px, x, yy + 1, m if i < 8 else d)
        put(px, 13, y + 1, d)
        put(px, 13, y + 2, d)
        put(px, 13, y + 3, m)
    return outline(img, OUTLINE)


# ---------------------------------------------------------------------------------------------------------------
# B. Storage blocks
# ---------------------------------------------------------------------------------------------------------------
def part_palette(item_png, n=5):
    return pick(colours_of(item_png), n)


def heap(px, x0, y0, x1, y1, pal, salt):
    """Parts heaped in a region: each pixel a noisy pick of the part's colours, lit from the top left."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            n = noise(x, y, salt)
            lit = 0.18 * ((x1 - x) + (y1 - y)) / max(1, (x1 - x0) + (y1 - y0))
            i = int(min(len(pal) - 1, max(0, (n * 0.8 + (0.2 - lit)) * len(pal))))
            put(px, x, y, pal[i])


def wood_tile(salt, vertical=True):
    """A plank texture: boards 4 wide with a dark seam and grain streaks."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            a, b = (x, y) if vertical else (y, x)
            board = a // 4
            c = 2 + (1 if board % 2 else 0) + (1 if noise(a, b // 3, salt + board) > 0.7 else 0)
            if noise(a, b, salt) > 0.82:
                c -= 1
            if a % 4 == 0:
                c = 0
            put(px, x, y, WOOD[max(0, min(4, c))])
    return img


def keg(name, metal, part_png, salt):
    d, m, l, h = METAL[metal]
    # side: vertical staves, two hoops
    side = wood_tile(salt)
    px = side.load()
    for hy in (1, 12):
        for x in range(16):
            put(px, x, hy, h if x % 5 else l)
            put(px, x, hy + 1, l)
            put(px, x, hy + 2, m)
            put(px, x, hy + 3, d)
    save(side, OUT / f"{name}_side.png")
    # top: wood rim ring, the dark inside filled with the parts
    top = new_image()
    px = top.load()
    for y in range(16):
        for x in range(16):
            r = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            edge = max(abs(x - 7.5), abs(y - 7.5))
            if r > 7.9 and edge > 7:
                put(px, x, y, WOOD[1])
            elif r > 6.3:
                put(px, x, y, WOOD[3] if (x + y) % 7 else WOOD[4])
            elif r > 5.6:
                put(px, x, y, mix(l, d, 0.4))   # metal hoop edge peeking over the rim
            else:
                pass
    pal = part_palette(part_png)
    for y in range(16):
        for x in range(16):
            if math.hypot(x + 0.5 - 8, y + 0.5 - 8) <= 5.6:
                n = noise(x, y, salt + 9)
                i = int(n * len(pal))
                c = pal[min(i, len(pal) - 1)]
                if n < 0.25:
                    c = mix(c, OUTLINE, 0.5)
                put(px, x, y, c)
    save(top, OUT / f"{name}_top.png")
    # bottom: plain closed lid with a hoop ring
    bot = wood_tile(salt + 4, vertical=False)
    px = bot.load()
    for y in range(16):
        for x in range(16):
            r = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if 5.2 < r < 6.4:
                put(px, x, y, m if (x + y) % 3 else l)
    save(bot, OUT / f"{name}_bottom.png")


def spool(name, metal, salt):
    d, m, l, h = METAL[metal]
    side = new_image()
    px = side.load()
    for y in range(16):
        for x in range(16):
            if y < 3 or y > 12:
                top_edge = y in (0, 15)
                c = WOOD[4] if y == 0 or y == 13 else WOOD[2]
                if y == 2 or y == 15:
                    c = WOOD[0]
                if y == 1 or y == 14:
                    c = WOOD[3]
                if noise(x, y, salt) > 0.85:
                    c = WOOD[1]
                put(px, x, y, c)
            else:
                band = (y - 3) % 3
                c = (l, m, d)[band]
                if band == 0 and noise(x, y, salt) > 0.55:
                    c = h
                if noise(x // 2, y, salt + 3) > 0.9:
                    c = mix(c, h, 0.4)
                put(px, x, y, c)
    save(side, OUT / f"{name}_side.png")
    end = new_image()
    px = end.load()
    for y in range(16):
        for x in range(16):
            r = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            ring = int(r)
            c = WOOD[2 + (1 if ring % 2 else 0)]
            if noise(x, y, salt) > 0.8:
                c = WOOD[1]
            if x in (0, 15) or y in (0, 15):
                c = WOOD[0]
            elif x in (1, 14) or y in (1, 14):
                c = WOOD[4]
            if r < 1.9:
                c = OUTLINE
            elif r < 3.0:
                c = WOOD[0]
            elif r < 4.0:
                c = mix(m, d, 0.3) if r > 3.5 else m   # wire end wound round the core
            put(px, x, y, c)
    save(end, OUT / f"{name}_end.png")


def rod_bundle(name, metal, salt):
    d, m, l, h = METAL[metal]
    side = new_image()
    px = side.load()
    for y in range(16):
        for x in range(16):
            u = x % 2
            c = (l, m)[u]
            if x % 4 == 0 and noise(x, y // 3, salt) > 0.5:
                c = h
            put(px, x, y, c)
    # leather strap, two bands with a buckle stud
    strap = [(46, 32, 22), (82, 58, 38), (104, 76, 50), (46, 32, 22)]
    for sy in (3, 10):
        for x in range(16):
            for i in range(4):
                put(px, x, sy + i, strap[i])
        put(px, 8, sy + 1, (200, 180, 120))
        put(px, 9, sy + 2, (110, 90, 50))
    save(side, OUT / f"{name}_side.png")
    end = new_image(OUTLINE + (255,))
    px = end.load()
    for gy in range(4):
        for gx in range(4):
            x0, y0 = gx * 4, gy * 4
            # a round 4x4 rod end
            for dx in range(4):
                for dy in range(4):
                    if (dx in (0, 3)) and (dy in (0, 3)):
                        continue
                    put(px, x0 + dx, y0 + dy, m)
            put(px, x0 + 1, y0, l)
            put(px, x0 + 2, y0, l)
            put(px, x0 + 1, y0 + 1, h)
            put(px, x0, y0 + 1, l)
            put(px, x0 + 3, y0 + 2, d)
            put(px, x0 + 2, y0 + 3, d)
            put(px, x0 + 1, y0 + 3, d)
            put(px, x0 + 3, y0 + 1, m)
    save(end, OUT / f"{name}_end.png")


def crate(name, part_png, salt):
    pal = part_palette(part_png)
    side = new_image()
    px = side.load()
    # inside the frame: dark backing, then parts heaped behind the gaps
    for y in range(16):
        for x in range(16):
            put(px, x, y, mix(OUTLINE, WOOD[0], 0.5))
    heap(px, 2, 4, 13, 11, pal, salt)
    # slats at the rows below, gaps keep the parts visible
    for y in range(2, 14):
        slat = y in (2, 3, 4, 7, 8, 9, 12, 13)
        if slat:
            for x in range(2, 14):
                c = WOOD[3 if y in (2, 7, 12) else 2]
                if y in (4, 9, 13):
                    c = WOOD[1]
                if noise(x, y, salt + 5) > 0.86:
                    c = WOOD[1]
                put(px, x, y, c)
    # frame: corner posts and top/bottom rails
    for x in range(16):
        for y in (0, 1, 14, 15):
            c = WOOD[4] if y == 0 else WOOD[3] if y == 1 else WOOD[1] if y == 14 else WOOD[0]
            put(px, x, y, c)
    for y in range(2, 14):
        for x in (0, 1, 14, 15):
            c = WOOD[3] if x in (1, 14) else WOOD[4] if x == 0 else WOOD[0]
            if x == 1:
                c = WOOD[4]
            put(px, x, y, c)
    # nail heads on the posts
    for y in (3, 12):
        put(px, 0, y, (170, 170, 175))
        put(px, 15, y, (110, 110, 115))
    save(side, OUT / f"{name}_side.png")
    top = new_image()
    px = top.load()
    rect(px, 0, 0, 15, 15, WOOD[3])
    rect(px, 2, 2, 13, 13, OUTLINE)
    heap(px, 2, 2, 13, 13, pal, salt + 1)
    for i in range(16):
        put(px, i, 0, WOOD[4])
        put(px, i, 15, WOOD[0])
        put(px, 0, i, WOOD[4])
        put(px, 15, i, WOOD[0])
    for pos in range(2, 14):
        put(px, pos, 1, WOOD[2])
        put(px, 1, pos, WOOD[3])
        put(px, 14, pos, WOOD[2])
        put(px, pos, 14, WOOD[1])
    save(top, OUT / f"{name}_top.png")


def main():
    # A. items
    save(make_wire("copper"), ITEMS / "copper_wire.png")
    save(make_wire("gold"), ITEMS / "gold_wire.png")
    save(make_brass_gear(), ITEMS / "brass_gear.png")
    save(make_spring2("iron"), ITEMS / "iron_spring.png")
    save(make_spring2("steel"), ITEMS / "steel_spring.png")
    save(make_bushing(), ITEMS / "bronze_bushing.png")
    save(make_ball_bearing(), ITEMS / "steel_ball_bearing.png")
    save(make_bolts(), ITEMS / "steel_bolts.png")
    # B. storage blocks
    keg("iron_nail_keg", "iron", ITEMS / "iron_nails.png", 1)
    keg("bronze_rivet_keg", "bronze", ITEMS / "bronze_rivets.png", 2)
    keg("steel_bolt_keg", "steel", ITEMS / "steel_bolts.png", 3)
    METAL["titanium"] = [(58, 61, 77), (105, 111, 136), (158, 166, 194), (205, 212, 234)]
    keg("titanium_bolt_keg", "titanium", ITEMS / "titanium_bolts.png", 7)
    spool("copper_wire_spool", "copper", 4)
    spool("gold_wire_spool", "gold", 5)
    spool("steel_wire_spool", "steel", 6)
    for i, metal in enumerate(("iron", "bronze", "steel", "titanium", "blazesteel")):
        if metal == "blazesteel":
            METAL["blazesteel"] = pick(colours_of(ITEMS / "blazesteel_rod.png"), 4)
        rod_bundle(f"{metal}_rod_bundle", metal, 10 + i)
    for i, (n, png) in enumerate((("iron_gear", "iron_gear"), ("bronze_gear", "bronze_gear"),
                                  ("steel_gear", "steel_gear"), ("hardened_steel_gear", "hardened_steel_gear"),
                                  ("titanium_gear", "titanium_gear"),
                                  ("brass_gear", "brass_gear"), ("iron_spring", "iron_spring"),
                                  ("steel_spring", "steel_spring"), ("titanium_spring", "titanium_spring"))):
        crate(f"{n}_crate", ITEMS / f"{png}.png", 20 + i)


if __name__ == "__main__":
    main()
