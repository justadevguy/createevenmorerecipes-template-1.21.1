#!/usr/bin/env python3
"""Generates Industrial Logistics chat 4's assets and data (never hand-edit them): the three Gravity Rollers, the Freight Lift,
the three Racking Bays, the Picking Display and the Cross-Dock Gate, their recipes and the `factory_floor` advancement.

Usage (from the repo root, needs Pillow):

    python3 tools/indlog/gen_indlog_chat4.py

Writes, under `textures/block/indlog/`, `models/block/indlog/`, blockstates, item models and loot tables: for each Gravity Roller
a top (roller bars), a side and a stepped four-step ramp model; for the Freight Lift side / door / two tops (arrow up and down) and
eight blockstate variants; for each Racking Bay side and top; for the Picking Display a screen (off / on) and a thin panel;
for the Cross-Dock Gate front / back / side / top. Also `recipe/crafting/indlog/<id>.json` and
`advancement/kinetic/factory_floor.json`. Deterministic, so a rerun leaves `git status` clean. Lang keys are not written
here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "logistics2"))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, loot, save, write_json)  # noqa: E402

BLOCK_TEX = ASSETS / "textures/block/indlog"
MODELS = ASSETS / "models/block/indlog"

CAST = ((72, 74, 80, 255), (112, 116, 124, 255), (38, 40, 44, 255))
STEEL = ((92, 98, 108, 255), (138, 146, 158, 255), (58, 62, 70, 255))
BLAZE = ((152, 86, 42, 255), (238, 152, 62, 255), (84, 40, 22, 255))
TITAN = ((150, 156, 168, 255), (204, 212, 226, 255), (96, 102, 116, 255))

ROLLERS = {"gravity_roller": CAST, "steel_gravity_roller": STEEL, "blazesteel_gravity_roller": BLAZE}
STEPS = [16, 12, 8, 4]  # tops in px, back (z = 16) to front


def lg(name):
    return "%s:%s" % (MOD, name)


def tex(name):
    return "%s:block/indlog/%s" % (MOD, name)


def plain(pal, rivets=True):
    base, light, dark = pal
    img = Image.new("RGBA", (16, 16), base)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=dark)
    d.line([(1, 1), (14, 1)], fill=light)
    d.line([(1, 1), (1, 14)], fill=light)
    if rivets:
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            img.putpixel((x, y), dark)
    return img


def face(texture, uv=None):
    out = {"texture": "#" + texture}
    if uv:
        out["uv"] = list(uv)
    return out


def y_variants(model, prefix=""):
    """Blockstate variants for facing north / east / south / west: north is y = 0 (the model's front is north)."""
    out = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        entry = {"model": model}
        if y:
            entry["y"] = y
        out[prefix + "facing=" + facing] = entry
    return out


# --- Gravity Rollers ---

def roller_top(pal):
    base, light, dark = pal
    img = Image.new("RGBA", (16, 16), base)
    px = img.load()
    for y in range(16):
        shade = (light, base, base, dark)[y % 4]
        for x in range(16):
            px[x, y] = shade
    for y in range(0, 16, 4):
        px[0, y + 1] = px[15, y + 1] = dark
    return img


def gen_rollers():
    for name, pal in ROLLERS.items():
        save(roller_top(pal), BLOCK_TEX / (name + "_top.png"))
        save(plain(pal), BLOCK_TEX / (name + "_side.png"))
        elements = []
        for i, top in enumerate(STEPS):
            z0, z1 = 16 - (i + 1) * 4, 16 - i * 4
            faces = {"north": face("side", (0, 16 - top, 16, 16)), "up": face("top"),
                     "east": face("side", (z0, 16 - top, z1, 16)), "west": face("side", (z0, 16 - top, z1, 16))}
            if i == 0:
                faces["south"] = face("side", (0, 16 - top, 16, 16))
            faces["down"] = face("side")
            elements.append({"from": [0, 0, z0], "to": [16, top, z1], "faces": faces})
        write_json(MODELS / (name + ".json"), {"parent": "minecraft:block/block", "textures": {
            "particle": tex(name + "_side"), "side": tex(name + "_side"), "top": tex(name + "_top")}, "elements": elements})
        write_json(ASSETS / "blockstates" / (name + ".json"), {"variants": y_variants(tex_model(name))})
        write_json(ASSETS / "models/item" / (name + ".json"), {"parent": tex_model(name)})
        loot(name)


def tex_model(name):
    return "%s:block/indlog/%s" % (MOD, name)


# --- Freight Lift ---

def lift_door(pal):
    base, light, dark = pal
    img = plain(pal, rivets=False)
    d = ImageDraw.Draw(img)
    d.rectangle([3, 2, 12, 15], fill=(26, 28, 34, 255), outline=dark)
    d.line([(8, 2), (8, 15)], fill=dark)
    for y in range(3, 15, 3):
        d.line([(4, y), (7, y)], fill=(60, 64, 74, 255))
        d.line([(9, y), (11, y)], fill=(60, 64, 74, 255))
    for x in range(1, 15, 4):
        d.rectangle([x, 0, x + 1, 1], fill=(236, 190, 40, 255))
    return img


def lift_top(pal, up):
    img = plain(pal)
    d = ImageDraw.Draw(img)
    accent = (236, 190, 40, 255)
    d.ellipse([5, 5, 10, 10], fill=(38, 40, 46, 255))
    tip = [(8, 1), (5, 5), (11, 5)] if up else [(8, 14), (5, 10), (11, 10)]
    d.polygon(tip, fill=accent)
    return img


def gen_lift():
    pal = BLAZE
    save(plain(pal), BLOCK_TEX / "freight_lift_side.png")
    save(lift_door(pal), BLOCK_TEX / "freight_lift_door.png")
    save(lift_top(pal, True), BLOCK_TEX / "freight_lift_top_up.png")
    save(lift_top(pal, False), BLOCK_TEX / "freight_lift_top_down.png")

    def body(top):
        f = face
        return {"parent": "minecraft:block/block", "textures": {
            "particle": tex("freight_lift_side"), "side": tex("freight_lift_side"), "door": tex("freight_lift_door"),
            "top": tex(top)},
            "elements": [{"from": [1, 2, 1], "to": [15, 14, 15], "faces": {
                "north": f("door", (1, 2, 15, 14)), "south": f("side", (1, 2, 15, 14)), "east": f("side", (1, 2, 15, 14)),
                "west": f("side", (1, 2, 15, 14)), "up": f("top", (1, 1, 15, 15)), "down": f("top", (1, 1, 15, 15))}}]}
    write_json(MODELS / "freight_lift_up.json", body("freight_lift_top_up"))
    write_json(MODELS / "freight_lift_down.json", body("freight_lift_top_down"))
    variants = {}
    for down in ("false", "true"):
        model = tex_model("freight_lift_down" if down == "true" else "freight_lift_up")
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            entry = {"model": model}
            if y:
                entry["y"] = y
            variants["facing=%s,sends_down=%s" % (facing, down)] = entry
    write_json(ASSETS / "blockstates/freight_lift.json", {"variants": variants})
    write_json(ASSETS / "models/item/freight_lift.json", {"parent": tex_model("freight_lift_up")})
    loot("freight_lift")


# --- Racking Bays ---

BAYS = {"racking_bay": (STEEL, (64, 160, 232)), "heavy_racking_bay": (TITAN, (120, 200, 96)),
        "compressed_racking_bay": (BLAZE, (255, 214, 120))}


def bay_side(pal, accent):
    img = plain(pal)
    d = ImageDraw.Draw(img)
    base, light, dark = pal
    for top in (2, 9):
        d.rectangle([2, top, 13, top + 4], fill=dark)
        for x in (3, 6, 9, 12):
            d.rectangle([x, top + 1, x + 1, top + 3], fill=accent + (255,))
        d.line([(2, top + 5), (13, top + 5)], fill=light)
    return img


def bay_top(pal, accent):
    img = plain(pal)
    d = ImageDraw.Draw(img)
    base, light, dark = pal
    for x in (4, 8, 12):
        d.line([(x, 2), (x, 13)], fill=dark)
    d.rectangle([6, 6, 9, 9], outline=accent + (255,))
    return img


def gen_bays():
    for name, (pal, accent) in BAYS.items():
        save(bay_side(pal, accent), BLOCK_TEX / (name + "_side.png"))
        save(bay_top(pal, accent), BLOCK_TEX / (name + "_top.png"))
        write_json(MODELS / (name + ".json"), {"parent": "minecraft:block/cube", "textures": {
            "particle": tex(name + "_side"), "north": tex(name + "_side"), "south": tex(name + "_side"),
            "east": tex(name + "_side"), "west": tex(name + "_side"), "up": tex(name + "_top"), "down": tex(name + "_top")}})
        write_json(ASSETS / "blockstates" / (name + ".json"), {"variants": {"": {"model": tex_model(name)}}})
        write_json(ASSETS / "models/item" / (name + ".json"), {"parent": tex_model(name)})
        loot(name)


# --- Picking Display ---

def screen(on):
    img = Image.new("RGBA", (16, 16), (22, 30, 28, 255))
    d = ImageDraw.Draw(img)
    border = (80, 230, 110, 255) if on else (110, 120, 124, 255)
    d.rectangle([0, 0, 15, 15], outline=(52, 56, 62, 255))
    d.rectangle([1, 1, 14, 14], outline=border)
    for y in (3, 6, 9, 12):
        d.line([(3, y), (4, y)], fill=border)
        d.line([(6, y), (12, y)], fill=(40, 52, 48, 255))
    return img


def gen_display():
    save(screen(False), BLOCK_TEX / "picking_display_screen.png")
    save(screen(True), BLOCK_TEX / "picking_display_screen_on.png")
    save(plain(STEEL), BLOCK_TEX / "picking_display_side.png")
    for suffix, screen_tex in (("", "picking_display_screen"), ("_on", "picking_display_screen_on")):
        f = face
        write_json(MODELS / ("picking_display%s.json" % suffix), {"parent": "minecraft:block/block", "textures": {
            "particle": tex("picking_display_side"), "side": tex("picking_display_side"), "screen": tex(screen_tex)},
            "elements": [{"from": [0, 0, 13], "to": [16, 16, 16], "faces": {
                "north": f("screen", (0, 0, 16, 16)), "south": f("side", (0, 0, 16, 16)), "east": f("side", (13, 0, 16, 16)),
                "west": f("side", (13, 0, 16, 16)), "up": f("side", (0, 13, 16, 16)), "down": f("side", (0, 13, 16, 16))}}]})
    variants = {}
    for powered in ("false", "true"):
        model = tex_model("picking_display_on" if powered == "true" else "picking_display")
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            entry = {"model": model}
            if y:
                entry["y"] = y
            variants["facing=%s,powered=%s" % (facing, powered)] = entry
    write_json(ASSETS / "blockstates/picking_display.json", {"variants": variants})
    write_json(ASSETS / "models/item/picking_display.json", {"parent": tex_model("picking_display")})
    loot("picking_display")


# --- Cross-Dock Gate ---

def gate_arrow(pal, direction):
    """A plate with an arrow: 'up' = forward (out the front), 'in' = coming in, 'split' = a Y."""
    img = plain(pal)
    d = ImageDraw.Draw(img)
    accent = (96, 190, 255, 255)
    if direction == "front":
        d.rectangle([7, 7, 8, 14], fill=accent)
        d.polygon([(7.5, 1), (3, 7), (12, 7)], fill=accent)
    elif direction == "back":
        d.rectangle([7, 2, 8, 9], fill=accent)
        d.polygon([(7.5, 14), (3, 8), (12, 8)], fill=accent)
    elif direction == "side":
        d.line([(3, 8), (12, 8)], fill=accent)
        d.polygon([(14, 8), (10, 4), (10, 12)], fill=accent)
    else:  # top: a Y, stem from the bottom (back) splitting to the front and both sides
        d.line([(8, 14), (8, 8)], fill=accent)
        d.line([(8, 8), (8, 2)], fill=accent)
        d.line([(8, 8), (2, 8)], fill=accent)
        d.line([(8, 8), (14, 8)], fill=accent)
    return img


def gen_gate():
    pal = STEEL
    for name in ("front", "back", "side", "top"):
        save(gate_arrow(pal, name), BLOCK_TEX / ("cross_dock_gate_%s.png" % name))
    save(plain(pal), BLOCK_TEX / "cross_dock_gate_bottom.png")
    t = {k: tex("cross_dock_gate_" + k) for k in ("front", "back", "side", "top", "bottom")}
    write_json(MODELS / "cross_dock_gate.json", {"parent": "minecraft:block/cube", "textures": {
        "particle": t["side"], "north": t["front"], "south": t["back"], "east": t["side"], "west": t["side"],
        "up": t["top"], "down": t["bottom"]}})
    write_json(ASSETS / "blockstates/cross_dock_gate.json", {"variants": y_variants(tex_model("cross_dock_gate"))})
    write_json(ASSETS / "models/item/cross_dock_gate.json", {"parent": tex_model("cross_dock_gate")})
    loot("cross_dock_gate")


# --- recipes and advancement ---

def gated(t):
    return {"tag": "createevenmorerecipes:gated/plates/" + t}


def shaped(pattern, key, result, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": lg(result)}}


def shapeless(ingredients, result, count=1):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
            "result": {"count": count, "id": lg(result)}}


RECIPES = {
    # Two flat Roller Conveyors (made of gated Cast Iron plates) and one more plate.
    "gravity_roller": shapeless([item(lg("roller_conveyor")), item(lg("roller_conveyor")), gated("cast_iron")], "gravity_roller", 2),
    "steel_gravity_roller": shapeless([item(lg("gravity_roller")), item(lg("gravity_roller")), gated("steel"), gated("steel")],
                                      "steel_gravity_roller", 2),
    "blazesteel_gravity_roller": shapeless([item(lg("steel_gravity_roller")), item(lg("steel_gravity_roller")),
                                            gated("blazesteel"), gated("blazesteel")], "blazesteel_gravity_roller", 2),
    "freight_lift": shaped(["PSP", "PNP", "PEP"], {"P": gated("blazesteel"), "S": item("create:shaft"),
                                                    "N": item(lg("network_mechanism")), "E": item(lg("bucket_elevator"))},
                           "freight_lift"),
    "racking_bay": shaped(["PVP", "VMV", "PPP"], {"P": gated("steel"), "V": item("create:item_vault"),
                                                    "M": item(lg("thermal_mechanism"))}, "racking_bay"),
    "heavy_racking_bay": shaped(["TTT", "BNB", "TTT"], {"T": gated("titanium"), "B": item(lg("racking_bay")),
                                                         "N": item(lg("network_mechanism"))}, "heavy_racking_bay"),
    "compressed_racking_bay": shaped(["PPP", "BNB", "PPP"], {"P": gated("blazesteel"), "B": item(lg("heavy_racking_bay")),
                                                              "N": item(lg("network_mechanism"))}, "compressed_racking_bay"),
    "picking_display": shaped(["PGP", "DNO", "PPP"], {"P": gated("steel"), "G": item("minecraft:glass_pane"),
                                                      "D": item("create:display_link"), "N": item(lg("network_mechanism")),
                                                      "O": item(lg("order_slip"))}, "picking_display"),
    "cross_dock_gate": shaped(["PFP", "FNF", "PPP"], {"P": gated("steel"), "F": item("create:brass_funnel"),
                                                     "N": item(lg("network_mechanism"))}, "cross_dock_gate"),
}


def advancement():
    items = list(RECIPES)
    write_json(DATA / "advancement/kinetic/factory_floor.json", {
        "display": {
            "icon": {"id": lg("racking_bay")},
            "title": {"translate": "advancements.%s.kinetic.factory_floor.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.factory_floor.description" % MOD},
            "frame": "goal", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/bulk_logistics"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    gen_rollers()
    gen_lift()
    gen_bays()
    gen_display()
    gen_gate()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/indlog" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Industrial Logistics chat 4 assets and data.")


if __name__ == "__main__":
    main()
