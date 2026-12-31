#!/usr/bin/env python3
"""Checks the hand-written assets of this mod for dangling references.

Usage (from the repo root; standard library only):

    python3 tools/check_assets.py [--only s] [--changed] [--no-warn]

Blocks listed in NO_ITEM / NO_LOOT (technical blocks, encased and glass pipes) are skipped.

Errors (`asset`): a blockstate model that doesn't exist, a model whose parent or texture (in our namespace) is
missing, a block (one with a blockstate) with no loot table or no item model, a loot table naming an item that has
no item model, a lang file that isn't valid JSON, a lang value with a bare % (only %s, %1$s and %% are allowed; a
bare one renders as "Format Error"), a fluid tier without one of the partial models its pipes, pump and valve draw
(TieredFluidPartials.java builds those paths from the tier prefix, so no JSON names them).
Warnings (`asset`): an item model (an item or a block) with no `item.<mod>.<id>` / `block.<mod>.<id>` lang entry.
"""

import json
import re
import sys

from _check_common import ASSETS, DATA, JAVA, MOD, TOOLS, cli, rel as repo_rel  # noqa: E402

NAME = "check_assets"
PREFIXES = ("asset",)  # finding ids this check emits (stale-allowlist detection)

# Blocks that are deliberately not items (and so need no item model), or deliberately have no loot table of their
# own. Suffixes match the encased and glass pipe variants of every fluid tier.
NO_ITEM_SUFFIXES = ("_encased_fluid_pipe", "_glass_fluid_pipe")
# Row-machine lane blocks: no item, no loot. One id per line so parallel branches can each add theirs.
LANES = (
    "parallel_hydrocracker_lane",
    "parallel_tar_still_lane",
    "routed_tar_still_lane",
    "routed_hydrocracker_lane",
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
sys.path.insert(0, str(TOOLS / "tables"))
from fluids_table import FLUIDS as TABLE_FLUIDS  # noqa: E402
# Fluid Expansion placeable fluids: liquid blocks have no item and no loot table.
FLUID_BLOCKS = (
    "crude_oil", "bitumen", "brine", "lye", "liquid_nitrogen", "sulfuric_acid", "molten_glass", "liquid_concrete",
    "heavy_crude", "oil_slick",  # Oil Works
    # Fluid Expansion II (tools/fluids2/fe2_fluids.py, flag P)
    "soul_oil", "napalm", "molasses", "sewage", "manure_slurry", "plaster", "cement_slurry", "epoxy_resin",
    "whitewash", "liquid_experience", "greek_fire", "acid_wash", "nether_brine", "liquid_helium",
    # Fluid Expansion III (tools/fluids3/fe3_fluids.py, flag P)
    "hot_spring_water", "thermal_mud",
    # chat 4 extras
    "warm_water", "chilled_water", "deep_brine", "scale_slurry", "sulfur_water", "geothermal_brine", "synthetic_crude",
    "charged_electrolyte", "hydrofluoric_acid", "fluorosulfuric_acid",
    # tools/tables/fluids_table.py, flag P
    *(f[0] for f in TABLE_FLUIDS if "P" in f[3].split(",")),
)
# Fluid Expansion F2: the upper frame block of each Pumpjack has no item (the lower block places it).
PUMPJACK_TOPS = ("pumpjack_top", "steel_pumpjack_top")
# Culinary: the planted block of every crop has no item (its seed or cuttings place it).
sys.path.insert(0, str(TOOLS / "culinary"))
from culinary_table import CROPS as CULINARY_CROPS, PERENNIALS as CULINARY_PERENNIALS  # noqa: E402
from culinary2_table import CROPS2 as CULINARY2_CROPS, PERENNIALS2 as CULINARY2_PERENNIALS  # noqa: E402
from crops_table import CROP_PLANTS  # noqa: E402
sys.path.insert(0, str(TOOLS / "frontier2"))
from f2_table import FIBRE_CROPS  # noqa: E402
CULINARY_PLANTS = {c[0] + "_plant" for c in CULINARY_CROPS + CULINARY2_CROPS} | {p[0] for p in CULINARY_PERENNIALS + CULINARY2_PERENNIALS} | {c[0] + "_plant" for c in FIBRE_CROPS}  # + Frontier + Workshop fibre crops
from machines_table import MACHINES as TABLE_MACHINES  # noqa: E402
LANES += tuple(p + m["id"] + "_lane" for m in TABLE_MACHINES if m.get("rows") for p in ("parallel_", "routed_", "compressed_parallel_"))
NO_ITEM = {"compressed_crushing_wheel_controller", "supercompressed_crushing_wheel_controller", "parallel_machine_part", "coffee_bush", *LANES, *FLUID_BLOCKS, *PUMPJACK_TOPS, *CULINARY_PLANTS, *CROP_PLANTS}
NO_LOOT = {"compressed_crushing_wheel_controller", "supercompressed_crushing_wheel_controller", "parallel_machine_part", *LANES, *FLUID_BLOCKS}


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


def check_model_ref(ctx, owner, ref, kind):
    path = own_strict(ref)
    if path is None:
        return
    if not ctx.has_file(ASSETS / "models" / (path + ".json")):
        ctx.error("asset", "%s: %s model %s does not exist" % (owner, kind, ref))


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


# Create's ComponentPartials (lower case): the folders of models/block/<tier>fluid_pipe/, one model per side in each.
PIPE_ATTACHMENTS = ("connection", "rim_connector", "rim", "drain")
SIDES = ("down", "up", "north", "south", "west", "east")


def check_tier_partials(ctx):
    """Every FluidTier has the partial models that TieredFluidPartials loads for it."""
    base = JAVA / "com/more_recipes/even_more_recipes/tiered_fluids"
    sources = ctx.java_files()
    tier_file, partial_file = base / "FluidTier.java", base / "client/TieredFluidPartials.java"
    tiers = re.findall(r'^\s+[A-Z_]+\("(\w+_)", Material\.\w+, (?:true|false)\)[,;]', sources.get(repo_rel(tier_file), ""), re.M)
    # Whole literal paths only; the steam engine's are skipped, since not every tier has an engine.
    fixed = [p for p in re.findall(r'partial\(tier, "([\w/]+)"\)', sources.get(repo_rel(partial_file), "")) if not p.startswith("steam_engine/")]
    if not tiers or not fixed:
        ctx.error("asset", "cannot read the tiers or partials from FluidTier.java / TieredFluidPartials.java: update check_tier_partials",
                  file=tier_file)
        return
    wanted = fixed + ["fluid_pipe/%s/%s" % (kind, side) for kind in PIPE_ATTACHMENTS for side in SIDES]
    for tier in tiers:
        missing = [p for p in wanted if not ctx.has_file(ASSETS / "models/block" / (tier + p + ".json"))]
        if missing:
            ctx.error("asset", "fluid tier %s: %d partial model(s) of TieredFluidPartials missing, first models/block/%s%s.json"
                      % (tier.rstrip("_"), len(missing), tier, missing[0]), key=tier.rstrip("_"))


def run(ctx):
    lang = ctx.lang()
    check_tier_partials(ctx)

    # Lang values are format strings (Component.translatable, Ponder's I18n.get): a bare % shows "Format Error".
    for key, value in lang.items():
        if isinstance(value, str) and "%" in re.sub(r"%(?:%|\d+\$s|s)", "", value):
            ctx.error("asset", "lang %s: bare %% (write %%%% for a literal percent sign)" % key)

    # Blockstates: models exist; loot table and item model exist.
    blocks = []
    for bs in ctx.files(ASSETS / "blockstates", ".json", deep=False):
        name = bs.stem
        blocks.append(name)
        state = ctx.load(bs)
        if state is None:
            continue
        for ref in blockstate_models(state):
            check_model_ref(ctx, "blockstates/%s.json" % name, ref, "blockstate")
        if name not in NO_LOOT and not ctx.has_file(DATA / "loot_table/blocks" / (name + ".json")):
            ctx.error("asset", "block %s has no loot table (loot_table/blocks/%s.json)" % (name, name))
        if (name not in NO_ITEM and not name.endswith(NO_ITEM_SUFFIXES)
                and not ctx.has_file(ASSETS / "models/item" / (name + ".json"))):
            ctx.error("asset", "block %s has no item model (models/item/%s.json)" % (name, name))

    # Models: parent and textures.
    for model in ctx.files(ASSETS / "models", ".json"):
        rel = model.relative_to(ASSETS).as_posix()
        data = ctx.load(model)
        if not isinstance(data, dict):
            continue
        parent = data.get("parent")
        if parent:
            check_model_ref(ctx, rel, parent, "parent")
        for key, tex in (data.get("textures") or {}).items():
            if not isinstance(tex, str) or tex.startswith("#"):
                continue
            path = own_strict(tex)
            if path is not None and not ctx.has_file(ASSETS / "textures" / (path + ".png")):
                ctx.error("asset", "%s: texture %s (%s) does not exist" % (rel, key, tex))
        # Vanilla's model loader rejects these and drops the whole model (only visible in the client log).
        for i, element in enumerate(data.get("elements") or []):
            angle = (element.get("rotation") or {}).get("angle")
            if angle is not None and angle not in (-45, -22.5, 0, 22.5, 45):
                ctx.error("asset", "%s: element %d rotation angle %s (only -45/-22.5/0/22.5/45 allowed)" % (rel, i, angle))
        for context, transform in (data.get("display") or {}).items():
            for key in ("rotation", "translation", "scale"):
                if key in (transform or {}) and not (isinstance(transform[key], list) and len(transform[key]) == 3):
                    ctx.error("asset", "%s: display.%s.%s must be a [x, y, z] array" % (rel, context, key))

    # Loot tables: the items they drop have an item model.
    for loot in ctx.files(DATA / "loot_table/blocks", ".json", deep=False):
        data = ctx.load(loot)
        text = json.dumps(data)
        for part in text.split('"name": "')[1:]:
            ref = part.split('"')[0]
            path = own_strict(ref)
            if path and not ctx.has_file(ASSETS / "models/item" / (path + ".json")):
                ctx.error("asset", "loot_table/blocks/%s: drops %s, which has no item model" % (loot.name, ref))

    # Lang: every item model should have a name.
    block_names = set(blocks)
    variants = set()  # models another item model switches to (compass needles): no items of their own
    for model in ctx.files(ASSETS / "models/item", ".json", deep=False):
        if '"overrides"' in ctx.json_text(model):
            variants.update(re.findall(r'"model":\s*"%s:item/([a-z0-9_/]+)"' % MOD, ctx.json_text(model)))
    for model in ctx.files(ASSETS / "models/item", ".json", deep=False):
        name = model.stem
        if name in variants:
            continue
        kind = "block" if name in block_names else "item"
        key = "%s.%s.%s" % (kind, MOD, name)
        if key not in lang:
            alt = "%s.%s.%s" % ("item" if kind == "block" else "block", MOD, name)
            if alt not in lang:
                ctx.warn("asset", "no lang entry %s for models/item/%s.json" % (key, name))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))
