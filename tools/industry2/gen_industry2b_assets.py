#!/usr/bin/env python3
"""Industry II part B (Cast Iron): textures, models, blockstates, loot, lang, recipes, advancements, tags.

Idempotent. Clones the models / blockstates of the Steel-era machines and recolours their textures darker.
Run from anywhere: python3 tools/industry2/gen_industry2b_assets.py
"""
import json
import re
import shutil
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
MOD = "createevenmorerecipes"
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets" / MOD
DATA = RES / "data" / MOD
LANG_PATH = ASSETS / "lang/en_us.json"
PFX = "castiron"  # folder under block/ for our clones
KEEP_TEXTURES = {"flame"}  # not recoloured


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(data, indent=2, ensure_ascii=False) + "\n"
    if not path.exists() or path.read_text() != text:
        path.write_text(text)


# ---------------------------------------------------------------- texture recolour
def recolour(src: Path, dst: Path):
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.open(src).convert("RGBA")
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if max(r, g, b) - min(r, g, b) > 60:  # saturated (fire, glow, water): keep
                continue
            px[x, y] = (min(255, int(r * 0.62 + 6)), min(255, int(g * 0.60 + 4)), min(255, int(b * 0.60 + 2)), a)
    img.save(dst)
    mc = src.with_suffix(".png.mcmeta")
    if mc.exists():
        shutil.copyfile(mc, dst.with_suffix(".png.mcmeta"))


def flat(path: str) -> str:
    return path.replace("/", "_")


class Cloner:
    def __init__(self):
        self.done_models = {}

    def tex(self, ref: str) -> str:
        ns, path = ref.split(":", 1)
        name = path.split("/", 1)[1]  # strip block/ or item/
        if name in KEEP_TEXTURES or name.split("/")[-1] in KEEP_TEXTURES:
            return ref
        new = f"{PFX}/{flat(name)}"
        src = ASSETS / "textures" / (path + ".png")
        if not src.exists():
            raise SystemExit(f"missing texture {src}")
        recolour(src, ASSETS / "textures/block" / (new + ".png"))
        return f"{MOD}:block/{new}"

    def model(self, ref: str) -> str:
        ns, path = ref.split(":", 1)
        if ref in self.done_models:
            return self.done_models[ref]
        kind, name = path.split("/", 1)
        new_path = f"block/{PFX}/{flat(name)}"
        new_ref = f"{MOD}:{new_path}"
        self.done_models[ref] = new_ref
        src = ASSETS / "models" / (path + ".json")
        d = json.loads(src.read_text())
        if "parent" in d and d["parent"].startswith(MOD + ":"):
            d["parent"] = self.model(d["parent"])
        if "textures" in d:
            d["textures"] = {k: (self.tex(v) if v.startswith(MOD + ":") else v) for k, v in d["textures"].items()}
        write_json(ASSETS / "models" / (new_path + ".json"), d)
        return new_ref

    def blockstate(self, src_id: str, dst_id: str):
        d = json.loads((ASSETS / "blockstates" / f"{src_id}.json").read_text())
        def walk(o):
            if isinstance(o, dict):
                for k, v in o.items():
                    if k == "model":
                        o[k] = self.model(v)
                    else:
                        walk(v)
            elif isinstance(o, list):
                for v in o:
                    walk(v)
        walk(d)
        write_json(ASSETS / "blockstates" / f"{dst_id}.json", d)
        return d


def first_model(bs: dict) -> str:
    def find(o):
        if isinstance(o, dict):
            if "model" in o:
                return o["model"]
            for v in o.values():
                r = find(v)
                if r:
                    return r
        elif isinstance(o, list):
            for v in o:
                r = find(v)
                if r:
                    return r
    return find(bs)


# ---------------------------------------------------------------- the machine table
# id, display name, source blockstate, tooltip, has_info_page
CLONED = [
    ("cast_iron_pot_still", "Cast Iron Pot Still", "distillation_column",
     "A small batch still: 3 tower levels and a 2000 mB input tank. Runs distilling recipes."),
    ("cast_iron_heat_exchanger", "Cast Iron Heat Exchanger", "heat_exchanger",
     "Burns coal, charcoal, coke or coal blocks while a machine asks for heat. Gives Heated only."),
    ("cast_iron_smelter_pot", "Cast Iron Smelter Pot", "steel_crucible",
     "A slow, non-kinetic crucible: 2 inputs, 4 outputs, 2000 mB tank, 0.5x speed. Needs no more than Heated."),
    ("cast_iron_flare_stack", "Cast Iron Flare Stack", "flare_stack",
     "Burns off waste gas and flare fuels at 25 mB/tick from a 2000 mB tank."),
    ("cast_iron_smokestack", "Cast Iron Smokestack", "smokestack",
     "A decorative cast iron chimney. It stacks with its own kind but gives no draft."),
    ("cast_iron_grating", "Cast Iron Grating", "steel_grating", "Walkable, see-through cast iron grating."),
    ("cast_iron_catwalk", "Cast Iron Catwalk", "steel_catwalk", "A slim cast iron walkway."),
    ("cast_iron_catwalk_stairs", "Cast Iron Catwalk Stairs", "steel_catwalk_stairs", "Stairs for cast iron catwalks."),
    ("cast_iron_railing", "Cast Iron Railing", "steel_railing", "A cast iron safety railing."),
    ("cast_iron_ladder", "Cast Iron Ladder", "steel_ladder", "A sturdy cast iron ladder."),
]
SLUICE = ("sluice", "Washing Sluice",
          "Pour water over mud, dirt or gravel to wash out clay, bone meal and flint. 100 mB of water per item.")
ALL_BLOCKS = [c[0] for c in CLONED] + [SLUICE[0]]

DECOR = ["cast_iron_grating", "cast_iron_catwalk", "cast_iron_catwalk_stairs", "cast_iron_railing", "cast_iron_ladder"]

JEI_INFO = {
    "cast_iron_pot_still": "A compact Distillation Column in one block. It has 3 tower levels and a 2000 mB input tank, and runs the same distilling recipes as the full column. Cast Iron tier: no Steel or Thermal Mechanism needed.",
    "cast_iron_heat_exchanger": "A solid-fuel heater. Feed it coal, charcoal (80 s each), coke (160 s) or coal blocks (720 s) by hand, hopper or Mechanical Arm; 4 fuel slots. It burns only while a machine is asking for heat and gives only Heated, never Superheated.",
    "cast_iron_smelter_pot": "A slow, non-kinetic crucible. 2 input slots, 4 output slots, a 2000 mB tank, and 0.5x speed. It only runs Crucible Smelting recipes that need no heat or Heated. Put a Cast Iron Heat Exchanger or a Blaze Burner under it.",
    "cast_iron_flare_stack": "Burns flare fuels away at 25 mB per tick from a 2000 mB tank, so waste gas never backs up your pipes.",
    "cast_iron_smokestack": "A decorative cast iron chimney. It stacks with its own kind. It does not give Smokestack draft: use the Steel Smokestack for that.",
    "cast_iron_decor": "Cast Iron grating, catwalk, catwalk stairs, railing and ladder: darker cousins of the Steel decor. Crafted from Cast Iron Sheets and iron bars, or cut from a sheet in the Stonecutter.",
    "sluice": "Fill it with water (bucket or pipe, 1000 mB tank), then right-click it with mud, dirt or gravel. Each item uses 100 mB of water and washes out clay, bone meal or flint. Right-click with an empty hand to take the results, or let a hopper or Mechanical Arm do it.",
}

# ---------------------------------------------------------------- recipes
def crafting(rid, pattern, key, result, count=1, category="misc"):
    write_json(DATA / f"recipe/crafting/industry2/castiron/{rid}.json", {
        "type": "minecraft:crafting_shaped", "category": category,
        "pattern": pattern, "key": key, "result": {"count": count, "id": f"{MOD}:{result}"}})


def stonecutting(rid, ingredient, result, count=1):
    write_json(DATA / f"recipe/stonecutting/industry2/castiron/{rid}.json", {
        "type": "minecraft:stonecutting", "ingredient": ingredient, "result": {"id": f"{MOD}:{result}", "count": count}})


def gen_recipes():
    P = {"tag": f"{MOD}:gated/plates/cast_iron"}
    F = {"tag": f"{MOD}:gated/flanges/cast_iron"}
    BARS = {"item": "minecraft:iron_bars"}
    crafting("cast_iron_pot_still", ["PFP", "PTP", "PUP"],
             {"P": P, "F": F, "T": {"item": "create:fluid_tank"}, "U": {"item": "minecraft:cauldron"}}, "cast_iron_pot_still")
    crafting("cast_iron_heat_exchanger", ["PFP", "BNB", "PUP"],
             {"P": P, "F": F, "B": BARS, "N": {"item": "minecraft:furnace"}, "U": {"item": "minecraft:hopper"}},
             "cast_iron_heat_exchanger")
    crafting("cast_iron_smelter_pot", ["P P", "PCP", "PFP"],
             {"P": P, "F": F, "C": {"item": "minecraft:cauldron"}}, "cast_iron_smelter_pot")
    crafting("cast_iron_flare_stack", [" L ", "PFP", "PIP"],
             {"P": P, "F": F, "L": {"item": "minecraft:flint_and_steel"}, "I": {"item": "create:fluid_pipe"}},
             "cast_iron_flare_stack")
    crafting("cast_iron_smokestack", ["P P", "PFP", "P P"], {"P": P, "F": F}, "cast_iron_smokestack", 3)
    crafting("sluice", ["PFP", "P P", "BBB"], {"P": P, "F": F, "B": BARS}, "sluice")
    crafting("cast_iron_grating", ["PBP", "BPB", "PBP"], {"P": P, "B": BARS}, "cast_iron_grating", 4, "building")
    crafting("cast_iron_catwalk", ["PBP"], {"P": P, "B": BARS}, "cast_iron_catwalk", 6, "building")
    crafting("cast_iron_catwalk_stairs", ["C  ", "CC ", "CCC"], {"C": {"item": f"{MOD}:cast_iron_catwalk"}},
             "cast_iron_catwalk_stairs", 4, "building")
    crafting("cast_iron_railing", ["PPP", "BBB"], {"P": P, "B": BARS}, "cast_iron_railing", 6, "building")
    crafting("cast_iron_ladder", ["P P", "PBP", "P P"], {"P": P, "B": BARS}, "cast_iron_ladder", 6, "building")
    for d in ("cast_iron_grating", "cast_iron_catwalk", "cast_iron_railing", "cast_iron_ladder"):
        stonecutting(f"{d}_from_cast_iron_sheet", P, d)
    stonecutting("cast_iron_catwalk_stairs_from_cast_iron_catwalk", {"item": f"{MOD}:cast_iron_catwalk"},
                 "cast_iron_catwalk_stairs")

    # Smelter Pot recipes: heat none or heated, metal-free
    def smelt(name, heat, ings, results, time):
        d = {"type": f"{MOD}:crucible_smelting"}
        if heat:
            d["heat_requirement"] = heat
        d["ingredients"] = ings
        d["results"] = results
        d["processing_time"] = time
        write_json(DATA / f"recipe/crucible_smelting/castiron/{name}.json", d)
    fl = lambda f, n: {"type": "neoforge:single", "fluid": f, "amount": n}
    smelt("sand_to_glass", "heated", [{"tag": "c:sands"}, {"tag": "c:sands"}],
          [{"id": f"{MOD}:molten_glass", "amount": 100}], 200)
    smelt("gravel_to_lava", "heated", [{"item": "minecraft:gravel"}, {"item": "minecraft:gravel"}],
          [{"id": "minecraft:lava", "amount": 50}], 200)
    smelt("flint_to_lava", "heated", [{"item": "minecraft:flint"}, {"item": "minecraft:flint"}],
          [{"id": "minecraft:lava", "amount": 50}], 200)
    smelt("mud_to_clay", None, [{"item": "minecraft:mud"}, {"item": "minecraft:mud"}],
          [{"id": "minecraft:clay_ball", "count": 2}, {"id": "minecraft:bone_meal", "chance": 0.25}], 100)
    smelt("white_glaze", "heated", [{"item": "minecraft:white_dye"}, fl(f"{MOD}:molten_glass", 100)],
          [{"id": f"{MOD}:glaze_white", "count": 2}], 100)

    # extra recipes for the existing Settling Tank
    def settle(name, fin, nin, results, time=600):
        write_json(DATA / f"recipe/settling/castiron/{name}.json", {
            "type": f"{MOD}:settling", "ingredients": [fl(fin, nin)], "results": results, "processing_time": time})
    settle("tar_skimming", f"{MOD}:tar", 1000,
           [{"id": f"{MOD}:fuel_oil", "amount": 700}, {"id": "minecraft:coal", "chance": 0.25}])
    # A Basin, not the Settling Tank: that already settles Spent Oil into sludge, and one fluid can have only one recipe there.
    write_json(DATA / "recipe/mixing/castiron/spent_oil_skimming.json", {
        "type": "create:mixing", "heat_requirement": "heated", "ingredients": [fl(f"{MOD}:spent_oil", 1000)],
        "results": [{"id": f"{MOD}:fuel_oil", "amount": 300}, {"id": "minecraft:coal", "chance": 0.25}], "processing_time": 600})
    settle("shale_oil_skimming", f"{MOD}:shale_oil", 1000,
           [{"id": f"{MOD}:naphtha", "amount": 150}, {"id": f"{MOD}:tar", "amount": 250}])

    # sluicing
    def washing(name, item, results, time):
        write_json(DATA / f"recipe/washing/{name}.json", {
            "type": f"{MOD}:washing", "ingredients": [{"item": item}, fl("minecraft:water", 100)],
            "results": results, "processing_time": time})
    washing("mud", "minecraft:mud", [{"id": "minecraft:clay_ball"}, {"id": "minecraft:bone_meal", "chance": 0.25}], 60)
    washing("dirt", "minecraft:dirt", [{"id": "minecraft:clay_ball", "chance": 0.15}], 40)
    washing("gravel", "minecraft:gravel", [{"id": "minecraft:flint"}], 60)
    washing("coarse_dirt", "minecraft:coarse_dirt", [{"id": "minecraft:flint", "chance": 0.3}, {"id": "minecraft:clay_ball", "chance": 0.2}], 60)


# ---------------------------------------------------------------- sluice model / texture
def face(texture, uv):
    return {"uv": uv, "texture": texture}


def box(x1, y1, z1, x2, y2, z2):
    return {"from": [x1, y1, z1], "to": [x2, y2, z2], "faces": {
        "north": face("#main", [x1, 16 - y2, x2, 16 - y1]),
        "south": face("#main", [x1, 16 - y2, x2, 16 - y1]),
        "east": face("#main", [z1, 16 - y2, z2, 16 - y1]),
        "west": face("#main", [z1, 16 - y2, z2, 16 - y1]),
        "up": face("#main", [x1, z1, x2, z2]),
        "down": face("#main", [x1, z1, x2, z2])}}


def gen_sluice():
    base = ASSETS / "textures/block" / PFX
    base.mkdir(parents=True, exist_ok=True)
    src = ASSETS / "textures/block/cast_iron_sheet_block.png"
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = 62 + (7 if (x + y) % 5 == 0 else 0) + (10 if y % 4 == 0 else 0)
            px[x, y] = (v, v - 2, v - 4, 255)
    for x in range(16):  # blue channel stripe
        px[x, 7] = (58, 92, 140, 255)
        px[x, 8] = (70, 110, 160, 255)
    out = base / "sluice.png"
    tmp = ASSETS / "textures/block" / PFX / "sluice.png"
    img.save(tmp)
    elements = []
    for i, top in enumerate((4, 6, 8, 10)):
        z1, z2 = i * 4, i * 4 + 4
        elements.append(box(2, 0, z1, 14, top, z2))
        elements.append(box(0, 0, z1, 2, top + 3, z2))
        elements.append(box(14, 0, z1, 16, top + 3, z2))
    write_json(ASSETS / "models/block/castiron/sluice.json", {
        "parent": "minecraft:block/block",
        "textures": {"main": f"{MOD}:block/{PFX}/sluice", "particle": f"{MOD}:block/{PFX}/sluice"},
        "elements": elements})
    write_json(ASSETS / "blockstates/sluice.json", {"variants": {
        "facing=north": {"model": f"{MOD}:block/{PFX}/sluice"},
        "facing=east": {"model": f"{MOD}:block/{PFX}/sluice", "y": 90},
        "facing=south": {"model": f"{MOD}:block/{PFX}/sluice", "y": 180},
        "facing=west": {"model": f"{MOD}:block/{PFX}/sluice", "y": 270}}})
    write_json(ASSETS / "models/item/sluice.json", {"parent": f"{MOD}:block/{PFX}/sluice"})


# ---------------------------------------------------------------- tags
def add_tag(path: Path, values):
    d = json.loads(path.read_text())
    vals = d["values"]
    was_sorted = vals == sorted(vals)
    for v in values:
        if v not in vals:
            vals.append(v)
    if was_sorted:
        vals.sort()
    write_json(path, d)


# ---------------------------------------------------------------- main
def main():
    cl = Cloner()
    for bid, name, src, tip in CLONED:
        bs = cl.blockstate(src, bid)
        # item model: use the source item model (cloned) when it is not a plain block parent, else block model
        item_src = ASSETS / "models/item" / f"{src}.json"
        item = json.loads(item_src.read_text())
        if item.get("parent", "").startswith(MOD + ":"):
            item["parent"] = cl.model(item["parent"])
        if "textures" in item:
            item["textures"] = {k: cl.tex(v) if v.startswith(MOD + ":") else v for k, v in item["textures"].items()}
        write_json(ASSETS / "models/item" / f"{bid}.json", item)
    gen_sluice()
    gen_recipes()

    for b in ALL_BLOCKS:
        write_json(DATA / f"loot_table/blocks/{b}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{b}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

    # tags
    add_tag(RES / "data/minecraft/tags/block/mineable/pickaxe.json", [f"{MOD}:{b}" for b in ALL_BLOCKS])
    add_tag(RES / "data/minecraft/tags/block/climbable.json", [f"{MOD}:cast_iron_ladder"])

    # lang
    lang = json.loads(LANG_PATH.read_text())
    entries = [(c[0], c[1], c[3]) for c in CLONED] + [SLUICE]
    for bid, name, tip in entries:
        lang[f"block.{MOD}.{bid}"] = name
        lang[f"block.{MOD}.{bid}.tooltip.summary"] = tip
    lang[f"{MOD}.recipe.washing"] = "Washing"
    lang[f"{MOD}.cast_iron_heat_exchanger.fuel"] = "Fuel: %s items"
    lang[f"{MOD}.cast_iron_heat_exchanger.burn"] = "Burning for %s s"
    lang[f"{MOD}.cast_iron_heat_exchanger.blocked"] = "Blocked: no machine is asking for heat"
    lang[f"{MOD}.sluice.running"] = "Washing"
    lang[f"{MOD}.sluice.dry"] = "Out of water"
    lang[f"{MOD}.sluice.idle"] = "Idle"
    for k, v in JEI_INFO.items():
        lang[f"jei.{MOD}.industry2.{k}"] = v

    advs = [
        ("pot_still", "cast_iron_pot_still", "Small Batches", "Craft a Pot Still", "task"),
        ("heat_exchanger", "cast_iron_heat_exchanger", "Stoked by Hand", "Craft a Cast Iron Heat Exchanger", "task"),
        ("smelter_pot", "cast_iron_smelter_pot", "Slow and Steady", "Craft a Cast Iron Smelter Pot", "task"),
        ("flare_stack", "cast_iron_flare_stack", "Burn It Off", "Craft a Cast Iron Flare Stack", "task"),
        ("smokestack", "cast_iron_smokestack", "Old Chimney", "Craft a Cast Iron Smokestack", "task"),
        ("decor", "cast_iron_catwalk", "Dark Walkways", "Craft Cast Iron decor", "task"),
        ("sluice", "sluice", "Wash Day", "Craft a Washing Sluice", "task"),
    ]
    for aid, icon, title, desc, frame in advs:
        t = f"advancements.{MOD}.industry2.castiron_{aid}.title"
        d = f"advancements.{MOD}.industry2.castiron_{aid}.description"
        lang[t] = title
        lang[d] = desc
        write_json(DATA / f"advancement/industry2/castiron_{aid}.json", {
            "parent": f"{MOD}:industry2/root",
            "display": {"icon": {"id": f"{MOD}:{icon}"}, "title": {"translate": t}, "description": {"translate": d},
                        "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
            "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                      "conditions": {"items": [{"items": f"{MOD}:{icon}"}]}}}})
    text = json.dumps(lang, indent=2) + "\n"
    if LANG_PATH.read_text() != text:
        LANG_PATH.write_text(text)
    print("Industry II B assets generated.")


if __name__ == "__main__":
    main()
