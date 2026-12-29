"""War Ruins III chat 1: the Field Cannon and Mortar, razor wire, land mine, tank trap, and the Walker Companion and Scout Drone
(art, models, loot, recipes, text). Run after editing: python3 tools/ruins/gen_arsenal.py. Java: src/.../arsenal/.
Salvage, war parts and shells are items_table lines, the Salvage Bench a benches_table entry, sandbags a gen_decor line."""
import sys
from pathlib import Path

from PIL import Image

sys.path[:0] = [str(Path(__file__).resolve().parents[1]), str(Path(__file__).resolve().parents[1] / "tables")]
import genlib as g
from gen_enemies import machine

M = g.MOD
STEEL, IRON = "#%s:gated/plates/steel" % M, "#c:ingots/iron"
BOOM = "combustion_mechanism"


def fill(base, *rows):
    img = Image.new("RGBA", (16, 16), base + (255,))
    for y, height, colour in rows:
        g.rect(img, 0, y, 16, y + height, colour)
    return img


def element(a, b, texture, angle=0):
    out = {"from": a, "to": b, "faces": {f: {"texture": "#" + texture} for f in ("north", "south", "east", "west", "up", "down")}}
    if angle:
        out["rotation"] = {"origin": [8, 8, 8], "axis": "y", "angle": angle}
    return out


def block(bid, textures, elements, facing=False, cutout=False, drop=True):
    refs = {k: v if ":" in v else "%s:block/%s" % (M, v) for k, v in textures.items()}
    model = {"parent": "minecraft:block/block", "textures": {**refs, "particle": next(iter(refs.values()))}, "elements": elements}
    if cutout:
        model["render_type"] = "minecraft:cutout"
    g.write_model("block/" + bid, model)
    name = "%s:block/%s" % (M, bid)
    turns = {"facing=north": {}, "facing=east": {"y": 90}, "facing=south": {"y": 180}, "facing=west": {"y": 270}} if facing else {"": {}}
    g.write_json(g.ASSETS / ("blockstates/%s.json" % bid), {"variants": {k: {"model": name, **v} for k, v in turns.items()}})
    g.block_item(bid, name)
    if drop:
        g.loot(bid)
    g.tag("minecraft:block/mineable/pickaxe", [bid])


# ---- Blocks (the guns point north) ---------------------------------------------------------------------------------
olive, dark = (86, 96, 66), (48, 52, 58)
g.save_texture("block/field_gun", fill(olive, (1, 2, g.shade(olive, 1.3)), (12, 3, g.shade(olive, 0.65))))
g.save_texture("block/field_gun_barrel", fill(dark, (2, 2, g.shade(dark, 1.8)), (11, 1, g.shade(dark, 0.6))))
wheels = [element([1, 0, 5], [3, 7, 12], "metal"), element([13, 0, 5], [15, 7, 12], "metal"), element([3, 2, 7], [13, 4, 9], "metal")]
block("field_cannon", {"body": "field_gun", "metal": "field_gun_barrel"}, wheels + [
    element([4, 3, 5], [12, 8, 13], "body"), element([6, 6, -6], [10, 10, 11], "metal"), element([5, 5, -7], [11, 11, -5], "metal"),
    element([7, 0, 12], [9, 2, 19], "body")], facing=True)
block("field_mortar", {"body": "field_gun", "metal": "field_gun_barrel"}, [
    element([2, 0, 2], [14, 2, 14], "body"), element([5, 2, 6], [11, 9, 12], "metal"), element([5, 8, 4], [11, 15, 10], "metal"),
    element([4, 13, 3], [12, 16, 11], "metal"), element([3, 2, 3], [5, 8, 5], "body"), element([11, 2, 3], [13, 8, 5], "body")],
    facing=True)

wire = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in (x % 8, 15 - x % 8, 4 + (x // 2) % 3):
        g.rect(wire, x, y, x + 1, y + 1, (150, 154, 160))
for x, y in ((3, 2), (10, 5), (6, 12), (13, 9), (1, 8)):
    g.rect(wire, x - 1, y, x + 2, y + 1, (216, 220, 228))
    g.rect(wire, x, y - 1, x + 1, y + 2, (216, 220, 228))
g.save_texture("block/razor_wire", wire)
g.write_model("block/razor_wire", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
                                   "textures": {"cross": "%s:block/razor_wire" % M}})
g.write_json(g.ASSETS / "blockstates/razor_wire.json", {"variants": {"": {"model": "%s:block/razor_wire" % M}}})
g.flat_item("razor_wire", "%s:block/razor_wire" % M)
g.loot("razor_wire")
g.tag("minecraft:block/mineable/pickaxe", ["razor_wire"])

g.save_texture("block/land_mine", fill((70, 80, 52), (6, 4, (110, 120, 80))))
g.save_texture("block/land_mine_cap", fill((180, 44, 36), (2, 3, (226, 90, 70))))
block("land_mine", {"body": "land_mine", "cap": "land_mine_cap"}, [
    element([3, 0, 3], [13, 2, 13], "body"), element([6, 2, 6], [10, 3, 10], "cap")])
g.save_texture("block/tank_trap", fill((96, 62, 46), (1, 2, (140, 98, 72)), (13, 2, (58, 38, 30))))
block("tank_trap", {"beam": "tank_trap"}, [
    element([6, 0, 0], [10, 4, 16], "beam", 45), element([0, 0, 6], [16, 4, 10], "beam", 45), element([6, 3, 6], [10, 16, 10], "beam"),
    element([4, 8, 7], [12, 11, 9], "beam", 45)])

# ---- The two machines: item icons and entity skins -----------------------------------------------------------------
walker = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x1, y1, x2, y2, c in ((4, 3, 12, 10, olive), (6, 1, 10, 3, dark), (6, 2, 10, 3, (60, 220, 140)), (2, 5, 4, 8, dark),
                          (12, 5, 14, 8, dark), (4, 10, 7, 15, dark), (9, 10, 12, 15, dark), (5, 5, 11, 6, g.shade(olive, 1.4))):
    g.rect(walker, x1, y1, x2, y2, c)
drone = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for x1, y1, x2, y2, c in ((5, 7, 11, 11, olive), (1, 8, 15, 9, dark), (7, 9, 9, 10, (60, 220, 140)), (0, 5, 5, 6, (190, 196, 204)),
                          (11, 5, 16, 6, (190, 196, 204)), (2, 6, 3, 8, dark), (13, 6, 14, 8, dark)):
    g.rect(drone, x1, y1, x2, y2, c)
for bid, img in (("walker_companion", walker), ("scout_drone", drone)):
    g.save_texture("item/" + bid, img)
    g.flat_item(bid)
    g.save_texture("entity/arsenal/" + bid, machine(bid, {"body": ((46, 54, 36), (132, 148, 100)), "eyes": (60, 220, 140)}))

# ---- Recipes: every war machine holds a Combustion Mechanism -------------------------------------------------------
g.shaped("crafting/arsenal/field_cannon", [" B ", "PMP", "DPD"], {"B": "war_barrel", "P": STEEL, "M": BOOM, "D": "war_drive"},
         "field_cannon")
g.shaped("crafting/arsenal/field_mortar", [" B ", "SMS", "PDP"],
         {"B": "war_barrel", "S": "war_sight", "P": STEEL, "M": BOOM, "D": "war_drive"}, "field_mortar")
g.shaped("crafting/arsenal/walker_companion", [" S ", "BMB", "D D"], {"S": "war_sight", "B": "war_barrel", "M": BOOM, "D": "war_drive"},
         "walker_companion")
g.shaped("crafting/arsenal/scout_drone", ["D D", " M ", " S "], {"D": "war_drive", "M": BOOM, "S": "war_sight"}, "scout_drone")
g.shaped("crafting/arsenal/razor_wire", ["N N", " I ", "N N"], {"N": "#c:nuggets/iron", "I": IRON}, "razor_wire", 8)
g.shaped("crafting/arsenal/land_mine", [" P ", "IGI"],
         {"P": "minecraft:stone_pressure_plate", "I": IRON, "G": "minecraft:gunpowder"}, "land_mine", 2)
g.shaped("crafting/arsenal/tank_trap", ["I I", " I ", "I I"], {"I": IRON}, "tank_trap", 4)

# ---- Text -----------------------------------------------------------------------------------------------------------
THINGS = [
    ("block", "field_cannon", "Field Cannon", "Loaded and fired by hand, flat and hard.",
     "Right-click with a shell to load it, then right-click again to fire the way you look. It reloads for 2 seconds. Shells hurt "
     "only hostile mobs and break nothing."),
    ("block", "field_mortar", "Field Mortar", "Lobs shells over walls.",
     "Right-click with a shell to load it, then right-click to fire toward where you face. Sneak and right-click to change the range: "
     "10, 18, 26, 34 or 42 blocks. The shell flies high, so you can stay behind a wall, and bursts 4 blocks wide."),
    ("block", "razor_wire", "Razor Wire", "Slows and cuts hostile mobs.",
     "Hostile mobs caught in it crawl and take 2 damage twice a second. Players and animals pass freely."),
    ("block", "land_mine", "Land Mine", "Bursts under a hostile mob.",
     "The first hostile mob to step on it sets it off: 20 damage to hostile mobs within 3 blocks. It breaks no blocks and ignores "
     "players and animals."),
    ("block", "tank_trap", "Tank Trap", "Too tall to step over.",
     "Crossed beams that mobs cannot climb. Set a row of them to steer attackers into your wire, mines and guns."),
    ("item", "walker_companion", "Walker Companion", "A small war walker that fights for you.",
     "Use it on the ground to unfold it. It follows you and fights hostile mobs. Right-click to make it stay or follow, right-click "
     "with an iron ingot to mend it, and sneak and right-click to fold it up. If wrecked it drops its kit, badly damaged."),
    ("item", "scout_drone", "Scout Drone", "Hovers by you and marks enemies.",
     "Use it on the ground to launch it. Hostile mobs it can see within 24 blocks glow through walls. Right-click to make it hover "
     "in place or follow, right-click with an iron ingot to mend it, and sneak and right-click to fold it up."),
]
text = {}
for kind, bid, name, tip, info in THINGS:
    text["%s.%s.%s" % (kind, M, bid)] = name
    text.update(g.info(bid, info))
    text.update(g.tooltip("%s.%s.%s" % (kind, M, bid), tip))
for key, value in (("loaded", "Loaded: %s"), ("empty", "Load a shell first"), ("reloading", "Reloading"), ("range", "Range: %s blocks")):
    text["%s.war_gun.%s" % (M, key)] = value
text.update({M + ".machine.stay": "Holding here", M + ".machine.follow": "Following you", "entity.%s.war_shell" % M: "War Shell",
             "entity.%s.walker_companion" % M: "Walker Companion", "entity.%s.scout_drone" % M: "Scout Drone"})
g.lang(text)
