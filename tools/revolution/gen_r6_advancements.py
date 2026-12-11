#!/usr/bin/env python3
"""Deterministic advancement tree generator for Industrial Revolution Stage R6."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ADV = RES / "data/createevenmorerecipes/advancement/revolution"
LANG = RES / "assets/createevenmorerecipes/lang/en_us.json"


def write_adv(aid: str, data: dict) -> None:
    ADV.mkdir(parents=True, exist_ok=True)
    (ADV / f"{aid}.json").write_text(json.dumps(data, indent=2) + "\n")


def main() -> None:
    write_adv("root", {
        "display": {
            "icon": {"id": "createevenmorerecipes:casting_mechanism"},
            "title": {"translate": "advancements.createevenmorerecipes.revolution.root.title"},
            "description": {"translate": "advancements.createevenmorerecipes.revolution.root.description"},
            "background": "minecraft:textures/block/polished_blackstone_bricks.png",
            "frame": "task",
            "show_toast": False,
            "announce_to_chat": False,
            "hidden": False,
        },
        "criteria": {
            "has_item": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": "#createevenmorerecipes:revolution_items"}]},
            }
        },
    })

    nodes = [
        ("bronze_industry", "root", "createevenmorerecipes:cone_crusher", "task", "Cone Crusher", "Enter the Industrial Revolution with Bronze continuous machinery."),
        ("casting_gate", "bronze_industry", "createevenmorerecipes:casting_mechanism", "task", "Casting Mechanism", "Assemble a Casting Mechanism to unlock Cast Iron machinery."),
        ("rotary_kiln", "casting_gate", "createevenmorerecipes:rotary_kiln", "task", "Rotary Kiln", "Craft a Cast Iron Rotary Kiln for continuous bulk smelting."),
        ("industrial_gate", "rotary_kiln", "createevenmorerecipes:industrial_mechanism", "goal", "Industrial Mechanism", "Assemble an Industrial Mechanism to unlock Steel industrial automation."),
        ("cnc_automation", "industrial_gate", "createevenmorerecipes:cnc_mill", "task", "CNC Milling Center", "Craft a CNC Milling Center to assemble mechanisms from blueprints."),
        ("steam_turbine", "industrial_gate", "createevenmorerecipes:compound_turbine", "task", "Compound Steam Turbine", "Craft a Compound Steam Turbine for multi-stage power generation."),
        ("compressed_industry", "cnc_automation", "createevenmorerecipes:compressed_cnc_mill", "challenge", "Compressed Industry", "Upgrade an Industrial Revolution machine to its Compressed Blazesteel tier."),
    ]

    lang = json.loads(LANG.read_text())
    lang["advancements.createevenmorerecipes.revolution.root.title"] = "Industrial Revolution"
    lang["advancements.createevenmorerecipes.revolution.root.description"] = "Revolutionize Bronze through Steel manufacturing, processing, power, and control."

    for aid, parent, icon, frame, title, desc in nodes:
        write_adv(aid, {
            "parent": f"createevenmorerecipes:revolution/{parent}",
            "display": {
                "icon": {"id": icon},
                "title": {"translate": f"advancements.createevenmorerecipes.revolution.{aid}.title"},
                "description": {"translate": f"advancements.createevenmorerecipes.revolution.{aid}.description"},
                "frame": frame,
                "show_toast": True,
                "announce_to_chat": True,
                "hidden": False,
            },
            "criteria": {
                "has_item": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": icon}]},
                }
            },
        })
        lang[f"advancements.createevenmorerecipes.revolution.{aid}.title"] = title
        lang[f"advancements.createevenmorerecipes.revolution.{aid}.description"] = desc

    new_lang = json.dumps(lang, indent=2) + "\n"
    if LANG.read_text() != new_lang:
        LANG.write_text(new_lang)
    print("Generated R6 advancements.")


if __name__ == "__main__":
    main()
