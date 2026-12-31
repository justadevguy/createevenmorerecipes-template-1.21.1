#!/usr/bin/env python3
"""Generates Industrial Logistics chat 3's assets and data (never hand-edit them): Tank Container, Canister Rack,
Cylinder Rack, Fluid Router, Pumping Station, their recipes and the `bulk_logistics` advancement.

Usage (from the repo root, needs Pillow):

    python3 tools/indlog/gen_indlog_chat3.py

Writes: the Tank Container's texture (the Blazesteel Canister recoloured) and item model; for each rack three block
textures (side, loading top, unloading top), two block models, the blockstate (`unloading`), item model and loot table;
for the Fluid Router the Fluid Manifold's three textures recoloured and its model / blockstate copied; for the Pumping
Station three textures, a model drawn for NORTH = output, the blockstate (`facing`), item model and loot table;
`recipe/crafting/indlog/<id>.json`; `advancement/kinetic/bulk_logistics.json`. Deterministic, so a rerun leaves
`git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "logistics2"))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, loot, recolour, save,  # noqa: E402
                                  write_json)

BLOCK_TEX = ASSETS / "textures/block/indlog"
STEEL = (92, 98, 108, 255)
STEEL_DARK = (58, 62, 70, 255)
STEEL_LIGHT = (138, 146, 158, 255)

RACKS = {
    "canister_rack": {"accent": (64, 160, 232), "accent_dark": (28, 84, 140)},
    "cylinder_rack": {"accent": (120, 200, 96), "accent_dark": (52, 104, 44)},
}


def lg(name):
    return "%s:%s" % (MOD, name)


def plain(base, light, dark):
    """A 16x16 plate: a lit top-left edge, a shaded bottom-right edge and four rivets."""
    img = Image.new("RGBA", (16, 16), base)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=dark)
    d.line([(1, 1), (14, 1)], fill=light)
    d.line([(1, 1), (1, 14)], fill=light)
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        img.putpixel((x, y), dark)
    return img


def rack_side(spec):
    img = plain(STEEL, STEEL_LIGHT, STEEL_DARK)
    d = ImageDraw.Draw(img)
    for top in (2, 9):
        d.rectangle([2, top, 13, top + 4], fill=STEEL_DARK)
        for x in (3, 7, 11):
            d.rectangle([x, top + 1, x + 2, top + 4], fill=spec["accent_dark"] + (255,))
            d.rectangle([x, top + 1, x, top + 4], fill=spec["accent"] + (255,))
    return img


def rack_top(spec, loading):
    img = plain(STEEL, STEEL_LIGHT, STEEL_DARK)
    d = ImageDraw.Draw(img)
    colour = spec["accent"] if loading else (236, 152, 48)
    d.rectangle([2, 6, 13, 9], fill=STEEL_DARK)
    d.rectangle([3, 7, 12, 8], fill=colour + (255,))
    # an arrow: down into the rack while loading, up out of it while unloading
    tip = [(8, 12), (6, 10), (10, 10)] if loading else [(8, 3), (6, 5), (10, 5)]
    d.polygon(tip, fill=colour + (255,))
    return img


def cube_model(side, up, down):
    return {"parent": "minecraft:block/cube", "textures": {
        "particle": side, "north": side, "south": side, "east": side, "west": side, "up": up, "down": down}}


def gen_racks():
    for name, spec in RACKS.items():
        save(rack_side(spec), BLOCK_TEX / (name + "_side.png"))
        save(rack_top(spec, True), BLOCK_TEX / (name + "_top_loading.png"))
        save(rack_top(spec, False), BLOCK_TEX / (name + "_top_unloading.png"))
        side = "%s:block/indlog/%s_side" % (MOD, name)
        write_json(ASSETS / "models/block/indlog" / (name + ".json"),
                   cube_model(side, "%s:block/indlog/%s_top_loading" % (MOD, name), side))
        write_json(ASSETS / "models/block/indlog" / (name + "_unloading.json"),
                   cube_model(side, "%s:block/indlog/%s_top_unloading" % (MOD, name), side))
        write_json(ASSETS / "blockstates" / (name + ".json"), {"variants": {
            "unloading=false": {"model": "%s:block/indlog/%s" % (MOD, name)},
            "unloading=true": {"model": "%s:block/indlog/%s_unloading" % (MOD, name)}}})
        write_json(ASSETS / "models/item" / (name + ".json"), {"parent": "%s:block/indlog/%s" % (MOD, name)})
        loot(name)


def gen_tank_container():
    src = Image.open(ASSETS / "textures/item/blazesteel_canister.png").convert("RGBA")
    save(recolour(src, (14, 34, 56), (120, 190, 240)), ASSETS / "textures/item/tank_container.png")
    write_json(ASSETS / "models/item/tank_container.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/tank_container" % MOD}})


def gen_router():
    out = ASSETS / "textures/block/infrastructure"
    for part in ("input", "port", "side"):
        img = Image.open(out / ("fluid_manifold_%s.png" % part)).convert("RGBA")
        save(recolour(img, (10, 40, 52), (96, 214, 226)), out / ("fluid_router_%s.png" % part))
    model = (ASSETS / "models/block/fluid_manifold.json").read_text().replace("fluid_manifold", "fluid_router")
    write_json(ASSETS / "models/block/fluid_router.json", json.loads(model))
    state = (ASSETS / "blockstates/fluid_manifold.json").read_text().replace("fluid_manifold", "fluid_router")
    write_json(ASSETS / "blockstates/fluid_router.json", json.loads(state))
    write_json(ASSETS / "models/item/fluid_router.json", {"parent": "%s:block/fluid_router" % MOD})
    loot("fluid_router")


def gen_pump():
    save(plain((70, 86, 100, 255), (120, 140, 156, 255), (36, 46, 56, 255)), BLOCK_TEX / "pumping_station_body.png")
    top = plain((70, 86, 100, 255), (120, 140, 156, 255), (36, 46, 56, 255))
    d = ImageDraw.Draw(top)
    d.ellipse([4, 4, 11, 11], fill=(36, 46, 56, 255))
    d.ellipse([6, 6, 9, 9], fill=(150, 156, 166, 255))
    save(top, BLOCK_TEX / "pumping_station_top.png")
    port = Image.new("RGBA", (16, 16), (46, 54, 64, 255))
    d = ImageDraw.Draw(port)
    d.rectangle([0, 0, 15, 15], outline=(26, 30, 38, 255))
    d.ellipse([3, 3, 12, 12], fill=(20, 24, 30, 255), outline=(150, 160, 172, 255))
    save(port, BLOCK_TEX / "pumping_station_port.png")

    def face(tex, uv=(0, 0, 16, 16)):
        return {"uv": list(uv), "texture": "#" + tex}

    body = {"from": [2, 2, 2], "to": [14, 14, 14], "faces": {
        "north": face("body"), "south": face("body"), "east": face("body"), "west": face("body"),
        "up": face("top"), "down": face("top")}}
    out = {"from": [5, 5, 0], "to": [11, 11, 2], "faces": {
        "north": face("port", (5, 5, 11, 11)), "east": face("body", (5, 5, 11, 7)), "west": face("body", (5, 5, 11, 7)),
        "up": face("body", (5, 5, 11, 7)), "down": face("body", (5, 5, 11, 7))}}
    inlet = {"from": [5, 5, 14], "to": [11, 11, 16], "faces": {
        "south": face("port", (5, 5, 11, 11)), "east": face("body", (5, 5, 11, 7)), "west": face("body", (5, 5, 11, 7)),
        "up": face("body", (5, 5, 11, 7)), "down": face("body", (5, 5, 11, 7))}}
    write_json(ASSETS / "models/block/indlog/pumping_station.json", {
        "parent": "minecraft:block/block",
        "textures": {"particle": "%s:block/indlog/pumping_station_body" % MOD,
                     "body": "%s:block/indlog/pumping_station_body" % MOD,
                     "top": "%s:block/indlog/pumping_station_top" % MOD,
                     "port": "%s:block/indlog/pumping_station_port" % MOD},
        "elements": [body, out, inlet]})
    write_json(ASSETS / "blockstates/pumping_station.json", {"variants": {
        "facing=north": {"model": "%s:block/indlog/pumping_station" % MOD},
        "facing=east": {"model": "%s:block/indlog/pumping_station" % MOD, "y": 90},
        "facing=south": {"model": "%s:block/indlog/pumping_station" % MOD, "y": 180},
        "facing=west": {"model": "%s:block/indlog/pumping_station" % MOD, "y": 270}}})
    write_json(ASSETS / "models/item/pumping_station.json", {"parent": "%s:block/indlog/pumping_station" % MOD})
    loot("pumping_station")


# --- recipes and advancement ---

def tag(t):
    return {"tag": "createevenmorerecipes:gated/plates/" + t}


RECIPES = {
    # 2 Blazesteel Canisters (256 buckets each) and a Network Mechanism in a frame of 6 Blazesteel plates.
    "tank_container": {"type": "minecraft:crafting_shaped", "category": "misc",
                       "pattern": ["PCP", "PNP", "PCP"],
                       "key": {"P": tag("blazesteel"), "C": item(lg("blazesteel_canister")), "N": item(lg("network_mechanism"))},
                       "result": {"count": 1, "id": lg("tank_container")}},
    "canister_rack": {"type": "minecraft:crafting_shaped", "category": "misc",
                      "pattern": ["PCP", "CMC", "PPP"],
                      "key": {"P": tag("steel"), "C": item(lg("steel_canister")), "M": item(lg("thermal_mechanism"))},
                      "result": {"count": 1, "id": lg("canister_rack")}},
    "cylinder_rack": {"type": "minecraft:crafting_shaped", "category": "misc",
                      "pattern": ["PCP", "CMC", "PPP"],
                      "key": {"P": tag("steel"), "C": item(lg("gas_cylinder")), "M": item(lg("thermal_mechanism"))},
                      "result": {"count": 1, "id": lg("cylinder_rack")}},
    "fluid_router": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item(lg("fluid_manifold")), item(lg("thermal_mechanism")), item(lg("steel_fluid_valve")),
                                     tag("steel"), tag("steel")],
                     "result": {"count": 1, "id": lg("fluid_router")}},
    "pumping_station": {"type": "minecraft:crafting_shapeless", "category": "misc",
                        "ingredients": [item("create:mechanical_pump"), item(lg("steel_fluid_tank")), item(lg("thermal_mechanism")),
                                        item("create:shaft"), tag("steel"), tag("steel"), tag("steel")],
                        "result": {"count": 1, "id": lg("pumping_station")}},
}


def advancement():
    items = list(RECIPES)
    write_json(DATA / "advancement/kinetic/bulk_logistics.json", {
        "display": {
            "icon": {"id": lg("tank_container")},
            "title": {"translate": "advancements.%s.kinetic.bulk_logistics.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.bulk_logistics.description" % MOD},
            "frame": "goal", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/freight_logistics"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    gen_racks()
    gen_tank_container()
    gen_router()
    gen_pump()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/indlog" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Industrial Logistics chat 3 assets and data.")


if __name__ == "__main__":
    main()
