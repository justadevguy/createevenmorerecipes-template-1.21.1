#!/usr/bin/env python3
"""Deep Freeze chat 5 generator: the Boil-Off Turbine (+ Compressed twin) and the Magnetic Collector. The two Grand structures
(Superconductor Foundry, Deep Freeze Hall) are rows in `tools/multiblocks/gen_multiblocks.py`, not here.

Usage (repo root, needs Pillow):  python3 tools/deepfreeze/gen_power.py     (a rerun must leave `git status` clean)

Java: `deepfreeze/{BoilOff,BoilOffTurbineBlockEntity,MagneticCollectorBlock}` (the turbine is a fluids3 `TankGeneratorBlock`).
This script owns, for boil_off_turbine, compressed_boil_off_turbine and magnetic_collector:
  textures/block/deepfreeze/*.png, models/block/deepfreeze/*.json, models/item, blockstates, loot tables, mineable/pickaxe entries,
  recipe/crafting/deepfreeze/<id>.json, advancement/deepfreeze/{boil_off_turbine,magnetic_collector,deep_freeze_hall,
  superconductor_foundry}.json, their lang, JEI info text and the `gates.json` "cold" patterns of the chat (text insert, rerun-safe).
Hand-copied numbers (change lang, JEI and the guide together): turbine 10 mB Liquid Nitrogen a second -> 10 mB Nitrogen, 32 RPM,
8 SU per RPM (256 SU; Compressed x8: 80 mB, 2048 SU), tanks 4000 mB (Compressed 32,000); Collector range 8, one pulse a second,
2 blocks a hop, 32 items a pulse, catch 1.6 blocks. Gates: turbine pair, Collector and both controllers need an Ice Mechanism
(the Foundry's controller holds the Cryo Mechanism, which ranks above it).
"""
from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
for sub in ("fluids3", "fluids", "workshop", "cryosteel"):
    sys.path.insert(0, str(ROOT / "tools" / sub))
import gen_fe3_power as P  # noqa: E402  (side(), RAMPS, GLOW, DARK, SEEDS, oil helpers)
import gen_fe3_tiers as T  # noqa: E402  (frame(): the gold Compressed frame)
from gen_cryosteel import ASSETS, DATA, MOD, REC, item, m, tag, write_json  # noqa: E402
from workshop_common import box  # noqa: E402
from PIL import Image  # noqa: E402

oil = P.oil
LANG: dict[str, str] = {}
TEX = ASSETS / "textures/block/deepfreeze"
ICE = [(0x2A, 0x4A, 0x66), (0x6C, 0xA4, 0xCC), (0xA8, 0xD8, 0xF0), (0xE4, 0xF8, 0xFF)]
TURBINE_GLOW = (0xB8, 0xF0, 0xFF)
TURBINE_DARK = (0x10, 0x24, 0x34)
P.RAMPS["boil_off_turbine"] = ICE
P.GLOW["boil_off_turbine"] = TURBINE_GLOW
P.DARK["boil_off_turbine"] = TURBINE_DARK
P.SEEDS["boil_off_turbine"] = 460
ROT = (("north", 0), ("east", 90), ("south", 180), ("west", 270))
BLOCKS = ["boil_off_turbine", "compressed_boil_off_turbine", "magnetic_collector"]


def save(name: str, img: Image.Image) -> None:
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / f"{name}.png")


def tex(name: str) -> str:
    return f"{MOD}:block/deepfreeze/{name}"


def variant(model: str, y: int) -> dict:
    return {"model": model} if y == 0 else {"model": model, "y": y}


def assets() -> None:
    plain = {"side": P.side("boil_off_turbine"), "top": oil.grille(ICE, 461),
             "front": oil.disc(ICE, 462, TURBINE_DARK), "front_lit": oil.disc(ICE, 462, TURBINE_GLOW)}
    for block in ("boil_off_turbine", "compressed_boil_off_turbine"):
        for part, img in plain.items():
            save(f"{block}_{part}", T.frame(img) if block.startswith("compressed") else img)
        for lit in (False, True):
            front = "_front_lit" if lit else "_front"
            write_json(ASSETS / "models/block/deepfreeze" / f"{block}{'_lit' if lit else ''}.json", {
                "textures": {"side": tex(f"{block}_side"), "top": tex(f"{block}_top"), "front": tex(block + front),
                             "particle": tex(f"{block}_side")},
                "elements": [box((0, 0, 0), (16, 16, 12), {"north": "#front", "south": "#side", "east": "#side", "west": "#side",
                                                           "up": "#top", "down": "#top"})]})
        write_json(ASSETS / "blockstates" / f"{block}.json", {"variants": {
            f"facing={f},lit={str(lit).lower()}": variant(tex(block + ("_lit" if lit else "")), y)
            for f, y in ROT for lit in (False, True)}})
        write_json(ASSETS / "models/item" / f"{block}.json", {"parent": tex(block)})
        write_json(DATA / "loot_table/blocks" / f"{block}.json", loot(block))
    # Magnetic Collector: a cube, ring-wound top, banded sides
    side = oil.plate(ICE, 470)
    px = side.load()
    for x in range(1, 15):
        px[x, 6] = TURBINE_GLOW + (255,)
        px[x, 9] = TURBINE_GLOW + (255,)
        px[x, 7] = ICE[0] + (255,)
        px[x, 8] = ICE[0] + (255,)
    save("magnetic_collector_side", side)
    save("magnetic_collector_top", oil.disc(ICE, 472, TURBINE_GLOW))
    save("magnetic_collector_bottom", oil.grille(ICE, 473))
    write_json(ASSETS / "models/block/deepfreeze/magnetic_collector.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"side": tex("magnetic_collector_side"), "top": tex("magnetic_collector_top"),
                     "bottom": tex("magnetic_collector_bottom")}})
    write_json(ASSETS / "models/item/magnetic_collector.json", {"parent": tex("magnetic_collector")})
    write_json(ASSETS / "blockstates/magnetic_collector.json", {"variants": {"": {"model": tex("magnetic_collector")}}})
    write_json(DATA / "loot_table/blocks/magnetic_collector.json", loot("magnetic_collector"))


def loot(block: str) -> dict:
    return {"type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": m(block)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]}


def recipes() -> None:
    def shaped(name, pattern, key):
        write_json(REC / "crafting/deepfreeze" / f"{name}.json", {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": 1, "id": m(name)}})
    steel = tag("gated/plates/steel")
    # Ice-gated (LN2 is Cryogenic): a Gas Turbine, two tanks, a Cold Plate and the Ice Mechanism
    shaped("boil_off_turbine", ["PXP", "TMT", "PCP"],
           {"P": steel, "X": item("gas_turbine"), "T": item("create:fluid_tank"), "M": item("ice_mechanism"), "C": item("cold_plate")})
    shaped("compressed_boil_off_turbine", ["SMS", " X ", "S S"],
           {"S": item("steel_sheet_block"), "M": item("thermal_mechanism"), "X": item("boil_off_turbine")})
    shaped("magnetic_collector", ["PIP", "HXH", "PPP"],
           {"P": tag("gated/plates/cryosteel"), "I": item("ice_mechanism"), "H": item("minecraft:hopper"),
            "X": item("superconducting_magnet")})


def tags() -> None:
    subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), "mineable/pickaxe", *BLOCKS], check=True, cwd=ROOT,
                   stdout=subprocess.DEVNULL)


def advancements() -> None:
    def adv(name, icon, title, desc, parent, frame="task"):
        write_json(DATA / "advancement/deepfreeze" / f"{name}.json", {
            "parent": parent,
            "display": {"icon": {"id": m(icon)},
                        "title": {"translate": f"advancements.{MOD}.deepfreeze.{name}.title"},
                        "description": {"translate": f"advancements.{MOD}.deepfreeze.{name}.description"},
                        "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
            "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                      "conditions": {"items": [{"items": [m(icon)]}]}}}})
        LANG[f"advancements.{MOD}.deepfreeze.{name}.title"] = title
        LANG[f"advancements.{MOD}.deepfreeze.{name}.description"] = desc
    pre = f"{MOD}:deepfreeze/"
    adv("boil_off_turbine", "boil_off_turbine", "Boil-Off Power", "Craft a Boil-Off Turbine: Liquid Nitrogen boiling back to gas spins a shaft.",
        pre + "ice_mechanism")
    adv("magnetic_collector", "magnetic_collector", "Iron Hand", "Craft a Magnetic Collector to drag dropped items to one spot.",
        pre + "superconducting_magnet")
    adv("deep_freeze_hall", "deep_freeze_hall_controller", "Walk-In Freezer", "Craft a Deep Freeze Hall controller: the Flash Freezer in bulk.",
        pre + "flash_freezer")
    adv("superconductor_foundry", "superconductor_foundry_controller", "Superconductor Works",
        "Craft a Superconductor Foundry controller, the first Cryosteel-tier structure.", pre + "superconducting_magnet", "goal")


def lang() -> None:
    names = {"boil_off_turbine": "Boil-Off Turbine", "compressed_boil_off_turbine": "Compressed Boil-Off Turbine",
             "magnetic_collector": "Magnetic Collector"}
    for bid, name in names.items():
        LANG[f"block.{MOD}.{bid}"] = name
    t = lambda bid, kind, text: LANG.__setitem__(f"block.{MOD}.{bid}.tooltip.{kind}", text)  # noqa: E731
    t("boil_off_turbine", "summary", "Spins a shaft on _Liquid Nitrogen_ boiling back to gas: 10 mB a second, 32 RPM, 8 SU per RPM.")
    t("boil_off_turbine", "condition1", "Liquid Nitrogen in the input tank, shaft out of the back")
    t("boil_off_turbine", "behaviour1", "Each second 10 mB of Liquid Nitrogen becomes 10 mB of Nitrogen gas in the output tank "
      "(empty it with a pipe or the turbine stops). A redstone signal stops it. Making the Liquid Nitrogen costs several times the "
      "stress the turbine returns.")
    t("compressed_boil_off_turbine", "summary", "The _Compressed_ Boil-Off Turbine: 8x the tanks and 8x the flow for 8x the stress capacity.")
    t("compressed_boil_off_turbine", "condition1", "Crafted from the plain turbine")
    t("compressed_boil_off_turbine", "behaviour1", "80 mB of Liquid Nitrogen a second, 32 RPM, 64 SU per RPM, 32,000 mB tanks. "
      "A Thermal Mechanism and four Steel Sheet Blocks around it; the same efficiency in an eighth of the space.")
    t("magnetic_collector", "summary", "Drags dropped items within 8 blocks to itself, once a second.")
    t("magnetic_collector", "condition1", "A clear line to the item; an inventory touching it to catch the items")
    t("magnetic_collector", "behaviour1", "Moves up to 32 items a pulse 2 blocks nearer; items within 1.6 blocks go into any hopper, "
      "chest or barrel touching the Collector. A redstone signal pauses it.")
    LANG[f"{MOD}.info.deepfreeze.boil_off_turbine"] = (
        "Crafted with an Ice Mechanism, a Gas Turbine, two Fluid Tanks, a Cold Plate and Steel Plates. A generator like the "
        "Binary-Cycle Turbine: every second it draws 10 mB of Liquid Nitrogen from its 4000 mB input tank, puts 10 mB of Nitrogen gas "
        "into its 4000 mB output tank (drain it, or the shaft stops) and spins at 32 RPM with 8 SU per RPM (256 SU), 25.6 SU-seconds "
        "per mB. Liquid Nitrogen takes dry air, a chiller and an Air Separation Plant, several times more stress than this returns, so "
        "it only recovers part of the energy of a nitrogen store. The Compressed twin (a Thermal Mechanism and four Steel Sheet Blocks "
        "around the turbine) is 8x the tanks, flow and stress capacity (80 mB a second, 2048 SU). A redstone signal stops it.")
    LANG[f"{MOD}.info.deepfreeze.magnetic_collector"] = (
        "Crafted from a Superconducting Magnet, an Ice Mechanism, Cryosteel Plates and two Hoppers. Once a second it pulls up to 32 "
        "dropped items within 8 blocks (with a clear line to them) 2 blocks nearer, and drops items that reach it (1.6 blocks) into "
        "any inventory touching it. It needs no power and no cold. A redstone signal pauses it. On a Sable sub-level the range follows "
        "the structure.")
    LANG[f"{MOD}.info.deepfreeze.superconductor_foundry"] = (
        "Cryosteel-tier Grand Multiblock (5x5x5, kinetic 128 SU, needs Absolute cold: a Cold Plate with Liquid Helium under or in "
        "front of the controller, or beside a Heat Input Hatch). Controller: Cryosteel Sheet Block, casings and a Cryo Mechanism. "
        "Recipes: Superconducting Coil (4 Cryosteel Wires, Cryo-Treated Bearing Race, Cryo Insulation Panel, 100 mB Liquid Helium: the "
        "Superconductor Winder's recipe) and Superconducting Magnet (Cryosteel Sheet Block, 2 Coils, Ice Mechanism, Cryo Mechanism, "
        "250 mB Liquid Helium: the sequenced assembly's inputs). The Cryosteel tier runs 20 recipes a cycle at the 1x hatch tier, "
        "but every run uses its own inputs, so nothing is multiplied. Casing: Cryosteel Plates and Cryo Insulation Panels.")
    LANG[f"{MOD}.info.deepfreeze.deep_freeze_hall"] = (
        "Titanium-tier Grand Multiblock (5x4x7, kinetic 56 SU, needs Cryogenic cold: a Cold Plate with Liquid Nitrogen or Liquid "
        "Helium). Controller: Titanium Sheet Block, casings and an Ice Mechanism. Every Flash Freezer recipe (Frozen Berries, Fish "
        "Fillet, Meat Cut, Vegetables, Dough, Treat) unchanged, 8 runs a cycle at the 1x hatch tier. Casing: Titanium Plates and "
        "Insulated Glass.")


def gates() -> None:
    """Appends the chat's patterns to tools/gates.json `cold` as text (keeps the file's formatting; a rerun adds nothing)."""
    path = ROOT / "tools/gates.json"
    text = path.read_text()
    last = '  "^(cryo_launcher|superconducting_bearing_kit|cryo_cutting_blade)$": "ice_mechanism"'
    rows = [("^(compressed_)?boil_off_turbine$", "ice_mechanism"), ("^magnetic_collector$", "ice_mechanism"),
            ("^(superconductor_foundry|deep_freeze_hall)_controller$", "ice_mechanism")]
    add = "".join(f',\n  "{pat}": "{rung}"' for pat, rung in rows if f'"{pat}"' not in text)
    if add:
        assert last in text
        path.write_text(text.replace(last, last + add, 1))
    json.loads(path.read_text())


def main() -> None:
    assets()
    recipes()
    tags()
    advancements()
    lang()
    gates()
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)
    print(f"Generated Deep Freeze power: 2 turbines, 1 collector, 4 advancements, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
