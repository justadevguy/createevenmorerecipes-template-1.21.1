#!/usr/bin/env python3
"""Generates the Quartz update's Q15 assets and data: Fused Quartz glass and pane, the Quartz Sandpaper, the Crystal
Chimes and the ten armor trim materials. Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_quartz_extras.py [path/to/minecraft_client.jar]

Writes under src/main/resources:
  assets/createevenmorerecipes/textures/block/quartz_extras/{fused_quartz_glass,fused_quartz_glass_pane_top,crystal_chimes}.png
  assets/createevenmorerecipes/textures/item/quartz/{quartz_sandpaper,crystal_chimes}.png
  assets/createevenmorerecipes/{models/block,models/item,blockstates}/ for the three blocks and the sandpaper
  assets/createevenmorerecipes/textures/trims/color_palettes/<type>.png (8x1, one per quartz type)
  assets/minecraft/atlases/armor_trims.json (ADDS the ten permutations; Minecraft concatenates the `sources` of the
      atlas files of all packs, so vanilla's list is untouched)
  data/createevenmorerecipes/trim_material/<type>.json and data/minecraft/tags/item/trim_materials.json
  data/createevenmorerecipes/loot_table/blocks/{fused_quartz_glass,fused_quartz_glass_pane,crystal_chimes}.json
Sources: vanilla block/glass, block/glass_pane_top (client jar) and Create's item/sand_paper, recoloured onto the
quartz ramps of gen_quartz_assets.py. Recipes are hand-written (recipe/crafting/quartz_machines/) except the Glassworks
one (tools/frontier/gen_glassworks_recipes.py). A rerun leaves `git status` clean.
"""

import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_quartz_assets as qa  # noqa: E402  (ramps, TYPES, jar paths; importing writes nothing)

ROOT = qa.ROOT
RES = qa.RES
ASSETS = qa.ASSETS
DATA = qa.DATA
MOD = qa.MOD
MC_ASSETS = RES / "assets/minecraft"
MC_DATA = RES / "data/minecraft"

BLOCK_TEX = "block/quartz_extras/"
STAMP = (255, 244, 224)   # the warm white of Molten Quartz

# trim colours and the item_model_index of each trim material (below 0.1, so no vanilla item model override matches and
# no wrong-coloured overlay is drawn on the inventory icon); description colours are lifted where the type is dark.
TRIM_TEXT = {"smoky": "#9C8A7E", "onyx": "#8E7CB0", "prismatic": "#F2E6FF"}
PRISMATIC_PALETTE = ["#FFD6E8", "#FFE9C2", "#F6FFC2", "#C9FFD8", "#C2F2FF", "#C9D2FF", "#E3C9FF", "#B79BD6"]
TRIM_NAMES = {t.key: t for t in qa.TYPES}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def write_png(path, img):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def open_zip_image(jar, name):
    with zipfile.ZipFile(jar) as z:
        with z.open(name) as f:
            import io
            return Image.open(io.BytesIO(f.read())).convert("RGBA")


def tint_clear(img):
    """Warm white tint of every opaque pixel, alpha kept: vanilla glass turned into a cleaner, whiter pane."""
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    src, px = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = src[x, y]
            if a:
                px[x, y] = qa.mix((r, g, b), STAMP, 0.65) + (a,)
    return out


def self_drop(name):
    return {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
            "conditions": [{"condition": "minecraft:survives_explosion"}],
            "entries": [{"type": "minecraft:item", "name": MOD + ":" + name}]}],
            "random_sequence": MOD + ":blocks/" + name}


def glass(client_jar):
    glass_img = tint_clear(open_zip_image(client_jar, "assets/minecraft/textures/block/glass.png"))
    top_img = tint_clear(open_zip_image(client_jar, "assets/minecraft/textures/block/glass_pane_top.png"))
    write_png(ASSETS / "textures" / BLOCK_TEX / "fused_quartz_glass.png", glass_img)
    write_png(ASSETS / "textures" / BLOCK_TEX / "fused_quartz_glass_pane_top.png", top_img)
    tex = MOD + ":" + BLOCK_TEX + "fused_quartz_glass"
    top = MOD + ":" + BLOCK_TEX + "fused_quartz_glass_pane_top"
    cutout = "minecraft:cutout"

    write_json(ASSETS / "models/block/fused_quartz_glass.json",
               {"parent": "minecraft:block/cube_all", "render_type": cutout, "textures": {"all": tex}})
    write_json(ASSETS / "blockstates/fused_quartz_glass.json", {"variants": {"": {"model": MOD + ":block/fused_quartz_glass"}}})
    write_json(ASSETS / "models/item/fused_quartz_glass.json", {"parent": MOD + ":block/fused_quartz_glass"})

    # Pane: the vanilla glass pane's models and multipart blockstate with our textures.
    for kind in ("post", "side", "side_alt", "noside", "noside_alt"):
        textures = {"pane": tex}
        if kind in ("post", "side", "side_alt"):
            textures["edge"] = top
        write_json(ASSETS / ("models/block/fused_quartz_glass_pane_%s.json" % kind),
                   {"parent": "minecraft:block/template_glass_pane_" + kind, "render_type": cutout, "textures": textures})

    def m(kind, **rot):
        return dict({"model": MOD + ":block/fused_quartz_glass_pane_" + kind}, **rot)

    write_json(ASSETS / "blockstates/fused_quartz_glass_pane.json", {"multipart": [
        {"apply": m("post")},
        {"when": {"north": "true"}, "apply": m("side")},
        {"when": {"east": "true"}, "apply": m("side", y=90)},
        {"when": {"south": "true"}, "apply": m("side_alt")},
        {"when": {"west": "true"}, "apply": m("side_alt", y=90)},
        {"when": {"north": "false"}, "apply": m("noside")},
        {"when": {"east": "false"}, "apply": m("noside_alt")},
        {"when": {"south": "false"}, "apply": m("noside_alt", y=90)},
        {"when": {"west": "false"}, "apply": m("noside", y=270)},
    ]})
    write_json(ASSETS / "models/item/fused_quartz_glass_pane.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": tex}})
    write_json(DATA / "loot_table/blocks/fused_quartz_glass.json", self_drop("fused_quartz_glass"))
    write_json(DATA / "loot_table/blocks/fused_quartz_glass_pane.json", self_drop("fused_quartz_glass_pane"))


def sandpaper():
    img = open_zip_image(qa.CREATE_JARS[0], "assets/create/textures/item/sand_paper.png")
    ramp = qa.make_ramp(qa.hexc("#E8E0F0"), lift=0.1)
    out = qa.recolour(img, lambda x, y: ramp)
    write_png(ASSETS / "textures/item/quartz/quartz_sandpaper.png", out)
    write_json(ASSETS / "models/item/quartz_sandpaper.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": MOD + ":item/quartz/quartz_sandpaper"}})


# ---- Crystal Chimes ------------------------------------------------------------------------------------------------

BRASS = qa.BRASS
CRYSTAL = [(120, 90, 190), (170, 140, 230), (214, 190, 250), (245, 235, 255)]


def chimes_texture():
    """16x16: left half (x 0-7) is the brass bar, right half (x 8-15) is a crystal gradient with a bright edge."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(8):
            px[x, y] = BRASS[1 + (x + y) % 3] + (255,)
        px[0, y] = BRASS[0] + (255,)
        px[7, y] = BRASS[0] + (255,)
        for x in range(8, 16):
            px[x, y] = CRYSTAL[(x - 8) // 2 % 4] + (255,)
        px[8, y] = CRYSTAL[0] + (255,)
        px[15, y] = CRYSTAL[3] + (255,)
    write_png(ASSETS / "textures" / BLOCK_TEX / "crystal_chimes.png", img)
    return img


def chimes_icon():
    """A 16x16 item icon: brass bar on top, five crystal strands hanging below it."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for x in range(2, 14):
        px[x, 1] = BRASS[2] + (255,)
        px[x, 2] = BRASS[1] + (255,)
        px[x, 0] = BRASS[0] + (255,)
    for x, length in ((3, 7), (6, 10), (8, 12), (10, 9), (12, 6)):
        for y in range(3, 3 + length):
            px[x, y] = CRYSTAL[1 + (y % 2)] + (255,)
        px[x, 3 + length] = CRYSTAL[3] + (255,)
        for y in range(3, 3 + length):
            px[x - 1 if x > 0 else x, y] = CRYSTAL[0] + (255,)
    write_png(ASSETS / "textures/item/quartz/crystal_chimes.png", img)


def chimes():
    chimes_texture()
    chimes_icon()
    bar_uv = [0, 0, 8, 8]
    cry_uv = [8, 0, 16, 8]

    def box(frm, to, uv):
        face = {"uv": uv, "texture": "#0"}
        return {"from": frm, "to": to, "faces": {d: dict(face) for d in ("north", "east", "south", "west", "up", "down")}}

    elements = [
        box([3, 14, 7], [13, 16, 9], bar_uv),
        box([7, 14, 3], [9, 16, 13], bar_uv),
        box([4, 6, 7], [6, 14, 9], cry_uv),
        box([10, 5, 7], [12, 14, 9], cry_uv),
        box([7, 7, 3], [9, 14, 5], cry_uv),
        box([7, 4, 11], [9, 14, 13], cry_uv),
        box([7, 9, 7], [9, 14, 9], cry_uv),
    ]
    write_json(ASSETS / "models/block/crystal_chimes.json", {
        "ambientocclusion": False, "render_type": "minecraft:cutout",
        "textures": {"0": MOD + ":" + BLOCK_TEX + "crystal_chimes", "particle": MOD + ":" + BLOCK_TEX + "crystal_chimes"},
        "elements": elements})
    model = {"model": MOD + ":block/crystal_chimes"}
    write_json(ASSETS / "blockstates/crystal_chimes.json",
               {"variants": {"ringing=false": dict(model), "ringing=true": dict(model)}})
    write_json(ASSETS / "models/item/crystal_chimes.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": MOD + ":item/quartz/crystal_chimes"}})
    write_json(DATA / "loot_table/blocks/crystal_chimes.json", self_drop("crystal_chimes"))


# ---- Armor trims ---------------------------------------------------------------------------------------------------

PATTERNS = ["coast", "sentry", "dune", "wild", "ward", "eye", "vex", "tide", "snout", "rib", "spire", "wayfinder",
            "shaper", "silence", "raiser", "host", "flow", "bolt"]


def palette(t):
    """Eight colours, lightest first (the order of vanilla's palettes)."""
    if t.key == "prismatic":
        return [qa.hexc(c) for c in PRISMATIC_PALETTE]
    if t.key == "onyx":
        ramp = qa.ONYX_RAMP
    else:
        ramp = qa.make_ramp(t.colour)
    stops = [1.0, 0.9, 0.78, 0.66, 0.54, 0.42, 0.27, 0.12]
    if t.key == "onyx":
        stops = [1.0, 0.9, 0.8, 0.7, 0.55, 0.4, 0.25, 0.1]
    return [qa.ramp_colour(ramp, s) for s in stops]


def trims():
    permutations = {}
    materials = []
    for i, t in enumerate(qa.TYPES):
        img = Image.new("RGBA", (8, 1))
        for x, c in enumerate(palette(t)):
            img.putpixel((x, 0), tuple(c) + (255,))
        write_png(ASSETS / ("textures/trims/color_palettes/%s.png" % t.key), img)
        permutations[t.key] = MOD + ":trims/color_palettes/" + t.key
        colour = TRIM_TEXT.get(t.key, "#%02X%02X%02X" % t.colour)
        write_json(DATA / ("trim_material/%s.json" % t.key), {
            "asset_name": t.key,
            "description": {"color": colour, "translate": "trim_material.%s.%s" % (MOD, t.key)},
            "ingredient": t.infused,
            "item_model_index": round(0.01 * (i + 1), 3)})
        materials.append(t.infused)
    textures = []
    for p in PATTERNS:
        textures += ["trims/models/armor/" + p, "trims/models/armor/%s_leggings" % p]
    write_json(MC_ASSETS / "atlases/armor_trims.json", {"sources": [{
        "type": "paletted_permutations", "textures": textures,
        "palette_key": "trims/color_palettes/trim_palette", "permutations": permutations}]})
    write_json(MC_DATA / "tags/item/trim_materials.json", {"values": materials})


def main():
    client_jar = Path(sys.argv[1]) if len(sys.argv) > 1 else qa.CLIENT_JAR
    glass(client_jar)
    sandpaper()
    chimes()
    trims()
    print("Q15 extras written.")


if __name__ == "__main__":
    main()
