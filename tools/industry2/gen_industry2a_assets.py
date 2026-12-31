#!/usr/bin/env python3
"""Industry II part A assets: the four column levels (textures, models, blockstates, items, loot, recipes, lang).

Run from the repo root (needs Pillow): python3 tools/industry2/gen_industry2a_assets.py
Textures come from block/distillation/segment_{side,cap,top}.png recoloured per level and marked with a fixed pattern;
every choice is fixed, so a rerun leaves git status clean. Lang keys are merged into en_us.json (sorted insert-or-replace).
"""
import json
import subprocess
import sys
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data" / MOD
TEX = ASSETS / "textures/block/distillation"
LANG = ASSETS / "lang/en_us.json"

# id, name, ramp (dark, mid, light), mark colour, mark kind, recipe pattern/keys, tooltip summary, condition, behaviour, info
LEVELS = [
    ("distillation_side_draw", "Side-Draw Tray", [(40, 36, 30), (110, 96, 70), (214, 196, 150)], (240, 200, 90), "rows",
     "A _Distillation Segment_ with a wide draw-off tray: a _16,000 mB_ output tank for its level, ten times the buffer of the others.",
     "While the tower runs", "The tower distils _10%%_ faster. Pipes drain the tray; nothing goes in from outside.",
     "The Side-Draw Tray is a Distillation Segment with a 16,000 mB output tank, four times a plain level, so a heavy fraction can wait for a slow consumer. It also adds 10%% to the tower's speed. Crafting: a Distillation Segment, 2 Steel Plates, a Fluid Tank and a Fluid Pipe.",
     ["SDS", "PTP"], {"S": ("tag", "createevenmorerecipes:gated/plates/steel"), "D": ("item", "createevenmorerecipes:distillation_segment"),
                      "P": ("item", "create:fluid_pipe"), "T": ("item", "create:fluid_tank")}),
    ("distillation_pump_around", "Pump-Around Segment", [(26, 38, 44), (60, 100, 112), (150, 214, 226)], (100, 230, 240), "rings",
     "A _Distillation Segment_ with a recirculation pump that keeps the upper tower wet.",
     "While the tower runs", "Counts as _2 extra reflux levels_ however short the tower is. The tower still caps reflux at _4_ levels.",
     "The Pump-Around Segment recirculates cooled liquid back up the tower, so a short tower refluxes as if it had two more levels, up to the usual cap of four. It holds a plain 4,000 mB output tank. Crafting: a Distillation Segment, a Mechanical Pump, 2 Steel Plates and a Fluid Pipe.",
     ["SDS", "PMP"], {"S": ("tag", "createevenmorerecipes:gated/plates/steel"), "D": ("item", "createevenmorerecipes:distillation_segment"),
                      "P": ("item", "create:fluid_pipe"), "M": ("item", "create:mechanical_pump")}),
    ("distillation_packed_bed", "Packed Bed Segment", [(38, 34, 34), (118, 108, 104), (222, 214, 206)], (200, 190, 180), "dots",
     "A _Distillation Segment_ filled with ceramic packing: more surface for the vapour, no Coolant needed.",
     "While the tower runs", "The tower distils _35%%_ faster. A tower counts at most _+50%%_ from its levels, so it stacks with a Condenser only up to that cap.",
     "The Packed Bed Segment is filled with ceramic rings that give the rising vapour more surface to condense on, so the tower distils 35%% faster with nothing piped in. A tower counts at most +50%% from its levels. Crafting: a Distillation Segment, 3 Steel Plates and 2 Bricks.",
     ["SDS", "BBB"], {"S": ("tag", "createevenmorerecipes:gated/plates/steel"), "D": ("item", "createevenmorerecipes:distillation_segment"),
                      "B": ("item", "minecraft:brick")}),
    ("distillation_reboiler", "Reboiler Segment", [(44, 24, 20), (130, 62, 40), (250, 150, 70)], (255, 120, 40), "stripes",
     "A _Distillation Segment_ with a fired heating coil that lets the column run hotter recipes on weak heat.",
     "When Heated fuel is under the column", "The tower also runs _Superheated_ recipes, at _0.6x_ speed. With Superheated or hotter fuel there is no penalty.",
     "The Reboiler Segment re-heats the bottoms in the tower: a column over a Heated (Kindled) burner then also runs Superheated recipes, but only at 0.6x speed. Under Superheated fuel it changes nothing. Crafting: a Distillation Segment, 2 Steel Plates, a Blaze Burner and a Fluid Pipe.",
     ["SDS", "PBP"], {"S": ("tag", "createevenmorerecipes:gated/plates/steel"), "D": ("item", "createevenmorerecipes:distillation_segment"),
                      "P": ("item", "create:fluid_pipe"), "B": ("item", "create:empty_blaze_burner")}),
    ("distillation_controller", "Column Controller", [(24, 30, 26), (60, 110, 80), (150, 240, 170)], (120, 255, 150), "rows",
     "A _Distillation Segment_ with a redstone brain: it can halt the whole tower.",
     "While it gets a redstone signal", "The whole column _stops_ (no progress, no fuel use); it carries on when the signal drops. Its own 4,000 mB tank is a plain level's.",
     "The Column Controller is a Distillation Segment that pauses the tower it belongs to while it gets a redstone signal, so a column can wait for a downstream tank, a shift clock or a Smart Gauge. It adds no speed. Crafting: a Distillation Segment, a Redstone Link, a Comparator and 2 Steel Plates.",
     ["SDS", "LCL"], {"S": ("tag", "createevenmorerecipes:gated/plates/steel"), "D": ("item", "createevenmorerecipes:distillation_segment"),
                      "L": ("item", "create:redstone_link"), "C": ("item", "minecraft:comparator")}),
]


def lum(c):
    return (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255


def ramp(ramp_pts, t):
    t = max(0.0, min(1.0, t))
    if t < 0.5:
        a, b, u = ramp_pts[0], ramp_pts[1], t / 0.5
    else:
        a, b, u = ramp_pts[1], ramp_pts[2], (t - 0.5) / 0.5
    return tuple(int(a[i] + (b[i] - a[i]) * u) for i in range(3))


def make_tex(src, ramp_pts, mark, kind, name):
    img = Image.open(TEX / f"segment_{src}.png").convert("RGBA")
    px = img.load()
    lo, hi = 1.0, 0.0
    for y in range(img.height):
        for x in range(img.width):
            if px[x, y][3]:
                v = lum(px[x, y]); lo, hi = min(lo, v), max(hi, v)
    span = max(hi - lo, 1e-6)
    for y in range(img.height):
        for x in range(img.width):
            r = px[x, y]
            if r[3]:
                px[x, y] = ramp(ramp_pts, (lum(r) - lo) / span) + (r[3],)
    if src == "side":
        for y in range(img.height):
            for x in range(img.width):
                on = {"rows": y in (4, 5, 10, 11), "rings": y % 5 == 2 and x % 8 < 6, "dots": (x + y) % 4 == 0 and 3 < y < 12,
                      "stripes": (x + y) % 6 in (0, 1) and 3 < y < 13}[kind]
                if on and px[x, y][3]:
                    px[x, y] = mark + (255,)
    img.save(TEX / f"{name}_{src}.png")


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


BLK = ASSETS / "textures/block"


def compressed_exchanger(lang):
    """Compressed Heat Exchanger: the exchanger's textures tinted bronze-gold with rivet rows; same three heat models."""
    i = "compressed_heat_exchanger"
    gold = [(40, 30, 14), (140, 100, 40), (255, 214, 120)]
    for suffix in ("", "_heated", "_superheated"):
        for part in ("side", "top"):
            src = BLK / f"heat_exchanger_{part}{suffix}.png"
            img = Image.open(src).convert("RGBA")
            px = img.load()
            for y in range(img.height):
                for x in range(img.width):
                    r = px[x, y]
                    if not r[3]:
                        continue
                    # keep hot (orange/red) pixels, tint the grey steel gold
                    if r[0] - r[2] > 60:
                        continue
                    px[x, y] = ramp(gold, lum(r)) + (r[3],)
            for x in range(0, img.width, 4):
                px[x, 0] = (255, 232, 160, 255)
                px[x, img.height - 1] = (255, 232, 160, 255)
            img.save(BLK / f"compressed_heat_exchanger_{part}{suffix}.png")
    for suffix in ("", "_heated", "_superheated"):
        m = json.loads((ASSETS / f"models/block/heat_exchanger{suffix}.json").read_text())
        m["textures"] = {k: (v.replace("heat_exchanger_", "compressed_heat_exchanger_") if "heat_exchanger_" in v else v) for k, v in m["textures"].items()}
        write(ASSETS / f"models/block/compressed_heat_exchanger{suffix}.json", m)
    bs = json.loads((ASSETS / "blockstates/heat_exchanger.json").read_text())
    for v in bs["variants"].values():
        v["model"] = v["model"].replace("block/heat_exchanger", "block/compressed_heat_exchanger")
    write(ASSETS / f"blockstates/{i}.json", bs)
    write(ASSETS / f"models/item/{i}.json", {"parent": f"{MOD}:block/{i}"})
    write(DATA / f"loot_table/blocks/{i}.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
          "entries": [{"type": "minecraft:item", "name": f"{MOD}:{i}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
          "random_sequence": f"{MOD}:blocks/{i}"})
    write(DATA / f"recipe/crafting/{i}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["BMB", "BEB", "BTB"],
          "key": {"B": {"tag": "createevenmorerecipes:gated/plates/blazesteel"}, "M": {"item": f"{MOD}:thermal_mechanism"},
                  "E": {"item": f"{MOD}:heat_exchanger"}, "T": {"item": "create:fluid_tank"}},
          "result": {"count": 1, "id": f"{MOD}:{i}"}})
    lang[f"block.{MOD}.{i}"] = "Compressed Heat Exchanger"
    lang[f"block.{MOD}.{i}.tooltip.summary"] = "A _Heat Exchanger_ in Blazesteel: a _16,000 mB_ fuel tank that burns _25%%_ less fuel per interval."
    lang[f"block.{MOD}.{i}.tooltip.condition1"] = "Under a boiler or a heat-hungry machine"
    lang[f"block.{MOD}.{i}.tooltip.behaviour1"] = "Gives the same _Heated_ / _Superheated_ heat as a Heat Exchanger, with the same fuels. Byproducts come with the fuel burnt, so it leaves _25%%_ fewer."
    lang[f"{MOD}.info.industry.{i}"] = "The Compressed Heat Exchanger is a Heat Exchanger with a 16,000 mB fuel tank (four times the size) that burns 25%% less fuel per interval, so it serves the same Heated and Superheated demands for a third longer on a tank. Fuels, heat levels and the boiler hook are the same. Crafting: a Heat Exchanger, a Fluid Tank, a Thermal Mechanism and 6 Blazesteel Plates."


def compressed_flare(lang):
    flare_variant(lang, "smart_flare_stack", "Smart Flare Stack", [(14, 24, 40), (50, 100, 170), (150, 214, 255)],
        "A _Flare Stack_ with a reserve valve: an _8,000 mB_ tank that burns only the excess above _1,000 mB_, at _100 mB_ per tick.",
        "Smart Flare Stack burns only what is above 1,000 mB, so the tank always keeps a reserve (for a comparator or a pilot supply). Its comparator reads the fill like a Flare Stack's. A redstone signal still pauses it. Crafting: a Flare Stack, a Comparator, a Redstone Link and 2 Steel Plates.",
        ["SCS", "LFL"], {"S": {"tag": "createevenmorerecipes:gated/plates/steel"}, "C": {"item": "minecraft:comparator"}, "L": {"item": "create:redstone_link"}, "F": {"item": f"{MOD}:flare_stack"}})
    _compressed_flare(lang)


def flare_variant(lang, i, name, ramp_pts, summ, info, pat, keys):
    import shutil
    out_dir = BLK / i
    out_dir.mkdir(parents=True, exist_ok=True)
    for f in sorted((BLK / "flare_stack").glob("*.png")):
        img = Image.open(f).convert("RGBA")
        px = img.load()
        for y in range(img.height):
            for x in range(img.width):
                r = px[x, y]
                if r[3] and r[0] - r[2] <= 60:
                    px[x, y] = ramp(ramp_pts, lum(r)) + (r[3],)
        img.save(out_dir / f.name)
    shutil.copyfile(BLK / "flare_stack/flame.png.mcmeta", out_dir / "flame.png.mcmeta")
    (ASSETS / f"models/block/{i}").mkdir(parents=True, exist_ok=True)
    for state in ("block", "lit"):
        t = (ASSETS / f"models/block/flare_stack/{state}.json").read_text().replace("block/flare_stack", f"block/{i}")
        (ASSETS / f"models/block/{i}/{state}.json").write_text(t)
    write(ASSETS / f"blockstates/{i}.json", {"variants": {"lit=false": {"model": f"{MOD}:block/{i}/block"}, "lit=true": {"model": f"{MOD}:block/{i}/lit"}}})
    write(ASSETS / f"models/item/{i}.json", {"parent": f"{MOD}:block/{i}/block"})
    write(DATA / f"loot_table/blocks/{i}.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
          "entries": [{"type": "minecraft:item", "name": f"{MOD}:{i}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
          "random_sequence": f"{MOD}:blocks/{i}"})
    write(DATA / f"recipe/crafting/{i}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pat, "key": keys,
          "result": {"count": 1, "id": f"{MOD}:{i}"}})
    lang[f"block.{MOD}.{i}"] = name
    lang[f"block.{MOD}.{i}.tooltip.summary"] = summ
    lang[f"block.{MOD}.{i}.tooltip.condition1"] = "Without a redstone signal"
    lang[f"block.{MOD}.{i}.tooltip.behaviour1"] = "Burns flare fuel only while the tank holds more than _1,000 mB_, at _100 mB_ per tick. Fill-only, flare fuels only."
    lang[f"{MOD}.info.industry.{i}"] = info


def _compressed_flare(lang):
    """Compressed Flare Stack: the Flare Stack's models with gold-tinted textures."""
    i = "compressed_flare_stack"
    gold = [(40, 30, 14), (140, 100, 40), (255, 214, 120)]
    for f in sorted((BLK).glob("flare_stack/*.png")) + sorted(BLK.glob("flare_stack*.png")):
        img = Image.open(f).convert("RGBA")
        px = img.load()
        for y in range(img.height):
            for x in range(img.width):
                r = px[x, y]
                if r[3] and r[0] - r[2] <= 60:
                    px[x, y] = ramp(gold, lum(r)) + (r[3],)
        rel = f.relative_to(BLK)
        out = BLK / ("compressed_" + str(rel)) if rel.parent == Path(".") else BLK / "compressed_flare_stack" / rel.name
        out.parent.mkdir(parents=True, exist_ok=True)
        img.save(out)
    import shutil
    shutil.copyfile(BLK / "flare_stack/flame.png.mcmeta", BLK / "compressed_flare_stack/flame.png.mcmeta")
    for state in ("block", "lit"):
        text = (ASSETS / f"models/block/flare_stack/{state}.json").read_text()
        text = text.replace("block/flare_stack", "block/compressed_flare_stack")
        (ASSETS / f"models/block/compressed_flare_stack").mkdir(parents=True, exist_ok=True)
        (ASSETS / f"models/block/compressed_flare_stack/{state}.json").write_text(text)
    write(ASSETS / f"blockstates/{i}.json", {"variants": {"lit=false": {"model": f"{MOD}:block/{i}/block"}, "lit=true": {"model": f"{MOD}:block/{i}/lit"}}})
    write(ASSETS / f"models/item/{i}.json", {"parent": f"{MOD}:block/{i}/block"})
    write(DATA / f"loot_table/blocks/{i}.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
          "entries": [{"type": "minecraft:item", "name": f"{MOD}:{i}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
          "random_sequence": f"{MOD}:blocks/{i}"})
    write(DATA / f"recipe/crafting/{i}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["BMB", "BFB", "BTB"],
          "key": {"B": {"tag": "createevenmorerecipes:gated/plates/blazesteel"}, "M": {"item": f"{MOD}:thermal_mechanism"},
                  "F": {"item": f"{MOD}:flare_stack"}, "T": {"item": "create:fluid_tank"}},
          "result": {"count": 1, "id": f"{MOD}:{i}"}})
    lang[f"block.{MOD}.{i}"] = "Compressed Flare Stack"
    lang[f"block.{MOD}.{i}.tooltip.summary"] = "A _Flare Stack_ in Blazesteel: a _16,000 mB_ tank that burns _250 mB_ every tick."
    lang[f"block.{MOD}.{i}.tooltip.condition1"] = "Without a redstone signal"
    lang[f"block.{MOD}.{i}.tooltip.behaviour1"] = "Destroys _250 mB_ of flare fuel per tick, five times a Flare Stack, so a whole refinery's waste gas never backs up. Fill-only, flare fuels only."
    lang[f"{MOD}.info.industry.{i}"] = "The Compressed Flare Stack is a Flare Stack with a 16,000 mB tank that burns 250 mB every tick (five times as fast) unless it gets a redstone signal. It takes only fluids in the flare fuel tag and nothing can be extracted. Crafting: a Flare Stack, a Fluid Tank, a Thermal Mechanism and 6 Blazesteel Plates."


ADV = [
    ("column_levels", "distillation_pump_around", "Tall Order", "Craft a Pump-Around Segment for your Distillation tower"),
    ("packed_bed", "distillation_packed_bed", "Well Packed", "Craft a Packed Bed Segment"),
    ("reboiler", "distillation_reboiler", "Turn Up the Heat", "Craft a Reboiler Segment"),
    ("heat_pipe", "heat_pipe", "Plumbed In", "Craft a Heat Pipe"),
    ("compressed_exchanger", "compressed_heat_exchanger", "Heat in Bulk", "Craft a Compressed Heat Exchanger"),
    ("compressed_flare", "compressed_flare_stack", "Burn It All", "Craft a Compressed Flare Stack"),
]
ROOT_ITEMS = ["heat_pipe", "heat_manifold", "distillation_controller", "smart_flare_stack", "distillation_side_draw", "distillation_pump_around", "distillation_packed_bed", "distillation_reboiler",
              "compressed_heat_exchanger", "compressed_flare_stack", "cast_iron_pot_still", "cryogenic_trap", "asphalt_paver"]


def advancements(lang):
    adv = DATA / "advancement/industry2"
    write(adv / "root.json", {"display": {"icon": {"id": f"{MOD}:distillation_reboiler"},
          "title": {"translate": f"advancements.{MOD}.industry2.root.title"}, "description": {"translate": f"advancements.{MOD}.industry2.root.description"},
          "frame": "task", "show_toast": True, "announce_to_chat": False, "hidden": False, "background": "minecraft:textures/block/iron_block.png"},
          "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [f"{MOD}:{x}" for x in ROOT_ITEMS]}]}}}})
    lang[f"advancements.{MOD}.industry2.root.title"] = "Heavy Industry"
    lang[f"advancements.{MOD}.industry2.root.description"] = "Scale your refinery, forge and foundry up"
    for key, item, title, desc in ADV:
        write(adv / f"{key}.json", {"parent": f"{MOD}:industry2/root", "display": {"icon": {"id": f"{MOD}:{item}"},
              "title": {"translate": f"advancements.{MOD}.industry2.{key}.title"}, "description": {"translate": f"advancements.{MOD}.industry2.{key}.description"},
              "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
              "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{MOD}:{item}"}]}}}})
        lang[f"advancements.{MOD}.industry2.{key}.title"] = title
        lang[f"advancements.{MOD}.industry2.{key}.description"] = desc


def heat_pipes(lang):
    """Heat Pipe and Heat Manifold: copper-tinted conduits, three heat textures each."""
    copper = [(40, 20, 12), (150, 84, 48), (250, 170, 110)]
    sfx = ("", "_heated", "_superheated")
    for x in sfx:
        img = Image.open(BLK / f"heat_exchanger_side{x}.png").convert("RGBA")
        px = img.load()
        for yy in range(img.height):
            for xx in range(img.width):
                r = px[xx, yy]
                if r[3] and r[0] - r[2] <= 60:
                    px[xx, yy] = ramp(copper, lum(r)) + (r[3],)
        img.save(BLK / f"heat_pipe{x}.png")
    for x in sfx:
        tex = {"all": f"{MOD}:block/heat_pipe{x}", "particle": f"{MOD}:block/heat_pipe{x}"}
        face = {"texture": "#all"}
        faces = {d: face for d in ("north", "south", "east", "west", "up", "down")}
        write(ASSETS / f"models/block/heat_pipe{x}.json", {"textures": tex, "elements": [
            {"from": [4, 0, 4], "to": [12, 16, 4 + 8], "faces": faces},
            {"from": [3, 6, 3], "to": [13, 10, 13], "faces": faces}]})
        write(ASSETS / f"models/block/heat_manifold{x}.json", {"textures": tex, "elements": [
            {"from": [4, 4, 0], "to": [12, 12, 16], "faces": faces},
            {"from": [3, 3, 6], "to": [13, 13, 10], "faces": faces}]})
    pick = {"none": "", "smouldering": "", "fading": "_heated", "kindled": "_heated", "seething": "_superheated"}
    write(ASSETS / "blockstates/heat_pipe.json", {"variants": {f"blaze={k}": {"model": f"{MOD}:block/heat_pipe{v}"} for k, v in pick.items()}})
    write(ASSETS / "blockstates/heat_manifold.json", {"variants": {f"blaze={k},facing={f}": {"model": f"{MOD}:block/heat_manifold{v}", "y": y}
          for k, v in pick.items() for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    for i in ("heat_pipe", "heat_manifold"):
        write(ASSETS / f"models/item/{i}.json", {"parent": f"{MOD}:block/{i}"})
        write(DATA / f"loot_table/blocks/{i}.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
              "entries": [{"type": "minecraft:item", "name": f"{MOD}:{i}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
              "random_sequence": f"{MOD}:blocks/{i}"})
    write(DATA / "recipe/crafting/heat_pipe.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SCS", "CMC", "SCS"],
          "key": {"S": {"tag": "createevenmorerecipes:gated/plates/steel"}, "C": {"item": "minecraft:copper_ingot"}, "M": {"item": f"{MOD}:thermal_mechanism"}},
          "result": {"count": 4, "id": f"{MOD}:heat_pipe"}})
    write(DATA / "recipe/crafting/heat_manifold.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [{"item": f"{MOD}:heat_pipe"}, {"tag": "createevenmorerecipes:gated/plates/steel"}],
          "result": {"count": 1, "id": f"{MOD}:heat_manifold"}})
    lang[f"block.{MOD}.heat_pipe"] = "Heat Pipe"
    lang[f"block.{MOD}.heat_pipe.tooltip.summary"] = "Carries a _Heat Exchanger_'s heat upwards: a machine on top of a pipe stack gets the exchanger's heat."
    lang[f"block.{MOD}.heat_pipe.tooltip.condition1"] = "Stacked on a Heat Exchanger or another pipe"
    lang[f"block.{MOD}.heat_pipe.tooltip.behaviour1"] = "Copies the heat of the block below. The exchanger follows up to _32_ pipes and manifolds to the machine at the end and serves that machine's demand."
    lang[f"block.{MOD}.heat_manifold"] = "Heat Manifold"
    lang[f"block.{MOD}.heat_manifold.tooltip.summary"] = "A _horizontal_ Heat Pipe: heat flows the way it faces."
    lang[f"block.{MOD}.heat_manifold.tooltip.condition1"] = "Placed facing away from a Heat Exchanger or pipe"
    lang[f"block.{MOD}.heat_manifold.tooltip.behaviour1"] = "Takes heat from the block _behind_ it and gives it to the pipe above or the next manifold ahead, so heat can reach a machine in another bay."
    lang[f"{MOD}.info.industry.heat_pipe"] = "The Heat Pipe copies the heat level of the block below it (a Heat Exchanger or another pipe), so a Basin, Autoclave, Distillation Column or other heat-reading machine on top of a pipe stack is heated as if it sat on the exchanger. The exchanger follows a chain of up to 32 pipes and manifolds and burns fuel for the machine at the end. Crafting: 4 Steel Plates, 4 Copper Ingots and a Thermal Mechanism give 4 pipes."
    lang[f"{MOD}.info.industry.heat_manifold"] = "The Heat Manifold is a horizontal Heat Pipe: it faces the way you looked when you placed it and takes heat from the block behind it, so heat can turn a corner but never loop. Put a Heat Pipe above it (or another manifold ahead) to continue the chain. Crafting: a Heat Pipe and a Steel Plate."


def main():
    lang = json.loads(LANG.read_text())
    heat_pipes(lang)
    advancements(lang)
    compressed_flare(lang)
    compressed_exchanger(lang)
    for (i, name, rp, mark, kind, summ, cond, beh, info, pat, keys) in LEVELS:
        short = i.replace("distillation_", "")
        for s in ("side", "cap", "top"):
            make_tex(s, rp, mark, kind, short)
        for shape in ("single", "bottom", "middle", "top"):
            write(ASSETS / f"models/block/{i}/{shape}.json", {
                "parent": f"{MOD}:block/distillation_segment/{shape}",
                "textures": {"particle": f"{MOD}:block/distillation/{short}_side", "side": f"{MOD}:block/distillation/{short}_side",
                             "cap": f"{MOD}:block/distillation/{short}_cap", "top": f"{MOD}:block/distillation/{short}_top"}})
        write(ASSETS / f"blockstates/{i}.json", {"variants": {f"shape={s}": {"model": f"{MOD}:block/{i}/{s}"} for s in ("single", "bottom", "middle", "top")}})
        write(ASSETS / f"models/item/{i}.json", {"parent": f"{MOD}:block/{i}/single"})
        write(DATA / f"loot_table/blocks/{i}.json", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
              "entries": [{"type": "minecraft:item", "name": f"{MOD}:{i}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
              "random_sequence": f"{MOD}:blocks/{i}"})
        write(DATA / f"recipe/crafting/{i}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pat,
              "key": {k: ({"tag": v[1]} if v[0] == "tag" else {"item": v[1]}) for k, v in keys.items()},
              "result": {"count": 1, "id": f"{MOD}:{i}"}})
        lang[f"block.{MOD}.{i}"] = name
        lang[f"block.{MOD}.{i}.tooltip.summary"] = summ
        lang[f"block.{MOD}.{i}.tooltip.condition1"] = cond
        lang[f"block.{MOD}.{i}.tooltip.behaviour1"] = beh
        lang[f"{MOD}.info.industry.{i}"] = info
    LANG.write_text(json.dumps(lang, indent=2) + "\n")
    subprocess.run([sys.executable, str(Path(__file__).resolve().parents[1] / "tag_add.py"), "mineable/pickaxe", "distillation_controller",
                    "distillation_packed_bed", "distillation_pump_around", "distillation_reboiler", "distillation_side_draw"],
                   check=True, stdout=subprocess.DEVNULL)


if __name__ == "__main__":
    main()
