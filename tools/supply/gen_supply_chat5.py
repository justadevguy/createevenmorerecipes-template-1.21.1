#!/usr/bin/env python3
"""Generates Supply Chain chat 5's assets and data (never hand-edit them): the Factory Floor Board (texture, model,
recipe, loot, mineable tag), the `smart_factory` advancement and the lang keys of the supply hatches and the board.
The four hatch blocks themselves come from `tools/multiblocks/gen_multiblocks.py`.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/supply/gen_supply_chat5.py
"""

import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
import genlib as g  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

MOD = g.MOD
ID = "%s:" % MOD
NAME = "factory_floor_board"
BRASS = [(0.0, (62, 44, 16)), (0.5, (188, 142, 62)), (1.0, (252, 224, 140))]
DARK = [(0.0, (10, 12, 16)), (0.6, (38, 46, 56)), (1.0, (84, 100, 116))]


def rect(px, x0, y0, x1, y1, colour):
    for y in range(y0, y1):
        for x in range(x0, x1):
            px[x, y] = colour


def textures():
    casing = g.create_texture("block/copper_casing")
    g.save_texture("block/%s/body" % NAME, g.recolour(casing, BRASS))
    face = g.recolour(casing, DARK)
    px = face.load()
    # four structure rows: a status lamp and a progress bar each
    for row, (lamp, length) in enumerate((((96, 208, 96), 8), ((96, 208, 96), 6), ((232, 76, 60), 3), ((240, 200, 70), 5))):
        y = 3 + row * 3
        rect(px, 3, y, 5, y + 2, lamp + (255,))
        rect(px, 6, y, 6 + length, y + 2, (110, 232, 206, 255))
    g.save_texture("block/%s/front" % NAME, face)


def panel():
    body = "%sblock/%s/body" % (ID, NAME)
    faces = {f: "#body" for f in ("east", "south", "west", "up", "down")}
    g.write_model("block/%s/block" % NAME, {"parent": "minecraft:block/block", "textures": {
        "body": body, "front": "%sblock/%s/front" % (ID, NAME), "particle": body}, "elements": [
        g.box((0, 1, 13), (16, 15, 16), dict(faces, north="#front")),
    ]})
    g.facing_blockstate(NAME)
    g.block_item(NAME)


def recipe():
    g.shapeless("crafting/supply/%s" % NAME,
                ["create:copper_casing", "create:display_board", "create:electron_tube", "logistics_mechanism"], NAME)


def advancement():
    names = ["gm_supply_hatch", "gm_dispatch_hatch", "gm_fluid_supply_hatch", "gm_maintenance_bin", NAME]
    g.write_json(g.DATA / "advancement/kinetic/smart_factory.json", {
        "display": {
            "icon": {"id": ID + "gm_supply_hatch"},
            "title": {"translate": "advancements.%s.kinetic.smart_factory.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.smart_factory.description" % MOD},
            "frame": "goal", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "parent": ID + "kinetic/control_centre",
        "criteria": {n: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": ID + n}]}} for n in names},
        "requirements": [names]})


C = "createevenmorerecipes."
S = C + "gm.supply."
B = C + "gm.board."
LANG = {
    "block.%s.%s" % (MOD, NAME): "Factory Floor Board",
    S + "status.idle": "Idle",
    S + "status.not_tuned": "Not tuned to a network",
    S + "status.no_address": "No address",
    S + "status.no_recipe": "No recipe to order for",
    S + "status.stocked": "Stocked",
    S + "status.ordered": "Ordered, on the way",
    S + "status.missing": "Network lacks %s",
    S + "tuned": "Tuned to a logistics network",
    S + "untuned": "Not tuned: break it and click a Stock Link with it",
    S + "address": "Address: %s",
    S + "makes": "Makes: %s",
    S + "choice_set": "Structure now makes %s",
    S + "choice_cleared": "Recipe choice cleared",
    S + "choice_unknown": "This structure has no recipe for that",
    B + "empty": "No structures listed (use the Link Tool)",
    B + "unloaded": "Structure at %s %s %s is unloaded",
    B + "selected": "Board selected: right-click controllers to list them",
    B + "cleared": "Board emptied",
    B + "added": "Structure listed",
    B + "full": "The board lists at most %s structures",
    C + "display_source.factory_floor_board": "Factory Floor",
    "advancements.%s.kinetic.smart_factory.title" % MOD: "Self-Sufficient",
    "advancements.%s.kinetic.smart_factory.description" % MOD: "Let a factory supply itself",
    C + "info.supply.%s" % NAME:
        "Right-click the board with the Link Tool, then right-click up to 8 Grand Multiblock controllers within 64 "
        "blocks (sneak-click the board to empty it). It lists each one's state, progress and missing supplies: goggles, "
        "right-click for chat, or a Display Link. The comparator counts the structures with a problem.",
}
LANG.update(g.tooltip("block.%s.%s" % (MOD, NAME), "The _state_ of your structures on one board.",
                      ("Link Tool", "Click the board, then _controllers_."),
                      ("When right-clicked", "Lists them in chat.")))


def main():
    textures()
    panel()
    g.loot(NAME)
    g.tag("minecraft:block/mineable/pickaxe", [NAME])
    recipe()
    advancement()
    g.lang(LANG)
    print("Wrote the Supply Chain chat 5 assets and data.")


if __name__ == "__main__":
    main()
