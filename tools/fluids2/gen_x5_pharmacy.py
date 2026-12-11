#!/usr/bin/env python3
"""Fluid Expansion II X5, Line 11 Pharmacy: the Pharmacy Reactor line (Reactor, Compressed, Parallel and Routed rows) and the
five medical items. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x5_pharmacy.py

Writes (deterministic, a rerun leaves git status clean): textures, models (children of the X1a Kettle model), blockstates,
item models, loot tables, crafting recipes (recipe/crafting/fluids2/), the `compounding` recipes
(recipe/compounding/fluids2/), the mineable/pickaxe and create:non_movable appends, and the lang block (appended, keys that
are missing).
"""

import x5_common as c
from x5_common import (CHEMICAL, PLATES_STEEL, STEEL_CASING, STEEL_SHEET, TEXDIR, THERMAL, asset, child_model, fluid_in,
                       fluid_out, item, item_out, mod, recolour, save_texture, shaped, write_model)

MASTERS = ["parallel_pharmacy_reactor", "routed_pharmacy_reactor"]
LANES = [m + "_lane" for m in MASTERS]
REACTORS = ["pharmacy_reactor", "compressed_pharmacy_reactor"]
BLOCKS = REACTORS + MASTERS
MEDICAL = ["bandage", "antidote_vial", "stim_shot", "tonic_flask", "medkit"]


def textures():
    from PIL import Image
    steel = Image.open(c.TEXTURES / "block/steel_casing.png").convert("RGBA")
    save_texture("%s/pharmacy_body" % TEXDIR, recolour(steel, c.WHITE))
    save_texture("%s/pharmacy_inside" % TEXDIR, recolour(steel, c.DARK))
    save_texture("%s/compressed_pharmacy_body" % TEXDIR, recolour(steel, c.TEAL))
    save_texture("%s/pharmacy_band_parallel" % TEXDIR, recolour(steel, c.GREEN))
    save_texture("%s/pharmacy_band_routed" % TEXDIR, recolour(steel, c.VIOLET))

    red, white, glass = (190, 40, 44), (236, 238, 240), (170, 215, 230)
    img = c.new_icon()  # Bandage: a rolled strip with a red cross
    c.rect(img, 2, 5, 13, 11, white)
    c.rect(img, 2, 5, 13, 5, (206, 208, 212))
    c.rect(img, 2, 11, 13, 11, (206, 208, 212))
    c.rect(img, 7, 6, 8, 10, red)
    c.rect(img, 6, 7, 9, 9, red)
    c.save_item("bandage", img)
    img = c.new_icon()  # Antidote Vial: a small bottle of green liquid
    c.rect(img, 6, 1, 9, 3, (140, 110, 70))
    c.rect(img, 7, 4, 8, 5, glass)
    c.rect(img, 4, 6, 11, 14, glass)
    c.rect(img, 5, 8, 10, 13, (120, 210, 90))
    c.dots(img, [(6, 8), (6, 9)], (200, 250, 180))
    c.save_item("antidote_vial", img)
    img = c.new_icon()  # Stim Shot: an autoinjector, orange plunger
    c.rect(img, 3, 6, 11, 9, (200, 204, 210))
    c.rect(img, 3, 6, 11, 6, (236, 238, 240))
    c.rect(img, 4, 7, 8, 8, (240, 150, 70))
    c.rect(img, 11, 7, 14, 8, (150, 154, 162))
    c.dots(img, [(15, 7)], (236, 238, 240))
    c.rect(img, 1, 5, 2, 10, (190, 40, 44))
    c.save_item("stim_shot", img)
    img = c.new_icon()  # Tonic Flask: a round flask of cyan liquid
    c.rect(img, 6, 1, 9, 3, (140, 110, 70))
    c.rect(img, 7, 4, 8, 6, glass)
    c.rect(img, 4, 7, 11, 13, glass)
    c.rect(img, 5, 6, 10, 14, glass)
    c.rect(img, 5, 9, 10, 13, (90, 210, 224))
    c.dots(img, [(6, 9), (6, 10)], (200, 250, 255))
    c.save_item("tonic_flask", img)
    img = c.new_icon()  # Medkit: white box with a red cross and a handle
    c.rect(img, 6, 1, 9, 2, (90, 94, 100))
    c.rect(img, 2, 3, 13, 13, white)
    c.rect(img, 2, 3, 13, 3, (206, 208, 212))
    c.rect(img, 2, 13, 13, 13, (150, 154, 162))
    c.rect(img, 7, 5, 8, 11, red)
    c.rect(img, 5, 7, 10, 9, red)
    c.save_item("medkit", img)


def models():
    kettle = mod("block/fluids2/brewing_kettle")
    body = mod("%s/pharmacy_body" % TEXDIR)
    inside = mod("%s/pharmacy_inside" % TEXDIR)
    write_model("block/fluids2/pharmacy_reactor", child_model(kettle, {
        "body": body, "particle": body, "inside": inside, "rim": STEEL_SHEET, "band": STEEL_SHEET}))
    cbody = mod("%s/compressed_pharmacy_body" % TEXDIR)
    write_model("block/fluids2/compressed_pharmacy_reactor", child_model(kettle, {
        "body": cbody, "particle": cbody, "inside": inside, "rim": STEEL_SHEET, "band": STEEL_SHEET}))
    for tier in ("parallel", "routed"):
        band = mod("%s/pharmacy_band_%s" % (TEXDIR, tier))
        write_model("block/fluids2/%s_pharmacy_reactor" % tier, child_model(kettle, {
            "body": body, "particle": body, "inside": inside, "band": band, "rim": band}))


def blockstates():
    for b in BLOCKS:
        model = mod("block/fluids2/%s" % b)
        if b in MASTERS:
            states = {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}
        else:
            states = {"": {"model": model}}
        asset("blockstates/%s.json" % b, {"variants": states})
        asset("models/item/%s.json" % b, {"parent": model})
        c.write_loot(b)
    for lane in LANES:
        model = mod("block/fluids2/%s" % lane[:-len("_lane")])
        states = {}
        for axis, extra in (("x", {}), ("z", {"y": 90})):
            for positive in ("true", "false"):
                states["axis=%s,positive=%s" % (axis, positive)] = {"model": model, **extra}
        asset("blockstates/%s.json" % lane, {"variants": states})


def crafting():
    steel_gear = c.tag("createevenmorerecipes:gated/gears/steel")
    steel_bolt = c.tag("createevenmorerecipes:gated/bolts/steel")
    c.write_crafting({
        "pharmacy_reactor": shaped("pharmacy_reactor", ["SMS", "TXT", "S S"], {
            "S": PLATES_STEEL, "M": CHEMICAL, "T": item("create:fluid_pipe"), "X": item("minecraft:brewing_stand")}),
        "compressed_pharmacy_reactor": shaped("compressed_pharmacy_reactor", ["GMG", "SXS", "BSB"], {
            "G": steel_gear, "M": THERMAL, "S": item(mod("steel_sheet_block")), "X": item(mod("pharmacy_reactor")),
            "B": steel_bolt}),
        "parallel_pharmacy_reactor": shaped("parallel_pharmacy_reactor", ["HHH", "SMS", " C "], {
            "H": item(mod("pharmacy_reactor")), "M": item(mod("parallel_mechanism")), "S": PLATES_STEEL,
            "C": item(mod("steel_casing"))}),
        "routed_pharmacy_reactor": c.shapeless("routed_pharmacy_reactor", [
            item(mod("parallel_pharmacy_reactor")), item(mod("logistics_node")), item(mod("logistics_mechanism"))]),
    })


SALINE = fluid_in(mod("saline_solution"), 250)
HONEY = fluid_in("create:honey", 250)
BOTTLE = item("minecraft:glass_bottle")

# name, processing_time (ticks at full speed), ingredients, results
COMPOUNDING = [
    ("anesthetic", 300, [fluid_in(mod("diethyl_ether"), 250), SALINE], [fluid_out("anesthetic", 500)]),
    ("healing_salve", 400, [fluid_in(mod("plant_oil"), 250), HONEY, item("minecraft:glistering_melon_slice")],
     [fluid_out("healing_salve", 500)]),
    ("antidote", 300, [item("minecraft:charcoal"), SALINE, fluid_in("minecraft:milk", 250)], [fluid_out("antidote", 500)]),
    ("stimulant", 400, [fluid_in(mod("coffee"), 250), fluid_in(mod("ammonia"), 250),
                        item("minecraft:glistering_melon_slice")], [fluid_out("stimulant", 500)]),
    ("tonic", 400, [fluid_in(mod("mineral_water"), 250), HONEY, fluid_in(mod("antidote"), 250)], [fluid_out("tonic", 500)]),
    ("bandage", 100, [fluid_in(mod("antiseptic"), 50), item(mod("canvas"))], [item_out(mod("bandage"))]),
    ("antidote_vial", 100, [fluid_in(mod("antidote"), 100), BOTTLE], [item_out(mod("antidote_vial"))]),
    ("stim_shot", 100, [fluid_in(mod("stimulant"), 100), BOTTLE], [item_out(mod("stim_shot"))]),
    ("tonic_flask", 100, [fluid_in(mod("tonic"), 100), BOTTLE], [item_out(mod("tonic_flask"))]),
    ("medkit", 300, [item(mod("bandage")), item(mod("bandage")), item(mod("antidote_vial")), item(mod("stim_shot")),
                     fluid_in(mod("healing_salve"), 100)], [item_out(mod("medkit"))]),
]


def machine_recipes():
    c.write_recipes("compounding", "compounding", COMPOUNDING)


def tags():
    c.append_pickaxe(BLOCKS + LANES)
    c.append_non_movable(REACTORS)


def lang_entries():
    L = c.Lang()
    L.block("pharmacy_reactor", "Pharmacy Reactor")
    L.block("compressed_pharmacy_reactor", "Compressed Pharmacy Reactor")
    L.block("parallel_pharmacy_reactor", "Parallel Pharmacy Reactor")
    L.block("parallel_pharmacy_reactor_lane", "Parallel Pharmacy Reactor")
    L.block("routed_pharmacy_reactor", "Routed Pharmacy Reactor")
    L.block("routed_pharmacy_reactor_lane", "Routed Pharmacy Reactor")
    L.item("bandage", "Bandage")
    L.item("antidote_vial", "Antidote Vial")
    L.item("stim_shot", "Stim Shot")
    L.item("tonic_flask", "Tonic Flask")
    L.item("medkit", "Medkit")
    L.tip("block", "pharmacy_reactor",
          "A steel reactor that compounds medicines: two fluids and up to 4 items in, a fluid or items out. It needs no heat.",
          ("When powered from the top", "Runs at _16 RPM_ or more (8 SU per RPM); a recipe takes 15 s at 64 RPM."))
    L.tip("block", "compressed_pharmacy_reactor",
          "A Pharmacy Reactor that compounds 4 times as fast, with 16 bucket tanks and 8 output slots.",
          ("When powered from the top", "Runs at _16 RPM_ or more."))
    L.tip("block", "parallel_pharmacy_reactor",
          "A row of three Pharmacy Reactors: place the master and it grows two lanes beside it.",
          ("When powered from the top", "Runs at _16 RPM_ or more; the three lanes share the master's shaft."))
    L.tip("block", "routed_pharmacy_reactor",
          "A Parallel Pharmacy Reactor whose lanes can each be routed to a different recipe.",
          ("When powered from the top", "Runs at _16 RPM_ or more."))
    L.tip("item", "bandage", "A quick dressing: Regeneration II for 7.5 s (3 hearts), and cures Slowness.",
          ("When used", "Takes 1.6 s to apply."))
    L.tip("item", "antidote_vial", "Cures Poison, Wither, Nausea and Hunger. Leaves a Glass Bottle.",
          ("When used", "Takes 1.6 s to drink."))
    L.tip("item", "stim_shot", "Speed II for 20 s and Regeneration I for 10 s, then a 10 s Weakness crash.",
          ("When used", "Takes 0.8 s. The crash comes once the Speed has run out."))
    L.tip("item", "tonic_flask", "Absorption I and Regeneration I for 30 s. Leaves a Glass Bottle.",
          ("When used", "Takes 1.6 s to drink."))
    L.tip("item", "medkit", "Six uses: Regeneration IV for 5 s (8 hearts) and cures Poison, Wither, Nausea, Hunger and Slowness.",
          ("When used", "Takes 3 s to apply."))
    L["createevenmorerecipes.recipe.compounding"] = "Compounding"
    L.info("pharmacy_reactor", "Compounds medicines without heat: Anesthetic, Healing Salve, Antidote, Stimulant and Tonic "
                               "from fluids, and the five medical items from those. 16 RPM, 8 SU per RPM, 15 s by default.")
    L.info("compressed_pharmacy_reactor", "A Pharmacy Reactor with 4 times the speed, 16 bucket tanks and 8 output slots.")
    L.info("parallel_pharmacy_reactor", "Three Pharmacy Reactors in a row on one shaft (3x the stress).")
    L.info("routed_pharmacy_reactor", "A Parallel Pharmacy Reactor with routable lanes (1.5x more stress).")
    L.info("bandage", "Antiseptic 50 mB + Canvas in a Pharmacy Reactor. Regeneration II for 7.5 s and cures Slowness.")
    L.info("antidote_vial", "Antidote 100 mB + Glass Bottle. Cures Poison, Wither, Nausea and Hunger.")
    L.info("stim_shot", "Stimulant 100 mB + Glass Bottle. Speed II 20 s, Regeneration I 10 s, then Weakness for 10 s.")
    L.info("tonic_flask", "Tonic 100 mB + Glass Bottle. Absorption I and Regeneration I for 30 s.")
    L.info("medkit", "2 Bandages, an Antidote Vial, a Stim Shot and 100 mB Healing Salve. Six uses of Regeneration IV for 5 s "
                     "that also cure the usual ailments.")
    return L


def main():
    textures()
    models()
    blockstates()
    crafting()
    machine_recipes()
    tags()
    c.write_lang(lang_entries())
    print("Pharmacy X5: %d blocks, %d lanes, %d medical items, %d compounding recipes"
          % (len(BLOCKS), len(LANES), len(MEDICAL), len(COMPOUNDING)))


if __name__ == "__main__":
    main()
