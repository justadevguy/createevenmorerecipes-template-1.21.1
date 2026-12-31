#!/usr/bin/env python3
"""Bits & Bobs: the one table every small-parts script reads (stdlib only; importable with
`sys.path.insert(0, ".../tools/smallparts"); import forms`).

Part item ids are `<metal>_<form>` (`steel_lock_washer`); each part is in the item tag `c:<tag>/<metal>` (and the private
`createevenmorerecipes:gated/<tag>/<metal>` for a gated metal, see `gated`), and every part is in
`createevenmorerecipes:bits_bobs_parts`.

Adding a metal later (the plan leaves a hook for the ~25 alloys): add a row to METALS (+ a Java entry in
`bitsbobs/BitsBobs.METAL_IDS`), rerun `gen_smallparts.py`, `gen_smallparts_textures.py` and `gen_smallparts_assets.py`.
Adding a form: add a row to FORMS (+ `BitsBobs.FORM_IDS`, the lang names, the machine's recipe table).
"""

# metal id, display name, ingot tag item (recipe input), plate (sheet) item, gated (private tag), cost key(s)
# ramp: five colours, dark -> light (RGB), used by the texture generator
METALS = [
    dict(id="iron", name="Iron", gated=False, cost={"iron": 1},
         ramp=[(0x34, 0x34, 0x3A), (0x6C, 0x6C, 0x74), (0xA6, 0xA6, 0xAE), (0xD3, 0xD3, 0xD9), (0xF2, 0xF2, 0xF5)]),
    dict(id="brass", name="Brass", gated=False, cost={"copper": 0.5, "zinc": 0.5},
         ramp=[(0x5A, 0x3E, 0x10), (0x99, 0x72, 0x20), (0xD2, 0xA8, 0x3A), (0xEE, 0xCC, 0x5C), (0xFF, 0xE9, 0x93)]),
    dict(id="bronze", name="Bronze", gated=True, cost={"bronze": 1},
         ramp=[(0x45, 0x26, 0x10), (0x80, 0x4C, 0x1E), (0xB5, 0x76, 0x38), (0xD8, 0x9E, 0x5A), (0xF1, 0xC6, 0x8E)]),
    dict(id="cast_iron", name="Cast Iron", gated=True, cost={"iron": 1},
         ramp=[(0x1F, 0x1F, 0x24), (0x3E, 0x3E, 0x46), (0x5C, 0x5C, 0x66), (0x7A, 0x7A, 0x85), (0x96, 0x96, 0xA1)]),
    dict(id="steel", name="Steel", gated=True, cost={"steel": 1},
         ramp=[(0x2A, 0x31, 0x3C), (0x55, 0x5F, 0x6C), (0x85, 0x90, 0x9E), (0xB2, 0xBC, 0xC8), (0xDA, 0xE1, 0xE9)]),
    dict(id="stainless_steel", name="Stainless Steel", gated=True, cost={"stainless_steel": 1},
         ramp=[(0x48, 0x52, 0x5E), (0x7C, 0x8A, 0x98), (0xB1, 0xBE, 0xCB), (0xD6, 0xE1, 0xEC), (0xF5, 0xFA, 0xFF)]),
    dict(id="titanium", name="Titanium", gated=True, cost={"titanium": 1},
         ramp=[(0x38, 0x3C, 0x4A), (0x66, 0x6C, 0x80), (0x97, 0x9E, 0xB4), (0xBB, 0xC2, 0xD8), (0xE0, 0xE6, 0xF4)]),
    dict(id="carbon_steel", name="Carbon Steel", gated=True, cost={"carbon_steel": 1},
         ramp=[(0x1A, 0x1C, 0x21), (0x33, 0x37, 0x40), (0x50, 0x56, 0x62), (0x6E, 0x75, 0x83), (0x92, 0x99, 0xA8)]),
    # Cryosteel update, chat 3: the ninth metal (pale ice-blue like the Cryosteel part set)
    dict(id="cryosteel", name="Cryosteel", gated=True, cost={"cryosteel": 1},
         ramp=[(0x2C, 0x4E, 0x68), (0x58, 0x8E, 0xB2), (0x8C, 0xC4, 0xE2), (0xBE, 0xE6, 0xF6), (0xEA, 0xF8, 0xFF)]),
]

# Machines (item id = machine id), their recipe type / recipe dir, tier, ratio target (the yield ladder, 2.5 is the cap).
# `input`: what one run eats ("plate" = one sheet, "ingot" = one ingot; 9 nuggets either way).
MACHINES = [
    dict(id="washer_punch", type="punching", name="Washer Punch", target=1.5, input="plate", time=40, stress=4),
    dict(id="cold_header", type="cold_heading", name="Cold Header", target=1.75, input="ingot", time=60, stress=8),
    dict(id="thread_roller", type="thread_rolling", name="Thread Roller", target=2.0, input="ingot", time=80, stress=8),
    dict(id="wire_former", type="wire_forming", name="Wire Former", target=2.0, input="ingot", time=60, stress=6),
    # chat 2
    dict(id="gear_shaper", type="gear_shaping", name="Gear Shaper", target=2.0, input="ingot", time=100, stress=12),
    dict(id="ring_roller", type="ring_rolling", name="Ring Roller", target=2.25, input="ingot", time=80, stress=10),
    dict(id="bearing_assembler", type="bearing_assembly", name="Bearing Assembler", target=2.0, input="ingot", time=120,
         stress=12),
]

# Forms. `baseline`: reference nuggets of metal one piece would cost by hand (no hand route exists; part_costs.REFERENCE);
# `look`: what the 16x16 icon shows (for the texture generator).
FORMS = [
    dict(id="washer", tag="washers", name="Washer", machine="washer_punch", baseline=0.5,
         look="a flat ring seen face-on: a round disc with a clear round hole in the middle, 10 px wide"),
    dict(id="lock_washer", tag="lock_washers", name="Lock Washer", machine="washer_punch", baseline=0.75,
         look="a split spring washer: a ring seen at a slight angle with a diagonal gap cut in it and one end lifted"),
    dict(id="shim", tag="shims", name="Shim", machine="washer_punch", baseline=0.5,
         look="a thin flat rectangular strip with two small notches, drawn as two stacked thin plates"),
    dict(id="circlip", tag="circlips", name="Circlip", machine="washer_punch", baseline=0.75,
         look="a C-shaped snap ring: an open ring with a gap at the top and two small eyelets at the gap ends"),
    dict(id="screw", tag="screws", name="Screw", machine="cold_header", baseline=0.75,
         look="a diagonal wood screw: round head with a slot, a threaded shank (zig-zag shading) ending in a point"),
    dict(id="hex_nut", tag="hex_nuts", name="Hex Nut", machine="cold_header", baseline=0.75,
         look="a hexagonal nut seen at an angle: six-sided outline with a round hole in the middle"),
    dict(id="blind_rivet", tag="blind_rivets", name="Blind Rivet", machine="cold_header", baseline=0.75,
         look="a diagonal pop rivet: wide flat head, a hollow tube body and a thin mandrel pin sticking out the back"),
    dict(id="ferrule", tag="ferrules", name="Ferrule", machine="cold_header", baseline=0.75,
         look="a short crimp sleeve: a small hollow cylinder with a flared rim, seen from a three-quarter view"),
    dict(id="stud", tag="studs", name="Stud", machine="thread_roller", baseline=1.0,
         look="a diagonal double-ended threaded stud: a straight bar with zig-zag thread shading at both ends and a smooth middle"),
    dict(id="threaded_rod", tag="threaded_rods", name="Threaded Rod", machine="thread_roller", baseline=2.0,
         look="a long diagonal bar with continuous zig-zag thread shading over its whole length"),
    dict(id="staple", tag="staples", name="Staple", machine="wire_former", baseline=0.5,
         look="a U-shaped staple: two short legs joined by a crown, seen from the front"),
    dict(id="cotter_pin", tag="cotter_pins", name="Cotter Pin", machine="wire_former", baseline=0.5,
         look="a cotter pin: a looped eye at the top and two parallel legs, one slightly longer, bent apart at the bottom"),
    dict(id="hook_and_eye", tag="hooks_and_eyes", name="Hook and Eye", machine="wire_former", baseline=1.0,
         look="two small wire pieces side by side: a hook (a J shape) and an eye (a closed loop)"),
    # chat 2
    dict(id="bevel_gear", tag="bevel_gears", name="Bevel Gear", machine="gear_shaper", baseline=3.0,
         look="a toothed wheel with eight chunky teeth and a conical lighter inner face, with a round hole in the middle"),
    dict(id="worm_gear", tag="worm_gears", name="Worm Gear", machine="gear_shaper", baseline=2.5,
         look="a worm wheel: a round wheel with twelve fine teeth, a raised hub ring and a round hole in the middle"),
    dict(id="helical_gear", tag="helical_gears", name="Helical Gear", machine="gear_shaper", baseline=3.5,
         look="a gear seen from the side: a short cylinder with slanted diagonal teeth grooves and a short shaft stub"),
    dict(id="rack", tag="racks", name="Rack", machine="gear_shaper", baseline=2.0,
         look="a straight toothed bar: a flat bar with square teeth along its top edge"),
    dict(id="sprocket", tag="sprockets", name="Sprocket", machine="gear_shaper", baseline=2.5,
         look="a chain sprocket: a wheel with ten pointed hooked teeth, three lightening holes and a round hub hole"),
    dict(id="piston_ring", tag="piston_rings", name="Piston Ring", machine="ring_roller", baseline=1.0,
         look="an open ring seen at an angle: a flat elliptical ring with a small gap cut in the right front"),
    dict(id="collar", tag="collars", name="Collar", machine="ring_roller", baseline=1.5,
         look="a shaft collar: a short thick ring with a visible top face with hole, a band side and a small set screw dot"),
    dict(id="roller_bearing", tag="roller_bearings", name="Roller Bearing", machine="bearing_assembler", baseline=2.5,
         look="a ring bearing seen face-on: an outer race, a ring of bright rollers and an inner race round a central hole"),
    dict(id="thrust_bearing", tag="thrust_bearings", name="Thrust Bearing", machine="bearing_assembler", baseline=3.0,
         look="two stacked flat race rings seen at an angle with a row of bright balls between them"),
]


# Sprocket Chain Drives (chat 2; Java: `bitsbobs/SprocketDrives.Tier`, keep the numbers in step): id = block / item id, `plate` =
# the sheet-block texture of its model, range in blocks, links per sprocket, stress per RPM, the sprocket metal.
SPROCKET_DRIVES = [
    dict(id="sprocket_chain_drive", name="Sprocket Chain Drive", plate="steel_sheet_block", range=8, links=2, stress=2.0,
         metal="Steel"),
    dict(id="titanium_sprocket_chain_drive", name="Titanium Sprocket Chain Drive", plate="titanium_sheet_block", range=16,
         links=3, stress=1.5, metal="Titanium"),
    dict(id="carbon_steel_sprocket_chain_drive", name="Carbon Steel Sprocket Chain Drive", plate="carbon_steel_sheet_block",
         range=32, links=4, stress=1.0, metal="Carbon Steel"),
]


# ---- chat 3 ------------------------------------------------------------------------------------------------------------
# Three more machines on the shared BitsMachine classes (no per-form yield ladder: they work in fixed recipes).
MACHINES += [
    dict(id="micro_moulder", type="micro_moulding", name="Micro Moulder", target=None, input="polymer", time=40, stress=6),
    dict(id="kitting_bench", type="kitting", name="Kitting Bench", target=None, input="parts", time=60, stress=4),
    dict(id="plating_barrel", type="plating", name="Plating Barrel", target=None, input="parts", time=100, stress=6),
]

# Soft parts (no metal), made only by the Micro Moulder: one id each, tag `c:<tag>`, in `bits_bobs_parts`. One run eats one
# `input` item and makes `count` parts (non-metal: the metal rules do not apply, nothing turns them back into the polymer).
SOFT = [
    dict(id="o_ring", tag="o_rings", name="O-Ring", input="createevenmorerecipes:rubber", count=12, time=40,
         look="a thick black rubber ring seen face-on with a round hole in the middle and one bright highlight"),
    dict(id="grommet", tag="grommets", name="Grommet", input="createevenmorerecipes:rubber", count=8, time=40,
         look="a rubber grommet: a ring with a flared rim on the top and a groove round its waist"),
    dict(id="nylon_washer", tag="nylon_washers", name="Nylon Washer", input="createevenmorerecipes:plastic_sheet", count=24,
         time=60, look="a flat cream-white plastic ring seen face-on"),
    dict(id="cable_tie", tag="cable_ties", name="Cable Tie", input="createevenmorerecipes:polyethylene_pellets", count=16,
         time=40, look="a white zip tie: a long ribbed strap with a small square head at one end, bent into a loose curve"),
]

# Packs (the Kitting Bench): a bundle of parts crafted into one item that the later recipes of the update take. Each input is
# (tag key, metal id or None for a soft part, count); at most four different inputs (the bench has four slots) and at most
# 16 items in all. `grade`: standard = iron / brass-class parts, heavy = steel / titanium parts.
PACKS = [
    dict(id="fastener_pack", name="Fastener Pack", kind="fastener", grade="standard", time=60,
         inputs=[("washers", "iron", 4), ("screws", "iron", 4), ("hex_nuts", "iron", 4)]),
    dict(id="heavy_fastener_pack", name="Heavy Fastener Pack", kind="fastener", grade="heavy", time=80,
         inputs=[("lock_washers", "steel", 4), ("screws", "steel", 4), ("hex_nuts", "steel", 4), ("blind_rivets", "steel", 2)]),
    dict(id="bearing_pack", name="Bearing Pack", kind="bearing", grade="standard", time=60,
         inputs=[("roller_bearings", "iron", 3), ("thrust_bearings", "iron", 3), ("collars", "iron", 2)]),
    dict(id="heavy_bearing_pack", name="Heavy Bearing Pack", kind="bearing", grade="heavy", time=80,
         inputs=[("roller_bearings", "steel", 3), ("thrust_bearings", "titanium", 3), ("collars", "steel", 2)]),
    dict(id="seal_pack", name="Seal Pack", kind="seal", grade="standard", time=60,
         inputs=[("o_rings", None, 4), ("grommets", None, 4), ("piston_rings", "iron", 2)]),
    dict(id="heavy_seal_pack", name="Heavy Seal Pack", kind="seal", grade="heavy", time=80,
         inputs=[("o_rings", None, 4), ("grommets", None, 4), ("piston_rings", "steel", 2), ("collars", "steel", 2)]),
    dict(id="drive_pack", name="Drive Pack", kind="drive", grade="standard", time=60,
         inputs=[("helical_gears", "iron", 2), ("sprockets", "iron", 2), ("racks", "iron", 2)]),
    dict(id="heavy_drive_pack", name="Heavy Drive Pack", kind="drive", grade="heavy", time=80,
         inputs=[("bevel_gears", "steel", 2), ("worm_gears", "steel", 2), ("sprockets", "titanium", 2)]),
]

# Plating (the Plating Barrel): 8 parts of one form + 1 zinc nugget -> the same 8 parts with the `plated` component (resists
# corrosion; a plated Ferrule or Collar armours a pipe or tank). Metals that corrode only; stainless steel, bronze and
# titanium are already resistant.
PLATING_FORMS = ["ferrule", "collar", "washer", "lock_washer", "screw", "hex_nut", "blind_rivet", "stud"]
PLATING_METALS = ["iron", "brass", "cast_iron", "steel", "carbon_steel"]
PLATING_BATCH = 8

# Kegs: 9 parts <-> 1 plain block, for every form in these metals and for every soft part (`<metal>_<form>_keg`, `<soft>_keg`).
KEG_METALS = ["iron", "steel"]


# ---- chat 4 ------------------------------------------------------------------------------------------------------------
# The Riveting Station (shared BitsMachine classes, 4 input slots like the Kitting Bench) and what it makes. Inputs are
# explicit gated tags (a plate or part form, count); results are components, not small parts (in no hardware tag).
MACHINES += [
    dict(id="riveting_station", type="riveting", name="Riveting Station", target=None, input="parts", time=80, stress=8),
]
RIVETED = [
    dict(id="riveted_tank_plate", name="Riveted Tank Plate", time=80, count=4,
         inputs=[("plates", 4), ("blind_rivets", 8)],
         look="a dark grey steel plate seen face-on with a row of round rivet heads along every edge"),
    dict(id="reinforced_frame", name="Reinforced Frame", time=120, count=1,
         inputs=[("threaded_rods", 4), ("studs", 4), ("hex_nuts", 4), ("collars", 4)],
         look="a square steel frame of four bars with a stud and a nut in every corner"),
]

# Compressed twins (`compressed_<id>`) of the seven form machines: same recipes, 2x speed, 8x stress, batches of 16 runs
# and 12 output slots (Java: `BitsBobs.TWIN_BASES`).
TWIN_BASES = ["washer_punch", "cold_header", "thread_roller", "wire_former", "gear_shaper", "ring_roller", "bearing_assembler"]

# Drives (blocks, not Workshop machines): Worm Drive, Screw Jack, Fastener Deployer (Java: `BitsDrives`).
DRIVES = ["worm_drive", "screw_jack", "fastener_deployer"]


def metal_by_id(mid):
    return next(m for m in METALS if m["id"] == mid)


def form_by_tag(tag):
    return next(f for f in FORMS if f["tag"] == tag)


def keg_ids():
    """Every keg block id with (part id, name, metal-or-None, form-or-soft dict)."""
    out = []
    for form in FORMS:
        for mid in KEG_METALS:
            metal = metal_by_id(mid)
            out.append(dict(id="%s_%s_keg" % (mid, form["id"]), part=part_id(metal, form), metal=metal, form=form,
                            name="%s %s Keg" % (metal["name"], form["name"])))
    for soft in SOFT:
        out.append(dict(id="%s_keg" % soft["id"], part=soft["id"], metal=None, form=soft, name="%s Keg" % soft["name"]))
    return out


def part_id(metal, form):
    return "%s_%s" % (metal["id"], form["id"])


def part_name(metal, form):
    return "%s %s" % (metal["name"], form["name"])


def machine_of(form):
    return next(m for m in MACHINES if m["id"] == form["machine"])


def per_run(form):
    """Parts one run makes: the most the machine's target allows (never above target x 9 nuggets / baseline)."""
    machine = machine_of(form)
    return int(machine["target"] * 9 / form["baseline"] + 1e-9)


if __name__ == "__main__":
    for f in FORMS:
        print("%-14s %-13s x%-3d (%s, ratio %.3f)" % (f["id"], f["machine"], per_run(f), machine_of(f)["input"],
                                                       per_run(f) * f["baseline"] / 9))
