#!/usr/bin/env python3
"""Carbon Steel fluid tier and canister (Industry IV chat 8): assets, loot, recipes, tags, advancement, lang.

Usage (repo root, needs Pillow):  python3 tools/industry4/gen_carbon_steel_fluids.py     (a rerun must leave `git status` clean)

`FluidTier.CARBON_STEEL` (`carbon_steel_`, grade 7) and `COMPRESSED_CARBON_STEEL` (`compressed_carbon_steel_`, 70x) sit between Titanium
(6) and Blazesteel (8); `Canisters.CARBON_STEEL` holds 224 buckets. Every block / item / model / loot file is a copy of the Titanium
tier's with `titanium_` -> `carbon_steel_` (9 blocks per tier: tank, steam engine, pipe, encased pipe, glass pipe, pump, smart pipe, valve, smart
pump). Textures are the Steel fluid sets and canister gradient-mapped onto the Carbon Steel ramp of the alloy generators (grey pixels only,
like `tools/frontier/gen_galvanized_fluid_textures.py`).
Recipes (`recipe/crafting/`): `carbon_steel_<X>` = `titanium_<X>` + `#gated/plates/carbon_steel` + Thermal Mechanism + 2 `#gated/bolts/carbon_steel`
(tank, valve, pump, steam engine; pipes 8 Titanium pipes + 1 sheet -> 8; smart pipe sheet + mechanism), `bulk_carbon_steel_<X>`, Compressed
routes (base and `_from_compressed_titanium`), Smart Mechanical Pump routes, the canister. The Blazesteel chain now starts from Carbon
Steel: `blazesteel_<X>` and `compressed_blazesteel_<X>_from_compressed_carbon_steel` (renamed from `_from_compressed_titanium`) and the
Blazesteel Smart Pump upgrades. Fabrication's Extruder pipe chain is NOT changed (Carbon Steel is not a Fabrication metal).
Owns: everything named above plus the tag entries, `advancement/fluids/carbon_steel_fluid_set.json` and the lang keys (through
tools/lang_add.py). Run after `tools/titanium/gen_titanium_recipes.py` and `tools/industry4/gen_carbon_steel_decor.py`.
"""
from __future__ import annotations

import importlib.util
import json
import re
import subprocess
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data"
CEMR = DATA / MOD
REC = CEMR / "recipe"
TEX = ASSETS / "textures"

# The Galvanized generator's recolouring functions (its module only defines them; main() is guarded); only the ramp differs.
_spec = importlib.util.spec_from_file_location("gen_galvanized_fluid_textures", ROOT / "tools/frontier/gen_galvanized_fluid_textures.py")
galv = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(galv)
# Same ramp as `carbon_steel` in tools/alloys/gen_alloy_assets.py, lifted a little so the tanks do not go black.
galv.RAMP = [(0.0, (0x1E, 0x26, 0x38)), (0.30, (0x34, 0x44, 0x62)), (0.65, (0x56, 0x6C, 0x94)), (1.0, (0x9E, 0xB4, 0xD6))]

# Block ids of one tier (without the tier prefix).
PARTS = ("fluid_tank", "steam_engine", "fluid_pipe", "encased_fluid_pipe", "glass_fluid_pipe", "mechanical_pump",
         "smart_fluid_pipe", "fluid_valve", "smart_mechanical_pump")
PREFIXES = ("", "compressed_")
TEXTURE_SETS = ("fluid_tank", "fluid_pipe", "steam_engine")
CANISTER_BUCKETS = 224
CS = "carbon_steel_"


def write_json(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def m(name: str) -> str:
    return f"{MOD}:{name}"


def ti_to_cs(text: str) -> str:
    return text.replace("titanium_", CS).replace("Titanium", "Carbon Steel")


def all_ids() -> list[str]:
    """Every block id of the two Carbon Steel tiers."""
    return [f"{pre}{CS}{part}" for pre in PREFIXES for part in PARTS]


# ---- Assets --------------------------------------------------------------------------------------------------------

def copy_text(src: Path, dst: Path) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_text(ti_to_cs(src.read_text(encoding="utf-8")), encoding="utf-8")


def textures() -> None:
    for pre in PREFIXES:
        pairs = []
        for folder in TEXTURE_SETS:
            for src in sorted((TEX / "block" / f"{pre}steel_{folder}").glob("*.png")):
                pairs.append((src, TEX / "block" / f"{pre}{CS}{folder}" / src.name))
        pairs.append((TEX / f"block/smart_pump/{pre}steel_pump.png", TEX / f"block/smart_pump/{pre}{CS}pump.png"))
        if not pre:
            pairs.append((TEX / "item/steel_canister.png", TEX / f"item/{CS}canister.png"))
        galv.recolour_set(pairs)


def assets() -> None:
    for pre in PREFIXES:
        for part in PARTS:
            src_id, dst_id = f"{pre}titanium_{part}", f"{pre}{CS}{part}"
            # Encased and glass pipes have no item model (they are not items); every block has a blockstate and a loot table.
            for rel in (f"blockstates/{src_id}.json", f"models/item/{src_id}.json"):
                if (ASSETS / rel).exists():
                    copy_text(ASSETS / rel, ASSETS / rel.replace(src_id, dst_id))
            copy_text(CEMR / f"loot_table/blocks/{src_id}.json", CEMR / f"loot_table/blocks/{dst_id}.json")
            folder = ASSETS / "models/block" / src_id
            if folder.is_dir():
                for p in sorted(folder.rglob("*.json")):  # the pipe has subfolders: rim/, drain/, connection/, rim_connector/
                    copy_text(p, ASSETS / "models/block" / dst_id / p.relative_to(folder))
    copy_text(ASSETS / "models/item/titanium_canister.json", ASSETS / f"models/item/{CS}canister.json")


# ---- Recipes -------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def shaped(pattern, key, result_id, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": result_id}}


def shapeless(ingredients, result_id, count=1):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
            "result": {"count": count, "id": result_id}}


def recipes() -> None:
    plate = tag(m("gated/plates/carbon_steel"))
    bolt = tag(m("gated/bolts/carbon_steel"))
    block = item(m("carbon_steel_sheet_block"))
    mech = item(m("thermal_mechanism"))

    def ti(part):
        return item(m(f"titanium_{part}"))

    def cti(part):
        return item(m(f"compressed_titanium_{part}"))

    def w(path, data):
        write_json(REC / f"crafting/{path}.json", data)

    # Canister (224 B): the Titanium Canister's pattern.
    w(f"{CS}canister", shaped(["MS ", "STS", " B "], {"S": plate, "T": item("create:fluid_tank"), "B": block, "M": mech}, m(f"{CS}canister")))

    # Base tier, from Titanium
    for part in ("fluid_tank", "steam_engine", "mechanical_pump", "fluid_valve"):
        w(f"{CS}{part}", shapeless([ti(part), plate, mech, bolt, bolt], m(f"{CS}{part}")))
        w(f"bulk_{CS}{part}", shapeless([mech] + [ti(part)] * 4 + [bolt, plate, plate, plate], m(f"{CS}{part}"), count=4))
    w(f"{CS}fluid_pipe", shaped(["PPP", "PSP", "PPP"], {"P": ti("fluid_pipe"), "S": plate}, m(f"{CS}fluid_pipe"), count=8))
    w(f"{CS}smart_fluid_pipe", shapeless([ti("smart_fluid_pipe"), plate, mech], m(f"{CS}smart_fluid_pipe")))

    # Compressed tier: base route and from Compressed Titanium
    w(f"compressed_{CS}fluid_tank", shaped(["MS ", "BBB", "RS "], {"S": block, "B": tag("c:barrels/wooden"), "M": mech, "R": bolt},
                                           m(f"compressed_{CS}fluid_tank")))
    for part in ("steam_engine", "mechanical_pump", "smart_fluid_pipe", "fluid_valve"):
        w(f"compressed_{CS}{part}", shapeless([item(m(f"{CS}{part}")), block], m(f"compressed_{CS}{part}")))
    w(f"compressed_{CS}fluid_pipe", shaped(["PPP", "PSP", "PPP"], {"P": item(m(f"{CS}fluid_pipe")), "S": block},
                                          m(f"compressed_{CS}fluid_pipe"), count=8))
    for part in ("fluid_tank", "steam_engine", "mechanical_pump", "fluid_valve"):
        w(f"compressed_{CS}{part}_from_compressed_titanium", shapeless([cti(part), block, bolt, bolt], m(f"compressed_{CS}{part}")))
    w(f"compressed_{CS}smart_fluid_pipe_from_compressed_titanium", shapeless([cti("smart_fluid_pipe"), block, mech],
                                                                              m(f"compressed_{CS}smart_fluid_pipe")))
    w(f"compressed_{CS}fluid_pipe_from_compressed_titanium", shaped(["PPP", "PSP", "PPP"], {"P": cti("fluid_pipe"), "S": block},
                                                                    m(f"compressed_{CS}fluid_pipe"), count=8))

    # Smart Mechanical Pumps
    w(f"smart_pump/{CS}smart_mechanical_pump",
      shapeless([item(m(f"{CS}mechanical_pump")), item(m(f"{CS}smart_fluid_pipe"))], m(f"{CS}smart_mechanical_pump")))
    w(f"smart_pump/compressed_{CS}smart_mechanical_pump",
      shapeless([item(m(f"compressed_{CS}mechanical_pump")), item(m(f"compressed_{CS}smart_fluid_pipe"))],
                m(f"compressed_{CS}smart_mechanical_pump")))
    w(f"smart_pump/upgrade/smart_{CS}mechanical_pump",
      shapeless([ti("smart_mechanical_pump"), plate, mech, bolt, bolt], m(f"{CS}smart_mechanical_pump")))
    w(f"smart_pump/upgrade/smart_compressed_{CS}mechanical_pump",
      shapeless([item(m(f"{CS}smart_mechanical_pump")), block], m(f"compressed_{CS}smart_mechanical_pump")))
    w(f"smart_pump/upgrade/smart_compressed_{CS}mechanical_pump_from_compressed_titanium",
      shapeless([cti("smart_mechanical_pump"), block, mech, bolt, bolt], m(f"compressed_{CS}smart_mechanical_pump")))

    blazesteel_gate()


def blazesteel_gate() -> None:
    """Blazesteel's fluid tier now upgrades from Carbon Steel instead of Titanium (idempotent: every file is rewritten from its current text)."""
    crafting = REC / "crafting"
    for part in ("fluid_tank", "steam_engine", "fluid_pipe", "mechanical_pump", "smart_fluid_pipe", "fluid_valve"):
        p = crafting / f"blazesteel_{part}.json"
        p.write_text(p.read_text(encoding="utf-8").replace(m(f"titanium_{part}"), m(f"{CS}{part}")), encoding="utf-8")
        old = crafting / f"compressed_blazesteel_{part}_from_compressed_titanium.json"
        if old.exists():
            (crafting / f"compressed_blazesteel_{part}_from_compressed_carbon_steel.json").write_text(
                old.read_text(encoding="utf-8").replace(m(f"compressed_titanium_{part}"), m(f"compressed_{CS}{part}")), encoding="utf-8")
            old.unlink()
    sb = crafting / "smart_pump/upgrade/smart_blazesteel_mechanical_pump.json"
    sb.write_text(sb.read_text(encoding="utf-8").replace(m("titanium_smart_mechanical_pump"), m(f"{CS}smart_mechanical_pump")), encoding="utf-8")
    old = crafting / "smart_pump/upgrade/smart_compressed_blazesteel_mechanical_pump_from_compressed_titanium.json"
    if old.exists():
        (crafting / "smart_pump/upgrade/smart_compressed_blazesteel_mechanical_pump_from_compressed_carbon_steel.json").write_text(
            old.read_text(encoding="utf-8").replace(m("compressed_titanium_smart_mechanical_pump"),
                                                    m(f"compressed_{CS}smart_mechanical_pump")), encoding="utf-8")
        old.unlink()


# ---- Tags, advancement ---------------------------------------------------------------------------------------------

def tag_add(tag_name: str, ids: list[str]) -> None:
    subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), tag_name, *ids], check=True, cwd=ROOT, stdout=subprocess.DEVNULL)


def tags() -> None:
    blocks = all_ids()
    tag_add("mineable/pickaxe", blocks)
    tag_add("needs_iron_tool", blocks)
    tag_add(str(CEMR / "tags/item/smart_mechanical_pumps.json"), [m(f"{CS}smart_mechanical_pump"), m(f"compressed_{CS}smart_mechanical_pump")])


def advancement() -> None:
    src = json.loads((CEMR / "advancement/fluids/titanium_fluid_set.json").read_text(encoding="utf-8"))
    text = json.dumps(src, indent=2).replace("titanium_fluid_set", "carbon_steel_fluid_set")
    text = text.replace("titanium_", CS).replace(f"fluids/{CS}ingot", "fluids/titanium_ingot")
    data = json.loads(text)
    # Its parent is the Titanium fluid set: a Carbon Steel tank is made from a Titanium one.
    data["parent"] = f"{MOD}:fluids/titanium_fluid_set"
    write_json(CEMR / "advancement/fluids/carbon_steel_fluid_set.json", data)


# ---- Lang ----------------------------------------------------------------------------------------------------------

def lang() -> None:
    en = json.loads((ASSETS / "lang/en_us.json").read_text(encoding="utf-8"))
    out: dict[str, str] = {}
    pattern = re.compile(rf"^(block|item)\.{MOD}\.(compressed_)?titanium_(fluid_tank|steam_engine|fluid_pipe|encased_fluid_pipe|glass_fluid_pipe|"
                         rf"mechanical_pump|smart_fluid_pipe|fluid_valve|smart_mechanical_pump|canister)(\.|$)")
    for key, value in en.items():
        if pattern.match(key):
            out[ti_to_cs(key)] = ti_to_cs(value).replace("192 buckets", f"{CANISTER_BUCKETS} buckets")
    out[f"advancements.{MOD}.fluids.carbon_steel_fluid_set.title"] = "Grade Seven Pressure"
    out[f"advancements.{MOD}.fluids.carbon_steel_fluid_set.description"] = "Craft a Carbon Steel Fluid Tank, Mechanical Pump and Steam Engine"
    out[f"{MOD}.info.industry4.fluids"] = (
        "Carbon Steel fluid set, grade 7 between Titanium (6) and Blazesteel (8): Fluid Tank, Steam Engine, Fluid Pipe (with encased and glass "
        "pipe), Mechanical Pump, Smart Fluid Pipe, Fluid Valve and Smart Mechanical Pump, 7x Create's tank, pump pressure and boiler water, "
        "and a Compressed set at 70x. Each is the Titanium block plus a Carbon Steel Sheet, a Thermal Mechanism and 2 Bolts (pipes: 8 Titanium "
        "pipes and a Sheet make 8); Compressed ones add a Carbon Steel Sheet Block to the Compressed Titanium block. Blazesteel's set now "
        "upgrades from this one. A Compressed boiler needs an Ultra-heated Extreme Blaze Burner. Resists mild and strong acids.")
    out[f"{MOD}.info.industry4.canister"] = (
        f"The Carbon Steel Canister holds {CANISTER_BUCKETS} buckets of any fluid: more than the Titanium Canister (192), less than the "
        "Blazesteel one (256). A Fluid Tank, 3 Carbon Steel Sheets, a Carbon Steel Sheet Block and a Thermal Mechanism.")
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(out).encode(), check=True, cwd=ROOT)
    print(f"lang keys: {len(out)}")


def main() -> None:
    textures()
    assets()
    recipes()
    tags()
    advancement()
    lang()
    print("Generated the Carbon Steel fluid tier and canister.")


if __name__ == "__main__":
    main()
