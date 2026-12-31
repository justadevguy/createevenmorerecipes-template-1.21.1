#!/usr/bin/env python3
"""Deep Freeze generator (Deep Freeze chat 1): the Chilled, Frozen and Ice Mechanisms and their advancements.

Usage (repo root, needs Pillow):  python3 tools/deepfreeze/gen_deepfreeze.py     (a rerun must leave `git status` clean)

The cold gate: three mechanisms between the Thermal Mechanism and the Cryo Mechanism (which stays on top and is made by
tools/cryosteel/gen_cryosteel.py, unchanged). Each is a sequenced assembly on the one before, so everything made from them
inherits the Thermal gate:  Thermal -> Chilled -> Frozen -> Ice.  Java: `deepfreeze/DeepFreeze`.
This script owns:
  textures/item/deepfreeze/     the three mechanisms and their incomplete items (recoloured Thermal Mechanism, own ramps)
  models/item/                  the six item models above
  recipe/sequenced_assembly/deepfreeze/  chilled_mechanism, frozen_mechanism, ice_mechanism
  advancement/deepfreeze/       chilled_mechanism, frozen_mechanism, ice_mechanism (children of cryosteel/root)
  lang                          items, tooltips, advancements, JEI info pages (tools/lang_add.py)

Gate (tools/gates.json "cold", checked by check_gates.py gate-cold*): the ladder bases, no Mechanism Fabricator recipe, the
gated item patterns of each chat. The mechanisms are never made by crafting or the Mechanism Fabricator.
First steps (check_assembly_routes.py): Chilled opens with deploy Packed Ice (no other Thermal-based route does).
Later chats of the update add their gated items to gates.json and their own generators; this one stays the three mechanisms.
"""
from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "cryosteel"))
from gen_cryosteel import (ASSETS, DATA, MOD, REC, ROOT, TEX, fluid, item, m, recolour, seq_step, tag,  # noqa: E402
                           write_json)

LANG: dict[str, str] = {}

# Three ramps, each colder than the one before (the Cryo Mechanism keeps the cryosteel ICE ramp).
CHILLED = [(0.00, (0x14, 0x30, 0x38)), (0.30, (0x2E, 0x7E, 0x88)), (0.55, (0x6C, 0xCC, 0xC8)),
           (0.80, (0xC0, 0xF0, 0xEC)), (1.00, (0xF2, 0xFF, 0xFC))]
FROZEN = [(0.00, (0x12, 0x20, 0x44)), (0.30, (0x34, 0x62, 0xAC)), (0.55, (0x78, 0xB0, 0xEC)),
          (0.80, (0xC4, 0xE0, 0xFF)), (1.00, (0xF4, 0xFA, 0xFF))]
GLACIAL = [(0.00, (0x1E, 0x38, 0x5C)), (0.30, (0x5C, 0xB0, 0xDC)), (0.55, (0xB4, 0xEC, 0xFC)),
           (0.80, (0xE6, 0xFC, 0xFF)), (1.00, (0xFF, 0xFF, 0xFF))]

# id -> (source texture under textures/item, ramp)
TEXTURES = {
    "chilled_mechanism": ("thermal_mechanism", CHILLED),
    "incomplete_chilled_mechanism": ("incomplete_thermal_mechanism", CHILLED),
    "frozen_mechanism": ("thermal_mechanism", FROZEN),
    "incomplete_frozen_mechanism": ("incomplete_thermal_mechanism", FROZEN),
    "ice_mechanism": ("thermal_mechanism", GLACIAL),
    "incomplete_ice_mechanism": ("incomplete_thermal_mechanism", GLACIAL),
}


def textures() -> None:
    for iid, (src, ramp) in TEXTURES.items():
        out = TEX / "deepfreeze" / f"{iid}.png"
        out.parent.mkdir(parents=True, exist_ok=True)
        recolour(TEX / f"{src}.png", ramp, True).save(out)  # grey metal turns to ice, brass/copper accents stay
        write_json(ASSETS / "models/item" / f"{iid}.json",
                   {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/deepfreeze/{iid}"}})


def assembly(name: str, base: str, steps: list[tuple[str, dict]]) -> None:
    t = f"incomplete_{name}"
    write_json(REC / f"sequenced_assembly/deepfreeze/{name}.json", {
        "type": "create:sequenced_assembly",
        "ingredient": item(base),
        "loops": 1,
        "results": [{"id": m(name)}],
        "sequence": [seq_step(kind, t, extra) for kind, extra in steps] + [seq_step("pressing", t)],
        "transitional_item": {"id": m(t)}})


def recipes() -> None:
    # Chilled: opens with deploy Packed Ice, which no other Thermal-Mechanism route does (check_assembly_routes.py)
    assembly("chilled_mechanism", "thermal_mechanism", [
        ("deploying", item("minecraft:packed_ice")), ("filling", fluid("coolant", 100)),
        ("deploying", tag("gated/bolts/steel"))])
    assembly("frozen_mechanism", "chilled_mechanism", [
        ("filling", fluid("chilled_brine", 100)), ("deploying", item("frost_quartz")), ("deploying", item("rime_dust"))])
    assembly("ice_mechanism", "frozen_mechanism", [
        ("filling", fluid("liquid_nitrogen", 100)), ("deploying", item("minecraft:blue_ice")),
        ("deploying", item("rime_dust")), ("deploying", tag("gated/plates/hardened_steel"))])


def advancements() -> None:
    def adv(name, icon, title, desc, parent, frame="task"):
        d = {"parent": parent,
             "display": {"icon": {"id": m(icon)},
                         "title": {"translate": f"advancements.{MOD}.deepfreeze.{name}.title"},
                         "description": {"translate": f"advancements.{MOD}.deepfreeze.{name}.description"},
                         "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
             "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                       "conditions": {"items": [{"items": [m(icon)]}]}}}}
        write_json(DATA / "advancement/deepfreeze" / f"{name}.json", d)
        LANG[f"advancements.{MOD}.deepfreeze.{name}.title"] = title
        LANG[f"advancements.{MOD}.deepfreeze.{name}.description"] = desc

    adv("chilled_mechanism", "chilled_mechanism", "Cool Customer",
        "Assemble a Chilled Mechanism on a Thermal Mechanism, the first cold gate.", f"{MOD}:cryosteel/root")
    adv("frozen_mechanism", "frozen_mechanism", "Frozen Solid",
        "Assemble a Frozen Mechanism on a Chilled Mechanism.", f"{MOD}:deepfreeze/chilled_mechanism")
    adv("ice_mechanism", "ice_mechanism", "Ice Cold Clockwork",
        "Assemble an Ice Mechanism on a Frozen Mechanism; only the Cryo Mechanism ranks higher.",
        f"{MOD}:deepfreeze/frozen_mechanism", frame="goal")


def lang() -> None:
    names = {"chilled_mechanism": "Chilled Mechanism", "frozen_mechanism": "Frozen Mechanism", "ice_mechanism": "Ice Mechanism"}
    for iid, name in names.items():
        LANG[f"item.{MOD}.{iid}"] = name
        LANG[f"item.{MOD}.incomplete_{iid}"] = "Incomplete " + name
    LANG[f"item.{MOD}.chilled_mechanism.tooltip.summary"] = (
        "The first _cold gate_: Chilled-level cold machines need one. Built on a Thermal Mechanism.")
    LANG[f"item.{MOD}.frozen_mechanism.tooltip.summary"] = (
        "The second _cold gate_: Frozen-level cold machines need one. Built on a Chilled Mechanism.")
    LANG[f"item.{MOD}.ice_mechanism.tooltip.summary"] = (
        "The third _cold gate_: Cryogenic-level and top machines need one. Built on a Frozen Mechanism.")
    LANG[f"{MOD}.info.deepfreeze.chilled_mechanism"] = (
        "Sequenced Assembly on a Thermal Mechanism: deploy Packed Ice, fill 100 mB of Coolant, deploy a Steel Bolt, press. "
        "The first of three cold gate items (Chilled, Frozen, Ice); cold machines of the Deep Freeze update hold one, so "
        "they stay behind the Thermal gate too. It cannot be made by crafting or the Mechanism Fabricator.")
    LANG[f"{MOD}.info.deepfreeze.frozen_mechanism"] = (
        "Sequenced Assembly on a Chilled Mechanism: fill 100 mB of Chilled Brine, deploy Frost Quartz and Rime Dust, press. "
        "Frozen-level cold machines (crystallizer, deposition chamber, frost armor) need one.")
    LANG[f"{MOD}.info.deepfreeze.ice_mechanism"] = (
        "Sequenced Assembly on a Frozen Mechanism: fill 100 mB of Liquid Nitrogen, deploy Blue Ice, Rime Dust and a Hardened "
        "Steel Plate, press. Cryogenic-level and top cold machines (magnets, grand structures, the cryo launcher) need one. "
        "The Cryo Mechanism (Absolute cold, Cryosteel) stays above it and is made as before.")


def main() -> None:
    textures()
    recipes()
    advancements()
    lang()
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)
    print(f"Generated Deep Freeze: {len(TEXTURES)} textures, 3 recipes, 3 advancements, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
