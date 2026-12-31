#!/usr/bin/env python3
"""Deterministic asset, texture, blockstate, model, loot table, tag, and lang generator for Traps & Fortifications."""
import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "createevenmorerecipes"
DATA = RES / "data" / "createevenmorerecipes"
MINECRAFT_DATA = RES / "data" / "minecraft"

TIERS = [
    ("iron", "Iron", (140, 145, 152), (205, 210, 218), (90, 95, 102)),
    ("galvanized_iron", "Galvanized Iron", (155, 168, 175), (218, 228, 232), (105, 118, 125)),
    ("bronze", "Bronze", (140, 82, 32), (214, 148, 90), (88, 48, 16)),
    ("cast_iron", "Cast Iron", (55, 58, 62), (110, 114, 122), (30, 31, 34)),
    ("steel", "Steel", (68, 74, 84), (140, 152, 168), (38, 42, 48)),
    ("titanium", "Titanium", (168, 178, 194), (228, 234, 242), (112, 120, 134)),
    ("blazesteel", "Blazesteel", (98, 28, 24), (225, 105, 42), (46, 12, 14)),
    ("cryosteel", "Cryosteel", (88, 138, 168), (196, 238, 252), (34, 62, 84)),
]
TIER_MAP = {t[0]: t for t in TIERS}

ALL_7 = [t[0] for t in TIERS]
CHEM_TIERS = ["bronze", "cast_iron", "steel", "titanium", "blazesteel", "cryosteel"]
CLUSTER_TIERS = ["steel", "titanium", "blazesteel", "cryosteel"]
ELEC_TIERS = ["bronze", "steel", "titanium", "blazesteel", "cryosteel"]
CATAPULT_TIERS = ["iron", "bronze", "steel"]
GRINDER_TIERS = ["iron", "bronze", "steel", "blazesteel", "cryosteel"]
CLAYMORE_TIERS = ["steel", "titanium", "blazesteel", "cryosteel"]
TRIPWIRE_TIERS = ["iron", "steel"]
SPRAYER_TIERS = ["bronze", "steel", "titanium"]
HEDGEHOG_TIERS = ["cast_iron", "steel", "titanium"]
EMBRASURE_TIERS = ["cast_iron", "steel", "titanium"]

TEX_BLK = ASSETS / "textures" / "block" / "traps"
TEX_ITM = ASSETS / "textures" / "item" / "traps"
MOD_BLK = ASSETS / "models" / "block" / "traps"
MOD_ITM = ASSETS / "models" / "item"
BLKSTATES = ASSETS / "blockstates"
LOOT = DATA / "loot_table" / "blocks"

for d in (TEX_BLK, TEX_ITM, MOD_BLK, MOD_ITM, BLKSTATES, LOOT):
    d.mkdir(parents=True, exist_ok=True)


def write_json(path: Path, obj: dict):
    path.write_text(json.dumps(obj, indent=2) + "\n")


def save_tex(path: Path, img: Image.Image):
    img.save(path, format="PNG")


def make_spike_tex(tier_id: str, compressed: bool):
    _, _, base, hi, dark = TIER_MAP[tier_id]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # Base plate at bottom
    d.rectangle([0, 13, 15, 15], fill=dark + (255,))
    d.rectangle([1, 13, 14, 14], fill=base + (255,))
    # 3 sharp spikes
    cols = [2, 7, 12] if not compressed else [1, 4, 7, 10, 13]
    for cx in cols:
        top_y = 2 if compressed else 4
        d.polygon([(cx - 1, 13), (cx, top_y), (cx + 1, 13)], fill=base + (255,))
        d.line([(cx, top_y), (cx, 12)], fill=hi + (255,))
    save_tex(TEX_BLK / f"{'compressed_' if compressed else ''}{tier_id}_spikes.png", img)


def make_block_plate_tex(name: str, base, hi, dark, accent=None):
    img = Image.new("RGBA", (16, 16), base + (255,))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=dark + (255,))
    d.rectangle([1, 1, 14, 14], outline=hi + (255,))
    if accent:
        d.rectangle([5, 5, 10, 10], fill=accent + (255,))
    save_tex(TEX_BLK / f"{name}.png", img)


def make_wire_tex(name: str, base, hi, dark, electrified=False, concertina=False):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for y in ([3, 8, 13] if concertina else [4, 11]):
        d.line([(0, y), (15, y)], fill=dark + (255,), width=1)
        d.line([(0, y - 1), (15, y - 1)], fill=base + (255,), width=1)
        for x in (2, 7, 12):
            d.point((x, y - 2), fill=hi + (255,))
            d.point((x + 1, y + 1), fill=hi + (255,))
    if concertina:
        d.arc([1, 1, 14, 14], 0, 360, fill=hi + (255,))
    if electrified:
        for x in (4, 11):
            d.rectangle([x, 6, x + 1, 9], fill=(70, 210, 255, 255))
    save_tex(TEX_BLK / f"{name}.png", img)


def make_tool_tex(name: str, base, hi, dark, kind: str):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    if kind == "cutters":
        d.line([(3, 13), (8, 7)], fill=(180, 40, 40, 255), width=2)
        d.line([(12, 13), (7, 7)], fill=(180, 40, 40, 255), width=2)
        d.line([(7, 7), (5, 2)], fill=hi + (255,), width=2)
        d.line([(8, 7), (10, 2)], fill=base + (255,), width=2)
    elif kind == "detector":
        d.ellipse([3, 10, 12, 14], fill=base + (255,), outline=dark + (255,))
        d.line([(7, 11), (11, 3)], fill=hi + (255,), width=2)
        d.rectangle([10, 2, 13, 4], fill=(220, 60, 50, 255))
    elif kind == "module":
        d.rectangle([3, 3, 12, 12], fill=base + (255,), outline=dark + (255,))
        d.rectangle([5, 5, 10, 10], fill=(80, 220, 200, 255))
    save_tex(TEX_ITM / f"{name}.png", img)


def make_loot(name: str):
    write_json(LOOT / f"{name}.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "entries": [{"type": "minecraft:item", "name": f"createevenmorerecipes:{name}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    })


def make_cube_model(name: str, tex: str, cutout: bool = False):
    obj = {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"createevenmorerecipes:block/traps/{tex}"},
    }
    if cutout:
        obj["render_type"] = "minecraft:cutout"
    write_json(MOD_BLK / f"{name}.json", obj)


def make_cross_model(name: str, tex: str):
    write_json(MOD_BLK / f"{name}.json", {
        "parent": "minecraft:block/cross",
        "render_type": "minecraft:cutout",
        "textures": {"cross": f"createevenmorerecipes:block/traps/{tex}"},
    })


def make_plate_model(name: str, tex: str, height: int = 2):
    write_json(MOD_BLK / f"{name}.json", {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {
            "all": f"createevenmorerecipes:block/traps/{tex}",
            "particle": f"createevenmorerecipes:block/traps/{tex}",
        },
        "elements": [{
            "from": [3, 0, 3],
            "to": [13, height, 13],
            "faces": {
                "up": {"texture": "#all"},
                "down": {"texture": "#all"},
                "north": {"texture": "#all"},
                "south": {"texture": "#all"},
                "east": {"texture": "#all"},
                "west": {"texture": "#all"},
            },
        }],
    })


def make_item_block_model(name: str, block_model: str = None):
    bm = block_model or name
    write_json(MOD_ITM / f"{name}.json", {
        "parent": f"createevenmorerecipes:block/traps/{bm}",
    })


def make_item_generated_model(name: str):
    write_json(MOD_ITM / f"{name}.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"createevenmorerecipes:item/traps/{name}"},
    })


def make_simple_bs(name: str, model_name: str = None):
    m = f"createevenmorerecipes:block/traps/{model_name or name}"
    write_json(BLKSTATES / f"{name}.json", {"variants": {"": {"model": m}}})


def make_horiz_bs(name: str, model_name: str = None):
    m = f"createevenmorerecipes:block/traps/{model_name or name}"
    write_json(BLKSTATES / f"{name}.json", {
        "variants": {
            "facing=north": {"model": m},
            "facing=east": {"model": m, "y": 90},
            "facing=south": {"model": m, "y": 180},
            "facing=west": {"model": m, "y": 270},
        }
    })


def make_directional_bs(name: str, model_name: str = None):
    m = f"createevenmorerecipes:block/traps/{model_name or name}"
    write_json(BLKSTATES / f"{name}.json", {
        "variants": {
            "facing=up": {"model": m},
            "facing=down": {"model": m, "x": 180},
            "facing=north": {"model": m, "x": 90},
            "facing=south": {"model": m, "x": 90, "y": 180},
            "facing=east": {"model": m, "x": 90, "y": 90},
            "facing=west": {"model": m, "x": 90, "y": 270},
        }
    })


def make_bool_bs(name: str, prop: str, model_false: str, model_true: str):
    write_json(BLKSTATES / f"{name}.json", {
        "variants": {
            f"{prop}=false": {"model": f"createevenmorerecipes:block/traps/{model_false}"},
            f"{prop}=true": {"model": f"createevenmorerecipes:block/traps/{model_true}"},
        }
    })


def make_horiz_bool_bs(name: str, prop: str, model_false: str, model_true: str):
    variants = {}
    for val, mod in [("false", model_false), ("true", model_true)]:
        m = f"createevenmorerecipes:block/traps/{mod}"
        for facing, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
            entry = {"model": m}
            if y:
                entry["y"] = y
            variants[f"facing={facing},{prop}={val}"] = entry
    write_json(BLKSTATES / f"{name}.json", {"variants": variants})


def main():
    pickaxe_blocks = []
    shovel_blocks = []
    lang = {}

    def add_block_lang(bid: str, title: str, summary: str):
        lang[f"block.createevenmorerecipes.{bid}"] = title
        lang[f"block.createevenmorerecipes.{bid}.tooltip.summary"] = summary

    # 1. Spikes & Compressed Spikes (7 tiers)
    for tid in ALL_7:
        _, tname, base, hi, dark = TIER_MAP[tid]
        for comp in (False, True):
            prefix = "compressed_" if comp else ""
            bid = f"{prefix}{tid}_spikes"
            make_spike_tex(tid, comp)
            make_cross_model(bid, bid)
            make_directional_bs(bid)
            make_item_block_model(bid)
            make_loot(bid)
            pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
            add_block_lang(bid,
                           f"{'Compressed ' if comp else ''}{tname} Spikes",
                           f"Deals scaled {tname} contact damage. Right-click with a Wrench to cycle targeting mode.")

    # 2. Retractable Spikes (7 tiers)
    for tid in ALL_7:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_retractable_spikes"
        make_block_plate_tex(f"{bid}_idle", base, hi, dark)
        make_block_plate_tex(f"{bid}_active", base, hi, dark, accent=(200, 50, 50))
        make_cube_model(f"{bid}_idle", f"{bid}_idle")
        make_cube_model(f"{bid}_active", f"{bid}_active")
        make_bool_bs(bid, "extended", f"{bid}_idle", f"{bid}_active")
        make_item_block_model(bid, f"{bid}_idle")
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Retractable Spikes",
                       "Extends when stepped on or powered by Redstone.")

    # 3. Landmines (7 tiers)
    for tid in ALL_7:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_landmine"
        make_block_plate_tex(f"{bid}_armed", base, hi, dark, accent=(210, 55, 45))
        make_block_plate_tex(f"{bid}_disarmed", base, hi, dark)
        make_plate_model(f"{bid}_armed", f"{bid}_armed", 2)
        make_plate_model(f"{bid}_disarmed", f"{bid}_disarmed", 2)
        make_bool_bs(bid, "armed", f"{bid}_disarmed", f"{bid}_armed")
        make_item_block_model(bid, f"{bid}_armed")
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Landmine",
                       "Explodes when triggered by non-whitelisted entities. Re-arm with Gunpowder; disarm with Wire Cutters.")

    # 4. Chemical Landmines
    for tid in CHEM_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_chemical_landmine"
        make_block_plate_tex(f"{bid}_armed", base, hi, dark, accent=(80, 210, 90))
        make_block_plate_tex(f"{bid}_disarmed", base, hi, dark)
        make_plate_model(f"{bid}_armed", f"{bid}_armed", 3)
        make_plate_model(f"{bid}_disarmed", f"{bid}_disarmed", 3)
        make_bool_bs(bid, "armed", f"{bid}_disarmed", f"{bid}_armed")
        make_item_block_model(bid, f"{bid}_armed")
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Chemical Landmine",
                       "Holds 1000 mB of fluid and releases an area-denial cloud on detonation.")

    # 5. Cluster Landmines
    for tid in CLUSTER_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"compressed_{tid}_cluster_mine"
        make_block_plate_tex(f"{bid}_armed", base, hi, dark, accent=(235, 160, 40))
        make_block_plate_tex(f"{bid}_disarmed", base, hi, dark)
        make_plate_model(f"{bid}_armed", f"{bid}_armed", 3)
        make_plate_model(f"{bid}_disarmed", f"{bid}_disarmed", 3)
        make_bool_bs(bid, "armed", f"{bid}_disarmed", f"{bid}_armed")
        make_item_block_model(bid, f"{bid}_armed")
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"Compressed {tname} Cluster Mine",
                       "Detonates and scatters secondary sub-munitions around the blast.")

    # 6. Barbed Wire, Electrified Wire, Concertina Wire
    for tid in ALL_7:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_barbed_wire"
        make_wire_tex(bid, base, hi, dark)
        make_cross_model(bid, bid)
        make_simple_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Barbed Wire",
                       "Slows and cuts entities passing through. Harvest safely with Wire Cutters.")

        cbid = f"{tid}_concertina_wire"
        make_wire_tex(cbid, base, hi, dark, concertina=True)
        make_cross_model(cbid, cbid)
        make_simple_bs(cbid)
        make_item_block_model(cbid)
        make_loot(cbid)
        pickaxe_blocks.append(f"createevenmorerecipes:{cbid}")
        add_block_lang(cbid, f"{tname} Concertina Wire",
                       "Tall double-coil wire that blocks jumping and inflicts heavy bleed.")

    for tid in ELEC_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_electrified_wire"
        make_wire_tex(bid, base, hi, dark, electrified=True)
        make_cross_model(bid, bid)
        make_simple_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Electrified Wire",
                       "Deals bonus shock damage and stun when powered by Redstone.")

    # 7. Bear Traps (7 tiers)
    for tid in ALL_7:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_bear_trap"
        make_block_plate_tex(f"{bid}_armed", base, hi, dark, accent=(190, 40, 40))
        make_block_plate_tex(f"{bid}_sprung", base, hi, dark)
        make_plate_model(f"{bid}_armed", f"{bid}_armed", 3)
        make_plate_model(f"{bid}_sprung", f"{bid}_sprung", 2)
        make_bool_bs(bid, "armed", f"{bid}_sprung", f"{bid}_armed")
        make_item_block_model(bid, f"{bid}_armed")
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Bear Trap",
                       "Roots and bleeds targets on contact. Right-click to re-arm.")

    # 8. Pitfall Trapdoors (7 tiers)
    for tid in ALL_7:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_pitfall_trapdoor"
        make_block_plate_tex(bid, base, hi, dark)
        write_json(MOD_BLK / f"{bid}_closed.json", {
            "parent": "minecraft:block/template_trapdoor_top",
            "textures": {"texture": f"createevenmorerecipes:block/traps/{bid}"},
        })
        write_json(MOD_BLK / f"{bid}_open.json", {
            "parent": "minecraft:block/template_trapdoor_open",
            "textures": {"texture": f"createevenmorerecipes:block/traps/{bid}"},
        })
        make_bool_bs(bid, "open", f"{bid}_closed", f"{bid}_open")
        make_item_block_model(bid, f"{bid}_closed")
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Pitfall Trapdoor",
                       "Snaps open under non-whitelisted entities and auto-closes after 2 seconds.")

    # 9. Kinetic Traps (Catapult Pad, Spinning Grinder)
    for tid in CATAPULT_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_catapult_pad"
        make_block_plate_tex(bid, base, hi, dark, accent=(220, 175, 45))
        make_plate_model(bid, bid, 8)
        make_horiz_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Catapult Pad",
                       "SU-powered launcher that flings non-whitelisted entities forward.")

    for tid in GRINDER_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_spinning_grinder"
        make_block_plate_tex(bid, base, hi, dark, accent=(200, 60, 60))
        make_cube_model(bid, bid)
        make_horiz_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Spinning Grinder",
                       "SU-powered shredding drum that damages entities on contact.")

    # 10. Claymores, Tripwire Posts, Fluid Sprayers
    for tid in CLAYMORE_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_claymore_mine"
        make_block_plate_tex(f"{bid}_armed", base, hi, dark, accent=(220, 40, 40))
        make_block_plate_tex(f"{bid}_disarmed", base, hi, dark)
        make_plate_model(f"{bid}_armed", f"{bid}_armed", 8)
        make_plate_model(f"{bid}_disarmed", f"{bid}_disarmed", 8)
        make_horiz_bool_bs(bid, "armed", f"{bid}_disarmed", f"{bid}_armed")
        make_item_block_model(bid, f"{bid}_armed")
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Claymore Mine",
                       "Scans a 6-block forward cone and blasts directional shrapnel.")

    for tid in TRIPWIRE_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_tripwire_post"
        make_block_plate_tex(bid, base, hi, dark, accent=(60, 210, 60))
        make_plate_model(bid, bid, 14)
        make_horiz_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Tripwire Post",
                       "Emits a Redstone signal when a non-whitelisted entity crosses its 12-block beam.")

    for tid in SPRAYER_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_fluid_sprayer_trap"
        make_block_plate_tex(bid, base, hi, dark, accent=(60, 140, 220))
        make_cube_model(bid, bid)
        make_horiz_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Fluid Sprayer Trap",
                       "Sprays stored fluid in a 5-block cone while powered by Redstone.")

    # 11. Fortifications & Mine Sweeper
    for tid in HEDGEHOG_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_czech_hedgehog"
        make_wire_tex(bid, base, hi, dark, concertina=True)
        make_cross_model(bid, bid)
        make_simple_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Czech Hedgehog",
                       "Blast-resistant barricade that blocks movement and damages hostile mobs.")

    for tid in EMBRASURE_TIERS:
        _, tname, base, hi, dark = TIER_MAP[tid]
        bid = f"{tid}_embrasure"
        make_block_plate_tex(bid, base, hi, dark)
        make_cube_model(bid, bid, cutout=True)
        make_horiz_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        pickaxe_blocks.append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, f"{tname} Embrasure",
                       "Slitted fortification wall allowing projectiles through while blocking mobs.")

    for bid, title, colors, full, is_shovel in [
        ("sandbag_barrier", "Sandbag Barrier", ((185, 165, 120), (210, 190, 145), (140, 120, 85)), False, True),
        ("galvanized_hesco_barrier", "Galvanized Hesco Barrier", ((155, 168, 175), (218, 228, 232), (105, 118, 125)), True, False),
        ("steel_hesco_barrier", "Steel Hesco Barrier", ((68, 74, 84), (140, 152, 168), (38, 42, 48)), True, False),
    ]:
        make_block_plate_tex(bid, *colors)
        make_plate_model(bid, bid, 16 if full else 12)
        make_horiz_bs(bid)
        make_item_block_model(bid)
        make_loot(bid)
        (shovel_blocks if is_shovel else pickaxe_blocks).append(f"createevenmorerecipes:{bid}")
        add_block_lang(bid, title, "Blast-resistant directional fortification cover.")

    make_block_plate_tex("mine_sweeper", (68, 74, 84), (140, 152, 168), (38, 42, 48), accent=(235, 195, 45))
    make_plate_model("mine_sweeper", "mine_sweeper", 10)
    make_simple_bs("mine_sweeper")
    make_item_block_model("mine_sweeper")
    make_loot("mine_sweeper")
    pickaxe_blocks.append("createevenmorerecipes:mine_sweeper")
    add_block_lang("mine_sweeper", "Contraption Mine Sweeper",
                   "Mount on a Create contraption to safely disarm mines ahead of it.")

    # 12. Tools & Upgrades
    tools = [
        ("executioner_module", "Executioner Module", "module", "iron"),
        ("iron_wire_cutters", "Iron Wire Cutters", "cutters", "iron"),
        ("steel_wire_cutters", "Steel Wire Cutters", "cutters", "steel"),
        ("titanium_wire_cutters", "Titanium Wire Cutters", "cutters", "titanium"),
        ("bronze_mine_detector", "Bronze Mine Detector", "detector", "bronze"),
        ("steel_mine_detector", "Steel Mine Detector", "detector", "steel"),
    ]
    for iid, title, kind, tid in tools:
        _, _, base, hi, dark = TIER_MAP[tid]
        make_tool_tex(iid, base, hi, dark, kind)
        make_item_generated_model(iid)
        lang[f"item.createevenmorerecipes.{iid}"] = title

    # UI, JEI, & Advancements lang
    lang.update({
        "item.createevenmorerecipes.executioner_module.desc": "Install on a trap to grant player-kill loot and XP drops.",
        "createevenmorerecipes.traps.mode.hostiles_only": "Trap Mode: Hostiles Only",
        "createevenmorerecipes.traps.mode.non_allies": "Trap Mode: Non-Allies",
        "createevenmorerecipes.traps.mode.everyone": "Trap Mode: Everyone",
        "createevenmorerecipes.traps.executioner_installed": "Executioner Module installed!",
        "createevenmorerecipes.traps.executioner_redundant": "Blazesteel and Cryosteel traps already grant player-kill loot & XP.",
        "createevenmorerecipes.traps.disarmed": "Trap disarmed.",
        "createevenmorerecipes.traps.rearmed": "Trap re-armed.",
        "createevenmorerecipes.traps.detector.found": "Detected %s armed trap(s) nearby!",
        "createevenmorerecipes.traps.detector.clear": "No armed traps detected nearby.",
        "createevenmorerecipes.info.traps.executioner_module": "Right-click any Spike, Bear Trap, or Spinning Grinder to enable player-kill loot and XP drops.",
        "createevenmorerecipes.info.traps.wire_cutters": "Safely harvests Barbed/Concertina Wire and disarms Landmines, Claymores, and Bear Traps without triggering them.",
        "createevenmorerecipes.info.traps.mine_detector": "Right-click to ping and highlight nearby armed mines and tripwires.",
        "createevenmorerecipes.info.traps.mine_sweeper": "Contraption-mounted attachment that disarms mines it passes over.",
        "createevenmorerecipes.info.traps.spikes": "Directional spikes across all 8 metal tiers. Cycle targeting mode with a Wrench.",
        "createevenmorerecipes.info.traps.cryosteel": "Cryosteel traps (grade 9): 19 spike damage, 7 block mines for 31, 140 tick bear trap, wire 7.5, blast resistance 80. They do not ignite: every hit freezes the target (powder-snow frostbite) and slows it (Slowness II, 5 s). Like Blazesteel they grant player-kill loot and XP. Cluster mines throw 8 bomblets.",
        "createevenmorerecipes.info.traps.landmines": "Pressure-triggered mines. Re-arm with Gunpowder or a Deployer.",
        "createevenmorerecipes.info.traps.chemical_landmines": "Fill with 1000 mB of Fluid Expansion fluids to release area-denial clouds on detonation.",
        "createevenmorerecipes.info.traps.barbed_wire": "Slows and cuts entities. Higher tiers resist explosions.",
        "createevenmorerecipes.info.traps.bear_traps": "Roots and bleeds targets on contact. Re-arm with an empty hand.",
        "createevenmorerecipes.info.traps.catapult_pad": "SU-powered pad that launches entities forward at speed.",
        "createevenmorerecipes.info.traps.spinning_grinder": "SU-powered shredding drum that deals continuous contact damage.",
        "createevenmorerecipes.info.traps.claymore": "Directional shrapnel mine scanning a 6-block forward cone.",
        "createevenmorerecipes.info.traps.fluid_sprayer": "Sprays stored fluid in a 5-block cone when powered by Redstone.",
        "advancements.createevenmorerecipes.traps.root.title": "Perimeter Defense",
        "advancements.createevenmorerecipes.traps.root.description": "Craft your first metal trap or fortification.",
        "advancements.createevenmorerecipes.traps.blazesteel.title": "Hellfire Perimeter",
        "advancements.createevenmorerecipes.traps.blazesteel.description": "Craft a Blazesteel-tier trap.",
        "advancements.createevenmorerecipes.traps.cryosteel.title": "Absolute Zero Perimeter",
        "advancements.createevenmorerecipes.traps.cryosteel.description": "Craft a Cryosteel-tier trap: it freezes and slows what it hits.",
    })

    # Merge mineable tags
    for tag_path, additions in [
        (MINECRAFT_DATA / "tags" / "block" / "mineable" / "pickaxe.json", pickaxe_blocks),
        (MINECRAFT_DATA / "tags" / "block" / "mineable" / "shovel.json", shovel_blocks),
    ]:
        data = json.loads(tag_path.read_text()) if tag_path.exists() else {"replace": False, "values": []}
        existing = set(data["values"])
        for a in additions:
            if a not in existing:
                data["values"].append(a)
                existing.add(a)
        write_json(tag_path, data)

    # Merge en_us.json
    lang_path = ASSETS / "lang" / "en_us.json"
    en_us = json.loads(lang_path.read_text())
    en_us.update(lang)
    write_json(lang_path, en_us)
    print(f"Generated assets for {len(pickaxe_blocks) + len(shovel_blocks)} blocks and {len(tools)} tools.")


if __name__ == "__main__":
    main()
