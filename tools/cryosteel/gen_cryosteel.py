#!/usr/bin/env python3
"""Cryosteel generator (Cryosteel chat 1): the Cryo Core line, the Blend, the Cryo Mechanism, Molten Cryosteel.

Usage (repo root, needs Pillow):  python3 tools/cryosteel/gen_cryosteel.py     (a rerun must leave `git status` clean)

The Cryosteel part set (ingot, nugget, sheet, rod, gear, ... and their c: / gated/ tags, part recipes, info text) comes
from the alloy generators (`UtilityMetal.CRYOSTEEL`, tools/alloys/gen_alloy_*.py). The Cryo Forge (wall, controller,
`grand_multiblock` recipes) comes from tools/multiblocks/gen_multiblocks.py. Java: `cryosteel/Cryosteel`.
This script owns:
  textures/item/cryosteel/      rime_dust, supercooled_frost_quartz, cryo_core, incomplete_cryo_core, cryosteel_blend,
                                cryo_mechanism, incomplete_cryo_mechanism (recoloured from the Blazesteel / Thermal items)
  models/item/                  the seven item models above
  recipe/crushing/cryosteel/    Blue Ice -> Rime Dust
  recipe/chilling/cryosteel/    Frost Quartz + Liquid Nitrogen at Absolute cold -> Supercooled Frost Quartz
  recipe/sequenced_assembly/cryosteel/  Cryo Core (on a Blazesteel Sheet), Cryo Mechanism (on a Thermal Mechanism)
  recipe/mixing/cryosteel/      the Blend (4 Blazesteel Ingots), the ingot remelt (90 mB)
  recipe/compacting/cryosteel/  the four Slag Mold casts (ingot 90, nugget 10, sheet 90, sheet block 810 mB)
  advancement/cryosteel/        root, supercooled, cryo_core, blend, cryo_forge, cryosteel, cryo_mechanism
  lang                          items, fluid, cold level `absolute`, advancements, JEI info pages (tools/lang_add.py)

Gate (tools/gates.json "cryosteel", checked by check_gates.py): nothing but a Cryo Forge `grand_multiblock` recipe may
consume a Cryosteel Blend. Never give the Blend a smelting, blasting, melting, freezing or chilling recipe.
"""
from __future__ import annotations

import json
import subprocess
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
MOD = "createevenmorerecipes"
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets" / MOD
DATA = RES / "data" / MOD
REC = DATA / "recipe"
TEX = ASSETS / "textures/item"
LANG: dict[str, str] = {}

# Ice ramp (dark navy -> pale ice-blue -> white), the colour of UtilityMetal.CRYOSTEEL (0xA8DCF0) at 0.55.
ICE = [(0.00, (0x14, 0x2A, 0x44)), (0.30, (0x46, 0x7E, 0xA8)), (0.55, (0xA8, 0xDC, 0xF0)),
       (0.80, (0xD8, 0xF2, 0xFC)), (1.00, (0xFA, 0xFE, 0xFF))]
# Violet-white ramp for the absolute-cold items (Liquid Helium): Supercooled Frost Quartz, the Cryo Core.
HELIUM = [(0.00, (0x22, 0x1E, 0x4A)), (0.30, (0x5A, 0x62, 0xB0)), (0.55, (0xA8, 0xC4, 0xF4)),
          (0.80, (0xDC, 0xE6, 0xFF)), (1.00, (0xFC, 0xFC, 0xFF))]

# id -> (source texture under textures/item, ramp, grey_only)
TEXTURES = {
    "rime_dust": ("cinder_dust", ICE, False),
    "supercooled_frost_quartz": ("tempered_ember_quartz", HELIUM, False),
    "cryo_core": ("ignition_core", HELIUM, False),
    "incomplete_cryo_core": ("incomplete_ignition_core", HELIUM, False),
    "cryosteel_blend": ("blazesteel_blend", ICE, False),
    # the mechanism keeps its brass/copper accents; only the grey metal turns to ice
    "cryo_mechanism": ("thermal_mechanism", ICE, True),
    "incomplete_cryo_mechanism": ("incomplete_thermal_mechanism", ICE, True),
}


def write_json(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def m(i: str) -> str:
    return i if ":" in i else f"{MOD}:{i}"


def item(i: str) -> dict:
    return {"item": m(i)}


def tag(t: str) -> dict:
    return {"tag": t if ":" in t else f"{MOD}:{t}"}


def fluid(f: str, amount: int) -> dict:
    return {"type": "neoforge:single", "fluid": m(f), "amount": amount}


# ---- Textures ---------------------------------------------------------------------------------------------------------

def lum(p) -> float:
    return (0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]) / 255.0


def ramp_colour(ramp, t: float):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def recolour(src: Path, ramp, grey_only: bool) -> Image.Image:
    img = Image.open(src).convert("RGBA")
    px = img.load()
    pick = [px[x, y] for y in range(img.height) for x in range(img.width) if px[x, y][3] > 0
            and (not grey_only or max(px[x, y][:3]) - min(px[x, y][:3]) <= 40)]
    if not pick:
        return img
    lo, hi = min(lum(p) for p in pick), max(lum(p) for p in pick)
    span = hi - lo or 1.0
    for y in range(img.height):
        for x in range(img.width):
            p = px[x, y]
            if p[3] == 0 or grey_only and max(p[:3]) - min(p[:3]) > 40:
                continue
            px[x, y] = ramp_colour(ramp, (lum(p) - lo) / span) + (p[3],)
    return img


def textures() -> None:
    for iid, (src, ramp, grey_only) in TEXTURES.items():
        out = TEX / "cryosteel" / f"{iid}.png"
        out.parent.mkdir(parents=True, exist_ok=True)
        recolour(TEX / f"{src}.png", ramp, grey_only).save(out)
        write_json(ASSETS / "models/item" / f"{iid}.json",
                   {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/cryosteel/{iid}"}})


# ---- Recipes ----------------------------------------------------------------------------------------------------------

def seq_step(kind: str, transitional: str, extra: dict | None = None) -> dict:
    ings = [item(transitional)] + ([extra] if extra else [])
    return {"type": f"create:{kind}", "ingredients": ings, "results": [{"id": m(transitional)}]}


def recipes() -> None:
    write_json(REC / "crushing/cryosteel/rime_dust.json", {
        "type": "create:crushing", "processing_time": 250,
        "ingredients": [item("minecraft:blue_ice")],
        "results": [{"id": m("rime_dust"), "count": 2}, {"id": m("rime_dust"), "chance": 0.5}]})
    # Absolute cold only: a Cryo Chiller beside a Liquid Helium Cold Plate
    write_json(REC / "chilling/cryosteel/supercooled_frost_quartz.json", {
        "type": f"{MOD}:chilling", "cold": "absolute",
        "ingredients": [item("frost_quartz"), fluid("liquid_nitrogen", 100)],
        "results": [{"id": m("supercooled_frost_quartz")}], "processing_time": 200})
    t = "incomplete_cryo_core"
    write_json(REC / "sequenced_assembly/cryosteel/cryo_core.json", {
        "type": "create:sequenced_assembly",
        "ingredient": tag("gated/plates/blazesteel"),
        "loops": 3,
        "results": [{"chance": 100.0, "id": m("cryo_core")}, {"chance": 6.0, "id": m("rime_dust")},
                    {"chance": 4.0, "id": m("blazesteel_sheet")}],
        "sequence": [seq_step("deploying", t, item("supercooled_frost_quartz")),
                     seq_step("deploying", t, item("rime_dust")),
                     seq_step("filling", t, fluid("liquid_helium", 250)),
                     seq_step("pressing", t)],
        "transitional_item": {"id": m(t)}})
    # The Blend: 4 Blazesteel Ingots in, and the Cryo Forge gives 4 Cryosteel Ingots back (no metal gained)
    write_json(REC / "mixing/cryosteel/cryosteel_blend.json", {
        "type": "create:mixing",
        "ingredients": [tag("gated/ingots/blazesteel")] * 4 + [item("rime_dust")] * 2 + [item("frost_quartz")] * 2
                       + [item("cryo_core"), fluid("liquid_nitrogen", 500)],
        "results": [{"id": m("cryosteel_blend")}]})
    t = "incomplete_cryo_mechanism"
    write_json(REC / "sequenced_assembly/cryosteel/cryo_mechanism.json", {
        "type": "create:sequenced_assembly",
        "ingredient": item("thermal_mechanism"),
        "loops": 1,
        "results": [{"id": m("cryo_mechanism")}],
        "sequence": [seq_step("deploying", t, tag("gated/plates/cryosteel")),
                     seq_step("deploying", t, tag("gated/bolts/cryosteel")),
                     seq_step("deploying", t, item("rime_dust")),
                     seq_step("filling", t, fluid("liquid_helium", 100)),
                     seq_step("pressing", t)],
        "transitional_item": {"id": m(t)}})
    molten = m("molten_cryosteel")
    write_json(REC / "mixing/cryosteel/cryosteel_remelt.json", {
        "type": "create:mixing", "heat_requirement": "superheated",
        "ingredients": [tag("gated/ingots/cryosteel")],
        "results": [{"id": molten, "amount": 90}]})
    for shape, mold, amt, res in (("ingot", "ingot_mold", 90, "cryosteel_ingot"), ("nugget", "nugget_mold", 10, "cryosteel_nugget"),
                                  ("sheet", "sheet_mold", 90, "cryosteel_sheet"), ("block", "block_mold", 810, "cryosteel_sheet_block")):
        write_json(REC / f"compacting/cryosteel/cryosteel_cast_{shape}.json", {
            "type": "create:compacting",
            "ingredients": [item(mold), {"type": "fluid_stack", "fluid": molten, "amount": amt}],
            "results": [{"id": m(res)}, {"id": m(mold)}]})


# ---- Advancements -----------------------------------------------------------------------------------------------------

def advancements() -> None:
    def adv(name, icon, title, desc, parent=None, frame="task", background=None, items=None):
        display = {"icon": {"id": m(icon)},
                   "title": {"translate": f"advancements.{MOD}.cryosteel.{name}.title"},
                   "description": {"translate": f"advancements.{MOD}.cryosteel.{name}.description"},
                   "frame": frame, "show_toast": True, "announce_to_chat": parent is not None, "hidden": False}
        if background:
            display["background"] = background
        d = {"display": display,
             "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                       "conditions": {"items": [{"items": [m(i) for i in (items or [icon])]}]}}}}
        if parent:
            d["parent"] = f"{MOD}:cryosteel/{parent}"
        write_json(DATA / "advancement/cryosteel" / f"{name}.json", d)
        LANG[f"advancements.{MOD}.cryosteel.{name}.title"] = title
        LANG[f"advancements.{MOD}.cryosteel.{name}.description"] = desc

    adv("root", "rime_dust", "Rime Time", "Crush Blue Ice into Rime Dust, the first step past Blazesteel.",
        background="minecraft:textures/block/blue_ice.png")
    adv("supercooled", "supercooled_frost_quartz", "Colder Than Cold",
        "Supercool Frost Quartz in a Cryo Chiller beside a Cold Plate filled with Liquid Helium (Absolute cold).", parent="root")
    adv("cryo_core", "cryo_core", "Heart of Ice", "Assemble a Cryo Core on a Blazesteel Sheet.", parent="supercooled")
    adv("blend", "cryosteel_blend", "Fire Meets Ice", "Mix four Blazesteel Ingots and a Cryo Core into a Cryosteel Blend.",
        parent="cryo_core")
    adv("cryo_forge", "cryo_forge_controller", "The Cryo Forge", "Craft a Cryo Forge Controller, the only forge that takes a Cryosteel Blend.",
        parent="blend")
    adv("cryosteel", "cryosteel_ingot", "Absolute Zero", "Forge Cryosteel in a Cryo Forge at Absolute cold.", parent="cryo_forge",
        frame="goal")
    adv("cryo_mechanism", "cryo_mechanism", "Frozen Clockwork", "Assemble a Cryo Mechanism, the key to every Cryosteel machine.",
        parent="cryosteel", frame="challenge")


# ---- Lang -------------------------------------------------------------------------------------------------------------

def lang() -> None:
    names = {"rime_dust": "Rime Dust", "supercooled_frost_quartz": "Supercooled Frost Quartz", "cryo_core": "Cryo Core",
             "incomplete_cryo_core": "Incomplete Cryo Core", "cryosteel_blend": "Cryosteel Blend",
             "cryo_mechanism": "Cryo Mechanism", "incomplete_cryo_mechanism": "Incomplete Cryo Mechanism"}
    for iid, name in names.items():
        LANG[f"item.{MOD}.{iid}"] = name
    LANG[f"item.{MOD}.cryosteel_blend.tooltip.summary"] = (
        "Only a _Cryo Forge_ at _Absolute_ cold turns it into _4 Cryosteel Ingots_. It cannot be smelted, melted or chilled.")
    LANG[f"item.{MOD}.cryo_mechanism.tooltip.summary"] = (
        "The _Cryosteel_ gate: every Cryosteel-grade machine needs one.")
    LANG[f"fluid_type.{MOD}.molten_cryosteel"] = "Molten Cryosteel"
    LANG[f"{MOD}.cold.absolute"] = "Absolute"
    LANG[f"{MOD}.info.cryosteel.cryosteel"] = (
        "Cryosteel is the metal above Blazesteel. Only the Cryo Forge makes it: one Cryosteel Blend (4 Blazesteel Ingots' "
        "worth) gives 4 Cryosteel Ingots or Sheets, so no metal is gained, and nothing turns Cryosteel back into Blazesteel. "
        "It melts (superheated) into Molten Cryosteel and casts in the Slag Molds: 90 mB an ingot or sheet, 10 mB a nugget, "
        "810 mB a sheet block.")
    LANG[f"{MOD}.info.cryosteel.cryo_core"] = (
        "The Cryo Core line: Crushing Wheels turn Blue Ice into 2 Rime Dust (+50%% a third). A Cryo Chiller at Absolute cold "
        "(a Cold Plate with Liquid Helium beside it) turns a Frost Quartz and 100 mB of Liquid Nitrogen into Supercooled "
        "Frost Quartz. Sequenced Assembly on a Blazesteel Sheet, 3 loops of deploy Supercooled Frost Quartz, deploy "
        "Rime Dust, fill 250 mB of Liquid Helium and press, makes a Cryo Core.")
    LANG[f"{MOD}.info.cryosteel.blend"] = (
        "A Mixer (no heat) turns 4 Blazesteel Ingots, 2 Rime Dust, 2 Frost Quartz, a Cryo Core and 500 mB of Liquid "
        "Nitrogen into a Cryosteel Blend. Only the Cryo Forge consumes it: it has no smelting, blasting, melting, freezing "
        "or chilling recipe.")
    LANG[f"{MOD}.info.cryosteel.cryo_mechanism"] = (
        "Sequenced Assembly on a Thermal Mechanism: deploy a Cryosteel Sheet, Cryosteel Bolts and Rime Dust, fill 100 mB of "
        "Liquid Helium, press. Every Cryosteel-grade machine needs a Cryo Mechanism.")
    LANG[f"{MOD}.info.cryosteel.cryo_forge"] = (
        "The Cryo Forge is a 5x4x5 Grand Multiblock (Blazesteel tier) of Cryo Forge Casing, driven by a Kinetic Port. It needs "
        "Absolute cold: a Cold Plate filled with Liquid Helium touching the controller (below or in front) or a Heat Input "
        "Hatch. The plate drains only while the forge has work. 4 Cryosteel Blends and 1000 mB of Liquid Nitrogen make 16 "
        "Cryosteel Ingots or 16 Sheets, boiling off 2000 mB of Nitrogen; 3240 mB of Molten Cryosteel and 500 mB of Liquid "
        "Nitrogen cast 4 Sheet Blocks.")
    LANG[f"{MOD}.info.cryosteel.absolute_cold"] = (
        "Absolute cold, the coldest level, comes from a Cold Plate filled with Liquid Helium (Liquid Nitrogen gives "
        "Cryogenic). It satisfies every lower level, and the Cryo Forge and the Supercooled Frost Quartz chilling need it.")


def main() -> None:
    textures()
    recipes()
    advancements()
    lang()
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)
    print(f"Generated Cryosteel: {len(TEXTURES)} textures, 10 recipes, 7 advancements, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
