#!/usr/bin/env python3
"""Small Items (components), chat 1: the data of the component machines (stdlib only).

Run from the repo root:  python3 tools/components/gen_components.py   (a rerun changes nothing)
Writes (all generated, never hand-edit):
  recipe/<component_assembly|precision_assembly>/<part>.json     one machine recipe per part (`comp_table.PARTS`)
  recipe/crafting/components/<machine>.json                      the machines' own crafting recipes
  tags/item/components.json, components/<kind>.json              every part (nested by kind)
  tags/item/components_items.json                                machines + parts (the advancement root's trigger)
  advancement/components/*.json                                  root, one per machine, one goal for the passive set, Circuit Board
It also CHECKS the rules and exits non-zero on a violation:
  1. parts are MACHINE-ONLY: no recipe outside `ALLOWED_CONSUMERS` (and the two machine types) takes a part or its tags;
  2. nothing here feeds the ore line and no part returns metal (parts have no recycling route);
  3. every Precision Assembler crafting recipe holds a Thermal Mechanism (the Thermal gate); the Component Assembler's holds no
     Bronze, Cast Iron, Steel, Blazesteel or Thermal Mechanism (Frontier-safe, it needs a Precision Mechanism);
  4. a machine recipe has at most four different inputs (the machine has four input slots).
Lang is `gen_components_lang.py`, icons / models are `gen_components_assets.py`.
"""
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import comp_table as T  # noqa: E402

ROOT = HERE.parent.parent
DATA = ROOT / "src/main/resources/data"
MOD = T.MOD
RECIPES = DATA / MOD / "recipe"
#: Directories (under recipe/) of recipes allowed to consume a component: hand-written-by-generator crafting recipes of the
#: new machines and gadgets. None returns metal, so nothing here can loop. Later chats add their dir to this list.
ALLOWED_CONSUMERS = ("crafting/components", "crafting/components_gadgets", "crafting/components_twins", "crafting/components_decor",
                     # Steel Variants' Magnetic Separator: each recipe returns less than its input cost, so no loop
                     "magnetic_separating",
                     # crafting that builds machines and the Motor Coil from parts
                     "crafting/steel_variants")
OWN_TYPE_DIRS = [m["type"] for m in T.MACHINES]


def write_json(path, data):
    text = json.dumps(data, indent=2) + "\n"
    if not path.exists() or path.read_text() != text:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text)


def machine_recipe(part):
    ingredients = []
    for entry in part["inputs"]:
        ingredients += T.ingredient_json(entry)
    return {"type": "%s:%s" % (MOD, T.machine(part["machine"])["type"]), "processing_time": part["time"],
            "ingredients": ingredients, "results": [{"id": "%s:%s" % (MOD, part["id"]), "count": part["count"]}]}


def shaped(pattern, key, result, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"id": "%s:%s" % (MOD, result), "count": count}}


def crafting():
    item = lambda i: {"item": i}  # noqa: E731
    comp = lambda i: {"item": "%s:%s" % (MOD, i)}  # noqa: E731
    return {
        # Brass tier, Frontier-safe: a Precision Mechanism, no Bronze / Cast Iron / Steel / Blazesteel / Thermal Mechanism
        "component_assembler": shaped(["BPB", "WCW", "BRB"], {
            "B": {"tag": "c:plates/brass"}, "P": item("create:precision_mechanism"), "W": comp("copper_wire"),
            "C": item("create:brass_casing"), "R": item("create:mechanical_press")}, "component_assembler"),
        # Thermal gate (chat 2): a Thermal Mechanism, two Relays (Precision Assembler parts) and a Mechanical Pump
        "vacuum_sealer": shaped(["BTB", "RCR", "BPB"], {
            "B": {"tag": "c:plates/brass"}, "T": comp("thermal_mechanism"), "R": comp("relay"),
            "C": item("create:brass_casing"), "P": item("create:mechanical_pump")}, "vacuum_sealer"),
        # Titanium + Thermal gate (chat 3): titanium plates, a Thermal Mechanism, a Microchip and a Logic Chip (FE4 chips) and
        # an Optic Lens (the armory's lens grinding)
        "photonics_bench": shaped(["TXT", "LCM", "TOT"], {
            "T": {"tag": MOD + ":gated/plates/titanium"}, "X": comp("thermal_mechanism"), "L": comp("logic_chip"),
            "C": item("create:brass_casing"), "M": comp("microchip"), "O": comp("optic_lens")}, "photonics_bench"),
        # Thermal gate: a Thermal Mechanism, and the passive parts of the Component Assembler
        "precision_assembler": shaped(["RCI", "FTM", "PBP"], {
            "R": comp("resistor"), "C": comp("capacitor"), "I": comp("inductor_coil"), "F": comp("fuse"),
            "T": comp("thermal_mechanism"), "M": comp("ferrite_magnet"), "P": item("create:precision_mechanism"),
            "B": item("create:brass_casing")}, "precision_assembler"),
    }


def advancement(adv_id, icon, criteria, parent=None, frame="task", background=None):
    display = {"icon": {"id": "%s:%s" % (MOD, icon)},
               "title": {"translate": "advancements.%s.components.%s.title" % (MOD, adv_id)},
               "description": {"translate": "advancements.%s.components.%s.description" % (MOD, adv_id)},
               "frame": frame, "show_toast": True, "announce_to_chat": parent is not None, "hidden": False}
    if background:
        display["background"] = background
    out = {"display": display, "criteria": criteria[0], "requirements": criteria[1]}
    if parent:
        out["parent"] = "%s:components/%s" % (MOD, parent)
    return out


def placed(block):
    return ({"got_it": {"trigger": "minecraft:placed_block", "conditions": {"location": [
        {"condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block)}]}}}, [["got_it"]])


def obtained_all(ids):
    criteria = {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "%s:%s" % (MOD, i)}]}}
                for i in ids}
    return criteria, [[i] for i in criteria]


def obtained(item_id):
    return obtained_all([item_id])


def advancements():
    root = ({"has_item": {"trigger": "minecraft:inventory_changed",
                          "conditions": {"items": [{"items": "#%s:components_items" % MOD}]}}}, [["has_item"]])
    passive = [p["id"] for p in T.PARTS if p["kind"] == "passive"]
    fluid = [p["id"] for p in T.PARTS if p["kind"] == "fluid"]
    optical = [p["id"] for p in T.PARTS if p["kind"] == "optical"]
    sensor = [p["id"] for p in T.PARTS if p["kind"] == "sensor"]
    return {
        "root": advancement("root", "resistor", root, background="minecraft:textures/block/green_concrete.png"),
        "component_assembler": advancement("component_assembler", "component_assembler", placed("component_assembler"), "root"),
        "passive_set": advancement("passive_set", "bare_pcb", obtained_all(passive), "component_assembler", frame="goal"),
        "precision_assembler": advancement("precision_assembler", "precision_assembler", placed("precision_assembler"),
                                           "component_assembler"),
        "circuit_board": advancement("circuit_board", "circuit_board", obtained("circuit_board"), "precision_assembler",
                                     frame="goal"),
        "servo_motor": advancement("servo_motor", "servo_motor", obtained("servo_motor"), "circuit_board", frame="goal"),
        "vacuum_sealer": advancement("vacuum_sealer", "vacuum_sealer", placed("vacuum_sealer"), "precision_assembler"),
        "fluid_set": advancement("fluid_set", "check_valve", obtained_all(fluid), "vacuum_sealer", frame="goal"),
        "photonics_bench": advancement("photonics_bench", "photonics_bench", placed("photonics_bench"), "precision_assembler"),
        "optical_set": advancement("optical_set", "laser_diode", obtained_all(optical), "photonics_bench", frame="goal"),
        "sensor_suite": advancement("sensor_suite", "gyroscope", obtained_all(sensor), "precision_assembler", frame="goal"),
        "multimeter": advancement("multimeter", "multimeter", obtained("multimeter"), "circuit_board"),
        "one_way_valve": advancement("one_way_valve", "one_way_valve", obtained("one_way_valve"), "fluid_set"),
        "governor_kit": advancement("governor_kit", "governor_kit", obtained_all(["servo_kit", "governor_kit"]), "servo_motor",
                                    frame="goal"),
        "precision_servo": advancement("precision_servo", "precision_servo", obtained("precision_servo"), "photonics_bench",
                                       frame="challenge"),
    }


def tags():
    out = {}
    for kind in T.KINDS:
        out["components/%s" % kind] = {"values": ["%s:%s" % (MOD, p["id"]) for p in T.PARTS if p["kind"] == kind]}
    out["components"] = {"values": ["#%s:components/%s" % (MOD, kind) for kind in T.KINDS]}
    out["components_items"] = {"values": ["%s:%s" % (MOD, m) for m in T.MACHINE_IDS] + ["%s:compressed_%s" % (MOD, m) for m in T.MACHINE_IDS]
                               + ["#%s:components" % MOD]
                               + ["%s:%s" % (MOD, g) for g in T.GADGET_IDS + T.KIT_IDS + T.DECOR_IDS]}
    return out


def check(files):
    errors = []
    part_ids = {"%s:%s" % (MOD, p["id"]) for p in T.PARTS}
    tag_ids = {"%s:components" % MOD, "%s:components_items" % MOD} | {"%s:components/%s" % (MOD, k) for k in T.KINDS}
    for part in T.PARTS:
        if len({(k, i) for k, i, _ in part["inputs"]}) > 4:
            errors.append("%s has more than four different inputs" % part["id"])
        if sum(c for _, _, c in part["inputs"]) > 16:
            errors.append("%s has more than 16 input items" % part["id"])
        for kind, ident, _ in part["inputs"]:
            if kind == "tag" and ident.startswith("c:") and any(m in ident for m in
                                                                 ("steel", "bronze", "cast_iron", "blazesteel", "titanium")):
                errors.append("%s uses an ungated metal tag %s (use createevenmorerecipes:gated/...)" % (part["id"], ident))
    for path in sorted(RECIPES.rglob("*.json")):
        rel = path.relative_to(RECIPES)
        if rel.parts[0] in OWN_TYPE_DIRS or any(rel.as_posix().startswith(a + "/") for a in ALLOWED_CONSUMERS):
            continue
        text = path.read_text()
        hits = [t for t in part_ids | tag_ids if '"%s"' % t in text or '"#%s"' % t in text]
        if hits:
            errors.append("CONSUMER %s takes a component (%s): the parts are machine-only; list the dir in ALLOWED_CONSUMERS "
                          "only with a loop check" % (rel, hits[0]))
        if rel.parts[0] in ("ore", "refinery", "alloy", "gem") and any(pid in text for pid in part_ids):
            errors.append("ORE LINE %s" % rel)
    gated = ("steel", "bronze", "cast_iron", "blazesteel", "galvanized", "titanium", "cryosteel")
    pa = json.dumps(files[RECIPES / "crafting/components/precision_assembler.json"])
    vs = json.dumps(files[RECIPES / "crafting/components/vacuum_sealer.json"])
    ca = json.dumps(files[RECIPES / "crafting/components/component_assembler.json"])
    pb = json.dumps(files[RECIPES / "crafting/components/photonics_bench.json"])
    if "thermal_mechanism" not in pb or "gated/plates/titanium" not in pb:
        errors.append("the Photonics Bench's crafting recipe must hold a Thermal Mechanism and titanium plates")
    if "thermal_mechanism" not in pa:
        errors.append("the Precision Assembler's crafting recipe must hold a Thermal Mechanism (Thermal gate)")
    if "thermal_mechanism" not in vs:
        errors.append("the Vacuum Sealer's crafting recipe must hold a Thermal Mechanism (Thermal gate)")
    if "thermal_mechanism" in ca or any(g in ca for g in gated):
        errors.append("the Component Assembler's crafting recipe must stay Frontier-safe (no gated metal, no Thermal Mechanism)")
    return errors


def main():
    files = {}
    for part in T.PARTS:
        files[RECIPES / T.machine(part["machine"])["type"] / (part["id"] + ".json")] = machine_recipe(part)
    for mid, data in crafting().items():
        files[RECIPES / "crafting/components" / (mid + ".json")] = data
    for name, data in tags().items():
        files[DATA / MOD / "tags/item" / (name + ".json")] = data
    for aid, data in advancements().items():
        files[DATA / MOD / "advancement/components" / (aid + ".json")] = data
    errors = check(files)
    if errors:
        print("gen_components: FAILED\n  " + "\n  ".join(errors))
        return 1
    for path, data in files.items():
        write_json(path, data)
    keep = set(files)
    for d in OWN_TYPE_DIRS + ["crafting/components"]:
        for path in (RECIPES / d).glob("*.json"):
            if path not in keep:
                path.unlink()
    print("gen_components: %d parts, %d machines, %d files" % (len(T.PARTS), len(T.MACHINES), len(files)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
