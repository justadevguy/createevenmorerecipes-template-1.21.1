#!/usr/bin/env python3
"""Generates the Kinetic Sifter and Compressed Kinetic Sifter models, their textures and the mesh item textures (every mesh but Cast Iron) and the Steel Wire icon.

Usage (from the repo root): python3 tools/workshop/gen_sifter.py

Models (models/block/kinetic_sifter/): block.json is the static frame drawn by the game (andesite plinth with a catch
tray, four spruce posts and a top rim), sieve.json the partial that spins with the shaft (a Create shaft, a thin rim and a hub), tray_<mesh>.json the
octagonal woven tray that spins with it (one partial per mesh item, tray_default for any other item of the meshes tag),
item.json all of it together. The Compressed models are children that swap in the textures
written to textures/block/compressed_kinetic_sifter/ (dark copper casing, bronze frame, and a mesh for its item model;
the trays are shared by both sifters). The base sifter uses
Create's andesite casing and vanilla spruce; the woven tray textures are textures/block/kinetic_sifter/mesh_<mesh>.png (a weave style and the mesh item's wire
colours per tier, see TRAYS) and mesh.png (default, and the item model). Items (textures/item/): the meshes, steel_wire, a wooden/metal frame around a woven grid.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (BRONZE, DARK_COPPER, MOD, box, child_model, create_texture, recolour, save_texture,
                             write_model)

BASE = "kinetic_sifter"
COMPRESSED = "compressed_kinetic_sifter"
TEXTURES = {
    "casing": "create:block/andesite_casing",
    "frame": "minecraft:block/stripped_spruce_log",
    "mesh": "%s:block/%s/mesh" % (MOD, BASE),
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "particle": "create:block/andesite_casing",
}
COMPRESSED_TEXTURES = {
    "casing": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "frame": "%s:block/%s/frame" % (MOD, COMPRESSED),
    "mesh": "%s:block/%s/mesh" % (MOD, COMPRESSED),
    "particle": "%s:block/%s/casing" % (MOD, COMPRESSED),
}


def frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    # Catch tray: a low rim round the plinth top, so the sifted items land inside.
    e += [
        box([1, 4, 1], [15, 5, 2], "#casing", name="tray_n"),
        box([1, 4, 14], [15, 5, 15], "#casing", name="tray_s"),
        box([1, 4, 2], [2, 5, 14], "#casing", name="tray_w"),
        box([14, 4, 2], [15, 5, 14], "#casing", name="tray_e"),
    ]
    # Four posts and a top rim with an open middle for the material.
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 13, z + 2], "#frame", name="post%d" % i))
    e += [
        box([0, 13, 0], [16, 16, 2], "#frame", name="rim_n"),
        box([0, 13, 14], [16, 16, 16], "#frame", name="rim_s"),
        box([0, 13, 2], [2, 16, 14], "#frame", name="rim_w"),
        box([14, 13, 2], [16, 16, 14], "#frame", name="rim_e"),
    ]
    return e


def sieve():
    side = [7, 0, 9, 16]
    end = [7, 7, 9, 9]
    return [
        # The shaft up through the tray to just under the rim.
        box([7, 4, 7], [9, 13, 9], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        # A thin rim and a hub on the shaft round the tray (the woven tray itself is tray(), a separate partial).
        box([3, 9, 4.5], [13, 10, 5.3], "#frame", name="rim_n"),
        box([3, 9, 10.7], [13, 10, 11.5], "#frame", name="rim_s"),
        box([3, 9, 5.3], [3.8, 10, 10.7], "#frame", name="rim_w"),
        box([12.2, 9, 5.3], [13, 10, 10.7], "#frame", name="rim_e"),
        box([6, 8, 6], [10, 10, 10], "#casing", name="hub"),
    ]


def tray():
    """The octagonal woven tray (two overlapping rectangles): a partial of its own, one per fitted mesh."""
    return [
        box([3, 8, 4.5], [13, 9, 11.5], "#mesh", name="tray_x"),
        box([4.5, 8, 3], [11.5, 9, 13], "#mesh", name="tray_z"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["particle"]},
        "elements": elements,
    }


# ---- Textures --------------------------------------------------------------------------------------------------------

def weave(thread, gap, thread2, style="plain", pitch=4):
    """A 16x16 opaque woven tray texture over a darker gap colour. Styles:
    plain: basket weave, threads every `pitch` pixels both ways (4 = Iron and Bronze, the original pattern);
    sparse: 2px threads every `pitch` pixels with wide gaps between them (String);
    net: diagonal threads every `pitch` pixels with a brighter knot where two cross (Netting);
    tight: 2px threads with a 1px gap every 3 pixels, over/under by cell (Steel, Blazesteel)."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), gap + (255,))
    px = img.load()
    half = pitch // 2
    for y in range(16):
        for x in range(16):
            if style == "plain":
                if x % pitch < half and y % pitch >= half or x % pitch >= half and y % pitch < half:
                    px[x, y] = thread + (255,)       # over
                elif x % pitch < half or y % pitch < half:
                    px[x, y] = thread2 + (255,)      # under
            elif style == "sparse":
                across, along = x % pitch < 2, y % pitch < 2
                if across and along:
                    px[x, y] = thread + (255,)       # crossing
                elif across:
                    px[x, y] = thread2 + (255,)
                elif along:
                    px[x, y] = thread + (255,)
            elif style == "net":
                d1, d2 = (x + y) % pitch < 2, (x - y) % pitch < 2
                if d1 and d2:
                    px[x, y] = thread + (255,)       # knot
                elif d1:
                    px[x, y] = thread2 + (255,)
                elif d2:
                    px[x, y] = thread2 + (255,)
            elif style == "tight":
                gx, gy = x % 3 == 2, y % 3 == 2
                if gx and gy:
                    continue
                over = (x // 3 + y // 3) % 2 == 0
                if not gx and not gy:
                    px[x, y] = (thread if over else thread2) + (255,)
                else:
                    px[x, y] = (thread2 if over else thread) + (255,)
    return img


# Fitted mesh item -> (tray texture style, thread, under-thread, gap): the threads are the mesh item's wire colours.
TRAYS = {
    "string": dict(style="sparse", pitch=8, thread=(236, 236, 232), thread2=(170, 170, 166), gap=(34, 26, 18)),
    "netting": dict(style="net", pitch=8, thread=(226, 196, 138), thread2=(150, 122, 78), gap=(40, 30, 16)),
    "iron": dict(style="plain", pitch=4, thread=(216, 216, 222), thread2=(140, 140, 148), gap=(46, 46, 52)),
    "bronze": dict(style="plain", pitch=4, thread=(232, 170, 90), thread2=(160, 96, 34), gap=(50, 30, 12)),
    "steel": dict(style="tight", thread=(206, 216, 230), thread2=(118, 130, 148), gap=(40, 46, 58)),
    "blazesteel": dict(style="tight", thread=(255, 150, 50), thread2=(214, 66, 22), gap=(12, 7, 6)),
    "titanium": dict(style="tight", thread=(214, 214, 222), thread2=(150, 144, 170), gap=(38, 36, 48)),
    "cryosteel": dict(style="tight", thread=(190, 240, 255), thread2=(96, 172, 214), gap=(14, 30, 46)),
    "coarse": dict(style="sparse", pitch=8, thread=(150, 150, 146), thread2=(96, 96, 94), gap=(30, 30, 30)),
    "fine": dict(style="tight", thread=(208, 204, 150), thread2=(136, 150, 84), gap=(34, 36, 18)),
    "magnetic": dict(style="plain", pitch=4, thread=(206, 80, 70), thread2=(96, 104, 126), gap=(24, 22, 28)),
    "silk": dict(style="net", pitch=4, thread=(250, 244, 232), thread2=(206, 190, 214), gap=(70, 52, 74)),
}


def item_mesh(name, frame_colour, frame_dark, wire, wire_dark):
    """A 16x16 mesh: a 2px frame around a lattice (transparent gaps), darker outer edge."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x < 2 or x > 13 or y < 2 or y > 13:
                px[x, y] = (frame_dark if x in (0, 15) or y in (0, 15) else frame_colour) + (255,)
    for i in range(2, 14):
        for k in (4, 8, 11):
            px[k, i] = (wire if i % 2 else wire_dark) + (255,)
            px[i, k] = (wire_dark if i % 2 else wire) + (255,)
    save_texture("item/" + name, img)


def item_wire(name, light, dark):
    """A 16x16 bundle of wire: a diagonal band of tight turns (alternating light and dark bands) with loose ends."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    edge = tuple(max(0, c - 70) for c in dark)
    for y in range(16):
        for x in range(16):
            d = x + y - 15           # distance from the anti-diagonal
            along = x - y            # position along the band
            if abs(along) > 11:
                continue
            if abs(d) <= 1:
                px[x, y] = (light if (along // 2) % 2 == 0 else dark) + (255,)
            elif abs(d) == 2:
                px[x, y] = edge + (255,)
    # Loose ends sticking out of both tips.
    for x, y, colour in ((2, 12, light), (1, 13, dark), (13, 2, light), (14, 1, dark)):
        px[x, y] = colour + (255,)
    save_texture("item/" + name, img)


def write_item_model(name):
    import json
    from workshop_common import MODELS
    out = MODELS / "item" / (name + ".json")
    out.write_text(json.dumps({"parent": "minecraft:item/generated",
                               "textures": {"layer0": "%s:item/%s" % (MOD, name)}}, indent=2) + "\n")


def main():
    frame_keys = ("casing", "frame")
    sieve_keys = ("axis", "axis_top", "frame", "casing")
    item_keys = frame_keys + ("axis", "axis_top", "mesh")
    write_model("block/%s/block" % BASE, model(frame(), frame_keys))
    write_model("block/%s/sieve" % BASE, model(sieve(), sieve_keys))
    write_model("block/%s/item" % BASE, model(frame() + sieve() + tray(), item_keys))
    # One tray partial per mesh (drawn on the spinning sieve by SifterRenderer / SifterVisual), a default for other meshes.
    for mesh in TRAYS:
        write_model("block/%s/tray_%s" % (BASE, mesh), {
            "parent": "minecraft:block/block",
            "textures": {"mesh": "%s:block/%s/mesh_%s" % (MOD, BASE, mesh), "particle": TEXTURES["particle"]},
            "elements": tray(),
        })
    write_model("block/%s/tray_default" % BASE, model(tray(), ("mesh",)))

    def swap(keys):
        return {k: COMPRESSED_TEXTURES[k] for k in keys if k in COMPRESSED_TEXTURES} | {"particle": COMPRESSED_TEXTURES["particle"]}

    for part, keys in (("block", frame_keys), ("sieve", sieve_keys), ("item", item_keys)):
        write_model("block/%s/%s" % (COMPRESSED, part), child_model("%s:block/%s/%s" % (MOD, BASE, part), swap(keys)))

    save_texture("block/%s/mesh" % BASE, weave((196, 184, 150), (58, 48, 36), (150, 138, 108)))
    for mesh, t in TRAYS.items():
        save_texture("block/%s/mesh_%s" % (BASE, mesh), weave(t["thread"], t["gap"], t["thread2"], t["style"], t.get("pitch", 4)))
    save_texture("block/%s/mesh" % COMPRESSED, weave((210, 150, 70), (50, 30, 12), (150, 96, 40)))
    save_texture("block/%s/casing" % COMPRESSED, recolour(create_texture("block/andesite_casing"), DARK_COPPER))
    save_texture("block/%s/frame" % COMPRESSED, recolour(create_texture("block/andesite_casing"), BRONZE))

    wood, wood_dark = (140, 104, 60), (96, 68, 36)
    item_mesh("string_mesh", wood, wood_dark, (236, 236, 232), (170, 170, 166))
    item_mesh("netting_mesh", wood, wood_dark, (206, 176, 120), (150, 122, 78))
    item_mesh("iron_mesh", (150, 150, 156), (96, 96, 104), (216, 216, 222), (140, 140, 148))
    item_mesh("bronze_mesh", (176, 100, 36), (112, 62, 20), (232, 170, 90), (160, 96, 34))
    # Sifter metals update: Steel (blue-grey wire, grey frame), Blazesteel (hot orange-red wire, dark frame), Steel Wire.
    item_mesh("steel_mesh", (122, 132, 148), (62, 70, 84), (206, 216, 230), (118, 130, 148))
    item_mesh("blazesteel_mesh", (58, 38, 34), (30, 18, 16), (255, 128, 40), (190, 52, 22))
    item_mesh("titanium_mesh", (132, 128, 150), (76, 72, 96), (224, 224, 232), (150, 144, 170))
    item_mesh("cryosteel_mesh", (70, 118, 156), (32, 60, 92), (206, 244, 255), (96, 172, 214))
    item_mesh("coarse_mesh", (138, 140, 136), (88, 90, 88), (110, 110, 108), (70, 70, 70))
    item_mesh("fine_mesh", (184, 108, 80), (116, 62, 44), (222, 216, 160), (136, 150, 84))
    item_mesh("magnetic_mesh", (70, 72, 84), (36, 36, 44), (220, 84, 72), (170, 176, 192))
    item_mesh("silk_mesh", (212, 170, 60), (140, 104, 30), (250, 244, 232), (206, 190, 214))
    item_wire("steel_wire", (206, 216, 230), (96, 108, 126))
    for name in ("steel_mesh", "blazesteel_mesh", "steel_wire", "titanium_mesh", "cryosteel_mesh", "coarse_mesh", "fine_mesh",
                 "magnetic_mesh", "silk_mesh"):
        write_item_model(name)
    print("Wrote the Kinetic Sifter models, textures and the mesh item textures, plus the Steel Wire icon.")


if __name__ == "__main__":
    main()
