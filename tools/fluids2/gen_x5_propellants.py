#!/usr/bin/env python3
"""Fluid Expansion II X5, Line 8 Propellants and Fire. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x5_propellants.py

Writes (deterministic, a rerun leaves git status clean): textures (block/fluids2/{nitrator,propellant_mixer}_*.png,
item/fluids2/<throwable>.png, block/fluids2/signal_flare.png), models (blocks: children of the X1a Carbonator / Kettle
models; the Signal Flare), blockstates, item models, loot tables, crafting recipes (recipe/crafting/fluids2/), the
`nitrating` and `propellant_mixing` recipes (recipe/<type>/fluids2/), mineable/pickaxe and create:non_movable appends,
and the lang block (appended, keys that are missing).
"""

import x5_common as c
from x5_common import (CHEMICAL, MOD, PLATES_STEEL, STEEL_BLUE, STEEL_CASING, STEEL_SHEET, TEXDIR, asset, child_model,
                       fluid_in, fluid_out, item, item_out, mod, recolour, save_texture, shaped, write_model)

MACHINES = ["nitrator", "propellant_mixer"]
THROWABLES = ["incendiary_flask", "fire_pot", "smoke_canister", "flare_cartridge"]
ITEMS = ["propellant_grain"] + THROWABLES


def textures():
    from PIL import Image
    steel = Image.open(c.TEXTURES / "block/steel_casing.png").convert("RGBA")
    save_texture("%s/nitrator_body" % TEXDIR, recolour(steel, c.GREEN))
    save_texture("%s/propellant_mixer_body" % TEXDIR, recolour(steel, c.RUST))
    save_texture("%s/propellant_mixer_inside" % TEXDIR, recolour(steel, c.DARK))

    # items
    img = c.new_icon()  # Incendiary Flask: glass flask, orange napalm
    c.rect(img, 6, 1, 9, 3, (150, 150, 160))
    c.rect(img, 5, 4, 10, 4, (190, 220, 235))
    c.rect(img, 3, 5, 12, 14, (190, 220, 235))
    c.rect(img, 4, 8, 11, 13, (232, 150, 40))
    c.dots(img, [(5, 6), (5, 7)], (255, 255, 255))
    c.save_item("incendiary_flask", img)
    img = c.new_icon()  # Fire Pot: clay pot, green fire
    c.rect(img, 4, 5, 11, 5, (150, 90, 60))
    c.rect(img, 3, 6, 12, 13, (176, 106, 74))
    c.rect(img, 5, 14, 10, 14, (120, 70, 48))
    c.rect(img, 5, 6, 10, 7, (200, 200, 100))
    c.dots(img, [(6, 3), (7, 2), (8, 3), (9, 4), (7, 4)], (230, 200, 70))
    c.save_item("fire_pot", img)
    img = c.new_icon()  # Smoke Canister: grey can with a pin
    c.rect(img, 5, 2, 10, 14, (120, 124, 128))
    c.rect(img, 5, 5, 10, 6, (60, 62, 66))
    c.rect(img, 5, 11, 10, 12, (60, 62, 66))
    c.rect(img, 6, 0, 9, 1, (190, 190, 196))
    c.dots(img, [(11, 1), (12, 2)], (230, 200, 60))
    c.save_item("smoke_canister", img)
    img = c.new_icon()  # Flare Cartridge: red tube with brass base
    c.rect(img, 6, 1, 9, 10, (200, 40, 40))
    c.rect(img, 6, 1, 9, 2, (240, 120, 100))
    c.rect(img, 6, 11, 9, 14, (190, 150, 60))
    c.rect(img, 7, 14, 8, 14, (120, 90, 30))
    c.save_item("flare_cartridge", img)
    img = c.new_icon()  # Propellant Grain: dark cylinder pellets
    for ox, oy in ((3, 8), (8, 5), (7, 10)):
        c.rect(img, ox, oy, ox + 4, oy + 3, (58, 56, 52))
        c.rect(img, ox, oy, ox + 4, oy, (110, 108, 100))
        c.dots(img, [(ox + 2, oy + 2)], (28, 26, 24))
    c.save_item("propellant_grain", img)
    img = c.new_icon()  # Signal Flare (block and item texture)
    c.rect(img, 6, 5, 9, 15, (190, 36, 36))
    c.rect(img, 6, 9, 9, 10, (230, 230, 230))
    c.rect(img, 7, 2, 8, 4, (255, 210, 70))
    c.dots(img, [(7, 0), (8, 1), (6, 2), (9, 3)], (255, 160, 50))
    save_texture("item/fluids2/signal_flare", img)
    save_texture("block/fluids2/signal_flare", img)
    asset("models/item/signal_flare.json", {"parent": "minecraft:item/generated",
                                            "textures": {"layer0": mod("item/fluids2/signal_flare")}})


def models():
    carbonator = mod("block/fluids2/carbonator")
    kettle = mod("block/fluids2/brewing_kettle")
    body = mod("%s/nitrator_body" % TEXDIR)
    write_model("block/fluids2/nitrator", child_model(carbonator, {"body": body, "particle": body}))
    mixer = mod("%s/propellant_mixer_body" % TEXDIR)
    write_model("block/fluids2/propellant_mixer", child_model(kettle, {
        "body": mixer, "particle": mixer, "inside": mod("%s/propellant_mixer_inside" % TEXDIR),
        "rim": STEEL_SHEET, "band": STEEL_SHEET}))
    flare = mod("block/fluids2/signal_flare")
    write_model("block/fluids2/signal_flare", {
        "parent": "minecraft:block/block",
        "textures": {"flare": flare, "particle": flare},
        "elements": [
            c.box([6, 0, 6], [10, 9, 10], "#flare", name="stick"),
        ],
    })


def blockstates():
    for b in MACHINES:
        asset("blockstates/%s.json" % b, {"variants": {"": {"model": mod("block/fluids2/%s" % b)}}})
        asset("models/item/%s.json" % b, {"parent": mod("block/fluids2/%s" % b)})
        c.write_loot(b)
    asset("blockstates/signal_flare.json", {"variants": {
        "long=true": {"model": mod("block/fluids2/signal_flare")},
        "long=false": {"model": mod("block/fluids2/signal_flare")}}})
    asset("models/item/signal_flare.json", {"parent": "minecraft:item/generated",
                                            "textures": {"layer0": mod("item/fluids2/signal_flare")}})
    c.write_loot("signal_flare", [{"condition": "minecraft:block_state_property", "block": mod("signal_flare"),
                                   "properties": {"long": "true"}}])


def crafting():
    c.write_crafting({
        "nitrator": shaped("nitrator", ["SMS", "TXT", "S S"], {
            "S": PLATES_STEEL, "M": CHEMICAL, "T": item("create:fluid_pipe"), "X": item("create:fluid_tank")}),
        "propellant_mixer": shaped("propellant_mixer", [" W ", "SCS", " M "], {
            "W": item("create:whisk"), "C": item("minecraft:cauldron"), "S": PLATES_STEEL, "M": CHEMICAL}),
        "signal_flare": shaped("signal_flare", [" G ", " P ", " P "], {
            "G": item("minecraft:glowstone_dust"), "P": item("minecraft:paper")}, 2),
    })


# name, processing_time (ticks at 64 RPM), ingredients, results
NITRATING = [
    ("nitroglycerin", 600, [fluid_in(mod("glycerin"), 250), fluid_in(mod("nitric_acid"), 250),
                            fluid_in(mod("sulfuric_acid"), 250)], [fluid_out("nitroglycerin", 500)]),
    ("nitrogen_tetroxide", 600, [fluid_in(mod("nitric_acid"), 250), fluid_in(mod("sulfur_dioxide"), 500)],
     [fluid_out("nitrogen_tetroxide", 250)]),
    ("nitrocellulose", 600, [fluid_in(mod("cellulose_pulp"), 250), fluid_in(mod("nitric_acid"), 250)],
     [item_out(mod("nitrocellulose"), 2)]),
]
PROPELLANT_MIXING = [
    ("solid_propellant_slurry", 400, [fluid_in(mod("ammonium_perchlorate_slurry"), 500), fluid_in(mod("plant_oil"), 250),
                                      item(mod("synthetic_rubber_blend"))], [fluid_out("solid_propellant_slurry", 750)]),
    ("propellant_grain", 300, [fluid_in(mod("solid_propellant_slurry"), 1000)],
     [item_out(mod("propellant_grain"), 3)]),
]


def machine_recipes():
    c.write_recipes("nitrating", "nitrating", NITRATING)
    c.write_recipes("propellant_mixing", "propellant_mixing", PROPELLANT_MIXING)


def tags():
    c.append_pickaxe(MACHINES)
    c.append_non_movable(MACHINES)


def lang_entries():
    L = c.Lang()
    L.block("nitrator", "Nitrator")
    L.block("propellant_mixer", "Propellant Mixer")
    L.block("signal_flare", "Signal Flare")
    for iid, name in (("propellant_grain", "Propellant Grain"), ("incendiary_flask", "Incendiary Flask"),
                      ("fire_pot", "Fire Pot"), ("smoke_canister", "Smoke Canister"),
                      ("flare_cartridge", "Flare Cartridge")):
        L.item(iid, name)
    L.tip("block", "nitrator",
          "A chilled steel reactor that nitrates: _Glycerin + Nitric + Sulfuric Acid_ into Nitroglycerin, Nitric Acid + "
          "Sulfur Dioxide into Nitrogen Tetroxide, Cellulose Pulp + Nitric Acid into Nitrocellulose.",
          ("When powered from the top", "Runs at _16 RPM_ or more (8 SU per RPM); a recipe takes 30 s at 64 RPM."),
          ("When a Cold Plate beside it is Chilled or colder",
           "Runs. Without one it stalls with _Too warm_ (the plate only drains its fluid while the Nitrator wants cold)."))
    L.tip("block", "propellant_mixer",
          "A steel vat for propellant chemistry: perchlorate, plant oil and rubber into Solid Propellant Slurry, and the "
          "slurry into Propellant Grain.",
          ("When powered from the top", "Runs at _16 RPM_ or more (8 SU per RPM); a recipe takes 20 s at 64 RPM."))
    L.tip("item", "incendiary_flask", "A glass flask of Napalm. Thrown, it sets everything within 2 blocks on fire for 8 s.",
          ("When thrown", "Only sets entities on fire; it places fire on the ground only while mob griefing is on."))
    L.tip("item", "fire_pot", "A clay pot of Greek Fire. Thrown, it sets everything within 3 blocks on fire for 12 s.",
          ("When thrown", "Only sets entities on fire; it places fire on the ground only while mob griefing is on."))
    L.tip("item", "smoke_canister", "Thrown, it leaves a 10 s smoke cloud of 3 blocks radius.",
          ("When a mob is in the cloud", "It cannot pick a target standing in the smoke."))
    L.tip("item", "flare_cartridge", "A flare shell of Hypergolic Fuel. Thrown, it lights a flare for 30 s.",
          ("When thrown", "Everything within 2 blocks glows for 20 s."))
    L.tip("block", "signal_flare", "A placeable flare: light level 15 for 120 s, then it burns out.")
    L["createevenmorerecipes.recipe.nitrating"] = "Nitrating"
    L["createevenmorerecipes.recipe.propellant_mixing"] = "Propellant Mixing"
    L["createevenmorerecipes.nitrator.too_warm"] = "Too warm: needs a Chilled Cold Plate beside it"
    L.info("nitrator", "The Nitrator nitrates under cold: Glycerin 250 + Nitric 250 + Sulfuric 250 gives 500 Nitroglycerin; "
                       "Nitric 250 + Sulfur Dioxide 500 gives 250 Nitrogen Tetroxide; Cellulose Pulp 250 + Nitric 250 "
                       "gives 2 Nitrocellulose. 16 RPM, 8 SU per RPM, 30 s. A Chilled or colder Cold Plate must touch "
                       "it. Nitroglycerin burns but never explodes.")
    L.info("propellant_mixer", "Perchlorate Slurry 500 + Plant Oil 250 + Synthetic Rubber Blend gives 750 Solid Propellant "
                               "Slurry (20 s); 1000 slurry gives 3 Propellant Grain (15 s). 16 RPM, 8 SU per RPM.")
    L.info("propellant_grain", "Rocket propellant (a later update). Made from Solid Propellant Slurry in the Propellant Mixer.")
    L.info("incendiary_flask", "Filled with 250 Napalm on a Spout. Thrown: sets entities within 2 blocks on fire for 8 s.")
    L.info("fire_pot", "Filled with 250 Greek Fire on a Spout. Thrown: sets entities within 3 blocks on fire for 12 s.")
    L.info("smoke_canister", "Filled with 250 Smoke Mix on a Spout. Thrown: a smoke cloud of 3 blocks radius for 10 s; "
                             "mobs cannot target anyone standing in it.")
    L.info("flare_cartridge", "Filled with 100 Hypergolic Fuel on a Spout. Thrown: lights a flare for 30 s and makes "
                              "everything within 2 blocks glow for 20 s.")
    L.info("signal_flare", "Filled with 100 Flare Mix. Placed on a solid block: light level 15 for 120 s.")
    return L


def main():
    textures()
    models()
    blockstates()
    crafting()
    machine_recipes()
    tags()
    c.write_lang(lang_entries())
    print("Propellants X5: %d machines, %d items, %d nitrating, %d propellant_mixing recipes"
          % (len(MACHINES), len(ITEMS) + 1, len(NITRATING), len(PROPELLANT_MIXING)))


if __name__ == "__main__":
    main()
