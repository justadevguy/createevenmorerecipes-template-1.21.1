#!/usr/bin/env python3
"""Generates the Brass Crafting Bench's models, blockstate, loot table and GUI texture (Frontier stage FR13). Never
hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/frontier/gen_crafting_bench.py

The body is Create's brass casing under a slab of crafting table (vanilla textures); a shaft stub at the bottom is
the part that spins (partial model, drawn by Workshop's SpinningPartRenderer). Output (assets/createevenmorerecipes,
data/createevenmorerecipes):
    models/block/brass_crafting_bench/{block,shaft,item}.json, models/item/brass_crafting_bench.json
    blockstates/brass_crafting_bench.json
    loot_table/blocks/brass_crafting_bench.json (the block only; its contents drop from the block entity's code)
    textures/gui/crafting_bench.png (256x256 sheet: the 176x166 background plus the sprites listed in SPRITES)
The tag entries (mineable/pickaxe, frontier_items) are hand-appended lines, not written here. Everything is opaque
except the GUI's disabled-slot overlay (a GUI texture, so no render type is needed).
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, ROOT, box, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

# GUI geometry: kept in sync by hand with BrassCraftingBenchMenu / BrassCraftingBenchScreen.
GRID_X, GRID_Y = 14, 17
OUT_X, OUT_Y = 116, 17
INV_Y, HOTBAR_Y = 84, 142
ARROW = (80, 36)            # 22x16 progress arrow
BUTTON = (81, 56)           # 20x18 lock button
# Sprites in the sheet (x, y, w, h).
SPRITES = {
    "arrow_empty": (176, 0, 22, 16),
    "arrow_full": (176, 16, 22, 16),
    "button_unlocked": (176, 32, 20, 18),
    "button_unlocked_hover": (196, 32, 20, 18),
    "button_locked": (176, 50, 20, 18),
    "button_locked_hover": (196, 50, 20, 18),
    "slot_disabled": (176, 68, 16, 16),
}

PANEL = (198, 198, 198, 255)
WHITE = (255, 255, 255, 255)
SHADOW = (85, 85, 85, 255)
BLACK = (0, 0, 0, 255)
WELL = (139, 139, 139, 255)
WELL_DARK = (55, 55, 55, 255)
BRASS = [(0x6E, 0x4B, 0x16, 255), (0x9A, 0x6E, 0x22, 255), (0xC9, 0x9A, 0x3C, 255), (0xE8, 0xC8, 0x6E, 255)]


def rect(px, x0, y0, x1, y1, colour):
    for y in range(y0, y1):
        for x in range(x0, x1):
            px[x, y] = colour


def panel(px, x0, y0, x1, y1):
    """A vanilla-style raised panel: white top-left edge, dark bottom-right edge, black corners."""
    rect(px, x0, y0, x1, y1, PANEL)
    rect(px, x0 + 1, y0, x1 - 1, y0 + 1, BLACK)
    rect(px, x0 + 1, y1 - 1, x1 - 1, y1, BLACK)
    rect(px, x0, y0 + 1, x0 + 1, y1 - 1, BLACK)
    rect(px, x1 - 1, y0 + 1, x1, y1 - 1, BLACK)
    rect(px, x0 + 1, y0 + 1, x1 - 2, y0 + 3, WHITE)
    rect(px, x0 + 1, y0 + 1, x0 + 3, y1 - 2, WHITE)
    rect(px, x1 - 3, y0 + 3, x1 - 1, y1 - 1, SHADOW)
    rect(px, x0 + 3, y1 - 3, x1 - 1, y1 - 1, SHADOW)


def slot_well(px, x, y):
    """An 18x18 inset slot well whose item area starts at (x + 1, y + 1)."""
    rect(px, x, y, x + 18, y + 18, WELL)
    rect(px, x, y, x + 17, y + 1, WELL_DARK)
    rect(px, x, y, x + 1, y + 17, WELL_DARK)
    rect(px, x + 1, y + 17, x + 18, y + 18, WHITE)
    rect(px, x + 17, y + 1, x + 18, y + 18, WHITE)


def arrow(px, ox, oy, full):
    """A right arrow 22x16: shaft rows 5-10, head 11-21. Empty = grey, full = brass."""
    colour = BRASS[2] if full else WELL
    edge = BRASS[0] if full else WELL_DARK
    cells = set()
    for y in range(5, 11):
        for x in range(0, 14):
            cells.add((x, y))
    for i in range(0, 8):
        for y in range(i, 16 - i):
            cells.add((14 + i, y))
    for (x, y) in cells:
        px[ox + x, oy + y] = colour
    for (x, y) in cells:
        if (x, y - 1) not in cells or (x - 1, y) not in cells:
            px[ox + x, oy + y] = edge if not full else BRASS[3]
        if (x, y + 1) not in cells or (x + 1, y) not in cells:
            px[ox + x, oy + y] = edge


def button(px, ox, oy, locked, hover):
    """A 20x18 button with a padlock: open (shackle lifted to one side) or closed."""
    base = (178, 178, 178, 255) if not hover else (205, 205, 215, 255)
    rect(px, ox, oy, ox + 20, oy + 18, base)
    rect(px, ox, oy, ox + 20, oy + 1, BLACK)
    rect(px, ox, oy + 17, ox + 20, oy + 18, BLACK)
    rect(px, ox, oy, ox + 1, oy + 18, BLACK)
    rect(px, ox + 19, oy, ox + 20, oy + 18, BLACK)
    rect(px, ox + 1, oy + 1, ox + 19, oy + 2, WHITE)
    rect(px, ox + 1, oy + 1, ox + 2, oy + 17, WHITE)
    rect(px, ox + 2, oy + 16, ox + 19, oy + 17, SHADOW)
    rect(px, ox + 18, oy + 2, ox + 19, oy + 17, SHADOW)
    # Lock body (brass) 8x6 at (6, 9), shackle above.
    rect(px, ox + 6, oy + 9, ox + 14, oy + 15, BRASS[2])
    rect(px, ox + 6, oy + 9, ox + 14, oy + 10, BRASS[3])
    rect(px, ox + 6, oy + 14, ox + 14, oy + 15, BRASS[0])
    rect(px, ox + 9, oy + 11, ox + 11, oy + 13, BLACK)
    steel = (60, 60, 66, 255)
    if locked:
        rect(px, ox + 7, oy + 4, ox + 9, oy + 9, steel)
        rect(px, ox + 11, oy + 4, ox + 13, oy + 9, steel)
        rect(px, ox + 7, oy + 3, ox + 13, oy + 5, steel)
    else:
        rect(px, ox + 7, oy + 4, ox + 9, oy + 9, steel)
        rect(px, ox + 7, oy + 2, ox + 13, oy + 4, steel)
        rect(px, ox + 11, oy + 2, ox + 13, oy + 5, steel)


def disabled_slot(px, ox, oy):
    """Translucent dark overlay with a slash, drawn over a disabled grid slot."""
    for y in range(16):
        for x in range(16):
            px[ox + x, oy + y] = (40, 40, 44, 190)
    for i in range(16):
        px[ox + i, oy + 15 - i] = (200, 60, 60, 230)
        if i + 1 < 16:
            px[ox + i + 1, oy + 15 - i] = (200, 60, 60, 230)


def gui():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    px = img.load()
    panel(px, 0, 0, 176, 166)
    for r in range(3):
        for c in range(3):
            slot_well(px, GRID_X - 1 + c * 18, GRID_Y - 1 + r * 18)
            slot_well(px, OUT_X - 1 + c * 18, OUT_Y - 1 + r * 18)
    for r in range(3):
        for c in range(9):
            slot_well(px, 7 + c * 18, INV_Y - 1 + r * 18)
    for c in range(9):
        slot_well(px, 7 + c * 18, HOTBAR_Y - 1)
    arrow(px, ARROW[0], ARROW[1], False)
    arrow(px, *SPRITES["arrow_empty"][:2], False)
    arrow(px, *SPRITES["arrow_full"][:2], True)
    button(px, *SPRITES["button_unlocked"][:2], False, False)
    button(px, *SPRITES["button_unlocked_hover"][:2], False, True)
    button(px, *SPRITES["button_locked"][:2], True, False)
    button(px, *SPRITES["button_locked_hover"][:2], True, True)
    disabled_slot(px, *SPRITES["slot_disabled"][:2])
    return img


def frame():
    """Brass casing under a slab of crafting table; the bottom 2 px are clear so the shaft stub shows."""
    table_faces = {"north": "#front", "south": "#side", "east": "#side", "west": "#side", "up": "#top", "down": "#casing"}
    return [
        box([0, 2, 0], [16, 12, 16], "#casing", name="casing"),
        box([0, 12, 0], [16, 16, 16], table_faces, name="table"),
    ]


def shaft():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return [box([6, 0, 6], [10, 3, 10], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")]


def model(elements, keys):
    textures = {
        "casing": "create:block/brass_casing",
        "front": "minecraft:block/crafting_table_front",
        "side": "minecraft:block/crafting_table_side",
        "top": "minecraft:block/crafting_table_top",
        "axis": "create:block/axis",
        "axis_top": "create:block/axis_top",
    }
    return {
        "parent": "minecraft:block/block",
        "textures": {k: textures[k] for k in keys} | {"particle": "create:block/brass_casing"},
        "elements": elements,
    }


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    save_texture("gui/crafting_bench", gui())
    frame_keys = ("casing", "front", "side", "top")
    shaft_keys = ("axis", "axis_top")
    write_model("block/brass_crafting_bench/block", model(frame(), frame_keys))
    write_model("block/brass_crafting_bench/shaft", model(shaft(), shaft_keys))
    write_model("block/brass_crafting_bench/item", model(frame() + shaft(), frame_keys + shaft_keys))
    write_model("item/brass_crafting_bench", {"parent": "createevenmorerecipes:block/brass_crafting_bench/item"})
    write_json(ASSETS / "blockstates/brass_crafting_bench.json",
               {"variants": {"": {"model": "createevenmorerecipes:block/brass_crafting_bench/block"}}})
    write_json(DATA / "loot_table/blocks/brass_crafting_bench.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "createevenmorerecipes:brass_crafting_bench"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "createevenmorerecipes:blocks/brass_crafting_bench",
    })


if __name__ == "__main__":
    main()
