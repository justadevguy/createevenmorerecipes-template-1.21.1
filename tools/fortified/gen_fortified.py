#!/usr/bin/env python3
"""Fortified Steel generator (Supercompressed chat 5a): Molten Fortified Steel recipes, advancements, JEI info lang.

Usage (repo root): python3 tools/fortified/gen_fortified.py     (a rerun must leave `git status` clean)

The Fortified Steel part set (ingot, nugget, sheet, rod, gear, ... and their c: / gated/ tags) comes from the alloy
generators (`UtilityMetal.FORTIFIED_STEEL`, tools/alloys/gen_alloy_*.py), as does its one production recipe, the
Tempering Bath's `recipe/tempering/fortified_steel_ingot.json` (1 Steel Ingot + Salt + 250 mB Ammonia -> 1 ingot).
This script owns:
  recipe/mixing/fortified/      remelt (superheated, like Steel / Carbon Steel / Titanium), 90 mB per ingot
  recipe/compacting/fortified/  the four Slag Mold casts (ingot 90, nugget 10, sheet 90, sheet block 810 mB)
  advancement/fortified/        root, sheet block, casing, upgrade (Bearing Kit or Gearset)
  lang                          fluid name, advancements, JEI info page (through tools/lang_add.py)
"""
from __future__ import annotations

import json
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
MOD = "createevenmorerecipes"
DATA = ROOT / "src/main/resources/data" / MOD
REC = DATA / "recipe"
LANG: dict[str, str] = {}


def write_json(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def m(i: str) -> str:
    return i if ":" in i else f"{MOD}:{i}"


def recipes() -> None:
    molten = m("molten_fortified_steel")
    write_json(REC / "mixing/fortified/fortified_steel_remelt.json", {
        "type": "create:mixing", "heat_requirement": "superheated",
        "ingredients": [{"tag": f"{MOD}:gated/ingots/fortified_steel"}],
        "results": [{"id": molten, "amount": 90}]})
    for shape, mold, amt, res in (("ingot", "ingot_mold", 90, "fortified_steel_ingot"), ("nugget", "nugget_mold", 10, "fortified_steel_nugget"),
                                  ("sheet", "sheet_mold", 90, "fortified_steel_sheet"), ("block", "block_mold", 810, "fortified_steel_sheet_block")):
        write_json(REC / f"compacting/fortified/fortified_steel_cast_{shape}.json", {
            "type": "create:compacting",
            "ingredients": [{"item": m(mold)}, {"type": "fluid_stack", "fluid": molten, "amount": amt}],
            "results": [{"id": m(res)}, {"id": m(mold)}]})


def advancements() -> None:
    def adv(name, icon, title, desc, parent=None, frame="task", background=None, items=None):
        display = {"icon": {"id": m(icon)},
                   "title": {"translate": f"advancements.{MOD}.fortified.{name}.title"},
                   "description": {"translate": f"advancements.{MOD}.fortified.{name}.description"},
                   "frame": frame, "show_toast": True, "announce_to_chat": parent is not None, "hidden": False}
        if background:
            display["background"] = background
        d = {"display": display,
             "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                       "conditions": {"items": [{"items": [m(i) for i in (items or [icon])]}]}}}}
        if parent:
            d["parent"] = f"{MOD}:fortified/{parent}"
        write_json(DATA / "advancement" / "fortified" / f"{name}.json", d)
        LANG[f"advancements.{MOD}.fortified.{name}.title"] = title
        LANG[f"advancements.{MOD}.fortified.{name}.description"] = desc

    adv("root", "fortified_steel_ingot", "Nitrided", "Nitride a Steel Ingot with Salt and Ammonia in a Tempering Bath.",
        background="minecraft:textures/block/cyan_terracotta.png")
    adv("sheet_block", "fortified_steel_sheet_block", "Hard Skin", "Cast Molten Fortified Steel into a Fortified Steel Sheet Block.",
        parent="root", frame="goal")
    adv("casing", "fortified_steel_casing", "Teal Deal", "Apply a Fortified Steel Sheet to an Andesite Casing to make a Fortified Steel Casing.",
        parent="root")
    adv("upgrade", "fortified_steel_gearset", "Nitrided Fittings", "Craft a Fortified Steel Bearing Kit or Gearset for your Workshop machines.",
        parent="root", items=["fortified_steel_bearing_kit", "fortified_steel_gearset"])


def info() -> None:
    LANG[f"{MOD}.info.fortified.fortified_steel"] = (
        "Fortified Steel sits between Steel and Titanium. A Tempering Bath nitrides one Steel Ingot with a Salt and 250 mB of "
        "Ammonia into one Fortified Steel Ingot (7 s); nothing turns it back. It melts (superheated) into Molten Fortified "
        "Steel and casts in the Slag Molds: 90 mB an ingot or sheet, 10 mB a nugget, 810 mB a sheet block.")
    LANG[f"fluid_type.{MOD}.molten_fortified_steel"] = "Molten Fortified Steel"


def main() -> None:
    recipes()
    advancements()
    info()
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)
    print(f"Generated Fortified Steel: 5 recipes, 4 advancements, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
