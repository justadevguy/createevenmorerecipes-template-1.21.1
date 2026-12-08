#!/usr/bin/env python3
"""Generates the Quartz update's Q7a (Citrine) assets: Photocell, Solar Concentrator and Citrine Lens. Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_citrine_blocks.py [path/to/minecraft_client.jar]

Sources:
  vanilla block/daylight_detector_top + _side -> Photocell top and side, recoloured to Citrine
  our block/lava_heater_side + _top           -> Solar Concentrator (a Citrine lens strip on the side, a Citrine disc
                                                 on the top; the lit variants are brighter with white glints)
  drawn: the Citrine Lens item (a brass ring around a Citrine disc)
Writes under src/main/resources: assets/createevenmorerecipes/{textures/block/quartz, textures/item/quartz,
models/block, models/item, blockstates} and data/createevenmorerecipes/loot_table/blocks. No random: a rerun leaves
git status clean. The Solar Concentrator's bottom reuses block/forged_bronze_sheet_block like the Lava Heater.
"""

import io
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_quartz_assets as q  # noqa: E402  (shares the Citrine colour, ramps and writers)

ASSETS, DATA, MOD = q.ASSETS, q.DATA, q.MOD
WHITE = q.WHITE
CITRINE = q.hexc("#F0B83C")


def tex(name):
    return MOD + ":block/quartz/" + name


def lens_strip(base, lift):
    """The side texture with a Citrine lens strip (rows 6-9, columns 2-13) in a dark frame."""
    img = base.convert("RGBA")
    px = img.load()
    ramp = q.make_ramp(CITRINE, lift=lift)
    for x in range(1, 15):
        px[x, 5] = q.scale(q.mix(CITRINE, (0, 0, 0), 0.6), 1.0) + (255,)
        px[x, 10] = q.scale(q.mix(CITRINE, (0, 0, 0), 0.6), 1.0) + (255,)
    for y in range(6, 10):
        for x in range(1, 15):
            t = 0.35 + 0.5 * ((x - 1) / 13.0) - 0.12 * abs(y - 7.5)
            px[x, y] = q.ramp_colour(ramp, t) + (255,)
    if lift > 0:
        for x, y in ((3, 6), (4, 6), (4, 7), (10, 8), (11, 8)):
            px[x, y] = WHITE + (255,)
    return img


def disc_top(base, lift):
    """The top texture with a Citrine disc (radius 5.5) over the frame."""
    img = base.convert("RGBA")
    px = img.load()
    ramp = q.make_ramp(CITRINE, lift=lift)
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= 5.5:
                t = 0.95 - d / 5.5 * 0.55 - (0.08 if (x + y) % 2 else 0.0)
                px[x, y] = q.ramp_colour(ramp, t) + (255,)
            elif d <= 6.5:
                px[x, y] = q.scale(q.mix(CITRINE, (0, 0, 0), 0.65), 1.0) + (255,)
    if lift > 0:
        for x, y in ((5, 5), (6, 5), (5, 6), (9, 9)):
            px[x, y] = WHITE + (255,)
    return img


def lens_item():
    """A 12 pixel lens: brass ring, Citrine disc, a white glint top-left."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    ramp = q.make_ramp(CITRINE, lift=0.1)
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= 4.6:
                t = 0.95 - d / 4.6 * 0.5 - (0.06 if (x + y) % 2 else 0.0)
                px[x, y] = q.ramp_colour(ramp, t) + (255,)
            elif d <= 5.6:
                px[x, y] = q.BRASS[2 if (x + y) % 3 else 3] + (255,)
            elif d <= 6.5:
                px[x, y] = q.BRASS[0 if y > 7 else 1] + (255,)
            elif d <= 7.3:
                px[x, y] = q.BRASS_OUTLINE + (255,)
    for x, y in ((5, 5), (6, 5), (5, 6)):
        px[x, y] = WHITE + (255,)
    return img


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else q.CLIENT_JAR
    mc = zipfile.ZipFile(jar)

    def mc_img(rel):
        return Image.open(io.BytesIO(mc.read("assets/minecraft/textures/" + rel + ".png"))).convert("RGBA")

    def own_img(rel):
        return Image.open(ASSETS / "textures" / (rel + ".png")).convert("RGBA")

    ramp_fn = lambda x, y: q.make_ramp(CITRINE)  # noqa: E731
    block_tex = ASSETS / "textures/block/quartz"

    # ---- Photocell ----
    q.write_png(q.recolour(mc_img("block/daylight_detector_top"), ramp_fn), block_tex / "photocell_top.png")
    q.write_png(q.recolour(mc_img("block/daylight_detector_side"), ramp_fn), block_tex / "photocell_side.png")
    q.write_json(ASSETS / "models/block/photocell.json", {
        "parent": "minecraft:block/template_daylight_detector",
        "textures": {"top": tex("photocell_top"), "side": tex("photocell_side")}})
    q.write_json(ASSETS / "blockstates/photocell.json", {
        "variants": {k: dict({"model": MOD + ":block/photocell"}, **v) for k, v in q.FACING.items()}})
    q.write_json(ASSETS / "models/item/photocell.json", {"parent": MOD + ":block/photocell"})

    # ---- Solar Concentrator ----
    side, top = own_img("block/lava_heater_side"), own_img("block/lava_heater_top")
    q.write_png(lens_strip(side, 0.0), block_tex / "solar_concentrator_side.png")
    q.write_png(lens_strip(side, 0.18), block_tex / "solar_concentrator_side_lit.png")
    q.write_png(disc_top(top, 0.0), block_tex / "solar_concentrator_top.png")
    q.write_png(disc_top(top, 0.18), block_tex / "solar_concentrator_top_lit.png")
    for suffix in ("", "_lit"):
        q.write_json(ASSETS / ("models/block/solar_concentrator%s.json" % suffix), {
            "parent": "minecraft:block/cube",
            "textures": {
                "particle": tex("solar_concentrator_side" + suffix),
                "down": MOD + ":block/forged_bronze_sheet_block",
                "up": tex("solar_concentrator_top" + suffix),
                "north": tex("solar_concentrator_side" + suffix),
                "south": tex("solar_concentrator_side" + suffix),
                "east": tex("solar_concentrator_side" + suffix),
                "west": tex("solar_concentrator_side" + suffix)}})
    # Create's HEAT_LEVEL property is named `blaze`; only none and kindled occur.
    lit_states = {"kindled", "fading", "seething"}
    q.write_json(ASSETS / "blockstates/solar_concentrator.json", {"variants": {
        "blaze=" + s: {"model": MOD + ":block/solar_concentrator" + ("_lit" if s in lit_states else "")}
        for s in ("none", "smouldering", "fading", "kindled", "seething")}})
    q.write_json(ASSETS / "models/item/solar_concentrator.json", {"parent": MOD + ":block/solar_concentrator"})

    # ---- Citrine Lens ----
    q.item_texture("citrine_lens", lens_item())

    # ---- loot tables: both blocks drop themselves ----
    for bid in ("photocell", "solar_concentrator"):
        q.write_json(DATA / "loot_table/blocks" / (bid + ".json"), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": MOD + ":" + bid}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": MOD + ":blocks/" + bid})

    print("wrote %d files" % len(q.written))


if __name__ == "__main__":
    main()
