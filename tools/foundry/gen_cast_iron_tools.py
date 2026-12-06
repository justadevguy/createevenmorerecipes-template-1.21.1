#!/usr/bin/env python3
"""Generates the Foundry update's F9c textures and models: the Cast Iron Dies, Hob and Mesh, in graphite.

Usage (from the repo root, needs Pillow):

    python3 tools/foundry/gen_cast_iron_tools.py

Reuses the drawing code of the tools it extends (their shapes, one graphite ramp #1E1F22 > #3B3D42 > #55585E > #7A7E86):
  - item/cast_iron_{plate,frame,shell,rail}_die.png + models: the four die designs of
    tools/fabrication/gen_stamping_press.py, shaded through a graphite ramp with a faint tint per family;
  - item/cast_iron_hob.png + handheld model: the hob design of tools/fabrication/gen_gear_hobber.py in graphite;
  - item/cast_iron_mesh.png + model: the mesh icon of tools/workshop/gen_sifter.py in graphite;
  - block/kinetic_sifter/mesh_cast_iron.png (the woven tray) + models/block/kinetic_sifter/tray_cast_iron.json: the
    partial SifterClient draws for the fitted Cast Iron Mesh (plain 4 px weave, between Bronze's plain and Steel's tight).
The recipes, tags and lang are hand-written. A rerun is deterministic and leaves git status clean.
"""

import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parent.parent
for sub in ("workshop", "fabrication"):
    sys.path.insert(0, str(TOOLS / sub))

import gen_gear_hobber  # noqa: E402
import gen_sifter  # noqa: E402
import gen_stamping_press  # noqa: E402
from workshop_common import MOD, recolour, save_texture, write_model  # noqa: E402

GRAPHITE = [(0.0, (0x1E, 0x1F, 0x22)), (1 / 3, (0x3B, 0x3D, 0x42)), (2 / 3, (0x55, 0x58, 0x5E)), (1.0, (0x7A, 0x7E, 0x86))]
# A faint tint per die family (added to the graphite ramp) so the four dies still read apart in a hotbar.
FAMILY_TINT = {"plate": (0, 1, 5), "frame": (4, 1, 0), "shell": (0, 4, 2), "rail": (3, 0, 5)}


def tinted(ramp, tint):
    return [(p, tuple(max(0, min(255, c + t)) for c, t in zip(colour, tint))) for p, colour in ramp]


def dies():
    for family, tint in FAMILY_TINT.items():
        img = gen_stamping_press._canvas()
        px = img.load()
        gen_stamping_press._die_base(px)
        gen_stamping_press._motif(family, px)
        name = "cast_iron_%s_die" % family
        save_texture("item/" + name, gen_stamping_press._shade(img, tinted(GRAPHITE, tint)))
        write_model("item/" + name, {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/%s" % (MOD, name)}})


def hob():
    save_texture("item/cast_iron_hob", recolour(gen_gear_hobber.hob_item_grey(), GRAPHITE))
    write_model("item/cast_iron_hob", {"parent": "minecraft:item/handheld",
                                       "textures": {"layer0": "%s:item/cast_iron_hob" % MOD}})


def mesh():
    gen_sifter.item_mesh("cast_iron_mesh", (85, 88, 94), (30, 31, 34), (122, 126, 134), (70, 73, 79))
    gen_sifter.write_item_model("cast_iron_mesh")
    tray = dict(style="plain", pitch=4, thread=(122, 126, 134), thread2=(70, 73, 79), gap=(24, 25, 28))
    save_texture("block/kinetic_sifter/mesh_cast_iron",
                 gen_sifter.weave(tray["thread"], tray["gap"], tray["thread2"], tray["style"], tray["pitch"]))
    write_model("block/kinetic_sifter/tray_cast_iron", {
        "parent": "minecraft:block/block",
        "textures": {"mesh": "%s:block/kinetic_sifter/mesh_cast_iron" % MOD, "particle": gen_sifter.TEXTURES["particle"]},
        "elements": gen_sifter.tray(),
    })


def main():
    dies()
    hob()
    mesh()
    print("Wrote the Cast Iron die, hob and mesh textures and models.")


if __name__ == "__main__":
    main()
