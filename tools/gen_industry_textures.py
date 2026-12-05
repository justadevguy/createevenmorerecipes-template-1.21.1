#!/usr/bin/env python3
"""Generates the Industry update's item textures by recolouring this mod's own steel and Blazesteel textures.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_industry_textures.py

  hardened_steel_sheet / hardened_steel_gear  from item/steel_sheet.png / item/steel_gear.png: the steel's shading
                                              mapped onto a darker, bluish tempered-steel ramp, plus a faint heat-tint
                                              sheen (straw on the brightest pixels, violet-blue on the next band, in a
                                              diagonal so it reads as light across the metal).
  blazesteel_rod                              from item/steel_rod.png: luminance mapped onto Blazesteel's ember ramp,
                                              taken from item/blazesteel_sheet.png (the same colours as its other
                                              items).

The sources are committed PNGs of this mod, so a run is repeatable; the outputs are committed too. Later stages add
entries here when they add parts.
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ITEMS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/item"

# Tempered steel: a darker, bluer grey than Steel (position 0..1, (r, g, b)).
HARDENED = [(0.0, (14, 18, 28)), (0.35, (38, 48, 68)), (0.7, (74, 90, 120)), (1.0, (146, 166, 198))]
STRAW = (214, 178, 96)      # the colour of steel heated to ~230 C
TEMPER_BLUE = (92, 120, 196)  # and of steel tempered at ~300 C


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


def ramp_from_image(path):
    """A ramp from an image's distinct opaque colours, darkest first, evenly spaced."""
    img = Image.open(path).convert("RGBA")
    colours = sorted({p[:3] for p in img.getdata() if p[3] > 0}, key=luminance)
    return [(i / (len(colours) - 1), c) for i, c in enumerate(colours)]


def mix(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def recolour(img, ramp, sheen=False):
    """Maps each opaque pixel's luminance (stretched over the image's own range) onto the ramp; alpha is kept. With
    `sheen`, the brightest pixels pick up a faint temper tint along a diagonal band."""
    img = img.convert("RGBA")
    lums = [luminance(p) for p in img.getdata() if p[3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size)
    src, px = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                px[x, y] = (0, 0, 0, 0)
                continue
            t = (luminance(p) - lo) / span
            c = ramp_colour(ramp, t)
            if sheen and t > 0.45:
                band = (x + y) % 8
                tint = STRAW if band < 3 else TEMPER_BLUE if band < 6 else None
                if tint:
                    c = mix(c, tint, 0.16 * (t - 0.3))
            px[x, y] = c + (p[3],)
    return out


# ---------------------------------------------------------------------------------------------------------------
# Stage 1: Steel Crucible (+ Compressed), Heat Exchanger, Flare Stack. Block textures drawn from this mod's steel and
# Blazesteel sheet-block textures. Everything here is deterministic (a hash, no random).
# ---------------------------------------------------------------------------------------------------------------

BLOCKS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"


def steel_ramp():
    """The five steel sheet block colours, darkest first."""
    return [c for _, c in ramp_from_image(BLOCKS / "steel_sheet_block.png")]


def noise(x, y, salt=0):
    """A repeatable 0..1 value per pixel."""
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def new_image(fill=(0, 0, 0, 0)):
    return Image.new("RGBA", (16, 16), fill)


def rivet(px, x, y, ramp):
    """A raised rivet: bright head, dark shadow to the lower right."""
    px[x, y] = ramp[4] + (255,)
    if x + 1 < 16:
        px[x + 1, y] = ramp[1] + (255,)
    if y + 1 < 16:
        px[x, y + 1] = ramp[1] + (255,)


def crucible_base(ramp):
    """The foot plate: the steel sheet block with rivets along the edges."""
    img = new_image(ramp[2] + (255,))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 1)
            px[x, y] = (ramp[1] if v < 0.25 else ramp[3] if v > 0.85 else ramp[2]) + (255,)
    for i in range(16):  # bevel: light top-left edges, dark bottom-right
        px[i, 0] = ramp[3] + (255,)
        px[0, i] = ramp[3] + (255,)
        px[i, 15] = ramp[0] + (255,)
        px[15, i] = ramp[0] + (255,)
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12), (7, 2), (7, 12), (2, 7), (12, 7)):
        rivet(px, x, y, ramp)
    return img


def crucible_body(ramp):
    """Riveted plate: two panels with a seam through the middle, rivets down both sides of the seam."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 2)
            px[x, y] = (ramp[1] if v < 0.2 else ramp[3] if v > 0.9 else ramp[2]) + (255,)
    for x in range(16):
        px[x, 0] = ramp[3] + (255,)   # upper edge catches light
        px[x, 7] = ramp[0] + (255,)   # the seam
        px[x, 8] = ramp[3] + (255,)
        px[x, 15] = ramp[0] + (255,)
    for x in (1, 5, 9, 13):
        rivet(px, x, 4, ramp)
        rivet(px, x, 11, ramp)
    return img


def crucible_inside(ramp, ember):
    """Soot-black inside with a few glowing ember flecks."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 3)
            if v > 0.93:
                c = ember[2]
            elif v > 0.86:
                c = ember[1]
            elif v < 0.4:
                c = (20, 18, 19)
            else:
                c = (30, 27, 27)
            px[x, y] = c + (255,)
    return img


EMBER_ORANGE = [(70, 30, 18), (150, 56, 20), (240, 130, 40)]


def exchanger_side(ramp, glow):
    """Finned heat-exchanger wall: a steel frame round horizontal fins. `glow` is None or two colours (dim, bright)
    that light the slits between the fins."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 4)
            px[x, y] = (ramp[1] if v < 0.3 else ramp[2]) + (255,)
    for i in range(16):
        for edge in (0, 15):
            px[i, edge] = ramp[3 if edge == 0 else 0] + (255,)
            px[edge, i] = ramp[3 if edge == 0 else 0] + (255,)
    for fin in range(3):          # three slots, each framed by fin lips
        y = 3 + fin * 4
        for x in range(2, 14):
            px[x, y - 1] = ramp[4] + (255,)
            px[x, y] = ((glow[0] if glow else ramp[0]) if x not in (2, 13) else ramp[0]) + (255,)
            px[x, y + 1] = ((glow[1] if glow else ramp[0]) if 3 <= x <= 12 else ramp[0]) + (255,)
            px[x, y + 2] = ramp[1] + (255,)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px[x, y] = ramp[4] + (255,)
    return img


def exchanger_top(ramp, glow):
    """The top: a steel plate with a square vent grille, glowing when lit."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 5)
            px[x, y] = (ramp[1] if v < 0.3 else ramp[2]) + (255,)
    for i in range(16):
        px[i, 0] = ramp[3] + (255,)
        px[0, i] = ramp[3] + (255,)
        px[i, 15] = ramp[0] + (255,)
        px[15, i] = ramp[0] + (255,)
    for y in range(3, 13):
        for x in range(3, 13):
            bar = (x % 2 == 1)
            if bar:
                px[x, y] = ((glow[1] if (y + x) % 3 else glow[0]) if glow else ramp[0]) + (255,)
            else:
                px[x, y] = ramp[1] + (255,)
    for x in range(2, 14):
        px[x, 2] = ramp[4] + (255,)
        px[x, 13] = ramp[0] + (255,)
    return img


def flare_pipe(ramp):
    """A cylindrical stack: shaded vertical columns (x 5 to 10 are the visible strip), flanged bands, rivets."""
    img = new_image()
    px = img.load()
    shade = {5: 0, 6: 2, 7: 4, 8: 3, 9: 2, 10: 0}
    for y in range(16):
        for x in range(16):
            level = shade.get(x, 1)
            v = noise(x, y, 6)
            if v > 0.9:
                level = min(4, level + 1)
            px[x, y] = ramp[level] + (255,)
    for x in range(16):
        for y in (3, 4, 11, 12):
            px[x, y] = ramp[0 if y in (4, 12) else 4] + (255,)
    for x in (6, 9):
        px[x, 8] = ramp[4] + (255,)
    return img


def flare_tip(ramp):
    """The burner grating on the top of the stack: dark with a lattice and a soot ring."""
    img = new_image((22, 20, 20, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                px[x, y] = ramp[1] + (255,)
    for i in range(16):
        px[i, 0] = ramp[3] + (255,)
        px[0, i] = ramp[3] + (255,)
        px[i, 15] = ramp[0] + (255,)
        px[15, i] = ramp[0] + (255,)
    return img


def flare_flame():
    """Four animation frames (16 x 64) of a flame: red edge, orange body, yellow core, flickering height."""
    sheet = Image.new("RGBA", (16, 64), (0, 0, 0, 0))
    px = sheet.load()
    for frame in range(4):
        top = [3, 1, 2, 0][frame]
        for y in range(16):
            width = max(0.0, (y - top) / (16.0 - top))     # widest at the foot
            half = 1.0 + width * 5.0
            sway = (noise(y, frame, 7) - 0.5) * 2.4 * (1 - width)
            for x in range(16):
                d = abs(x + 0.5 - 8 - sway)
                if y < top or d > half:
                    continue
                f = d / half
                if f < 0.35 and y > top + 3:
                    c = (255, 232, 130)
                elif f < 0.7:
                    c = (255, 150, 40)
                else:
                    c = (214, 70, 24)
                px[x, frame * 16 + y] = c + (255,)
    return sheet


def stage1():
    ramp = steel_ramp()
    ember = [c for _, c in ramp_from_image(BLOCKS / "blazesteel_sheet_block.png")]
    # Crucible: steel, and the Compressed one in Blazesteel's ember colours (the same shapes, remapped by brightness).
    for name, colours, flecks in (("steel_crucible", ramp, EMBER_ORANGE), ("compressed_steel_crucible", ember, EMBER_ORANGE)):
        d = BLOCKS / name
        d.mkdir(exist_ok=True)
        crucible_base(colours).save(d / "base.png")
        crucible_body(colours).save(d / "body.png")
        crucible_inside(colours, flecks).save(d / "inside.png")
    # Heat Exchanger: cold, Heated (lava: orange slits) and Superheated (Molten Blaze: yellow-white slits).
    for state, glow in (("", None), ("_heated", ((196, 78, 18), (255, 170, 48))), ("_superheated", ((255, 176, 60), (255, 240, 170)))):
        exchanger_side(ramp, glow).save(BLOCKS / ("heat_exchanger_side" + state + ".png"))
        exchanger_top(ramp, glow).save(BLOCKS / ("heat_exchanger_top" + state + ".png"))
    # Flare Stack.
    d = BLOCKS / "flare_stack"
    d.mkdir(exist_ok=True)
    crucible_base(ramp).save(d / "base.png")
    flare_pipe(ramp).save(d / "pipe.png")
    flare_tip(ramp).save(d / "tip.png")
    flare_flame().save(d / "flame.png")
    (d / "flame.png.mcmeta").write_text('{\n  "animation": {\n    "frametime": 2\n  }\n}\n', encoding="utf-8")

# ---- Stage 3: Cryo Chiller, Red-hot Steel Sheet, Asphalt ---------------------------------------------------------------

BLOCKS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"

# Red-hot steel: the sheet's shading mapped onto a glowing ramp, white-hot at the highlights.
RED_HOT = [(0.0, (60, 8, 4)), (0.35, (168, 34, 10)), (0.7, (240, 112, 24)), (1.0, (255, 226, 150))]
# Frosted steel for the Cryo Chiller's frame, and its frozen vessel.
FROST_STEEL = [(0.0, (22, 38, 54)), (0.5, (70, 110, 142)), (1.0, (178, 216, 238))]
ICE_VESSEL = [(0.0, (60, 120, 176)), (0.5, (126, 190, 232)), (1.0, (226, 246, 255))]


def stage3_textures():
    import random
    recolour(Image.open(ITEMS / "steel_sheet.png"), RED_HOT).save(ITEMS / "red_hot_steel_sheet.png")

    out = BLOCKS / "cryo_chiller"
    out.mkdir(parents=True, exist_ok=True)
    steel_block = Image.open(BLOCKS / "steel_sheet_block.png")
    recolour(steel_block, FROST_STEEL).save(out / "casing.png")
    recolour(steel_block, ICE_VESSEL).save(out / "vessel.png")
    recolour(Image.open(ITEMS / "steel_sheet.png"), ICE_VESSEL).save(out / "blade.png")

    # Asphalt: dark grey with fine light aggregate specks (fixed seed, so a run is repeatable).
    rng = random.Random(3030)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            base = rng.choice((34, 36, 38, 40, 42))
            px[x, y] = (base, base, base + 2, 255)
    for _ in range(34):
        x, y = rng.randrange(16), rng.randrange(16)
        v = rng.choice((96, 112, 128, 150))
        px[x, y] = (v, v, v + 4, 255)
    for _ in range(10):
        x, y = rng.randrange(16), rng.randrange(16)
        px[x, y] = (22, 22, 24, 255)
    img.save(BLOCKS / "asphalt.png")


# ---- Stage 4: Salvager (+ Compressed), Enchantment Extractor ------------------------------------------------------------

def hazard_stripe(dark, light):
    """Diagonal warning stripes (a rim for the salvager's mouth)."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = (light if ((x + y) // 3) % 2 == 0 else dark) + (255,)
    for i in range(16):
        px[i, 0] = tuple(max(0, c - 40) for c in dark) + (255,)
        px[i, 15] = tuple(max(0, c - 40) for c in dark) + (255,)
    return img


def runic_plate(base, glow):
    """The extractor's lectern top: dark violet stone with a 4 x 4 grid of glowing glyph strokes (a hash picks them)."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 40)
            px[x, y] = (base[0] if v < 0.5 else base[1] if v < 0.9 else base[2]) + (255,)
    for i in range(16):
        px[i, 0] = base[2] + (255,)
        px[0, i] = base[2] + (255,)
        px[i, 15] = base[0] + (255,)
        px[15, i] = base[0] + (255,)
    for gy in range(3):
        for gx in range(3):
            ox, oy = 2 + gx * 4 + (1 if gx == 2 else 0), 2 + gy * 4 + (1 if gy == 2 else 0)
            # Four strokes per glyph out of a 3 x 3 cell, chosen by a hash.
            for k in range(4):
                h = int(noise(gx * 7 + k, gy * 5 + 1, 41) * 8)
                x0, y0 = ox + (h % 3), oy + ((h // 3) % 3)
                horizontal = noise(gx + k, gy, 42) < 0.5
                for d in range(2):
                    xx, yy = (x0 + d, y0) if horizontal else (x0, y0 + d)
                    if 1 <= xx <= 14 and 1 <= yy <= 14:
                        px[xx, yy] = glow[1 if d == 0 else 0] + (255,)
    return img


def crystal(ramp):
    """A faceted crystal: vertical facets in the ramp's shades with a bright left edge."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            facet = (x // 3 + (y // 5)) % 4
            level = (0.25, 0.6, 0.45, 0.85)[facet]
            if noise(x, y, 43) > 0.93:
                level = 1.0
            px[x, y] = ramp_colour(ramp, level) + (255,)
    return img


VIOLET_STEEL = [(0.0, (24, 20, 36)), (0.5, (66, 58, 94)), (1.0, (150, 138, 186))]
AMETHYST = [(0.0, (60, 28, 110)), (0.5, (146, 84, 214)), (1.0, (232, 196, 255))]
GLYPH = [(92, 214, 255), (224, 244, 255)]
PLATE_VIOLET = [(30, 22, 52), (44, 32, 74), (70, 52, 116)]


def stage4_textures():
    ramp = steel_ramp()
    ember = [c for _, c in ramp_from_image(BLOCKS / "blazesteel_sheet_block.png")]
    # Salvager: riveted steel casing and vessel wall, hazard rim, a bright saw blade. Compressed: the same in ember colours.
    sheet = Image.open(ITEMS / "steel_sheet.png")
    for name, colours, stripe, blade in (
            ("salvager", ramp, ((24, 24, 26), (232, 184, 36)), [(0.0, (110, 116, 126)), (1.0, (240, 244, 250))]),
            ("compressed_salvager", ember, ((30, 14, 10), (226, 98, 28)), ember_ramp_for(ember))):
        d = BLOCKS / name
        d.mkdir(exist_ok=True)
        crucible_base(colours).save(d / "casing.png")
        crucible_body(colours).save(d / "vessel.png")
        hazard_stripe(*stripe).save(d / "stripe.png")
        recolour(sheet, blade).save(d / "blade.png")
    # Enchantment Extractor.
    d = BLOCKS / "enchantment_extractor"
    d.mkdir(exist_ok=True)
    recolour(Image.open(BLOCKS / "steel_sheet_block.png"), VIOLET_STEEL).save(d / "casing.png")
    runic_plate(PLATE_VIOLET, GLYPH).save(d / "plate.png")
    crystal(AMETHYST).save(d / "runes.png")


def ember_ramp_for(ember):
    """A ramp (position 0..1) over the five ember colours, for recolouring the blade."""
    return [(i / (len(ember) - 1), c) for i, c in enumerate(ember)]


# ---- Stage 5: Pressure Forge, Mechanism Fabricator ----------------------------------------------------------------------
#   pressure_forge/casing    the Compressed Salvager's riveted plate in Blazesteel's ember colours (frame, top plate).
#   pressure_forge/stripe    ember hazard stripes (the lintels over the strike window).
#   pressure_forge/anvil     near-black iron with glowing ember cracks.
#   pressure_forge/hammer    the steel sheet block on Blazesteel's ramp (head and piston rods, the moving partial).
#   mechanism_fabricator/casing  the steel sheet block on a cool teal-steel ramp.
#   mechanism_fabricator/panel   a dark control wall with rows of LEDs.
#   mechanism_fabricator/arm     the steel sheet block on a bright pale-cyan ramp (the spinning assembly arm).

TEAL_STEEL = [(0.0, (14, 32, 40)), (0.5, (48, 98, 116)), (1.0, (150, 208, 224))]
BRIGHT_ARM = [(0.0, (46, 72, 84)), (1.0, (220, 242, 248))]
LED = [(92, 214, 255), (96, 230, 120), (240, 180, 60)]


def forge_anvil():
    """Dark iron with a few glowing ember cracks (a hash picks the pixels, so a run is repeatable)."""
    img = new_image()
    px = img.load()
    iron = [(16, 14, 14), (34, 30, 28), (58, 50, 46)]
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 51)
            px[x, y] = (iron[0] if v < 0.3 else iron[2] if v > 0.88 else iron[1]) + (255,)
    for i in range(16):
        px[i, 0] = iron[2] + (255,)
        px[0, i] = iron[2] + (255,)
        px[i, 15] = iron[0] + (255,)
        px[15, i] = iron[0] + (255,)
    # Cracks: short wandering runs, bright in the middle of each.
    for k in range(5):
        x, y = 2 + int(noise(k, 3, 52) * 12), 2 + int(noise(k, 7, 53) * 12)
        for step in range(5):
            colour = (255, 196, 80) if step in (1, 2) else (214, 84, 24)
            px[x, y] = colour + (255,)
            if noise(k, step, 54) < 0.5:
                x = min(14, x + 1)
            else:
                y = min(14, y + 1)
    return img


def fabricator_panel():
    """A dark teal control wall: a screen strip on top and rows of LEDs, some lit by a hash."""
    img = new_image()
    px = img.load()
    base = [(10, 24, 30), (20, 44, 54), (36, 72, 86)]
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 61)
            px[x, y] = (base[0] if v < 0.3 else base[2] if v > 0.9 else base[1]) + (255,)
    for i in range(16):
        px[i, 0] = base[2] + (255,)
        px[0, i] = base[2] + (255,)
        px[i, 15] = base[0] + (255,)
        px[15, i] = base[0] + (255,)
    for y in range(2, 5):  # the screen
        for x in range(2, 14):
            px[x, y] = (6, 14, 18, 255) if (x + y) % 5 else (60, 190, 220, 255)
    for row, y in enumerate((7, 10, 13)):
        for col, x in enumerate((3, 6, 9, 12)):
            lit = noise(col, row, 62) < 0.7
            colour = LED[int(noise(col, row, 63) * 3) % 3] if lit else (28, 50, 58)
            px[x, y] = colour + (255,)
            px[x + 1, y] = tuple(max(0, c - 70) for c in colour) + (255,)
    return img


def stage5_textures():
    ember = [c for _, c in ramp_from_image(BLOCKS / "blazesteel_sheet_block.png")]
    sheet = Image.open(BLOCKS / "steel_sheet_block.png")  # opaque, unlike the item sheet
    d = BLOCKS / "pressure_forge"
    d.mkdir(exist_ok=True)
    crucible_base(ember).save(d / "casing.png")
    hazard_stripe((30, 14, 10), (226, 98, 28)).save(d / "stripe.png")
    forge_anvil().save(d / "anvil.png")
    recolour(sheet, ember_ramp_for(ember)).save(d / "hammer.png")
    d = BLOCKS / "mechanism_fabricator"
    d.mkdir(exist_ok=True)
    recolour(Image.open(BLOCKS / "steel_sheet_block.png"), TEAL_STEEL).save(d / "casing.png")
    fabricator_panel().save(d / "panel.png")
    recolour(sheet, BRIGHT_ARM).save(d / "arm.png")


def main():
    stage1()
    for src, dst in (("steel_sheet", "hardened_steel_sheet"), ("steel_gear", "hardened_steel_gear")):
        recolour(Image.open(ITEMS / (src + ".png")), HARDENED, sheen=True).save(ITEMS / (dst + ".png"))
    ember = ramp_from_image(ITEMS / "blazesteel_sheet.png")
    recolour(Image.open(ITEMS / "steel_rod.png"), ember).save(ITEMS / "blazesteel_rod.png")
    stage3_textures()
    stage4_textures()
    stage5_textures()


# ---- Stage 2: Distillation Column ---------------------------------------------------------------------------------
# Block textures under block/distillation/, drawn over this mod's steel textures (block/steel_casing.png,
# block/steel_polished.png):
#   column_side    the base: the steel casing with a firebox grate glowing ember orange in its lower half.
#   column_top     the casing with the round collar the first segment sits in.
#   segment_side   a column shell (polished steel; the model uses u 2..14) with dark seams, rivets and a narrow
#                  sight glass, so a stack reads as one tall column.
#   segment_cap    the flanges and the tray ring (steel casing edge colours).
#   segment_top    the cap's top: a vapour vent.

BLOCKS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"
DISTILLATION = BLOCKS / "distillation"

EMBER = [(0.0, (60, 14, 6)), (0.4, (168, 52, 12)), (0.75, (236, 128, 34)), (1.0, (255, 214, 120))]
GLASS = [(0.0, (46, 70, 86)), (1.0, (168, 214, 232))]
DARK = (32, 34, 38, 255)
RIVET_HI = (154, 166, 184, 255)
RIVET_LO = (54, 58, 64, 255)


def distillation_textures():
    DISTILLATION.mkdir(parents=True, exist_ok=True)
    casing = Image.open(BLOCKS / "steel_casing.png").convert("RGBA")
    polished = Image.open(BLOCKS / "steel_polished.png").convert("RGBA")

    # column_side: a grate in the casing's inner panel (x 3..12, y 8..12), bars every other column.
    side = casing.copy()
    px = side.load()
    for y in range(8, 13):
        for x in range(3, 13):
            if x % 2 == 0:
                px[x, y] = DARK
            else:
                t = (y - 8) / 4.0
                px[x, y] = ramp_colour(EMBER, 0.35 + 0.6 * t) + (255,)
    for x in range(3, 13):
        px[x, 7] = DARK
        px[x, 13] = RIVET_LO
    side.save(DISTILLATION / "column_side.png")

    # column_top: a round collar (radius 6 rim, radius 4 opening) in the casing.
    top = casing.copy()
    px = top.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 4.2:
                px[x, y] = (24, 25, 28, 255) if d > 3.2 else (14, 14, 16, 255)
            elif d <= 6.2:
                px[x, y] = RIVET_HI if (x + y) % 5 == 0 else (110, 120, 134, 255)
    top.save(DISTILLATION / "column_top.png")

    # segment_side: polished steel shell in u 2..14, seams at its edges, a rivet row, a sight glass.
    seg = polished.copy()
    px = seg.load()
    for y in range(16):
        px[2, y] = DARK
        px[13, y] = (60, 64, 72, 255)
        for x in (0, 1, 14, 15):
            px[x, y] = (54, 58, 64, 255)
    for x in range(3, 13):
        if x % 3 == 0:
            px[x, 1] = RIVET_HI
            px[x, 14] = RIVET_HI
    for y in range(3, 13):
        px[7, y] = DARK
        px[9, y] = DARK
        px[8, y] = ramp_colour(GLASS, 1.0 - (y - 3) / 9.0) + (255,)
    px[8, 2] = DARK
    px[8, 13] = DARK
    seg.save(DISTILLATION / "segment_side.png")

    # segment_cap: the casing's border colours as a plain banded flange.
    cap = Image.new("RGBA", (16, 16))
    px = cap.load()
    src = casing.load()
    for y in range(16):
        for x in range(16):
            band = y % 4
            base = src[x, 0] if band == 0 else src[x, 1] if band in (1, 2) else src[x, 15]
            px[x, y] = base[:3] + (255,)
    cap.save(DISTILLATION / "segment_cap.png")

    # segment_top: the cap's top face, a vent grille in a ring.
    vent = cap.copy()
    px = vent.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 4.5:
                px[x, y] = DARK if y % 2 == 0 else (70, 76, 86, 255)
            elif d <= 5.5:
                px[x, y] = RIVET_HI
    vent.save(DISTILLATION / "segment_top.png")


if __name__ == "__main__":
    main()
    distillation_textures()
