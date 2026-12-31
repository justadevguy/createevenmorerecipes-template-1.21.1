#!/usr/bin/env python3
"""Checks the PNG textures and their .mcmeta files (assets/createevenmorerecipes/textures), standard library only.

Usage (repo root):  python3 tools/check_textures.py [--only s] [--changed] [--no-warn]

Errors:
  tex-png     not a valid PNG (signature, IHDR, chunk CRCs, IEND), zero size
  tex-anim    animated texture (has a .mcmeta `animation`) whose height is not a multiple of its frame height, a `frames`
              entry past the last frame, `frametime` < 1, an invalid .mcmeta, or a .mcmeta without its PNG
Warnings:
  tex-orphan  a texture that no model, JSON file or Java string names (a stale file after a rename; names a loop builds
              from a literal prefix / suffix count as named)
"""

import re
import struct
import sys
import zlib

from _check_common import ASSETS, cli, rel

NAME = "check_textures"
PREFIXES = ("tex-",)  # finding ids this check emits (stale-allowlist detection)
SIGNATURE = b"\x89PNG\r\n\x1a\n"
TEX = ASSETS / "textures"


def read_png(path):
    """(width, height) or raise ValueError."""
    data = path.read_bytes()
    if data[:8] != SIGNATURE:
        raise ValueError("bad signature")
    pos, size, seen_end = 8, None, False
    while pos < len(data):
        if pos + 8 > len(data):
            raise ValueError("truncated chunk header")
        length, ctype = struct.unpack(">I4s", data[pos:pos + 8])
        body = data[pos + 8:pos + 8 + length]
        crc = data[pos + 8 + length:pos + 12 + length]
        if len(body) != length or len(crc) != 4:
            raise ValueError("truncated %s chunk" % ctype.decode("latin1"))
        if zlib.crc32(ctype + body) & 0xFFFFFFFF != struct.unpack(">I", crc)[0]:
            raise ValueError("CRC mismatch in %s chunk" % ctype.decode("latin1"))
        if ctype == b"IHDR":
            size = struct.unpack(">II", body[:8])
        pos += 12 + length
        if ctype == b"IEND":
            seen_end = True
            break  # trailing bytes after IEND are ignored by every decoder
    if size is None:
        raise ValueError("no IHDR")
    if not seen_end:
        raise ValueError("no IEND")
    if size[0] == 0 or size[1] == 0:
        raise ValueError("zero size")
    return size


def run(ctx):
    pngs = {p.relative_to(TEX).with_suffix("").as_posix(): p for p in ctx.files(TEX, ".png")}
    sizes = {}
    for name, p in sorted(pngs.items()):
        try:
            sizes[name] = read_png(p)
        except (ValueError, struct.error, OSError) as e:
            ctx.error("tex-png", "invalid PNG: %s" % e, file=p)

    animated = set()
    for meta in ctx.files(TEX, ".mcmeta"):
        name = meta.relative_to(TEX).as_posix()[:-len(".png.mcmeta")]
        png = pngs.get(name)
        if png is None:
            ctx.error("tex-anim", ".mcmeta without a PNG", file=meta)
            continue
        data = ctx.load(meta)
        anim = data.get("animation") if isinstance(data, dict) else None
        if anim is None:
            continue
        animated.add(name)
        if name not in sizes:
            continue
        w, h = sizes[name]
        fw, fh = anim.get("width", w), anim.get("height", anim.get("width", w))
        if "width" in anim and "height" not in anim:
            fh = anim["width"]
        if w % fw or h % fh:
            ctx.error("tex-anim", "%dx%d is not a multiple of the frame size %dx%d" % (w, h, fw, fh), file=meta)
        frames = (w // fw) * (h // fh) if fw and fh and not (w % fw or h % fh) else None
        if anim.get("frametime", 1) < 1:
            ctx.error("tex-anim", "frametime %r < 1" % anim.get("frametime"), file=meta)
        for f in anim.get("frames", []):
            idx = f.get("index") if isinstance(f, dict) else f
            if frames is not None and not (isinstance(idx, int) and 0 <= idx < frames):
                ctx.error("tex-anim", "frame %r outside 0..%d" % (idx, frames - 1), file=meta)

    # Orphans: names in any asset JSON (models, particles, atlases) or Java string.
    refs = set()
    for f in ctx.json_files():
        if not str(f).startswith(str(ASSETS)):
            continue
        text = ctx.json_text(f)
        refs.update(re.findall(r'"(?:createevenmorerecipes:)?([a-z0-9_/]+)"', text))
    literals = ctx.java_literals()
    pieces = [l for l in literals if re.fullmatch(r"[a-z0-9_]+", l) and (l.endswith("_") or l.startswith("_")) and len(l) >= 4]
    for name, p in sorted(pngs.items()):
        stem = name.split("/")[-1]
        if name in refs or stem in literals or name in literals or stem in refs:
            continue
        if any(stem.startswith(f) if f.endswith("_") else stem.endswith(f) for f in pieces):
            continue
        if name.startswith(("trims/", "gui/")):
            continue
        armor = re.fullmatch(r"models/armor/(.+)_layer_[12]", name)  # ArmorMaterial.Layer names only the material
        if armor and armor.group(1) in literals:
            continue
        sheet = re.fullmatch(r"(.+)_(?:medium|large)", name)  # TierVaultCT builds the connected sheets from the small one
        if sheet and sheet.group(1) + "_small" in refs:
            continue
        ctx.warn("tex-orphan", "%s is named by no model, JSON file or Java string" % name, file=p)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
