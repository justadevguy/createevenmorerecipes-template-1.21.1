"""Models of our own drawn as boxes in a table: bodies of bosses (enemies_table.py "body") and of player machines
(owned_table.py). No Blockbench, no Java: the generator lays the texture out, paints it and writes the Java numbers.

  "cubes": [(name, (x, y, z), (w, h, d), colour[, anim]), ...]   in pixels (16 to a block)
      x, y, z   the box's low corner: x to the mob's left of its middle, y up from the ground, z forward of its middle
      colour    a key of "colors": {name: (r, g, b)}. Plates are riveted and speckled; a name starting "glow" shines flat
      anim      "leg_l" "leg_r" (swing from the hip), "arm_l" "arm_r" (swing from the shoulder), "head" (follows the look),
                "spin" (turns about its middle, like a rotor), "roll" (turns about the
                front-to-back axis, like a drill), "bob" (up and down); left out: still
      name      cubes may share one; a body's "parts" hide theirs by name when broken off
"""
import zlib

import genlib as g

ANIMS = ("", "leg_l", "leg_r", "arm_l", "arm_r", "head", "spin", "roll", "bob")
WIDTH = 256


def layout(where, cubes):
    """[(name, anim, colour, u, v, x, y, z, w, h, d)] and the texture height: boxes packed in rows."""
    out, u, v, row = [], 0, 0, 0
    for cube in cubes:
        if len(cube) not in (4, 5):
            raise SystemExit("%s: cube %r is (name, (x,y,z), (w,h,d), colour[, anim])" % (where, cube))
        name, (x, y, z), (w, h, d), colour = cube[:4]
        anim = cube[4] if len(cube) > 4 else ""
        if anim not in ANIMS or not all(isinstance(n, int) and n > 0 for n in (w, h, d)) or 2 * (w + d) > WIDTH:
            raise SystemExit("%s: cube %r: anim is one of %s, sizes whole pixels" % (where, name, ", ".join(ANIMS[1:])))
        if u + 2 * (w + d) > WIDTH:
            u, v, row = 0, v + row, 0
        out.append((name, anim, colour, u, v, x, y, z, w, h, d))
        u, row = u + 2 * (w + d), max(row, h + d)
    height = 16
    while height < v + row:
        height *= 2
    return out, height


def paint(where, uid, cubes, colors):
    from PIL import Image
    boxes, height = layout(where, cubes)
    img = Image.new("RGBA", (WIDTH, height), (0, 0, 0, 0))
    for name, _, colour, u, v, *_, w, h, d in boxes:
        if colour not in colors:
            raise SystemExit("%s: colour %r of cube %r is not in colors" % (where, colour, name))
        base, glow = colors[colour], colour.startswith("glow")
        for x, y, fw, fh in ((u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h), (u + d, v + d, w, h),
                             (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h)):
            g.rect(img, x, y, x + fw, y + fh, base)
            if glow:
                for i in range(x + 1, x + fw, 3):
                    g.rect(img, i, y, i + 1, y + fh, g.shade(base, 0.7))
                continue
            for px in range(x, x + fw):
                for py in range(y, y + fh):
                    noise = zlib.crc32(b"%d,%d,%s" % (px, py, uid.encode())) % 17 - 8
                    img.putpixel((px, py), (*(max(0, min(255, c + noise)) for c in base), 255))
            g.rect(img, x, y, x + fw, y + 1, g.shade(base, 1.35))
            g.rect(img, x, y + fh - 1, x + fw, y + fh, g.shade(base, 0.6))
            g.rect(img, x, y, x + 1, y + fh, g.shade(base, 1.2))
            if fw > 5 and fh > 5:
                for rx, ry in ((1, 2), (fw - 2, 2), (1, fh - 3), (fw - 2, fh - 3)):
                    img.putpixel((x + rx, y + ry), (*g.shade(base, 1.5), 255))
    return img


def icon(cubes, colors):
    """A 16x16 item picture: the model seen from the front, far boxes first."""
    from PIL import Image
    left = min(c[1][0] for c in cubes)
    right = max(c[1][0] + c[2][0] for c in cubes)
    top = max(c[1][1] + c[2][1] for c in cubes)
    low = min(c[1][1] for c in cubes)
    scale = 15 / max(right - left, top - low, 1)
    pad = (16 - (right - left) * scale) / 2
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for _, (x, y, z), (w, h, d), colour, *_ in sorted(cubes, key=lambda c: c[1][2] + c[2][2]):
        x1, y1 = int(pad + (right - x - w) * scale), int((top - y - h) * scale)
        x2, y2 = max(x1 + 1, round(pad + (right - x) * scale)), max(y1 + 1, round((top - y) * scale))
        g.rect(img, x1, y1, x2, y2, colors[colour])
        g.rect(img, x1, y1, x2, y1 + 1, g.shade(colors[colour], 1.35))
    return img


def java(where, cubes):
    boxes, height = layout(where, cubes)
    rows = ",\n".join('                new BoxSpec.Cube("%s", "%s", %d, %d, %sF, %sF, %sF, %d, %d, %d)' % (
        name, anim, u, v, float(x), float(y), float(z), w, h, d) for name, anim, _, u, v, x, y, z, w, h, d in boxes)
    return "new BoxSpec(%d, %d, List.of(\n%s))" % (WIDTH, height, rows)
