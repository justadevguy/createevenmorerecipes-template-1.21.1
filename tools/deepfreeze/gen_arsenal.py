#!/usr/bin/env python3
"""Deep Freeze chat 4 generator: the Cryo Arsenal and gear.

Usage (repo root, needs Pillow):  python3 tools/deepfreeze/gen_arsenal.py     (a rerun must leave `git status` clean)

Java: `deepfreeze/{DeepFreeze (Cryo Grenade, Cryosteel Saber), FrostArmor, FreezeBurst, CryosteelSaberItem}`, `GrenadeKind.CRYO`,
`RocketBehavior.burst` (Cryo Rocket), `Armory` (the two Cryo-Treated tools), `MachineUpgrades` (two upgrades).
This script owns:
  textures/item + models/item   cryo_grenade, cryosteel_saber, frost_helmet / chestplate / leggings / boots
  textures/models/armor         frost_layer_1, frost_layer_2
  recipe/ordnance_filling/cryo_grenade.json,   recipe/crafting/deepfreeze/{cryosteel_saber, frost_*, superconducting_bearing_kit, cryo_cutting_blade}.json
  tags: minecraft freeze_immune_wearables, enchantable/*_armor, swords, createevenmorerecipes gated entries are not touched
  advancement/deepfreeze/{cryo_grenade, cryosteel_saber, frost_armor, cryo_treated_tools, cryo_upgrades}.json, lang, JEI info text
NOT here (other generators): the two Cryo-Treated tools' Treater recipes (tools/industry4/gen_industry4.py chat8_recipes), the Cryo Launcher + Cryo Rocket (tools/tacz/gen_rockets.py), the two Cryo-Treated tools' texture, model,
lang and tag (tools/tacz/gen_armory.py), the two upgrades' texture and model (tools/hardware/gen_upgrade_textures.py).
Hand-copied numbers (lang, JEI, guide): grenade radius 5 / 300 ticks frozen / 4 damage, rocket radius 6 / 360 ticks / 6 damage,
saber +60 ticks per hit and 6 shatter damage, armor 3/8/6/3, tools 8192 uses, bearing kit x0.36 stress, blade x3.5 speed / x1.12 stress.
"""
from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "cryosteel"))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from gen_cryosteel import ASSETS, DATA, MOD, REC, ROOT, TEX, fluid, item, m, tag, write_json  # noqa: E402
from gen_calloy import evenly, recolour_stretched  # noqa: E402
from workshop_common import minecraft_texture, save_texture  # noqa: E402
from PIL import Image  # noqa: E402

LANG: dict[str, str] = {}
FROST = evenly("#0E2440", "#2B5F8E", "#6DBBE6", "#BCEBFF", "#F4FCFF")
PIECES = [("helmet", "frost_helmet", "Frost Helmet"), ("chestplate", "frost_chestplate", "Frost Chestplate"),
          ("leggings", "frost_leggings", "Frost Leggings"), ("boots", "frost_boots", "Frost Boots")]


def model(iid: str, parent: str = "minecraft:item/generated") -> None:
    write_json(ASSETS / "models/item" / f"{iid}.json", {"parent": parent, "textures": {"layer0": f"{MOD}:item/{iid}"}})


def assets() -> None:
    TEX.mkdir(parents=True, exist_ok=True)
    recolour_stretched(Image.open(TEX / "frost_grenade.png"), FROST).save(TEX / "cryo_grenade.png")
    model("cryo_grenade")
    recolour_stretched(minecraft_texture("item/iron_sword"), FROST).save(TEX / "cryosteel_saber.png")
    model("cryosteel_saber", "minecraft:item/handheld")
    for piece, iid, _ in PIECES:
        recolour_stretched(minecraft_texture(f"item/iron_{piece}"), FROST).save(TEX / f"{iid}.png")
        model(iid)
    for layer in (1, 2):
        save_texture(f"models/armor/frost_layer_{layer}", recolour_stretched(minecraft_texture(f"models/armor/iron_layer_{layer}"), FROST))


def shaped(path: str, pattern: list[str], key: dict, result: str, count: int = 1, category: str = "equipment") -> None:
    write_json(REC / "crafting/deepfreeze" / f"{path}.json", {
        "type": "minecraft:crafting_shaped", "category": category, "pattern": pattern, "key": key,
        "result": {"count": count, "id": m(result)}})


def recipes() -> None:
    plate, rod, bolt = tag("gated/plates/cryosteel"), tag("gated/rods/cryosteel"), tag("gated/bolts/cryosteel")
    # Cryo Grenade: 3 per fill at the Ordnance Filling Station (Chilled Mechanism, 2 shells, a fuze, 250 mB Liquid Nitrogen)
    write_json(REC / "ordnance_filling/cryo_grenade.json", {
        "type": f"{MOD}:ordnance_filling", "processing_time": 160,
        "ingredients": [item("grenade_shell"), item("timer_fuze"), item("grenade_shell"), item("chilled_mechanism"),
                        fluid("liquid_nitrogen", 250)],
        "results": [{"id": m("cryo_grenade"), "count": 3}]})
    # Cryosteel Saber: a Frozen Mechanism between cryosteel plates, a cryosteel rod for the hilt
    shaped("cryosteel_saber", [" P ", "PMP", " R "], {"P": plate, "M": item("frozen_mechanism"), "R": rod}, "cryosteel_saber")
    # Frost Armor: one Frozen Mechanism per piece, plates and Cryo Insulation Panels
    key = {"P": plate, "I": item("cryo_insulation_panel"), "M": item("frozen_mechanism")}
    shaped("frost_helmet", ["PPP", "IMI"], key, "frost_helmet")
    shaped("frost_chestplate", ["PIP", "PMP", "PPP"], key, "frost_chestplate")
    shaped("frost_leggings", ["PPP", "IMI", "P P"], key, "frost_leggings")
    shaped("frost_boots", ["IMI", "P P"], key, "frost_boots")
    # Upgrades: the Superconducting Bearing Kit (stress x0.36) and the Cryo Cutting Blade (speed x3.5, stress x1.12)
    shaped("superconducting_bearing_kit", ["CBC", "RMR"],
           {"C": item("superconducting_coil"), "B": item("cryosteel_bearing_kit"), "R": item("cryo_treated_bearing_race"),
            "M": item("ice_mechanism")}, "superconducting_bearing_kit", category="misc")
    shaped("cryo_cutting_blade", ["BSB", "TM "],
           {"B": bolt, "S": item("cryo_treated_saw_blade"), "T": item("carbide_cutting_tip"), "M": item("ice_mechanism")},
           "cryo_cutting_blade", category="misc")


def tags() -> None:
    mc = "src/main/resources/data/minecraft/tags/item"
    ids = [f"{MOD}:{iid}" for _, iid, _ in PIECES]
    for rel, entries in ((f"{mc}/freeze_immune_wearables.json", ids), (f"{mc}/enchantable/head_armor.json", ids[0:1]),
                         (f"{mc}/enchantable/chest_armor.json", ids[1:2]), (f"{mc}/enchantable/leg_armor.json", ids[2:3]),
                         (f"{mc}/enchantable/foot_armor.json", ids[3:4]), (f"{mc}/swords.json", [f"{MOD}:cryosteel_saber"])):
        subprocess.run(["python3", str(ROOT / "tools/tag_add.py"), str(ROOT / rel), *entries], check=True, cwd=ROOT,
                       stdout=subprocess.DEVNULL)


ADVANCEMENTS = [
    # id, parent, icon, frame, items, title, description
    ("cryo_grenade", "chilled_mechanism", "cryo_grenade", "task", ["cryo_grenade"], "Absolute Zero Hour",
     "Fill a Cryo Grenade at the Ordnance Filling Station with a Chilled Mechanism and Liquid Nitrogen."),
    ("cryosteel_saber", "frozen_mechanism", "cryosteel_saber", "task", ["cryosteel_saber"], "Ice Cold Edge",
     "Forge a Cryosteel Saber around a Frozen Mechanism."),
    ("frost_armor", "frozen_mechanism", "frost_chestplate", "goal", [i for _, i, _ in PIECES], "Cold Shoulder",
     "Wear a full set of Frost Armor: immune to freezing, powder snow and the cold of your own grenades."),
    ("cryo_upgrades", "ice_mechanism", "superconducting_bearing_kit", "task", ["superconducting_bearing_kit", "cryo_cutting_blade"],
     "Friction Is Optional", "Build a Superconducting Bearing Kit or a Cryo Cutting Blade."),
]


def advancements() -> None:
    for aid, parent, icon, frame, items, title, desc in ADVANCEMENTS:
        any_of = aid == "cryo_upgrades"
        crit = {f"has_{i}": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [m(i)]}]}} for i in items}
        obj = {"parent": f"{MOD}:deepfreeze/{parent}",
               "display": {"icon": {"id": m(icon)}, "title": {"translate": f"advancements.{MOD}.deepfreeze.{aid}.title"},
                           "description": {"translate": f"advancements.{MOD}.deepfreeze.{aid}.description"}, "frame": frame,
                           "show_toast": True, "announce_to_chat": True, "hidden": False},
               "criteria": crit}
        if any_of:
            obj["requirements"] = [list(crit)]
        write_json(DATA / "advancement/deepfreeze" / f"{aid}.json", obj)
        LANG[f"advancements.{MOD}.deepfreeze.{aid}.title"] = title
        LANG[f"advancements.{MOD}.deepfreeze.{aid}.description"] = desc
    # the Cryo-Treated tools hang off the Cryosteel branch (the Treater is a Cryosteel machine)
    write_json(DATA / "advancement/deepfreeze/cryo_treated_tools.json", {
        "parent": f"{MOD}:cryosteel/cryo_treated",
        "display": {"icon": {"id": m("cryo_treated_rifling_die")},
                    "title": {"translate": f"advancements.{MOD}.deepfreeze.cryo_treated_tools.title"},
                    "description": {"translate": f"advancements.{MOD}.deepfreeze.cryo_treated_tools.description"},
                    "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "criteria": {f"has_{i}": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [m(i)]}]}}
                     for i in ("cryo_treated_rifling_die", "cryo_treated_end_mill")},
        "requirements": [["has_cryo_treated_rifling_die", "has_cryo_treated_end_mill"]]})
    LANG[f"advancements.{MOD}.deepfreeze.cryo_treated_tools.title"] = "Frozen Stiff"
    LANG[f"advancements.{MOD}.deepfreeze.cryo_treated_tools.description"] = (
        "Soak a Carbide Rifling Die or End Mill in Liquid Nitrogen at the Cryogenic Treater.")


def lang() -> None:
    LANG[f"item.{MOD}.cryo_grenade"] = "Cryo Grenade"
    LANG[f"tooltip.{MOD}.cryo_grenade"] = "Bursts into a 5 block freeze: slows, freezes and puts out fires. Water turns to Frosted Ice."
    LANG[f"item.{MOD}.cryosteel_saber"] = "Cryosteel Saber"
    LANG[f"tooltip.{MOD}.cryosteel_saber"] = "Each hit freezes the target; a frozen target shatters for extra damage."
    for _, iid, name in PIECES:
        LANG[f"item.{MOD}.{iid}"] = name
        LANG[f"item.{MOD}.{iid}.tooltip.summary"] = (
            "Cryosteel plates lined with Cryo Insulation. Never freezes you; a _full set_ also shrugs off cryo grenades, rockets and sabers.")
    for iid, name, summary, cond, beh in (
            ("superconducting_bearing_kit", "Superconducting Bearing Kit",
             "Superconducting windings in the races: the lowest friction of any bearing.", "When right-clicked on a Workshop machine",
             "Fits to the machine: it needs _64%% less stress_. One upgrade per machine, two of different kinds on a Compressed machine."),
            ("cryo_cutting_blade", "Cryo Cutting Blade", "A Cryo-Treated saw blade on a carbide tip: it cuts through work at any RPM.",
             "When right-clicked on a Workshop machine",
             "Fits to the machine: it works _3.5x faster_ at the same RPM and needs _12%% more stress_. It does not change the machine's "
             "minimum RPM. One upgrade per machine, two of different kinds on a Compressed machine.")):
        LANG[f"item.{MOD}.{iid}"] = name
        LANG[f"item.{MOD}.{iid}.tooltip.summary"] = summary
        LANG[f"item.{MOD}.{iid}.tooltip.condition1"] = cond
        LANG[f"item.{MOD}.{iid}.tooltip.behaviour1"] = beh
    LANG[f"{MOD}.info.deepfreeze.cryo_grenade"] = (
        "Filled at an Ordnance Filling Station: 2 Grenade Shells, a Timer Fuze, a Chilled Mechanism and 250 mB of Liquid Nitrogen "
        "give 3 Cryo Grenades (8 s). The blast freezes everything within 5 blocks (frozen for 15 s, Slowness III and Mining "
        "Fatigue II for 8 s, fire put out, 4 freeze damage, thrice that to Blazes and Magma Cubes) and turns water sources in "
        "3 blocks into Frosted Ice that melts back. Freeze-immune mobs and a full Frost Armor set are untouched. Unlike the Frost "
        "Grenade it leaves no cloud.")
    LANG[f"{MOD}.info.deepfreeze.cryo_launcher"] = (
        "The Cryo Launcher (Mechanical Gunsmith: Rocket Mechanism, Ice Mechanism, Superconducting Magnet, 4 Cryosteel Plates, "
        "2 Cryo Insulation Panels) fires Cryo Rockets (a Rocket Mechanism, a Chilled Mechanism, 2 Warhead Casings, 2 Rocket Motors, "
        "2 Rime Crystals and a Blue Ice make 2). Each rocket explodes for entity damage only and a 6 block freeze (frozen 18 s, "
        "6 freeze damage).")
    LANG[f"{MOD}.info.deepfreeze.cryosteel_saber"] = (
        "Crafted around a Frozen Mechanism (3 Cryosteel Plates, a rod). 2000 durability, repaired with Cryosteel. Each hit adds 3 "
        "seconds of freeze and Slowness II; a hit on a fully frozen target shatters the ice for 6 extra damage (double on Blazes) "
        "and thaws it, so the third quick hit lands hard.")
    LANG[f"{MOD}.info.deepfreeze.frost_armor"] = (
        "Four pieces, each a Frozen Mechanism, Cryosteel Plates and Cryo Insulation Panels (defence 3 / 8 / 6 / 3, toughness 2.5). "
        "Every piece is freeze-immune clothing, like leather boots: no powder snow or cold-biome freezing. A full set also makes "
        "you immune to cryo grenades, cryo rockets and the Cryosteel Saber.")
    LANG[f"{MOD}.info.deepfreeze.cryo_treated_tools"] = (
        "A Carbide Rifling Die or End Mill soaked at the Cryogenic Treater: 50 mB of Liquid Nitrogen (20 s) or 25 mB of Liquid "
        "Helium (10 s). 8192 runs, double a Carbide tool; repaired with Cryosteel bolts. A fresh tool comes out whatever the wear "
        "of the Carbide one.")
    LANG[f"{MOD}.info.deepfreeze.cryo_upgrades"] = (
        "Superconducting Bearing Kit (BEARING): stress x0.36, from a Cryosteel Bearing Kit, 2 Superconducting Coils, 2 Cryo-Treated "
        "Bearing Races and an Ice Mechanism. Cryo Cutting Blade (GEARSET): speed x3.5, stress x1.12, from a Carbide Cutting Tip, a "
        "Cryo-Treated Saw Blade, 2 Cryosteel Bolts and an Ice Mechanism. Both take the normal upgrade slot of their kind.")


def gates() -> None:
    """Appends the chat's patterns to tools/gates.json `cold` as text (keeps the file's formatting; a rerun adds nothing)."""
    path = ROOT / "tools/gates.json"
    text = path.read_text()
    last = '  "^superconducting_magnet$": "ice_mechanism"'
    rows = [('^(cryo_grenade|cryo_rocket)$', "chilled_mechanism"),
            ('^(cryosteel_saber|frost_(helmet|chestplate|leggings|boots))$', "frozen_mechanism"),
            ('^(cryo_launcher|superconducting_bearing_kit|cryo_cutting_blade)$', "ice_mechanism")]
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
    print(f"Generated the Cryo Arsenal: 1 grenade, 1 saber, 4 armor pieces, 2 upgrades, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
