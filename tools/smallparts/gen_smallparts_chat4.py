#!/usr/bin/env python3
"""Bits & Bobs chat 4 (Pillow + stdlib): everything of the Riveting Station extras, the seven Compressed twins and the three drives.

Writes (all generated, never hand-edit):
  * item icons + item models of the two riveted components (Riveted Tank Plate, Reinforced Frame),
  * models / blockstates / loot / item models of the seven `compressed_<machine>` twins (the base machine's model with a
    titanium plate), the Worm Drive, the Fastener Deployer and the Screw Jack (the Steel Mechanical Piston's models),
  * the crafting recipes of every chat-4 block (`recipe/crafting/bitsbobs/`),
  * the advancements (`advancement/fabrication/`) and every lang key of chat 4 (through tools/lang_add.py).
The Riveting Station itself is a row of `forms.MACHINES` handled by the older scripts (assets, lang, recipes).
Run order: after gen_smallparts.py. See guide/systems/bitsbobs.md "Chat 4".
"""
import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import forms  # noqa: E402
import gen_smallparts_assets as A  # noqa: E402
import gen_smallparts_extras as X  # noqa: E402

ROOT = HERE.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"
M = MOD
STEEL_RAMP = forms.metal_by_id("steel")["ramp"]
OUTLINE = X.OUTLINE


def write_json(path, data):
    A.write_json(path, data)


def item(name):
    return {"item": name}


def tag(name):
    return {"tag": name}


def gated(form_tag):
    return tag("%s:gated/%s/steel" % (MOD, form_tag))


# ---------------------------------------------------------------- icons
def riveted_tank_plate():
    im = X.new()
    ramp = STEEL_RAMP
    for y in range(3, 13):
        for x in range(1, 15):
            edge = x in (1, 14) or y in (3, 12)
            X.put(im, x, y, OUTLINE if edge else ramp[1] if y > 9 else ramp[2] if y > 5 else ramp[3])
    for x in range(3, 14, 2):                      # rivet heads along the top and bottom edges
        X.put(im, x, 5, ramp[4])
        X.put(im, x, 10, ramp[4])
    for y in (7, 8):                               # and one on each side
        X.put(im, 3, y, ramp[4])
        X.put(im, 12, y, ramp[4])
    return im


def reinforced_frame():
    im = X.new()
    ramp = STEEL_RAMP
    for y in range(1, 15):
        for x in range(1, 15):
            if min(x - 1, 14 - x, y - 1, 14 - y) >= 3:        # the open middle
                continue
            edge = min(x - 1, 14 - x, y - 1, 14 - y) == 0 or min(x - 1, 14 - x, y - 1, 14 - y) == 2
            X.put(im, x, y, OUTLINE if edge else ramp[3] if (x + y) % 5 else ramp[2])
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):         # a nut in every corner
        for dx in (0, 1):
            for dy in (0, 1):
                X.put(im, x - dx + 1, y - dy + 1, ramp[4] if dx == dy == 0 else ramp[1])
    return im


ICONS = {"riveted_tank_plate": riveted_tank_plate, "reinforced_frame": reinforced_frame}


# ---------------------------------------------------------------- models
def loot(block_id):
    return X.self_drop(block_id)


def facing_variants(model):
    """x / y rotations of a model authored pointing UP (the nozzle / worm end on +Y): the same layout vanilla uses for directional blocks."""
    return {"variants": {
        "facing=up": {"model": model}, "facing=down": {"model": model, "x": 180},
        "facing=north": {"model": model, "x": 90}, "facing=south": {"model": model, "x": 90, "y": 180},
        "facing=east": {"model": model, "x": 90, "y": 90}, "facing=west": {"model": model, "x": 90, "y": 270}}}


def ring(name, y1, y2, tex):
    """Four boxes round the 6..10 shaft hole (so nothing is coplanar with the shaft end caps)."""
    return [A.box(name + "_n", (2, y1, 2), (14, y2, 6), tex), A.box(name + "_s", (2, y1, 10), (14, y2, 14), tex),
            A.box(name + "_w", (2, y1, 6), (6, y2, 10), tex), A.box(name + "_e", (10, y1, 6), (14, y2, 10), tex)]


def worm_drive_elements(with_shaft):
    els = [A.box("body", (1, 2, 1), (15, 14, 15), "casing")]
    els += ring("flange_top", 14, 16, "plate") + ring("flange_bottom", 0, 2, "plate")
    els.append(A.box("band", (0, 6, 0), (16, 10, 16), "plate"))
    if with_shaft:
        els.append(A.axis_box("shaft", (6, 0, 6), (10, 16, 10)))
    return els


def deployer_elements():
    return [A.box("body", (1, 1, 1), (15, 11, 15), "casing"), A.box("neck", (4, 11, 4), (12, 13, 12), "plate"),
            A.box("nozzle", (6, 13, 6), (10, 16, 10), "plate"), A.box("hopper_a", (3, 3, 0), (13, 9, 1), "plate"),
            A.box("hopper_b", (3, 3, 15), (13, 9, 16), "plate")]


def block_assets():
    n = 0
    # Compressed twins: the base machine's models with a titanium plate.
    for base in forms.TWIN_BASES:
        tid = "compressed_" + base
        casing, _plate, kind = A.LOOK[base]
        tex = {"casing": casing, "plate": MOD + ":block/titanium_sheet_block", "axis": "create:block/axis",
               "axis_top": "create:block/axis_top", "particle": casing}
        mdir = ASSETS / "models/block/bitsbobs" / tid
        write_json(mdir / "block.json", {"parent": "minecraft:block/block", "textures": tex, "elements": A.body_elements()})
        write_json(mdir / "rotor.json", {"parent": "minecraft:block/block", "textures": tex, "elements": A.rotor_elements(kind)})
        write_json(mdir / "item.json", {"parent": "minecraft:block/block", "textures": tex,
                                         "elements": A.body_elements() + A.rotor_elements(kind),
                                         "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.6, 0.6, 0.6]},
                                                     "fixed": {"scale": [0.5, 0.5, 0.5]}}})
        write_json(ASSETS / "models/item" / (tid + ".json"), {"parent": "%s:block/bitsbobs/%s/item" % (MOD, tid)})
        write_json(ASSETS / "blockstates" / (tid + ".json"), {"variants": {"": {"model": "%s:block/bitsbobs/%s/block" % (MOD, tid)}}})
        write_json(DATA / "loot_table/blocks" / (tid + ".json"), loot(tid))
        n += 1
    # Worm Drive
    wtex = {"casing": MOD + ":block/steel_casing", "plate": MOD + ":block/steel_sheet_block", "axis": "create:block/axis",
            "axis_top": "create:block/axis_top", "particle": MOD + ":block/steel_casing"}
    wdir = ASSETS / "models/block/bitsbobs/worm_drive"
    write_json(wdir / "block.json", {"parent": "minecraft:block/block", "textures": wtex, "elements": worm_drive_elements(False)})
    write_json(wdir / "item.json", {"parent": "minecraft:block/block", "textures": wtex, "elements": worm_drive_elements(True),
                                    "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.6, 0.6, 0.6]},
                                                "fixed": {"scale": [0.5, 0.5, 0.5]}}})
    write_json(ASSETS / "models/item/worm_drive.json", {"parent": MOD + ":block/bitsbobs/worm_drive/item"})
    write_json(ASSETS / "blockstates/worm_drive.json", facing_variants(MOD + ":block/bitsbobs/worm_drive/block"))
    write_json(DATA / "loot_table/blocks/worm_drive.json", loot("worm_drive"))
    # Fastener Deployer
    dtex = {"casing": "create:block/brass_casing", "plate": MOD + ":block/steel_sheet_block", "particle": "create:block/brass_casing"}
    ddir = ASSETS / "models/block/bitsbobs/fastener_deployer"
    write_json(ddir / "block.json", {"parent": "minecraft:block/block", "textures": dtex, "elements": deployer_elements()})
    write_json(ASSETS / "models/item/fastener_deployer.json", {"parent": MOD + ":block/bitsbobs/fastener_deployer/block"})
    write_json(ASSETS / "blockstates/fastener_deployer.json", facing_variants(MOD + ":block/bitsbobs/fastener_deployer/block"))
    write_json(DATA / "loot_table/blocks/fastener_deployer.json", loot("fastener_deployer"))
    # Screw Jack: the Steel Mechanical Piston's blockstate and models (the jack is that piston with other numbers).
    steel = json.loads((ASSETS / "blockstates/steel_mechanical_piston.json").read_text())
    write_json(ASSETS / "blockstates/screw_jack.json", steel)
    write_json(ASSETS / "models/item/screw_jack.json", {"parent": MOD + ":block/steel_mechanical_piston/normal/item"})
    write_json(DATA / "loot_table/blocks/screw_jack.json", loot("screw_jack"))
    return n + 3


def item_assets():
    for rid in forms.RIVETED:
        X.write_bytes(X.ITEM_TEX / (rid["id"] + ".png"), X.png(ICONS[rid["id"]]()))
        X.item_model(rid["id"])
    return len(forms.RIVETED)


# ---------------------------------------------------------------- recipes
def shaped(pattern, key, result, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"id": "%s:%s" % (MOD, result), "count": count}}


def recipes():
    out = {}
    thermal = item(MOD + ":thermal_mechanism")
    out["riveting_station"] = shaped(["PTP", "HCH", "PBP"], {
        "P": gated("plates"), "T": thermal, "H": item(MOD + ":heavy_fastener_pack"), "C": item(MOD + ":steel_casing"),
        "B": item("create:mechanical_press")}, "riveting_station")
    out["worm_drive"] = shaped(["GTG", "SCS", "BHB"], {
        "G": gated("worm_gears"), "T": thermal, "S": gated("plates"), "C": item(MOD + ":steel_casing"),
        "B": gated("thrust_bearings"), "H": item(MOD + ":heavy_drive_pack")}, "worm_drive")
    out["screw_jack"] = shaped(["RFR", "BPB", "RTR"], {
        "R": gated("threaded_rods"), "F": item(MOD + ":reinforced_frame"), "B": gated("roller_bearings"),
        "P": item(MOD + ":steel_mechanical_piston"), "T": thermal}, "screw_jack")
    out["fastener_deployer"] = shaped(["KFK", "MNM", " C "], {
        "K": item(MOD + ":fastener_pack"), "F": item(MOD + ":reinforced_frame"), "M": item("create:precision_mechanism"),
        "N": item(MOD + ":nail_gun"), "C": item("create:brass_casing")}, "fastener_deployer")
    for base in forms.TWIN_BASES:
        out["compressed_" + base] = shaped(["RTR", "SXS", "RHR"], {
            "R": item(MOD + ":riveted_tank_plate"), "T": thermal, "S": item(MOD + ":steel_sheet_block"),
            "X": item("%s:%s" % (MOD, base)), "H": item(MOD + ":heavy_bearing_pack")}, "compressed_" + base)
    return out


# ---------------------------------------------------------------- advancements
def advancement(adv_id, icon, trigger, parent="fabrication/root", frame="task"):
    return {"display": {"icon": {"id": "%s:%s" % (MOD, icon)},
                        "title": {"translate": "advancements.%s.fabrication.%s.title" % (MOD, adv_id)},
                        "description": {"translate": "advancements.%s.fabrication.%s.description" % (MOD, adv_id)},
                        "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
            "parent": "%s:%s" % (MOD, parent), "criteria": trigger[0], "requirements": trigger[1]}


def placed(block):
    return ({"got_it": {"trigger": "minecraft:placed_block", "conditions": {"location": [
        {"condition": "minecraft:block_state_property", "block": "%s:%s" % (MOD, block)}]}}}, [["got_it"]])


def obtained_any(ids):
    criteria = {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "%s:%s" % (MOD, i)}]}}
                for i in ids}
    return criteria, [list(criteria)]


def advancements():
    twins = ["compressed_" + b for b in forms.TWIN_BASES]
    return {
        "worm_drive": advancement("worm_drive", "worm_drive", placed("worm_drive")),
        "screw_jack": advancement("screw_jack", "screw_jack", placed("screw_jack")),
        "fastener_deployer": advancement("fastener_deployer", "fastener_deployer", placed("fastener_deployer")),
        "compressed_bits": advancement("compressed_bits", "compressed_gear_shaper", obtained_any(twins), frame="goal"),
        "riveting_station": advancement("riveting_station", "riveting_station", placed("riveting_station")),
    }


# ---------------------------------------------------------------- lang
BLOCK_TEXT = {
    "worm_drive": dict(
        name="Worm Drive",
        summary="An inline _4:1 reduction_ that can never be turned backwards.",
        cond="When driven at its worm end (the end the arrow points to)",
        beh="Passes the shaft through at _a quarter of the speed_ (4 times the torque). Power arriving at the wheel end _jams_ it and overstresses the network, so a load on the wheel can never run the worm backwards.",
        info="The Worm Drive is a shaft block with a worm at one end (the side it faces) and a wheel at the other. Turn the worm and the wheel end turns 4 times slower in the same direction (2 SU per RPM). It is self-locking: a worm wheel cannot drive its worm, so if the network's power enters through the wheel end the drive jams and the whole network overstresses. Use it to hold a lift or a bearing in place when nothing drives the worm. It is a Steel block and needs a Thermal Mechanism, Steel Worm Gears and Steel Thrust Bearings."),
    "screw_jack": dict(
        name="Screw Jack",
        summary="A _slow, cheap, long_ piston: half the speed, half the stress, four times the poles.",
        cond="When turned and given extension poles, like a Mechanical Piston",
        beh="Moves its contraption at _half_ a Mechanical Piston's speed for _half_ the stress and takes _four times_ Create's extension pole limit. No sticky version.",
        info="The Screw Jack is a Mechanical Piston turned into a lead screw: it takes the same extension poles and piston head and moves a contraption at half the speed of Create's piston (0.5x) for half the stress (0.5x), and reaches four times Create's pole limit (the Steel piston reaches twice). It is built from a Steel Mechanical Piston, a Reinforced Frame, steel threaded rods, roller bearings and a Thermal Mechanism."),
    "fastener_deployer": dict(
        name="Fastener Deployer",
        summary="A contraption tool that _glues_ the wall it sweeps past, paying with nails, rivets or bolts from the contraption's storage.",
        cond="When carried on a moving contraption, nozzle facing _sideways_ at a wall beside the track",
        beh="Each new block in front of its nozzle is glued to the block behind it (a Nail Gun's 1x1x2 box). Fasteners come from the contraption's chests and barrels: two nails, else a rivet, else a bolt.",
        info="The Fastener Deployer is an actor: put it on a contraption with its nozzle pointing out of the face you placed it on, sideways to the way the contraption travels, at a wall or floor it passes. Every time the block in front of its nozzle changes, it glues that block to the block behind it with Super Glue (the same 1x1x2 box as a Nail Gun), taking the cheapest exact payment from the contraption's storage: 2 Iron Nails, else 1 Bronze Rivet, else 1 Steel Bolt (a bolt pays 4 blocks but only 2 are needed, so the rest is lost). Pairs already glued are skipped, and it does nothing without fasteners in storage. Pointed along the way it travels, the contraption would push the wall instead of gluing it. It is a Brass-tier block built from a Nail Gun, a Reinforced Frame, two Precision Mechanisms and two Fastener Packs."),
}
TWIN_TEXT = dict(
    summary="The Compressed version of %s: _twice as fast_, working _16 runs_ at once.",
    cond="When turned from below (_8x the stress_ of the base machine)",
    beh="Same recipes as the base machine, 2x the speed, up to 16 runs per cycle and 12 output slots.",
    info="The Compressed %s makes exactly what the base machine makes: the same recipes, the same filter on top. It runs twice as fast, works up to 16 runs per cycle on a whole stack of stock and has 12 output slots, for 8 times the stress. It is built from the base machine, 4 Riveted Tank Plates, a Thermal Mechanism, 2 Steel Sheet Blocks and a Heavy Bearing Pack.")
ADV = {
    "worm_drive": ("Self-Locking", "Place a Worm Drive. The wheel can never turn the worm"),
    "screw_jack": ("Jack of All Trades", "Place a Screw Jack. Slow, strong and a very long way up"),
    "fastener_deployer": ("Nailed on the Move", "Place a Fastener Deployer on a contraption that builds as it goes"),
    "compressed_bits": ("Twice the Parts", "Obtain a Compressed Bits & Bobs machine: twice as fast, sixteen runs at a time"),
}


def lang():
    kv = []
    for rid in forms.RIVETED:
        kv.append(("item.%s.%s" % (M, rid["id"]), rid["name"]))
    for bid, t in BLOCK_TEXT.items():
        kv += [("block.%s.%s" % (M, bid), t["name"]),
               ("block.%s.%s.tooltip.summary" % (M, bid), t["summary"]),
               ("block.%s.%s.tooltip.condition1" % (M, bid), t["cond"]),
               ("block.%s.%s.tooltip.behaviour1" % (M, bid), t["beh"]),
               ("%s.info.bitsbobs.%s" % (M, bid), t["info"])]
    names = {m["id"]: m["name"] for m in forms.MACHINES}
    for base in forms.TWIN_BASES:
        tid = "compressed_" + base
        kv += [("block.%s.%s" % (M, tid), "Compressed " + names[base]),
               ("block.%s.%s.tooltip.summary" % (M, tid), TWIN_TEXT["summary"] % ("the " + names[base])),
               ("block.%s.%s.tooltip.condition1" % (M, tid), TWIN_TEXT["cond"]),
               ("block.%s.%s.tooltip.behaviour1" % (M, tid), TWIN_TEXT["beh"]),
               ("%s.info.bitsbobs.%s" % (M, tid), TWIN_TEXT["info"] % names[base])]
    for aid, (title, desc) in ADV.items():
        kv += [("advancements.%s.fabrication.%s.title" % (M, aid), title),
               ("advancements.%s.fabrication.%s.description" % (M, aid), desc)]
    kv += [("%s.worm_drive.locked" % M, "Self-locking: power must enter at the worm end"),
           ("%s.worm_drive.jammed" % M, "JAMMED: driven from the wheel end"),
           ("%s.screw_jack.goggles" % M, "Screw Jack: 0.5x speed, 0.5x stress, 4x poles")]
    cmd = [sys.executable, str(ROOT / "tools/lang_add.py")] + ["%s=%s" % (k, v) for k, v in kv]
    out = subprocess.run(cmd, capture_output=True, text=True)
    print(out.stdout.strip().splitlines()[-1] if out.stdout.strip() else out.stderr.strip())
    return out.returncode


def main():
    blocks = block_assets()
    icons = item_assets()
    crafting = recipes()
    for rid, data in crafting.items():
        write_json(DATA / "recipe/crafting/bitsbobs" / (rid + ".json"), data)
    for aid, data in advancements().items():
        write_json(DATA / "advancement/fabrication" / (aid + ".json"), data)
    print("gen_smallparts_chat4: %d block asset sets, %d icons, %d recipes, %d advancements" % (
        blocks, icons, len(crafting), len(advancements())))
    return lang()


if __name__ == "__main__":
    sys.exit(main())
