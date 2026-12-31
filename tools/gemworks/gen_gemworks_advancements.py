#!/usr/bin/env python3
"""Gemworks advancement tree `gemworks/`, its lang keys and the item tag `gemworks_items` (root trigger).
Never hand-edit what it writes. Usage (repo root): python3 tools/gemworks/gen_gemworks_advancements.py
Later chats append rows to TREE and ROOT_ITEMS.
"""
import json
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
D = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"

# key, icon item, parent, title, description, frame
TREE = [
    ("graphite", "graphite", "root", "Pencil Lead", "Press Graphite from Coke, Petroleum Coke, Carbon Black or methane", "task"),
    ("hpht_press", "hpht_press", "graphite", "Under Pressure", "Build an HPHT Press", "task"),
    ("industrial_grit", "industrial_diamond_grit", "hpht_press", "Grit Your Teeth", "Press Industrial Diamond Grit", "task"),
    ("diamond_sandpaper", "diamond_sandpaper", "industrial_grit", "Sharper Paper", "Craft a Diamond Sandpaper", "task"),
    ("cvd_reactor", "cvd_reactor", "industrial_grit", "Vapour Trail", "Build a CVD Reactor", "task"),
    ("lab_diamond", "lab_rough_diamond", "cvd_reactor", "Made, Not Mined", "Grow a Lab Rough Diamond", "goal"),
    ("flawless_lab_diamond", "flawless_lab_rough_diamond", "lab_diamond", "Without a Flaw",
     "Grow a Flawless Lab Rough Diamond", "challenge"),
    # Chat 2: New Gems
    ("kaolin", "kaolin", "root", "White Clay", "Mill Kaolin from a Clay Ball", "task"),
    ("alumina", "alumina", "kaolin", "Calcined", "Make Alumina: leach Kaolin into Aluminium Hydroxide and blast it", "task"),
    ("verneuil_furnace", "verneuil_furnace", "alumina", "Flame On", "Build a Verneuil Furnace", "task"),
    ("lab_ruby", "lab_rough_ruby", "verneuil_furnace", "Pigeon's Blood", "Grow a Lab Rough Ruby", "goal"),
    ("lab_sapphire", "lab_rough_sapphire", "verneuil_furnace", "Corundum Blue", "Grow a Lab Rough Sapphire", "goal"),
    ("lab_topaz", "lab_rough_topaz", "alumina", "Imperial", "Grow a Lab Rough Topaz in the Autoclave", "goal"),
    ("lab_peridot", "lab_rough_peridot", "root", "Olive Green", "Grow a Lab Rough Peridot in the Autoclave", "goal"),
    ("lab_opal", "lab_rough_opal", "root", "Play of Colour", "Gel a Lab Rough Opal in the Autoclave", "goal"),
    ("flawless_ruby", "flawless_lab_rough_ruby", "lab_ruby", "Flawless Red", "Grow a Flawless Lab Rough Ruby", "challenge"),
    ("gem_collector", "opal", "lab_opal", "Gem Cabinet", "Polish a Ruby, a Sapphire, a Topaz, a Peridot and an Opal", "challenge"),
    # Chat 3: Lapidary and Uses
    ("lapidary_bench", "lapidary_bench", "industrial_grit", "Cut and Polish", "Build a Lapidary Bench", "task"),
    ("first_cut", "diamond_cabochon", "lapidary_bench", "Smooth Operator", "Cut a Cabochon from any gem", "task"),
    ("brilliant_cut", "ruby_brilliant", "first_cut", "Brilliant Idea", "Cut a Brilliant", "task"),
    ("flawless_cut", "diamond_flawless_brilliant", "brilliant_cut", "Perfect Cut", "Re-cut a Brilliant into a Flawless Brilliant",
     "challenge"),
    ("gem_lamp", "ruby_lamp", "brilliant_cut", "Gemlight", "Craft a Gem Lamp", "task"),
    ("gem_glass", "sapphire_glass", "first_cut", "Stained Gemglass", "Craft Gem Glass", "task"),
    ("gem_lens", "ruby_lens", "flawless_cut", "Focal Point", "Grind a Gem Lens in the Optics Bench", "goal"),
    ("lens_kit", "diamond_lens_kit", "gem_lens", "Rose-Tinted Upgrades", "Craft a Gem Lens Kit", "challenge"),
    # Chat 4: Tiers and Polish
    ("compressed_lab", "compressed_cvd_reactor", "cvd_reactor", "Squeezed Lab", "Obtain a Compressed twin of a lab machine", "goal"),
    ("supercompressed_lab", "supercompressed_cvd_reactor", "compressed_lab", "Industrial Gemmology",
     "Obtain a Supercompressed twin of a lab machine", "challenge"),
    ("lab_complete", "verneuil_furnace", "lapidary_bench", "Full Workbench",
     "Hold an HPHT Press, a CVD Reactor, a Verneuil Furnace and a Lapidary Bench together", "goal"),
]
MACHINES = ("hpht_press", "cvd_reactor", "verneuil_furnace", "lapidary_bench")
TWIN_IDS = [t + m for t in ("compressed_", "supercompressed_") for m in MACHINES]

GEMS = ("ruby", "sapphire", "topaz", "peridot", "opal")
ROOT_ITEMS = ["graphite", "graphite_block", "industrial_diamond_grit", "diamond_seed_plate", "lab_rough_diamond",
              "flawless_lab_rough_diamond", "diamond_sandpaper", "hpht_press", "cvd_reactor", "kaolin", "aluminium_hydroxide",
              "alumina", "verneuil_furnace", "lapidary_bench"] + [p + g for g in GEMS for p in ("lab_rough_", "flawless_lab_rough_", "")]
CUT_GEMS = ("diamond", "emerald", "amethyst", "quartz") + GEMS
LENS_GEMS = ("ruby", "sapphire", "topaz", "diamond")
ROOT_ITEMS += [g + s for g in CUT_GEMS for s in ("_cabochon", "_brilliant", "_flawless_brilliant", "_lamp", "_glass")]
ROOT_ITEMS += [g + s for g in LENS_GEMS for s in ("_lens", "_lens_kit")]
ROOT_ITEMS += ["compressed_" + m for m in ("hpht_press", "cvd_reactor", "verneuil_furnace", "lapidary_bench")]
ROOT_ITEMS += ["supercompressed_" + m for m in ("hpht_press", "cvd_reactor", "verneuil_furnace", "lapidary_bench")]


def wj(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def adv(icon, key, parent, frame, items, background=None, announce=True):
    display = {"icon": {"id": f"{MOD}:{icon}"},
               "title": {"translate": f"advancements.{MOD}.gemworks.{key}.title"},
               "description": {"translate": f"advancements.{MOD}.gemworks.{key}.description"},
               "frame": frame, "show_toast": True, "announce_to_chat": announce, "hidden": False}
    if background:
        display["background"] = background
    data = {"display": display}
    if parent:
        data["parent"] = f"{MOD}:gemworks/{parent}"
    cond = items if isinstance(items, str) else [f"{MOD}:{i}" for i in items]
    data["criteria"] = {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": cond}]}}}
    data["requirements"] = [["done"]]
    return data


def main():
    lang = {}
    A = D / "advancement/gemworks"
    wj(A / "root.json", adv("lab_rough_diamond", "root", None, "task", "#createevenmorerecipes:gemworks_items",
                            "minecraft:textures/block/diamond_block.png", announce=False))
    lang[f"advancements.{MOD}.gemworks.root.title"] = "Gemworks"
    lang[f"advancements.{MOD}.gemworks.root.description"] = "Get your hands on anything from the lab-grown gem line"
    for key, icon, parent, title, desc, frame in TREE:
        data = adv(icon, key, parent, frame, [icon])
        if key == "gem_collector":   # needs all five polished gems at once in the inventory over time
            data["criteria"] = {g: {"trigger": "minecraft:inventory_changed",
                                    "conditions": {"items": [{"items": [f"{MOD}:{g}"]}]}} for g in GEMS}
            data["requirements"] = [[g] for g in GEMS]
        if key in ("compressed_lab", "supercompressed_lab"):   # any twin of its tier
            prefix = key.split("_")[0] + "_"
            data["criteria"]["done"]["conditions"]["items"] = [{"items": [f"{MOD}:{t}" for t in TWIN_IDS if t.startswith(prefix)]}]
        if key == "lab_complete":   # all four plain machines held at once
            data["criteria"] = {m: {"trigger": "minecraft:inventory_changed",
                                    "conditions": {"items": [{"items": [f"{MOD}:{m}"]}]}} for m in MACHINES}
            data["requirements"] = [[m] for m in MACHINES]
        wj(A / f"{key}.json", data)
        lang[f"advancements.{MOD}.gemworks.{key}.title"] = title
        lang[f"advancements.{MOD}.gemworks.{key}.description"] = desc
    # Common tags for the new gems (other mods' recipes and ours read these; the roughs have none on purpose).
    C = ROOT / "src/main/resources/data/c/tags"
    for g in GEMS:
        wj(C / f"item/gems/{g}.json", {"values": [f"{MOD}:{g}"]})
        wj(C / f"item/storage_blocks/{g}.json", {"values": [f"{MOD}:{g}_block"]})
        wj(C / f"block/storage_blocks/{g}.json", {"values": [f"{MOD}:{g}_block"]})
    wj(D / "tags/item/gemworks_items.json", {"values": [f"{MOD}:{i}" for i in ROOT_ITEMS]})
    # The Gem Lens Kits are Machine Upgrades (hand-listed tag, appended here).
    subprocess.run([sys.executable, str(ROOT / "tools/tag_add.py"), "machine_upgrades"] + [g + "_lens_kit" for g in LENS_GEMS],
                   cwd=ROOT, check=True)
    subprocess.run([sys.executable, str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(lang).encode(),
                   cwd=ROOT, check=True)
    print(f"gemworks advancements: {len(TREE) + 1}")


if __name__ == "__main__":
    main()
