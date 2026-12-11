#!/usr/bin/env python3
"""Fluid Expansion II X3, Line 9 Noble Gases. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x3_gases.py

Writes (deterministic, a rerun leaves git status clean), under src/main/resources/:
  textures/block/fluids2/x3/ (Cryo Dewar + Compressed, Xenon Floodlight, 18 Neon Tubes, Krypton Glass) and
  textures/item/fluids2/x3/ (Glass Tube, 18 Neon Tube icons)
  models/block/fluids2/x3/, blockstates, models/item, loot tables of the blocks above
  recipe/crafting/fluids2/x3/ (Cryo Dewar, Compressed, Floodlight, Glass Tube, Krypton Glass pane)
  tags (pickaxe, neon_tubes block + item tag) and one contiguous lang block (keys that are missing)
The id lists must match fluids2/dewar/Dewars.java, fluids2/neon/NeonTubes.java and fluids2/floodlight/Floodlights.java.
Reuses the writers of gen_x2_polymers.py and gen_x3_paints.py.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_x2_polymers as x2  # noqa: E402
from gen_x2_polymers import (ASSETS, MOD, MODID_DATA, DATA, TEXTURES, asset, btex, item, item_model, loot, mod,  # noqa: E402
                             pixels, ramp, save_texture, shaped, state, tag, write_json, write_model, child_model,
                             append_tag, lerp, noise, ramp_colour, CHEMICAL, THERMAL, STEEL_PLATES)

from PIL import Image  # noqa: E402

x2.BT = "block/fluids2/x3"
BT = x2.BT
IT = "item/fluids2/x3"
LANG = ASSETS / "lang/en_us.json"

DYES = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
        "brown", "green", "red", "black"]
DYE_RGB = {"white": "F9FFFE", "orange": "F9801D", "magenta": "C74EBD", "light_blue": "3AB3DA", "yellow": "FED83D",
           "lime": "80C71F", "pink": "F38BAA", "gray": "474F52", "light_gray": "9D9D97", "cyan": "169C9C",
           "purple": "8932B8", "blue": "3C44AA", "brown": "835432", "green": "5E7C16", "red": "B02E26", "black": "1D1D21",
           "krypton": "C0F0E0", "xenon": "A8B8FF"}
TUBES = DYES + ["krypton", "xenon"]
DEWARS = ["cryo_dewar", "compressed_cryo_dewar"]
PARTS = ["single", "bottom", "middle", "top"]


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def title(i):
    return " ".join(w.capitalize() for w in i.split("_"))


def mix(a, b, f):
    return lerp(a, b, f)


# ---- Textures -------------------------------------------------------------------------------------------------------

STEEL = ramp((34, 38, 46), (120, 130, 142), (214, 222, 232))


def steel(t):
    return ramp_colour(STEEL, max(0.0, min(1.0, t)))


def dewar_side(compressed):
    def f(x, y):
        t = 0.58 + (noise(x, y, 61) - 0.5) * 0.12
        if y % 8 == 0:
            t = 0.28
        elif y % 8 == 1:
            t = 0.8
        c = steel(t)
        if 5 <= y % 16 <= 9:  # frost band
            c = mix(c, (150, 214, 240), 0.38)
        if compressed and (x in (0, 15)):
            c = (60, 58, 40) if y % 4 < 2 else (222, 184, 40)
        elif x in (0, 15):
            c = mix(c, (20, 24, 30), 0.45)
        return c
    return f


def dewar_cap(compressed):
    def f(x, y):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
        c = steel(0.55 + (noise(x, y, 62) - 0.5) * 0.1)
        if 5.5 <= d < 7:
            c = steel(0.25)
        if d < 3:
            c = (150, 214, 240) if d >= 1.5 else (240, 250, 255)
        if compressed and (x in (0, 15) or y in (0, 15)):
            c = (222, 184, 40) if (x + y) % 4 < 2 else (60, 58, 40)
        return c
    return f


def floodlight_side(x, y):
    t = 0.45 + (noise(x, y, 63) - 0.5) * 0.1
    if x % 4 == 0:
        t = 0.22
    return steel(t)


def floodlight_back(x, y):
    if 5 <= x <= 10 and 5 <= y <= 10:
        return (70, 76, 86) if (x + y) % 2 else (150, 160, 172)
    t = 0.5 + (noise(x, y, 64) - 0.5) * 0.1
    return steel(0.2 if (x in (0, 15) or y in (0, 15)) else t)


def lens(lit):
    def f(x, y):
        d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5 / 7.5
        if lit:
            return mix((255, 255, 255), (168, 184, 255), min(1.0, d * 0.9))
        return mix((120, 132, 160), (52, 60, 84), min(1.0, d))
    return f


def tube_tex(c):
    def f(x, y):
        d = abs(x - 7.5) / 7.5
        col = mix(mix((255, 255, 255), c, 0.45), mix(c, (0, 0, 0), 0.45), d ** 1.5)
        return mix(col, mix(c, (0, 0, 0), 0.5), 0.5) if y % 8 == 0 else col
    return f


def glass_tex(x, y):
    edge = x in (0, 15) or y in (0, 15)
    glint = (x + y) % 8 == 0 or (x + y) % 8 == 1
    c = (186, 236, 234) if edge else (236, 252, 250) if glint else (196, 240, 236)
    return c + ((235,) if edge else (190,) if glint else (64,))


def icon(c, glass=False):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for i in range(2, 14):
        x, y = i, 15 - i
        for dx, dy, f in ((0, 0, 0.0), (1, 0, 0.45), (0, 1, 0.45), (-1, 0, 0.7), (0, -1, 0.7)):
            if 0 <= x + dx < 16 and 0 <= y + dy < 16:
                col = (236, 252, 250) if glass else mix(mix((255, 255, 255), c, 0.4), c, f)
                px[x + dx, y + dy] = col + ((150 if glass and f else 220 if glass else 255),)
    return img


def textures():
    for compressed, name in ((False, "cryo_dewar"), (True, "compressed_cryo_dewar")):
        save_texture("%s/%s_side" % (BT, name), pixels(dewar_side(compressed)))
        save_texture("%s/%s_cap" % (BT, name), pixels(dewar_cap(compressed)))
    save_texture("%s/xenon_floodlight_side" % BT, pixels(floodlight_side))
    save_texture("%s/xenon_floodlight_back" % BT, pixels(floodlight_back))
    save_texture("%s/xenon_floodlight_lens" % BT, pixels(lens(False)))
    save_texture("%s/xenon_floodlight_lens_lit" % BT, pixels(lens(True)))
    save_texture("%s/krypton_glass" % BT, pixels(glass_tex))
    for t in TUBES:
        c = rgb(DYE_RGB[t])
        save_texture("%s/neon_tube_%s" % (BT, t), pixels(tube_tex(c)))
        save_texture("%s/neon_tube_%s" % (IT, t), icon(c))
    save_texture("%s/glass_tube" % IT, icon((0, 0, 0), True))


# ---- Models, blockstates, loot --------------------------------------------------------------------------------------

def box(a, b, faces, tex="#tube"):
    return {"from": a, "to": b, "faces": {f: {"texture": tex} for f in faces}}


def models():
    # Neon Tubes: core + three arm shapes with a #tube texture, then one child per colour.
    allf = ["north", "south", "east", "west", "up", "down"]
    base = {"particle": "#tube"}
    shapes = {
        "core": [box([6, 6, 6], [10, 10, 10], allf)],
        "arm_side": [box([6, 6, 0], [10, 10, 6], ["north", "east", "west", "up", "down"])],
        "arm_up": [box([6, 10, 6], [10, 16, 10], ["north", "south", "east", "west", "up"])],
        "arm_down": [box([6, 0, 6], [10, 6, 10], ["north", "south", "east", "west", "down"])],
    }
    for n, els in shapes.items():
        write_model("%s/neon_tube_%s" % (BT, n), {"ambient_occlusion": False, "textures": base, "elements": els})
    for t in TUBES:
        bid = "neon_tube_%s" % t
        tex = {"tube": btex(bid), "particle": btex(bid)}
        for n in shapes:
            write_model("%s/%s_%s" % (BT, bid, n), child_model(mod("%s/neon_tube_%s" % (BT, n)), tex))
        def m(n):
            return mod("%s/%s_%s" % (BT, bid, n))
        parts = [{"apply": {"model": m("core")}}]
        for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            apply = {"model": m("arm_side")}
            if y:
                apply["y"] = y
            parts.append({"when": {d: "true"}, "apply": apply})
        parts.append({"when": {"up": "true"}, "apply": {"model": m("arm_up")}})
        parts.append({"when": {"down": "true"}, "apply": {"model": m("arm_down")}})
        state(bid, {"multipart": parts})
        asset("models/item/%s.json" % bid, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("%s/%s" % (IT, bid))}})
        loot(bid)
    # Cryo Dewars: four part models each (cap on the open ends, plain side where blocks join).
    for name in DEWARS:
        side, cap = btex(name + "_side"), btex(name + "_cap")
        variants = {}
        for part in PARTS:
            top = cap if part in ("single", "top") else side
            bottom = cap if part in ("single", "bottom") else side
            write_model("%s/%s_%s" % (BT, name, part), {"parent": "minecraft:block/cube_bottom_top",
                                                         "textures": {"top": top, "bottom": bottom, "side": side}})
            variants["part=" + part] = {"model": mod("%s/%s_%s" % (BT, name, part))}
        state(name, {"variants": variants})
        item_model(name, mod("%s/%s_single" % (BT, name)))
        loot(name)
    # Xenon Floodlight: a north-facing lamp (lens on the north face), the Liquid Sprayer's rotations.
    for lit in (False, True):
        lens_tex = btex("xenon_floodlight_lens_lit" if lit else "xenon_floodlight_lens")
        side, back = btex("xenon_floodlight_side"), btex("xenon_floodlight_back")
        write_model("%s/xenon_floodlight%s" % (BT, "_lit" if lit else ""), {
            "textures": {"side": side, "back": back, "lens": lens_tex, "particle": side},
            "elements": [
                {"from": [3, 3, 6], "to": [13, 13, 16], "faces": {
                    "north": {"texture": "#side"}, "south": {"texture": "#back"}, "east": {"texture": "#side"},
                    "west": {"texture": "#side"}, "up": {"texture": "#side"}, "down": {"texture": "#side"}}},
                {"from": [1, 1, 0], "to": [15, 15, 6], "faces": {
                    "north": {"texture": "#lens", "uv": [1, 1, 15, 15]}, "south": {"texture": "#side"},
                    "east": {"texture": "#side"}, "west": {"texture": "#side"}, "up": {"texture": "#side"},
                    "down": {"texture": "#side"}}}]})
    src = json.loads((ASSETS / "blockstates/liquid_sprayer.json").read_text())["variants"]
    variants = {}
    for key, v in src.items():
        for lit in ("false", "true"):
            model = mod("%s/xenon_floodlight%s" % (BT, "_lit" if lit == "true" else ""))
            variants["%s,lit=%s" % (key, lit)] = {**v, "model": model}
    state("xenon_floodlight", {"variants": variants})
    item_model("xenon_floodlight", mod("%s/xenon_floodlight" % BT))
    loot("xenon_floodlight")
    # Krypton Glass and pane.
    t = btex("krypton_glass")
    write_model("%s/krypton_glass" % BT, {"parent": "minecraft:block/cube_all", "textures": {"all": t},
                                          "render_type": "minecraft:translucent"})
    state("krypton_glass", {"variants": {"": {"model": mod("%s/krypton_glass" % BT)}}})
    item_model("krypton_glass", mod("%s/krypton_glass" % BT))
    loot("krypton_glass")
    tex = {"pane": t, "edge": t, "particle": t}
    for n in ("post", "side", "side_alt", "noside", "noside_alt"):
        write_model("%s/krypton_glass_pane_%s" % (BT, n), {"parent": "minecraft:block/template_glass_pane_" + n, "textures": tex,
                                                           "render_type": "minecraft:translucent"})

    def part(when, model, y=0):
        apply = {"model": mod("%s/krypton_glass_pane_%s" % (BT, model))}
        if y:
            apply["y"] = y
        out = {"apply": apply}
        if when:
            out["when"] = when
        return out
    state("krypton_glass_pane", {"multipart": [
        part(None, "post"), part({"north": "true"}, "side"), part({"east": "true"}, "side", 90),
        part({"south": "true"}, "side_alt"), part({"west": "true"}, "side_alt", 90),
        part({"north": "false"}, "noside"), part({"east": "false"}, "noside_alt"),
        part({"south": "false"}, "noside_alt", 90), part({"west": "false"}, "noside", 270)]})
    asset("models/item/krypton_glass_pane.json", {"parent": "minecraft:item/generated", "textures": {"layer0": t}})
    loot("krypton_glass_pane")
    asset("models/item/glass_tube.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("%s/glass_tube" % IT)}})


# ---- Recipes (crafting only; Spout / Glassblowing / Column rows are stage X7's) ---------------------------------------

def recipes():
    out = {
        "cryo_dewar": shaped("cryo_dewar", ["SPS", "TMT", "SSS"], {
            "S": STEEL_PLATES, "P": item("create:fluid_pipe"), "T": item("create:fluid_tank"), "M": CHEMICAL}),
        "compressed_cryo_dewar": shaped("compressed_cryo_dewar", ["TST", "SXS", "RSR"], {
            "T": THERMAL, "S": item(mod("steel_sheet_block")), "X": item(mod("cryo_dewar")),
            "R": tag(mod("gated/bolts/steel"))}),
        "xenon_floodlight": shaped("xenon_floodlight", ["SGS", "PMP", "SRS"], {
            "S": STEEL_PLATES, "G": item("minecraft:glass_pane"), "P": item("create:fluid_pipe"), "M": CHEMICAL,
            "R": item("minecraft:redstone_lamp")}),
        # Interim: Glassblowing (X7) may replace it. Two panes make four tubes.
        "glass_tube": shaped("glass_tube", ["G", "G"], {"G": item("minecraft:glass_pane")}, 4),
        "krypton_glass_pane": shaped("krypton_glass_pane", ["###", "###"], {"#": item(mod("krypton_glass"))}, 16, "building"),
    }
    for key, recipe in out.items():
        write_json(MODID_DATA / ("recipe/crafting/fluids2/x3/%s.json" % key), recipe)


# ---- Tags and lang ---------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in DEWARS + ["xenon_floodlight"]])
    write_json(MODID_DATA / "tags/block/neon_tubes.json", {"values": [mod("neon_tube_" + t) for t in TUBES]})
    write_json(MODID_DATA / "tags/item/neon_tubes.json", {"values": [mod("neon_tube_" + t) for t in TUBES]})


def lang_entries():
    L = {}
    names = {"cryo_dewar": "Cryo Dewar", "compressed_cryo_dewar": "Compressed Cryo Dewar", "xenon_floodlight": "Xenon Floodlight",
             "krypton_glass": "Krypton Glass", "krypton_glass_pane": "Krypton Glass Pane"}
    for k, v in names.items():
        L["block.%s.%s" % (MOD, k)] = v
    L["item.%s.glass_tube" % MOD] = "Glass Tube"
    for t in TUBES:
        L["block.%s.neon_tube_%s" % (MOD, t)] = "%s Neon Tube" % title(t)

    def tip(b, summary, *pairs):
        k = "block.%s.%s.tooltip." % (MOD, b)
        L[k + "summary"] = summary
        for n, (cond, beh) in enumerate(pairs, 1):
            L[k + "condition%d" % n] = cond
            L[k + "behaviour%d" % n] = beh

    tip("cryo_dewar", "A steel vacuum flask for _gases and cryogenic liquids_. Build a _3x3_ footprint up to _4 high_ and it joins into one vessel.",
        ("Joined", "Each block adds _32000 mB_ of one fluid. Warm liquids are refused. Pipes work on any block, a comparator reads the fill."),
        ("Wrenched on top or bottom", "Splits the dewar up again."))
    tip("compressed_cryo_dewar", "A Cryo Dewar with _4x the capacity_: _128000 mB_ per block. Joins only with its own kind.",
        ("Joined", "Up to 3x3 wide and 4 high, one fluid, a Display Link shows the fill."))
    tip("xenon_floodlight", "A floodlight that burns _Xenon_ while it has a redstone signal.",
        ("When powered and filled", "burns _1 mB_ of Xenon per second, gives light _15_ and shines a visible beam _12 blocks_ long."),
        ("When out of Xenon", "goes dark. The 4000 mB tank is filled by pipe from any side."))
    for t in TUBES:
        tip("neon_tube_" + t, "A thin glowing tube that connects like a pipe. Light _12_, no collision.")
    tip("krypton_glass", "Insulated decorative glass with a faint teal tint.")
    L["createevenmorerecipes.dewar.size"] = "Size: %s x %s x %s"
    L["createevenmorerecipes.dewar.tank"] = "%s / %s mB"
    L["createevenmorerecipes.dewar.empty"] = "Empty"
    L["createevenmorerecipes.floodlight.tank"] = "%s / %s mB Xenon"
    d = "createevenmorerecipes.display_source.cryo_dewar"
    L[d] = "Cryo Dewar"
    L[d + ".mode"] = "Show"
    L[d + ".mode.both"] = "Amount and percentage"
    L[d + ".mode.percent"] = "Fill percentage"
    L[d + ".mode.amount"] = "Fluid amount"
    L[d + ".both"] = "%1$s / %2$s mB (%3$s%%)"
    L[d + ".percent"] = "%s%%"
    L[d + ".amount"] = "%1$s / %2$s mB"
    info = "createevenmorerecipes.info.fluids2."
    L[info + "cryo_dewar"] = ("Build a 1x1 up to 3x3 footprint of Cryo Dewars, up to 4 high, and the blocks join into one vessel. Every "
                              "block holds 32,000 mB (Compressed: 128,000 mB) of a single gas or cryogenic liquid such as Liquid "
                              "Helium; warm liquids are refused. Pipes work on any block, a comparator reads the fill and a Display "
                              "Link shows it. Wrench the top or bottom to split it. The two tiers never join.")
    L[info + "xenon_floodlight"] = ("Fill it with Xenon (4000 mB, any side) and give it a redstone signal: it burns 1 mB per second, "
                                    "gives light 15 and shows a beam 12 blocks long (a visual only, it places no light blocks). "
                                    "Wrench to turn it.")
    L[info + "neon_tubes"] = ("Thin glowing tubes in the 16 dye colours plus Krypton and Xenon, light 12, no collision. They connect "
                              "to each other and to any block face, like pipes.")
    L[info + "krypton_glass"] = ("Krypton Glass is decorative glass with a teal tint; the Glass Tube is the body of a Neon Tube. "
                                 "Both are glassblown from Glass with Krypton or gas.")
    return L


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in lang_entries().items():
        data.setdefault(k, v)
    write_json(LANG, data)


def main():
    textures()
    models()
    recipes()
    tags()
    lang()
    print("X3 Gases: %d neon tubes, 2 dewars, floodlight, krypton glass + pane, glass tube" % len(TUBES))


if __name__ == "__main__":
    main()
