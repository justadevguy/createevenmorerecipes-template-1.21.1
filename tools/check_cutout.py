#!/usr/bin/env python3
"""Finds blocks that are drawn in the wrong render layer: see-through texels solid black, or stained glass solid. Standard library only.

Usage (repo root):  python3 tools/check_cutout.py [--only s] [--changed] [--no-warn]
                    python3 tools/check_cutout.py --refresh     rewrite tools/external_models.json (needs the Gradle caches of a finished build)

A placed block is drawn on the solid layer, where a clear texel is black, unless its model (or a parent) has a "render_type" or
Java calls ItemBlockRenderTypes.setRenderLayer (torches, rails, nets, cog slots). For every model a blockstate uses, with neither,
each face's own UV area is looked at, not the whole texture: many textures (Create's `axis`, vanilla's `candle`) are clear only
where no face reads them.

Errors:
  cutout-missing  a face shows clear texels (alpha below 0.1, in any animation frame) but the model has no render type
  cutout-glass    a face shows vanilla stained or tinted glass, but the model is not in the `minecraft:translucent` layer: solid
                  looking glass. Put the glass boxes last in the model: the inventory and Ponder do not sort faces
Fix: `"render_type": "minecraft:cutout"` in the model (in its generator), or better UVs when the face reads the clear part by
mistake; a full cube also needs `.noOcclusion()`. A layer set in Java for a whole map of blocks goes into JAVA_MAPS below. If black
is what the texture is meant to show, add it to tools/check_allow.json.
Warnings:
  cutout-parent   a parent model from another jar is not in tools/external_models.json, so its texels are not checked

Not seen: other half-clear textures drawn opaque (honey, lamp lenses: the solid layer draws them in their full colour), models with
a "loader" (OBJ, composite), models of partials and items (nothing but Java refers to them: their renderer picks the layer).

tools/external_models.json is a snapshot of what is needed from the Minecraft and Create jars, which not every machine has: the
faces of the parent models we use, and a mask of the clear texels of their block textures.
"""

import glob
import json
import math
import re
import struct
import sys
import zipfile
import zlib
from pathlib import Path

from _check_common import ASSETS, MOD, TOOLS, Ctx, cli, rel
from check_assets import blockstate_models

NAME = "check_cutout"
PREFIXES = ("cutout-",)  # finding ids this check emits (stale-allowlist detection)
SNAPSHOT = TOOLS / "external_models.json"
CLEAR = 26  # the cutout layers drop texels with alpha below 0.1

GLASS = re.compile(r"minecraft:block/(\w+_stained|tinted)_glass")

# Blocks whose layer is set in Java for a whole map of blocks: the call -> the ids it covers. An entry only counts while the call
# is in the sources. Calls that name one constant (X.STEEL_FRAMED_GLASS.get()) are read from the sources and need no entry.
JAVA_MAPS = {
    "Transport.BELT_FUNNELS.get(tier).get()": r"\w+_belt_funnel",
    "Transport.FUNNELS.get(tier).get()": r"(?!overflow)\w+(?<!_belt)_funnel",
    "Transport.TUNNELS.get(tier).get()": r"(?!item_buffer)\w+_tunnel",
    "chute.get()": r"(?!steel_)\w+(?<!_filtered)(?<!_bulk)_chute",
    "smartChute.get()": r"\w+_filtered_chute",
    "cog.get()": r"\w+_encased_(large_)?cogwheel",
    "router.get()": r"chute_splitter|belt_splitter|belt_merger|item_buffer_tunnel|overflow_funnel",
}


# ---- textures -------------------------------------------------------------------------------------------------------

def clear_mask(data):
    """(width, height, rows of bools: the texel is clear) of a PNG, or None when nothing is clear (or it can't be read)."""
    pos, idat, palette_alpha, trns, head = 8, [], None, None, None
    while pos + 8 <= len(data):
        length, kind = struct.unpack(">I4s", data[pos:pos + 8])
        body = data[pos + 8:pos + 8 + length]
        if kind == b"IHDR":
            head = struct.unpack(">IIBBBBB", body)
        elif kind == b"tRNS":
            trns = body
        elif kind == b"IDAT":
            idat.append(body)
        pos += 12 + length
    if head is None:
        return None
    w, h, depth, colour, _, _, interlace = head
    if interlace or depth == 16 or (colour in (0, 2, 3) and trns is None):
        return None
    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[colour]
    step, stride = max(1, channels * depth // 8), (w * channels * depth + 7) // 8
    raw, prev, rows = zlib.decompress(b"".join(idat)), bytearray(stride), []
    if colour == 3:
        palette_alpha = trns + b"\xff" * (256 - len(trns))
    key = struct.unpack(">%dH" % (len(trns) // 2), trns) if colour in (0, 2) else None
    for y in range(h):
        start = y * (stride + 1)
        mode, line = raw[start], bytearray(raw[start + 1:start + 1 + stride])
        for i in range(stride if mode else 0):
            a, b, c = line[i - step] if i >= step else 0, prev[i], prev[i - step] if i >= step else 0
            if mode == 1:
                add = a
            elif mode == 2:
                add = b
            elif mode == 3:
                add = (a + b) // 2
            else:
                p = a + b - c
                pa, pb, pc = abs(p - a), abs(p - b), abs(p - c)
                add = a if pa <= pb and pa <= pc else b if pb <= pc else c
            line[i] = (line[i] + add) & 255
        prev = line
        if colour in (4, 6):
            rows.append([v < CLEAR for v in line[channels - 1::channels]])
            continue
        if depth < 8:
            mask = (1 << depth) - 1
            line = [(line[x * depth // 8] >> (8 - depth - x * depth % 8)) & mask for x in range(w)]
        if colour == 3:
            rows.append([palette_alpha[v] < CLEAR for v in line])
        else:
            rows.append([tuple(line[x * channels:(x + 1) * channels]) == key for x in range(w)])
    return (w, h, rows) if any(map(any, rows)) else None


def pack(mask):
    w, h, rows = mask
    return "%dx%d:%x" % (w, h, int("".join("1" if v else "0" for row in rows for v in row), 2))


def unpack(text):
    size, bits = text.split(":")
    w, h = map(int, size.split("x"))
    bits = bin(int(bits, 16))[2:].zfill(w * h)
    return w, h, [[c == "1" for c in bits[y * w:(y + 1) * w]] for y in range(h)]


def shows_clear(mask, animated, uv):
    """Whether the UV area (0-16 units) holds a clear texel, in any frame."""
    w, h, rows = mask
    frame = min(w, h) if animated else h
    (x0, x1), (y0, y1) = sorted((uv[0], uv[2])), sorted((uv[1], uv[3]))
    xs = range(max(0, int(x0 * w / 16 + 0.01)), min(w, math.ceil(x1 * w / 16 - 0.01)))
    ys = range(max(0, int(y0 * frame / 16 + 0.01)), min(frame, math.ceil(y1 * frame / 16 - 0.01)))
    return any(rows[top + y][x] for top in range(0, h - frame + 1, frame) for y in ys for x in xs)


# ---- models ---------------------------------------------------------------------------------------------------------

def norm(ref):
    return ref if ":" in ref else "minecraft:" + ref


def faces_of(elements):
    """[[texture reference, uv]] of a model's elements (the default UV is the face's place in the block)."""
    out = []
    for e in elements:
        (x1, y1, z1), (x2, y2, z2) = e["from"], e["to"]
        auto = {"north": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
                "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1],
                "up": [x1, z1, x2, z2], "down": [x1, 16 - z2, x2, 16 - z1]}
        for side, face in e.get("faces", {}).items():
            entry = [face["texture"], face.get("uv") or auto[side]]
            if entry not in out:
                out.append(entry)
    return out


def resolve(ref, load):
    """{render_type, loader, faces, textures, missing} of a model with its parents; `load(ref)` gives a model or None."""
    out, seen = {"render_type": None, "loader": None, "faces": None, "textures": {}, "missing": None}, set()
    while ref and ref not in seen:
        seen.add(ref)
        model = load(ref)
        if model is None:
            out["missing"] = None if ref.startswith("minecraft:builtin/") else ref
            break
        for key in ("render_type", "loader"):
            out[key] = out[key] or model.get(key)
        if out["faces"] is None and (model.get("elements") or model.get("faces")):
            out["faces"] = model.get("faces") or faces_of(model["elements"])
        for key, tex in (model.get("textures") or {}).items():
            out["textures"].setdefault(key, tex)
        ref = norm(model["parent"]) if model.get("parent") else None
    return out


def own_loader(ctx, external):
    def load(ref):
        ns, path = ref.split(":", 1)
        if ns != MOD:
            return external(ref)
        file = ASSETS / "models" / (path + ".json")
        return ctx.load(file) if ctx.has_file(file) else {}  # a missing one is reported by check_assets
    return load


def used_models(ctx):
    """{model reference: the blocks whose blockstate uses it}"""
    used = {}
    for file in ctx.files(ASSETS / "blockstates", ".json", deep=False):
        for ref in blockstate_models(ctx.load(file) or {}):
            used.setdefault(norm(ref), set()).add(file.stem)
    return used


def java_layers(ctx):
    """A regex over the block ids whose render layer is set in Java."""
    text = "\n".join(t for t in ctx.java_files().values() if "setRenderLayer(" in t)
    calls = re.findall(r"setRenderLayer\(\s*([^;]*?)\s*,\s*[^,;]+\);", text)
    ids = [ids for call, ids in JAVA_MAPS.items() if call in calls]
    ids += [m.group(1).lower() for m in (re.search(r"\.([A-Z][A-Z0-9_]+)\.get\(\)$", c) for c in calls) if m]
    return re.compile("|".join(ids) or r"(?!)")


def texture_of(tex, textures):
    """The texture a face reference ends at (`#side` -> `minecraft:block/stone`), or None."""
    for _ in range(9):
        if isinstance(tex, str) and tex.startswith("#"):
            tex = textures.get(tex[1:])
    return norm(tex) if isinstance(tex, str) and not tex.startswith("#") else None


def run(ctx):
    snapshot = json.loads(SNAPSHOT.read_text(encoding="utf-8"))
    load, masks, unknown = own_loader(ctx, snapshot["models"].get), {}, {}
    in_java = java_layers(ctx)

    def mask(tex):
        if tex not in masks:
            ns, path = tex.split(":", 1)
            file = ASSETS / "textures" / (path + ".png")
            found = None
            if ns != MOD:
                found = snapshot["textures"].get(tex)
                found = unpack(found) if found else None
            elif ctx.has_file(file):
                found = clear_mask(file.read_bytes())
            masks[tex] = found and (found, ctx.has_file(file.with_name(file.name + ".mcmeta")) if ns == MOD else found[1] > found[0])
        return masks[tex]

    for ref, blocks in sorted(used_models(ctx).items()):
        if not ref.startswith(MOD + ":"):
            continue
        model = resolve(ref, load)
        if model["loader"]:
            continue
        file = ASSETS / "models" / (ref.split(":", 1)[1] + ".json")
        faces = [(texture_of(tex, model["textures"]), uv) for tex, uv in model["faces"] or []]
        glass = sorted({tex for tex, _ in faces if tex and GLASS.fullmatch(tex)})
        if glass and model["render_type"] != "minecraft:translucent":
            ctx.error("cutout-glass", "%s (block %s) shows %s as solid: its render_type is not minecraft:translucent"
                      % (file.relative_to(ASSETS).as_posix(), min(blocks), ", ".join(glass)), file=rel(file))
        blocks = sorted(b for b in blocks if not in_java.fullmatch(b))
        if not blocks or model["render_type"]:
            continue
        if model["missing"]:
            unknown.setdefault(model["missing"], ref)
        bad = set()
        for tex, uv in faces:
            found = mask(tex) if tex else None
            if found and shows_clear(*found, uv):
                bad.add(tex)
        if bad:
            ctx.error("cutout-missing", "%s (block %s): a face shows clear texels of %s but the model has no render_type, so they are black in the "
                      "world (add \"render_type\": \"minecraft:cutout\", or fix the face's uv)"
                      % (file.relative_to(ASSETS).as_posix(), blocks[0], ", ".join(sorted(bad))), file=rel(file))
    for parent, ref in sorted(unknown.items()):
        ctx.warn("cutout-parent", "parent model %s (of %s) is not in tools/external_models.json, so its clear texels are not checked: run "
                 "`python3 tools/check_cutout.py --refresh` after a build" % (parent, ref))


# ---- the snapshot ---------------------------------------------------------------------------------------------------

def find_jars():
    """The Create jar and a jar with the vanilla assets, from the Gradle caches."""
    home = Path.home() / ".gradle/caches"
    jars = {}
    for ns, probe, pattern in (("create", "assets/create/models/block/chute/block.json", "modules-2/files-2.1/com.simibubi.create/**/*.jar"),
                               ("minecraft", "assets/minecraft/models/block/rail_flat.json", "neoformruntime/**/*.jar")):
        for path in sorted(glob.glob(str(home / pattern), recursive=True)):
            try:
                jar = zipfile.ZipFile(path)
            except (zipfile.BadZipFile, OSError):
                continue
            if probe in jar.namelist():
                jars[ns] = jar
                break
        else:
            sys.exit("no jar with %s below %s: run a build first" % (probe, home))
    return jars


def refresh():
    jars, ctx, models = find_jars(), Ctx(), {}
    names = {ns: set(jar.namelist()) for ns, jar in jars.items()}

    def external(ref):
        ns, path = ref.split(":", 1)
        entry = "assets/%s/models/%s.json" % (ns, path)
        if entry not in names.get(ns, ()):
            return None
        model = json.loads(jars[ns].read(entry))
        kept = {k: model[k] for k in ("parent", "render_type", "loader", "textures") if k in model}
        if model.get("elements"):
            kept["faces"] = faces_of(model["elements"])
        models[ref] = kept
        return kept

    load = own_loader(ctx, external)
    for ref in used_models(ctx):
        resolve(ref, load)
    textures = {}
    for ns, jar in jars.items():
        for name in names[ns]:
            m = re.fullmatch(r"assets/%s/textures/(block/.+)\.png" % ns, name)
            found = clear_mask(jar.read(name)) if m else None
            if found:
                textures["%s:%s" % (ns, m.group(1))] = pack(found)
    lines = ['"%s": {\n%s\n}' % (key, ",\n".join("%s: %s" % (json.dumps(k), json.dumps(v)) for k, v in sorted(part.items())))
             for key, part in (("models", models), ("textures", textures))]
    SNAPSHOT.write_text("{\n%s\n}\n" % ",\n".join(lines), encoding="utf-8")
    print("%s: %d models, %d textures" % (rel(SNAPSHOT), len(models), len(textures)))


if __name__ == "__main__":
    sys.exit(refresh() if sys.argv[1:] == ["--refresh"] else cli(NAME, run))
