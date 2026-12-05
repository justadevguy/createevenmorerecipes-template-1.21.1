#!/usr/bin/env python3
"""Writes the block/item models and blockstates of the Kinetic tier's stress storage (stdlib only).

Usage (from the repo root):

    python3 tools/gen_kinetic_storage_models.py

Flywheel Accumulator, Compressed Flywheel Accumulator and Clockwork Spring share one frame: two end plates with a
hole for the shaft and four corner posts. The posts' outward faces carry the charge lamps (texture `#lamp`, lit
segments per blockstate `charge`); the spring's posts are plain casing. The spinning part is a separate partial
(KineticClient): a flywheel (an octagon of two boxes, one turned 45 degrees) or a spring drum, with the shaft
through it, all modelled along Y and turned to the block's axis. The item models put frame and spinning part
together. Every file it writes is overwritten.
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
NS = "createevenmorerecipes"
CHARGES = range(5)

# Blockstate rotations from a Y-up model, as the Kinetic tier's other axis blocks use.
AXIS_ROTATION = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}


def box(frm, to, faces, name=None, rotation=None):
    e = {"from": frm, "to": to, "faces": faces}
    if name:
        e["name"] = name
    if rotation:
        e["rotation"] = rotation
    return e


def plate(y0, y1):
    """An end plate (y0..y1) around a 5x5 hole for the shaft (the shaft is 4x4, so no faces touch it)."""
    parts = [((0, 0), (16, 5.5)), ((0, 10.5), (16, 16)), ((0, 5.5), (5.5, 10.5)), ((10.5, 5.5), (16, 10.5))]
    out = []
    for (x0, z0), (x1, z1) in parts:
        faces = {
            "north": {"uv": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "texture": "#casing"},
            "south": {"uv": [x0, 16 - y1, x1, 16 - y0], "texture": "#casing"},
            "west": {"uv": [z0, 16 - y1, z1, 16 - y0], "texture": "#casing"},
            "east": {"uv": [16 - z1, 16 - y1, 16 - z0, 16 - y0], "texture": "#casing"},
            "up": {"uv": [x0, z0, x1, z1], "texture": "#casing"},
            "down": {"uv": [x0, 16 - z1, x1, 16 - z0], "texture": "#casing"},
        }
        out.append(box([x0, y0, z0], [x1, y1, z1], faces, "Plate"))
    return out


def posts():
    """Corner posts from y 2 to 14; the two faces looking out of the block show the lamp strip."""
    out = []
    for x0, z0 in ((0, 0), (13, 0), (0, 13), (13, 13)):
        outward = {"north" if z0 == 0 else "south", "west" if x0 == 0 else "east"}
        faces = {}
        for face in ("north", "south", "east", "west"):
            faces[face] = {"uv": [0, 2, 3, 14], "texture": "#lamp" if face in outward else "#casing"}
        out.append(box([x0, 2, z0], [x0 + 3, 14, z0 + 3], faces, "Post"))
    return out


def frame_elements():
    return plate(0, 2) + plate(14, 16) + posts()


def shaft():
    side = {"uv": [6, 0, 10, 16], "texture": "#axis"}
    end = {"uv": [6, 6, 10, 10], "texture": "#axis_top"}
    return box([6, 0, 6], [10, 16, 10],
               {"north": side, "south": side, "east": side, "west": side, "up": end, "down": end}, "Shaft")


def octagon(lo, hi, y0, y1, side_tex, side_uv, end_tex, name):
    """Two square boxes, the second turned 45 degrees about Y and a hair thinner so their ends don't z-fight."""
    end_uv = [lo, lo, hi, hi]
    faces = lambda: {f: {"uv": side_uv, "texture": side_tex} for f in ("north", "south", "east", "west")} | {
        "up": {"uv": end_uv, "texture": end_tex}, "down": {"uv": end_uv, "texture": end_tex}}
    return [
        box([lo, y0, lo], [hi, y1, hi], faces(), name),
        box([lo, y0 + 0.02, lo], [hi, y1 - 0.02, hi], faces(), name,
            {"origin": [8, 8, 8], "axis": "y", "angle": 45}),
    ]


def wheel_elements():
    return [shaft()] + octagon(3.5, 12.5, 5, 11, "#rim", [0, 0, 9, 4.5], "#disc", "Flywheel")


def drum_elements():
    return [shaft()] + octagon(4, 12, 3, 13, "#coil", [0, 3, 8, 13], "#end", "Drum")


def tex(path):
    return "%s:block/%s" % (NS, path)


AXIS_TEXTURES = {"axis": "create:block/axis", "axis_top": "create:block/axis_top"}


def write(path, data):
    dest = ASSETS / path
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(json.dumps(data, indent=2) + "\n")
    print("wrote", dest.relative_to(ROOT))


def model_ref(path):
    return "%s:block/%s" % (NS, path)


def main():
    # Shared frame (flywheel_accumulator/frame) and the accumulators' per-charge children.
    write("models/block/flywheel_accumulator/frame.json", {
        "parent": "block/block",
        "textures": {"particle": "#casing"},
        "elements": frame_elements(),
    })
    accumulators = {
        "flywheel_accumulator": {"casing": tex("steel_casing"), "lamp": "flywheel_accumulator_lamp_%d",
                                 "disc": tex("flywheel_accumulator_disc"), "rim": tex("flywheel_accumulator_rim")},
        "compressed_flywheel_accumulator": {"casing": tex("compressed_flywheel_accumulator_casing"),
                                            "lamp": "compressed_flywheel_accumulator_lamp_%d",
                                            "disc": tex("compressed_flywheel_accumulator_disc"),
                                            "rim": tex("compressed_flywheel_accumulator_rim")},
    }
    # The base wheel (the Flywheel Accumulator's); the Compressed one is a child that swaps its textures.
    base = accumulators["flywheel_accumulator"]
    write("models/block/flywheel_accumulator/wheel.json", {
        "parent": "block/block",
        "textures": dict(AXIS_TEXTURES, disc=base["disc"], rim=base["rim"], particle=base["rim"]),
        "elements": wheel_elements(),
    })
    for name, t in accumulators.items():
        for charge in CHARGES:
            write("models/block/%s/charge_%d.json" % (name, charge), {
                "parent": model_ref("flywheel_accumulator/frame"),
                "textures": {"casing": t["casing"], "lamp": tex(t["lamp"] % charge), "particle": t["casing"]},
            })
        if name != "flywheel_accumulator":
            write("models/block/%s/wheel.json" % name, {
                "parent": model_ref("flywheel_accumulator/wheel"),
                "textures": {"disc": t["disc"], "rim": t["rim"], "particle": t["rim"]},
            })
        write("blockstates/%s.json" % name, {"variants": {
            "axis=%s,charge=%d" % (axis, charge): dict({"model": model_ref("%s/charge_%d" % (name, charge))}, **rot)
            for axis, rot in AXIS_ROTATION.items() for charge in CHARGES}})
        write("models/item/%s.json" % name, {
            "parent": "block/block",
            "textures": dict(AXIS_TEXTURES, casing=t["casing"], lamp=tex(t["lamp"] % 2), disc=t["disc"], rim=t["rim"],
                             particle=t["casing"]),
            "elements": frame_elements() + wheel_elements(),
        })

    # Clockwork Spring: the same frame with plain posts, and a coiled drum.
    spring = {"casing": tex("steel_casing"), "lamp": tex("steel_casing")}
    write("models/block/clockwork_spring/frame.json", {
        "parent": model_ref("flywheel_accumulator/frame"),
        "textures": dict(spring, particle=spring["casing"]),
    })
    drum_textures = {"coil": tex("clockwork_spring_coil"), "end": tex("clockwork_spring_end")}
    write("models/block/clockwork_spring/drum.json", {
        "parent": "block/block",
        "textures": dict(AXIS_TEXTURES, particle=drum_textures["coil"], **drum_textures),
        "elements": drum_elements(),
    })
    write("blockstates/clockwork_spring.json", {"variants": {
        "axis=%s,charge=%d" % (axis, charge): dict({"model": model_ref("clockwork_spring/frame")}, **rot)
        for axis, rot in AXIS_ROTATION.items() for charge in CHARGES}})
    write("models/item/clockwork_spring.json", {
        "parent": "block/block",
        "textures": dict(AXIS_TEXTURES, particle=spring["casing"], **spring, **drum_textures),
        "elements": frame_elements() + drum_elements(),
    })

    # Lubricator and Kinetic Monitor: Create's encased shaft with our casing sides.
    opening = tex("steel_casing_opening")
    for name, variants in (("lubricator", {"false": "lubricator_side", "true": "lubricator_side_oiled"}),
                           ("kinetic_monitor", {None: "kinetic_monitor_side"})):
        states = {}
        for value, side in variants.items():
            model = name if value in (None, "false") else name + "_oiled"
            write("models/block/%s.json" % model, {
                "parent": "create:block/encased_shaft/block",
                "textures": {"casing": tex(side), "opening": opening, "particle": tex(side)},
            })
            for axis, rot in AXIS_ROTATION.items():
                key = "axis=%s" % axis if value is None else "axis=%s,oiled=%s" % (axis, value)
                # uvlock keeps the screen and sight glass upright whichever way the shaft runs.
                states[key] = dict({"model": model_ref(model), "uvlock": True}, **rot)
        write("blockstates/%s.json" % name, {"variants": states})
        write("models/item/%s.json" % name, {
            "parent": "create:block/encased_shaft/item",
            "textures": {"casing": tex(list(variants.values())[0]), "opening": opening},
        })


if __name__ == "__main__":
    main()
