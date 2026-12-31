#!/usr/bin/env python3
"""Steel Variants, chat 3: the Stainless kitchen blocks (counter, shelving, Food Conveyor Cover), the panel textures,
and the lang of the Stainless transport tier (copied from the Steel tier's, which has the same numbers). The tier's own
assets and recipes come from tools/transport/gen_transport.py; the panels are lines in tools/decor/gen_decor.py.

    python3 tools/steelvariants/gen_stainless_logistics.py     (after gen_steel_variants.py and gen_stainless.py)
"""
import json
import random
import subprocess
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_steel_variants as gsv  # noqa: E402

ROOT, MOD, ASSETS, CEMR, REC, TEX = gsv.ROOT, gsv.MOD, gsv.ASSETS, gsv.CEMR, gsv.REC, gsv.TEX
m, item, tag, shaped, write_json, tag_add, box = (gsv.m, gsv.item, gsv.tag, gsv.shaped, gsv.write_json, gsv.tag_add,
                                                  gsv.box)
PLATE = tag(m("gated/plates/stainless_steel"))
BOLT = tag(m("gated/bolts/stainless_steel"))
LANG: dict[str, str] = {}


def panel_textures() -> None:
    rng = random.Random(3)
    brushed, mirror = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
    for y in range(16):
        row = 168 + rng.randrange(-20, 21)
        for x in range(16):
            v = row + rng.randrange(-5, 6)
            edge = x in (0, 15) or y in (0, 15)
            v2 = 205 + (40 if 4 <= (x + y) % 16 <= 6 else 0) - y * 3
            for img, val in ((brushed, v), (mirror, v2)):
                val = max(0, min(250, val - (55 if edge else 0)))
                img.putpixel((x, y), (val - 6, val, val + 5, 255))
    out = ASSETS / "textures/block/steel_variants"
    out.mkdir(parents=True, exist_ok=True)
    brushed.save(out / "brushed_stainless.png")
    mirror.save(out / "mirror_stainless.png")


def blocks() -> None:
    steel, brushed = m("block/stainless_steel_sheet_block"), m("block/steel_variants/brushed_stainless")
    dark, glass = "minecraft:block/deepslate_bricks", "minecraft:block/glass"

    def el(name, a, b, texture):
        return box(a, b, texture, name=name)

    models = {
        # The front is north: a worktop over a cabinet with two doors and their handles.
        "stainless_steel_counter": [el("cabinet", [0, 0, 1], [16, 13, 16], "#steel"),
                                    el("top", [0, 13, 0], [16, 16, 16], "#brushed"),
                                    el("gap", [7.5, 1, 0.75], [8.5, 12, 1], "#dark"),
                                    el("handle_l", [5, 7, 0], [6, 11, 1], "#dark"),
                                    el("handle_r", [10, 7, 0], [11, 11, 1], "#dark")],
        # Against the south side: four posts and three shelves.
        "stainless_steel_shelving": [*[el("post%d" % i, [x, 0, z], [x + 1, 16, z + 1], "#steel")
                                       for i, (x, z) in enumerate([(0, 8), (15, 8), (0, 15), (15, 15)])],
                                     *[el("shelf%d" % y, [0, y, 8], [16, y + 1, 16], "#brushed") for y in (1, 8, 15)]],
        # The belt runs north-south underneath.
        "food_conveyor_cover": [el("wall_w", [0, 0, 0], [1, 10, 16], "#glass"), el("wall_e", [15, 0, 0], [16, 10, 16], "#glass"),
                                el("roof", [1, 10, 1], [15, 11, 15], "#glass"),
                                el("rim_w", [0, 10, 0], [1, 12, 16], "#brushed"), el("rim_e", [15, 10, 0], [16, 12, 16], "#brushed"),
                                el("rim_n", [1, 10, 0], [15, 12, 1], "#brushed"), el("rim_s", [1, 10, 15], [15, 12, 16], "#brushed")],
    }
    textures = {"steel": steel, "brushed": brushed, "dark": dark, "glass": glass, "particle": steel}
    for block, elements in models.items():
        used = {f["texture"][1:] for e in elements for f in e["faces"].values()} | {"particle"}
        write_json(ASSETS / f"models/block/{block}.json", {
            "parent": "minecraft:block/block", "render_type": "minecraft:cutout",
            "textures": {k: v for k, v in textures.items() if k in used}, "elements": elements})
        write_json(ASSETS / f"models/item/{block}.json", {"parent": m("block/" + block)})
        write_json(ASSETS / f"blockstates/{block}.json", {"variants": {
            "facing=" + f: {"model": m("block/" + block), **({"y": y} if y else {})}
            for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        gsv.tan.loot_table(block)
    casing = item(m("stainless_steel_casing"))
    for name, pattern, key, count in (
            ("stainless_steel_counter", ["PPP", " C ", " P "], {"P": PLATE, "C": casing}, 2),
            ("stainless_steel_shelving", ["PPP", "B B", "PPP"], {"P": PLATE, "B": BOLT}, 4),
            ("food_conveyor_cover", ["PPP", "G G"], {"P": PLATE, "G": item("minecraft:glass_pane")}, 4)):
        write_json(REC / f"crafting/steel_variants/{name}.json", shaped(pattern, key, m(name), count))
    tag_add("mineable/pickaxe", list(models))
    tag_add("needs_iron_tool", list(models))


def advancement() -> None:
    key = f"advancements.{MOD}.steel_variants.kitchen"
    write_json(CEMR / "advancement/steel_variants/kitchen.json", {
        "display": {"icon": {"id": m("stainless_steel_counter")}, "title": {"translate": key + ".title"},
                    "description": {"translate": key + ".description"}, "frame": "task", "show_toast": True,
                    "announce_to_chat": True, "hidden": False},
        "criteria": {"place": {"trigger": "minecraft:placed_block", "conditions": {"location": [
            {"condition": "minecraft:block_state_property", "block": m("stainless_steel_counter")}]}}},
        "parent": m("steel_variants/stainless_fluids")})
    LANG[key + ".title"], LANG[key + ".description"] = "Kitchen Fitter", "Place a Stainless Steel Counter"


def lang() -> None:
    en = json.loads((ASSETS / "lang/en_us.json").read_text())
    for what in ("funnel", "belt_funnel", "tunnel", "vault", "depot", "filtered_chute", "belt_connector", "chute"):
        kind = "item" if what == "belt_connector" else "block"
        # Steel's chute is Millworks' and reads differently, so the chute copies Bronze's and takes Steel's numbers.
        source = f"{kind}.{MOD}.{'bronze' if what == 'chute' else 'steel'}_{what}"
        for k, v in en.items():
            if k == source or k.startswith(source + "."):
                if what == "chute":
                    v = v.replace("1.5x", "4x").replace("_32 items_", "_64 items_").replace("Bronze", "Steel").replace("bronze", "steel")
                v = v.replace("Steel", "Stainless Steel").replace("steel", "stainless steel")
                LANG[f"{kind}.{MOD}.stainless_steel_{what}" + k[len(source):]] = v
    for block, name, summary, condition, behaviour in (
            ("stainless_steel_counter", "Stainless Steel Counter", "A _kitchen counter_ with a brushed worktop.",
             "When placed", "Its doors face you."),
            ("stainless_steel_shelving", "Stainless Steel Shelving", "An open _three-shelf rack_ for the kitchen.",
             "When placed", "Stands against the back of its block, facing you."),
            ("food_conveyor_cover", "Food Conveyor Cover", "A glazed _hood_ for a belt. Items ride under it.",
             "Placed above a belt, looking along it", "Nothing can be _grabbed by hand_ or _dropped onto the belt_ there.")):
        LANG[f"block.{MOD}.{block}"] = name
        base = f"block.{MOD}.{block}.tooltip."
        LANG[base + "summary"], LANG[base + "condition1"], LANG[base + "behaviour1"] = summary, condition, behaviour
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True,
                   cwd=ROOT)


def main() -> None:
    panel_textures()
    blocks()
    advancement()
    lang()
    print(f"Generated Steel Variants chat 3: kitchen blocks and panel textures, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()
