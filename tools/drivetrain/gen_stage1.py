#!/usr/bin/env python3
"""Generate Stage 1 Drivetrain assets (Wooden Shaft, Wooden Cogwheel, Half-Shaft, Stub Cogwheel)."""

import io
import json
import zipfile
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data" / MOD

# Oak wood ramp (shadow -> mid -> highlight)
WOOD_RAMP = [
    (0.00, (74, 46, 22)),
    (0.35, (118, 76, 38)),
    (0.70, (162, 112, 58)),
    (1.00, (198, 148, 86)),
]


def find_create_jar():
    cache = Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create"
    if cache.exists():
        for jar in sorted(cache.rglob("create-1.21.1-*.jar")):
            if not jar.name.endswith("-sources.jar"):
                return jar
    return None


def lerp_ramp(t, ramp):
    t = max(0.0, min(1.0, t))
    for i in range(len(ramp) - 1):
        t0, c0 = ramp[i]
        t1, c1 = ramp[i + 1]
        if t <= t1:
            f = (t - t0) / max(1e-6, t1 - t0)
            return tuple(int(round(c0[k] + (c1[k] - c0[k]) * f)) for k in range(3))
    return ramp[-1][1]


def recolor_image(img, ramp):
    img = img.convert("RGBA")
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            nr, ng, nb = lerp_ramp(lum, ramp)
            px[x, y] = (nr, ng, nb, a)
    return img


def write_json(path: Path, data: dict):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2)
        f.write("\n")


def generate_textures():
    tex_dir = ASSETS / "textures/block"
    tex_dir.mkdir(parents=True, exist_ok=True)
    jar_path = find_create_jar()
    mapping = {
        "assets/create/textures/block/axis.png": "wooden_shaft.png",
        "assets/create/textures/block/axis_top.png": "wooden_shaft_top.png",
        "assets/create/textures/block/cogwheel.png": "wooden_cogwheel.png",
        "assets/create/textures/block/cogwheel_axis.png": "wooden_cogwheel_axis.png",
    }
    if jar_path:
        with zipfile.ZipFile(jar_path, "r") as zf:
            for src, dst in mapping.items():
                with zf.open(src) as entry:
                    img = Image.open(io.BytesIO(entry.read()))
                    recolor_image(img, WOOD_RAMP).save(tex_dir / dst)
    else:
        for dst in mapping.values():
            img = Image.new("RGBA", (16, 16), (162, 112, 58, 255))
            img.save(tex_dir / dst)


def generate_models_and_blockstates():
    # Wooden Shaft: particle-only block model + partial + item + axis blockstate
    write_json(ASSETS / "models/block/wooden_shaft.json", {
        "textures": {"particle": f"{MOD}:block/wooden_shaft"}
    })
    write_json(ASSETS / "models/block/wooden_shaft/shaft.json", {
        "parent": "create:block/shaft",
        "textures": {
            "0": f"{MOD}:block/wooden_shaft",
            "1": f"{MOD}:block/wooden_shaft_top",
            "particle": f"{MOD}:block/wooden_shaft"
        }
    })
    write_json(ASSETS / "models/item/wooden_shaft.json", {
        "parent": f"{MOD}:block/wooden_shaft/shaft"
    })
    write_json(ASSETS / "blockstates/wooden_shaft.json", {
        "variants": {
            "axis=x": {"model": f"{MOD}:block/wooden_shaft", "x": 90, "y": 90},
            "axis=y": {"model": f"{MOD}:block/wooden_shaft"},
            "axis=z": {"model": f"{MOD}:block/wooden_shaft", "x": 90, "y": 180}
        }
    })

    # Wooden Cogwheel: particle-only block model + partial + item + axis blockstate
    write_json(ASSETS / "models/block/wooden_cogwheel.json", {
        "textures": {"particle": f"{MOD}:block/wooden_cogwheel"}
    })
    write_json(ASSETS / "models/block/wooden_cogwheel/cog.json", {
        "parent": "create:block/cogwheel",
        "textures": {
            "0": f"{MOD}:block/wooden_cogwheel_axis",
            "3": f"{MOD}:block/wooden_shaft_top",
            "1_2": f"{MOD}:block/wooden_cogwheel",
            "particle": f"{MOD}:block/wooden_cogwheel"
        }
    })
    write_json(ASSETS / "models/item/wooden_cogwheel.json", {
        "parent": f"{MOD}:block/wooden_cogwheel/cog"
    })
    write_json(ASSETS / "blockstates/wooden_cogwheel.json", {
        "variants": {
            "axis=x": {"model": f"{MOD}:block/wooden_cogwheel", "x": 90, "y": 90},
            "axis=y": {"model": f"{MOD}:block/wooden_cogwheel"},
            "axis=z": {"model": f"{MOD}:block/wooden_cogwheel", "x": 90, "y": 180}
        }
    })

    # Half-Shaft: particle-only block model + item (create:block/shaft_half) + facing blockstate
    write_json(ASSETS / "models/block/half_shaft.json", {
        "textures": {"particle": "create:block/axis"}
    })
    write_json(ASSETS / "models/item/half_shaft.json", {
        "parent": "create:block/shaft_half"
    })
    write_json(ASSETS / "blockstates/half_shaft.json", {
        "variants": {
            "facing=down": {"model": f"{MOD}:block/half_shaft", "x": 90},
            "facing=up": {"model": f"{MOD}:block/half_shaft", "x": 270},
            "facing=north": {"model": f"{MOD}:block/half_shaft", "y": 180},
            "facing=south": {"model": f"{MOD}:block/half_shaft"},
            "facing=west": {"model": f"{MOD}:block/half_shaft", "y": 90},
            "facing=east": {"model": f"{MOD}:block/half_shaft", "y": 270}
        }
    })

    # Stub Cogwheel: particle-only block model + item (create:block/cogwheel_shaftless) + axis blockstate
    write_json(ASSETS / "models/block/stub_cogwheel.json", {
        "textures": {"particle": "create:block/cogwheel"}
    })
    write_json(ASSETS / "models/item/stub_cogwheel.json", {
        "parent": "create:block/cogwheel_shaftless"
    })
    write_json(ASSETS / "blockstates/stub_cogwheel.json", {
        "variants": {
            "axis=x": {"model": f"{MOD}:block/stub_cogwheel", "x": 90, "y": 90},
            "axis=y": {"model": f"{MOD}:block/stub_cogwheel"},
            "axis=z": {"model": f"{MOD}:block/stub_cogwheel", "x": 90, "y": 180}
        }
    })


def generate_loot_tables():
    for block_id in ("wooden_shaft", "wooden_cogwheel", "half_shaft", "stub_cogwheel"):
        write_json(DATA / f"loot_table/blocks/{block_id}.json", {
            "type": "minecraft:block",
            "pools": [
                {
                    "bonus_rolls": 0.0,
                    "conditions": [{"condition": "minecraft:survives_explosion"}],
                    "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block_id}"}],
                    "rolls": 1.0
                }
            ],
            "random_sequence": f"{MOD}:blocks/{block_id}"
        })


if __name__ == "__main__":
    generate_textures()
    generate_models_and_blockstates()
    generate_loot_tables()
    print("Stage 1 drivetrain assets generated.")
