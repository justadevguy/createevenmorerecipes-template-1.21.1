#!/usr/bin/env python3
"""Deep Freeze chat 3 generator: Cryo Works II items and blocks (the three machines are rows in tools/industry4/gen_industry4.py).

Usage (repo root, needs Pillow):  python3 tools/deepfreeze/gen_cryo_works2.py     (a rerun must leave `git status` clean)

Java: `deepfreeze/DeepFreeze` (Rime Crystal, the six Frozen Foods, Mirror Glass, Insulated Glass, Superconducting Magnet).
This script owns:
  textures/item/deepfreeze/   rime_crystal, frozen_berries, frozen_fish_fillet, frozen_meat_cut, frozen_vegetables, frozen_dough,
                              frozen_treat, incomplete_superconducting_magnet (+ models/item)
  textures/block/<id>.png     mirror_glass, insulated_glass, superconducting_magnet (+ models/block, models/item, blockstates)
  loot_table/blocks/          the three blocks (they drop themselves)
  recipe/sequenced_assembly/deepfreeze/superconducting_magnet.json
  recipe/{smelting,smoking,campfire_cooking}/deepfreeze/frozen_dough.json   (Frozen Dough bakes to Bread, 1:1)
  advancement/deepfreeze/superconducting_magnet.json, mineable/pickaxe entry (magnet), lang, JEI info text
The machine recipes (flash_freezing, crystallizing, vacuum_deposition) are written by gen_industry4.py (chat9_recipes).
Hand-copied numbers (lang, JEI, guide): the magnet's 250 mB Liquid Helium and 2 coils.
"""
from __future__ import annotations

import json
import math
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "fluids"))
sys.path.insert(0, str(HERE.parent / "cryosteel"))
from gen_f1_blocks import loot, mix, noise, ramp  # noqa: E402
from gen_cryosteel import ASSETS, DATA, MOD, REC, ROOT, TEX, fluid, item, m, seq_step, tag, write_json  # noqa: E402
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import food_art_file  # noqa: E402
from PIL import Image  # noqa: E402

LANG: dict[str, str] = {}
BLOCK_TEX = ASSETS / "textures/block"
FROST = (0xF0, 0xFA, 0xFF)
RIME = [(0.0, (0x2A, 0x4A, 0x66)), (0.4, (0x6C, 0xA4, 0xCC)), (0.75, (0xB4, 0xE4, 0xF8)), (1.0, (0xF4, 0xFC, 0xFF))]
MAGNET = [(0.0, (0x12, 0x1A, 0x2A)), (0.4, (0x2C, 0x46, 0x68)), (0.75, (0x58, 0x84, 0xB0)), (1.0, (0x9C, 0xC8, 0xE8))]

ITEMS = ["rime_crystal", "frozen_berries", "frozen_fish_fillet", "frozen_meat_cut", "frozen_vegetables", "frozen_dough", "frozen_treat"]
NAMES = {"rime_crystal": "Rime Crystal", "frozen_berries": "Frozen Berries", "frozen_fish_fillet": "Frozen Fish Fillet",
         "frozen_meat_cut": "Frozen Meat Cut", "frozen_vegetables": "Frozen Vegetables", "frozen_dough": "Frozen Dough",
         "frozen_treat": "Frozen Treat", "mirror_glass": "Mirror Glass", "insulated_glass": "Insulated Glass",
         "superconducting_magnet": "Superconducting Magnet"}


# ---- drawing helpers ------------------------------------------------------------------------------------------------

def canvas() -> Image.Image:
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def blob(img, cx, cy, rx, ry, base, name, light=0.35):
    """A shaded ellipse (lit from the top left) with a little noise."""
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = (x - cx) / rx, (y - cy) / ry
            d = math.hypot(dx, dy)
            if d <= 1.0:
                shade = 1.0 + light * (-dx * 0.6 - dy * 0.8) * (0.5 + d * 0.5) + (noise(name, x, y) - 0.5) * 0.18
                shade = max(0.55, min(1.35, shade))
                px[x, y] = tuple(max(0, min(255, round(c * shade))) for c in base) + (255,)


def frost(img, amount, name, rim=True):
    """White frost on the lit edges and scattered flecks."""
    px = img.load()
    for y in range(16):
        for x in range(16):
            if px[x, y][3] == 0:
                continue
            edge = any(0 <= x + dx < 16 and 0 <= y + dy < 16 and px[x + dx, y + dy][3] == 0 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            chance = amount * (1.6 if edge and rim else 0.6)
            if noise(name + "f", x, y) < chance:
                px[x, y] = mix(px[x, y][:3], FROST, 0.75) + (255,)
    return img


def outline(img, colour=(0x10, 0x1C, 0x2C)):
    px = img.load()
    src = img.copy().load()
    for y in range(16):
        for x in range(16):
            if src[x, y][3] == 0 and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and src[x + dx, y + dy][3] > 200
                                         for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                px[x, y] = colour + (255,)
    return img


def rime_crystal() -> Image.Image:
    img = canvas()
    px = img.load()
    # a tall hexagonal crystal with a small one beside it
    for (cx, base, top, half, tag_) in ((8, 14, 1, 3, "a"), (4, 14, 7, 2, "b"), (12, 14, 8, 2, "c")):
        for y in range(top, base + 1):
            width = half if y > top + half else max(0, y - top)
            for x in range(cx - width, cx + width + 1):
                if 0 <= x < 16:
                    t = 0.35 + 0.55 * (1 - (x - (cx - width)) / max(1, 2 * width)) * 0.8 + (noise("rime" + tag_, x, y) - 0.5) * 0.1
                    px[x, y] = ramp(RIME, t) + (255,)
    for x, y in ((7, 3), (7, 4), (6, 8)):
        px[x, y] = FROST + (255,)
    return outline(img)


def frozen_berries() -> Image.Image:
    img = canvas()
    for cx, cy, r, base in ((5, 10, 3.2, (0xB0, 0x24, 0x3C)), (11, 9, 3.2, (0xC4, 0x30, 0x40)), (8, 5, 3.0, (0x9C, 0x20, 0x44))):
        blob(img, cx, cy, r, r, base, f"berry{cx}")
    px = img.load()
    for x, y in ((8, 3), (8, 2), (5, 7), (11, 6)):
        px[x, y] = (0x3E, 0x7A, 0x34, 255)
    return outline(frost(img, 0.22, "berries"))


def frozen_fish_fillet() -> Image.Image:
    img = canvas()
    blob(img, 8, 8, 6.5, 3.6, (0xE8, 0x8C, 0x70), "fish")
    px = img.load()
    for x in range(3, 13):  # the lighter belly stripe
        px[x, 8] = mix(px[x, 8][:3], (0xFF, 0xD0, 0xB8), 0.55) + (255,)
    for x, y in ((11, 5), (12, 6), (11, 11), (12, 10)):
        px[x, y] = (0, 0, 0, 0)  # the tail notch
    return outline(frost(img, 0.28, "fish"))


def frozen_meat_cut() -> Image.Image:
    img = canvas()
    px = img.load()
    for y in range(4, 13):
        for x in range(2, 14):
            if (x - 2) + abs(y - 8) * 0.7 < 12.5 and not (x > 11 and y < 5):
                t = 0.45 + (noise("meat", x, y) - 0.5) * 0.3 + (0.12 if (x + y * 2) % 7 == 0 else 0)
                px[x, y] = ramp([(0.0, (0x5A, 0x14, 0x1C)), (0.5, (0xB8, 0x3A, 0x44)), (1.0, (0xF0, 0x9C, 0x98))], t) + (255,)
    for x, y in ((6, 7), (7, 7), (8, 8), (9, 8)):
        px[x, y] = (0xF8, 0xE0, 0xDC, 255)  # marbling
    return outline(frost(img, 0.3, "meat"))


def frozen_vegetables() -> Image.Image:
    img = canvas()
    for cx, cy, r, base in ((5, 5, 2.6, (0xE8, 0x7A, 0x1C)), (11, 5, 2.6, (0x4C, 0xA8, 0x3C)), (8, 11, 3.0, (0xE8, 0xC8, 0x2C)),
                            (4, 12, 2.2, (0xE8, 0x7A, 0x1C)), (12, 12, 2.2, (0x4C, 0xA8, 0x3C))):
        blob(img, cx, cy, r, r, base, f"veg{cx}{cy}")
    return outline(frost(img, 0.3, "veg"))


def frozen_dough() -> Image.Image:
    img = canvas()
    blob(img, 8, 9, 6.2, 4.6, (0xE4, 0xD0, 0xA4), "dough")
    blob(img, 7, 6, 4.0, 2.6, (0xEE, 0xDC, 0xB4), "dough2", 0.2)
    return outline(frost(img, 0.34, "dough"))


def frozen_treat() -> Image.Image:
    img = canvas()
    px = img.load()
    for y in range(11, 15):  # the stick
        px[7, y] = (0xC8, 0xA0, 0x68, 255)
        px[8, y] = (0xA8, 0x80, 0x4C, 255)
    for y in range(1, 11):  # a rounded popsicle in two bands
        half = 3 if y > 2 else 2
        for x in range(8 - half, 8 + half):
            band = (0xE8, 0x78, 0xA0) if y < 6 else (0x6C, 0xB8, 0xF0)
            shade = 1.0 - (x - (8 - half)) * 0.07 + (noise("treat", x, y) - 0.5) * 0.12
            px[x, y] = tuple(max(0, min(255, round(c * shade))) for c in band) + (255,)
    for x, y in ((6, 2), (6, 3), (7, 8)):
        px[x, y] = FROST + (255,)
    return outline(img)


def magnet_block() -> Image.Image:
    """A dark blue plate frame around a ring of cyan-glowing superconducting windings."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            t = 0.35 + (noise("magnet", x, y) - 0.5) * 0.14 + (0.18 if edge == 0 else 0.0) - (0.12 if edge == 1 else 0.0)
            px[x, y] = ramp(MAGNET, t) + (255,)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 2.6 <= d <= 5.6:
                wind = (x + y) % 3
                px[x, y] = (0x78, 0xE8, 0xFF, 255) if wind == 0 else mix((0x1C, 0x3C, 0x58), (0x9C, 0xE0, 0xFF), 0.25 + 0.2 * wind) + (255,)
            elif d < 2.6:
                px[x, y] = (0x0A, 0x10, 0x1C, 255)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px[x, y] = (0xC8, 0xE4, 0xF4, 255)  # bolts
    return img


def mirror_glass() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            t = 0.55 + 0.25 * math.sin((x + y) * 0.5) + (noise("mirror", x, y) - 0.5) * 0.06
            colour = mix((0x8C, 0x9C, 0xB0), (0xE4, 0xEE, 0xF8), max(0.0, min(1.0, t)))
            if edge == 0:
                colour = (0x5C, 0x68, 0x78)
            if (x + y) in (9, 10) and 2 < edge:
                colour = (0xFF, 0xFF, 0xFF)  # a glint
            px[x, y] = colour + (236,)
    return img


def insulated_glass() -> Image.Image:
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge == 0:
                px[x, y] = (0x8C, 0xB8, 0xD0, 255)
            elif edge == 1:
                px[x, y] = (0xD0, 0xEC, 0xFA, 235)
            elif edge == 2:
                px[x, y] = (0x9C, 0xC8, 0xE0, 170)  # the sealed gap
            else:
                shine = 1 if (x + y) in (8, 9) else 0
                px[x, y] = (0xE8, 0xF8, 0xFF, 120 if shine else 56)
    return img


# ---- assets ---------------------------------------------------------------------------------------------------------

def assets() -> None:
    draws = {"rime_crystal": rime_crystal, "frozen_berries": frozen_berries, "frozen_fish_fillet": frozen_fish_fillet,
             "frozen_meat_cut": frozen_meat_cut, "frozen_vegetables": frozen_vegetables, "frozen_dough": frozen_dough,
             "frozen_treat": frozen_treat}
    for iid, draw in draws.items():
        out = TEX / "deepfreeze" / f"{iid}.png"
        out.parent.mkdir(parents=True, exist_ok=True)
        if not food_art_file(out):
            draw().save(out)
        write_json(ASSETS / "models/item" / f"{iid}.json",
                   {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/deepfreeze/{iid}"}})
    for block, draw, render in (("mirror_glass", mirror_glass, "translucent"), ("insulated_glass", insulated_glass, "translucent"),
                                ("superconducting_magnet", magnet_block, None)):
        draw().save(BLOCK_TEX / f"{block}.png")
        model = {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/{block}"}}
        if render:
            model["render_type"] = f"minecraft:{render}"
        write_json(ASSETS / "models/block" / f"{block}.json", model)
        write_json(ASSETS / "models/item" / f"{block}.json", {"parent": f"{MOD}:block/{block}"})
        write_json(ASSETS / "blockstates" / f"{block}.json", {"variants": {"": {"model": f"{MOD}:block/{block}"}}})
        write_json(DATA / "loot_table/blocks" / f"{block}.json", loot(block))
    # the incomplete magnet looks like a dim, unwound magnet
    inc = magnet_block().convert("RGBA")
    px = inc.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            px[x, y] = (r * 2 // 3, g * 2 // 3, b * 2 // 3, a)
    out = TEX / "deepfreeze" / "incomplete_superconducting_magnet.png"
    inc.save(out)
    write_json(ASSETS / "models/item/incomplete_superconducting_magnet.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/deepfreeze/incomplete_superconducting_magnet"}})


def recipes() -> None:
    t = "incomplete_superconducting_magnet"
    steps = [("filling", fluid("liquid_helium", 250)), ("deploying", item("superconducting_coil")),
             ("deploying", item("superconducting_coil")), ("deploying", item("ice_mechanism")),
             ("deploying", item("cryo_mechanism"))]
    write_json(REC / "sequenced_assembly/deepfreeze/superconducting_magnet.json", {
        "type": "create:sequenced_assembly",
        "ingredient": item("cryosteel_sheet_block"),
        "loops": 1,
        "results": [{"id": m("superconducting_magnet")}],
        "sequence": [seq_step(kind, t, extra) for kind, extra in steps] + [seq_step("pressing", t)],
        "transitional_item": {"id": m(t)}})
    for rtype, folder, time in (("minecraft:smelting", "smelting", 200), ("minecraft:smoking", "smoking", 100),
                                ("minecraft:campfire_cooking", "campfire_cooking", 600)):
        write_json(REC / folder / "deepfreeze/frozen_dough.json", {
            "type": rtype, "category": "food", "ingredient": item("frozen_dough"), "result": {"id": "minecraft:bread"},
            "experience": 0.35, "cookingtime": time})


def tags() -> None:
    subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), "mineable/pickaxe", "superconducting_magnet"], check=True, cwd=ROOT,
                   stdout=subprocess.DEVNULL)


def advancements() -> None:
    write_json(DATA / "advancement/deepfreeze/superconducting_magnet.json", {
        "parent": f"{MOD}:deepfreeze/ice_mechanism",
        "display": {"icon": {"id": m("superconducting_magnet")},
                    "title": {"translate": f"advancements.{MOD}.deepfreeze.superconducting_magnet.title"},
                    "description": {"translate": f"advancements.{MOD}.deepfreeze.superconducting_magnet.description"},
                    "frame": "goal", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                  "conditions": {"items": [{"items": [m("superconducting_magnet")]}]}}}})
    LANG[f"advancements.{MOD}.deepfreeze.superconducting_magnet.title"] = "Magnetic Personality"
    LANG[f"advancements.{MOD}.deepfreeze.superconducting_magnet.description"] = (
        "Assemble a Superconducting Magnet from a Cryosteel Sheet Block, coils, Liquid Helium and two mechanisms.")


def lang() -> None:
    for iid in ITEMS:
        LANG[f"item.{MOD}.{iid}"] = NAMES[iid]
    for bid in ("mirror_glass", "insulated_glass", "superconducting_magnet"):
        LANG[f"block.{MOD}.{bid}"] = NAMES[bid]
    LANG[f"item.{MOD}.incomplete_superconducting_magnet"] = "Incomplete Superconducting Magnet"
    s = lambda key, text: LANG.__setitem__(key + ".tooltip.summary", text)  # noqa: E731
    s(f"item.{MOD}.rime_crystal", "A clear crystal grown from _Rime Dust_ in a Cryo Crystallizer; seals the gap of Insulated Glass.")
    s(f"item.{MOD}.frozen_berries", "Berries flash-frozen in a Flash Freezer. Ready to eat.")
    s(f"item.{MOD}.frozen_fish_fillet", "A fillet flash-frozen in a Flash Freezer. Ready to eat, no cooking needed.")
    s(f"item.{MOD}.frozen_meat_cut", "A cut of meat flash-frozen in a Flash Freezer. Ready to eat, no cooking needed.")
    s(f"item.{MOD}.frozen_vegetables", "Vegetables flash-frozen in a Flash Freezer. Ready to eat.")
    s(f"item.{MOD}.frozen_dough", "Dough flash-frozen in a Flash Freezer. Bake it in a furnace, smoker or campfire into Bread.")
    s(f"item.{MOD}.frozen_treat", "A frozen sweet on a stick. Quick to eat.")
    s(f"block.{MOD}.mirror_glass", "Glass coated with metal vapour in a Vacuum Deposition Chamber: a silvery mirror pane.")
    s(f"block.{MOD}.insulated_glass", "Two panes with a sealed vacuum gap, made in a Vacuum Deposition Chamber.")
    s(f"block.{MOD}.superconducting_magnet", "A block of Cryosteel and Superconducting Coils; a component for the cold machines.")
    LANG[f"block.{MOD}.superconducting_magnet.tooltip.condition1"] = "Used as a crafting component"
    LANG[f"block.{MOD}.superconducting_magnet.tooltip.behaviour1"] = "It does nothing on its own: later cold machines are built around it."
    LANG[f"{MOD}.info.deepfreeze.rime_crystal"] = (
        "Grown in a Cryo Crystallizer (Frozen cold): 2 Rime Dust with 100 mB of Chilled Brine (20 s) or 50 mB of Liquid Nitrogen "
        "(12 s). Seals the vacuum gap of Insulated Glass in a Vacuum Deposition Chamber.")
    LANG[f"{MOD}.info.deepfreeze.frozen_foods"] = (
        "Made in a Flash Freezer (Chilled cold), one raw item for one Frozen Food: berries, fish, meat, vegetables, dough and "
        "a Snowball with Sugar or a Honey Bottle. They are ready to eat with no cooking; Frozen Dough bakes into Bread in a "
        "furnace, smoker or campfire.")
    LANG[f"{MOD}.info.deepfreeze.deposition_glass"] = (
        "Made in a Vacuum Deposition Chamber (Absolute cold and a running Vacuum Pump): 2 Glass with an Iron Nugget give "
        "2 Mirror Glass, 2 Glass with a Rime Crystal give 2 Insulated Glass.")
    LANG[f"{MOD}.info.deepfreeze.superconducting_magnet"] = (
        "Sequenced Assembly on a Cryosteel Sheet Block: fill 250 mB of Liquid Helium, deploy 2 Superconducting Coils, an Ice "
        "Mechanism and a Cryo Mechanism, press. A component for the cold machines of later updates.")


def main() -> None:
    assets()
    recipes()
    tags()
    advancements()
    lang()
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)
    print(f"Generated Cryo Works II: {len(ITEMS)} items, 3 blocks, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
