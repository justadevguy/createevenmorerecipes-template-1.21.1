#!/usr/bin/env python3
"""Fluid Expansion II X6: Hydraulics. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x6_hydraulics.py

Blocks: hydraulic_line / steel_hydraulic_line, hydraulic_power_unit / steel_..., hydraulic_motor / steel_...,
hydraulic_accumulator, hydrostatic_press / compressed_hydrostatic_press. Writes, all deterministic (a rerun leaves
git status clean):
  assets/.../textures/block/hydraulics/*.png, textures/block/{hydrostatic_press,compressed_hydrostatic_press}/*.png
  assets/.../models/block/hydraulics/*.json, models/block/{hydrostatic_press,compressed_hydrostatic_press}/{block,head,item}.json
  assets/.../blockstates/<id>.json, models/item/<id>.json, data/.../loot_table/blocks/<id>.json
  data/.../recipe/crafting/fluids2/<id>.json         crafting recipes of the nine blocks
  mineable/pickaxe (appended), lang (one contiguous appended block of keys that are missing)
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, MOD, TEXTURES, box, child_model, create_texture, recolour,  # noqa: E402
                             save_texture, write_model)

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data"
MODID_DATA = DATA / MOD
LANG = ASSETS / "lang/en_us.json"

TEXDIR = "block/hydraulics"

AMBER_D = [(0.0, (40, 22, 6)), (0.5, (176, 112, 28)), (1.0, (244, 196, 96))]
AMBER_B = [(0.0, (60, 34, 8)), (0.5, (214, 146, 40)), (1.0, (255, 226, 140))]
CYAN_D = [(0.0, (8, 34, 44)), (0.5, (40, 134, 160)), (1.0, (150, 222, 236))]
CYAN_B = [(0.0, (10, 46, 58)), (0.5, (60, 170, 200)), (1.0, (190, 240, 250))]
PRESS_STEEL = [(0.0, (22, 30, 40)), (0.5, (92, 116, 140)), (1.0, (190, 210, 226))]
PRESS_COMPRESSED = [(0.0, (10, 30, 34)), (0.5, (40, 112, 120)), (1.0, (130, 200, 204))]

TIERS = ("cast_iron", "steel")
LINES = ["hydraulic_line", "steel_hydraulic_line"]
UNITS = ["hydraulic_power_unit", "steel_hydraulic_power_unit"]
MOTORS = ["hydraulic_motor", "steel_hydraulic_motor"]
ACC = "hydraulic_accumulator"
PRESSES = ["hydrostatic_press", "compressed_hydrostatic_press"]
BLOCKS = LINES + UNITS + MOTORS + [ACC] + PRESSES


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


def asset(path, data):
    write_json(ASSETS / path, data)


def mod(path):
    return "%s:%s" % (MOD, path)


def tex(name):
    return mod("%s/%s" % (TEXDIR, name))


def casing_image(tier, opening=False):
    from PIL import Image
    name = "%s_casing%s" % (tier, "_opening" if opening else "")
    return Image.open(TEXTURES / ("block/%s.png" % name)).convert("RGBA")


# ---- Textures -------------------------------------------------------------------------------------------------------

def textures():
    for tier in TIERS:
        unit, motor = (AMBER_D, CYAN_D) if tier == "cast_iron" else (AMBER_B, CYAN_B)
        for kind, ramp in (("unit", unit), ("motor", motor)):
            save_texture("%s/%s_%s_casing" % (TEXDIR, kind, tier), recolour(casing_image(tier), ramp))
            save_texture("%s/%s_%s_opening" % (TEXDIR, kind, tier), recolour(casing_image(tier, True), ramp))
        save_texture("%s/line_%s" % (TEXDIR, tier), recolour(casing_image(tier), unit))
    save_texture("%s/accumulator_body" % TEXDIR, recolour(casing_image("cast_iron"), AMBER_D))
    for pid, ramp in (("hydrostatic_press", PRESS_STEEL), ("compressed_hydrostatic_press", PRESS_COMPRESSED)):
        for name in ("side", "top", "bottom", "pole", "head"):
            save_texture("block/%s/%s" % (pid, name), recolour(create_texture("block/mechanical_press_" + name), ramp))


# ---- Models ---------------------------------------------------------------------------------------------------------

def line_models():
    """Core, one arm (pointing north) with a band, a cut collar (north), and the item model (core + two arms)."""
    base = {"body": tex("line_cast_iron"), "band": mod("block/cast_iron_sheet_block"), "particle": tex("line_cast_iron")}
    core = [box([4, 4, 4], [12, 12, 12], "#body", name="core")]
    arm = [box([5, 5, 0], [11, 11, 4], "#body", name="arm"),
           box([4.5, 4.5, 1], [11.5, 11.5, 2], "#band", name="band")]
    cut = [box([3, 3, 3], [13, 13, 4], "#band", name="collar")]
    item = (core + arm + [
        box([5, 5, 12], [11, 11, 16], "#body", name="arm_s"),
        box([4.5, 4.5, 14], [11.5, 11.5, 15], "#band", name="band_s")])
    for suffix, elements in (("core", core), ("arm", arm), ("cut", cut), ("item", item)):
        write_model("%s/line_%s" % (TEXDIR.replace("block/", "block/"), suffix), {
            "parent": "minecraft:block/block", "textures": base, "elements": elements})
    steel = {"body": tex("line_steel"), "band": mod("block/steel_sheet_block"), "particle": tex("line_steel")}
    for suffix in ("core", "arm", "cut", "item"):
        write_model("%s/steel_line_%s" % (TEXDIR, suffix), child_model(mod("%s/line_%s" % (TEXDIR, suffix)), steel))


def accumulator_model():
    e = [
        box([1, 0, 1], [15, 2, 15], "#band", name="foot"),
        box([2, 2, 2], [14, 12, 14], "#body", name="body"),
        box([1.5, 4, 1.5], [14.5, 5.5, 14.5], "#band", name="hoop_low"),
        box([1.5, 8, 1.5], [14.5, 9.5, 14.5], "#band", name="hoop_high"),
        box([4, 12, 4], [12, 15, 12], "#band", name="cap"),
        box([6, 15, 6], [10, 16, 10], "#body", name="valve"),
    ]
    write_model("%s/accumulator" % TEXDIR, {
        "parent": "minecraft:block/block",
        "textures": {"body": tex("accumulator_body"), "band": mod("block/cast_iron_sheet_block"),
                     "particle": tex("accumulator_body")},
        "elements": e})


def pillar_models():
    for kind in ("unit", "motor"):
        for tier in TIERS:
            name = ("%s_hydraulic_%s" % (tier, "power_unit" if kind == "unit" else "motor")) if tier == "steel" \
                else "hydraulic_%s" % ("power_unit" if kind == "unit" else "motor")
            casing = tex("%s_%s_casing" % (kind, tier))
            opening = tex("%s_%s_opening" % (kind, tier))
            write_model("%s/%s" % (TEXDIR, name), {
                "parent": "create:block/encased_shaft/block",
                "textures": {"casing": casing, "opening": opening, "particle": casing}})
            write_model("%s/%s_item" % (TEXDIR, name), {
                "parent": "create:block/encased_shaft/item", "textures": {"casing": casing, "opening": opening}})


def press_models():
    for pid in PRESSES:
        t = lambda n: mod("block/%s/%s" % (pid, n))  # noqa: E731
        block_tex = {"4": t("side"), "particle": t("side"), "gearbox": t("side"), "gearbox_top": t("side"),
                     "mechanical_press_top": t("top"), "mechanical_press_bottom": t("bottom")}
        write_model("block/%s/block" % pid, {"parent": "create:block/mechanical_press/block", "render_type": "minecraft:cutout_mipped",
                                               "textures": block_tex})
        write_model("block/%s/head" % pid, {"parent": "create:block/mechanical_press/head", "textures": {
            "mechanical_press_pole": t("pole"), "mechanical_press_head": t("head")}})
        write_model("block/%s/item" % pid, {"parent": "create:block/mechanical_press/item", "textures": {
            "8": t("side"), "particle": t("side"), "gearbox_top": t("side"), "gearbox": t("side"),
            "mechanical_press_top": t("top"), "mechanical_press_bottom": t("bottom"),
            "mechanical_press_pole": t("pole"), "mechanical_press_head": t("head")}})


def models():
    line_models()
    accumulator_model()
    pillar_models()
    press_models()


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": mod(block_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": mod("blocks/%s" % block_id),
    }


def blockstates():
    # Lines: multipart, a core always, an arm per LINK side and a collar per CUT side.
    rotations = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270},
                 "up": {"x": 270}, "down": {"x": 90}}
    for b in LINES:
        prefix = "steel_line" if b.startswith("steel") else "line"
        parts = [{"apply": {"model": mod("%s/%s_core" % (TEXDIR, prefix))}}]
        for side, rot in rotations.items():
            parts.append({"when": {side: "link"}, "apply": {"model": mod("%s/%s_arm" % (TEXDIR, prefix)), **rot}})
            parts.append({"when": {side: "cut"}, "apply": {"model": mod("%s/%s_cut" % (TEXDIR, prefix)), **rot}})
        asset("blockstates/%s.json" % b, {"multipart": parts})
        asset("models/item/%s.json" % b, {"parent": mod("%s/%s_item" % (TEXDIR, prefix))})
    for b in UNITS + MOTORS:
        model = mod("%s/%s" % (TEXDIR, b))
        asset("blockstates/%s.json" % b, {"variants": {
            "axis=x": {"model": model, "uvlock": True, "x": 90, "y": 90},
            "axis=y": {"model": model, "uvlock": True},
            "axis=z": {"model": model, "uvlock": True, "x": 90, "y": 180}}})
        asset("models/item/%s.json" % b, {"parent": mod("%s/%s_item" % (TEXDIR, b))})
    asset("blockstates/%s.json" % ACC, {"variants": {"": {"model": mod("%s/accumulator" % TEXDIR)}}})
    asset("models/item/%s.json" % ACC, {"parent": mod("%s/accumulator" % TEXDIR)})
    for b in PRESSES:
        variants = {}
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            v = {"model": mod("block/%s/block" % b)}
            if y:
                v["y"] = y
            variants["facing=" + facing] = v
        asset("blockstates/%s.json" % b, {"variants": variants})
        asset("models/item/%s.json" % b, {"parent": mod("block/%s/item" % b)})
    for b in BLOCKS:
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % b), loot(b))


# ---- Crafting recipes -----------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


THERMAL = item(mod("thermal_mechanism"))
CHEMICAL = item(mod("chemical_mechanism"))
CI_PLATES = tag("createevenmorerecipes:gated/plates/cast_iron")
ST_PLATES = tag("createevenmorerecipes:gated/plates/steel")
HYDRAULIC_BUCKET = item(mod("hydraulic_fluid_bucket"))


def shaped(result, pattern, key, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": mod(result)}}


def crafting():
    ci = {"P": CI_PLATES, "F": item(mod("cast_iron_fluid_pipe")), "S": item("create:shaft"), "M": THERMAL}
    st = {"P": ST_PLATES, "F": item(mod("steel_fluid_pipe")), "S": item("create:shaft"), "M": THERMAL,
          "C": CHEMICAL}
    out = {
        "hydraulic_power_unit": shaped("hydraulic_power_unit", ["PTP", "FSF", "PMP"], ci | {"T": item("create:fluid_tank")}),
        "steel_hydraulic_power_unit": shaped("steel_hydraulic_power_unit", ["PTP", "FSF", "CMP"],
                                             st | {"T": item("create:fluid_tank")}),
        "hydraulic_motor": shaped("hydraulic_motor", ["PGP", "FSF", "PMP"], ci | {"G": item("create:gearbox")}),
        "steel_hydraulic_motor": shaped("steel_hydraulic_motor", ["PGP", "FSF", "CMP"], st | {"G": item("create:gearbox")}),
        "hydraulic_line": {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item(mod("cast_iron_fluid_pipe")), item(mod("cast_iron_fluid_pipe")), item(mod("rubber"))],
            "result": {"count": 4, "id": mod("hydraulic_line")}},
        "steel_hydraulic_line": {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item(mod("steel_fluid_pipe")), item(mod("steel_fluid_pipe")), item(mod("rubber"))],
            "result": {"count": 4, "id": mod("steel_hydraulic_line")}},
        "hydraulic_accumulator": shaped("hydraulic_accumulator", ["PMP", "PTP", "PBP"], {
            "P": CI_PLATES, "M": THERMAL, "T": item("create:fluid_tank"), "B": HYDRAULIC_BUCKET}),
        "hydrostatic_press": shaped("hydrostatic_press", ["PMP", "CXB", "PPP"], {
            "P": ST_PLATES, "M": THERMAL, "C": CHEMICAL, "X": item("create:mechanical_press"), "B": HYDRAULIC_BUCKET}),
        "compressed_hydrostatic_press": shaped("compressed_hydrostatic_press", ["GMG", "SXS", "RSR"], {
            "S": item(mod("steel_sheet_block")), "X": item(mod("hydrostatic_press")), "M": THERMAL,
            "G": tag("createevenmorerecipes:gated/gears/steel"), "R": tag("createevenmorerecipes:gated/bolts/steel")}),
    }
    for name, recipe in out.items():
        write_json(MODID_DATA / ("recipe/crafting/fluids2/%s.json" % name), recipe)


# ---- Tags -----------------------------------------------------------------------------------------------------------

def append_tag(path, entries):
    data = json.loads(path.read_text(encoding="utf-8"))
    for e in entries:
        if e not in data["values"]:
            data["values"].append(e)
    write_json(path, data)


def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in BLOCKS])


# ---- Lang -----------------------------------------------------------------------------------------------------------

NAMES = {
    "hydraulic_line": "Hydraulic Line",
    "steel_hydraulic_line": "Steel Hydraulic Line",
    "hydraulic_power_unit": "Hydraulic Power Unit",
    "steel_hydraulic_power_unit": "Steel Hydraulic Power Unit",
    "hydraulic_motor": "Hydraulic Motor",
    "steel_hydraulic_motor": "Steel Hydraulic Motor",
    "hydraulic_accumulator": "Hydraulic Accumulator",
    "hydrostatic_press": "Hydrostatic Press",
    "compressed_hydrostatic_press": "Compressed Hydrostatic Press",
}


def lang_entries():
    L = {}
    for b, n in NAMES.items():
        L["block.%s.%s" % (MOD, b)] = n

    def tip(b, summary, *pairs):
        k = "block.%s.%s.tooltip." % (MOD, b)
        L[k + "summary"] = summary
        for i, (cond, beh) in enumerate(pairs, 1):
            L[k + "condition%d" % i] = cond
            L[k + "behaviour%d" % i] = beh

    unit_pairs = lambda impact, cap, net: (  # noqa: E731
        ("When powered by a shaft",
         "Turns the shaft's power into pressure in the lines it is joined to. It takes _%d SU per RPM_ and needs _Hydraulic Fluid_ in its tank." % impact),
        ("When it works",
         "Uses 1 mB of Hydraulic Fluid per _30 seconds_ of work (Synthetic Hydraulic Fluid lasts 5 times as long). The tank holds _%d mB_." % cap),
        ("When the network is too big",
         "A network of up to _%d_ blocks (lines and machines) works; a bigger one makes every Unit stop." % net))
    tip("hydraulic_power_unit",
        "A _shaft-driven pump_ that pushes Hydraulic Fluid through _Hydraulic Lines_ to Motors and Presses.",
        *unit_pairs(24, 2000, 64))
    tip("steel_hydraulic_power_unit",
        "A _Steel_ Power Unit: twice the power, a more efficient network and a bigger network limit.",
        *unit_pairs(48, 2000, 160))
    tip("hydraulic_line",
        "Carries hydraulic power between _Power Units, Motors, Accumulators and Presses_. The fluid stays in the machines.",
        ("When placed next to a machine or line",
         "Joins it. Machines never join each other: a line must be between them. Cast Iron lines limit a network to _64_ blocks."),
        ("When used with a Wrench on a side",
         "Cuts that side so it no longer joins, and joins it again on the next click."),
        ("When far from a Power Unit",
         "Loses _1%%_ of the network's efficiency for every _16_ blocks of line between the machine and the nearest Unit."))
    tip("steel_hydraulic_line",
        "A _Steel_ line: allows a network of up to _160_ blocks. A network with one Cast Iron line follows the Cast Iron limit.",
        ("When placed next to a machine or line", "Joins it, as the Cast Iron line does."),
        ("When used with a Wrench on a side", "Cuts that side, and joins it again on the next click."))

    def motor_pairs(base, rpm):
        return (
            ("When joined to a running network",
             "Turns at the Units' speed times its _ratio_ (1/2, 1 or 2, set in the value box) and offers the network's power, times _%d%%%%_ efficiency, shared between the Motors and the working Presses." % base),
            ("When the speed would be too high",
             "The ratio is lowered so it never goes over _%d RPM_ (or the server maximum)." % rpm),
            ("When the Units stop",
             "Each _Hydraulic Accumulator_ keeps the Motors turning for 5 more seconds, slowing down."))
    tip("hydraulic_motor",
        "A _generator_ that turns hydraulic power back into _rotation_. Its shaft goes through the block.",
        *motor_pairs(85, 128))
    tip("steel_hydraulic_motor",
        "A _Steel_ Motor: up to _256 RPM_ and a more efficient network.",
        *motor_pairs(92, 256))
    tip("hydraulic_accumulator",
        "Stores _1000 mB_ of Hydraulic Fluid and keeps Motors turning when the Power Units stop.",
        ("When the Units stop",
         "Each Accumulator holding at least 100 mB spends 100 mB to keep the Motors turning for _5 seconds_, slowing down. Up to _4_ Accumulators count per network."),
        ("When filled",
         "Accepts only Hydraulic Fluid (not Synthetic), from buckets and pipes, and never gives it back."))
    tip("hydrostatic_press",
        "Presses at _3 times_ the speed of a Mechanical Press, with no shaft: it is driven by a line.",
        ("When joined to a running network",
         "Runs Create pressing recipes (and basin packing) at 3 times the Mechanical Press speed that the network's power gives it, up to 512 RPM equivalent."),
        ("When it works",
         "Counts as a consumer and takes 20 SU per RPM of the network's power while it worked in the last 5 seconds."))
    tip("compressed_hydrostatic_press",
        "A _Compressed_ Hydrostatic Press: _6 times_ the speed of a Mechanical Press.",
        ("When joined to a running network",
         "Same as the Hydrostatic Press at 6 times the speed, up to 512 RPM equivalent."))

    # Goggles lines
    g = "createevenmorerecipes.hydraulics."
    L[g + "state.driving"] = "Driving the network"
    L[g + "state.no_fluid"] = "No hydraulic fluid"
    L[g + "state.no_line"] = "Not joined to a line"
    L[g + "state.oversize"] = "Network too big"
    L[g + "state.stalled"] = "Stalled: overloaded"
    L[g + "state.running"] = "Running"
    L[g + "state.holding"] = "Holding pressure"
    L[g + "state.no_drive"] = "No drive"
    L[g + "network"] = "Network: %s / %s blocks"
    L[g + "consumers"] = "Consumers: %s"
    L[g + "ratio"] = "Ratio: %s"
    L[g + "ratio.label"] = "Motor Ratio"
    L[g + "pressure"] = "Pressure: %s RPM"
    L[g + "efficiency"] = "Efficiency: %s%%"
    L[g + "accumulator.holds"] = "Holds for %s more stops"
    L[g + "press.speed"] = "Press speed: %s RPM (x%s)"

    # JEI info pages
    info = "createevenmorerecipes.info.fluids2."
    L[info + "hydraulic_power_unit"] = (
        "A shaft-driven pump for Hydraulic Lines. 24 SU per RPM, a 2000 mB tank of Hydraulic Fluid (1 mB per 30 s of work; "
        "Synthetic lasts 5 times as long). A network works up to 64 blocks with Cast Iron lines. The Motors' efficiency is "
        "85%% minus 1%% per 16 blocks from the nearest Unit.")
    L[info + "steel_hydraulic_power_unit"] = (
        "A Steel Power Unit: 48 SU per RPM, a 2000 mB tank, a network up to 160 blocks with Steel lines and 92%% base "
        "efficiency, minus 1%% per 16 blocks. Synthetic Hydraulic Fluid adds up to 3%% efficiency.")
    L[info + "hydraulic_line"] = (
        "Joins Power Units, Motors, Accumulators and Presses into one network (machines never touch each other directly). "
        "The Wrench cuts or restores one side. Crafted 4 at a time from 2 Cast Iron Fluid Pipes and Rubber.")
    L[info + "steel_hydraulic_line"] = (
        "The Steel line allows networks of up to 160 blocks; one Cast Iron line in a network limits it to 64. "
        "Crafted 4 at a time from 2 Steel Fluid Pipes and Rubber.")
    L[info + "hydraulic_motor"] = (
        "Turns hydraulic power into rotation at the Units' speed times a ratio of 1/2, 1 or 2 (value box), up to 128 RPM, "
        "at 85%% base efficiency. The power is shared between all Motors and the Presses that worked in the last 5 seconds.")
    L[info + "steel_hydraulic_motor"] = (
        "A Steel Motor: up to 256 RPM at 92%% base efficiency, ratio 1/2, 1 or 2.")
    L[info + "hydraulic_accumulator"] = (
        "Holds 1000 mB of Hydraulic Fluid. When the Units stop, each Accumulator with at least 100 mB spends 100 mB to keep "
        "the Motors turning for 5 seconds while they slow down. Up to 4 count per network.")
    L[info + "hydrostatic_press"] = (
        "Presses at 3 times the Mechanical Press speed, driven by a line instead of a shaft (20 SU per RPM of network power "
        "while it works). Runs Pressing and basin Packing recipes.")
    L[info + "compressed_hydrostatic_press"] = (
        "A Compressed Hydrostatic Press: 6 times the Mechanical Press speed, up to 512 RPM equivalent.")
    ds = "createevenmorerecipes.display_source.hydraulic_power_unit"
    L[ds] = "Hydraulic Power Unit"
    L[ds + ".mode"] = "Show"
    L[ds + ".mode.efficiency"] = "Base efficiency"
    L[ds + ".mode.fluid"] = "Fluid in the tank"
    L[ds + ".mode.network"] = "Network size"
    L[ds + ".mode.state"] = "State"
    L[ds + ".efficiency"] = "%s%% efficiency"
    L[ds + ".fluid"] = "%1$s / %2$s mB"
    L[ds + ".network"] = "%1$s / %2$s blocks"
    for st, text in (("driving", "Driving"), ("no_fluid", "No fluid"), ("no_line", "No line"), ("oversize", "Network too big"),
                     ("stalled", "Stalled")):
        L[ds + ".state." + st] = text
    return L


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in lang_entries().items():
        data.setdefault(k, v)
    write_json(LANG, data)


def main():
    textures()
    models()
    blockstates()
    crafting()
    tags()
    lang()
    print("Hydraulics X6: %d blocks" % len(BLOCKS))


if __name__ == "__main__":
    main()
