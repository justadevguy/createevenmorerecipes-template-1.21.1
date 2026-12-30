"""War Ruins enemies: their entity textures (vanilla layouts recoloured, plus armor and kit painted on the UV faces), loot,
entity type tags and text. Run after editing: python3 tools/ruins/gen_ruins.py. Java: src/.../ruins/."""
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g

M = g.MOD


def faces(u, v, w, h, d):
    """The texture rectangles (x, y, width, height) of a model box of w*h*d pixels at texOffs(u, v)."""
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "side": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "other": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


# IllagerModel boxes (64x64)
HEAD, BODY, ROBE = faces(0, 0, 8, 10, 8), faces(16, 20, 8, 12, 6), faces(0, 38, 8, 20, 6)
CROSSED = [faces(44, 22, 4, 8, 4), faces(40, 38, 8, 4, 4)]
LEG, ARM = faces(0, 22, 4, 12, 4), faces(40, 46, 4, 12, 4)
SIDES = ("side", "front", "other", "back")


def ramp(dark, light):
    return [(0.0, dark), (1.0, light)]


def tint(img, box, colours):
    """Recolours the drawn pixels of every face of a box; box is a faces() dict or a list of them."""
    for one in box if isinstance(box, list) else [box]:
        for x, y, w, h in one.values():
            part = img.crop((x, y, x + w, y + h))
            if part.getbbox():
                img.paste(g.recolour(part, colours), (x, y))


def band(img, box, top, height, colour, on=SIDES, edge=True):
    """A strap or plate `height` pixels tall, `top` pixels down the named side faces, with a darker lower edge."""
    for name in on:
        x, y, w, h = box[name]
        g.rect(img, x, y + top, x + w, y + top + height, colour)
        if edge and height > 1:
            g.rect(img, x, y + top + height - 1, x + w, y + top + height, g.shade(colour, 0.65))


def dots(img, box, face, points, colour):
    x, y, _, _ = box[face]
    for dx, dy in points:
        g.rect(img, x + dx, y + dy, x + dx + 1, y + dy + 1, colour)


def helmet(img, colour, rows=4):
    x, y, w, h = HEAD["top"]
    g.rect(img, x, y, x + w, y + h, colour)
    band(img, HEAD, 0, rows, colour)
    for face in ("side", "other", "back"):
        band(img, HEAD, rows, 1, g.shade(colour, 0.65), on=(face,), edge=False)


def illager(source, cloth, trousers):
    img = g.minecraft_texture("entity/illager/" + source).convert("RGBA")
    tint(img, [BODY, ROBE, ARM] + CROSSED, ramp(*cloth))
    tint(img, LEG, ramp(*trousers))
    return img


def save(name, img):
    g.save_texture("entity/ruins/" + name, img)


# ---- Sapper: brown leathers, hazard sash, goggles on a cap ------------------------------------------------------------
img = illager("pillager", ((40, 26, 14), (150, 108, 62)), ((28, 24, 20), (92, 80, 64)))
helmet(img, (92, 62, 34), 3)
band(img, HEAD, 2, 2, (40, 36, 34), on=("front", "side", "other"))
dots(img, HEAD, "front", [(1, 2), (2, 2), (5, 2), (6, 2)], (255, 190, 40))
for face in ("front", "back"):
    x, y, w, h = BODY[face]
    for i in range(w):
        yy = y + 1 + i
        g.rect(img, x + i, yy, x + i + 1, yy + 2, (232, 170, 24) if i % 2 else (30, 28, 26))
band(img, BODY, 9, 2, (60, 40, 22))
dots(img, BODY, "front", [(1, 9), (3, 9), (5, 9)], (196, 40, 30))
save("sapper", img)

# ---- Bulwark: dark plate with a red sash -----------------------------------------------------------------------------
img = illager("vindicator", ((34, 38, 46), (128, 138, 152)), ((24, 26, 30), (90, 96, 106)))
helmet(img, (96, 104, 118), 4)
band(img, HEAD, 4, 3, (96, 104, 118), on=("side", "other"))
band(img, BODY, 0, 5, (110, 120, 134))
band(img, BODY, 8, 2, (146, 34, 30))
dots(img, BODY, "front", [(1, 1), (6, 1), (1, 3), (6, 3)], (200, 208, 218))
band(img, ARM, 0, 3, (118, 128, 142))
band(img, LEG, 8, 4, (70, 76, 86))
save("bulwark", img)

# ---- Iron Marshal: black plate, gold trim, red crest -----------------------------------------------------------------
img = illager("vindicator", ((12, 12, 16), (74, 72, 82)), ((10, 10, 12), (56, 54, 60)))
GOLD, RED = (214, 170, 52), (170, 28, 28)
helmet(img, (40, 40, 48), 4)
band(img, HEAD, 3, 1, GOLD, edge=False)
x, y, w, h = HEAD["top"]
g.rect(img, x + 3, y, x + 5, y + h, RED)
band(img, HEAD, 0, 4, RED, on=("front",))
band(img, HEAD, 3, 1, GOLD, on=("front",), edge=False)
band(img, BODY, 0, 6, (52, 52, 62))
band(img, BODY, 0, 1, GOLD, edge=False)
band(img, BODY, 9, 2, GOLD)
dots(img, BODY, "front", [(3, 2), (4, 2), (2, 3), (3, 3), (4, 3), (5, 3), (3, 4), (4, 4)], RED)
band(img, ARM, 0, 4, (52, 52, 62))
band(img, ARM, 3, 1, GOLD, edge=False)
band(img, LEG, 9, 3, (44, 44, 52))
band(img, ROBE, 17, 2, RED)
save("iron_marshal", img)

# ---- Field Artificer: green coat, leather apron, brass goggles -------------------------------------------------------
img = illager("evoker", ((14, 46, 40), (78, 142, 112)), ((34, 28, 22), (106, 86, 60)))
BRASS = (214, 164, 78)
band(img, HEAD, 1, 2, (70, 50, 30), on=("front", "side", "other", "back"))
dots(img, HEAD, "front", [(1, 1), (2, 1), (1, 2), (2, 2), (5, 1), (6, 1), (5, 2), (6, 2)], BRASS)
dots(img, HEAD, "front", [(2, 2), (5, 2)], (90, 220, 230))
for name, box in (("body", BODY), ("robe", ROBE)):
    x, y, w, h = box["front"]
    g.rect(img, x + 1, y + (3 if name == "body" else 0), x + w - 1, y + (h if name == "body" else 14), (128, 86, 46))
band(img, BODY, 9, 2, (70, 46, 26))
dots(img, BODY, "front", [(2, 9), (4, 9), (6, 9)], BRASS)
save("field_artificer", img)

# ---- Mire Stalker: black-green bones, a camouflage wrap ---------------------------------------------------------------
img = g.minecraft_texture("entity/skeleton/bogged").convert("RGBA")
save("mire_stalker", g.recolour(img, [(0.0, (16, 22, 12)), (0.55, (66, 82, 44)), (1.0, (164, 178, 108))]))
img = g.recolour(g.minecraft_texture("entity/skeleton/bogged_overlay").convert("RGBA"),
                 [(0.0, (14, 24, 10)), (0.6, (60, 92, 30)), (1.0, (156, 204, 62))])
pixels = img.load()
for x in range(img.width):
    for y in range(img.height):
        if pixels[x, y][3] and (x * 7 + y * 13) % 11 == 0:
            pixels[x, y] = (88, 66, 34, pixels[x, y][3])
save("mire_stalker_overlay", img)

# ---- Squall Trooper: a breeze in riveted steel-blue plate -------------------------------------------------------------
img = g.recolour(g.minecraft_texture("entity/breeze/breeze").convert("RGBA"),
                 [(0.0, (22, 28, 42)), (0.55, (84, 104, 134)), (1.0, (188, 208, 232))])
pixels = img.load()
for x in range(img.width):
    for y in range(img.height):
        if pixels[x, y][3] and x % 4 == 1 and y % 5 == 2:
            pixels[x, y] = (226, 190, 90, pixels[x, y][3])
save("squall_trooper", img)

# ---- The Bulwark's tower shield (64x32, box 14x22x2 at 0,0) -----------------------------------------------------------
img = Image.new("RGBA", (64, 32))
SHIELD = faces(0, 0, 14, 22, 2)
for x, y, w, h in SHIELD.values():
    g.rect(img, x, y, x + w, y + h, (70, 76, 88))
for name in ("front", "back"):
    x, y, w, h = SHIELD[name]
    g.rect(img, x, y, x + w, y + h, (150, 158, 172))
    g.rect(img, x + 1, y + 1, x + w - 1, y + h - 1, (78, 86, 100))
    for dx in (2, w - 3):
        for dy in (2, h // 2, h - 3):
            g.rect(img, x + dx, y + dy, x + dx + 1, y + dy + 1, (206, 212, 222))
x, y, w, h = SHIELD["front"]
for row in (6, 11):  # two chevrons
    for i in range(5):
        g.rect(img, x + 2 + i, y + row + i, x + 3 + i, y + row + 2 + i, (150, 36, 32))
        g.rect(img, x + w - 3 - i, y + row + i, x + w - 2 - i, y + row + 2 + i, (150, 36, 32))
save("tower_shield", img)


# ---- Loot: supplies only, never ore or metal --------------------------------------------------------------------------
def pool(item, low, high, looting=True, chance=None, player=False):
    functions = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": low, "max": high}}]
    if looting:
        functions.append({"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
                          "count": {"type": "minecraft:uniform", "min": 0, "max": 1}})
    data = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": functions}]}
    conditions = []
    if player or chance:
        conditions.append({"condition": "minecraft:killed_by_player"})
    if chance:
        conditions.append({"condition": "minecraft:random_chance", "chance": chance})
    if conditions:
        data["conditions"] = conditions
    return data


LOOT = {
    "sapper": [pool("minecraft:gunpowder", 0, 2), pool("minecraft:emerald", 1, 1, chance=0.25),
               pool("createevenmorerecipes:salvaged_canister", 1, 1, chance=0.35), pool("createevenmorerecipes:salvaged_lamp", 1, 1, chance=0.35)],
    "bulwark": [pool("minecraft:emerald", 0, 2), pool("minecraft:leather", 0, 2)],
    "mire_stalker": [pool("minecraft:bone", 0, 2), pool("minecraft:arrow", 0, 2), pool("minecraft:slime_ball", 0, 1)],
    "squall_trooper": [pool("minecraft:breeze_rod", 1, 2, player=True)],
    "field_artificer": [pool("minecraft:emerald", 0, 2), pool("minecraft:glowstone_dust", 0, 3), pool("minecraft:redstone", 0, 3)],
    "iron_marshal": [pool("minecraft:emerald", 12, 20), pool("minecraft:golden_apple", 1, 2, looting=False),
                     pool("minecraft:totem_of_undying", 1, 1, looting=False, player=True)],
}
for name, pools in LOOT.items():
    g.write_json(g.DATA / ("loot_table/entities/%s.json" % name), {"type": "minecraft:entity", "pools": pools})

# ---- Tags -------------------------------------------------------------------------------------------------------------
ILLAGERS = ["sapper", "bulwark", "field_artificer", "iron_marshal"]
g.tag("minecraft:entity_type/illager_friends", ILLAGERS)
g.tag("minecraft:entity_type/skeletons", ["mire_stalker"])
for path in ("deflects_projectiles", "fall_damage_immune", "no_anger_from_wind_charge"):
    g.tag("minecraft:entity_type/" + path, ["squall_trooper"])

# ---- Text -------------------------------------------------------------------------------------------------------------
NAMES = {"sapper": "Sapper", "bulwark": "Bulwark", "mire_stalker": "Mire Stalker", "squall_trooper": "Squall Trooper",
         "field_artificer": "Field Artificer", "iron_marshal": "Iron Marshal"}
ABOUT = {
    "sapper": "A pillager that lobs charges with a short fuse. They hurt, but never break blocks. Step away from where one lands.",
    "bulwark": "Its tower shield stops anything from the front. It turns slowly: get behind it, strike right after it swings, "
               "or hit the shield with an axe to knock it down for 5 seconds.",
    "mire_stalker": "A bogged whose arrows burst into a small cloud of poison and slowness where they land.",
    "squall_trooper": "An armoured breeze. Every few seconds it winds up a gust that drags players within 12 blocks toward it. "
                      "Break line of sight while it inhales.",
    "field_artificer": "An illager engineer. It keeps its distance and every few seconds heals the mobs around it and makes "
                       "them stronger and faster. Kill it first.",
    "iron_marshal": "A champion with 150 health and a boss bar. It slams the ground next to you, and below half health "
                    "sounds a rally that strengthens nearby mobs.",
}
text = {"entity.%s.sapper_charge" % M: "Sapper Charge"}
for key, name in NAMES.items():
    text["entity.%s.%s" % (M, key)] = name
    text["item.%s.%s_spawn_egg" % (M, key)] = name + " Spawn Egg"
    text.update(g.info(key + "_spawn_egg", ABOUT[key]))
    g.write_json(g.ASSETS / ("models/item/%s_spawn_egg.json" % key), {"parent": "minecraft:item/template_spawn_egg"})
g.lang(text)

# ---- War drum (the Proving Grounds) and Warforged Cleaver --------------------------------------------------------------
def drum_side():
    img = Image.new("RGBA", (16, 16), (92, 58, 34, 255))
    for x in range(0, 16, 4):
        g.rect(img, x, 0, x + 1, 16, (68, 42, 24, 255))
    for y in (0, 13):
        g.rect(img, 0, y, 16, y + 3, (74, 76, 84, 255))
        for x in range(1, 16, 4):
            g.rect(img, x, y + 1, x + 1, y + 2, (170, 172, 180, 255))
    for i in range(16):  # the lacing
        y = 3 + (i % 8 if i % 8 < 5 else 8 - i % 8) * 2
        g.rect(img, i, min(y, 12), i + 1, min(y, 12) + 1, (206, 180, 130, 255))
    return img


def drum_top():
    img = Image.new("RGBA", (16, 16), (74, 76, 84, 255))
    for y in range(16):
        for x in range(16):
            d = (x - 7.5) ** 2 + (y - 7.5) ** 2
            if d < 49:
                img.putpixel((x, y), (150, 46, 38, 255) if d < 6 else (214, 190, 146, 255) if d > 16 or d < 12 else (120, 90, 60, 255))
    return img


for part, img in (("side", drum_side()), ("top", drum_top())):
    g.save_texture("block/war_drum_%s" % part, img)
g.write_model("block/war_drum", {"parent": "minecraft:block/cube_column",
                                 "textures": {"side": "%s:block/war_drum_side" % M, "end": "%s:block/war_drum_top" % M}})
g.write_json(g.ASSETS / "blockstates/war_drum.json", {"variants": {"": {"model": "%s:block/war_drum" % M}}})
g.block_item("war_drum", "%s:block/war_drum" % M)
g.tag("minecraft:block/mineable/axe", ["war_drum"])
g.write_json(g.DATA / "loot_table/blocks/war_drum.json", {"type": "minecraft:block", "pools": []})  # never taken


def cube(side, end):
    return {"parent": "minecraft:block/cube_column", "textures": {"side": "minecraft:block/" + side, "end": "minecraft:block/" + end}}


def part(a, b, tex):
    return {"from": a, "to": b, "faces": {f: {"texture": "#" + tex} for f in ("up", "down", "north", "south", "east", "west")}}


g.write_model("block/gauntlet_lever", {"parent": "minecraft:block/block", "textures": {
    "base": "minecraft:block/chiseled_tuff_bricks", "arm": "minecraft:block/copper_block", "knob": "minecraft:block/redstone_block",
    "particle": "minecraft:block/chiseled_tuff_bricks"}, "elements": [
    part([2, 0, 2], [14, 6, 14], "base"), part([7, 6, 7], [9, 15, 9], "arm"), part([6, 13, 6], [10, 16, 10], "knob")]})
g.write_model("block/bulb_lock", cube("chiseled_copper", "cut_copper"))
for block in ("gauntlet_lever", "bulb_lock"):
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": {"": {"model": "%s:block/%s" % (M, block)}}})
    g.block_item(block, "%s:block/%s" % (M, block))
    g.tag("minecraft:block/mineable/pickaxe", [block])
    g.write_json(g.DATA / ("loot_table/blocks/%s.json" % block), {"type": "minecraft:block", "pools": []})
g.lang({
    "block.%s.gauntlet_lever" % M: "Gauntlet Lever", "block.%s.bulb_lock" % M: "Bulb Lock",
    "%s.bulb_lock.wrong" % M: "The lamps do not match", "%s.bulb_lock.open" % M: "The bars give way",
    "%s.bulb_lock.done" % M: "The vault is already open",
    **g.tooltip("block.%s.gauntlet_lever" % M, "Pull it in a Gauntlet Arena to fight its waves."),
    **g.info("gauntlet_lever", "Pull the lever of a Gauntlet Arena to fight its waves. Every fighter left standing near it gets their "
             "own prize; then it rests for 30 minutes."),
    **g.info("bulb_lock", "Set the lamps with their buttons until they match the lamps above, then use the lock."),
})

cleaver = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for i in range(4):  # grip
    g.rect(cleaver, 2 + i, 13 - i, 4 + i, 15 - i, (60, 40, 30, 255))
for i in range(7):  # broad blade
    g.rect(cleaver, 6 + i, 7 - i, 8 + i, 11 - i, (96, 102, 112, 255))
    g.rect(cleaver, 6 + i, 6 - i, 7 + i, 8 - i, (186, 192, 204, 255))
    g.rect(cleaver, 8 + i, 9 - i, 9 + i, 11 - i, (150, 52, 40, 255))
g.rect(cleaver, 4, 9, 7, 13, (170, 130, 60, 255))
g.save_texture("item/warforged_cleaver", cleaver)
g.write_json(g.ASSETS / "models/item/warforged_cleaver.json",
             {"parent": "minecraft:item/handheld", "textures": {"layer0": "%s:item/warforged_cleaver" % M}})
g.shaped("crafting/ruins/warforged_cleaver", ["PP", "PP", " S"],
         {"P": "%s:warforged_plate" % M, "S": "minecraft:stick"}, "warforged_cleaver", category="equipment")
g.tag("minecraft:item/swords", ["warforged_cleaver"])
g.lang({
    "block.%s.war_drum" % M: "War Drum", "item.%s.warforged_cleaver" % M: "Warforged Cleaver",
    "%s.war_drum.silent" % M: "Nothing answers the call", "%s.war_drum.fighting" % M: "The fight is already on",
    "%s.war_drum.peaceful" % M: "Nothing answers on Peaceful", "%s.war_drum.resting" % M: "The arena rests for another %s min",
    "%s.war_drum.wave" % M: "Wave %s of %s",
    "%s.war_drum.locked" % M: "Something sleeps here. Hold a %s",
    **g.tooltip("block.%s.war_drum" % M, "Strike it in the Proving Grounds to fight its waves."),
    **g.info("war_drum", "Strike the drum of a Proving Grounds to fight its waves. Clear them all for the prize; it rests for "
             "30 minutes after. Leave the arena for half a minute and the fight is off."),
    **g.info("warforged_plate", "Old war plate from the vaults and arenas of the ruins. Makes Warforged armor and the Warforged Cleaver."),
    **g.info("warforged_cleaver", "A heavy blade forged from Warforged Plates: hits slow and drive back."),
})

# Trial Chambers expansion chat 2
g.lang({
    **g.info("overseer_key_fragment", "Found in the chests and vaults of the new trial chamber rooms, the Gauntlet Arena and the hidden "
             "treasury. Four make an Overseer Key."),
    **g.info("overseer_key", "Hold it and pull the lever of the Overseer's Wing, a rare room inside new trial chambers. The key is "
             "spent; if everyone leaves, the fight is off and the key comes back."),
    **g.info("overseer_core", "Dropped by the Overseer. Makes the Gale Hammer and Wind Boots."),
    **g.info("archivist_trophy", "Sometimes left in a chest of the Archive, a room inside new trial chambers. It cannot be crafted."),
    **g.info("broodkeeper_trophy", "Sometimes left in a chest of the Menagerie, a room inside new trial chambers. It cannot be crafted."),
    **g.info("forgehand_trophy", "Sometimes left in a chest of the Forge, a room inside new trial chambers. It cannot be crafted."),
    **g.info("overseer_trophy", "Won at the lever of the Overseer's Wing, one for each fighter. It cannot be crafted."),
    **g.info("copper_sentry_trophy", "A rare drop of the Copper Sentry. It cannot be crafted."),
    **g.info("gale_shade_trophy", "A rare drop of the Gale Shade. It cannot be crafted."),
})

g.lang({k: v for ruin, name in (("watchtower", "a Watchtower Camp"), ("trench", "a Trench Bunker"), ("foundry", "a Ruined Foundry"),
                              ("proving", "the Proving Grounds"), ("citadel", "a Siege Citadel"))
        for k, v in g.info(ruin + "_trophy", "A keepsake from %s: found in its war chest, or won from its drum. It cannot be crafted."
                           % name).items()})


# ---- War Ruins II objectives: alarm bell, siege mortar, ammo dump -----------------------------------------------------
def legion(base, rows):
    img = Image.new("RGBA", (16, 16), base + (255,))
    for y, colour in rows:
        g.rect(img, 0, y, 16, y + 2, colour + (255,))
    return img


g.save_texture("block/legion_bell", legion((196, 156, 64), ((2, (232, 198, 100)), (12, (140, 104, 40)))))
g.save_texture("block/legion_post", legion((58, 44, 34), ((0, (90, 92, 100)), (14, (90, 92, 100)))))
g.save_texture("block/siege_mortar", legion((64, 68, 76), ((1, (112, 118, 128)), (9, (150, 52, 40)))))
dump = legion((88, 94, 56), ((0, (50, 52, 34)), (14, (50, 52, 34))))
for x in range(16):  # hazard stripe
    for y in range(6, 10):
        dump.putpixel((x, y), (224, 180, 40, 255) if (x + y) // 3 % 2 else (40, 38, 34, 255))
g.save_texture("block/ammo_dump", dump)


def element(a, b, texture):
    return {"from": a, "to": b, "faces": {f: {"texture": "#" + texture} for f in ("north", "south", "east", "west", "up", "down")}}


BOXES = {
    "legion_alarm_bell": ({"post": "legion_post", "bell": "legion_bell"}, [
        element([2, 0, 7], [4, 16, 9], "post"), element([12, 0, 7], [14, 16, 9], "post"), element([2, 14, 7], [14, 16, 9], "post"),
        element([5, 4, 5], [11, 13, 11], "bell"), element([4, 3, 4], [12, 6, 12], "bell"), element([7, 13, 7], [9, 14, 9], "post")]),
    "siege_mortar": ({"tube": "siege_mortar", "base": "legion_post"}, [
        element([1, 0, 1], [15, 3, 15], "base"), element([3, 3, 6], [5, 8, 10], "base"), element([11, 3, 6], [13, 8, 10], "base"),
        element([5, 3, 5], [11, 12, 11], "tube")]),
}
for block, (textures, elements) in BOXES.items():
    refs = {k: "%s:block/%s" % (M, v) for k, v in textures.items()}
    g.write_model("block/" + block, {"parent": "minecraft:block/block", "textures": {**refs, "particle": next(iter(refs.values()))},
                                     "elements": elements})
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": {"": {"model": "%s:block/%s" % (M, block)}}})
g.write_model("block/ammo_dump", {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:block/ammo_dump" % M}})
g.write_json(g.ASSETS / "blockstates/ammo_dump.json", {"variants": {"": {"model": "%s:block/ammo_dump" % M}}})
for block in ("legion_alarm_bell", "siege_mortar", "ammo_dump"):
    g.block_item(block, "%s:block/%s" % (M, block))
    g.write_json(g.DATA / ("loot_table/blocks/%s.json" % block), {"type": "minecraft:block", "pools": []})
g.tag("minecraft:block/mineable/pickaxe", ["legion_alarm_bell", "siege_mortar"])
g.tag("minecraft:block/mineable/axe", ["ammo_dump"])
g.lang({k: v for block, name, text in (
    ("legion_alarm_bell", "Legion Alarm Bell", "Calls soldiers while players are near. Break it to stop the reinforcements."),
    ("siege_mortar", "Siege Mortar", "Shells players in the open, 7 to 40 blocks away. Get under a roof, or get close and break it."),
    ("ammo_dump", "Ammo Dump", "Light it with Flint and Steel or shoot it, then run. It hurts all around it and breaks no blocks."))
    for k, v in {"block.%s.%s" % (M, block): name, **g.info(block, text), **g.tooltip("block.%s.%s" % (M, block), text)}.items()})

# ---- Frozen Vaults chat 1 (ruins/FrozenVaults) ------------------------------------------------------------------------
thin = g.minecraft_texture("block/ice").convert("RGBA")
for x, y in ((2, 3), (3, 4), (4, 4), (5, 5), (6, 7), (7, 8), (8, 8), (9, 9), (9, 10), (10, 11), (12, 12), (13, 12),
             (11, 4), (10, 5), (10, 6), (9, 7), (4, 11), (5, 10), (6, 10)):
    thin.putpixel((x, y), (236, 250, 255, 230))
g.save_texture("block/thin_rime_ice", thin)
seal = g.minecraft_texture("block/blue_ice").convert("RGBA")
for i in range(16):
    for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
        seal.putpixel((x, y), (206, 236, 255, 255))
for i in range(5):  # a six-armed flake
    for x, y in ((7, 3 + i), (8, 8 + i), (3 + i, 5 + i // 2), (12 - i, 5 + i // 2), (3 + i, 10 - i // 2), (12 - i, 10 - i // 2)):
        seal.putpixel((x, y), (240, 252, 255, 255))
g.save_texture("block/rime_seal", seal)
for block in ("thin_rime_ice", "rime_seal"):
    g.write_model("block/" + block, {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent",
                                     "textures": {"all": "%s:block/%s" % (M, block)}})
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": {"": {"model": "%s:block/%s" % (M, block)}}})
    g.block_item(block, "%s:block/%s" % (M, block))
    g.write_json(g.DATA / ("loot_table/blocks/%s.json" % block), {"type": "minecraft:block", "pools": []})


def brazier(lit):
    elements = [part([x, 0, z], [x + 3, 5, z + 3], "leg") for x in (2, 11) for z in (2, 11)]
    elements += [part([2, 5, 2], [14, 8, 14], "bowl")]
    elements += [part(a, b, "rim") for a, b in (([1, 8, 1], [15, 11, 3]), ([1, 8, 13], [15, 11, 15]),
                                                ([1, 8, 3], [3, 11, 13]), ([13, 8, 3], [15, 11, 13]))]
    textures = {"leg": "minecraft:block/polished_tuff", "bowl": "minecraft:block/tuff_bricks",
                "rim": "minecraft:block/chiseled_tuff_bricks", "particle": "minecraft:block/tuff_bricks"}
    if lit:
        textures["fire"] = "minecraft:block/campfire_fire"
        for a, b, faces in (([3, 8, 8], [13, 18, 8], ("north", "south")), ([8, 8, 3], [8, 18, 13], ("east", "west"))):
            elements.append({"from": a, "to": b, "shade": False,
                             "faces": {f: {"texture": "#fire", "uv": [0, 0, 16, 16]} for f in faces}})
    else:
        textures["coal"] = "minecraft:block/coal_block"
        elements.append(part([4, 8, 4], [12, 9, 12], "coal"))
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": textures, "elements": elements}


g.write_model("block/rime_brazier", brazier(False))
g.write_model("block/rime_brazier_lit", brazier(True))
g.write_json(g.ASSETS / "blockstates/rime_brazier.json", {"variants": {
    "lit=%s" % str(lit).lower(): {"model": "%s:block/rime_brazier%s" % (M, "_lit" if lit else "")} for lit in (False, True)}})
g.block_item("rime_brazier", "%s:block/rime_brazier" % M)
g.loot("rime_brazier")
g.tag("minecraft:block/mineable/pickaxe", ["rime_brazier", "rime_seal", "thin_rime_ice"])
g.shaped("crafting/ruins/rime_brazier", ["TCT", " F "],
         {"T": "minecraft:tuff_bricks", "C": "minecraft:campfire", "F": "%s:frost_quartz" % M}, "rime_brazier")
g.lang({
    "block.%s.thin_rime_ice" % M: "Thin Rime Ice", "block.%s.rime_seal" % M: "Rime Seal",
    "block.%s.rime_brazier" % M: "Rime Brazier",
    **g.tooltip("block.%s.thin_rime_ice" % M, "Gives way underfoot. Sneak across it."),
    **g.tooltip("block.%s.rime_seal" % M, "Light a Rime Brazier beside it to melt it."),
    **g.tooltip("block.%s.rime_brazier" % M, "Light it to take the frost off players near."),
    **g.info("thin_rime_ice", "The ice over a Frozen Cistern. It gives way under anyone who does not sneak across it."),
    **g.info("rime_seal", "Ice that seals an Icebound Reliquary. Pickaxes barely scratch it: light a Rime Brazier within 4 blocks "
             "and it melts."),
    **g.info("rime_brazier", "Light it with Flint and Steel or a Fire Charge. Players within 5 blocks thaw out and cannot freeze. "
             "Lighting it also melts Rime Seals within 4 blocks."),
})

# ---- Frozen Vaults chat 4: the levers of the Buried Engine ---------------------------------------------------------------
for pulled in (False, True):
    handle = ([7, 6, 2], [9, 8, 9]) if pulled else ([7, 8, 7], [9, 15, 9])
    g.write_model("block/frost_engine_lever" + ("_pulled" if pulled else ""), {
        "parent": "minecraft:block/block", "textures": {
            "base": "minecraft:block/oxidized_copper" if not pulled else "minecraft:block/copper_block",
            "iron": "minecraft:block/iron_block", "grip": "minecraft:block/blue_ice",
            "particle": "minecraft:block/oxidized_copper"},
        "elements": [part([3, 0, 3], [13, 6, 13], "base"), part(*handle, "iron"),
                     part([6, 5, 1], [10, 9, 3], "grip") if pulled else part([6, 14, 6], [10, 16, 10], "grip")]})
g.write_json(g.ASSETS / "blockstates/frost_engine_lever.json", {"variants": {
    "pulled=%s" % str(p).lower(): {"model": "%s:block/frost_engine_lever%s" % (M, "_pulled" if p else "")} for p in (False, True)}})
g.block_item("frost_engine_lever", "%s:block/frost_engine_lever" % M)
g.write_json(g.DATA / "loot_table/blocks/frost_engine_lever.json", {"type": "minecraft:block", "pools": []})
g.tag("minecraft:block/mineable/pickaxe", ["frost_engine_lever"])
g.lang({
    "block.%s.frost_engine_lever" % M: "Frost Engine Lever",
    "%s.engine_lever.more" % M: "The engine groans: %s more", "%s.engine_lever.thawed" % M: "The engine turns over and the ice gives",
    **g.tooltip("block.%s.frost_engine_lever" % M, "Pull every lever of a Buried Engine to thaw it."),
    **g.info("frost_engine_lever", "In a Buried Engine room, pull all the levers: the braziers light and the Rime Seals over "
             "the side stores melt."),
})

# ---- Frozen Vaults chat 2: the Thaw Puzzle, the Rimewarden ------------------------------------------------------------
cluster = g.minecraft_texture("block/amethyst_cluster").convert("RGBA")
for thawed, tone in ((False, (150, 214, 255)), (True, (255, 176, 84))):
    name = "thaw_crystal_lit" if thawed else "thaw_crystal"
    crystal = cluster.copy()
    pixels = crystal.load()
    for x in range(crystal.width):
        for y in range(crystal.height):
            r_, g_, b_, a = pixels[x, y]
            v = min(1.4, (r_ + g_ + b_) / 420)
            pixels[x, y] = tuple(min(255, int(c * v)) for c in tone) + (a,)
    g.save_texture("block/" + name, crystal)
    g.write_model("block/" + name, {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
                                    "textures": {"cross": "%s:block/%s" % (M, name)}})
g.write_json(g.ASSETS / "blockstates/thaw_crystal.json", {"variants": {
    "thawed=false": {"model": "%s:block/thaw_crystal" % M}, "thawed=true": {"model": "%s:block/thaw_crystal_lit" % M}}})
g.write_json(g.ASSETS / "models/item/thaw_crystal.json",
             {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:block/thaw_crystal" % M}})
g.write_json(g.DATA / "loot_table/blocks/thaw_crystal.json", {"type": "minecraft:block", "pools": []})
g.tag("minecraft:block/mineable/pickaxe", ["thaw_crystal"])
g.lang({
    "block.%s.thaw_crystal" % M: "Thaw Crystal",
    "%s.thaw_crystal.cold" % M: "It needs a flame", "%s.thaw_crystal.wrong" % M: "The frost closes over them again",
    "%s.thaw_crystal.open" % M: "The seals give way", "%s.rime_nova" % M: "The Rimewarden draws breath: get to a lit brazier!",
    **g.tooltip("block.%s.thaw_crystal" % M, "Heat them in turn: shallowest snow drift first."),
    **g.info("thaw_crystal", "In a Thaw Puzzle room, heat each crystal with Flint and Steel or a Fire Charge, starting at the "
             "shallowest snow drift and ending at the deepest. A wrong one freezes them all again."),
    **g.info("rime_key_shard", "Found in the chests of the Frozen Vaults and won in the Frozen Gauntlet. Four make a Rime Key."),
    **g.info("rime_key", "Hold it and pull the lever of the Rimewarden's Hall, a rare frozen room inside new trial chambers. The key "
             "is spent; if everyone leaves, the fight is off and the key comes back."),
    **g.info("rimewarden_core", "Dropped by the Rimewarden. Craft it with four Rime Key Shards into a Deep Vault Key."),
    **g.info("hoarfrost_trophy", "Won at the lever of a Deep Vault, one for each fighter. It cannot be crafted."),
    **g.info("tide_key_shard", "Found in the chests and vaults of the Drowned Vaults and won in the Flooding Gauntlet. Four make a Tide Key."),
    **g.info("tide_key", "Hold it and pull the lever of the Harbourmaster's Hall, a rare drowned room inside new trial chambers. The "
             "key is spent; if everyone leaves, the fight is off and the key comes back."),
    **g.info("harbourmaster_core", "Dropped by the Drowned Harbourmaster. Craft it with four Tide Key Shards into an Abyssal Key."),
    **g.info("sluice_champion_trophy", "Won at the lever of a Flooding Gauntlet, one for each fighter. It cannot be crafted."),
    **g.info("harbourmaster_trophy", "Won at the lever of the Harbourmaster's Hall, one for each fighter. It cannot be crafted."),
    **g.info("abyssal_key", "Hold it and pull the lever in the Abyssal Lock, a rare drowned room inside new trial chambers. Made "
             "from a Harbourmaster Core and four Tide Key Shards; the key is spent, and comes back if everyone leaves."),
    **g.info("leviathan_heart", "Dropped by the Clockwork Leviathan. The Harpoon Launcher is built around it."),
    **g.info("leviathan_trophy", "Won at the lever of the Abyssal Lock, one for each fighter. It cannot be crafted."),
    **g.info("rimebound_trophy", "Won at the lever of a Frozen Gauntlet, one for each fighter. It cannot be crafted."),
    **g.info("rimewarden_trophy", "Won at the lever of the Rimewarden's Hall, one for each fighter. It cannot be crafted."),
})
