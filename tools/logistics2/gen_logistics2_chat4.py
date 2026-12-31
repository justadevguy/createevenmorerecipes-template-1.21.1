#!/usr/bin/env python3
"""Generates Logistics II chat 4's assets and data (never hand-edit them): the Package Tubes (Bronze, Steel, Titanium,
Cargo), Package Tube Junction, Tube Port, Tube Booster and the `pneumatic_post` advancement.

Usage (from the repo root, needs Pillow):

    python3 tools/logistics2/gen_logistics2_chat4.py

Writes: tier textures (the Millworks tube band and glass recoloured, `textures/block/logistics2/tube/`), the booster and
the closed-junction marker textures; block models for every direction (the Millworks geometry, 8 pixels wide instead of
6; `models/block/logistics2/tube/`), multipart blockstates, item models, loot tables, `recipe/crafting/logistics2/<id>.json`
and `advancement/kinetic/pneumatic_post.json`. The hub, port flanges and output marker reuse the Millworks textures
(`textures/block/millworks/`, written by `tools/millworks/gen_pneumatic.py`). Deterministic, so a rerun leaves
`git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "millworks"))
from gen_logistics2_chat1 import ASSETS, DATA, MOD, item, loot, recolour, save, tag, write_json  # noqa: E402
from gen_pneumatic import DIRS, box, model, part, write_model  # noqa: E402

MILL = ASSETS / "textures/block/millworks"
TEX_DIR = ASSETS / "textures/block/logistics2/tube"
TEX = "%s:block/logistics2/tube/" % MOD
MILL_TEX = "%s:block/millworks/" % MOD

# tier id -> (dark, light) ramp for the band and glass frame
TIERS = {
    "package_tube": ((70, 36, 10), (236, 160, 90)),
    "steel_package_tube": ((34, 38, 44), (190, 198, 210)),
    "titanium_package_tube": ((58, 60, 72), (236, 236, 244)),
    "cargo_tube": ((6, 44, 46), (96, 214, 200)),
}
HUB = ((70, 36, 10), (236, 160, 90))

LO, HI = 4, 12  # the 8-pixel tube


def mill(name):
    return Image.open(MILL / (name + ".png")).convert("RGBA")


def textures():
    band, glass = mill("pneumatic_tube_band"), mill("pneumatic_tube_glass")
    for tid, (dark, light) in TIERS.items():
        save(recolour(band, dark, light), TEX_DIR / (tid + "_band.png"))
        save(recolour(glass, dark, light), TEX_DIR / (tid + "_glass.png"))
    save(recolour(mill("pneumatic_tube_junction"), *HUB), TEX_DIR / "hub.png")
    save(recolour(mill("pneumatic_tube_junction_output"), (60, 6, 6), (240, 70, 60)), TEX_DIR / "junction_closed.png")
    save(recolour(mill("air_compressor_front"), *HUB), TEX_DIR / "tube_booster.png")
    save(recolour(mill("air_compressor_front"), (40, 8, 6), (200, 70, 50)), TEX_DIR / "tube_booster_closed.png")


# ---- Geometry -------------------------------------------------------------------------------------------------------

def arm(direction):
    """A tube arm from the 8-wide core to the edge: glass with a band ring at the open end."""
    glass = part(direction, (LO, LO, 0), (HI, HI, LO), "#glass", skip=("north",), uv=[0, 0, 16, 16])
    a, b = LO - 0.5, HI + 0.5
    ring = [
        part(direction, (a, HI - 0.5, 0), (b, b, 2), "#band"),
        part(direction, (a, a, 0), (b, LO + 0.5, 2), "#band"),
        part(direction, (a, LO + 0.5, 0), (LO + 0.5, HI - 0.5, 2), "#band"),
        part(direction, (HI - 0.5, LO + 0.5, 0), (b, HI - 0.5, 2), "#band"),
    ]
    return [glass] + ring


def core():
    return [box((LO, LO, LO), (HI, HI, HI), "#glass", uv=[0, 0, 16, 16])]


def hub():
    return [box((3, 3, 3), (13, 13, 13), "#hub")]


def tier_tex(tid):
    return {"glass": TEX + tid + "_glass", "band": TEX + tid + "_band"}


BRONZE = tier_tex("package_tube")


def write(name, m):
    write_model("block/logistics2/tube/" + name, m)


def ref(name):
    return "%s:block/logistics2/tube/%s" % (MOD, name)


def models():
    for tid in TIERS:
        for d in DIRS:
            write("%s_arm_%s" % (tid, d), model(arm(d), tier_tex(tid), "#band"))
        write(tid + "_core", model(core(), tier_tex(tid), "#band"))
        write(tid + "_item", model(core() + arm("east") + arm("west"), tier_tex(tid), "#band"))
    # Junction: hub, and the output marker (amber, red when powered = closed).
    jtex = dict(BRONZE, hub=TEX + "hub", mark=MILL_TEX + "pneumatic_tube_junction_output", closed=TEX + "junction_closed")
    write("package_tube_junction_core", model(hub(), jtex, "#hub"))
    for d in DIRS:
        write("package_tube_junction_output_" + d,
              model([part(d, (5, 5, 2.5), (11, 11, 3), "#mark", skip=("south",))], jtex, "#mark"))
        write("package_tube_junction_closed_" + d,
              model([part(d, (5, 5, 2.5), (11, 11, 3), "#closed", skip=("south",))], jtex, "#closed"))
    write("package_tube_junction_item", model(
        hub() + arm("north") + arm("east") + arm("south") + arm("west")
        + [part("north", (5, 5, 2.5), (11, 11, 3), "#mark", skip=("south",))], jtex, "#hub"))
    # Tube Port: hub, a neck and a wide flange on the inventory side, per facing and mode.
    flange = {"send": MILL_TEX + "pneumatic_tube_endpoint_extract", "receive": MILL_TEX + "pneumatic_tube_endpoint_insert"}
    for mode, flange_tex in flange.items():
        ptex = dict(BRONZE, hub=TEX + "hub", flange=flange_tex)
        for d in DIRS:
            elements = hub() + [part(d, (LO, LO, 2), (HI, HI, 3), "#band"), part(d, (2, 2, 0), (14, 14, 2), "#flange")]
            write("tube_port_%s_%s" % (mode, d), model(elements, ptex, "#flange"))
    ptex = dict(BRONZE, hub=TEX + "hub", flange=flange["send"])
    write("tube_port_item", model(
        hub() + [part("down", (LO, LO, 2), (HI, HI, 3), "#band"), part("down", (2, 2, 0), (14, 14, 2), "#flange")]
        + arm("up"), ptex, "#flange"))
    # Tube Booster: a hub with fan grilles (red when powered = closed).
    for name, face in (("tube_booster_core", "tube_booster"), ("tube_booster_closed_core", "tube_booster_closed")):
        btex = dict(BRONZE, hub=TEX + face)
        write(name, model(hub(), btex, "#hub"))
    write("tube_booster_item", model(hub() + arm("east") + arm("west"), dict(BRONZE, hub=TEX + "tube_booster"), "#hub"))


# ---- Blockstates, item models, loot ---------------------------------------------------------------------------------

def blockstates():
    states = ASSETS / "blockstates"

    def arms(tid):
        return [{"when": {d: "true"}, "apply": {"model": ref("%s_arm_%s" % (tid, d))}} for d in DIRS]

    for tid in TIERS:
        write_json(states / (tid + ".json"), {"multipart": [{"apply": {"model": ref(tid + "_core")}}] + arms(tid)})
    junction = [{"apply": {"model": ref("package_tube_junction_core")}}]
    for d in DIRS:
        junction.append({"when": {"output": d, "powered": "false"}, "apply": {"model": ref("package_tube_junction_output_" + d)}})
        junction.append({"when": {"output": d, "powered": "true"}, "apply": {"model": ref("package_tube_junction_closed_" + d)}})
    write_json(states / "package_tube_junction.json", {"multipart": junction + arms("package_tube")})
    port = []
    for mode in ("send", "receive"):
        for d in DIRS:
            port.append({"when": {"facing": d, "mode": mode}, "apply": {"model": ref("tube_port_%s_%s" % (mode, d))}})
    # No arm is drawn on the side the port faces (it never connects there).
    write_json(states / "tube_port.json", {"multipart": port + arms("package_tube")})
    write_json(states / "tube_booster.json", {"multipart": [
        {"when": {"powered": "false"}, "apply": {"model": ref("tube_booster_core")}},
        {"when": {"powered": "true"}, "apply": {"model": ref("tube_booster_closed_core")}},
    ] + arms("package_tube")})


BLOCK_IDS = list(TIERS) + ["package_tube_junction", "tube_port", "tube_booster"]


def items_and_loot():
    for bid in BLOCK_IDS:
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(bid + "_item")})
        loot(bid)


# ---- Recipes and advancement ----------------------------------------------------------------------------------------

def lg(name):
    return "%s:%s" % (MOD, name)


def tube_recipe(tid, plate, mechanism):
    # Plates in the corners, glass on the sides, a mechanism in the middle: 8 tubes (the Millworks item tube is "BGB").
    return {"type": "minecraft:crafting_shaped", "category": "misc",
            "pattern": ["PGP", "GMG", "PGP"],
            "key": {"P": tag("%s:gated/plates/%s" % (MOD, plate)), "G": item("minecraft:glass"), "M": item(lg(mechanism))},
            "result": {"count": 8, "id": lg(tid)}}


RECIPES = {
    "package_tube": tube_recipe("package_tube", "bronze", "logistics_mechanism"),
    "steel_package_tube": tube_recipe("steel_package_tube", "steel", "logistics_mechanism"),
    "titanium_package_tube": tube_recipe("titanium_package_tube", "titanium", "logistics_mechanism"),
    # Network tier: carries Cargo Crates.
    "cargo_tube": tube_recipe("cargo_tube", "steel", "network_mechanism"),
    "package_tube_junction": {"type": "minecraft:crafting_shaped", "category": "misc",
                              "pattern": [" T ", "TFT", " T "],
                              "key": {"T": item(lg("package_tube")), "F": item("create:brass_funnel")},
                              "result": {"count": 1, "id": lg("package_tube_junction")}},
    "tube_port": {"type": "minecraft:crafting_shapeless", "category": "misc",
                  "ingredients": [item(lg("package_tube")), item("create:andesite_funnel"), item("create:cardboard"),
                                  tag("%s:gated/bushings/bronze" % MOD)],
                  "result": {"count": 1, "id": lg("tube_port")}},
    "tube_booster": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item(lg("package_tube")), item("create:propeller"), tag("%s:gated/bushings/bronze" % MOD)],
                     "result": {"count": 1, "id": lg("tube_booster")}},
}


def advancement():
    items = ["tube_port", "package_tube_junction", "tube_booster"]
    write_json(DATA / "advancement/kinetic/pneumatic_post.json", {
        "display": {
            "icon": {"id": lg("tube_port")},
            "title": {"translate": "advancements.%s.kinetic.pneumatic_post.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.pneumatic_post.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/parcel_service"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/logistics2" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Logistics II chat 4 assets and data.")


if __name__ == "__main__":
    main()
