#!/usr/bin/env python3
"""Fluid Expansion IV chat 5, tiers: assets, crafting recipes, lang and advancements of the two Compressed gas beds
(Compressed Air Prepurifier, Compressed Noble Gas Adsorber) and the lang of their Supercompressed twins (whose files
tools/supercompressed/gen_supercompressed.py writes). Never hand-edit what it writes; rerun it (idempotent, a rerun leaves
git status clean). Needs Pillow.

It READS the plain beds' blockstate, models and textures (written by gen_fe4_air.py) and writes a gold-framed Compressed copy of
each, like tools/fluids3/gen_fe3_tiers.py. Run order: gen_fe4_air.py, this, then gen_supercompressed.py and gen_ponder_lang.py last.

Usage (from the repo root): python3 tools/fluids4/gen_fe4_tiers.py
Numbers quoted in the lang come from fluids4/air/GasBedBlockEntity (splits, CAPACITY, INTERVAL) and fluids3/Tiered (FACTOR 8, SUPER_FLOW 24,
SUPER_TANKS 32): change them together.
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_fe4_air as air  # noqa: E402  (write_json, criteria, jid)

ROOT = air.ROOT
ASSETS, DATA, MC_TAGS, LANG, MOD = air.ASSETS, air.DATA, air.MC_TAGS, air.LANG, air.MOD
TEX = ASSETS / "textures/block/fluids4"

LIGHT = (0xF2, 0xCC, 0x6A, 255)
DARK = (0x8E, 0x62, 0x18, 255)
RIVET = (0xFF, 0xEE, 0xA0, 255)

# base id, Compressed id, mechanism of the recipe
BEDS = [
    ("air_prepurifier", "compressed_air_prepurifier", "thermal_mechanism"),
    ("noble_gas_adsorber", "compressed_noble_gas_adsorber", "chemical_mechanism"),
]


def frame(src):
    """A gold frame (light top/left, dark bottom/right) and rivets in the corners, only over opaque pixels."""
    img = src.convert("RGBA")
    w, h = img.size
    px, base = img.load(), src.convert("RGBA").load()

    def put(x, y, colour):
        if 0 <= x < w and 0 <= y < h and base[x, y][3] > 0:
            px[x, y] = colour

    for x in range(w):
        put(x, 0, LIGHT)
        put(x, h - 1, DARK)
    for y in range(h):
        put(0, y, LIGHT)
        put(w - 1, y, DARK)
    for x, y in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
        put(x, y, RIVET)
    return img


def assets(base_id, new_id):
    prefix = "%s:block/fluids4/" % MOD
    model = json.loads((ASSETS / "models/block/fluids4" / (base_id + ".json")).read_text())
    for key, ref in model["textures"].items():
        tex = ref.split("/")[-1]
        new_tex = tex.replace(base_id, new_id, 1)
        frame(Image.open(TEX / (tex + ".png"))).save(TEX / (new_tex + ".png"))
        model["textures"][key] = prefix + new_tex
    air.write_json(ASSETS / "models/block/fluids4" / (new_id + ".json"), model)
    air.write_json(ASSETS / "blockstates" / (new_id + ".json"), {"variants": {"": {"model": prefix + new_id}}})
    air.write_json(ASSETS / "models/item" / (new_id + ".json"), {"parent": prefix + new_id})
    air.write_json(DATA / ("loot_table/blocks/%s.json" % new_id), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, new_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    air.write_json(DATA / ("recipe/crafting/fluids4/air/%s.json" % new_id), {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["SMS", " X ", "S S"],
        "key": {"S": {"item": "%s:steel_sheet_block" % MOD}, "M": {"item": "%s:%s" % (MOD, mechanism(base_id))},
                "X": {"item": "%s:%s" % (MOD, base_id)}},
        "result": {"count": 1, "id": "%s:%s" % (MOD, new_id)}})


def mechanism(base_id):
    return next(m for b, _n, m in BEDS if b == base_id)


def pickaxe():
    path = MC_TAGS / "mineable/pickaxe.json"
    doc = json.loads(path.read_text())
    new = ["%s:%s" % (MOD, n) for _b, n, _m in BEDS if "%s:%s" % (MOD, n) not in doc["values"]]
    if new:
        doc["values"] = sorted(doc["values"] + new)  # other generators sort this file
        air.write_json(path, doc)


B = "block.%s." % MOD
K = MOD + "."

LANG_BLOCK = {
    B + "compressed_air_prepurifier": "Compressed Air Prepurifier",
    B + "compressed_air_prepurifier.tooltip.summary": "The _Compressed_ Air Prepurifier: _8x_ the tanks (32,000 mB) and _8x_ the flow. Every second it takes up to _800 mB_ of Compressed Air and gives up to _680 mB Dry Air_ and _40 mB Carbon Dioxide_.",
    B + "compressed_air_prepurifier.tooltip.condition1": "Crafted from the plain bed",
    B + "compressed_air_prepurifier.tooltip.behaviour1": "Compressed machine: a Thermal Mechanism and four Steel Sheet Blocks around it. Works like the plain bed otherwise; it runs fewer batches when the feed or an output tank has room for less.",
    B + "compressed_noble_gas_adsorber": "Compressed Noble Gas Adsorber",
    B + "compressed_noble_gas_adsorber.tooltip.summary": "The _Compressed_ Noble Gas Adsorber: _8x_ the tanks (32,000 mB) and _8x_ the flow. Every second it takes up to _400 mB_ of _Neon-Helium Mix_ (240 Neon + 160 Helium) or _Krypton-Xenon Mix_ (256 Krypton + 144 Xenon).",
    B + "compressed_noble_gas_adsorber.tooltip.condition1": "Crafted from the plain bed",
    B + "compressed_noble_gas_adsorber.tooltip.behaviour1": "Compressed machine: a Chemical Mechanism and four Steel Sheet Blocks around it. Works like the plain bed otherwise; drain both output tanks before you switch mixes.",
    K + "info.fluids4.compressed_gas_beds": (
        "The Compressed twins of the Air Prepurifier and the Noble Gas Adsorber (a plain bed with a mechanism and four Steel Sheet Blocks) have 8x the "
        "tanks (32,000 mB) and do up to 8 batches a second: the Prepurifier 800 mB of Compressed Air into 680 Dry Air and 40 Carbon Dioxide, the "
        "Adsorber 400 mB of a noble gas mix. Their Supercompressed upgrades (Blazesteel) hold 128,000 mB and do up to 24 batches: 2400 mB of "
        "Compressed Air, or 1200 mB of a mix, a second. No rotation or stress needed; the splits are unchanged."),
}

ADV = [
    ("compressed_gas_beds", "noble_gas_adsorber", "own", ["compressed_air_prepurifier", "compressed_noble_gas_adsorber"], "task",
     "Bigger Beds", "Hold a Compressed Air Prepurifier or a Compressed Noble Gas Adsorber"),
    ("supercompressed_gas_beds", "compressed_gas_beds", "own", ["supercompressed_air_prepurifier", "supercompressed_noble_gas_adsorber"], "goal",
     "Industrial-Scale Air", "Hold a Supercompressed Air Prepurifier or a Supercompressed Noble Gas Adsorber"),
]


def advancements():
    out = DATA / "advancement/fluids4"
    for adv_id, parent, kind, items, frame_kind, title, desc in ADV:
        crit = air.criteria(kind, items)
        data = {"display": {"icon": {"id": air.jid(items[0])},
                            "title": {"translate": "advancements.%s.fluids4.%s.title" % (MOD, adv_id)},
                            "description": {"translate": "advancements.%s.fluids4.%s.description" % (MOD, adv_id)},
                            "frame": frame_kind, "show_toast": True, "announce_to_chat": True, "hidden": False},
                "criteria": crit, "requirements": [list(crit)], "parent": "%s:fluids4/%s" % (MOD, parent)}
        air.write_json(out / ("%s.json" % adv_id), data)
        LANG_BLOCK["advancements.%s.fluids4.%s.title" % (MOD, adv_id)] = title
        LANG_BLOCK["advancements.%s.fluids4.%s.description" % (MOD, adv_id)] = desc


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    data.update(LANG_BLOCK)
    LANG.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


if __name__ == "__main__":
    for base, new, _m in BEDS:
        assets(base, new)
    pickaxe()
    advancements()
    lang()
    print("fluid expansion IV tiers: ok (%d Compressed beds)" % len(BEDS))
