#!/usr/bin/env python3
"""Steel Variants, chat 8: Armour Steel. The Bulkhead Door and the Impact Package Catcher (the Drop Press, Armoured Vault, armour
set, plates and decor come from the tables and gen_decor.py).

    python3 tools/steelvariants/gen_armour.py     (after gen_steel_variants.py)

Owns: their textures, models, blockstates, item models, loot, crafting recipes, JEI info and lang keys. Java:
`steelvariants/Armour`; guide: `guide/systems/steel-variants.md`.
"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

M = g.MOD
TEX = "block/armour/"
BLOCKS = ["bulkhead_door", "impact_package_catcher"]
DARK, METAL, LIGHT, WARN = (38, 44, 34), (92, 102, 80), (140, 152, 122), (216, 170, 40)
FACINGS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def texture(name, draw):
    img = Image.new("RGBA", (16, 16), METAL + (255,))
    draw(ImageDraw.Draw(img))
    g.save_texture(TEX + name, img)
    return "%s:%s%s" % (M, TEX, name)


def armour_face(d):
    d.rectangle([0, 0, 15, 15], outline=DARK)
    d.rectangle([1, 1, 14, 14], outline=LIGHT)
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
        d.point((x, y), DARK)


def hazard(d):
    armour_face(d)
    for i in range(-16, 16, 6):
        d.line([i, 9, i + 4, 5], fill=WARN, width=2)


def cushion(d):
    d.rectangle([0, 0, 15, 15], fill=(188, 180, 160))
    for i in range(3, 16, 5):
        d.line([i, 0, i, 15], (150, 142, 124))
        d.line([0, i, 15, i], (150, 142, 124))
    d.rectangle([0, 0, 15, 15], outline=DARK)


def box(frm, to, key):
    faces = {f: {"texture": "#" + key} for f in ("north", "south", "east", "west", "up", "down")}
    return {"from": frm, "to": to, "faces": faces}


def model(name, textures, elements):
    g.write_model("block/armour/" + name, {"parent": "minecraft:block/block", "textures": textures, "elements": elements})
    return "%s:block/armour/%s" % (M, name)


def assets():
    door, warn = texture("bulkhead_door", armour_face), texture("bulkhead_door_hazard", hazard)
    side, top = texture("catcher_side", armour_face), texture("catcher_top", cushion)
    closed = model("bulkhead_door", {"particle": door, "a": door, "w": warn},
                   [box([0, 0, 6], [16, 6, 10], "a"), box([0, 6, 5.5], [16, 10, 10.5], "w"), box([0, 10, 6], [16, 16, 10], "a")])
    opened = model("bulkhead_door_open", {"particle": door, "w": warn}, [box([0, 14, 5.5], [16, 16, 10.5], "w")])
    variants = {}
    for facing, y in FACINGS:
        for is_open, name in (("false", closed), ("true", opened)):
            variants["facing=%s,open=%s" % (facing, is_open)] = {"model": name, "y": y}
    g.write_json(g.ASSETS / "blockstates/bulkhead_door.json", {"variants": variants})
    catcher = model("impact_package_catcher", {"particle": side, "s": side, "c": top},
                    [box([0, 0, 0], [16, 10, 16], "s"), box([1, 10, 1], [15, 12, 15], "c")])
    g.write_json(g.ASSETS / "blockstates/impact_package_catcher.json", {"variants": {"": {"model": catcher}}})
    g.block_item("bulkhead_door", closed)
    g.block_item("impact_package_catcher", catcher)


def data():
    door_plate = "#%s:gated/plates/armour_steel" % M
    g.shaped("crafting/steel_variants/bulkhead_door", ["PAP", "HTH", "PAP"],
             {"P": M + ":armour_plate", "A": door_plate, "H": M + ":blast_hinge", "T": M + ":thermal_mechanism"}, M + ":bulkhead_door", 4)
    g.shaped("crafting/steel_variants/impact_package_catcher", ["W W", "PHP", "PTP"],
             {"W": "#minecraft:wool", "P": M + ":armour_plate", "H": "minecraft:hopper", "T": M + ":thermal_mechanism"},
             M + ":impact_package_catcher")
    for block in BLOCKS:
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", BLOCKS)
    g.tag("minecraft:block/needs_iron_tool", BLOCKS)


def advancements():
    return g.advancement("steel_variants/package_catcher", M + ":impact_package_catcher", "steel_variants/root", "Safe Landing",
                  "Build an Impact Package Catcher", items=[M + ":impact_package_catcher"])


def lang():
    entries = {"block.%s.bulkhead_door" % M: "Bulkhead Door", "block.%s.impact_package_catcher" % M: "Impact Package Catcher",
               "%s.device.part.caught" % M: "Caught"}
    entries.update(g.tooltip("block.%s.bulkhead_door" % M, "A plate door that no explosion breaks. _Redstone_ opens it.",
                             ("When placed side by side", "Doors facing the same way open as _one_, up to 64 blocks."),
                             ("When powered", "Retracts into its top frame.")))
    entries.update(g.tooltip("block.%s.impact_package_catcher" % M, "A cushion that catches flying _Packages_ into nine slots.",
                             ("When a package lands", "It is stored; _funnels_, _arms_ and hoppers take it out."),
                             ("When you fall on it", "No fall damage.")))
    entries.update(advancements())
    g.lang(entries)
    g.info("bulkhead_door", "Bulkhead Doors facing the same way and touching open together when any of them gets a Redstone signal. "
                         "Explosions cannot break them.")
    g.info("impact_package_catcher", "Catches Packages that fly or fall onto it and keeps up to nine. A comparator reads how full it is.")


if __name__ == "__main__":
    assets()
    data()
    lang()
