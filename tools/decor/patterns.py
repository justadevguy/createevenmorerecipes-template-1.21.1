"""Patterns gen_decor.py paints over a texture ("...+rivets:#c8a03c") and the frames of a blinking lamp. Add a pattern here: a function of
(x, y) in a 16x16 face that says how strongly the pattern colour (1.0), a shadow (-1.0) or nothing (0) goes there."""

from PIL import Image


def _rivets(x, y):
    for cx in (2, 12):
        for cy in (2, 12):
            if 0 <= x - cx <= 1 and 0 <= y - cy <= 1:
                return 1.0
            if 1 <= x - cx <= 2 and 1 <= y - cy <= 2:
                return -1.0
    return 0


PATTERNS = {
    "rivets": _rivets,
    "hazard": lambda x, y: 1.0 if (x + y) % 8 < 4 else 0,  # diagonal warning stripes
    "stripes": lambda x, y: 1.0 if x % 4 < 2 else 0,
    "bands": lambda x, y: 1.0 if y in (2, 3, 12, 13) else 0,
    "band": lambda x, y: 1.0 if 6 <= y <= 9 else 0,
    "frame": lambda x, y: 1.0 if x in (0, 15) or y in (0, 15) else -1.0 if x in (1, 14) or y in (1, 14) else 0,
    "grid": lambda x, y: 1.0 if x % 8 == 0 or y % 8 == 0 else 0,
    "checker": lambda x, y: 1.0 if (x // 4 + y // 4) % 2 else 0,
    "slats": lambda x, y: 1.0 if 2 <= x <= 13 and y % 4 == 1 else -1.0 if 2 <= x <= 13 and y % 4 == 2 else 0,
    "tread": lambda x, y: 1.0 if (x % 8 in (1, 2) and y % 8 in (1, 2, 3)) or (x % 8 in (4, 5, 6) and y % 8 == 5) else 0,
    "dots": lambda x, y: 1.0 if x % 4 == 1 and y % 4 == 1 else 0,
    "chevron": lambda x, y: 1.0 if (y + abs(x - 7.5)) % 8 < 3 else 0,
}


def paint(image, name, colour):
    """A copy of the first 16x16 frame with the pattern on it."""
    image = image.convert("RGBA").crop((0, 0, 16, 16))
    pixels = image.load()
    for x in range(16):
        for y in range(16):
            amount = PATTERNS[name](x, y)
            r, g, b, a = pixels[x, y]
            if amount and a:
                shade = (r + g + b) / 765  # keep some of the material's grain
                base = tuple(int(c * (0.75 + 0.4 * shade)) for c in colour) if amount > 0 else (r * 11 // 20, g * 11 // 20, b * 11 // 20)
                pixels[x, y] = (*(min(255, c) for c in base), a)
    return image


def blinking(image):
    """The texture above a dark copy of itself: the two frames of a blinking lamp."""
    on = image.convert("RGBA").crop((0, 0, 16, 16))
    off = Image.eval(on, lambda v: v * 2 // 5)
    off.putalpha(on.getchannel("A"))
    strip = Image.new("RGBA", (16, 32))
    strip.paste(on, (0, 0))
    strip.paste(off, (0, 16))
    return strip


def animation(times):
    """mcmeta of a blink: ticks on, ticks off, ticks on, ... (one number: on and off alike)."""
    times = [times, times] if isinstance(times, int) else times
    return {"animation": {"frames": [{"index": n % 2, "time": t} for n, t in enumerate(times)]}}
