#!/usr/bin/env python3
"""Oil Works O1 safety assets: Gas Detector texture / models / blockstate / item / loot / recipe / lang, pickaxe tag.
Never hand-edit what it writes. Usage (repo root): python3 tools/oilworks/gen_ow_safety.py
Idempotent: lang keys are added only when missing, the tag entry only when absent.
"""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
A = RES / "assets/createevenmorerecipes"
D = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"


def wj(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def texture(name, lamp):
    """Bronze housing, a dark sensor grille and a lamp (colour per state)."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            px[x, y] = (122, 84, 40, 255) if edge else (176, 122, 62, 255)
            if (x + y) % 7 == 0 and not edge:
                px[x, y] = (164, 112, 56, 255)
    for y in range(6, 14):  # grille
        for x in range(3, 13):
            px[x, y] = (40, 32, 28, 255) if y % 2 == 0 else (70, 56, 44, 255)
    for y in range(2, 5):  # lamp
        for x in range(6, 10):
            px[x, y] = lamp
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):  # rivets
        px[x, y] = (214, 168, 98, 255)
    out = A / "textures/block" / (name + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def main():
    states = [("gas_detector", (60, 52, 44, 255)), ("gas_detector_low", (240, 190, 40, 255)),
              ("gas_detector_high", (232, 60, 40, 255))]
    for name, lamp in states:
        texture(name, lamp)
        wj(A / "models/block" / (name + ".json"),
           {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/{name}"}})
    variants = {}
    for p in range(16):
        m = states[0][0] if p == 0 else states[1][0] if p < 8 else states[2][0]
        variants[f"power={p}"] = {"model": f"{MOD}:block/{m}"}
    wj(A / "blockstates/gas_detector.json", {"variants": variants})
    wj(A / "models/item/gas_detector.json", {"parent": f"{MOD}:block/gas_detector"})
    wj(D / "loot_table/blocks/gas_detector.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": f"{MOD}:gas_detector"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"{MOD}:blocks/gas_detector"})
    wj(D / "recipe/crafting/gas_detector.json", {
        "type": "minecraft:crafting_shaped", "category": "redstone",
        "pattern": ["BGB", "BRB", "BIB"],
        "key": {"B": {"tag": f"{MOD}:gated/plates/bronze"}, "G": {"item": "minecraft:glass_pane"},
                "R": {"item": "minecraft:redstone"}, "I": {"item": "minecraft:iron_ingot"}},
        "result": {"count": 1, "id": f"{MOD}:gas_detector"}})
    # pickaxe tag
    tag = D.parent / "minecraft/tags/block/mineable/pickaxe.json"
    data = json.loads(tag.read_text(encoding="utf-8"))
    if f"{MOD}:gas_detector" not in data["values"]:
        data["values"].append(f"{MOD}:gas_detector")
        wj(tag, data)
    # lang
    lang_path = A / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8"))
    for k, v in {
        f"block.{MOD}.gas_detector": "Gas Detector",
        f"block.{MOD}.gas_detector.tooltip.summary":
            "Outputs a redstone signal (0-15) from the flammable or toxic vapour within 6 blocks.",
        f"block.{MOD}.gas_detector.tooltip.condition1": "Vapour",
        f"block.{MOD}.gas_detector.tooltip.behaviour1":
            "Leaking pipes, open pipe ends and broken tanks of flammable or toxic gases release vapour. Above the threshold a nearby flame sets off a Flash Fire.",
    }.items():
        lang.setdefault(k, v)
    lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print("oilworks safety: gas_detector")


if __name__ == "__main__":
    main()
