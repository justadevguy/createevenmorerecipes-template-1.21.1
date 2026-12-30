"""TaCZ skins: the "color" of a guns_table / gun_mods_table line.
  "steel"                     a palette name
  (r, g, b)                   any tint
  {"color": name or (r, g, b), "pattern": "stripes" | "camo" | "splinter" | "bands" | "tips", "second": (r, g, b)}
"""
import zlib

from PIL import Image

PATTERNS = {
    "stripes": lambda x, y, s: (x + y) // s % 3 == 0,
    "bands": lambda x, y, s: x // s % 4 == 0,
    "camo": lambda x, y, s: zlib.crc32(b"%d,%d" % ((x + (y // s % 2) * s) // (2 * s), y // s)) % 3 == 0,
    "splinter": lambda x, y, s: ((x + 2 * y) // (2 * s) ^ (2 * x - y) // (3 * s)) % 3 == 0,
    "tips": lambda x, y, s: (x // s + y // s) % 7 == 0,
}


def tint(spec, palette):
    """The (r, g, b) the Frontline writers tint with."""
    colour = spec["color"] if isinstance(spec, dict) else spec
    return palette[colour][0] if isinstance(colour, str) else tuple(colour)


def overlay(files, spec):
    """Paints the second colour of a patterned skin over the already tinted textures."""
    if not isinstance(spec, dict) or "pattern" not in spec:
        return
    hit, second = PATTERNS[spec["pattern"]], spec["second"]
    for path in files:
        img = Image.open(path).convert("RGBA")
        step = max(1, img.width // 16)
        px = img.load()
        for y in range(img.height):
            for x in range(img.width):
                r, g_, b, a = px[x, y]
                if a and hit(x, y, step):
                    lum = (0.299 * r + 0.587 * g_ + 0.114 * b) / 255 * 1.5
                    px[x, y] = (*(min(255, int(c * lum)) for c in second), a)
        img.save(path)
