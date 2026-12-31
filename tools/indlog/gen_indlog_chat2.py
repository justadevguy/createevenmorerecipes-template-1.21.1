#!/usr/bin/env python3
"""Generates Industrial Logistics chat 2's assets and data (never hand-edit them): Container Packager, Pallet Wrapper,
Freight Frogport, Freight Postbox, the Freight Container and Pallet items, their recipes and the `freight_logistics`
advancement.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/indlog/gen_indlog_chat2.py

Writes: for the two packagers the Compressed Packager's nine textures recoloured, six block models, blockstate, item
model and loot table (`gen_packager` of Logistics II chat 3); for the Freight Frogport copies of the Cargo Frogport's
five models with recoloured port textures, blockstate, item model and loot table; for the Freight Postbox copies of
the Cargo Postbox's two models and three recoloured textures, blockstate (all 16 variants), item model and loot table;
for the two freight items a child of Create's 12x12 cardboard package with the Cargo Crate's textures recoloured;
`recipe/crafting/indlog/<id>.json`; `advancement/kinetic/freight_logistics.json`. Deterministic (no random), so a rerun
leaves `git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import json
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "logistics2"))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, loot, recolour, save,  # noqa: E402
                                  write_json)
from gen_logistics2_chat3 import gen_packager  # noqa: E402

AMBER = {"dark": (66, 32, 4), "light": (255, 176, 64)}
BROWN = {"dark": (52, 30, 16), "light": (212, 150, 98)}

PACKAGERS = {
    "container_packager": AMBER,
    "pallet_wrapper": BROWN,
}


def lg(name):
    return "%s:%s" % (MOD, name)


def read_model(path, old, new):
    return json.loads(path.read_text().replace(old, new))


def gen_frogport():
    src = ASSETS / "models/block/cargo_frogport"
    for part in ("block", "body", "head", "head_goggles", "tongue"):
        write_json(ASSETS / "models/block/freight_frogport" / ("%s.json" % part),
                   read_model(src / ("%s.json" % part), "cargo_frogport", "freight_frogport"))
    for name in ("port", "port2"):
        img = Image.open(ASSETS / "textures/block/cargo_frogport" / ("%s.png" % name)).convert("RGBA")
        save(recolour(img, AMBER["dark"], AMBER["light"]), ASSETS / "textures/block/freight_frogport" / ("%s.png" % name))
    write_json(ASSETS / "blockstates/freight_frogport.json",
               {"variants": {"": {"model": "%s:block/freight_frogport/block" % MOD}}})
    write_json(ASSETS / "models/item/freight_frogport.json",
               read_model(ASSETS / "models/item/cargo_frogport.json", "cargo_frogport", "freight_frogport"))
    loot("freight_frogport")


def gen_postbox():
    for part in ("closed", "open"):
        write_json(ASSETS / "models/block/freight_postbox" / ("%s.json" % part),
                   read_model(ASSETS / "models/block/cargo_postbox" / ("%s.json" % part), "cargo_postbox", "freight_postbox"))
    for name in ("cargo_postbox", "cargo_postbox_open", "cargo_postbox_closed"):
        img = Image.open(ASSETS / "textures/block/cargo_postbox" / ("%s.png" % name)).convert("RGBA")
        save(recolour(img, AMBER["dark"], AMBER["light"]),
             ASSETS / "textures/block/freight_postbox" / ("%s.png" % name.replace("cargo_", "freight_")))
    state = (ASSETS / "blockstates/cargo_postbox.json").read_text().replace("cargo_postbox", "freight_postbox")
    write_json(ASSETS / "blockstates/freight_postbox.json", json.loads(state))
    write_json(ASSETS / "models/item/freight_postbox.json",
               read_model(ASSETS / "models/item/cargo_postbox.json", "cargo_postbox", "freight_postbox"))
    loot("freight_postbox")


def gen_boxes():
    """The Freight Container (amber) and the Pallet (brown): the Cargo Crate's box recoloured."""
    for name, spec in (("freight_container", AMBER), ("pallet", BROWN)):
        for tex in ("crate", "particle"):
            img = Image.open(ASSETS / "textures/item/cargo_crate" / ("%s.png" % tex)).convert("RGBA")
            save(recolour(img, spec["dark"], spec["light"]), ASSETS / "textures/item" / name / ("%s.png" % tex))
        write_json(ASSETS / "models/item" / ("%s.json" % name), {
            "parent": "create:item/package/cardboard_12x12",
            "textures": {"0": "%s:item/%s/crate" % (MOD, name), "particle": "%s:item/%s/particle" % (MOD, name)},
        })


# --- recipes and advancement ---

def plate():
    return {"tag": "createevenmorerecipes:gated/plates/blazesteel"}


RECIPES = {
    # Cargo machines, strengthened: one more Network Mechanism's worth of plates around the Cargo part.
    "container_packager": {"type": "minecraft:crafting_shaped", "category": "misc",
                           "pattern": ["SNS", "SXS", " S "],
                           "key": {"S": plate(), "X": item(lg("cargo_packager")), "N": item(lg("network_mechanism"))},
                           "result": {"count": 1, "id": lg("container_packager")}},
    "pallet_wrapper": {"type": "minecraft:crafting_shaped", "category": "misc",
                       "pattern": ["SNS", "BXB", " S "],
                       "key": {"S": plate(), "X": item(lg("cargo_packager")), "N": item(lg("network_mechanism")),
                               "B": item("minecraft:barrel")},
                       "result": {"count": 1, "id": lg("pallet_wrapper")}},
    "freight_frogport": {"type": "minecraft:crafting_shaped", "category": "misc",
                         "pattern": ["SNS", "SXS", " S "],
                         "key": {"S": plate(), "X": item(lg("cargo_frogport")), "N": item(lg("network_mechanism"))},
                         "result": {"count": 1, "id": lg("freight_frogport")}},
    "freight_postbox": {"type": "minecraft:crafting_shaped", "category": "misc",
                        "pattern": ["SNS", "SXS", " S "],
                        "key": {"S": plate(), "X": item(lg("cargo_postbox")), "N": item(lg("network_mechanism"))},
                        "result": {"count": 1, "id": lg("freight_postbox")}},
}


def advancement():
    items = list(RECIPES)
    write_json(DATA / "advancement/kinetic/freight_logistics.json", {
        "display": {
            "icon": {"id": lg("container_packager")},
            "title": {"translate": "advancements.%s.kinetic.freight_logistics.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.freight_logistics.description" % MOD},
            "frame": "goal", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/industrial_logistics"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    for name, spec in PACKAGERS.items():
        gen_packager(name, spec)
    gen_frogport()
    gen_postbox()
    gen_boxes()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/indlog" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Industrial Logistics chat 2 assets and data.")


if __name__ == "__main__":
    main()
