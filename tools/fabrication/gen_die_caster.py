#!/usr/bin/env python3
"""Generates the Die Caster's models and textures (needs Pillow for the textures; reuses tools/workshop/workshop_common.py).

Usage (from the repo root): python3 tools/fabrication/gen_die_caster.py

models/block/die_caster/: block.json is the static frame (footing, a platen with a glowing sprue, four corner posts,
hazard-striped lintels with a gap to see the die, a top plate), die.json the partial that closes onto the platen once
per turn of the shaft while it runs (a two-part die, an injection nozzle and two plungers that rise out of the top
plate), item.json all of it plus the half-shaft stub on top. The shaft itself is Create's half shaft drawn by the renderer.
textures/block/die_caster/: casing (Create's railway casing on a Blazesteel red-orange ramp, rivets kept), stripe (ember
hazard stripes), platen (near-black iron with glowing ember cracks), die (Create's brass block on the bright Blazesteel
ramp), melt (glowing molten metal, for the sprue and the nozzle tip). A run is repeatable (hash noise, no randomness).
The blockstate, item model, loot table, mineable tag and lang name are plain assets written separately.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import MOD, box, create_texture, recolour, save_texture, write_model  # noqa: E402

TEX = {
    "casing": "%s:block/die_caster/casing" % MOD,
    "stripe": "%s:block/die_caster/stripe" % MOD,
    "platen": "%s:block/die_caster/platen" % MOD,
    "die": "%s:block/die_caster/die" % MOD,
    "melt": "%s:block/die_caster/melt" % MOD,
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
}

# Blazesteel's red-orange, dark to bright (the Pressure Forge uses the sheet block's own ramp; this one is redder).
CASING_RAMP = [(0.0, (30, 9, 7)), (0.45, (112, 34, 16)), (0.8, (190, 70, 30)), (1.0, (232, 120, 52))]
DIE_RAMP = [(0.0, (74, 22, 10)), (0.4, (176, 62, 22)), (0.75, (240, 128, 40)), (1.0, (255, 214, 130))]
IRON = [(16, 14, 14), (34, 30, 28), (58, 50, 46)]
MELT = [(0.0, (150, 36, 8)), (0.5, (240, 120, 24)), (1.0, (255, 226, 130))]


def noise(x, y, seed):
    """A repeatable 0..1 hash of a pixel."""
    n = (x * 374761393 + y * 668265263 + seed * 1274126177) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def ramp(ramp_, t):
    for (p0, c0), (p1, c1) in zip(ramp_, ramp_[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp_[-1][1]


def new_image():
    from PIL import Image
    return Image.new("RGBA", (16, 16), (0, 0, 0, 255))


def casing_texture():
    return recolour(create_texture("block/railway_casing"), CASING_RAMP)


def die_texture():
    img = recolour(create_texture("block/brass_block"), DIE_RAMP)
    px = img.load()
    for i in range(16):  # a dark parting line down the middle: the two halves of the die
        px[i, 7] = (40, 12, 6, 255)
        px[i, 8] = (210, 90, 26, 255)
    return img


def stripe_texture():
    """Orange and near-black diagonal hazard stripes."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            band = ((x + y) // 4) % 2
            base = (30, 14, 10) if band == 0 else (226, 98, 28)
            shade = 0.9 + 0.2 * noise(x, y, 3)
            px[x, y] = tuple(min(255, int(c * shade)) for c in base) + (255,)
    return img


def platen_texture():
    """Near-black iron with a few glowing ember cracks."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 51)
            px[x, y] = (IRON[0] if v < 0.3 else IRON[2] if v > 0.88 else IRON[1]) + (255,)
    for i in range(16):
        px[i, 0] = IRON[2] + (255,)
        px[0, i] = IRON[2] + (255,)
        px[i, 15] = IRON[0] + (255,)
        px[15, i] = IRON[0] + (255,)
    for k in range(6):
        x, y = 2 + int(noise(k, 3, 52) * 12), 2 + int(noise(k, 7, 53) * 12)
        for step in range(5):
            px[x, y] = ((255, 196, 80) if step in (1, 2) else (214, 84, 24)) + (255,)
            if noise(k, step, 54) < 0.5:
                x = min(14, x + 1)
            else:
                y = min(14, y + 1)
    return img


def melt_texture():
    """Glowing molten metal: bright blobs on an orange field."""
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = 0.5 * noise(x // 2, y // 2, 61) + 0.5 * noise(x, y, 62)
            px[x, y] = ramp(MELT, v) + (255,)
    return img


# ---- Models ---------------------------------------------------------------------------------------------------------

def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEX[k] for k in keys} | {"particle": TEX["casing"]},
        "elements": elements,
    }


def frame():
    e = [
        box([0, 0, 0], [16, 3, 16], "#casing", name="footing"),
        box([2, 3, 2], [14, 6, 14], "#platen", name="platen"),
        # the sprue the molten metal is injected into, a glowing patch set into the platen's top face
        box([6, 5.5, 6], [10, 6.05, 10], "#melt", name="sprue"),
    ]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        e.append(box([x, 3, z], [x + 3, 12, z + 3], "#casing", name="post%d" % i))
    e += [
        box([3, 9, 0], [13, 12, 2], "#stripe", name="lintel_n"),
        box([3, 9, 14], [13, 12, 16], "#stripe", name="lintel_s"),
        box([0, 9, 3], [2, 12, 13], "#stripe", name="lintel_w"),
        box([14, 9, 3], [16, 12, 13], "#stripe", name="lintel_e"),
        box([0, 12, 0], [16, 14, 16], "#casing", name="plate"),
    ]
    return e


def die():
    return [
        box([4, 10, 4], [12, 12, 12], "#die", name="die_top"),
        box([3, 9, 3], [13, 10, 13], "#die", name="die_bottom"),
        box([7, 8, 7], [9, 9, 9], "#melt", name="nozzle"),
        box([3.5, 12, 3.5], [5.5, 17, 5.5], "#die", name="plunger_a"),
        box([10.5, 12, 10.5], [12.5, 17, 12.5], "#die", name="plunger_b"),
    ]


def shaft():
    # The half shaft the renderer draws on top, for the item model: 4x4, from the plate to the top face.
    side = [6, 0, 10, 2]
    end = [6, 6, 10, 10]
    return [box([6, 14, 6], [10, 16, 10],
                {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")]


def main():
    save_texture("block/die_caster/casing", casing_texture())
    save_texture("block/die_caster/die", die_texture())
    save_texture("block/die_caster/stripe", stripe_texture())
    save_texture("block/die_caster/platen", platen_texture())
    save_texture("block/die_caster/melt", melt_texture())
    frame_keys = ("casing", "stripe", "platen", "melt")
    write_model("block/die_caster/block", model(frame(), frame_keys))
    write_model("block/die_caster/die", model(die(), ("die", "melt", "casing")))
    write_model("block/die_caster/item", model(frame() + die() + shaft(), frame_keys + ("die", "axis", "axis_top")))
    print("Wrote the Die Caster models and textures.")


if __name__ == "__main__":
    main()
