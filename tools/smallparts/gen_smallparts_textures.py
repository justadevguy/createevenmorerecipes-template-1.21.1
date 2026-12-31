#!/usr/bin/env python3
"""Bits & Bobs: draws the 16x16 item icons and item models of every small part (22 forms x 8 metals).

One pixel-art shape per FORM (shade index 0 = darkest outline ... 4 = highlight); each metal renders the same shape
through its own 5-colour ramp (`forms.METALS[i]["ramp"]`), so only the colours tell the metals apart.

Writes (deterministic; a rerun changes nothing):
  src/main/resources/assets/createevenmorerecipes/textures/item/<metal>_<form>.png
  src/main/resources/assets/createevenmorerecipes/models/item/<metal>_<form>.json
`python3 tools/smallparts/gen_smallparts_textures.py --sheet PATH` also writes a contact sheet (22 x 8, 6x) for a look.
Pillow is the only non-stdlib dependency.

How a shape is drawn: a canvas maps (x, y) -> shade (int) or AUTO ('#'). Auto pixels get a darkest outline where they touch
empty space, a bright bevel where the pixel above/left is outline, a dark bevel where the pixel below/right is outline and
a middle shade elsewhere. Explicit ints are kept as they are.
"""
import argparse
import json
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import forms  # noqa: E402
from PIL import Image  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX_DIR = ASSETS / "textures/item"
MODEL_DIR = ASSETS / "models/item"
AUTO = "#"
SIZE = 16


# ---------------------------------------------------------------- canvas helpers
def disc(c, cx, cy, r, v=AUTO):
    for y in range(SIZE):
        for x in range(SIZE):
            if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r:
                c[(x, y)] = v


def ellipse(c, cx, cy, rx, ry, v=AUTO):
    for y in range(SIZE):
        for x in range(SIZE):
            if ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2 <= 1.0:
                c[(x, y)] = v


def erase_ellipse(c, cx, cy, rx, ry):
    for y in range(SIZE):
        for x in range(SIZE):
            if ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2 <= 1.0:
                c.pop((x, y), None)


def rect(c, x0, y0, x1, y1, v=AUTO):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            c[(x, y)] = v


def ascii_art(c, rows, ox=0, oy=0, key=None):
    """Paint rows of text: '.' skips, '#' is auto, a digit is an explicit shade."""
    for dy, row in enumerate(rows):
        for dx, ch in enumerate(row):
            if ch == ".":
                continue
            c[(ox + dx, oy + dy)] = AUTO if ch == "#" else int(ch)


def finish(c):
    """Resolve AUTO pixels into shade indices."""
    edge = set()
    for (x, y), v in c.items():
        if v == AUTO and any((x + dx, y + dy) not in c for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            edge.add((x, y))

    def dark(p):
        return p not in c or p in edge or c[p] == 0

    out = {}
    for (x, y), v in c.items():
        if v != AUTO:
            out[(x, y)] = v
        elif (x, y) in edge:
            out[(x, y)] = 0
        else:
            hi = int(dark((x, y - 1))) + int(dark((x - 1, y)))
            lo = int(dark((x, y + 1))) + int(dark((x + 1, y)))
            out[(x, y)] = 4 if hi == 2 else 3 if hi == 1 and not lo else 1 if lo and not hi else 2
    return out


# ---------------------------------------------------------------- the 13 forms
SQ2 = math.sqrt(2.0)


def orect(c, cx, cy, length, width, v=AUTO):
    """Rectangle whose axis runs up-right (45 deg): `length` along the axis, `width` across it."""
    for y in range(SIZE):
        for x in range(SIZE):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            along, across = (dx - dy) / SQ2, (dx + dy) / SQ2
            if abs(along) <= length / 2.0 and abs(across) <= width / 2.0:
                c[(x, y)] = v


def washer():
    c = {}
    disc(c, 8, 8, 6.1)
    erase_ellipse(c, 8, 8, 2.1, 2.1)
    return c


def lock_washer():
    front, back = {}, {}
    disc(front, 7.5, 6.0, 5.8)
    erase_ellipse(front, 7.5, 6.0, 2.4, 2.4)
    disc(back, 7.5, 8.5, 5.8)
    erase_ellipse(back, 7.5, 8.5, 2.4, 2.4)
    for (x, y) in list(front):                     # diagonal slit towards the upper right
        dx, dy = x + 0.5 - 7.5, y + 0.5 - 6.0
        if dx > 0 and abs(dx + dy) <= 1.5:
            del front[(x, y)]
    for (x, y) in list(back):
        dx, dy = x + 0.5 - 7.5, y + 0.5 - 8.5
        if dx > 0 and abs(dx + dy) <= 1.5:
            del back[(x, y)]
    out = {p: min(v, 1) for p, v in finish(back).items()}
    out.update(finish(front))
    return out


def shim():
    c = {}
    for (x0, y0) in ((1, 2), (2, 8)):
        rect(c, x0, y0, x0 + 12, y0 + 4)
        # two small notches along the top edge
        for nx in (x0 + 3, x0 + 9):
            c.pop((nx, y0), None)
            c.pop((nx + 1, y0), None)
    return c


def circlip():
    c = {}
    disc(c, 8, 9.5, 6.4)
    erase_ellipse(c, 8, 9.5, 3.3, 3.3)
    for (x, y) in list(c):
        if y < 9 and 6 <= x <= 9:
            del c[(x, y)]
    # eyelet lugs on the two gap ends, each with a one-pixel hole
    rect(c, 3, 1, 5, 3)
    rect(c, 10, 1, 12, 3)
    c.pop((4, 2), None)
    c.pop((11, 2), None)
    return c


def _bar(out, cx, cy, rows, clip=True):
    """Diagonal bar going up-right: step i is centred on (cx + i, cy - i) and rows[i] is its run of shades."""
    for i, run in enumerate(rows):
        w = len(run)
        for d, v in enumerate(run):
            x, y = cx + i - w // 2 + d, cy - i
            if v is not None and (not clip or (0 <= x < SIZE and 0 <= y < SIZE)):
                out[(x, y)] = v


def screw():
    c = {}
    disc(c, 4.5, 11.5, 3.5)                         # round head at the lower left
    out = finish(c)
    for p in ((3, 10), (4, 11), (5, 12)):           # slot across the head
        out[p] = 0
    # threaded shank (highlight swaps sides every step = zig-zag) and a point
    rows = [(0, 4, 3, 1, 0) if i % 2 == 0 else (0, 1, 3, 4, 0) for i in range(7)]
    rows += [(0, 2, 0), (0,)]
    _bar(out, 7, 8, rows)
    return out


def hex_nut():
    rows = {2: (4, 11), 3: (2, 13), 4: (1, 14), 5: (1, 14), 6: (2, 13), 7: (4, 11)}
    out = {}
    for y in (5, 6, 7):                            # side wall under the face, three panels
        a, b = rows[y]
        for dy in (1, 2, 3):
            for x in range(a, b + 1):
                out[(x, y + dy)] = 1
    for (x, y), v in list(out.items()):
        if (x, y + 1) not in out:
            out[(x, y)] = 0
    for x in (1, 14):
        for y in (5, 6, 7, 8):
            out[(x, y)] = 0
    for x in (4, 11):
        for y in (8, 9, 10):
            out[(x, y)] = 0
    top = {}
    for y, (a, b) in rows.items():
        rect(top, a, y, b, y)
    out.update(finish(top))
    for p in ((6, 4), (7, 4), (8, 4), (9, 4), (7, 3), (8, 3), (7, 5), (8, 5)):   # the round hole
        out[p] = 0
    return out


def blind_rivet():
    head, tube = {}, {}
    orect(head, 4.5, 11.5, 3.4, 9.0)                # wide flat head across the axis, lower left
    orect(tube, 8.0, 8.0, 6.4, 4.6)                 # hollow tube body along the axis
    out = finish(head)
    t = finish(tube)
    for (x, y) in t:                                # tube mouth: the end furthest from the head
        if ((x + 0.5 - 8.0) - (y + 0.5 - 8.0)) / SQ2 > 1.9 and t[(x, y)] != 0:
            t[(x, y)] = 1
    out.update(t)
    for (x, y) in tube:                             # dark rim of the mouth
        if ((x + 0.5 - 8.0) - (y + 0.5 - 8.0)) / SQ2 > 2.4:
            out[(x, y)] = 0
    for i in range(3):                              # the thin bright mandrel pin out the back
        out[(11 + i, 5 - i)] = 4
        out[(12 + i, 5 - i)] = 0
    out[(14, 2)] = 4
    out[(15, 1)] = 3
    out[(15, 0)] = 0
    return {p: v for p, v in out.items() if 0 <= p[0] < SIZE and 0 <= p[1] < SIZE}


def ferrule():
    c = {}
    shade = [0, 4, 3, 3, 2, 2, 1, 0]               # body: column shading gives the round look
    for y in range(5, 11):
        for i, x in enumerate(range(4, 12)):
            c[(x, y)] = shade[i]
    rim = [0, 3, 4, 3, 3, 2, 2, 2, 2, 1, 1, 0]     # flared rim, wider and rounded at the bottom
    for y in range(11, 14):
        for i, x in enumerate(range(2, 14)):
            if y == 13 and i in (0, 11):
                continue
            c[(x, y)] = rim[i]
    for x in range(3, 13):
        c[(x, 14)] = 0
        c[(x, 11)] = 1
    for x in (2, 13):
        c[(x, 11)] = 0
    ellipse(c, 8, 4.5, 4.0, 2.2, 3)                # the open mouth
    for p in ((6, 4), (7, 4), (8, 4), (9, 4), (7, 3), (8, 3), (7, 5), (8, 5)):
        c[p] = 0
    for x in range(4, 12):
        c.setdefault((x, 2), 0)
    return c


def stud():
    out = {}
    thread = [(0, 4, 3, 1, 0), (0, 1, 1, 1, 0), (0, 4, 3, 1, 0)]
    rows = ([(0, 0, 3, 0)] + thread + [(0, 4, 3, 2, 0), (0, 4, 3, 2, 0), (0, 4, 3, 2, 0)] + thread[::-1]
            + [(0, 0, 2, 0)])
    _bar(out, 2, 13, rows)
    return out


def threaded_rod():
    out = {}
    rows = [(0, 4, 0) if i % 2 == 0 else (0, 1, 0) for i in range(16)]
    _bar(out, 0, 15, rows)
    for i in range(1, 15, 2):                       # thread crests poke out of the outline
        for x in (i + 2, i - 2):
            if 0 <= x < SIZE:
                out.setdefault((x, 15 - i), 1)
    return out


def staple():
    c = {}
    rect(c, 2, 3, 13, 5)
    rect(c, 2, 3, 4, 13)
    rect(c, 11, 3, 13, 13)
    return c


def cotter_pin():
    c = {}
    ellipse(c, 8, 4, 3.6, 3.2)                     # the eye
    erase_ellipse(c, 8, 4, 1.2, 1.1)
    out = finish(c)
    shades_l = (0, 3, 1)                           # two legs, the right one longer, bent apart at the bottom
    shades_r = (0, 2, 0)
    for y in range(7, 15):
        offl = 0 if y <= 10 else -(y - 10)
        offr = 0 if y <= 11 else (y - 11)
        if y <= 13:
            for i, s in enumerate(shades_l):
                out[(5 + i + offl, y)] = s
        if y <= 14:
            for i, s in enumerate(shades_r):
                out[(8 + i + offr, y)] = s
    return out


def hook_and_eye():
    c = {}
    rect(c, 4, 1, 6, 11)                           # hook: a J of 3-wide wire
    rect(c, 0, 8, 2, 11)
    rect(c, 0, 11, 6, 13)
    for x, y in ((0, 13), (6, 13)):
        c.pop((x, y), None)
    disc(c, 12.5, 5.0, 3.6)                        # eye: a closed loop on a stem
    erase_ellipse(c, 12.5, 5.0, 1.1, 1.1)
    rect(c, 11, 9, 13, 14)
    return c


# ---------------------------------------------------------------- chat 2: gears, rings, bearings
def toothed(c, cx, cy, r_body, r_out, teeth, sharp=0.2, v=AUTO):
    """A toothed wheel: a body disc of radius `r_body` plus `teeth` teeth reaching `r_out` (a tooth is where cos(teeth x
    angle) beats `sharp`, so a higher `sharp` makes thinner teeth)."""
    for y in range(SIZE):
        for x in range(SIZE):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            r = math.hypot(dx, dy)
            if r <= r_body or (r <= r_out and math.cos(teeth * math.atan2(dy, dx)) > sharp):
                c[(x, y)] = v


def bevel_gear():
    c = {}
    toothed(c, 8, 8, 5.6, 7.5, 8, -0.15)
    disc(c, 8, 8, 4.2, 3)                          # the lighter conical face
    disc(c, 8, 8, 2.6, 2)
    erase_ellipse(c, 8, 8, 1.2, 1.2)
    return c


def worm_gear():
    c = {}
    toothed(c, 8, 8, 6.1, 7.5, 12, 0.35)
    disc(c, 8, 8, 4.0, 1)                          # a recessed web, then a raised hub
    disc(c, 8, 8, 3.1, AUTO)
    erase_ellipse(c, 8, 8, 1.4, 1.4)
    return c


def helical_gear():
    c = {}
    rect(c, 1, 4, 11, 12)                          # the gear body seen from the side
    rect(c, 12, 7, 15, 9)                          # shaft stub
    out = finish(c)
    for y in range(5, 12):                         # slanted tooth grooves
        for x in range(2, 11):
            if (x + y) % 3 == 0:
                out[(x, y)] = 0
            elif (x + y) % 3 == 1:
                out[(x, y)] = 3
    for y in range(4, 13):
        out[(11, y)] = 0
        out[(1, y)] = 0
    return out


def rack():
    c = {}
    rect(c, 0, 8, 15, 12)                          # the bar
    for x in range(0, 16, 4):                      # square teeth along the top
        rect(c, x, 4, x + 1, 7)
    out = finish(c)
    for x in range(0, 16):
        out[(x, 12)] = 0
    return out


def sprocket():
    c = {}
    toothed(c, 8, 8, 5.4, 7.6, 10, 0.0)
    erase_ellipse(c, 8, 8, 1.7, 1.7)               # hub hole
    return c


def piston_ring():
    c = {}
    ellipse(c, 8, 8.5, 7.2, 5.0)
    erase_ellipse(c, 8, 8.5, 3.9, 2.0)
    for y in range(8, 15):                         # the gap, cut in the right front
        for x in range(11, 16):
            if x - 11 <= 1 + (y - 8) // 3:
                c.pop((x, y), None)
    return c


def collar():
    c = {}
    rect(c, 2, 7, 13, 12)                          # the band
    ellipse(c, 8, 6.5, 6.0, 3.4)                   # the top face with its bore
    ellipse(c, 8, 12.5, 6.0, 2.6)
    out = finish(c)
    for y in range(16):                            # the bore reads as a dark hole
        for x in range(16):
            if ((x + 0.5 - 8) / 3.0) ** 2 + ((y + 0.5 - 6.2) / 1.6) ** 2 <= 1.0:
                out[(x, y)] = 0
    out[(10, 11)] = 0                              # the set screw
    out[(11, 11)] = 0
    out[(10, 10)] = 4
    out[(11, 10)] = 3
    return out


def roller_bearing():
    c = {}
    disc(c, 8, 8, 7.0)
    erase_ellipse(c, 8, 8, 1.9, 1.9)
    out = finish(c)
    for k in range(8):                             # the ring of rollers between the races
        ang = k * math.pi / 4
        px, py = 8 + 4.3 * math.cos(ang), 8 + 4.3 * math.sin(ang)
        for ox, oy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            x, y = int(px - 0.5) + ox, int(py - 0.5) + oy
            if (x, y) in out:
                out[(x, y)] = 4 if ox + oy else 3
    return out


def thrust_bearing():
    c = {}
    ellipse(c, 8, 10.4, 7.0, 3.6)                  # the lower race
    erase_ellipse(c, 8, 10.4, 3.2, 1.2)
    ellipse(c, 8, 6.0, 7.0, 3.6)                   # the upper race
    erase_ellipse(c, 8, 6.0, 3.2, 1.2)
    out = finish(c)
    for x in (2, 4, 6, 9, 11, 13):                 # balls between the races
        out[(x, 8)] = 4
        out[(x, 9)] = 3
    return out


FORM_SHAPES = {
    "washer": washer,
    "lock_washer": lock_washer,
    "shim": shim,
    "circlip": circlip,
    "screw": screw,
    "hex_nut": hex_nut,
    "blind_rivet": blind_rivet,
    "ferrule": ferrule,
    "stud": stud,
    "threaded_rod": threaded_rod,
    "staple": staple,
    "cotter_pin": cotter_pin,
    "hook_and_eye": hook_and_eye,
    "bevel_gear": bevel_gear,
    "worm_gear": worm_gear,
    "helical_gear": helical_gear,
    "rack": rack,
    "sprocket": sprocket,
    "piston_ring": piston_ring,
    "collar": collar,
    "roller_bearing": roller_bearing,
    "thrust_bearing": thrust_bearing,
}


def shape_shades(form_id):
    c = FORM_SHAPES[form_id]()
    return finish(c)


def render(shades, ramp):
    im = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    for (x, y), v in shades.items():
        if 0 <= x < SIZE and 0 <= y < SIZE:
            im.putpixel((x, y), tuple(ramp[v]) + (255,))
    return im


def write_if_changed(path, data):
    if path.exists() and path.read_bytes() == data:
        return
    path.write_bytes(data)


def png_bytes(im):
    import io
    buf = io.BytesIO()
    im.save(buf, format="PNG", optimize=True)
    return buf.getvalue()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--sheet", help="write a contact sheet PNG here (one column per form x 8 rows, 6x)")
    args = ap.parse_args()
    assert set(FORM_SHAPES) == {f["id"] for f in forms.FORMS}, "FORM_SHAPES must cover forms.FORMS"
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    shapes = {f["id"]: shape_shades(f["id"]) for f in forms.FORMS}
    for fid, sh in shapes.items():
        bad = [p for p in sh if not (0 <= p[0] < SIZE and 0 <= p[1] < SIZE)]
        assert not bad, "%s draws outside the 16x16 canvas: %s" % (fid, bad)
    n = 0
    sheet = Image.new("RGB", (len(forms.FORMS) * 100 + 4, 8 * 100 + 4), (128, 128, 128)) if args.sheet else None
    for row, metal in enumerate(forms.METALS):
        for col, form in enumerate(forms.FORMS):
            pid = forms.part_id(metal, form)
            im = render(shapes[form["id"]], metal["ramp"])
            write_if_changed(TEX_DIR / (pid + ".png"), png_bytes(im))
            model = {"parent": "minecraft:item/generated",
                     "textures": {"layer0": "createevenmorerecipes:item/" + pid}}
            write_if_changed(MODEL_DIR / (pid + ".json"), (json.dumps(model, indent=2) + "\n").encode())
            n += 1
            if sheet:
                big = im.resize((96, 96), Image.NEAREST)
                sheet.paste(big, (4 + col * 100, 4 + row * 100), big)
    if sheet:
        sheet.save(args.sheet)
    print("wrote %d textures + %d models" % (n, n))


if __name__ == "__main__":
    main()
