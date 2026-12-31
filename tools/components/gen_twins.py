#!/usr/bin/env python3
"""Small Items (components), chat 5: the Compressed twins of the four component machines (stdlib only).

Run from the repo root:  python3 tools/components/gen_twins.py   (a rerun changes nothing)
Writes (all generated, never hand-edit):
  models/block/components/compressed_<id>/{block,rotor,item}.json, models/item/compressed_<id>.json, blockstates/compressed_<id>.json,
  loot_table/blocks/compressed_<id>.json   (the base machine's look with a titanium plate)
  recipe/crafting/components_twins/compressed_<id>.json   (base machine + Thermal Mechanism + Servo Motor + Circuit Boards + Titanium Sheet Blocks)
  advancement/components/compressed_set.json
  lang keys (through tools/lang_add.py)
Hand-written: `mineable/pickaxe` entries (tag_add.py), `tools/gates.json` pattern, `Components.java` (twin loop).
Numbers (2x speed, 16 runs, 12 outputs, 8x stress) are the Compressed machine rules of `MachineLayout.compressed()`.
"""
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "smallparts"))
import comp_table as T  # noqa: E402
import gen_components as G  # noqa: E402
import gen_components_assets as C  # noqa: E402
import gen_smallparts_extras as X  # noqa: E402

ROOT = HERE.parent.parent
MOD = T.MOD
ASSETS, DATA = C.ASSETS, C.DATA
RECIPES = DATA / "recipe/crafting/components_twins"
PLATE = MOD + ":block/titanium_sheet_block"


def recipes():
    out = {}
    for m in T.MACHINES:
        tid = "compressed_" + m["id"]
        out[tid] = G.shaped(["CTC", "SXS", "CHC"], {
            "C": {"item": MOD + ":circuit_board"}, "T": {"item": MOD + ":thermal_mechanism"},
            "S": {"item": MOD + ":titanium_sheet_block"}, "X": {"item": "%s:%s" % (MOD, m["id"])},
            "H": {"item": MOD + ":servo_motor"}}, tid)
    return out


def assets():
    for m in T.MACHINES:
        tid = "compressed_" + m["id"]
        base = ASSETS / "models/block/components" / tid
        tex = dict(C.machine_textures(m), plate=PLATE)
        C.A.write_json(base / "block.json", {"parent": "minecraft:block/block", "textures": tex, "elements": C.A.body_elements()})
        C.A.write_json(base / "rotor.json", {"parent": "minecraft:block/block", "textures": tex,
                                             "elements": C.A.rotor_elements(m["rotor"])})
        C.A.write_json(base / "item.json", {"parent": "minecraft:block/block", "textures": tex,
                                            "elements": C.A.body_elements() + C.A.rotor_elements(m["rotor"]),
                                            "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.6, 0.6, 0.6]},
                                                        "fixed": {"scale": [0.5, 0.5, 0.5]}}})
        C.A.write_json(ASSETS / "models/item" / (tid + ".json"), {"parent": "%s:block/components/%s/item" % (MOD, tid)})
        C.A.write_json(ASSETS / "blockstates" / (tid + ".json"),
                       {"variants": {"": {"model": "%s:block/components/%s/block" % (MOD, tid)}}})
        C.A.write_json(DATA / "loot_table/blocks" / (tid + ".json"), X.self_drop(tid))


def advancement():
    ids = ["compressed_" + m["id"] for m in T.MACHINES]
    crit = {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "%s:%s" % (MOD, i)}]}} for i in ids}
    return G.advancement("compressed_set", "compressed_component_assembler", (crit, [list(crit)]), "precision_assembler", frame="goal")


def lang():
    kv = []
    for m in T.MACHINES:
        tid, name = "compressed_" + m["id"], m["name"]
        kv += [("block.%s.%s" % (MOD, tid), "Compressed " + name),
               ("block.%s.%s.tooltip.summary" % (MOD, tid), "The Compressed version of the %s: _twice as fast_, working _16 runs_ at once." % name),
               ("block.%s.%s.tooltip.condition1" % (MOD, tid), "When turned from below (_8x the stress_ of the base machine)"),
               ("block.%s.%s.tooltip.behaviour1" % (MOD, tid), "Same recipes and filter as the base machine, 2x the speed, up to 16 runs per cycle and 12 output slots."),
               ("%s.info.components.%s" % (MOD, tid), "The Compressed %s makes exactly what the base machine makes: the same recipes, the same filter on top. It runs twice as fast, works up to 16 runs per cycle on a whole stack of stock and has 12 output slots, for 8 times the stress. It is built from the base machine, 2 Titanium Sheet Blocks, 4 Circuit Boards, a Thermal Mechanism and a Servo Motor." % name)]
    kv += [("advancements.%s.components.compressed_set.title" % MOD, "Mass Production"),
           ("advancements.%s.components.compressed_set.description" % MOD, "Obtain every Compressed component machine: twice as fast, sixteen runs at a time")]
    cmd = [sys.executable, str(ROOT / "tools/lang_add.py")] + ["%s=%s" % pair for pair in kv]
    out = subprocess.run(cmd, capture_output=True, text=True)
    print(out.stdout.strip().splitlines()[-1] if out.stdout.strip() else out.stderr.strip())
    return out.returncode


def main():
    files = {RECIPES / (k + ".json"): v for k, v in recipes().items()}
    files[DATA / "advancement/components/compressed_set.json"] = advancement()
    for path, data in files.items():
        G.write_json(path, data)
    assets()
    rc = lang()
    print("gen_twins: %d twins" % len(T.MACHINES))
    return rc


if __name__ == "__main__":
    sys.exit(main())
