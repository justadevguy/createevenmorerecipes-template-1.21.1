#!/usr/bin/env python3
"""M5b Fountains assets: Water Propeller, Potion Fountain, Diving Bell (textures, models, blockstates, item models, loot).

Usage (repo root): python3 tools/millworks/gen_fountain.py   (needs Pillow; a rerun leaves git status clean)

Models of the Propeller face SOUTH (+Z) like the Bellows: block.json is the static housing, blades.json the spinning
partial (turned about the facing axis by the renderer / Flywheel visual), item.json both. The blockstate turns it.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, ROOT, TEXTURES, box, write_model  # noqa: E402

from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"
TEX = "createevenmorerecipes:block/millworks/"
BRONZE = [(0.0, (70, 38, 12)), (0.35, (117, 65, 18)), (0.65, (164, 89, 22)), (1.0, (222, 170, 112))]


def save(name, img):
    out = TEXTURES / "block/millworks" / (name + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def base():
    return Image.open(TEXTURES / "block/bronze_sheet_block.png").convert("RGBA")


def plate():
    """Bronze plate with a rivet in each corner."""
    img = base()
    px = img.load()
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px[x, y] = (222, 170, 112, 255)
        px[x + (1 if x < 8 else -1), y] = (70, 38, 12, 255)
    return img


def blade():
    """Darker bronze with lighter leading edge, for the propeller blades."""
    img = base()
    px = img.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            px[x, y] = (int(r * .85), int(g * .85), int(b * .85), a)
    for x in range(16):
        px[x, 0] = (222, 170, 112, 255)
        px[x, 15] = (70, 38, 12, 255)
    return img


def porthole():
    """Bronze plate with a round glass porthole."""
    img = plate()
    px = img.load()
    for y in range(4, 12):
        for x in range(4, 12):
            d = (x - 7.5) ** 2 + (y - 7.5) ** 2
            if d <= 14:
                px[x, y] = (60, 110, 150, 255) if d > 3 else (150, 200, 230, 255)
            if 14 < d <= 22:
                px[x, y] = (70, 38, 12, 255)
    return img


def surface():
    """The potion in the basin: a neutral light swirl (tint comes from nothing; it reads as a pale potion)."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = 170 + ((x * 7 + y * 13) % 5) * 10
            px[x, y] = (v, int(v * .6), v, 255)
    return img


def tex(**kw):
    return {k: TEX + v for k, v in kw.items()}


def model(elements, textures, render_type=None):
    m = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if render_type:
        m["render_type"] = render_type
    return m


def blockstate(name, model_id):
    rot = {"south": {}, "west": {"y": 90}, "north": {"y": 180}, "east": {"y": 270}, "up": {"x": 90}, "down": {"x": 270}}
    data = {"variants": {"facing=" + f: {"model": model_id, **r} for f, r in rot.items()}}
    (ASSETS / "blockstates" / (name + ".json")).write_text(json.dumps(data, indent=2) + "\n")


def item_model(name, parent):
    (ASSETS / "models/item" / (name + ".json")).write_text(json.dumps({"parent": parent}, indent=2) + "\n")


def loot(name):
    data = {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": MOD + ":" + name}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": MOD + ":blocks/" + name}
    out = DATA / "loot_table/blocks" / (name + ".json")
    out.write_text(json.dumps(data, indent=2) + "\n")


def propeller():
    T = {"plate": TEX + "water_propeller_plate", "blade": TEX + "water_propeller_blade", "particle": TEX + "water_propeller_plate"}
    housing = [
        box([4, 4, 3], [12, 12, 11], "#plate", name="body"),
        box([3, 3, 9], [13, 13, 11], "#plate", name="ring"),
        box([6, 6, 11], [10, 10, 12], "#plate", name="mount"),
    ]
    hub = [box([6.5, 6.5, 11], [9.5, 9.5, 15], "#blade", name="hub")]
    blades = [
        {**box([1, 6.5, 12.5], [15, 9.5, 13.5], "#blade", name="blade_h"),
         "rotation": {"angle": 22.5, "axis": "x", "origin": [8, 8, 13]}},
        {**box([6.5, 1, 12.5], [9.5, 15, 13.5], "#blade", name="blade_v"),
         "rotation": {"angle": -22.5, "axis": "y", "origin": [8, 8, 13]}},
    ]
    write_model("block/water_propeller/block", model(housing, T, "minecraft:cutout"))
    write_model("block/water_propeller/blades", model(hub + blades, T, "minecraft:cutout"))
    write_model("block/water_propeller/item", model(housing + hub + blades, T, "minecraft:cutout"))
    blockstate("water_propeller", MOD + ":block/water_propeller/block")
    item_model("water_propeller", MOD + ":block/water_propeller/item")


def fountain():
    T = {"plate": TEX + "potion_fountain_plate", "surface": TEX + "potion_fountain_surface",
         "particle": TEX + "potion_fountain_plate"}
    els = [
        box([4, 0, 4], [12, 2, 12], "#plate", name="foot"),
        box([6, 2, 6], [10, 8, 10], "#plate", name="stem"),
        box([1, 8, 1], [15, 9, 15], "#plate", name="floor"),
        box([1, 9, 1], [15, 13, 2], "#plate", name="wall_n"),
        box([1, 9, 14], [15, 13, 15], "#plate", name="wall_s"),
        box([1, 9, 2], [2, 13, 14], "#plate", name="wall_w"),
        box([14, 9, 2], [15, 13, 14], "#plate", name="wall_e"),
        box([2, 9, 2], [14, 12, 14], "#surface", faces=("up",), name="potion"),
    ]
    write_model("block/potion_fountain/block", model(els, T))
    (ASSETS / "blockstates/potion_fountain.json").write_text(json.dumps(
        {"variants": {"": {"model": MOD + ":block/potion_fountain/block"}}}, indent=2) + "\n")
    item_model("potion_fountain", MOD + ":block/potion_fountain/block")


def bell():
    T = {"plate": TEX + "diving_bell_plate", "port": TEX + "diving_bell_porthole", "particle": TEX + "diving_bell_plate"}

    def body(y0):
        return [
            box([2, y0, 2], [14, y0 + 2, 14], "#plate", name="rim"),
            box([3, y0 + 2, 3], [13, y0 + 9, 13],
                {"north": "#port", "south": "#port", "east": "#plate", "west": "#plate", "up": "#plate", "down": "#plate"},
                name="shell"),
            box([5, y0 + 9, 5], [11, y0 + 11, 11], "#plate", name="dome"),
        ]
    standing = body(0)
    hanging = body(3) + [box([7, 14, 7], [9, 16, 9], "#plate", name="hook"), box([7.5, 14, 7.5], [8.5, 16, 8.5], "#plate", name="chain")]
    write_model("block/diving_bell/standing", model(standing, T))
    write_model("block/diving_bell/hanging", model(hanging, T))
    (ASSETS / "blockstates/diving_bell.json").write_text(json.dumps({"variants": {
        "hanging=false": {"model": MOD + ":block/diving_bell/standing"},
        "hanging=true": {"model": MOD + ":block/diving_bell/hanging"}}}, indent=2) + "\n")
    item_model("diving_bell", MOD + ":block/diving_bell/standing")


def main():
    save("water_propeller_plate", plate())
    save("water_propeller_blade", blade())
    save("potion_fountain_plate", plate())
    save("potion_fountain_surface", surface())
    save("diving_bell_plate", plate())
    save("diving_bell_porthole", porthole())
    propeller()
    fountain()
    bell()
    for n in ("water_propeller", "potion_fountain", "diving_bell"):
        loot(n)
    print("Wrote the Fountains assets.")


if __name__ == "__main__":
    main()
