"""Own block and item textures written in a table: the "art" of a triggers_table.py or owned_table.py entry.

  "art": {name: paint}  writes textures/block/<id>_<name>; a box or "cross" names it "art:<name>". paint is one of
    (r, g, b)                               plate: that colour, lighter at the top, darker at the bottom, speckled
    ((r, g, b), [(y, height, (r, g, b))])   the same with bands across it
    {"rows": [16 strings], "colors": {char: (r, g, b)}}   pixel by pixel; "." and " " are clear
"""
import zlib

import genlib as g


def paint(uid, name, spec):
    from PIL import Image
    if isinstance(spec, dict):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for y, row in enumerate(spec["rows"]):
            for x, ch in enumerate(row):
                if ch not in ". ":
                    img.putpixel((x, y), (*spec["colors"][ch], 255))
        return img
    base, bands = (spec, []) if isinstance(spec[0], int) else spec
    img = Image.new("RGBA", (16, 16), (*base, 255))
    for y, height, colour in [(0, 1, g.shade(base, 1.3)), (14, 2, g.shade(base, 0.65)), *bands]:
        g.rect(img, 0, y, 16, y + height, colour)
    for x in range(16):
        for y in range(16):
            if zlib.crc32(b"%d,%d,%s%s" % (x, y, uid.encode(), name.encode())) % 11 == 0:
                img.putpixel((x, y), (*g.shade(img.getpixel((x, y))[:3], 0.85), 255))
    return img


def textures(owned, uid, art):
    """Writes the art of an entry; returns "art:<name>" -> texture id."""
    out = {}
    for name, spec in (art or {}).items():
        g.save_texture("block/%s_%s" % (uid, name), paint(uid, name, spec))
        owned.file(g.ASSETS / ("textures/block/%s_%s.png" % (uid, name)))
        out["art:" + name] = "%s:block/%s_%s" % (g.MOD, uid, name)
    return out


def model(boxes, names, angle=None):
    """A block model of [((x1,y1,z1), (x2,y2,z2), texture)] boxes in sixteenths; `names` from textures()."""
    textures_, elements = {}, []
    for low, high, texture in boxes:
        texture = names.get(texture, texture)
        key = next((k for k, v in textures_.items() if v == texture), None) or str(len(textures_))
        textures_[key] = texture
        elements.append({"from": list(low), "to": list(high), "faces": {
            side: {"texture": "#" + key} for side in ("down", "up", "north", "south", "west", "east")}})
    textures_["particle"] = next(iter(textures_.values()))
    out = {"parent": "minecraft:block/block", "textures": textures_, "elements": elements}
    if any(t.startswith(g.MOD + ":") for t in textures_.values()):
        out["render_type"] = "minecraft:cutout"
    return out


def turns(name, facing):
    """Blockstate variants of one model, turned by the facing property when the block has one."""
    if not facing:
        return {"": {"model": name}}
    return {"facing=%s" % side: {"model": name, **({"y": y} if y else {})}
            for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}
