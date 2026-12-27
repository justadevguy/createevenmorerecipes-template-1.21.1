#!/usr/bin/env python3
"""Generates the Fluid Expansion F0d assets. Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_item_textures.py

Owns (all under src/main/resources/):
  assets/createevenmorerecipes/textures/item/fluid_expansion/<id>.png: 16x16 textures of the 39 shared Fluid
      Expansion items (not the buckets: gen_fluid_textures.py), each a vanilla / Create / mod texture recoloured
      through a ramp, then lightly edited (speckles, rings, cones)
  assets/createevenmorerecipes/models/item/<id>.json: their item/generated models
  assets/createevenmorerecipes/{textures/block,models/block}/fluid_expansion/salt_crust.png / .json, blockstates/salt_crust.json,
      models/item/salt_crust.json
  data/createevenmorerecipes/loot_table/blocks/salt_crust.json: 2-4 Salt, the block itself with Silk Touch

No random: noise comes from hashes, so a rerun leaves git status clean.
"""

import hashlib
import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import create_texture, food_art_file, minecraft_texture, recolour  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"
ITEM_TEX = ASSETS / "textures/item/fluid_expansion"


def hv(*parts):
    return hashlib.sha256("|".join(str(p) for p in parts).encode()).digest()


def hexc(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def ramp(*cols):
    """Evenly spaced ramp from hex colours, dark to light."""
    n = len(cols) - 1
    return [(i / n, hexc(c)) for i, c in enumerate(cols)]


def mod_item(name):
    return Image.open(ASSETS / ("textures/item/%s.png" % name)).convert("RGBA")


def mc(name):
    return minecraft_texture("item/" + name)


def speckle(img, key, colour, n, alpha_only_opaque=True):
    """Sets n hash-chosen opaque pixels to colour."""
    img = img.copy()
    px = img.load()
    opaque = [(x, y) for y in range(img.height) for x in range(img.width) if px[x, y][3] > 0]
    d = hv(key, "speckle")
    for i in range(n):
        x, y = opaque[(d[(2 * i) % 32] * 256 + d[(2 * i + 1) % 32]) % len(opaque)]
        px[x, y] = hexc(colour) + (255,)
    return img


def shade(img, key, amount):
    """Hash noise on luminance so flat ramps do not look like blobs."""
    img = img.copy()
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            p = px[x, y]
            if p[3]:
                d = (hv(key, x, y)[0] / 255.0 - 0.5) * 2 * amount
                px[x, y] = tuple(max(0, min(255, int(c + d))) for c in p[:3]) + (p[3],)
    return img


def draw(rows, pal):
    """rows: 16 strings of 16 chars, '.' transparent, others looked up in pal (hex)."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = hexc(pal[ch]) + (255,)
    return img


def item(key, base, rp, noise=10, specks=None):
    img = recolour(base, rp)
    if noise:
        img = shade(img, key, noise)
    if specks:
        img = speckle(img, key, specks[0], specks[1])
    return img


# ---- Textures -------------------------------------------------------------------------------------------------------

def gasket():
    rows = [
        "................",
        "................",
        "......KKKK......",
        "....KKggggKK....",
        "...KgggggggqK...",
        "...KggKKKKgqK...",
        "..KggKK..KKgqK..",
        "..KggK....KgqK..",
        "..KggK....KgqK..",
        "..KggKK..KKgqK..",
        "...KggKKKKgqK...",
        "...KgggggggqK...",
        "....KKggqqKK....",
        "......KKKK......",
        "................",
        "................",
    ]
    return shade(draw(rows, {"K": "0A0A0C", "g": "26262A", "q": "3A3A40"}), "rubber_gasket", 5)


def electrode():
    rows = [
        "................",
        "..............oo",
        ".............oco",
        "............ocoo",
        "...........ocoo.",
        "..........ocoo..",
        ".........ocoo...",
        "........ocoo....",
        ".......ocoo.....",
        "......ocoo......",
        ".....ocoo.......",
        "....ocoo........",
        "...ocoo.........",
        "..ocoo..........",
        ".kook...........",
        "..kk............",
    ]
    return shade(draw(rows, {"o": "B5602F", "c": "E8935A", "k": "5A2E16"}), "copper_electrode", 8)


def nozzle():
    rows = [
        "................",
        "....TTTTTTTT....",
        "....TccccccS....",
        "....TccccccS....",
        ".....TccccS.....",
        ".....TccccS.....",
        ".....TcccSS.....",
        "......TccS......",
        "......TccS......",
        "......TcSS......",
        ".......TSS......",
        ".......TSS......",
        ".......DDD......",
        ".......D.D......",
        "................",
        "................",
    ]
    pal = {"T": "D88A5A", "c": "B8603A", "S": "8A3F24", "D": "2A1710"}
    return shade(draw(rows, pal), "ceramic_nozzle", 8)


def bottle(key, rp, noise=6):
    return item(key, mc("honey_bottle"), rp, noise)


def pipe_patch():
    rows = [
        "................",
        ".KKKKKKKKKKKKKK.",
        ".KbbbbbbbbbbbbK.",
        ".KbPPPPPPPPPPbK.",
        ".KbPrPPPPPPrPbK.",
        ".KbPPppppppPPbK.",
        ".KbPPppppppPPbK.",
        ".KbPPppppppPPbK.",
        ".KbPPppppppPPbK.",
        ".KbPPppppppPPbK.",
        ".KbPPppppppPPbK.",
        ".KbPrPPPPPPrPbK.",
        ".KbPPPPPPPPPPbK.",
        ".KbbbbbbbbbbbbK.",
        ".KKKKKKKKKKKKKK.",
        "................",
    ]
    pal = {"K": "050506", "b": "1C1C20", "P": "9AA0A6", "p": "AEB4BA", "r": "4A4E54"}
    return shade(draw(rows, pal), "pipe_patch", 6)


def corroded_pipe():
    rows = [
        "................",
        "............KK..",
        "...........KcoK.",
        "..........KcooK.",
        ".........KcooK..",
        "........KcoGoK..",
        ".......KcooHK...",
        "......KcooGoK...",
        ".....KcoooKK....",
        "....KcoGooK.....",
        "...KcooooK......",
        "..KcoGooK.......",
        ".KcooooK........",
        ".KooGoK.........",
        "..KKK...........",
        "................",
    ]
    pal = {"K": "2A1608", "c": "D07A44", "o": "9A5A2C", "G": "3E9A7C", "H": "000000"}
    img = draw(rows, pal)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if px[x, y] == (0, 0, 0, 255):
                px[x, y] = (0, 0, 0, 0)  # the hole
    img = shade(img, "corroded_pipe", 14)
    return speckle(img, "corroded_pipe_rust", "6A3A18", 8)


def corroded_tank_plate():
    img = recolour(create_texture("item/iron_sheet"), ramp("3A1A0A", "8A4A22", "C07A3C"))
    img = shade(img, "corroded_tank_plate", 22)
    img = speckle(img, "ctp_dark", "2A1206", 18)
    img = speckle(img, "ctp_green", "4A8A6A", 6)
    return speckle(img, "ctp_orange", "D88A44", 8)


def make_items():
    sugar, slime, nugget = mc("sugar"), mc("slime_ball"), mc("iron_nugget")
    gp, flint, charc = mc("gunpowder"), mc("flint"), mc("charcoal")
    pap, clay, brick = mc("paper"), mc("clay_ball"), mc("brick")
    sheet = create_texture("item/iron_sheet")
    I = {}
    I["salt"] = item("salt", sugar, ramp("B8B8BE", "E8E8EC", "FFFFFF"), 6)
    I["rubber"] = item("rubber", slime, ramp("050506", "141416", "2E2E32"), 6)
    I["rubber_gasket"] = gasket()
    I["synthetic_rubber_blend"] = item("synthetic_rubber_blend", slime, ramp("202226", "383A40", "585B62"), 8,
                                       ("A0A4AC", 7))
    I["polyethylene_pellets"] = item("polyethylene_pellets", nugget, ramp("C8C4B8", "EEEADC", "FFFFFA"), 6)
    I["plastic_sheet"] = item("plastic_sheet", sheet, ramp("A8ACB4", "E4E8EC", "FFFFFF"), 4)
    I["pvc_resin"] = item("pvc_resin", sugar, ramp("C8B88A", "EFE2B8", "FFF6D8"), 7)
    I["pvc_pipe"] = item("pvc_pipe", mod_item("iron_rod"), ramp("8A8E94", "D4D8DC", "F6F8FA"), 4)
    I["bakelite_resin"] = item("bakelite_resin", mc("honeycomb"), ramp("4A2A0E", "9A5A1C", "D88A30"), 8)
    I["bakelite_sheet"] = item("bakelite_sheet", sheet, ramp("1C0E06", "4A2610", "7A4220"), 4)
    I["soda_ash"] = item("soda_ash", sugar, ramp("B4C0D4", "E4ECF8", "FAFDFF"), 6)
    I["gypsum"] = item("gypsum", mc("bone_meal"), ramp("C8C6BC", "EAE8DE", "FFFEF6"), 7)
    I["cement"] = item("cement", gp, ramp("505050", "808080", "B0B0AC"), 10)
    I["slag_cement"] = item("slag_cement", gp, ramp("2A2220", "4E433C", "74675C"), 10)
    I["wood_ash"] = item("wood_ash", gp, ramp("808078", "B0B0A8", "D8D8D0"), 10)
    # soap: already registered by Millworks (KitchenWorks.SOAP), which owns its texture and model.
    I["rosin"] = item("rosin", mc("glowstone_dust"), ramp("7A4A0C", "D8962A", "FFE07A"), 8)
    I["oil_shale"] = item("oil_shale", flint, ramp("201A16", "4A4038", "7A6E62"), 12)
    I["shale_ash"] = item("shale_ash", gp, ramp("4A3A34", "86614A", "B08A70"), 10)
    I["biochar"] = item("biochar", charc, ramp("020202", "0C0C0E", "222226"), 6)
    I["dry_ice"] = item("dry_ice", mc("snowball"), ramp("7AA8D0", "BCE0F8", "F4FCFF"), 6)
    I["ammonium_nitrate"] = item("ammonium_nitrate", sugar, ramp("D0D4DC", "F0F2F6", "FFFFFF"), 4, ("9CB4D8", 5))
    I["nitrocellulose"] = item("nitrocellulose", pap, ramp("C8B868", "EEE6A0", "FFFBD0"), 6)
    I["smokeless_powder"] = item("smokeless_powder", gp, ramp("2E3420", "5E6644", "909A70"), 10)
    canvas = mod_item("waterproof_canvas") if (ASSETS / "textures/item/waterproof_canvas.png").exists() else pap
    I["rubberised_canvas"] = item("rubberised_canvas", canvas, ramp("040404", "121214", "2A2A2E"), 5)
    mech = mod_item("thermal_mechanism")
    chem = ramp("0A2A28", "1E7A6A", "5ED0A8")
    I["chemical_mechanism"] = recolour(mech, chem)
    inc = Image.new("RGBA", (16, 16))
    src, dst = recolour(mech, ramp("1A2A28", "4A6C64", "8AAAA0")).load(), inc.load()
    for y in range(16):
        for x in range(16):
            p = src[x, y]
            if p[3] and (hv("inc", x, y)[0] % 7 or x % 2 == y % 2):  # partial: some pixels missing
                dst[x, y] = p
    I["incomplete_chemical_mechanism"] = inc
    I["oil_sludge"] = item("oil_sludge", slime, ramp("0A0806", "1E1610", "3A2A1C"), 10)
    I["zeolite_catalyst"] = item("zeolite_catalyst", clay, ramp("78A078", "A8D0A0", "D4F0CC"), 5, ("F4FFF0", 6))
    I["copper_electrode"] = electrode()
    I["ceramic_nozzle"] = nozzle()
    I["pipe_patch"] = pipe_patch()
    I["corroded_pipe"] = corroded_pipe()
    I["corroded_tank_plate"] = corroded_tank_plate()
    I["butter"] = item("butter", mc("gold_ingot"), ramp("C8A838", "F4DC70", "FFF6B0"), 4)
    I["maple_syrup_bottle"] = bottle("maple_syrup_bottle", ramp("3A1604", "8A3C0A", "D07418"))
    I["cider_bottle"] = bottle("cider_bottle", ramp("7A4E0C", "D09A26", "F4D060"))
    I["mead_bottle"] = bottle("mead_bottle", ramp("8A5410", "E8A830", "FFE070"))
    I["apple_brandy"] = bottle("apple_brandy", ramp("6A2A08", "C8601C", "F09A40"), 8)
    return I


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def salt_crust():
    base = recolour(minecraft_texture("block/calcite"), ramp("A89C94", "E4D8D2", "FFF8F4")).convert("RGBA")
    sand = recolour(minecraft_texture("block/sand"), ramp("B09C94", "E8D8D0", "FFFFFF")).convert("RGBA")
    img = Image.new("RGBA", (16, 16))
    px, a, b = img.load(), base.load(), sand.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = a[x, y] if hv("crust", x, y)[0] % 3 else b[x, y]
    img = shade(img, "salt_crust", 14)
    img = speckle(img, "salt_crust_pink", "D8A8A0", 14)
    img = speckle(img, "salt_crust_white", "FFFFFF", 12)
    out = ASSETS / "textures/block/fluid_expansion/salt_crust.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)
    write_json(ASSETS / "models/block/fluid_expansion/salt_crust.json",
               {"parent": "minecraft:block/cube_all", "textures": {"all": MOD + ":block/fluid_expansion/salt_crust"}})
    write_json(ASSETS / "blockstates/salt_crust.json",
               {"variants": {"": {"model": MOD + ":block/fluid_expansion/salt_crust"}}})
    write_json(ASSETS / "models/item/salt_crust.json", {"parent": MOD + ":block/fluid_expansion/salt_crust"})
    silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
        {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
    write_json(DATA / "loot_table/blocks/salt_crust.json", {
        "type": "minecraft:block",
        "pools": [{"bonus_rolls": 0.0, "rolls": 1.0, "entries": [{
            "type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": MOD + ":salt_crust", "conditions": [silk]},
                {"type": "minecraft:item", "name": MOD + ":salt", "functions": [
                    {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2.0, "max": 4.0}}]},
            ]}]}],
        "random_sequence": MOD + ":blocks/salt_crust",
    })


def main():
    ITEM_TEX.mkdir(parents=True, exist_ok=True)
    items = make_items()
    for name, img in items.items():
        assert img.size == (16, 16), name
        if not food_art_file(ITEM_TEX / (name + ".png")):
            img.save(ITEM_TEX / (name + ".png"))
        write_json(ASSETS / ("models/item/%s.json" % name),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": MOD + ":item/fluid_expansion/" + name}})
    salt_crust()
    print("wrote %d item textures + salt_crust" % len(items))


if __name__ == "__main__":
    main()
