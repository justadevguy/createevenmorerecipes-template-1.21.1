#!/usr/bin/env python3
"""Steel Variants, chat 1: the casing / decor sets of the alloy side-grades, the Alloy Annealer and its signature parts.

Usage (repo root, needs Pillow):  python3 tools/steelvariants/gen_steel_variants.py     (a rerun must leave `git status` clean)

Run after the alloy generators (needs the alloy part textures and gated tags). Owns, for each of the six metals in METALS:
textures, models, blockstates, loot, recipes and tags of `<metal>_{casing, encased_*, plating*, grating, catwalk*, bars, door,
lamp}`; the signature parts; the Alloy Annealer (assets, crafting and annealing recipes); advancements/steel_variants/; and
their lang keys. Java: `steelvariants/`; guide: `guide/systems/steel-variants.md`.
"""
from __future__ import annotations

import importlib.util
import json
import random
import re
import subprocess
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/frontier"))
sys.path.insert(0, str(ROOT / "tools/workshop"))


def _load(name: str, rel: str):
    spec = importlib.util.spec_from_file_location(name, ROOT / rel)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


tit = _load("gen_titanium_assets", "tools/titanium/gen_titanium_assets.py")
alloys = _load("gen_alloy_assets", "tools/alloys/gen_alloy_assets.py")
import gen_tanning as tan  # noqa: E402
from workshop_common import box  # noqa: E402

MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data"
CEMR = DATA / MOD
REC = CEMR / "recipe"
TEX = ASSETS / "textures"
LANG: dict[str, str] = {}

# id -> (name, signature part id, part name, annealing input form, input count, output count)
METALS = {
    "stainless_steel": ("Stainless Steel", "polished_stainless_sheet", "Polished Stainless Sheet", "plates", 1, 1),
    "electrical_steel": ("Electrical Steel", "electrical_lamination", "Electrical Lamination", "plates", 1, 2),
    "weathering_steel": ("Weathering Steel", "weathering_cladding_sheet", "Weathering Cladding Sheet", "plates", 1, 1),
    "armour_steel": ("Armour Steel", "armour_plate", "Armour Plate", "plates", 2, 1),
    "white_iron": ("White Iron", "white_iron_grinding_ball", "White Iron Grinding Ball", "ingots", 1, 4),
    "silal": ("Silal", "silal_grate_bar", "Silal Grate Bar", "ingots", 1, 2),
}
RAMPS = {m_id: ramp for m_id, _, ramp in alloys.METALS if m_id in METALS}
WATER, ANNEAL_TICKS, STRESS = 100, 80, 6

DECOR = ("casing", "encased_shaft", "encased_cogwheel", "encased_large_cogwheel", "plating", "plating_slab", "plating_stairs",
         "plating_wall", "grating", "catwalk", "catwalk_stairs", "bars", "door", "lamp")


def m(name: str) -> str:
    return f"{MOD}:{name}"


def write_json(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def tag_add(tag_name: str, ids: list[str]) -> None:
    subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), tag_name, *ids], check=True, cwd=ROOT, stdout=subprocess.DEVNULL)


# ---- Casing and decor sets -----------------------------------------------------------------------------------------

def draw_lamp(metal: str, ramp) -> None:
    """A framed industrial lamp in the metal's colour."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    dark, mid, hi = (tuple(ramp[i][1]) + (255,) for i in (1, 2, 3))
    for y in range(16):
        for x in range(16):
            border = x in (0, 15) or y in (0, 15)
            inner = x in (1, 14) or y in (1, 14) or (x in (2, 13) and y in (2, 13))
            cage = (x in (7, 8) or y in (7, 8)) and not (4 <= x <= 11 and 4 <= y <= 11)
            if border:
                px[x, y] = dark
            elif inner or cage:
                px[x, y] = hi if x + y < 15 else mid
            else:
                d = max(abs(x - 7.5), abs(y - 7.5))
                px[x, y] = (255, 250, 230, 255) if d <= 2.5 else (250, 232, 180, 255) if d <= 4.5 else (232, 204, 140, 255)
    dst = TEX / f"block/{metal}_decor/{metal}_lamp.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)


def decor_textures(metal: str, ramp) -> None:
    p = metal + "_"
    for src, dst in (
        ("block/steel_casing.png", f"block/{p}casing.png"),
        ("block/steel_casing_connected.png", f"block/{p}casing_connected.png"),
        ("block/steel_casing_end.png", f"block/{p}casing_end.png"),
        ("block/steel_casing_opening.png", f"block/{p}casing_opening.png"),
        ("block/steel_encased_cogwheel_side.png", f"block/{p}encased_cogwheel_side.png"),
        ("block/steel_encased_cogwheel_side_connected.png", f"block/{p}encased_cogwheel_side_connected.png"),
        ("block/steel_decor/steel_catwalk.png", f"block/{p}decor/{p}catwalk.png"),
        ("block/steel_decor/steel_catwalk_plate.png", f"block/{p}decor/{p}catwalk_plate.png"),
        ("block/steel_decor/steel_grating.png", f"block/{p}decor/{p}grating.png"),
        ("block/infrastructure/steel_plating.png", f"block/infrastructure/{p}plating.png"),
        ("block/infrastructure/steel_bars.png", f"block/infrastructure/{p}bars.png"),
        ("block/infrastructure/steel_door_bottom.png", f"block/infrastructure/{p}door_bottom.png"),
        ("block/infrastructure/steel_door_top.png", f"block/infrastructure/{p}door_top.png"),
        ("item/infrastructure/steel_door.png", f"item/infrastructure/{p}door.png"),
    ):
        tit.recolour_file(src, dst, ramp=ramp, grey_only=("casing" in dst or "door" in dst))
    draw_lamp(metal, ramp)


def copy_text(src: Path, dst: Path, fn) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_text(fn(src.read_text(encoding="utf-8")), encoding="utf-8")


def decor_assets(metal: str) -> None:
    p = metal + "_"
    blocks = ASSETS / "models/block"

    def from_steel(text):  # `steel_x` -> `<metal>_x` wherever `steel_` starts a word
        return re.sub(r"(?<![A-Za-z_])steel_", p, text)

    def from_cast_iron(text):
        return text.replace("cast_iron_", p)

    def mirror(src_id, dst_id, fn):
        copy_text(ASSETS / "blockstates" / f"{src_id}.json", ASSETS / "blockstates" / f"{dst_id}.json", fn)
        copy_text(ASSETS / "models/item" / f"{src_id}.json", ASSETS / "models/item" / f"{dst_id}.json", fn)
        copy_text(CEMR / "loot_table/blocks" / f"{src_id}.json", CEMR / "loot_table/blocks" / f"{dst_id}.json", fn)

    for suffix in ("casing", "encased_shaft", "encased_cogwheel", "encased_large_cogwheel"):
        mirror("cast_iron_" + suffix, p + suffix, from_cast_iron)
        for f in sorted(blocks.glob(f"cast_iron_{suffix}*.json")):
            copy_text(f, blocks / f.name.replace("cast_iron_", p), from_cast_iron)
    for suffix in ("plating", "plating_slab", "plating_stairs", "plating_wall", "bars", "door"):
        mirror("steel_" + suffix, p + suffix, from_steel)
    infra = blocks / "infrastructure"
    for pattern in ("steel_plating*.json", "steel_bars*.json", "steel_door*.json"):
        for f in sorted(infra.glob(pattern)):
            copy_text(f, infra / f.name.replace("steel_", p, 1), from_steel)
    for suffix in ("catwalk", "catwalk_stairs", "grating"):
        mirror("steel_" + suffix, p + suffix, from_steel)
        for f in sorted(blocks.glob(f"steel_{suffix}*.json")):
            copy_text(f, blocks / f.name.replace("steel_", p, 1), from_steel)
    write_json(ASSETS / f"blockstates/{p}lamp.json", {"variants": {"": {"model": m(f"block/{p}lamp")}}})
    write_json(blocks / f"{p}lamp.json", {"parent": "minecraft:block/cube_all",
                                          "textures": {"all": m(f"block/{p}decor/{p}lamp")}})
    write_json(ASSETS / f"models/item/{p}lamp.json", {"parent": m(f"block/{p}lamp")})
    copy_text(CEMR / "loot_table/blocks/steel_sheet_block.json", CEMR / f"loot_table/blocks/{p}lamp.json",
              lambda t: t.replace("steel_sheet_block", p + "lamp"))


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def shaped(pattern, key, result_id, count=1, category="building"):
    return {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern, "key": key,
            "result": {"count": count, "id": result_id} if count != 1 else {"id": result_id}}


def stonecutting(ing, result_id, count=1):
    return {"type": "minecraft:stonecutting", "ingredient": ing, "result": {"count": count, "id": result_id}}


def decor_recipes(metal: str, part: str) -> None:
    p = metal + "_"
    plate, ing, rod = (tag(m(f"gated/{f}/{metal}")) for f in ("plates", "ingots", "rods"))
    write_json(REC / f"item_application/{p}casing.json", {
        "type": "create:item_application",
        "ingredients": [item("create:andesite_casing"), item(m(part))],
        "results": [{"id": m(p + "casing")}]})

    d = REC / "crafting/steel_variants"
    plating, catwalk = item(m(p + "plating")), item(m(p + "catwalk"))
    write_json(d / f"{p}plating.json", shaped(["PB", "BP"], {"P": plate, "B": item(m(p + "bolts"))}, m(p + "plating"), 4))
    write_json(d / f"{p}plating_slab.json", shaped(["###"], {"#": plating}, m(p + "plating_slab"), 6))
    write_json(d / f"{p}plating_stairs.json", shaped(["#  ", "## ", "###"], {"#": plating}, m(p + "plating_stairs"), 4))
    write_json(d / f"{p}plating_wall.json", shaped(["###", "###"], {"#": plating}, m(p + "plating_wall"), 6))
    write_json(d / f"{p}bars.json", shaped(["###", "###"], {"#": ing}, m(p + "bars"), 16))
    write_json(d / f"{p}door.json", shaped(["##", "##", "##"], {"#": plate}, m(p + "door"), 3))
    write_json(d / f"{p}catwalk.json", shaped(["###"], {"#": plate}, m(p + "catwalk"), 6))
    write_json(d / f"{p}catwalk_stairs.json", shaped(["#  ", "## ", "###"], {"#": catwalk}, m(p + "catwalk_stairs"), 4))
    write_json(d / f"{p}grating.json", shaped(["SB", "BS"], {"S": plate, "B": item("minecraft:iron_bars")}, m(p + "grating"), 4))
    write_json(d / f"{p}lamp.json", shaped(["RPR", "PGP", "RPR"], {"R": rod, "P": plate, "G": item("minecraft:glowstone")}, m(p + "lamp"), 4))

    s = REC / "stonecutting/steel_variants"
    write_json(s / f"{p}plating_slab.json", stonecutting(plating, m(p + "plating_slab"), 2))
    write_json(s / f"{p}plating_stairs.json", stonecutting(plating, m(p + "plating_stairs")))
    write_json(s / f"{p}plating_wall.json", stonecutting(plating, m(p + "plating_wall")))
    write_json(s / f"{p}catwalk_from_sheet.json", stonecutting(plate, m(p + "catwalk"), 2))
    write_json(s / f"{p}catwalk_stairs_from_catwalk.json", stonecutting(catwalk, m(p + "catwalk_stairs")))
    write_json(s / f"{p}grating_from_sheet.json", stonecutting(plate, m(p + "grating"), 2))


def decor_tags() -> None:
    every = [m(f"{metal}_{d}") for metal in METALS for d in DECOR]
    tag_add("mineable/pickaxe", [i.split(":")[1] for i in every])
    tag_add("needs_iron_tool", [i.split(":")[1] for i in every])
    for path in ("create/tags/block/casing.json", "create/tags/item/casing.json"):
        tag_add(str(DATA / path), [m(f"{metal}_casing") for metal in METALS])
    for name, suffixes in (("doors", ["door"]), ("walls", ["plating_wall"]), ("slabs", ["plating_slab"]),
                           ("stairs", ["plating_stairs", "catwalk_stairs"])):
        tag_add(str(DATA / f"minecraft/tags/block/{name}.json"), [m(f"{metal}_{s}") for metal in METALS for s in suffixes])


# ---- Signature parts and the Alloy Annealer ------------------------------------------------------------------------

def part_texture(part: str, ramp) -> None:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    rnd = random.Random(part)
    dark, shade_, mid, hi, shine = (tuple(c) + (255,) for _, c in ramp)

    def rect(x0, y0, x1, y1, base):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                edge = x in (x0, x1) or y in (y0, y1)
                px[x, y] = dark if edge else (hi if rnd.random() < 0.12 else base)

    if part == "polished_stainless_sheet":
        rect(2, 3, 13, 12, mid)
        for k in range(8):
            for off in (0, 4):
                x, y = 4 + off + k // 2, 11 - k
                if 2 < x < 13 and 3 < y < 12:
                    px[x, y] = shine
    elif part == "electrical_lamination":
        for n, y in enumerate((2, 6, 10)):
            rect(2 + n % 2, y, 12 + n % 2, y + 3, mid)
    elif part == "weathering_cladding_sheet":
        rect(3, 2, 12, 13, mid)
        for x in (5, 8, 11):
            for y in range(3, 13):
                px[x, y] = shade_
    elif part == "armour_plate":
        rect(2, 2, 13, 13, mid)
        for cx, cy in ((4, 4), (11, 4), (4, 11), (11, 11)):
            px[cx, cy] = shine
        rect(5, 6, 10, 9, shade_)
    elif part == "white_iron_grinding_ball":
        for cx, cy, r in ((5, 6, 3), (11, 7, 3), (7, 11, 3)):
            for y in range(16):
                for x in range(16):
                    d = (x - cx) ** 2 + (y - cy) ** 2
                    if d <= r * r + 1:
                        px[x, y] = dark if d > r * r - 3 else shine if (x, y) == (cx - 1, cy - 1) else mid
    else:  # silal_grate_bar
        for x in (3, 7, 11):
            rect(x, 2, x + 2, 13, mid)
        rect(2, 4, 14, 5, shade_)
        rect(2, 10, 14, 11, shade_)
    dst = TEX / f"item/steel_variants/{part}.png"
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)
    write_json(ASSETS / f"models/item/{part}.json", {"parent": "minecraft:item/generated",
                                                     "textures": {"layer0": m(f"item/steel_variants/{part}")}})


def annealer() -> None:
    tex = {"casing": m("block/infrastructure/steel_plating"), "iron": "minecraft:block/iron_block",
           "brick": "minecraft:block/deepslate_bricks", "water": "minecraft:block/light_blue_terracotta",
           "hot": "minecraft:block/orange_terracotta", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
           "particle": "minecraft:block/iron_block"}
    frame = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        frame.append(box([x, 4, z], [x + 2, 14, z + 2], "#iron", name="post%d" % i))
    frame += [box([2, 4, 1], [14, 7, 5], "#water", name="quench_trough"),
              box([2, 4, 11], [14, 7, 15], "#brick", name="hearth"), box([3, 7, 12], [13, 8, 14], "#hot", name="coals"),
              box([0, 14, 0], [16, 16, 2], "#casing", name="beam_n"), box([0, 14, 14], [16, 16, 16], "#casing", name="beam_s")]
    drum = [tan.shaft([6, 4, 6], [10, 9, 10]), box([3, 9, 5], [13, 14, 11], "#iron", name="drum"),
            box([2, 10, 6], [14, 13, 10], "#casing", name="drum_bands")]
    tan.machine("alloy_annealer", tex, frame, ("casing", "iron", "water", "brick", "hot"), "drum", drum,
                ("axis", "axis_top", "iron", "casing"))
    tan.loot_table("alloy_annealer")
    tag_add("mineable/pickaxe", ["alloy_annealer"])
    tag_add("needs_iron_tool", ["alloy_annealer"])

    write_json(REC / "crafting/steel_variants/alloy_annealer.json", shaped(
        ["PMP", "SRS", "PCP"],
        {"P": tag(m("gated/plates/steel")), "M": item(m("thermal_mechanism")), "S": item("create:shaft"),
         "R": item("create:item_drain"), "C": item(m("steel_casing"))}, m("alloy_annealer"), category="misc"))


def annealing_recipes() -> None:
    for metal, (_, part, _, form, count_in, count_out) in METALS.items():
        ingredients = [tag(m(f"gated/{form}/{metal}"))] * count_in
        ingredients.append({"type": "neoforge:single", "fluid": "minecraft:water", "amount": WATER})
        res = {"id": m(part)}
        if count_out != 1:
            res["count"] = count_out
        write_json(REC / f"annealing/{part}.json", {"type": m("annealing"), "ingredients": ingredients,
                                                    "results": [res], "processing_time": ANNEAL_TICKS})


# ---- Advancements and lang -----------------------------------------------------------------------------------------

def advancements() -> None:
    def own(*ids):
        return {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": m(i)}]}} for i in ids}

    def placed(block):
        return {"place": {"trigger": "minecraft:placed_block", "conditions": {"location": [
            {"condition": "minecraft:block_state_property", "block": m(block)}]}}}

    tree = [("root", None, "electrical_steel_ingot", "task", own(*(f"{k}_ingot" for k in METALS)),
             "Steel Variants", "Alloy a side-grade of Steel or Cast Iron in a superheated Alloy Hearth")]
    titles = {"electrical_steel": ("Current Affairs", "Alloy Electrical Steel"),
              "weathering_steel": ("Ages Well", "Alloy Weathering Steel"),
              "armour_steel": ("Thick Skin", "Alloy Armour Steel"),
              "white_iron": ("Hard as Teeth", "Alloy White Iron"),
              "silal": ("Keeps Its Cool, Hot", "Alloy Silal")}
    for metal, (title, desc) in titles.items():
        tree.append((metal, "root", f"{metal}_ingot", "task", own(f"{metal}_ingot"), title, desc))
    tree.append(("alloy_annealer", "root", "alloy_annealer", "task", placed("alloy_annealer"), "Slow Cooled",
                 "Place an Alloy Annealer"))
    tree.append(("casing", "alloy_annealer", "armour_steel_casing", "goal", own(*(f"{k}_casing" for k in METALS)),
                 "Cased in Character", "Make a casing from one of the variant alloys"))
    for adv_id, parent, icon, frame, criteria, title, desc in tree:
        key = f"advancements.{MOD}.steel_variants.{adv_id}"
        data = {"display": {"icon": {"id": m(icon)}, "title": {"translate": key + ".title"},
                            "description": {"translate": key + ".description"}, "frame": frame, "show_toast": True,
                            "announce_to_chat": True, "hidden": False},
                "criteria": criteria, "requirements": [list(criteria)]}
        if parent:
            data["parent"] = m(f"steel_variants/{parent}")
        else:
            data["display"]["background"] = m("textures/block/steel_sheet_block.png")
        write_json(CEMR / f"advancement/steel_variants/{adv_id}.json", data)
        LANG[key + ".title"] = title
        LANG[key + ".description"] = desc


def lang() -> None:
    names = {"casing": "Casing", "encased_shaft": "Encased Shaft", "encased_cogwheel": "Encased Cogwheel",
             "encased_large_cogwheel": "Encased Large Cogwheel", "plating": "Plating", "plating_slab": "Plating Slab",
             "plating_stairs": "Plating Stairs", "plating_wall": "Plating Wall", "grating": "Grating", "catwalk": "Catwalk",
             "catwalk_stairs": "Catwalk Stairs", "bars": "Bars", "door": "Door", "lamp": "Lamp"}
    for metal, (name, part, part_name, *_rest) in METALS.items():
        LANG[f"item.{MOD}.{part}"] = part_name
        for suffix, label in names.items():
            kind = "item" if suffix == "door" else "block"
            LANG[f"{kind}.{MOD}.{metal}_{suffix}"] = f"{name} {label}"
    b = f"block.{MOD}.alloy_annealer"
    LANG[b] = "Alloy Annealer"
    LANG[b + ".tooltip.summary"] = "Heats and _water-quenches_ each variant alloy into its _signature part_."
    LANG[b + ".tooltip.condition1"] = "When powered from below"
    LANG[b + ".tooltip.behaviour1"] = f"Works what is put in, faster the faster it turns. Each run uses {WATER} mB of water from its tank."
    LANG[b + ".tooltip.condition2"] = "When its output is full"
    LANG[b + ".tooltip.behaviour2"] = "It _stalls_ until there is room."
    LANG[f"{MOD}.recipe.annealing"] = "Annealing"
    K = f"{MOD}.info.steel_variants."
    LANG[K + "alloy_annealer"] = (
        f"The Alloy Annealer (Thermal gated, {STRESS} SU per RPM) takes water through a pipe and, per {WATER} mB, turns: a Stainless "
        "Steel Sheet into a Polished Stainless Sheet, an Electrical Steel Sheet into 2 Laminations, a Weathering Steel Sheet into a "
        "Cladding Sheet, 2 Armour Steel Sheets into an Armour Plate, a White Iron Ingot into 4 Grinding Balls and a Silal Ingot into "
        f"2 Grate Bars ({ANNEAL_TICKS} ticks at 16 RPM). Nothing turns a part back into metal.")
    LANG[K + "casing"] = (
        "Each variant casing is an Andesite Casing with that alloy's annealed part applied to it. It encases shafts and cogwheels "
        "like Create's casings. Each alloy also has Plating (with slab, stairs and wall), Grating, Catwalk (with stairs), Bars, "
        "Door and Lamp.")
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)


def main() -> None:
    for metal, info in METALS.items():
        ramp = RAMPS[metal]
        decor_textures(metal, ramp)
        decor_assets(metal)
        decor_recipes(metal, info[1])
        part_texture(info[1], ramp)
    decor_tags()
    annealer()
    annealing_recipes()
    advancements()
    lang()
    print(f"Generated Steel Variants chat 1: {len(METALS)} decor sets, the Alloy Annealer, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
