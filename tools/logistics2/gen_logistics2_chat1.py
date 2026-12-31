#!/usr/bin/env python3
"""Generates Logistics II chat 1's assets and data (never hand-edit them): Priority Link, Reserve Link, Stock Sensor,
Sorting Manifold, Switch Logistics Node, Balancer Node and their advancement.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/logistics2/gen_logistics2_chat1.py

Writes, per block: blockstate, block + item models, loot table, textures, `recipe/crafting/logistics2/<id>.json`;
for the two nodes: item model, item texture (the Logistics Node's, recoloured) and recipe; and
`advancement/kinetic/stock_awareness.json`. The two links copy Create's Stock Link blockstate and four composite models
(composite children don't inherit texture overrides, so the models are copied with our textures: the base textures are
Create's recoloured by luminance onto a two-colour ramp). Deterministic, so a rerun leaves `git status` clean.
Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import io
import json
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"

CREATE_JARS = [p for p in sorted((Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create").glob(
    "create-1.21.1/*/*/create-1.21.1-*.jar")) if not p.name.endswith("-sources.jar")]


def jar_bytes(path):
    if not CREATE_JARS:
        raise SystemExit("Create's jar is not in the Gradle cache; run ./gradlew compileJava first")
    with zipfile.ZipFile(CREATE_JARS[-1]) as z:
        return z.read(path)


def jar_image(path):
    return Image.open(io.BytesIO(jar_bytes(path))).convert("RGBA")


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def save(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def lerp(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def recolour(img, dark, light):
    """Luminance of the source onto a dark -> light ramp; alpha is kept."""
    out = Image.new("RGBA", img.size)
    src, dst = img.load(), out.load()
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            r, g, b, a = src[x, y]
            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255
            dst[x, y] = lerp(dark, light, min(1, lum * 1.15)) + (a,)
    return out


# Priority Link: gold. Reserve Link: slate.
LINKS = {
    "priority_link": {"dark": (70, 44, 6), "light": (255, 214, 92), "item": "priority_link"},
    "reserve_link": {"dark": (24, 32, 44), "light": (150, 170, 196), "item": "reserve_link"},
}


def gen_link(name, spec):
    tex = ASSETS / "textures/block" / name
    for part in ("link_base_unpowered", "link_base_powered", "link_details"):
        src = jar_image("assets/create/textures/block/%s.png" % part)
        save(recolour(src, spec["dark"], spec["light"]), tex / (part + ".png"))
    for variant in ("block_vertical", "block_vertical_powered", "block_horizontal", "block_horizontal_powered"):
        model = jar_bytes("assets/create/models/block/stock_link/%s.json" % variant).decode()
        model = model.replace("create:block/link_base_", "%s:block/%s/link_base_" % (MOD, name))
        model = model.replace("create:block/link_details", "%s:block/%s/link_details" % (MOD, name))
        model = model.replace("create:block/brass_casing", "create:block/brass_casing")
        write_json(ASSETS / "models/block" / name / (variant + ".json"), json.loads(model))
    state = jar_bytes("assets/create/blockstates/stock_link.json").decode()
    state = state.replace("create:block/stock_link/", "%s:block/%s/" % (MOD, name))
    write_json(ASSETS / "blockstates" / (name + ".json"), json.loads(state))
    write_json(ASSETS / "models/item" / (name + ".json"), {"parent": "%s:block/%s/block_vertical" % (MOD, name)})


def gen_sensor():
    base = jar_image("assets/create/textures/block/andesite_casing.png")
    brass = jar_image("assets/create/textures/block/brass_casing.png")
    body = recolour(base, (20, 40, 58), (150, 190, 214))
    save(body, ASSETS / "textures/block/stock_sensor.png")
    # Front lens: a 16x16 sheet, dark glass off / amber on, drawn on the brass casing's shading.
    for suffix, glass in (("", ((18, 24, 30), (60, 78, 92))), ("_powered", ((120, 70, 0), (255, 214, 92)))):
        lens = recolour(brass, (40, 34, 20), (200, 168, 96))
        px = lens.load()
        for y in range(4, 12):
            for x in range(4, 12):
                edge = x in (4, 11) or y in (4, 11)
                px[x, y] = lerp(glass[0], glass[1], 0.2 if edge else 0.2 + 0.8 * (1 - ((x - 7.5) ** 2 + (y - 7.5) ** 2) / 30)) + (255,)
        save(lens, ASSETS / "textures/block" / ("stock_sensor_front%s.png" % suffix))
    for suffix in ("", "_powered"):
        write_json(ASSETS / "models/block" / ("stock_sensor%s.json" % suffix), {
            "parent": "minecraft:block/block",
            "textures": {
                "body": "%s:block/stock_sensor" % MOD,
                "front": "%s:block/stock_sensor_front%s" % (MOD, suffix),
                "particle": "%s:block/stock_sensor" % MOD,
            },
            "elements": [
                {"from": [1, 0, 1], "to": [15, 7, 15], "faces": {
                    "north": {"uv": [1, 9, 15, 16], "texture": "#front", "cullface": "north"},
                    "east": {"uv": [1, 9, 15, 16], "texture": "#body"},
                    "south": {"uv": [1, 9, 15, 16], "texture": "#body"},
                    "west": {"uv": [1, 9, 15, 16], "texture": "#body"},
                    "up": {"uv": [1, 1, 15, 15], "texture": "#body"},
                    "down": {"uv": [1, 1, 15, 15], "texture": "#body", "cullface": "down"}}},
                {"from": [5, 7, 5], "to": [11, 10, 11], "faces": {
                    "north": {"uv": [5, 6, 11, 9], "texture": "#body"},
                    "east": {"uv": [5, 6, 11, 9], "texture": "#body"},
                    "south": {"uv": [5, 6, 11, 9], "texture": "#body"},
                    "west": {"uv": [5, 6, 11, 9], "texture": "#body"},
                    "up": {"uv": [5, 5, 11, 11], "texture": "#front"}}},
            ],
        })
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for powered in ("false", "true"):
            model = "%s:block/stock_sensor%s" % (MOD, "_powered" if powered == "true" else "")
            entry = {"model": model}
            if y:
                entry["y"] = y
            variants["facing=%s,powered=%s" % (facing, powered)] = entry
    write_json(ASSETS / "blockstates/stock_sensor.json", {"variants": variants})
    write_json(ASSETS / "models/item/stock_sensor.json", {"parent": "%s:block/stock_sensor" % MOD})


def gen_manifold():
    src = jar_image("assets/create/textures/block/brass_casing.png")
    tex = recolour(src, (44, 36, 18), (214, 178, 104))
    px = tex.load()
    # A dark 6x6 port in the middle of the face with a bright rim: the four sides are all the same.
    for y in range(5, 11):
        for x in range(5, 11):
            rim = x in (5, 10) or y in (5, 10)
            px[x, y] = (210, 180, 120, 255) if rim else (22, 20, 18, 255)
    save(tex, ASSETS / "textures/block/sorting_manifold.png")
    write_json(ASSETS / "models/block/sorting_manifold.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": "%s:block/sorting_manifold" % MOD},
    })
    write_json(ASSETS / "blockstates/sorting_manifold.json", {"variants": {"": {"model": "%s:block/sorting_manifold" % MOD}}})
    write_json(ASSETS / "models/item/sorting_manifold.json", {"parent": "%s:block/sorting_manifold" % MOD})


NODES = {
    "switch_logistics_node": ((70, 10, 10), (255, 110, 90)),
    "balancer_node": ((16, 56, 40), (110, 235, 170)),
}


def gen_nodes():
    src = Image.open(ASSETS / "textures/item/logistics_node.png").convert("RGBA")
    for name, (dark, light) in NODES.items():
        save(recolour(src, dark, light), ASSETS / "textures/item" / (name + ".png"))
        write_json(ASSETS / "models/item" / (name + ".json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "%s:item/%s" % (MOD, name)},
            "display": {"fixed": {"rotation": [0, 90, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]}},
        })


def loot(name):
    write_json(DATA / "loot_table/blocks" / (name + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "bonus_rolls": 0.0,
            "conditions": [{"condition": "minecraft:survives_explosion"}],
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, name)}],
            "rolls": 1.0,
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, name),
    })


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


RECIPES = {
    # Stock Link + Logistics Mechanism + Gold Sheet: asked first.
    "priority_link": {"type": "minecraft:crafting_shapeless", "category": "misc",
                      "ingredients": [item("create:stock_link"), item("%s:logistics_mechanism" % MOD), tag("c:plates/gold")],
                      "result": {"count": 1, "id": "%s:priority_link" % MOD}},
    # Stock Link + Electron Tube + Iron Sheet: asked last (the cheap one).
    "reserve_link": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item("create:stock_link"), item("create:electron_tube"), tag("c:plates/iron")],
                     "result": {"count": 1, "id": "%s:reserve_link" % MOD}},
    "stock_sensor": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item("create:stock_link"), item("minecraft:comparator"), item("%s:logistics_mechanism" % MOD)],
                     "result": {"count": 1, "id": "%s:stock_sensor" % MOD}},
    "sorting_manifold": {"type": "minecraft:crafting_shaped", "category": "misc",
                         "pattern": [" T ", "FCF", " T "],
                         "key": {"T": item("create:brass_tunnel"), "F": item("create:brass_funnel"), "C": item("create:brass_casing")},
                         "result": {"count": 1, "id": "%s:sorting_manifold" % MOD}},
    "switch_logistics_node": {"type": "minecraft:crafting_shapeless", "category": "misc",
                              "ingredients": [item("%s:logistics_node" % MOD), item("create:electron_tube"), item("minecraft:redstone")],
                              "result": {"count": 1, "id": "%s:switch_logistics_node" % MOD}},
    "balancer_node": {"type": "minecraft:crafting_shapeless", "category": "misc",
                      "ingredients": [item("%s:logistics_node" % MOD), item("%s:logistics_mechanism" % MOD)],
                      "result": {"count": 1, "id": "%s:balancer_node" % MOD}},
}


def advancement():
    items = ["priority_link", "reserve_link", "stock_sensor", "sorting_manifold", "switch_logistics_node", "balancer_node"]
    write_json(DATA / "advancement/kinetic/stock_awareness.json", {
        "display": {
            "icon": {"id": "%s:stock_sensor" % MOD},
            "title": {"translate": "advancements.%s.kinetic.stock_awareness.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.stock_awareness.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": "%s:kinetic/compressed_logistics" % MOD,
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": "%s:%s" % (MOD, i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    for name, spec in LINKS.items():
        gen_link(name, spec)
        loot(name)
    gen_sensor()
    loot("stock_sensor")
    gen_manifold()
    loot("sorting_manifold")
    gen_nodes()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/logistics2" / (name + ".json"), recipe)
    advancement()
    print("Wrote the Logistics II chat 1 assets and data.")


if __name__ == "__main__":
    main()
