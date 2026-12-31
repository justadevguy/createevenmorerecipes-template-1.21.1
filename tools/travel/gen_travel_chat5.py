#!/usr/bin/env python3
"""Fast Travel chat 5 (launchers): textures, models, blockstates, loot, recipes, tags, advancements and lang of the
two Launch Cannons, Launch Marker, Landing Net, Angled Launch Pad and Updraft Vent. Needs Pillow. Run from the repo root."""

import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
import genlib as g  # noqa: E402
from gen_travel_chat1 import advancement  # noqa: E402

BLOCKS = ["launch_cannon", "compressed_launch_cannon", "launch_marker", "rescue_net", "angled_launch_pad",
          "updraft_vent"]
FACING = {"north": 0, "east": 90, "south": 180, "west": 270}


def lg(name):
    return "%s:block/%s" % (g.MOD, name)


def plate(base, edge, rivet):
    img = Image.new("RGBA", (16, 16), base)
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=edge)
    for x in (2, 13):
        for y in (2, 13):
            d.point((x, y), rivet)
    return img


def textures():
    steel = plate((96, 102, 112, 255), (52, 56, 64, 255), (188, 194, 204, 255))
    dark = plate((66, 62, 82, 255), (34, 30, 46, 255), (214, 172, 84, 255))
    for name, side in (("launch_cannon", steel), ("compressed_launch_cannon", dark)):
        g.save_texture("block/" + name, side)
        mouth = side.copy()
        d = ImageDraw.Draw(mouth)
        d.ellipse([3, 3, 12, 12], fill=(20, 18, 18, 255), outline=(196, 112, 60, 255))
        g.save_texture("block/%s_mouth" % name, mouth)
    for name, ring in (("launch_marker", (206, 62, 52, 255)), ("launch_marker_on", (255, 204, 64, 255))):
        img = plate((214, 214, 208, 255), (90, 90, 88, 255), (90, 90, 88, 255))
        d = ImageDraw.Draw(img)
        d.ellipse([2, 2, 13, 13], outline=ring, width=2)
        d.rectangle([6, 6, 9, 9], fill=ring)
        g.save_texture("block/" + name, img)
    net = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(net)
    for i in range(0, 16, 4):
        d.line([(i, 0), (i, 15)], fill=(206, 190, 152, 255))
        d.line([(0, i), (15, i)], fill=(206, 190, 152, 255))
    d.rectangle([0, 0, 15, 15], outline=(122, 92, 58, 255))
    g.save_texture("block/rescue_net", net)
    pad = plate((118, 122, 130, 255), (60, 62, 70, 255), (200, 204, 212, 255))
    d = ImageDraw.Draw(pad)
    for top in (3, 8):  # two chevrons pointing north, the way the pad throws
        d.line([(4, top + 4), (7, top), (8, top), (11, top + 4)], fill=(240, 188, 52, 255), width=2)
    g.save_texture("block/angled_launch_pad", pad)
    grate = plate((88, 94, 100, 255), (50, 54, 60, 255), (180, 186, 194, 255))
    d = ImageDraw.Draw(grate)
    for y in (4, 7, 10):
        d.rectangle([3, y, 12, y + 1], fill=(24, 26, 30, 255))
    g.save_texture("block/updraft_vent_top", grate)
    g.save_texture("block/updraft_vent", plate((88, 94, 100, 255), (50, 54, 60, 255), (180, 186, 194, 255)))


def cuboid(lo, hi, top="#side", side="#side", bottom="#side"):
    faces = {d: {"texture": side} for d in ("north", "south", "east", "west")}
    faces["up"] = {"texture": top}
    faces["down"] = {"texture": bottom}
    return {"from": lo, "to": hi, "faces": faces}


def model(name, textures_, elements, render=None):
    data = {"parent": "minecraft:block/block", "textures": dict(textures_, particle=textures_["side"]),
            "elements": elements}
    if render:
        data["render_type"] = render
    g.write_json(g.ASSETS / ("models/block/%s.json" % name), data)


def models():
    for name in ("launch_cannon", "compressed_launch_cannon"):
        model(name, {"side": lg(name), "mouth": lg(name + "_mouth")},
              [cuboid([0, 0, 0], [16, 8, 16]), cuboid([3, 8, 3], [13, 16, 13], top="#mouth")])
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {
            "facing=%s,powered=%s" % (f, p): {"model": lg(name), "y": y} if y else {"model": lg(name)}
            for f, y in FACING.items() for p in ("false", "true")}})
    for name in ("launch_marker", "launch_marker_on"):
        model(name, {"side": lg(name)}, [cuboid([0, 0, 0], [16, 3, 16])])
    g.write_json(g.ASSETS / "blockstates/launch_marker.json", {"variants": {
        "powered=false": {"model": lg("launch_marker")}, "powered=true": {"model": lg("launch_marker_on")}}})
    model("rescue_net", {"side": lg("rescue_net")}, [cuboid([0, 4, 0], [16, 5, 16])], "minecraft:cutout")
    g.write_json(g.ASSETS / "blockstates/rescue_net.json", {"variants": {"": {"model": lg("rescue_net")}}})
    model("angled_launch_pad", {"side": lg("angled_launch_pad")}, [cuboid([1, 0, 1], [15, 6, 15])])
    g.write_json(g.ASSETS / "blockstates/angled_launch_pad.json", {"variants": {
        "facing=%s,strength=%d" % (f, s): {"model": lg("angled_launch_pad"), "y": y} if y
        else {"model": lg("angled_launch_pad")} for f, y in FACING.items() for s in (1, 2, 3)}})
    model("updraft_vent", {"side": lg("updraft_vent"), "top": lg("updraft_vent_top")},
          [cuboid([0, 0, 0], [16, 16, 16], top="#top")])
    g.write_json(g.ASSETS / "blockstates/updraft_vent.json", {"variants": {"": {"model": lg("updraft_vent")}}})
    for name in BLOCKS:
        g.block_item(name, lg(name))
        g.loot(name)


def recipes():
    base = "crafting/travel/"
    steel = "#%s:gated/plates/steel" % g.MOD
    mech = "andesite_mechanism"
    g.shaped(base + "launch_cannon", ["P P", "PFP", "PCP"],
             {"P": steel, "F": "fire_mechanism", "C": "create:andesite_casing"}, "launch_cannon")
    g.shaped(base + "compressed_launch_cannon", ["PMP", "PCP", "PFP"],
             {"P": steel, "M": "thermal_mechanism", "C": "launch_cannon", "F": "fire_mechanism"},
             "compressed_launch_cannon")
    g.shapeless(base + "launch_marker", ["#c:plates/iron", "minecraft:redstone_torch", "#minecraft:wool"],
                "launch_marker")
    g.shapeless(base + "rescue_net", ["safety_net", "minecraft:slime_ball"], "rescue_net")
    g.shapeless(base + "angled_launch_pad", [mech, "minecraft:slime_ball", "#c:plates/iron"], "angled_launch_pad")
    g.shapeless(base + "updraft_vent", [mech, "create:andesite_casing", "create:propeller", "minecraft:iron_bars"],
                "updraft_vent")


def lang():
    text = "createevenmorerecipes.launch."
    entries = {
        text + "picked": "Marker picked. R-Click a Launch Cannon to aim it.",
        text + "aimed": "Cannon aimed.",
        text + "cleared": "Cannon target cleared.",
        text + "frame": "The cannon and its marker must be on the same structure.",
        text + "too_far": "That marker is out of range.",
        text + "unpowered": "Turn the cannon's shaft at 16 RPM or more.",
        text + "no_target": "No target. R-Click a Launch Marker, then the cannon.",
        text + "marker_gone": "The target marker is gone.",
        text + "riding": "Get off first.",
        text + "blocked": "Something is in the way of the flight.",
        text + "strength": "Launch strength: %s",
        text + "goggles_target": "Target: %s, %s, %s",
        text + "goggles_no_target": "No target",
        text + "goggles_range": "Range: %s blocks",
    }
    blocks = {
        "launch_cannon": ("Launch Cannon", "Lobs you to a marker.", ("R-Click", "Fly to the target."),
            "Aim it: R-Click a Launch Marker, then the cannon (sneak-click the cannon to clear). With its shaft at 16 RPM "
            "or more (stress 8), R-Click with an empty hand to fly, up to 96 blocks. Faster shafts fly faster, up to "
            "96 RPM. A redstone pulse launches whatever stands on it. The landing is safe; sneak to drop off."),
        "compressed_launch_cannon": ("Compressed Launch Cannon", "A long-range cannon.", ("R-Click", "Fly to the target."),
            "A Launch Cannon with a range of 384 blocks that flies twice as fast (up to 192 RPM, stress 16)."),
        "launch_marker": ("Launch Marker", "A cannon's target.", ("R-Click", "Pick it for a cannon."),
            "Where a Launch Cannon sets its riders down. R-Click it, then the cannon. It gives a short redstone pulse "
            "on every arrival."),
        "rescue_net": ("Rescue Net", "Catches any fall.", ("Fall onto it", "No damage, no bounce."),
            "Falling onto it never hurts, from any height."),
        "angled_launch_pad": ("Angled Launch Pad", "Flings you forward and up.", ("R-Click", "Change the strength."),
            "Step on it to be thrown the way you faced when placing it. R-Click picks strength 1, 2 or 3 (about 6, 14 "
            "or 30 blocks). The landing does no damage. Sneak to walk over it."),
        "updraft_vent": ("Updraft Vent", "A column of rising air.", ("Sneak", "Sink gently."),
            "Turn its shaft from below (stress 4). It lifts players, mobs and items 1 block per 8 RPM, up to 16 blocks, "
            "until a full block is in the way. Nobody in the column takes fall damage."),
    }
    for block, (name, summary, pair, info) in blocks.items():
        key = "block.%s.%s" % (g.MOD, block)
        entries[key] = name
        entries.update(g.tooltip(key, summary, pair))
        entries["createevenmorerecipes.info.travel." + block] = info
    for adv, title, desc in (("launchers", "Human Cannonball", "Make a Launch Cannon"),
                             ("long_shot", "Long Shot", "Make a Compressed Launch Cannon")):
        entries["advancements.%s.kinetic.%s.title" % (g.MOD, adv)] = title
        entries["advancements.%s.kinetic.%s.description" % (g.MOD, adv)] = desc
    g.lang(entries)


def main():
    textures()
    models()
    recipes()
    g.tag("minecraft:block/mineable/pickaxe", [b for b in BLOCKS if b != "rescue_net"])
    advancement("launchers", "ropeways", "launch_cannon", ["launch_cannon"])
    advancement("long_shot", "launchers", "compressed_launch_cannon", ["compressed_launch_cannon"])
    lang()
    print("Wrote the Fast Travel chat 5 assets and data.")


if __name__ == "__main__":
    main()
