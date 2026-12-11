#!/usr/bin/env python3
"""Fluid Expansion II X5, Line 10 Nether and End Alchemy (Soul Still, Soul Oil Lantern) and Line 12 Mining (Mending Bath,
Charge Loader, Blasting Charge, the fracking info). Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x5_nether_mining.py

Writes (deterministic, a rerun leaves git status clean): textures (block/fluids2/{soul_still,compressed_soul_still,
charge_loader,mending_bath}_*.png, lantern and charge textures, item textures), models (children of the X1a Kettle and the
Dip Tank models; lantern and charge boxes), blockstates, item models, loot tables, crafting recipes
(recipe/crafting/fluids2/), the `soul_distilling` and `charge_loading` recipes (recipe/<type>/fluids2/), the
`charge_immune` block tag, mineable/pickaxe and create:non_movable appends, and the lang block (appended, keys that are
missing).
"""

import x5_common as c
from x5_common import (CAST_SHEET, CHEMICAL, MOD, PLATES_CAST, PLATES_STEEL, STEEL_CASING, STEEL_SHEET, TEXDIR, THERMAL,
                       asset, child_model, fluid_in, fluid_out, item, item_out, mod, recolour, save_texture, shaped,
                       write_model)

MACHINES = ["soul_still", "compressed_soul_still", "charge_loader", "mending_bath"]
BLOCKS = MACHINES + ["soul_oil_lantern", "blasting_charge"]
XP = [(0.0, (30, 40, 10)), (0.5, (110, 150, 40)), (1.0, (200, 240, 120))]
SOUL = [(0.0, (6, 26, 30)), (0.5, (34, 110, 124)), (1.0, (120, 220, 226))]
SOUL_DEEP = [(0.0, (4, 14, 20)), (0.5, (20, 66, 88)), (1.0, (80, 150, 180))]
GREY = [(0.0, (20, 20, 24)), (0.5, (84, 86, 92)), (1.0, (170, 172, 180))]
MINE_TAGS = ["#minecraft:wither_immune", "minecraft:obsidian", "minecraft:crying_obsidian", "minecraft:respawn_anchor",
             "minecraft:spawner", "minecraft:trial_spawner", "minecraft:vault", "minecraft:reinforced_deepslate"]


def textures():
    from PIL import Image
    cast = Image.open(c.TEXTURES / "block/cast_iron_casing.png").convert("RGBA")
    steel = Image.open(c.TEXTURES / "block/steel_casing.png").convert("RGBA")
    save_texture("%s/soul_still_body" % TEXDIR, recolour(cast, SOUL))
    save_texture("%s/soul_still_inside" % TEXDIR, recolour(cast, SOUL_DEEP))
    save_texture("%s/compressed_soul_still_body" % TEXDIR, recolour(cast, SOUL_DEEP))
    save_texture("%s/charge_loader_body" % TEXDIR, recolour(steel, GREY))
    save_texture("%s/charge_loader_inside" % TEXDIR, recolour(steel, c.DARK))
    save_texture("%s/mending_bath_casing" % TEXDIR, recolour(steel, XP))

    # Soul Oil Lantern: iron frame, soul oil inside (lit: glowing wick)
    for name, glow in (("soul_oil_lantern", False), ("soul_oil_lantern_lit", True)):
        img = c.new_icon()
        c.rect(img, 0, 0, 15, 15, (52, 58, 64))
        c.rect(img, 2, 2, 13, 13, (14, 40, 48))
        c.rect(img, 3, 3, 12, 12, (30, 100, 114) if not glow else (120, 230, 240))
        if glow:
            c.rect(img, 6, 5, 9, 10, (230, 255, 255))
        else:
            c.rect(img, 7, 6, 8, 9, (60, 130, 140))
        c.rect(img, 7, 0, 8, 15, (52, 58, 64))
        save_texture("%s/%s" % (TEXDIR, name), img)

    # Blasting Charge: three red sticks with a band, and the fuse (lit: spark)
    img = c.new_icon()
    c.rect(img, 0, 0, 15, 15, (176, 42, 38))
    c.rect(img, 0, 6, 15, 9, (210, 190, 120))
    for x in (5, 10):
        c.rect(img, x, 0, x, 15, (120, 26, 24))
    save_texture("%s/blasting_charge" % TEXDIR, img)
    img = c.new_icon()
    c.rect(img, 0, 0, 15, 15, (150, 130, 90))
    save_texture("%s/blasting_charge_fuse" % TEXDIR, img)
    img = c.new_icon()
    c.rect(img, 0, 0, 15, 15, (255, 220, 90))
    c.rect(img, 4, 4, 11, 11, (255, 140, 40))
    save_texture("%s/blasting_charge_fuse_lit" % TEXDIR, img)

    # item icons of the two stand-alone blocks
    img = c.new_icon()
    c.rect(img, 4, 2, 11, 3, (52, 58, 64))
    c.rect(img, 3, 4, 12, 13, (52, 58, 64))
    c.rect(img, 4, 5, 11, 12, (40, 130, 144))
    c.rect(img, 7, 7, 8, 10, (200, 245, 250))
    c.rect(img, 5, 14, 10, 14, (52, 58, 64))
    c.dots(img, [(7, 0), (8, 0), (7, 1), (8, 1)], (52, 58, 64))
    c.save_item("soul_oil_lantern", img)
    img = c.new_icon()
    for x in (3, 7, 11):
        c.rect(img, x, 5, x + 2, 14, (176, 42, 38))
        c.rect(img, x, 5, x + 2, 6, (230, 120, 100))
    c.rect(img, 2, 9, 13, 10, (210, 190, 120))
    c.dots(img, [(7, 4), (8, 3), (8, 2), (9, 1)], (150, 130, 90))
    c.dots(img, [(9, 0)], (255, 200, 80))
    c.save_item("blasting_charge", img)


def models():
    kettle = mod("block/fluids2/brewing_kettle")
    body = mod("%s/soul_still_body" % TEXDIR)
    write_model("block/fluids2/soul_still", child_model(kettle, {
        "body": body, "particle": body, "inside": mod("%s/soul_still_inside" % TEXDIR),
        "rim": CAST_SHEET, "band": CAST_SHEET}))
    cbody = mod("%s/compressed_soul_still_body" % TEXDIR)
    write_model("block/fluids2/compressed_soul_still", child_model(kettle, {
        "body": cbody, "particle": cbody, "inside": mod("%s/soul_still_inside" % TEXDIR),
        "rim": CAST_SHEET, "band": CAST_SHEET}))
    lbody = mod("%s/charge_loader_body" % TEXDIR)
    write_model("block/fluids2/charge_loader", child_model(kettle, {
        "body": lbody, "particle": lbody, "inside": mod("%s/charge_loader_inside" % TEXDIR),
        "rim": STEEL_SHEET, "band": STEEL_SHEET}))
    casing = mod("%s/mending_bath_casing" % TEXDIR)
    write_model("block/fluids2/mending_bath", child_model(mod("block/dip_tank/block"), {
        "casing": casing, "tank": mod("block/steel_fluid_tank/fluid_tank"), "sheet": STEEL_SHEET, "particle": casing}))
    for name, tex in (("soul_oil_lantern", "soul_oil_lantern"), ("soul_oil_lantern_lit", "soul_oil_lantern_lit")):
        t = mod("%s/%s" % (TEXDIR, tex))
        write_model("block/fluids2/%s" % name, {
            "parent": "minecraft:block/block",
            "textures": {"lantern": t, "particle": t},
            "elements": [
                c.box([5, 0, 5], [11, 2, 11], "#lantern", name="base"),
                c.box([4, 2, 4], [12, 12, 12], "#lantern", name="glass"),
                c.box([5, 12, 5], [11, 14, 11], "#lantern", name="cap"),
                c.box([7, 14, 7], [9, 16, 9], "#lantern", name="ring"),
            ],
        })
    for name, fuse in (("blasting_charge", "blasting_charge_fuse"), ("blasting_charge_lit", "blasting_charge_fuse_lit")):
        write_model("block/fluids2/%s" % name, {
            "parent": "minecraft:block/block",
            "textures": {"charge": mod("%s/blasting_charge" % TEXDIR), "fuse": mod("%s/%s" % (TEXDIR, fuse)),
                         "particle": mod("%s/blasting_charge" % TEXDIR)},
            "elements": [
                c.box([4, 0, 4], [12, 8, 12], "#charge", name="sticks"),
                c.box([7, 8, 7], [9, 11, 9], "#fuse", name="fuse"),
            ],
        })


def blockstates():
    for b in MACHINES:
        if b == "mending_bath":
            asset("blockstates/mending_bath.json", {"variants": {
                "facing=north": {"model": mod("block/fluids2/mending_bath")},
                "facing=east": {"model": mod("block/fluids2/mending_bath"), "y": 90},
                "facing=south": {"model": mod("block/fluids2/mending_bath"), "y": 180},
                "facing=west": {"model": mod("block/fluids2/mending_bath"), "y": 270}}})
        else:
            asset("blockstates/%s.json" % b, {"variants": {"": {"model": mod("block/fluids2/%s" % b)}}})
        asset("models/item/%s.json" % b, {"parent": mod("block/fluids2/%s" % b)})
        c.write_loot(b)
    asset("blockstates/soul_oil_lantern.json", {"variants": {
        "lit=false": {"model": mod("block/fluids2/soul_oil_lantern")},
        "lit=true": {"model": mod("block/fluids2/soul_oil_lantern_lit")}}})
    c.write_loot("soul_oil_lantern")
    rotations = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 270},
                 "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
    variants = {}
    for facing, rot in rotations.items():
        for lit in ("false", "true"):
            model = mod("block/fluids2/blasting_charge" + ("_lit" if lit == "true" else ""))
            variants["facing=%s,lit=%s" % (facing, lit)] = {"model": model, **rot}
    asset("blockstates/blasting_charge.json", {"variants": variants})
    c.write_loot("blasting_charge")
    # the item models of the lantern and charge are the generated icons (c.save_item above)


def crafting():
    cast_gear = c.tag("createevenmorerecipes:gated/gears/cast_iron")
    cast_flange = c.tag("createevenmorerecipes:gated/flanges/cast_iron")
    c.write_crafting({
        "soul_still": shaped("soul_still", ["PTP", "SCS", "PXP"], {
            "P": PLATES_CAST, "T": THERMAL, "S": item("minecraft:soul_sand"), "C": item("minecraft:cauldron"),
            "X": item("create:fluid_pipe")}),
        "compressed_soul_still": shaped("compressed_soul_still", ["GMG", "SXS", "FSF"], {
            "G": cast_gear, "M": THERMAL, "S": item(mod("cast_iron_sheet_block")), "X": item(mod("soul_still")),
            "F": cast_flange}),
        "mending_bath": shaped("mending_bath", ["SMS", "TXT", "SSS"], {
            "S": PLATES_STEEL, "M": CHEMICAL, "T": item("create:fluid_pipe"), "X": item("minecraft:cauldron")}),
        "charge_loader": shaped("charge_loader", [" M ", "SCS", "STS"], {
            "S": PLATES_STEEL, "M": CHEMICAL, "C": item("minecraft:cauldron"), "T": item("create:fluid_pipe")}),
        "soul_oil_lantern": c.shapeless("soul_oil_lantern", [item("minecraft:soul_lantern"), item("create:fluid_pipe")]),
    })


# name, processing_time (ticks at full speed), ingredients, results
SOUL_DISTILLING = [
    ("soul_sand", 400, [item("minecraft:soul_sand")], [fluid_out("soul_oil", 250), item_out("minecraft:sand")]),
    ("soul_soil", 400, [item("minecraft:soul_soil")], [fluid_out("soul_oil", 250), item_out("minecraft:dirt")]),
    ("chorus_juice", 600, [fluid_in(mod("chorus_juice"), 1000)],
     [fluid_out("ender_vapor", 200), item_out("minecraft:popped_chorus_fruit")]),
]
CHARGE_LOADING = [
    ("blasting_charge", 200, [fluid_in(mod("anfo_emulsion"), 250), item("minecraft:paper"), item("minecraft:string")],
     [item_out(mod("blasting_charge"))]),
]


def machine_recipes():
    c.write_recipes("soul_distilling", "soul_distilling", SOUL_DISTILLING, heated=True)
    c.write_recipes("charge_loading", "charge_loading", CHARGE_LOADING)


def tags():
    c.append_pickaxe(BLOCKS)
    c.append_non_movable(MACHINES)
    c.write_json(c.MODID_DATA / "tags/block/charge_immune.json", {"replace": False, "values": MINE_TAGS})


def lang_entries():
    L = c.Lang()
    L.block("soul_still", "Soul Still")
    L.block("compressed_soul_still", "Compressed Soul Still")
    L.block("soul_oil_lantern", "Soul Oil Lantern")
    L.block("mending_bath", "Mending Bath")
    L.block("charge_loader", "Charge Loader")
    L.block("blasting_charge", "Blasting Charge")
    L.tip("block", "soul_still",
          "A cast iron still that distils the Nether: _Soul Sand_ or _Soul Soil_ into Soul Oil (and Sand or Dirt), "
          "_Chorus Juice_ into Ender Vapor.",
          ("When heated from below", "Needs _Heated_ or hotter; it needs no shaft. A recipe takes 20-30 s."))
    L.tip("block", "compressed_soul_still",
          "A Soul Still that distils 4 times as fast, with 16 bucket tanks and 8 output slots.",
          ("When heated from below", "Needs _Heated_ or hotter; it needs no shaft."))
    L.tip("block", "soul_oil_lantern",
          "A lantern that burns Soul Oil: light level 10, 1 mB every 10 s, holds 4000 mB.",
          ("When filled", "Fill it with a bucket, a Canister or a pipe. It goes dark when the tank is empty."))
    L.tip("block", "mending_bath",
          "A steel bath of Liquid Experience that repairs one damaged tool or armor piece at a time.",
          ("When an item is dropped in or inserted", "Repairs 100 durability per second for 5 mB per point. Needs no shaft."),
          ("When given an Experience Bottle or Nugget", "Adds 70 mB (bottle, leaves a Glass Bottle) or 30 mB (nugget) of "
                                                       "Liquid Experience."))
    L.tip("block", "charge_loader",
          "A steel loader that packs ANFO Emulsion, Paper and String into a Blasting Charge.",
          ("When powered from the top", "Runs at _16 RPM_ or more (8 SU per RPM); a recipe takes 10 s at 64 RPM."))
    L.tip("block", "blasting_charge",
          "Placed on a wall, floor or ceiling: after a 3 s fuse it mines a 3x3 hole 3 blocks deep behind that block.",
          ("When placed", "Lights itself unless you sneak or a Dispenser places it; then it waits for a redstone signal."),
          ("When it goes off", "Breaks only stone, dirt and ore (ore only in the middle line) with normal drops, and hurts "
                               "entities within 3 blocks. Machines and bedrock-like blocks are safe."))
    L["createevenmorerecipes.recipe.soul_distilling"] = "Soul Distilling"
    L["createevenmorerecipes.recipe.charge_loading"] = "Charge Loading"
    L["createevenmorerecipes.mending.mending"] = "Mending %s: %s / %s"
    L["createevenmorerecipes.mending.empty"] = "Out of Liquid Experience"
    L["createevenmorerecipes.fluids.wellhead.frack"] = "Fracking Fluid: %s mB, Proppant: %s mB"
    L.info("soul_still", "Soul Sand or Soul Soil gives 250 Soul Oil and a Sand or Dirt; 1000 Chorus Juice gives 200 Ender "
                         "Vapor and a Popped Chorus Fruit. Needs Heated or hotter, no shaft.")
    L.info("compressed_soul_still", "A Soul Still with 4 times the speed, 16 bucket tanks and 8 output slots.")
    L.info("soul_oil_lantern", "Holds 4000 mB of Soul Oil and burns 1 mB every 10 s at light level 10. Fill it with any fluid "
                               "container or a pipe.")
    L.info("mending_bath", "Fill it with Liquid Experience (4000 mB; an Experience Bottle gives 70 mB, an Experience Nugget "
                           "30 mB). One damaged item at a time, 100 durability per second at 5 mB per point; the repaired "
                           "item comes out of the front.")
    L.info("charge_loader", "250 ANFO Emulsion + Paper + String gives a Blasting Charge. 16 RPM, 8 SU per RPM, 10 s.")
    L.info("blasting_charge", "Place it on a face to mine: it lights unless you sneak, or a redstone signal sets it off "
                              "(Dispensers too). After 3 s it breaks a 3x3 hole 3 blocks deep, ore only in the middle line, "
                              "with normal drops. It never breaks machines, spawners, obsidian or blocks of the "
                              "charge_immune tag, and deals 6 damage within 3 blocks. The config "
                              "blastingChargeBreaksBlocks turns the block damage off.")
    L.info("fracking", "Pipe Fracking Fluid (1000 mB) into a Wellhead: while it lasts (100 mB per 10 s) the Pumpjack drains the "
                       "deposit twice as fast and every mB yields 1.5 mB. Proppant Slurry (50 mB per 10 s, own 1000 mB tank) "
                       "raises that to 2x and spares the deposit. The first frack of a chunk without Proppant cuts its "
                       "remaining oil by 25%% once.")
    return L


def main():
    textures()
    models()
    blockstates()
    crafting()
    machine_recipes()
    tags()
    c.write_lang(lang_entries())
    print("Nether/Mining X5: %d blocks, %d soul_distilling, %d charge_loading recipes"
          % (len(BLOCKS), len(SOUL_DISTILLING), len(CHARGE_LOADING)))


if __name__ == "__main__":
    main()
