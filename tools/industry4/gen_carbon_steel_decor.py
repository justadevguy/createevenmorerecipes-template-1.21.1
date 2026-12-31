#!/usr/bin/env python3
"""Carbon Steel decor and upgrades (Industry IV chat 7): textures, models, blockstates, loot, recipes, tags, lang.

Usage (repo root, needs Pillow):  python3 tools/industry4/gen_carbon_steel_decor.py     (a rerun must leave `git status` clean)

Mirrors the Fortified Steel decor (`tools/fortified/gen_fortified_decor.py`) in the blued Carbon Steel ramp of the alloy
generators. Blocks (java: `industry4/decor/CarbonSteelDecor`): carbon_steel_casing, _encased_shaft, _encased_cogwheel,
_encased_large_cogwheel, _plating (+ _slab, _stairs, _wall), _grating, _catwalk (+ _stairs), _bars, _door, _lamp.
Upgrades (`hardware/upgrade/MachineUpgrades`): carbon_steel_bearing_kit (stress x0.48) and carbon_steel_gearset
(speed x2.75, stress x1.10); their textures come from `tools/hardware/gen_upgrade_textures.py`.
Owns: assets of the blocks above, recipe/crafting/carbon_steel_decor/, recipe/stonecutting/carbon_steel_decor/,
recipe/item_application/carbon_steel_casing.json, recipe/crafting/hardware/carbon_steel_{bearing_kit,gearset}.json,
their tag entries, and their lang keys (through tools/lang_add.py). Run after the alloy generators (needs the Carbon Steel part
textures and the gated tags).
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

# The Titanium generator's recolouring helpers (its module only defines functions; its main() is guarded).
_spec = importlib.util.spec_from_file_location("gen_titanium_assets", ROOT / "tools/titanium/gen_titanium_assets.py")
tit = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(tit)

# Same ramp as `carbon_steel` in tools/alloys/gen_alloy_assets.py.
RAMP = [
    (0.00, (0x12, 0x16, 0x22)),
    (0.25, (0x24, 0x2E, 0x44)),
    (0.55, (0x3C, 0x4C, 0x6C)),
    (0.80, (0x62, 0x76, 0x9A)),
    (1.00, (0x9A, 0xAE, 0xCE)),
]
P = "carbon_steel_"
LANG: dict[str, str] = {}


def write_json(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def m(name: str) -> str:
    return f"{MOD}:{name}"


# ---- Assets --------------------------------------------------------------------------------------------------------

def steel_to_carbon(text: str) -> str:
    """`steel_x` -> `carbon_steel_x` wherever `steel_` starts a word (never inside `stainless_steel_` or twice)."""
    return re.sub(r"(?<![A-Za-z])steel_", P, text)


def cast_iron_to_carbon(text: str) -> str:
    return text.replace("cast_iron_", P)


def copy_text(src: Path, dst: Path, fn) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_text(fn(src.read_text(encoding="utf-8")), encoding="utf-8")


def draw_lamp() -> None:
    """Carbon Steel-framed industrial lamp with a cold blue-white glow."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    frame_dark = RAMP[1][1] + (255,)
    frame_mid = RAMP[2][1] + (255,)
    frame_hi = RAMP[3][1] + (255,)
    glow_edge = (0x80, 0xC8, 0xF0, 255)
    glow_mid = (0xC4, 0xE8, 0xFC, 255)
    glow_core = (0xF2, 0xFA, 0xFF, 255)
    for y in range(16):
        for x in range(16):
            border = x in (0, 15) or y in (0, 15)
            inner_frame = x in (1, 14) or y in (1, 14) or (x in (2, 13) and y in (2, 13))
            cage = (x in (7, 8) or y in (7, 8)) and not (4 <= x <= 11 and 4 <= y <= 11)
            if border:
                px[x, y] = frame_dark
            elif inner_frame or cage:
                px[x, y] = frame_hi if (x + y < 15) else frame_mid
            else:
                d = max(abs(x - 7.5), abs(y - 7.5))
                px[x, y] = glow_core if d <= 2.5 else glow_mid if d <= 4.5 else glow_edge
    dst = TEX / f"block/{P}decor/{P}lamp.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)


def textures() -> None:
    for src, dst in (
        ("block/steel_casing.png", f"block/{P}casing.png"),
        ("block/steel_casing_connected.png", f"block/{P}casing_connected.png"),
        ("block/steel_casing_end.png", f"block/{P}casing_end.png"),
        ("block/steel_casing_opening.png", f"block/{P}casing_opening.png"),
        ("block/steel_encased_cogwheel_side.png", f"block/{P}encased_cogwheel_side.png"),
        ("block/steel_encased_cogwheel_side_connected.png", f"block/{P}encased_cogwheel_side_connected.png"),
        ("block/steel_decor/steel_catwalk.png", f"block/{P}decor/{P}catwalk.png"),
        ("block/steel_decor/steel_catwalk_plate.png", f"block/{P}decor/{P}catwalk_plate.png"),
        ("block/steel_decor/steel_grating.png", f"block/{P}decor/{P}grating.png"),
        ("block/infrastructure/steel_plating.png", f"block/infrastructure/{P}plating.png"),
        ("block/infrastructure/steel_bars.png", f"block/infrastructure/{P}bars.png"),
        ("block/infrastructure/steel_door_bottom.png", f"block/infrastructure/{P}door_bottom.png"),
        ("block/infrastructure/steel_door_top.png", f"block/infrastructure/{P}door_top.png"),
        ("item/infrastructure/steel_door.png", f"item/infrastructure/{P}door.png"),
    ):
        tit.recolour_file(src, dst, ramp=RAMP, grey_only=("casing" in dst or "door" in dst))
    draw_lamp()


def mirror(src_id: str, dst_id: str, fn, *, item_model=True) -> None:
    """Blockstate, item model and loot table of a block (the loot table drops itself)."""
    copy_text(ASSETS / "blockstates" / f"{src_id}.json", ASSETS / "blockstates" / f"{dst_id}.json", fn)
    if item_model:
        copy_text(ASSETS / "models/item" / f"{src_id}.json", ASSETS / "models/item" / f"{dst_id}.json", fn)
    copy_text(CEMR / "loot_table/blocks" / f"{src_id}.json", CEMR / "loot_table/blocks" / f"{dst_id}.json", fn)


def assets() -> None:
    blocks = ASSETS / "models/block"
    # Casing and the encased shaft / cogwheels mirror Cast Iron (as Titanium does).
    for suffix in ("casing", "encased_shaft", "encased_cogwheel", "encased_large_cogwheel"):
        src_id, dst_id = "cast_iron_" + suffix, P + suffix
        mirror(src_id, dst_id, cast_iron_to_carbon)
        for p in sorted(blocks.glob(f"{src_id}*.json")):
            copy_text(p, blocks / p.name.replace("cast_iron_", P), cast_iron_to_carbon)
    # Plating (+ slab, stairs, wall), bars, door: Steel Plating etc., models in models/block/infrastructure.
    for suffix in ("plating", "plating_slab", "plating_stairs", "plating_wall", "bars", "door"):
        mirror("steel_" + suffix, P + suffix, steel_to_carbon)
    infra = blocks / "infrastructure"
    for pattern in ("steel_plating*.json", "steel_bars*.json", "steel_door*.json"):
        for p in sorted(infra.glob(pattern)):
            copy_text(p, infra / p.name.replace("steel_", P, 1), steel_to_carbon)
    # Catwalk, catwalk stairs, grating.
    for suffix in ("catwalk", "catwalk_stairs", "grating"):
        src_id, dst_id = "steel_" + suffix, P + suffix
        mirror(src_id, dst_id, steel_to_carbon)
        for p in sorted(blocks.glob(f"{src_id}*.json")):
            copy_text(p, blocks / p.name.replace("steel_", P, 1), steel_to_carbon)
    # Lamp: one cube.
    write_json(ASSETS / f"blockstates/{P}lamp.json", {"variants": {"": {"model": m(f"block/{P}lamp")}}})
    write_json(blocks / f"{P}lamp.json", {"parent": "minecraft:block/cube_all",
                                          "textures": {"all": m(f"block/{P}decor/{P}lamp")}})
    write_json(ASSETS / f"models/item/{P}lamp.json", {"parent": m(f"block/{P}lamp")})
    copy_text(CEMR / "loot_table/blocks/steel_sheet_block.json", CEMR / f"loot_table/blocks/{P}lamp.json",
              lambda t: t.replace("steel_sheet_block", P + "lamp"))


# ---- Recipes -------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def gated(form):
    return tag(m(f"gated/{form}/carbon_steel"))


def shaped(pattern, key, result_id, count=1, category="misc"):
    return {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern, "key": key,
            "result": {"count": count, "id": result_id} if count != 1 else {"id": result_id}}


def stonecutting(ing, result_id, count=1):
    return {"type": "minecraft:stonecutting", "ingredient": ing, "result": {"count": count, "id": result_id}}


def recipes() -> None:
    plate, ing, rod = gated("plates"), gated("ingots"), gated("rods")
    gear, bolt, bush = gated("gears"), gated("bolts"), gated("bushings")

    # Upgrades: one step above the Titanium Bearing Kit / Gearset, built from the Case-Hardened parts of the Case-Hardening Bath.
    race, chgear = item(m("case_hardened_bearing_race")), item(m("case_hardened_gear"))
    write_json(REC / f"crafting/hardware/{P}bearing_kit.json",
               shaped(["R R", " K ", "RPR"], {"R": race, "K": item(m("titanium_bearing_kit")), "P": plate}, m(P + "bearing_kit")))
    write_json(REC / f"crafting/hardware/{P}gearset.json",
               shaped([" G ", "BHB", " G "], {"G": chgear, "B": bolt, "H": item(m("titanium_gearset"))}, m(P + "gearset")))

    # Casing: Andesite Casing + a Carbon Steel Sheet.
    write_json(REC / f"item_application/{P}casing.json", {
        "type": "create:item_application",
        "ingredients": [item("create:andesite_casing"), plate],
        "results": [{"id": m(P + "casing")}]})

    d = REC / "crafting/carbon_steel_decor"
    plating = item(m(P + "plating"))
    write_json(d / f"{P}plating.json", shaped(["PB", "BP"], {"P": plate, "B": item(m(P + "bolts"))}, m(P + "plating"), 4, "building"))
    write_json(d / f"{P}plating_slab.json", shaped(["###"], {"#": plating}, m(P + "plating_slab"), 6, "building"))
    write_json(d / f"{P}plating_stairs.json", shaped(["#  ", "## ", "###"], {"#": plating}, m(P + "plating_stairs"), 4, "building"))
    write_json(d / f"{P}plating_wall.json", shaped(["###", "###"], {"#": plating}, m(P + "plating_wall"), 6, "building"))
    write_json(d / f"{P}bars.json", shaped(["###", "###"], {"#": ing}, m(P + "bars"), 16, "building"))
    write_json(d / f"{P}door.json", shaped(["##", "##", "##"], {"#": plate}, m(P + "door"), 3, "building"))
    write_json(d / f"{P}catwalk.json", shaped(["###"], {"#": plate}, m(P + "catwalk"), 6, "building"))
    write_json(d / f"{P}catwalk_stairs.json", shaped(["#  ", "## ", "###"], {"#": item(m(P + "catwalk"))}, m(P + "catwalk_stairs"), 4, "building"))
    write_json(d / f"{P}grating.json", shaped(["SB", "BS"], {"S": plate, "B": item("minecraft:iron_bars")}, m(P + "grating"), 4, "building"))
    write_json(d / f"{P}lamp.json", shaped(["RPR", "PGP", "RPR"], {"R": rod, "P": plate, "G": item("minecraft:glowstone")}, m(P + "lamp"), 4, "building"))

    s = REC / "stonecutting/carbon_steel_decor"
    write_json(s / f"{P}plating_slab.json", stonecutting(plating, m(P + "plating_slab"), 2))
    write_json(s / f"{P}plating_stairs.json", stonecutting(plating, m(P + "plating_stairs"), 1))
    write_json(s / f"{P}plating_wall.json", stonecutting(plating, m(P + "plating_wall"), 1))
    write_json(s / f"{P}catwalk_from_sheet.json", stonecutting(plate, m(P + "catwalk"), 2))
    write_json(s / f"{P}catwalk_stairs_from_catwalk.json", stonecutting(item(m(P + "catwalk")), m(P + "catwalk_stairs"), 1))
    write_json(s / f"{P}grating_from_sheet.json", stonecutting(plate, m(P + "grating"), 2))


# ---- Tags ----------------------------------------------------------------------------------------------------------

def tag_add(tag_name: str, ids: list[str]) -> None:
    subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), tag_name, *ids], check=True, cwd=ROOT, stdout=subprocess.DEVNULL)


def tags() -> None:
    blocks = [P + n for n in ("casing", "encased_shaft", "encased_cogwheel", "encased_large_cogwheel", "plating", "plating_slab",
                              "plating_stairs", "plating_wall", "grating", "catwalk", "catwalk_stairs", "bars", "door", "lamp")]
    tag_add("mineable/pickaxe", blocks)
    tag_add("needs_iron_tool", blocks)
    tag_add("machine_upgrades", [P + "bearing_kit", P + "gearset"])
    for path in ("create/tags/block/casing.json", "create/tags/item/casing.json"):
        tag_add(str(DATA / path), [m(P + "casing")])
    for name, ids in (("doors", [P + "door"]), ("walls", [P + "plating_wall"]), ("slabs", [P + "plating_slab"]),
                      ("stairs", [P + "plating_stairs", P + "catwalk_stairs"])):
        tag_add(str(DATA / f"minecraft/tags/block/{name}.json"), ids)


# ---- Lang ----------------------------------------------------------------------------------------------------------

def lang() -> None:
    names = {"casing": "Casing", "encased_shaft": "Encased Shaft", "encased_cogwheel": "Encased Cogwheel",
             "encased_large_cogwheel": "Encased Large Cogwheel", "plating": "Plating", "plating_slab": "Plating Slab",
             "plating_stairs": "Plating Stairs", "plating_wall": "Plating Wall", "grating": "Grating", "catwalk": "Catwalk",
             "catwalk_stairs": "Catwalk Stairs", "bars": "Bars", "door": "Door", "lamp": "Lamp"}
    for suffix, name in names.items():
        kind = "item" if suffix == "door" else "block"
        LANG[f"{kind}.{MOD}.{P}{suffix}"] = f"Carbon Steel {name}"
    LANG[f"item.{MOD}.{P}bearing_kit"] = "Carbon Steel Bearing Kit"
    LANG[f"item.{MOD}.{P}bearing_kit.tooltip.summary"] = "Case-hardened bearings that cut machine friction to the bone."
    LANG[f"item.{MOD}.{P}bearing_kit.tooltip.condition1"] = "When right-clicked on a Workshop machine"
    LANG[f"item.{MOD}.{P}bearing_kit.tooltip.behaviour1"] = (
        "Fits to the machine: it needs _52%% less stress_. One upgrade per machine, two of different kinds on a Compressed one.")
    LANG[f"item.{MOD}.{P}gearset"] = "Carbon Steel Gearset"
    LANG[f"item.{MOD}.{P}gearset.tooltip.summary"] = "A case-hardened drive that makes a machine _work 2.75x faster_."
    LANG[f"item.{MOD}.{P}gearset.tooltip.condition1"] = "When right-clicked on a Workshop machine"
    LANG[f"item.{MOD}.{P}gearset.tooltip.behaviour1"] = (
        "Fits to the machine: it works _2.75x faster_ at the same RPM, for _10%% more stress_. It does not change what is made. "
        "One upgrade per machine, two of different kinds on a Compressed one.")
    LANG[f"{MOD}.info.industry4.upgrades"] = (
        "The Carbon Steel Bearing Kit (a Titanium Bearing Kit with 4 Case-Hardened Bearing Races and a Sheet) fits a Workshop machine like the "
        "other bearing kits and cuts its stress by 52%%: past the Titanium Kit (45%%). The Carbon Steel Gearset "
        "(a Titanium Gearset with 2 Case-Hardened Gears and 2 Bolts) makes it work 2.75x faster for 10%% more stress: past the Titanium Gearset "
        "(2.5x). A machine holds one upgrade, a Compressed one two of different kinds.")
    LANG[f"{MOD}.info.industry4.casing"] = (
        "Carbon Steel Casing: an Andesite Casing and a Carbon Steel Sheet, applied with Create's casing application. It encases "
        "shafts and cogwheels like Create's casings; the shafts and cogwheels it covers keep turning.")
    LANG[f"{MOD}.info.industry4.decor"] = (
        "Carbon Steel decor in blued steel: Plating (with slab, stairs and wall; 4 per 2 Sheets and 2 Bolts), Grating, Catwalk (with "
        "stairs), Bars (16 per 6 Ingots), Door (3 per 6 Sheets) and Lamp (4 per 4 Rods, 4 Sheets and a Glowstone).")
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)


def main() -> None:
    textures()
    assets()
    recipes()
    tags()
    lang()
    print(f"Generated Carbon Steel decor + upgrades: {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
