#!/usr/bin/env python3
"""Cryosteel fluid tier and canister (Cryosteel chat 2): assets, loot, recipes, tags, advancement, lang.

Usage (repo root, needs Pillow):  python3 tools/cryosteel/gen_cryosteel_fluids.py     (a rerun must leave `git status` clean)

`FluidTier.CRYOSTEEL` (`cryosteel_`, grade 9) and `COMPRESSED_CRYOSTEEL` (`compressed_cryosteel_`, 90x) sit above Blazesteel (8);
`Canisters.CRYOSTEEL` holds 288 buckets. Every block / item / model / loot file is a copy of the Blazesteel tier's with
`blazesteel_` -> `cryosteel_` (9 blocks per tier: tank, steam engine, pipe, encased pipe, glass pipe, pump, smart pipe, valve, smart pump).
Textures are the Steel fluid sets and canister gradient-mapped onto the Cryosteel ice ramp (grey pixels only, like
`tools/frontier/gen_galvanized_fluid_textures.py`).
Recipes (`recipe/crafting/`): `cryosteel_<X>` = `blazesteel_<X>` + `#gated/plates/cryosteel` + Cryo Mechanism + 2 `#gated/bolts/cryosteel`
(tank, valve, pump, steam engine; pipes 8 Blazesteel pipes + 1 sheet -> 8; smart pipe sheet + mechanism), `bulk_cryosteel_<X>`, Compressed
routes (base and `_from_compressed_blazesteel`), Smart Mechanical Pump routes, the canister. Blazesteel's set is unchanged (it is below).
The Cryo Mechanism (the Cryosteel gate item) is in every recipe, so the Thermal gate and the Cryosteel gate both hold.
Owns: everything named above plus the tag entries, `advancement/fluids/cryosteel_fluid_set.json` and the lang keys (through
tools/lang_add.py). Run after `tools/cryosteel/gen_cryosteel.py`.
"""
from __future__ import annotations

import importlib.util
import json
import re
import subprocess
from pathlib import Path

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
# The Cryosteel ice ramp of tools/cryosteel/gen_cryosteel.py, lifted so the tanks stay readable.
galv.RAMP = [(0.0, (0x2A, 0x4A, 0x6C)), (0.30, (0x58, 0x90, 0xB8)), (0.65, (0xA8, 0xDC, 0xF0)), (1.0, (0xEC, 0xFA, 0xFF))]

PARTS = ("fluid_tank", "steam_engine", "fluid_pipe", "encased_fluid_pipe", "glass_fluid_pipe", "mechanical_pump",
         "smart_fluid_pipe", "fluid_valve", "smart_mechanical_pump")
PREFIXES = ("", "compressed_")
TEXTURE_SETS = ("fluid_tank", "fluid_pipe", "steam_engine")
CANISTER_BUCKETS = 288
CR = "cryosteel_"


def write_json(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def m(name: str) -> str:
    return f"{MOD}:{name}"


def bz_to_cr(text: str) -> str:
    return text.replace("blazesteel_", CR).replace("Blazesteel", "Cryosteel")


def all_ids() -> list[str]:
    return [f"{pre}{CR}{part}" for pre in PREFIXES for part in PARTS]


# ---- Assets --------------------------------------------------------------------------------------------------------

def copy_text(src: Path, dst: Path) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_text(bz_to_cr(src.read_text(encoding="utf-8")), encoding="utf-8")


def textures() -> None:
    for pre in PREFIXES:
        pairs = []
        for folder in TEXTURE_SETS:
            for src in sorted((TEX / "block" / f"{pre}steel_{folder}").glob("*.png")):
                pairs.append((src, TEX / "block" / f"{pre}{CR}{folder}" / src.name))
        pairs.append((TEX / f"block/smart_pump/{pre}steel_pump.png", TEX / f"block/smart_pump/{pre}{CR}pump.png"))
        if not pre:
            pairs.append((TEX / "item/steel_canister.png", TEX / f"item/{CR}canister.png"))
        galv.recolour_set(pairs)


def assets() -> None:
    for pre in PREFIXES:
        for part in PARTS:
            src_id, dst_id = f"{pre}blazesteel_{part}", f"{pre}{CR}{part}"
            for rel in (f"blockstates/{src_id}.json", f"models/item/{src_id}.json"):
                if (ASSETS / rel).exists():
                    copy_text(ASSETS / rel, ASSETS / rel.replace(src_id, dst_id))
            copy_text(CEMR / f"loot_table/blocks/{src_id}.json", CEMR / f"loot_table/blocks/{dst_id}.json")
            folder = ASSETS / "models/block" / src_id
            if folder.is_dir():
                for p in sorted(folder.rglob("*.json")):  # the pipe has subfolders: rim/, drain/, connection/, rim_connector/
                    copy_text(p, ASSETS / "models/block" / dst_id / p.relative_to(folder))
    copy_text(ASSETS / "models/item/blazesteel_canister.json", ASSETS / f"models/item/{CR}canister.json")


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
    plate = tag(m("gated/plates/cryosteel"))
    bolt = tag(m("gated/bolts/cryosteel"))
    block = item(m("cryosteel_sheet_block"))
    mech = item(m("cryo_mechanism"))

    def bz(part):
        return item(m(f"blazesteel_{part}"))

    def cbz(part):
        return item(m(f"compressed_blazesteel_{part}"))

    def w(path, data):
        write_json(REC / f"crafting/{path}.json", data)

    # Canister (288 B): the Blazesteel Canister's pattern with a Cryo Mechanism
    w(f"{CR}canister", shaped(["MS ", "STS", " B "], {"S": plate, "T": item("create:fluid_tank"), "B": block, "M": mech}, m(f"{CR}canister")))

    # Base tier, from Blazesteel
    for part in ("fluid_tank", "steam_engine", "mechanical_pump", "fluid_valve"):
        w(f"{CR}{part}", shapeless([bz(part), plate, mech, bolt, bolt], m(f"{CR}{part}")))
        w(f"bulk_{CR}{part}", shapeless([mech] + [bz(part)] * 4 + [bolt, plate, plate, plate], m(f"{CR}{part}"), count=4))
    w(f"{CR}fluid_pipe", shaped(["PPP", "PSP", "PPP"], {"P": bz("fluid_pipe"), "S": plate}, m(f"{CR}fluid_pipe"), count=8))
    w(f"{CR}smart_fluid_pipe", shapeless([bz("smart_fluid_pipe"), plate, mech], m(f"{CR}smart_fluid_pipe")))

    # Compressed tier: base route and from Compressed Blazesteel
    w(f"compressed_{CR}fluid_tank", shaped(["MS ", "BBB", "RS "], {"S": block, "B": tag("c:barrels/wooden"), "M": mech, "R": bolt},
                                           m(f"compressed_{CR}fluid_tank")))
    for part in ("steam_engine", "mechanical_pump", "smart_fluid_pipe", "fluid_valve"):
        w(f"compressed_{CR}{part}", shapeless([item(m(f"{CR}{part}")), block], m(f"compressed_{CR}{part}")))
    w(f"compressed_{CR}fluid_pipe", shaped(["PPP", "PSP", "PPP"], {"P": item(m(f"{CR}fluid_pipe")), "S": block},
                                          m(f"compressed_{CR}fluid_pipe"), count=8))
    for part in ("fluid_tank", "steam_engine", "mechanical_pump", "fluid_valve"):
        w(f"compressed_{CR}{part}_from_compressed_blazesteel", shapeless([cbz(part), block, bolt, bolt], m(f"compressed_{CR}{part}")))
    w(f"compressed_{CR}smart_fluid_pipe_from_compressed_blazesteel", shapeless([cbz("smart_fluid_pipe"), block, mech],
                                                                                m(f"compressed_{CR}smart_fluid_pipe")))
    w(f"compressed_{CR}fluid_pipe_from_compressed_blazesteel", shaped(["PPP", "PSP", "PPP"], {"P": cbz("fluid_pipe"), "S": block},
                                                                      m(f"compressed_{CR}fluid_pipe"), count=8))

    # Smart Mechanical Pumps
    w(f"smart_pump/{CR}smart_mechanical_pump",
      shapeless([item(m(f"{CR}mechanical_pump")), item(m(f"{CR}smart_fluid_pipe"))], m(f"{CR}smart_mechanical_pump")))
    w(f"smart_pump/compressed_{CR}smart_mechanical_pump",
      shapeless([item(m(f"compressed_{CR}mechanical_pump")), item(m(f"compressed_{CR}smart_fluid_pipe"))],
                m(f"compressed_{CR}smart_mechanical_pump")))
    w(f"smart_pump/upgrade/smart_{CR}mechanical_pump",
      shapeless([bz("smart_mechanical_pump"), plate, mech, bolt, bolt], m(f"{CR}smart_mechanical_pump")))
    w(f"smart_pump/upgrade/smart_compressed_{CR}mechanical_pump",
      shapeless([item(m(f"{CR}smart_mechanical_pump")), block], m(f"compressed_{CR}smart_mechanical_pump")))
    w(f"smart_pump/upgrade/smart_compressed_{CR}mechanical_pump_from_compressed_blazesteel",
      shapeless([cbz("smart_mechanical_pump"), block, mech, bolt, bolt], m(f"compressed_{CR}smart_mechanical_pump")))


# ---- Tags, advancement ---------------------------------------------------------------------------------------------

def tag_add(tag_name: str, ids: list[str]) -> None:
    subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), tag_name, *ids], check=True, cwd=ROOT, stdout=subprocess.DEVNULL)


def tags() -> None:
    blocks = all_ids()
    tag_add("mineable/pickaxe", blocks)
    tag_add("needs_iron_tool", blocks)
    tag_add(str(CEMR / "tags/item/smart_mechanical_pumps.json"), [m(f"{CR}smart_mechanical_pump"), m(f"compressed_{CR}smart_mechanical_pump")])


def advancement() -> None:
    src = json.loads((CEMR / "advancement/fluids/carbon_steel_fluid_set.json").read_text(encoding="utf-8"))
    text = json.dumps(src, indent=2).replace("carbon_steel_fluid_set", "cryosteel_fluid_set").replace("carbon_steel_", CR)
    data = json.loads(text)
    # A Cryosteel tank is made from a Blazesteel one, but the unlock follows the metal: parent is the Cryosteel goal.
    data["parent"] = f"{MOD}:cryosteel/cryosteel"
    write_json(CEMR / "advancement/fluids/cryosteel_fluid_set.json", data)


# ---- Lang ----------------------------------------------------------------------------------------------------------

def lang() -> None:
    en = json.loads((ASSETS / "lang/en_us.json").read_text(encoding="utf-8"))
    out: dict[str, str] = {}
    pattern = re.compile(rf"^(block|item)\.{MOD}\.(compressed_)?blazesteel_(fluid_tank|steam_engine|fluid_pipe|encased_fluid_pipe|glass_fluid_pipe|"
                         rf"mechanical_pump|smart_fluid_pipe|fluid_valve|smart_mechanical_pump|canister)(\.|$)")
    for key, value in en.items():
        if pattern.match(key):
            out[bz_to_cr(key)] = bz_to_cr(value)
    out[f"advancements.{MOD}.fluids.cryosteel_fluid_set.title"] = "Grade Nine Pressure"
    out[f"advancements.{MOD}.fluids.cryosteel_fluid_set.description"] = "Craft a Cryosteel Fluid Tank, Mechanical Pump and Steam Engine"
    out[f"{MOD}.info.cryosteel.fluids"] = (
        "Cryosteel fluid set, grade 9 above Blazesteel (8): Fluid Tank, Steam Engine, Fluid Pipe (with encased and glass pipe), Mechanical "
        "Pump, Smart Fluid Pipe, Fluid Valve and Smart Mechanical Pump, 9x Create's tank, pump pressure and boiler water, and a Compressed "
        "set at 90x. Each is the Blazesteel block plus a Cryosteel Sheet, a Cryo Mechanism and 2 Bolts (pipes: 8 Blazesteel pipes and a Sheet "
        "make 8); Compressed ones add a Cryosteel Sheet Block to the Compressed Blazesteel block. A Compressed boiler needs an Ultra-heated "
        "Extreme Blaze Burner, like Blazesteel's. Resists mild and strong acids.")
    out[f"{MOD}.info.cryosteel.canister"] = (
        f"The Cryosteel Canister holds {CANISTER_BUCKETS} buckets of any fluid: more than the Blazesteel Canister (256). A Fluid Tank, 3 "
        "Cryosteel Sheets, a Cryosteel Sheet Block and a Cryo Mechanism.")
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(out).encode(), check=True, cwd=ROOT)
    print(f"lang keys: {len(out)}")


def main() -> None:
    textures()
    assets()
    recipes()
    tags()
    advancement()
    lang()
    print("Generated the Cryosteel fluid tier and canister.")


if __name__ == "__main__":
    main()
