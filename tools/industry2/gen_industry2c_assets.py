#!/usr/bin/env python3
"""Industry II part C: textures, models, blockstates, loot, recipes, advancements, tags and lang for the Cryogenic Trap,
Asphalt Paver, Rolled Asphalt, Enchantment Press and Steel decor II. Idempotent: a rerun leaves git status clean."""
import json
import re
from pathlib import Path
from PIL import Image, ImageEnhance
import sys

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parents[2]
MOD = "createevenmorerecipes"
RES = ROOT / "src/main/resources"
A = RES / "assets" / MOD
D = RES / "data" / MOD
LANG = A / "lang/en_us.json"
M = MOD + ":"


def wj(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def rj(path):
    return json.loads(path.read_text())


def noise(x, y, seed):
    h = (x * 374761393 + y * 668265263 + seed * 2147483647) & 0xFFFFFFFF
    h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 255) / 255.0


def tex(name, fn, seed=1):
    """16x16 block texture world/<name>.png; fn(x, y, n) -> (r, g, b)."""
    p = A / "textures/block/world" / (name + ".png")
    p.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), (*fn(x, y, noise(x, y, seed)), 255))
    img.save(p)


def shade(base, n, amt=14):
    return tuple(max(0, min(255, int(c + (n - 0.5) * amt))) for c in base)


STEEL = (112, 120, 132)
DARK = (58, 62, 70)
YEL = (232, 190, 40)


def frame(x, y, edge, base, n, amt=14):
    if x in (0, 15) or y in (0, 15):
        return edge
    return shade(base, n, amt)


def make_textures():
    for lvl, col in (("none", (150, 160, 170)), ("chilled", (130, 190, 225)), ("frozen", (110, 170, 235)), ("cryogenic", (90, 225, 250)),
                     ("absolute", (178, 160, 250))):
        tex("cryogenic_trap_" + lvl, lambda x, y, n, c=col: (frame(x, y, (60, 70, 80), c, n, 18) if (x in (0, 15) or y in (0, 15)) else
            ((235, 250, 255) if (x + y) % 5 == 0 and lvl != "none" else shade(c, n, 18))), 11)
    tex("asphalt_paver_side", lambda x, y, n: frame(x, y, (50, 54, 60), (88, 94, 104), n), 12)
    tex("asphalt_paver_top", lambda x, y, n: (YEL if y in (7, 8) and x % 4 < 2 else frame(x, y, (50, 54, 60), (70, 76, 86), n)), 13)
    tex("asphalt_paver_front", lambda x, y, n: (DARK if 4 <= y <= 11 and 3 <= x <= 12 else frame(x, y, (50, 54, 60), (96, 102, 112), n)), 14)
    tex("rolled_asphalt", lambda x, y, n: shade((30, 30, 33), n, 6), 15)
    tex("steel_pipe_rack", lambda x, y, n: ((150, 94, 52) if y % 5 == 2 and 2 <= x <= 13 else (60, 64, 72) if x in (0, 15) or y in (0, 15) else shade(STEEL, n)), 16)
    tex("industrial_lamp", lambda x, y, n: ((60, 64, 72) if x in (0, 15) or y in (0, 15) else (255, 244, 190) if 2 <= x <= 13 and 2 <= y <= 13 else (200, 190, 140)), 17)
    tex("hazard_stripe_block", lambda x, y, n: (DARK if (x + y) % 8 < 4 else YEL) if True else YEL, 18)
    tex("steel_chimney_side", lambda x, y, n: (50, 54, 60) if x in (0, 15) else shade((84, 88, 98) if y % 4 else (66, 70, 78), n, 10), 19)
    tex("steel_chimney_top", lambda x, y, n: (20, 20, 22) if 3 <= x <= 12 and 3 <= y <= 12 else frame(x, y, (50, 54, 60), (84, 88, 98), n), 20)
    tex("steel_water_tower_tank", lambda x, y, n: (50, 56, 66) if x in (0, 15) or y % 5 == 0 else shade((74, 100, 130), n, 12), 21)
    # Reinforced door / hatch: tint the existing Steel Door / Trapdoor, darker and a little warmer
    for src, dst, out_dir in (("textures/block/infrastructure/steel_door_top.png", "reinforced_steel_door_top", "block/world"),
                              ("textures/block/infrastructure/steel_door_bottom.png", "reinforced_steel_door_bottom", "block/world"),
                              ("textures/block/infrastructure/steel_trapdoor.png", "steel_hatch", "block/world"),
                              ("textures/item/infrastructure/steel_door.png", "reinforced_steel_door", "item/world")):
        img = Image.open(A / src).convert("RGBA")
        img = ImageEnhance.Brightness(img).enhance(0.72)
        for y in range(img.height):
            for x in range(img.width):
                r, g, b, a = img.getpixel((x, y))
                if a and (x + y) % 6 == 0:
                    img.putpixel((x, y), (min(255, r + 30), min(255, g + 24), b, a))
        out = A / "textures" / out_dir / (dst + ".png")
        out.parent.mkdir(parents=True, exist_ok=True)
        img.save(out)
    # Enchantment Press: the Extractor's textures with red and blue swapped (purple to teal)
    for part in ("casing", "plate", "runes"):
        img = Image.open(A / f"textures/block/enchantment_extractor/{part}.png").convert("RGBA")
        for y in range(img.height):
            for x in range(img.width):
                r, g, b, a = img.getpixel((x, y))
                img.putpixel((x, y), (b, g, r, a))
        out = A / f"textures/block/enchantment_press/{part}.png"
        out.parent.mkdir(parents=True, exist_ok=True)
        img.save(out)


def tx(name):
    return M + "block/world/" + name


def make_models():
    mb, mi = A / "models/block", A / "models/item"
    # Cryogenic Trap
    states = {}
    for lvl in ("none", "chilled", "frozen", "cryogenic", "absolute"):  # every ColdLevel: the block shares the Cold Plate's property
        wj(mb / f"world/cryogenic_trap_{lvl}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": tx("cryogenic_trap_" + lvl)}})
        states[f"cold={lvl}"] = {"model": M + f"block/world/cryogenic_trap_{lvl}"}
    wj(A / "blockstates/cryogenic_trap.json", {"variants": states})
    wj(mi / "cryogenic_trap.json", {"parent": M + "block/world/cryogenic_trap_none"})
    # Asphalt Paver (faces its Asphalt output)
    wj(mb / "world/asphalt_paver.json", {"parent": "minecraft:block/orientable", "textures": {
        "top": tx("asphalt_paver_top"), "bottom": tx("asphalt_paver_side"), "side": tx("asphalt_paver_side"),
        "front": tx("asphalt_paver_front")}})
    wj(A / "blockstates/asphalt_paver.json", {"variants": {
        f"facing={f}": ({"model": M + "block/world/asphalt_paver"} | ({"y": y} if y else {}))
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    wj(mi / "asphalt_paver.json", {"parent": M + "block/world/asphalt_paver"})
    # Rolled Asphalt: clone the Asphalt block, slab and stairs
    for suf in ("", "_slab", "_slab_top", "_stairs", "_stairs_inner", "_stairs_outer"):
        s = (mb / f"asphalt{suf}.json").read_text().replace("block/asphalt", "block/world/rolled_asphalt")
        s = s.replace("block/world/rolled_asphalt_slab", "block/world/rolled_asphalt_slab")
        (mb / f"world/rolled_asphalt{suf}.json").parent.mkdir(parents=True, exist_ok=True)
        (mb / f"world/rolled_asphalt{suf}.json").write_text(s)
    for suf in ("", "_slab", "_slab_top", "_stairs", "_stairs_inner", "_stairs_outer"):
        p = mb / f"world/rolled_asphalt{suf}.json"
        d = rj(p)
        d["textures"] = {k: tx("rolled_asphalt") for k in d.get("textures", {})}
        wj(p, d)
    wj(A / "blockstates/rolled_asphalt.json", {"variants": {"": {"model": M + "block/world/rolled_asphalt"}}})
    slab = {"type=bottom": "rolled_asphalt_slab", "type=double": "rolled_asphalt", "type=top": "rolled_asphalt_slab_top"}
    wj(A / "blockstates/rolled_asphalt_slab.json", {"variants": {k: {"model": M + "block/world/" + v} for k, v in slab.items()}})
    st = (A / "blockstates/asphalt_stairs.json").read_text().replace("block/asphalt_stairs", "block/world/rolled_asphalt_stairs")
    (A / "blockstates/rolled_asphalt_stairs.json").write_text(st)
    for n in ("rolled_asphalt", "rolled_asphalt_slab", "rolled_asphalt_stairs"):
        wj(mi / f"{n}.json", {"parent": M + "block/world/" + n})
    # Enchantment Press: clone the Extractor models
    (mb / "enchantment_press").mkdir(parents=True, exist_ok=True)
    for part in ("block", "item", "runes"):
        s = (mb / f"enchantment_extractor/{part}.json").read_text().replace("enchantment_extractor", "enchantment_press")
        (mb / f"enchantment_press/{part}.json").write_text(s)
    wj(A / "blockstates/enchantment_press.json", {"variants": {"": {"model": M + "block/enchantment_press/block"}}})
    wj(mi / "enchantment_press.json", {"parent": M + "block/enchantment_press/item"})
    # Decor
    for n in ("steel_pipe_rack", "industrial_lamp", "hazard_stripe_block", "steel_water_tower_tank"):
        wj(mb / f"world/{n}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": tx(n)}})
        wj(A / f"blockstates/{n}.json", {"variants": {"": {"model": M + f"block/world/{n}"}}})
        wj(mi / f"{n}.json", {"parent": M + f"block/world/{n}"})
    wj(mb / "world/steel_chimney.json", {"parent": "minecraft:block/cube_column", "textures": {"end": tx("steel_chimney_top"), "side": tx("steel_chimney_side")}})
    wj(A / "blockstates/steel_chimney.json", {"variants": {"": {"model": M + "block/world/steel_chimney"}}})
    wj(mi / "steel_chimney.json", {"parent": M + "block/world/steel_chimney"})
    wj(mb / "world/hazard_stripe_slab.json", {"parent": "minecraft:block/slab", "textures": {k: tx("hazard_stripe_block") for k in ("bottom", "top", "side")}})
    wj(mb / "world/hazard_stripe_slab_top.json", {"parent": "minecraft:block/slab_top", "textures": {k: tx("hazard_stripe_block") for k in ("bottom", "top", "side")}})
    slab = {"type=bottom": "hazard_stripe_slab", "type=double": "hazard_stripe_block", "type=top": "hazard_stripe_slab_top"}
    wj(A / "blockstates/hazard_stripe_slab.json", {"variants": {k: {"model": M + "block/world/" + v} for k, v in slab.items()}})
    wj(mi / "hazard_stripe_slab.json", {"parent": M + "block/world/hazard_stripe_slab"})
    # Reinforced Steel Door / Steel Hatch: clone the Steel Door and Trapdoor
    for p in sorted((A / "models/block/infrastructure").glob("steel_door_*.json")) + sorted((A / "models/block/infrastructure").glob("steel_trapdoor_*.json")):
        s = p.read_text().replace("infrastructure/steel_door_top", "world/reinforced_steel_door_top") \
            .replace("infrastructure/steel_door_bottom", "world/reinforced_steel_door_bottom") \
            .replace("infrastructure/steel_trapdoor", "world/steel_hatch")
        name = p.name.replace("steel_door_", "reinforced_steel_door_").replace("steel_trapdoor_", "steel_hatch_")
        (mb / "world" / name).write_text(s)
    for src, dst in (("steel_door", "reinforced_steel_door"), ("steel_trapdoor", "steel_hatch")):
        s = (A / f"blockstates/{src}.json").read_text()
        s = s.replace(f"block/infrastructure/{src}_", f"block/world/{dst}_")
        (A / f"blockstates/{dst}.json").write_text(s)
    wj(mi / "reinforced_steel_door.json", {"parent": "minecraft:item/generated", "textures": {"layer0": M + "item/world/reinforced_steel_door"}})
    wj(mi / "steel_hatch.json", {"parent": M + "block/world/steel_hatch_bottom"})


def loot(block, item=None, extra_cond=None, double_slab=False):
    entry = {"type": "minecraft:item", "name": M + (item or block)}
    conds = []
    if extra_cond:
        conds.append(extra_cond)
    conds.append({"condition": "minecraft:survives_explosion"})
    if double_slab:
        entry["functions"] = [
            {"add": False, "conditions": [{"block": M + block, "condition": "minecraft:block_state_property", "properties": {"type": "double"}}],
             "count": 2.0, "function": "minecraft:set_count"},
            {"function": "minecraft:explosion_decay"}]
        conds = []
    pool = {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry]}
    if conds:
        pool["conditions"] = conds
    wj(D / f"loot_table/blocks/{block}.json", {"type": "minecraft:block", "pools": [pool], "random_sequence": M + "blocks/" + block})


SIMPLE = ["cryogenic_trap", "asphalt_paver", "rolled_asphalt", "rolled_asphalt_stairs", "enchantment_press", "steel_hatch",
          "steel_pipe_rack", "industrial_lamp", "hazard_stripe_block", "steel_chimney", "steel_water_tower_tank"]
SLABS = ["rolled_asphalt_slab", "hazard_stripe_slab"]
ALL_BLOCKS = SIMPLE + SLABS + ["reinforced_steel_door"]


def make_loot():
    for b in SIMPLE:
        loot(b)
    for b in SLABS:
        loot(b, double_slab=True)
    loot("reinforced_steel_door", extra_cond={"block": M + "reinforced_steel_door", "condition": "minecraft:block_state_property",
                                               "properties": {"half": "lower"}})
    # block conditions must come before survives_explosion in the door's list
    p = D / "loot_table/blocks/reinforced_steel_door.json"
    d = rj(p)
    d["pools"][0]["conditions"] = [{"block": M + "reinforced_steel_door", "condition": "minecraft:block_state_property", "properties": {"half": "lower"}},
                                    {"condition": "minecraft:survives_explosion"}]
    wj(p, d)


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": M + "gated/" + t}


def shaped(name, pattern, key, result, count=1):
    wj(D / f"recipe/crafting/industry2/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
                                                       "result": {"count": count, "id": M + result}})


def make_recipes():
    plate = tag("plates/steel")
    shaped("cryogenic_trap", ["SIS", "STS", "SMS"], {"S": plate, "I": item("minecraft:blue_ice"), "T": item("create:fluid_tank"),
           "M": item(M + "thermal_mechanism")}, "cryogenic_trap")
    shaped("asphalt_paver", ["SAS", "GCG", "SMS"], {"S": plate, "A": item(M + "asphalt"), "G": item("create:shaft"),
           "C": item(M + "steel_casing"), "M": item("create:precision_mechanism")}, "asphalt_paver")
    shaped("enchantment_press", [" E ", "SCS", "LML"], {"E": item("minecraft:enchanting_table"), "S": plate, "C": item(M + "steel_casing"),
           "L": item("minecraft:lapis_block"), "M": item("create:precision_mechanism")}, "enchantment_press")
    shaped("reinforced_steel_door", ["SS", "SS", "SS"], {"S": plate}, "reinforced_steel_door", 2)
    shaped("steel_hatch", ["SS", "SS"], {"S": plate}, "steel_hatch", 2)
    shaped("steel_pipe_rack", ["SFS", "SFS"], {"S": plate, "F": item("create:fluid_pipe")}, "steel_pipe_rack", 2)
    shaped("industrial_lamp", [" S ", "GLG", " S "], {"S": plate, "G": item("minecraft:glowstone_dust"), "L": item("minecraft:redstone_lamp")}, "industrial_lamp")
    wj(D / "recipe/crafting/industry2/hazard_stripe_block.json", {"type": "minecraft:crafting_shapeless", "category": "building", "ingredients": [
        tag("storage_blocks/steel"), item("minecraft:yellow_dye"), item("minecraft:black_dye")], "result": {"count": 2, "id": M + "hazard_stripe_block"}})
    shaped("hazard_stripe_slab", ["HHH"], {"H": item(M + "hazard_stripe_block")}, "hazard_stripe_slab", 6)
    shaped("steel_chimney", ["S S", "S S", "S S"], {"S": plate}, "steel_chimney", 3)
    shaped("steel_water_tower_tank", ["SSS", "STS", "SSS"], {"S": plate, "T": item("create:fluid_tank")}, "steel_water_tower_tank")
    shaped("rolled_asphalt_slab", ["RRR"], {"R": item(M + "rolled_asphalt")}, "rolled_asphalt_slab", 6)
    shaped("rolled_asphalt_stairs", ["R  ", "RR ", "RRR"], {"R": item(M + "rolled_asphalt")}, "rolled_asphalt_stairs", 4)
    for src, dst, n in (("rolled_asphalt", "rolled_asphalt_slab", 2), ("rolled_asphalt", "rolled_asphalt_stairs", 1),
                        ("hazard_stripe_block", "hazard_stripe_slab", 2)):
        wj(D / f"recipe/stonecutting/industry2/{dst}_from_{src}.json", {"type": "minecraft:stonecutting", "ingredient": item(M + src),
                                                                       "result": {"id": M + dst, "count": n}})
    wj(D / "recipe/pressing/industry2/rolled_asphalt.json", {"type": "create:pressing", "ingredients": [item(M + "asphalt")],
                                                              "results": [{"id": M + "rolled_asphalt"}]})
    wj(D / "recipe/enchantment_pressing/press.json", {"type": M + "enchantment_pressing", "processing_time": 600, "ingredients": [
        item("minecraft:enchanted_book"), item("minecraft:enchanted_book"), item("minecraft:lapis_lazuli"), item("minecraft:lapis_lazuli"),
        item("minecraft:lapis_lazuli")], "results": [{"id": "minecraft:enchanted_book"}]})


ADV = [("cryogenic_trap", "Cold Snap", "Craft a Cryogenic Trap", "task"),
       ("asphalt_paver", "Road Crew", "Craft an Asphalt Paver", "task"),
       ("enchantment_press", "Book Club", "Craft an Enchantment Press", "task")]


def make_advancements():
    for i, _, _, frame_ in ADV:
        wj(D / f"advancement/industry2/world_{i}.json", {
            "display": {"icon": {"id": M + i}, "title": {"translate": f"advancements.{MOD}.industry2.world_{i}.title"},
                        "description": {"translate": f"advancements.{MOD}.industry2.world_{i}.description"},
                        "frame": frame_, "show_toast": True, "announce_to_chat": True, "hidden": False},
            "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": M + i}]}}},
            "parent": M + "industry2/root"})


def make_tags():
    p = RES / "data/minecraft/tags/block/mineable/pickaxe.json"
    d = rj(p)
    for b in ALL_BLOCKS:
        if M + b not in d["values"]:
            d["values"].append(M + b)
    d["values"].sort()
    wj(p, d)


def make_lang():
    L = {}
    names = {
        "cryogenic_trap": ("Cryogenic Trap", "Holds _Coolant_ and keeps every neighbouring cold machine at _Cryogenic_ cold while one of them asks for it."),
        "asphalt_paver": ("Asphalt Paver", "Turned by a shaft, lays _Asphalt_ from its buffer onto the ground in front of it."),
        "rolled_asphalt": ("Rolled Asphalt", "Pressed _Asphalt_: a smoother road surface that is faster to walk on."),
        "rolled_asphalt_slab": ("Rolled Asphalt Slab", "A slab of _Rolled Asphalt_."),
        "rolled_asphalt_stairs": ("Rolled Asphalt Stairs", "Stairs of _Rolled Asphalt_."),
        "enchantment_press": ("Enchantment Press", "Presses two _Enchanted Books_ of the same enchantment and level into one book a level higher."),
        "reinforced_steel_door": ("Reinforced Steel Door", "A heavy two-block steel door. Opens by hand or redstone."),
        "steel_hatch": ("Steel Hatch", "A heavy steel trapdoor."),
        "steel_pipe_rack": ("Steel Pipe Rack", "Decorative steel rack of fluid pipes."),
        "industrial_lamp": ("Industrial Lamp", "A caged lamp that gives off _full light_."),
        "hazard_stripe_block": ("Hazard Stripe Block", "Yellow and black warning stripes."),
        "hazard_stripe_slab": ("Hazard Stripe Slab", "A slab of _Hazard Stripe Block_."),
        "steel_chimney": ("Steel Chimney", "A steel flue segment. Stack it as high as you like."),
        "steel_water_tower_tank": ("Steel Water Tower Tank", "A riveted steel tank for the top of a tower. Decoration only."),
    }
    for i, (name, tip) in names.items():
        L[f"block.{MOD}.{i}"] = name
        L[f"block.{MOD}.{i}.tooltip.summary"] = tip
        L[f"jei.{MOD}.industry2.{i}"] = tip.replace("_", "")
    L[f"item.{MOD}.reinforced_steel_door"] = names["reinforced_steel_door"][0]
    L[f"item.{MOD}.reinforced_steel_door.tooltip.summary"] = names["reinforced_steel_door"][1]
    L[f"block.{MOD}.cryogenic_trap.tooltip.condition1"] = "When a neighbouring Cold machine needs cold"
    L[f"block.{MOD}.cryogenic_trap.tooltip.behaviour1"] = "Gives _Cryogenic_ cold to every adjacent block that asks for it and uses _1 mB of Coolant every 20 ticks_. Holds _4000 mB_, Coolant only, fill-only."
    L[f"block.{MOD}.asphalt_paver.tooltip.condition1"] = "When turned at _16 RPM_ or more, with Asphalt inside"
    L[f"block.{MOD}.asphalt_paver.tooltip.behaviour1"] = "Every second it lays one Asphalt on the block in front of it. Right-click with Asphalt to fill it."
    L[f"block.{MOD}.enchantment_press.tooltip.condition1"] = "When powered from below, with two matching Enchanted Books and 3 Lapis Lazuli"
    L[f"block.{MOD}.enchantment_press.tooltip.behaviour1"] = "Gives one Enchanted Book with the enchantment _one level higher_, never above its maximum. Takes 150 ticks at _64 RPM_."
    L[f"createevenmorerecipes.cryogenic_trap.tank"] = "Coolant: %s"
    L["createevenmorerecipes.cryogenic_trap.draining"] = "Cooling a neighbour"
    L["createevenmorerecipes.cryogenic_trap.idle"] = "Idle"
    L["createevenmorerecipes.asphalt_paver.stock"] = "Asphalt: %s"
    L["createevenmorerecipes.recipe.enchantment_pressing"] = "Enchantment Pressing"
    L["jei.createevenmorerecipes.industry2.cryogenic_trap"] = "The Cryogenic Trap holds up to 4000 mB of Coolant (pipes fill it, nothing drains it) and gives Cryogenic cold to every adjacent Cold-using machine. It drains 1 mB every 20 ticks, and only while a neighbour asks for cold."
    L["jei.createevenmorerecipes.industry2.asphalt_paver"] = "Turned at 16 RPM or more, the Asphalt Paver lays one Asphalt from its buffer every 20 ticks on the ground in front of it, replacing dirt, grass, sand, gravel and similar soft blocks."
    L["jei.createevenmorerecipes.industry2.rolled_asphalt"] = "Rolled Asphalt is Asphalt pressed in a Mechanical Press. It makes a faster road surface, and comes as a block, slab and stairs."
    L["jei.createevenmorerecipes.industry2.enchantment_press"] = "Two Enchanted Books with the same enchantment at the same level and 3 Lapis Lazuli become one Enchanted Book a level higher, never above the enchantment's maximum level. 150 ticks at 64 RPM, 16 SU per RPM."
    for i, t, d, _ in ADV:
        L[f"advancements.{MOD}.industry2.world_{i}.title"] = t
        L[f"advancements.{MOD}.industry2.world_{i}.description"] = d
    s = json.loads(LANG.read_text())
    for k, v in L.items():
        s.setdefault(k, v)
    LANG.write_text(json.dumps(s, indent=2) + "\n")


if __name__ == "__main__":
    make_textures()
    make_models()
    make_loot()
    make_recipes()
    make_advancements()
    make_tags()
    make_lang()
