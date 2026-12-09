#!/usr/bin/env python3
"""Fluid Expansion F10c: assets and recipes of the Parallel and Routed Dip Tanks and Fermentation Vats. Never hand-edit
the output; rerun this.

    python3 tools/fluids/gen_parallel_bronze.py

For each of parallel_dip_tank, routed_dip_tank, parallel_fermentation_vat, routed_fermentation_vat it writes
textures/block/<id>/*.png (the base machine's textures recoloured red / magenta), models/block/<id>/block.json (the
base model with those textures), models/item/<id>.json, blockstates/<id>.json (by `facing`) and <id>_lane.json (by
`facing` and `positive`), loot_table/blocks/<id>.json (lanes have none) and recipe/crafting/fluids/<id>.json.
Parallel = 3 base machines + Parallel Mechanism + 2 Bronze plates + Bronze Casing; Routed = shapeless Parallel +
Logistics Node + Logistics Mechanism.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, ROOT, TEXTURES, minecraft_texture, recolour, save_texture  # noqa: E402

from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"

RED = [(0.0, (40, 10, 10)), (0.5, (140, 36, 32)), (1.0, (214, 96, 84))]
MAGENTA = [(0.0, (40, 10, 38)), (0.5, (136, 40, 130)), (1.0, (210, 100, 200))]

MACHINES = ("dip_tank", "fermentation_vat")
TIERS = (("parallel", RED), ("routed", MAGENTA))


def source_image(ref):
    """A texture reference of a base model -> its image (ours from the repo, vanilla from the client jar)."""
    ns, path = ref.split(":", 1)
    if ns == MOD:
        return Image.open(TEXTURES / (path + ".png")).convert("RGBA")
    return minecraft_texture(path)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot(block):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": f"{MOD}:blocks/{block}",
    }


def shaped(result, pattern, key):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": 1, "id": f"{MOD}:{result}"}}


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def main():
    for machine in MACHINES:
        base = json.loads((ASSETS / f"models/block/{machine}/block.json").read_text())
        for tier, ramp in TIERS:
            tid = f"{tier}_{machine}"
            textures = {}
            for key, ref in base["textures"].items():
                name = ref.split("/")[-1]
                if key == "particle":
                    continue
                save_texture(f"block/{tid}/{key}", recolour(source_image(ref), ramp))
                textures[key] = f"{MOD}:block/{tid}/{key}"
            textures["particle"] = textures.get("casing") or textures.get("side") or next(iter(textures.values()))
            model = dict(base)
            model["textures"] = textures
            write_json(ASSETS / f"models/block/{tid}/block.json", model)
            write_json(ASSETS / f"models/item/{tid}.json", {"parent": f"{MOD}:block/{tid}/block"})
            mdl = f"{MOD}:block/{tid}/block"
            rot = {"north": 0, "east": 90, "south": 180, "west": 270}
            def variant(f):
                v = {"model": mdl}
                if rot[f]:
                    v["y"] = rot[f]
                return v
            write_json(ASSETS / f"blockstates/{tid}.json", {"variants": {f"facing={f}": variant(f) for f in rot}})
            write_json(ASSETS / f"blockstates/{tid}_lane.json", {"variants": {
                f"facing={f},positive={p}": variant(f) for f in rot for p in ("false", "true")}})
            write_json(DATA / f"loot_table/blocks/{tid}.json", loot(tid))
        # Recipes
        write_json(DATA / f"recipe/crafting/fluids/parallel_{machine}.json", shaped(f"parallel_{machine}", [
            "HHH", "SMS", " C "], {
            "H": item(f"{MOD}:{machine}"), "S": tag("createevenmorerecipes:gated/plates/bronze"), "M": item(f"{MOD}:parallel_mechanism"),
            "C": item(f"{MOD}:bronze_casing")}))
        write_json(DATA / f"recipe/crafting/fluids/routed_{machine}.json", {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item(f"{MOD}:parallel_{machine}"), item(f"{MOD}:logistics_node"),
                            item(f"{MOD}:logistics_mechanism")],
            "result": {"count": 1, "id": f"{MOD}:routed_{machine}"}})


if __name__ == "__main__":
    main()
