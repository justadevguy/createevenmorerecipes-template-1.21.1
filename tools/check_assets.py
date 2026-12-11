#!/usr/bin/env python3
"""Checks the hand-written assets of this mod for dangling references.

Usage (from the repo root; standard library only):

    python3 tools/check_assets.py [--only <substring>]

Blocks listed in NO_ITEM / NO_LOOT (technical blocks, encased and glass pipes) are skipped.

Errors (exit code 1): a blockstate model that doesn't exist, a model whose parent or texture (in our namespace) is
missing, a block (one with a blockstate) with no loot table or no item model, a loot table naming an item that has
no item model, a lang file that isn't valid JSON, a lang value with a bare % (only %s, %1$s and %% are allowed; a
bare one renders as "Format Error").
Warnings: an item model (an item or a block) with no `item.<mod>.<id>` / `block.<mod>.<id>` lang entry.

--only filters the report to ids/paths containing the substring (the checks still run over everything).
"""

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data" / MOD

errors = []
warnings = []

# Blocks that are deliberately not items (and so need no item model), or deliberately have no loot table of their
# own. Suffixes match the encased and glass pipe variants of every fluid tier.
NO_ITEM_SUFFIXES = ("_encased_fluid_pipe", "_glass_fluid_pipe")
# Row-machine lane blocks: no item, no loot. One id per line so parallel branches can each add theirs.
LANES = (
    "parallel_mold_row_lane",
    "routed_mold_row_lane",
    "parallel_coil_winder_lane",
    "routed_coil_winder_lane",
    "parallel_injection_molder_lane",
    "routed_injection_molder_lane",
    "parallel_amalgamator_lane",
    "routed_amalgamator_lane",
    "parallel_charge_infuser_lane",
    "routed_charge_infuser_lane",
    "parallel_cinnabar_retort_lane",
    "routed_cinnabar_retort_lane",
    "parallel_mercury_still_lane",
    "routed_mercury_still_lane",
    "parallel_stabilizing_bath_lane",
    "routed_stabilizing_bath_lane",
    "parallel_crystal_growth_chamber_lane",
    "parallel_dip_tank_lane",
    "routed_dip_tank_lane",
    "parallel_fermentation_vat_lane",
    "routed_fermentation_vat_lane",
    "parallel_chemical_reactor_lane",
    "parallel_electrolyzer_lane",
    "routed_chemical_reactor_lane",
    "routed_electrolyzer_lane",
    "parallel_brewing_kettle_lane",
    "parallel_sewage_digester_lane",
    "routed_sewage_digester_lane",
    "routed_brewing_kettle_lane",
    "parallel_pharmacy_reactor_lane",
    "routed_pharmacy_reactor_lane",
    "parallel_acid_etcher_lane",
    "routed_acid_etcher_lane",
    "parallel_solvent_extractor_lane",
    "routed_solvent_extractor_lane",
    # Oil Works S1
    "parallel_fluid_catalytic_cracker_lane",
    "routed_fluid_catalytic_cracker_lane",
    "parallel_fuel_blending_tank_lane",
    "routed_fuel_blending_tank_lane",
)
# Fluid Expansion placeable fluids: liquid blocks have no item and no loot table.
FLUID_BLOCKS = (
    "crude_oil", "bitumen", "brine", "lye", "liquid_nitrogen", "sulfuric_acid", "molten_glass", "liquid_concrete",
    "heavy_crude", "oil_slick",  # Oil Works
    # Fluid Expansion II (tools/fluids2/fe2_fluids.py, flag P)
    "soul_oil", "napalm", "molasses", "sewage", "manure_slurry", "plaster", "cement_slurry", "epoxy_resin",
    "whitewash", "liquid_experience", "greek_fire", "acid_wash", "nether_brine", "liquid_helium",
)
# Fluid Expansion F2: the upper frame block of each Pumpjack has no item (the lower block places it).
PUMPJACK_TOPS = ("pumpjack_top", "steel_pumpjack_top")
NO_ITEM = {"compressed_crushing_wheel_controller", "parallel_machine_part", "coffee_bush", *LANES, *FLUID_BLOCKS, *PUMPJACK_TOPS}
NO_LOOT = {"compressed_crushing_wheel_controller", "parallel_machine_part", *LANES, *FLUID_BLOCKS}


def load(path):
    try:
        with open(path, encoding="utf-8") as f:
            return json.load(f)
    except (OSError, ValueError) as e:
        errors.append("%s: cannot read (%s)" % (path.relative_to(ROOT), e))
        return None


def own(ref):
    """The path part of a resource location in our namespace, or None if it is another namespace."""
    if ":" in ref:
        ns, path = ref.split(":", 1)
        return path if ns == MOD else None
    return ref  # no namespace means minecraft for models/textures; callers handle that


def own_strict(ref):
    if ":" not in ref:
        return None
    return own(ref)


def check_model_ref(owner, ref, kind):
    path = own_strict(ref)
    if path is None:
        return
    if not (ASSETS / "models" / (path + ".json")).exists():
        errors.append("%s: %s model %s does not exist" % (owner, kind, ref))


def blockstate_models(state):
    """Every model reference in a blockstate (variants and multipart, single or list)."""
    refs = []

    def collect(entry):
        if isinstance(entry, list):
            for e in entry:
                collect(e)
        elif isinstance(entry, dict) and "model" in entry:
            refs.append(entry["model"])

    for v in (state.get("variants") or {}).values():
        collect(v)
    for part in state.get("multipart") or []:
        collect(part.get("apply"))
    return refs


def main():
    only = sys.argv[sys.argv.index("--only") + 1] if "--only" in sys.argv else None

    lang = load(ASSETS / "lang/en_us.json") or {}

    # Lang values are format strings (Component.translatable, Ponder's I18n.get): a bare % shows "Format Error".
    for key, value in lang.items():
        if isinstance(value, str) and "%" in re.sub(r"%(?:%|\d+\$s|s)", "", value):
            errors.append("lang %s: bare %% (write %%%% for a literal percent sign)" % key)

    # Blockstates: models exist; loot table and item model exist.
    blocks = []
    for bs in sorted((ASSETS / "blockstates").glob("*.json")):
        name = bs.stem
        blocks.append(name)
        state = load(bs)
        if state is None:
            continue
        for ref in blockstate_models(state):
            check_model_ref("blockstates/%s.json" % name, ref, "blockstate")
        if name not in NO_LOOT and not (DATA / "loot_table/blocks" / (name + ".json")).exists():
            errors.append("block %s has no loot table (loot_table/blocks/%s.json)" % (name, name))
        if (name not in NO_ITEM and not name.endswith(NO_ITEM_SUFFIXES)
                and not (ASSETS / "models/item" / (name + ".json")).exists()):
            errors.append("block %s has no item model (models/item/%s.json)" % (name, name))

    # Models: parent and textures.
    for model in sorted((ASSETS / "models").rglob("*.json")):
        rel = model.relative_to(ASSETS).as_posix()
        data = load(model)
        if not isinstance(data, dict):
            continue
        parent = data.get("parent")
        if parent:
            check_model_ref(rel, parent, "parent")
        for key, tex in (data.get("textures") or {}).items():
            if not isinstance(tex, str) or tex.startswith("#"):
                continue
            path = own_strict(tex)
            if path is not None and not (ASSETS / "textures" / (path + ".png")).exists():
                errors.append("%s: texture %s (%s) does not exist" % (rel, key, tex))
        # Vanilla's model loader rejects these and drops the whole model (only visible in the client log).
        for i, element in enumerate(data.get("elements") or []):
            angle = (element.get("rotation") or {}).get("angle")
            if angle is not None and angle not in (-45, -22.5, 0, 22.5, 45):
                errors.append("%s: element %d rotation angle %s (only -45/-22.5/0/22.5/45 allowed)" % (rel, i, angle))
        for context, transform in (data.get("display") or {}).items():
            for key in ("rotation", "translation", "scale"):
                if key in (transform or {}) and not (isinstance(transform[key], list) and len(transform[key]) == 3):
                    errors.append("%s: display.%s.%s must be a [x, y, z] array" % (rel, context, key))

    # Loot tables: the items they drop have an item model.
    for loot in sorted((DATA / "loot_table/blocks").glob("*.json")):
        data = load(loot)
        text = json.dumps(data)
        for part in text.split('"name": "')[1:]:
            ref = part.split('"')[0]
            path = own_strict(ref)
            if path and not (ASSETS / "models/item" / (path + ".json")).exists():
                errors.append("loot_table/blocks/%s: drops %s, which has no item model" % (loot.name, ref))

    # Lang: every item model should have a name.
    block_names = set(blocks)
    for model in sorted((ASSETS / "models/item").glob("*.json")):
        name = model.stem
        kind = "block" if name in block_names else "item"
        key = "%s.%s.%s" % (kind, MOD, name)
        if key not in lang:
            alt = "%s.%s.%s" % ("item" if kind == "block" else "block", MOD, name)
            if alt not in lang:
                warnings.append("no lang entry %s for models/item/%s.json" % (key, name))

    def shown(lines):
        return [l for l in lines if only is None or only in l]

    for l in shown(errors):
        print("ERROR  ", l)
    for l in shown(warnings):
        print("WARNING", l)
    print("%d error(s), %d warning(s)%s" % (len(shown(errors)), len(shown(warnings)),
                                            "" if only is None else " (filtered by %r)" % only))
    sys.exit(1 if shown(errors) else 0)


if __name__ == "__main__":
    main()
