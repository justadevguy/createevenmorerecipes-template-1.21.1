#!/usr/bin/env python3
"""Cryosteel decor, Frost Glass, Machine Upgrades and their advancements / JEI text (Cryosteel chat 5).

Usage (repo root, needs Pillow):  python3 tools/cryosteel/gen_cryosteel_decor.py     (a rerun must leave `git status` clean)

Mirrors the Carbon Steel decor (`tools/industry4/gen_carbon_steel_decor.py`) in the ice-blue Cryosteel ramp of the alloy
generators. Blocks (java: `cryosteel/decor/CryosteelDecor`): cryosteel_casing, _encased_shaft, _encased_cogwheel,
_encased_large_cogwheel, _plating (+ _slab, _stairs, _wall), _grating, _catwalk (+ _stairs), _bars, _door, _lamp, and
frost_glass + frost_glass_pane (glass and Rime Dust, no metal).
Upgrades (`hardware/upgrade/MachineUpgrades`): cryosteel_bearing_kit (stress x0.42), cryosteel_gearset (speed x3.25, stress
x1.05), superconducting_gearset (speed x3.75, stress x0.90) and cryo_spring_loader (pushes 128, pulls 16); their textures come
from `tools/hardware/gen_upgrade_textures.py`.
Owns: assets of the blocks above, recipe/crafting/cryosteel_decor/, recipe/stonecutting/cryosteel_decor/,
recipe/item_application/cryosteel_casing.json, recipe/crafting/hardware/{cryosteel_bearing_kit,cryosteel_gearset,
superconducting_gearset,cryo_spring_loader}.json, their tag entries, advancement/cryosteel/{decor,upgrades}.json and their lang
keys (through tools/lang_add.py). Run after the alloy generators and `gen_upgrade_textures.py` (needs the Cryosteel part
textures and the gated tags), before `tools/gen_ponder_lang.py`.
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

# Same ramp as `cryosteel` in tools/alloys/gen_alloy_assets.py.
RAMP = [
    (0.00, (0x1E, 0x3A, 0x52)),
    (0.25, (0x4E, 0x84, 0xA8)),
    (0.55, (0xA8, 0xDC, 0xF0)),
    (0.80, (0xD4, 0xF0, 0xFA)),
    (1.00, (0xF4, 0xFC, 0xFF)),
]
P = "cryosteel_"
LANG: dict[str, str] = {}


def write_json(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def m(name: str) -> str:
    return f"{MOD}:{name}"


# ---- Assets --------------------------------------------------------------------------------------------------------

def steel_to_cryo(text: str) -> str:
    """`steel_x` -> `cryosteel_x` wherever `steel_` starts a word (never inside `stainless_steel_` or twice)."""
    return re.sub(r"(?<![A-Za-z])steel_", P, text)


def cast_iron_to_cryo(text: str) -> str:
    return text.replace("cast_iron_", P)


def copy_text(src: Path, dst: Path, fn) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_text(fn(src.read_text(encoding="utf-8")), encoding="utf-8")


def draw_lamp() -> None:
    """Cryosteel-framed industrial lamp with a pale cyan glow."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    frame_dark = RAMP[1][1] + (255,)
    frame_mid = RAMP[2][1] + (255,)
    frame_hi = RAMP[3][1] + (255,)
    glow_edge = (0x70, 0xD8, 0xF0, 255)
    glow_mid = (0xB8, 0xF0, 0xFC, 255)
    glow_core = (0xF4, 0xFF, 0xFF, 255)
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


def draw_frost_glass() -> None:
    """Frost Glass: a clear pale ice-blue pane with a bright frame and a few frost streaks; its pane edge strip."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    frame = (0xC8, 0xEC, 0xF8, 255)
    frame_dark = (0x8C, 0xC4, 0xDC, 255)
    body = (0xB0, 0xE0, 0xF4, 70)
    frost = (0xF4, 0xFC, 0xFF, 190)
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = frame_dark if (x + y) % 3 == 0 else frame
            elif x in (1, 14) or y in (1, 14):
                px[x, y] = (0xE4, 0xF6, 0xFC, 120)
            else:
                px[x, y] = body
    # frost crystals: short diagonal streaks in two corners, plus a glint on the upper left
    for (x, y) in ((2, 2), (3, 3), (4, 3), (3, 4), (2, 5), (12, 12), (11, 11), (11, 12), (12, 10), (13, 13), (5, 9), (6, 10), (9, 5),
                   (10, 4), (7, 7), (8, 8)):
        px[x, y] = frost
    dst = TEX / "block/frost_glass.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)
    edge = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in (7, 8):
            edge.putpixel((x, y), frame if y % 4 else frame_dark)
    edge.save(TEX / "block/frost_glass_pane_top.png")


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
    draw_frost_glass()


def mirror(src_id: str, dst_id: str, fn, *, item_model=True) -> None:
    """Blockstate, item model and loot table of a block (the loot table drops itself)."""
    copy_text(ASSETS / "blockstates" / f"{src_id}.json", ASSETS / "blockstates" / f"{dst_id}.json", fn)
    if item_model:
        copy_text(ASSETS / "models/item" / f"{src_id}.json", ASSETS / "models/item" / f"{dst_id}.json", fn)
    copy_text(CEMR / "loot_table/blocks" / f"{src_id}.json", CEMR / "loot_table/blocks" / f"{dst_id}.json", fn)


def self_loot(block_id: str) -> None:
    copy_text(CEMR / "loot_table/blocks/steel_sheet_block.json", CEMR / f"loot_table/blocks/{block_id}.json",
              lambda t: t.replace("steel_sheet_block", block_id))


def assets() -> None:
    blocks = ASSETS / "models/block"
    # Casing and the encased shaft / cogwheels mirror Cast Iron (as Titanium and Carbon Steel do).
    for suffix in ("casing", "encased_shaft", "encased_cogwheel", "encased_large_cogwheel"):
        src_id, dst_id = "cast_iron_" + suffix, P + suffix
        mirror(src_id, dst_id, cast_iron_to_cryo)
        for p in sorted(blocks.glob(f"{src_id}*.json")):
            copy_text(p, blocks / p.name.replace("cast_iron_", P), cast_iron_to_cryo)
    # Plating (+ slab, stairs, wall), bars, door: Steel Plating etc., models in models/block/infrastructure.
    for suffix in ("plating", "plating_slab", "plating_stairs", "plating_wall", "bars", "door"):
        mirror("steel_" + suffix, P + suffix, steel_to_cryo)
    infra = blocks / "infrastructure"
    for pattern in ("steel_plating*.json", "steel_bars*.json", "steel_door*.json"):
        for p in sorted(infra.glob(pattern)):
            copy_text(p, infra / p.name.replace("steel_", P, 1), steel_to_cryo)
    # Catwalk, catwalk stairs, grating.
    for suffix in ("catwalk", "catwalk_stairs", "grating"):
        src_id, dst_id = "steel_" + suffix, P + suffix
        mirror(src_id, dst_id, steel_to_cryo)
        for p in sorted(blocks.glob(f"{src_id}*.json")):
            copy_text(p, blocks / p.name.replace("steel_", P, 1), steel_to_cryo)
    # Lamp: one cube.
    write_json(ASSETS / f"blockstates/{P}lamp.json", {"variants": {"": {"model": m(f"block/{P}lamp")}}})
    write_json(blocks / f"{P}lamp.json", {"parent": "minecraft:block/cube_all",
                                          "textures": {"all": m(f"block/{P}decor/{P}lamp")}})
    write_json(ASSETS / f"models/item/{P}lamp.json", {"parent": m(f"block/{P}lamp")})
    self_loot(P + "lamp")
    # Frost Glass: a translucent cube; the pane is the vanilla glass-pane multipart on our textures.
    write_json(ASSETS / "blockstates/frost_glass.json", {"variants": {"": {"model": m("block/frost_glass")}}})
    write_json(blocks / "frost_glass.json", {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent",
                                              "textures": {"all": m("block/frost_glass")}})
    write_json(ASSETS / "models/item/frost_glass.json", {"parent": m("block/frost_glass")})
    self_loot("frost_glass")
    tex = {"pane": m("block/frost_glass"), "edge": m("block/frost_glass_pane_top")}
    for part, parent in (("post", "template_glass_pane_post"), ("side", "template_glass_pane_side"),
                         ("side_alt", "template_glass_pane_side_alt"), ("noside", "template_glass_pane_noside"),
                         ("noside_alt", "template_glass_pane_noside_alt")):
        write_json(blocks / f"frost_glass_pane_{part}.json", {"parent": f"minecraft:block/{parent}", "render_type": "minecraft:translucent",
                                                              "textures": tex})
    def part(when, model, y=0):
        apply = {"model": m("block/frost_glass_pane_" + model)}
        if y:
            apply["y"] = y
        return {"when": when, "apply": apply}

    mp = [{"apply": {"model": m("block/frost_glass_pane_post")}},
          part({"north": "true"}, "side"), part({"east": "true"}, "side", 90), part({"south": "true"}, "side_alt"),
          part({"west": "true"}, "side_alt", 90), part({"north": "false"}, "noside"), part({"east": "false"}, "noside_alt"),
          part({"south": "false"}, "noside_alt", 90), part({"west": "false"}, "noside", 270)]
    write_json(ASSETS / "blockstates/frost_glass_pane.json", {"multipart": mp})
    write_json(ASSETS / "models/item/frost_glass_pane.json", {"parent": "minecraft:item/generated",
                                                              "textures": {"layer0": m("block/frost_glass")}})
    self_loot("frost_glass_pane")


# ---- Recipes -------------------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def gated(form):
    return tag(m(f"gated/{form}/cryosteel"))


def shaped(pattern, key, result_id, count=1, category="misc"):
    return {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern, "key": key,
            "result": {"count": count, "id": result_id} if count != 1 else {"id": result_id}}


def stonecutting(ing, result_id, count=1):
    return {"type": "minecraft:stonecutting", "ingredient": ing, "result": {"count": count, "id": result_id}}


def recipes() -> None:
    plate, ing, rod = gated("plates"), gated("ingots"), gated("rods")
    bolt = gated("bolts")

    # Upgrades: one step above the Carbon Steel Bearing Kit / Gearset / the Advanced Spring Loader, from the Cryo Works parts.
    race, gear = item(m("cryo_treated_bearing_race")), item(m("cryo_treated_gear"))
    coil, spring, mech = item(m("superconducting_coil")), item(m("cryo_treated_spring")), item(m("cryo_mechanism"))
    write_json(REC / "crafting/hardware/cryosteel_bearing_kit.json",
               shaped(["R R", " K ", "RPR"], {"R": race, "K": item(m("carbon_steel_bearing_kit")), "P": plate}, m("cryosteel_bearing_kit")))
    write_json(REC / "crafting/hardware/cryosteel_gearset.json",
               shaped([" G ", "BHB", " G "], {"G": gear, "B": bolt, "H": item(m("carbon_steel_gearset"))}, m("cryosteel_gearset")))
    write_json(REC / "crafting/hardware/superconducting_gearset.json",
               shaped(["CMC", " H "], {"C": coil, "M": mech, "H": item(m("cryosteel_gearset"))}, m("superconducting_gearset")))
    write_json(REC / "crafting/hardware/cryo_spring_loader.json",
               shaped(["SLS", " M "], {"S": spring, "L": item(m("advanced_spring_loader")), "M": mech}, m("cryo_spring_loader")))

    # Casing: Andesite Casing + a Cryosteel Sheet.
    write_json(REC / f"item_application/{P}casing.json", {
        "type": "create:item_application",
        "ingredients": [item("create:andesite_casing"), plate],
        "results": [{"id": m(P + "casing")}]})

    d = REC / "crafting/cryosteel_decor"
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
    # Frost Glass: 4 glass around a Rime Dust; the pane is the vanilla 6 -> 16.
    write_json(d / "frost_glass.json", shaped([" G ", "GRG", " G "], {"G": item("minecraft:glass"), "R": item(m("rime_dust"))},
                                              m("frost_glass"), 4, "building"))
    write_json(d / "frost_glass_pane.json", shaped(["###", "###"], {"#": item(m("frost_glass"))}, m("frost_glass_pane"), 16, "building"))

    s = REC / "stonecutting/cryosteel_decor"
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
    tag_add("machine_upgrades", ["cryosteel_bearing_kit", "cryosteel_gearset", "superconducting_gearset", "cryo_spring_loader"])
    for path in ("create/tags/block/casing.json", "create/tags/item/casing.json"):
        tag_add(str(DATA / path), [m(P + "casing")])
    for name, ids in (("doors", [P + "door"]), ("walls", [P + "plating_wall"]), ("slabs", [P + "plating_slab"]),
                      ("stairs", [P + "plating_stairs", P + "catwalk_stairs"])):
        tag_add(str(DATA / f"minecraft/tags/block/{name}.json"), ids)


# ---- Advancements --------------------------------------------------------------------------------------------------

def advancements() -> None:
    def adv(name, icon, title, desc, parent, frame, items):
        d = {"display": {"icon": {"id": m(icon)},
                         "title": {"translate": f"advancements.{MOD}.cryosteel.{name}.title"},
                         "description": {"translate": f"advancements.{MOD}.cryosteel.{name}.description"},
                         "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
             "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                       "conditions": {"items": [{"items": [m(i) for i in items]}]}}},
             "parent": f"{MOD}:cryosteel/{parent}"}
        write_json(CEMR / "advancement/cryosteel" / f"{name}.json", d)
        LANG[f"advancements.{MOD}.cryosteel.{name}.title"] = title
        LANG[f"advancements.{MOD}.cryosteel.{name}.description"] = desc

    adv("decor", P + "casing", "Frozen Furnishings", "Craft Cryosteel Casing, Plating, Grating, Bars, a Door, a Lamp or Frost Glass.",
        "cryosteel", "task",
        [P + n for n in ("casing", "plating", "grating", "catwalk", "bars", "door", "lamp")] + ["frost_glass", "frost_glass_pane"])
    adv("upgrades", "superconducting_gearset", "Zero Resistance",
        "Craft a Cryosteel Bearing Kit, a Cryosteel Gearset, a Superconducting Gearset or a Cryo Spring Loader.",
        "superconducting", "goal", ["cryosteel_bearing_kit", "cryosteel_gearset", "superconducting_gearset", "cryo_spring_loader"])


# ---- Lang ----------------------------------------------------------------------------------------------------------

def lang() -> None:
    names = {"casing": "Casing", "encased_shaft": "Encased Shaft", "encased_cogwheel": "Encased Cogwheel",
             "encased_large_cogwheel": "Encased Large Cogwheel", "plating": "Plating", "plating_slab": "Plating Slab",
             "plating_stairs": "Plating Stairs", "plating_wall": "Plating Wall", "grating": "Grating", "catwalk": "Catwalk",
             "catwalk_stairs": "Catwalk Stairs", "bars": "Bars", "door": "Door", "lamp": "Lamp"}
    for suffix, name in names.items():
        kind = "item" if suffix == "door" else "block"
        LANG[f"{kind}.{MOD}.{P}{suffix}"] = f"Cryosteel {name}"
    LANG[f"block.{MOD}.frost_glass"] = "Frost Glass"
    LANG[f"block.{MOD}.frost_glass_pane"] = "Frost Glass Pane"

    def upgrade(iid, name, summary, behaviour):
        LANG[f"item.{MOD}.{iid}"] = name
        LANG[f"item.{MOD}.{iid}.tooltip.summary"] = summary
        LANG[f"item.{MOD}.{iid}.tooltip.condition1"] = "When right-clicked on a Workshop machine"
        LANG[f"item.{MOD}.{iid}.tooltip.behaviour1"] = behaviour

    once = "One upgrade per machine, two of different kinds on a Compressed one."
    upgrade("cryosteel_bearing_kit", "Cryosteel Bearing Kit", "Cryo-treated bearings that all but remove machine friction.",
            f"Fits to the machine: it needs _58%% less stress_. {once}")
    upgrade("cryosteel_gearset", "Cryosteel Gearset", "A cryo-treated drive that makes a machine _work 3.25x faster_.",
            f"Fits to the machine: it works _3.25x faster_ at the same RPM, for _5%% more stress_. It does not change what is made. {once}")
    upgrade("superconducting_gearset", "Superconducting Gearset", "Superconducting windings in the drive: _3.75x faster_ and _cooler_.",
            f"Fits to the machine: it works _3.75x faster_ at the same RPM and needs _10%% less stress_. It does not change what is made. {once}")
    upgrade("cryo_spring_loader", "Cryo Spring Loader", "A cryo-treated spring that moves items faster than any other Loader.",
            "Fits to the machine, on the face you click: every 8 ticks it pushes up to _128 items_ from the output slots into the "
            "inventory on that face, and pulls up to _16 items_ from the inventory on the opposite face into the inputs. " + once)

    LANG[f"{MOD}.info.cryosteel.upgrades"] = (
        "The Cryosteel Bearing Kit (a Carbon Steel Bearing Kit with 4 Cryo-Treated Bearing Races and a Cryosteel Sheet) cuts a "
        "Workshop machine's stress by 58%%, past the Carbon Steel Kit (52%%). The Cryosteel Gearset (a Carbon Steel Gearset "
        "with 2 Cryo-Treated Gears and 2 Cryosteel Bolts) makes it work 3.25x faster for 5%% more stress. The Superconducting "
        "Gearset (a Cryosteel Gearset, 2 Superconducting Coils and a Cryo Mechanism) works 3.75x faster for 10%% less stress. "
        "The Cryo Spring Loader (an Advanced Spring Loader, 2 Cryo-Treated Springs and a Cryo Mechanism) pushes 128 items and "
        "pulls 16 every 8 ticks. A machine holds one upgrade, a Compressed one two of different kinds.")
    LANG[f"{MOD}.info.cryosteel.casing"] = (
        "Cryosteel Casing: an Andesite Casing and a Cryosteel Sheet, applied with Create's casing application. It encases "
        "shafts and cogwheels like Create's casings; the shafts and cogwheels it covers keep turning.")
    LANG[f"{MOD}.info.cryosteel.decor"] = (
        "Cryosteel decor in pale ice-blue: Plating (with slab, stairs and wall; 4 per 2 Sheets and 2 Bolts), Grating, Catwalk "
        "(with stairs), Bars (16 per 6 Ingots), Door (3 per 6 Sheets) and Lamp (4 per 4 Rods, 4 Sheets and a Glowstone).")
    LANG[f"{MOD}.info.cryosteel.frost_glass"] = (
        "Frost Glass: 4 Glass around a Rime Dust make 4 clear, ice-blue glass blocks; 6 of them make 16 Frost Glass Panes. "
        "There is no metal in it, so it is not gated.")
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)


def main() -> None:
    textures()
    assets()
    recipes()
    tags()
    advancements()
    lang()
    print(f"Generated Cryosteel decor + upgrades: {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
