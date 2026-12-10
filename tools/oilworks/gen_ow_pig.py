#!/usr/bin/env python3
"""Oil Works O1: Pipeline Pig item and Pig Launcher assets (textures, models, blockstate, loot, recipes, lang, pickaxe tag).
Never hand-edit what it writes. Usage (repo root): python3 tools/oilworks/gen_ow_pig.py
Idempotent. The launcher state: facing x pigs (0..8) x powered; three front textures (empty / loaded / full).
"""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
A = RES / "assets/createevenmorerecipes"
D = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"
ROT = {"north": (0, 0), "east": (0, 90), "south": (0, 180), "west": (0, 270), "up": (270, 0), "down": (90, 0)}


def wj(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def steel(x, y, edge):
    base = 96 if edge else 128
    if (x * 3 + y * 5) % 9 == 0 and not edge:
        base += 10
    return (base, base + 4, base + 12, 255)


def tex(name, painter):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = steel(x, y, x in (0, 15) or y in (0, 15))
    painter(px)
    out = A / "textures/block" / (name + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def front(fill):
    def paint(px):
        for y in range(3, 13):  # barrel mouth
            for x in range(3, 13):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 20:
                    px[x, y] = (30, 28, 30, 255)
        # loaded pigs: 0 none, 1 one ring, 2 filled brass disc
        if fill >= 1:
            for y in range(5, 11):
                for x in range(5, 11):
                    if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 8:
                        px[x, y] = (198, 140, 58, 255) if fill == 2 else (110, 88, 60, 255)
    return paint


def item_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(4, 12):  # capsule body, diagonal-free horizontal
        for x in range(2, 14):
            r = (y - 7.5) ** 2
            if r <= 14 and (x - 7.5) ** 2 / 36 + r / 16 <= 1:
                px[x, y] = (120, 124, 134, 255) if y < 8 else (86, 90, 100, 255)
    for x in (4, 11):  # bronze bands
        for y in range(4, 12):
            if px[x, y][3]:
                px[x, y] = (190, 130, 60, 255)
    for y in (6, 9):  # brush bristles
        for x in (1, 14):
            px[x, y] = (60, 60, 64, 255)
    out = A / "textures/item/pipeline_pig.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def main():
    def side_only(px):
        pass
    tex("pig_launcher_side", side_only)
    tex("pig_launcher_top", lambda px: [px.__setitem__((x, y), (150, 154, 164, 255)) for y in range(4, 12) for x in range(4, 12)])
    for i, n in enumerate(("pig_launcher_front", "pig_launcher_front_loaded", "pig_launcher_front_full")):
        tex(n, front(i))
        wj(A / f"models/block/pig_launcher_{i}.json", {
            "parent": "minecraft:block/orientable",
            "textures": {"top": f"{MOD}:block/pig_launcher_top", "side": f"{MOD}:block/pig_launcher_side",
                         "front": f"{MOD}:block/{n}"}})
    item_texture()
    wj(A / "models/item/pipeline_pig.json",
       {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/pipeline_pig"}})
    wj(A / "models/item/pig_launcher.json", {"parent": f"{MOD}:block/pig_launcher_0"})
    variants = {}
    for f, (x, y) in ROT.items():
        for pigs in range(9):
            m = 0 if pigs == 0 else 2 if pigs == 8 else 1
            for powered in ("false", "true"):
                v = {"model": f"{MOD}:block/pig_launcher_{m}"}
                if x:
                    v["x"] = x
                if y:
                    v["y"] = y
                variants[f"facing={f},pigs={pigs},powered={powered}"] = v
    wj(A / "blockstates/pig_launcher.json", {"variants": variants})
    wj(D / "loot_table/blocks/pig_launcher.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": f"{MOD}:pig_launcher"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"{MOD}:blocks/pig_launcher"})
    wj(D / "recipe/crafting/pipeline_pig.json", {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["B", "S", "B"],
        "key": {"B": {"tag": f"{MOD}:gated/plates/bronze"}, "S": {"item": "minecraft:slime_ball"}},
        "result": {"count": 2, "id": f"{MOD}:pipeline_pig"}})
    wj(D / "recipe/crafting/pig_launcher.json", {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["TPT", "TFT", "THT"],
        "key": {"T": {"tag": f"{MOD}:gated/plates/steel"}, "P": {"item": "minecraft:piston"},
                "F": {"item": f"{MOD}:steel_fluid_pipe"}, "H": {"item": "minecraft:hopper"}},
        "result": {"count": 1, "id": f"{MOD}:pig_launcher"}})
    tag = D.parent / "minecraft/tags/block/mineable/pickaxe.json"
    data = json.loads(tag.read_text(encoding="utf-8"))
    if f"{MOD}:pig_launcher" not in data["values"]:
        data["values"].append(f"{MOD}:pig_launcher")
        wj(tag, data)
    lang_path = A / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8"))
    for k, v in {
        f"block.{MOD}.pig_launcher": "Pig Launcher",
        f"block.{MOD}.pig_launcher.tooltip.summary":
            "Holds up to 8 Pipeline Pigs and sends one down the pipe it faces on every redstone pulse.",
        f"block.{MOD}.pig_launcher.tooltip.condition1": "Right-click",
        f"block.{MOD}.pig_launcher.tooltip.behaviour1":
            "With Pipeline Pigs in hand loads them; with an empty hand takes one back.",
        f"item.{MOD}.pipeline_pig": "Pipeline Pig",
        f"item.{MOD}.pipeline_pig.tooltip.summary":
            "Scrubs a pipe line when launched: lowers every pipe's corrosion stage by one and removes viscosity and leak slowdown for 60 seconds. Reaches up to 64 pipes.",
    }.items():
        lang.setdefault(k, v)
    lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print("oilworks pig: pipeline_pig, pig_launcher")


if __name__ == "__main__":
    main()
