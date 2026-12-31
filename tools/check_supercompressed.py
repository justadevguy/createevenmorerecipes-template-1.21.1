#!/usr/bin/env python3
"""Checks the Supercompressed tier's coverage and recipes, standard library only.

Usage (repo root):  python3 tools/check_supercompressed.py [--only s] [--changed] [--no-warn]

A Supercompressed machine is the upgrade of a Compressed one (guide/systems/compressed.md). Every Compressed block whose
recipe uses a Bronze, Steel or Cast Iron Sheet Block (a "candidate") must have a `supercompressed_<rest>` sibling, or be named
below with the reason it does not.

Errors:
  super-missing   a candidate with no Supercompressed sibling that is in none of the lists below (add the sibling, or list
                  it with a reason)
  super-stale     a listed machine that already has a sibling (delete it from the list), or a name that is no candidate
  super-recipe    a Supercompressed crafting recipe that is not: the Compressed machine in the centre, four sheet blocks of
                  the line's metal (Bronze-graded -> Titanium, Steel-graded -> Blazesteel, Cast Iron-graded -> Fortified Steel;
                  every metal: art.SUPER_LINE) and the mechanism(s) of the
                  Compressed machine's own recipe (so the Thermal gate is kept)
  super-asset     a Supercompressed block without a loot table, item model or lang name (controllers excepted)
  super-look      a Supercompressed block whose models use exactly the textures of its Compressed version, so nobody can tell
                  them apart (gen_supercompressed.py frames or swaps them: looks_the_same, SHEET_SWAP)
Tiered fluid blocks (pipes, tanks, valves, pumps, steam engines of every metal) are no candidates: they have their own tier
sets and no Supercompressed version.
"""

import json
import re
import sys

from _check_common import ASSETS, DATA, MOD, ROOT, cli, own

sys.path.insert(0, str(ROOT / "tools/tables"))
from art import SUPER_LINE  # noqa: E402
from farm_table import FARMS  # noqa: E402
from fluid_sets_table import SETS as FLUID_SETS  # noqa: E402
from generators_table import GENERATORS  # noqa: E402
from machines_table import MACHINES  # noqa: E402
from pipe_devices_table import DEVICES as PIPE_DEVICES  # noqa: E402
from twins_table import TWINS  # noqa: E402
from area_devices_table import DEVICES as AREA_DEVICES  # noqa: E402

NAME = "check_supercompressed"
PREFIXES = ("super-",)

# Compressed machines of the Compressed Parallel line (Press, Mixer, Deployer, Trip Hammer) and the Steam Hammer already sit on
# Titanium / Blazesteel tiers of their own.
NO_CHANGE = {
    "compressed_mechanical_press", "compressed_mechanical_mixer", "compressed_deployer", "compressed_trip_hammer",
    "compressed_steam_hammer",
    # The Supercompressed Coke Oven / Blast Furnace controllers sit in the Compressed shell (same bricks, valves, tag): shell parts have no stats to upgrade.
    "compressed_coke_oven_bricks", "compressed_coke_oven_valve",
    # Bronze-graded only to gate it (rebalance): the Compressed Windmill Bearing has no Supercompressed tier.
    "compressed_windmill_bearing",
}

# Not built yet: Compressed machines that appeared after the Supercompressed chats and still wait for a sibling. Empty since chat 4b; every Industry IV
# chat that adds a Compressed twin lists it here until its Supercompressed sibling lands (the Steel twins landed in Industry IV chat 8). Delete a name here when its sibling lands.
PENDING = {"compressed_" + base for base in (
    # Fluid and Industry chat 2: the Bronze foundry machines and the Bucket Dredge.
    "lost_wax_bench", "bell_casting_pit", "centrifugal_caster", "bucket_dredge",
    # Bits & Bobs chat 4: the seven Compressed form machines; Supercompressed twins are a possible follow-up.
    "washer_punch", "cold_header", "thread_roller", "wire_former", "gear_shaper", "ring_roller", "bearing_assembler",
    # Deep Freeze chat 3: the Steel-graded Cryo Works II twins; Supercompressed twins were dropped in chat 6 (accepted)
    "flash_freezer", "cryo_crystallizer", "vacuum_deposition_chamber",
    # Deep Freeze chat 5: the Compressed Boil-Off Turbine (a TankGenerator; its Supercompressed twin was dropped in chat 6)
    "boil_off_turbine",
    "salinity_power_unit",
    # Pyro chat 10: the Compressed Pyro twins; no Supercompressed siblings (by design, the update stops at Compressed)
    "fuel_briquette_press", "star_roller", "rocket_roller", "dynamite_roller", "stirling_engine", "two_stroke_engine", "gas_engine",
    "rotary_engine", "cogeneration_unit", "pellet_burner", "gas_burner", "oil_burner",
    # Fluid and Industry chat 1: plumbing twins, the line stops at Compressed (by design)
    "river_intake", "strainer",
    # Oil Expansion chat 1: possible Supercompressed twin in the polish chat
    "shale_shaker",
    "three_phase_separator", "produced_water_treater",
    # Oil Expansion chat 4: heavy crude units, possible Supercompressed twins in the polish chat
    "hydrocracker", "visbreaker", "propane_deasphalter", "bitumen_oxidiser",
    "tar_still", "pressure_treating_cylinder",
    # Oil Expansion chat 6
    "dewaxing_unit", "asphalt_batch_plant",
    # Oil Expansion chat 7: rubber machines, possible Supercompressed twins in the polish chat
    "banbury_mixer", "calender", "tyre_press", "tyre_shredder",
    # Oil Expansion chat 8: plastics machines, same
    "blow_moulder", "film_blower", "thermoformer", "plastics_recycler",
    # Pipe and area devices of the tables stop at Compressed, like the plumbing twins
    *(e["id"] for e in PIPE_DEVICES + AREA_DEVICES if e.get("compressed")),
    # Engines stop at Compressed, those of tools/tables/generators_table.py too
    *(e["id"] for e in GENERATORS))}

FLUID_BLOCK = re.compile(
    r"compressed_(?:(?:%s)_)?(?:smart_)?(?:fluid_(?:pipe|tank|valve)|mechanical_pump|steam_engine)$"
    % "|".join(["bronze", "steel", "cast_iron", *(t["id"] for t in FLUID_SETS)]))
# Hand-written Compressed machines of these grades have no Supercompressed tier; the table-made and MachineKit ones do
OLD_GRADES = ("bronze", "steel", "cast_iron")
TABLE_MADE = {"compressed_" + e["id"] for e in MACHINES + FARMS + TWINS + GENERATORS + PIPE_DEVICES + AREA_DEVICES}
SHEETS = {m: "%s:%s_sheet_block" % (MOD, m) for m in {*SUPER_LINE, *SUPER_LINE.values()}}


def item_ids(ingredient):
    if isinstance(ingredient, dict):
        return [v for k, v in ingredient.items() if k in ("item", "tag") and isinstance(v, str)]
    if isinstance(ingredient, list):
        return [i for sub in ingredient for i in item_ids(sub)]
    return []


def result_id(data):
    r = data.get("result")
    if isinstance(r, dict):
        return r.get("id") or r.get("item")
    return None


def block_textures(path):
    """Every texture the models of a blockstate file use, parents of our own included."""
    textures, seen, todo = set(), set(), [path]
    while todo:
        text = todo.pop().read_text(encoding="utf-8")
        textures.update(v for v in (json.loads(text).get("textures") or {}).values() if isinstance(v, str) and v[0] != "#")
        for ref in re.findall(r'"(?:model|parent)":\s*"%s:([^"]+)"' % MOD, text):
            model = ASSETS / "models" / (ref + ".json")
            if ref not in seen and model.exists():
                seen.add(ref)
                todo.append(model)
    return textures


def run(ctx):
    states = ctx.blockstates()
    made = TABLE_MADE | {"compressed_" + i for i, *_ in ctx.kit_machines()}
    candidates = {}  # compressed id -> (metal, recipe path, recipe data)
    for path, data in ctx.recipes():
        rid = own(result_id(data))
        if not rid or not rid.startswith("compressed_") or rid not in states or FLUID_BLOCK.match(rid):
            continue
        text = str(data)
        for metal in SUPER_LINE:
            if "'%s'" % SHEETS[metal] in text and (metal in OLD_GRADES or rid in made):
                candidates.setdefault(rid, (metal, path, data))

    listed = {}
    for names, why in ((NO_CHANGE, "NO_CHANGE"), (PENDING, "PENDING")):
        for n in names:
            listed[n] = why

    for rid, (metal, path, data) in sorted(candidates.items()):
        has = "super" + rid in states
        if not has and rid not in listed:
            ctx.error("super-missing", "%s has no supercompressed%s: build it, or list it in check_supercompressed.py" %
                      (rid, rid[len("compressed"):]), file=path)
    for name, why in sorted(listed.items()):
        if name not in candidates:
            ctx.error("super-stale", "%s (%s) is not a table-made or Bronze/Steel/Cast Iron-graded Compressed machine" % (name, why),
                      file="tools/check_supercompressed.py")
        elif "super" + name in states:
            ctx.error("super-stale", "%s (%s) already has a Supercompressed version: remove it from the list" % (name, why),
                      file="tools/check_supercompressed.py")

    for path, data in ctx.recipes():
        rid = own(result_id(data))
        if not rid or not rid.startswith("supercompressed_"):
            continue
        src = rid[len("super"):]
        if rid == "supercompressed_ultra_glue":  # an item, not a machine: Ultra Glue in the middle, four Titanium Sheet Blocks
            key = data.get("key", {})
            if item_ids(key.get("U")) != [MOD + ":ultra_glue"] or item_ids(key.get("S")) != [SHEETS["titanium"]] \
                    or "".join(data.get("pattern", [])).count("S") != 4:
                ctx.error("super-recipe", "%s must be an Ultra Glue with four Titanium Sheet Blocks" % rid, file=path)
            continue
        if src not in candidates:
            ctx.error("super-recipe", "%s upgrades %s, which is no Compressed machine with a Sheet Block recipe" % (rid, src),
                      file=path)
            continue
        metal, _, old = candidates[src]
        if metal not in SUPER_LINE:
            ctx.error("super-recipe", "%s: %s is %s-graded, which has no Supercompressed line yet" % (rid, src, metal), file=path)
            continue
        if "ingredients" in data:  # shapeless (Gas Cylinders): four Compressed ones, one sheet block of the line, the old rest
            have = sorted(item_ids(i)[0] for i in data["ingredients"])
            want = sorted(
                ("%s:%s" % (MOD, src) if item_ids(i) == ["%s:%s" % (MOD, src[len("compressed_"):])]
                 else SHEETS[SUPER_LINE[metal]] if item_ids(i)[0] in [SHEETS[m] for m in SUPER_LINE] else item_ids(i)[0])
                for i in old.get("ingredients", []))
            if have != want:
                ctx.error("super-recipe", "%s: the shapeless recipe must be the Compressed one with the %s and the %s" %
                          (rid, src, SHEETS[SUPER_LINE[metal]]), file=path)
            continue
        key = data.get("key", {})
        pattern = "".join(data.get("pattern", []))
        centre = item_ids(key.get("X"))
        if centre != ["%s:%s" % (MOD, src)]:
            ctx.error("super-recipe", "%s: the centre (X) must be %s:%s, not %s" % (rid, MOD, src, centre), file=path)
        if item_ids(key.get("S")) != [SHEETS[SUPER_LINE[metal]]] or pattern.count("S") < 4:
            ctx.error("super-recipe", "%s: needs four %s (the %s line)" % (rid, SHEETS[SUPER_LINE[metal]], SUPER_LINE[metal]), file=path)
        for k, v in old.get("key", {}).items():
            if k in ("S", "X") or item_ids(v) == ["%s:%s" % (MOD, src[len("compressed_"):])] \
                    or item_ids(v) in [[SHEETS[m]] for m in SUPER_LINE]:
                continue  # the sheet block, and the base machine (X, or B in some recipes) that became the Compressed one
            if item_ids(v) != item_ids(key.get(k)):
                ctx.error("super-recipe", "%s: %s must be %s like the Compressed recipe (keeps the Thermal gate)" %
                          (rid, k, item_ids(v)), file=path)

    lang = ctx.lang()
    for state in sorted(states):
        if not state.startswith("supercompressed_"):
            continue
        if state.endswith("crushing_wheel_controller"):
            continue
        if not (DATA / "loot_table/blocks" / (state + ".json")).exists():
            ctx.error("super-asset", "%s has no loot table" % state)
        if not (ASSETS / "models/item" / (state + ".json")).exists():
            ctx.error("super-asset", "%s has no item model" % state)
        if "block.%s.%s" % (MOD, state) not in lang:
            ctx.error("super-asset", "%s has no lang name" % state)
        twin = ASSETS / "blockstates" / (state[len("super"):] + ".json")
        if twin.exists() and block_textures(ASSETS / "blockstates" / (state + ".json")) == block_textures(twin):
            ctx.error("super-look", "%s has the same textures as %s" % (state, twin.stem), file="tools/supercompressed/gen_supercompressed.py")


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
