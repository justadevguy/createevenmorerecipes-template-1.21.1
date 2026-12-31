#!/usr/bin/env python3
"""Writes the Ponder scene structures of the Kinetic tier (stdlib only).

Usage (from the repo root):

    python3 tools/gen_ponder_structures.py

Every scene in kinetic/ponder/ names a structure `assets/createevenmorerecipes/ponder/<name>.nbt`: a vanilla
structure template (gzipped NBT: size, palette, blocks, entities, DataVersion 3955) that Ponder places at (0,0,0) of
its scene world. The conventions are Create's own: a checkered white concrete / snow block base plate at y = 0, the
scene's blocks above it, and everything is shown piece by piece by the scene (`showSection`), so a structure holds
the finished machine and the scene hides or swaps what it needs.

Kinetic blocks that must know where their rotation comes from (the split shaft blocks: Ratio Gearbox, Kinetic
Governor, Overload Breaker) carry a `Source` position, as Create's saved scenes do. Positions are absolute in the
scene world, which is the structure itself. A block entity's NBT only matters when it is given: Create's blocks read
every key (a missing ScrollValue reads 0), so any entry that gets NBT lists its settings too.

Every file it writes is overwritten, and the output is deterministic (no timestamps, sorted blocks), so a second run
leaves `git status` clean. To add a scene: write a function below, add it to STRUCTURES, then write the scene in
kinetic/ponder/scenes/ and register it in KineticPonderScenes.

Later updates keep their structures in their own modules under tools/ponder/ (e.g. tools/ponder/workshop_oil.py), so
parallel branches never edit this file: each module imports the helpers it needs from here
(`from gen_ponder_structures import Structure, ours, pipe, ...`) and defines its own `STRUCTURES` list, which main()
picks up automatically (modules in file-name order).
"""

import gzip
import importlib
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/createevenmorerecipes/ponder"
MOD = "createevenmorerecipes"
DATA_VERSION = 3955  # Minecraft 1.21.1


# ---- A tiny NBT writer -------------------------------------------------------------------------------------------

class Byte(int):
    pass


class Int(int):
    pass


class Float(float):
    pass


class Double(float):
    pass


def _name(s):
    b = s.encode("utf-8")
    return struct.pack(">H", len(b)) + b


def _tag_id(v):
    if isinstance(v, Byte):
        return 1
    if isinstance(v, (Int, int)) and not isinstance(v, bool):
        return 3
    if isinstance(v, bool):
        return 1
    if isinstance(v, Double):
        return 6
    if isinstance(v, (Float, float)):
        return 5
    if isinstance(v, str):
        return 8
    if isinstance(v, list):
        return 9
    if isinstance(v, dict):
        return 10
    raise TypeError(type(v))


def _payload(v):
    t = _tag_id(v)
    if t == 1:
        return struct.pack(">b", int(v))
    if t == 3:
        return struct.pack(">i", int(v))
    if t == 5:
        return struct.pack(">f", float(v))
    if t == 6:
        return struct.pack(">d", float(v))
    if t == 8:
        return _name(v)
    if t == 9:
        if not v:
            return struct.pack(">bi", 0, 0)
        inner = _tag_id(v[0])
        return struct.pack(">bi", inner, len(v)) + b"".join(_payload(e) for e in v)
    if t == 10:
        out = b""
        for k, val in v.items():  # insertion order: the caller builds dicts deterministically
            out += struct.pack(">b", _tag_id(val)) + _name(k) + _payload(val)
        return out + b"\x00"
    raise TypeError(t)


def nbt_bytes(root):
    return struct.pack(">b", 10) + _name("") + _payload(root)


# ---- Structures ----------------------------------------------------------------------------------------------------

class Structure:
    """A box of blocks with Create's checkered base plate at y = 0."""

    def __init__(self, name, sx, sy, sz):
        self.name, self.size = name, (sx, sy, sz)
        self.cells = {}
        for x in range(sx):
            for z in range(sz):
                self.put(x, 0, z, "minecraft:white_concrete" if (x + z) % 2 == 0 else "minecraft:snow_block")

    def put(self, x, y, z, block, nbt=None, **props):
        sx, sy, sz = self.size
        assert 0 <= x < sx and 0 <= y < sy and 0 <= z < sz, (self.name, x, y, z)
        # Property values are strings in a structure; True/False become "true"/"false".
        props = {k: (str(v).lower() if isinstance(v, bool) else str(v)) for k, v in props.items()}
        self.cells[(x, y, z)] = (block if ":" in block else "minecraft:" + block, tuple(sorted(props.items())), nbt)

    def put_kinetic(self, x, y, z, block, source=None, nbt=None, **props):
        """A kinetic block; `source` is the neighbouring block its rotation comes from (split shafts need it)."""
        data = {} if nbt is None else dict(nbt)
        if source is not None:
            data["Source"] = {"X": Int(source[0]), "Y": Int(source[1]), "Z": Int(source[2])}
        self.put(x, y, z, block, nbt=data or None, **props)

    def encode(self):
        palette, index, blocks = [], {}, []
        for (x, y, z) in sorted(self.cells, key=lambda p: (p[1], p[2], p[0])):
            block, props, nbt = self.cells[(x, y, z)]
            key = (block, props)
            if key not in index:
                index[key] = len(palette)
                entry = {"Name": block}
                if props:
                    entry["Properties"] = dict(props)
                palette.append(entry)
            info = {"pos": [Int(x), Int(y), Int(z)], "state": Int(index[key])}
            if nbt is not None:
                info = {"nbt": dict(nbt), **info}
            blocks.append(info)
        root = {
            "size": [Int(n) for n in self.size],
            "entities": [],
            "blocks": blocks,
            "palette": palette,
            "DataVersion": Int(DATA_VERSION),
        }
        return nbt_bytes(root)


def ours(name):
    return f"{MOD}:{name}"


def shaft(s, x, y, z, axis="x"):
    s.put(x, y, z, "create:shaft", axis=axis)


def speedometer(s, x, y, z, rotation_axis="x"):
    """A gauge sitting on the shaft line: Create's own saved scenes use facing up / true for an X shaft."""
    if rotation_axis == "y":
        s.put(x, y, z, "create:speedometer", facing="north", axis_along_first=False)
    else:
        s.put(x, y, z, "create:speedometer", facing="up", axis_along_first=(rotation_axis == "x"))


def stressometer(s, x, y, z):
    s.put(x, y, z, "create:stressometer", facing="up", axis_along_first=True)


def motor(s, x, y, z, facing):
    s.put(x, y, z, "create:creative_motor", facing=facing)


def lever(s, x, y, z, facing="east"):
    s.put(x, y, z, "minecraft:lever", face="floor", facing=facing, powered=False)


def engine():
    """Along Z so the firebox (the front) faces north, towards the default Ponder camera."""
    s = Structure("combustion_engine", 5, 2, 5)
    s.put(2, 1, 1, ours("combustion_engine"), facing="north", lit=False)
    for z in (2, 3):
        shaft(s, 2, 1, z, "z")
    speedometer(s, 2, 1, 4, "z")
    lever(s, 3, 1, 1)
    return s


def treadwheel():
    s = Structure("treadwheel", 5, 2, 5)
    s.put(3, 1, 2, ours("treadwheel"), axis="x")
    for x in (2, 1):
        shaft(s, x, 1, 2)
    speedometer(s, 0, 1, 2)
    return s


def sails():
    """A horizontal windmill: a bearing facing up on a gauge, a 13-block plus of white sails above it."""
    s = Structure("steel_sails", 5, 4, 5)
    speedometer(s, 2, 1, 2, "y")
    s.put(2, 2, 2, "create:windmill_bearing", facing="up")
    cells = [(2, 3, 2)] + [(x, 3, 2) for x in (0, 1, 3, 4)] + [(2, 3, z) for z in (0, 1, 3, 4)]
    cells += [(1, 3, 1), (3, 3, 1), (1, 3, 3), (3, 3, 3)]
    for x, y, z in cells:
        s.put(x, y, z, "create:white_sail", facing="up")
    return s


def gearbox():
    s = Structure("ratio_gearbox", 5, 2, 5)
    motor(s, 4, 1, 2, "west")
    speedometer(s, 3, 1, 2)
    s.put_kinetic(2, 1, 2, ours("ratio_gearbox"), source=(3, 1, 2), axis="x", powered=False,
                  nbt={"id": ours("ratio_gearbox"), "ScrollValue": Int(3)})
    speedometer(s, 1, 1, 2)
    shaft(s, 0, 1, 2)
    lever(s, 2, 1, 3)
    return s


def governor():
    s = Structure("kinetic_governor", 5, 2, 5)
    motor(s, 4, 1, 2, "west")
    stressometer(s, 3, 1, 2)
    s.put_kinetic(2, 1, 2, ours("kinetic_governor"), source=(3, 1, 2), axis="x", throttled=False,
                  nbt={"id": ours("kinetic_governor"), "ScrollValue": Int(90), "GovernorStep": Int(0)})
    shaft(s, 1, 1, 2)
    shaft(s, 0, 1, 2)
    return s


def breaker():
    s = Structure("overload_breaker", 5, 2, 5)
    motor(s, 4, 1, 2, "west")
    stressometer(s, 3, 1, 2)
    s.put_kinetic(2, 1, 2, ours("overload_breaker"), source=(3, 1, 2), axis="x", tripped=False,
                  nbt={"id": ours("overload_breaker"), "ScrollValue": Int(80), "ResetTimer": Int(0)})
    shaft(s, 1, 1, 2)
    shaft(s, 0, 1, 2)
    s.put(2, 1, 3, "minecraft:redstone_lamp", lit=False)
    return s


def accumulator():
    s = Structure("flywheel_accumulator", 5, 2, 5)
    motor(s, 4, 1, 2, "west")
    stressometer(s, 3, 1, 2)
    s.put(2, 1, 2, ours("flywheel_accumulator"), axis="x", charge=0)
    shaft(s, 1, 1, 2)
    shaft(s, 0, 1, 2)
    return s


def spring():
    s = Structure("clockwork_spring", 5, 2, 5)
    s.put(4, 1, 2, "create:hand_crank", facing="east")
    shaft(s, 3, 1, 2)
    s.put(2, 1, 2, ours("clockwork_spring"), axis="x", charge=0)
    shaft(s, 1, 1, 2)
    speedometer(s, 0, 1, 2)
    lever(s, 2, 1, 3)
    return s


def lubricator():
    s = Structure("lubricator", 5, 2, 5)
    motor(s, 4, 1, 2, "west")
    stressometer(s, 3, 1, 2)
    s.put(2, 1, 2, ours("lubricator"), axis="x", oiled=False)
    shaft(s, 1, 1, 2)
    shaft(s, 0, 1, 2)
    return s


def monitor():
    s = Structure("kinetic_monitor", 5, 2, 5)
    motor(s, 4, 1, 2, "west")
    shaft(s, 3, 1, 2)
    s.put(2, 1, 2, ours("kinetic_monitor"), axis="x")
    shaft(s, 1, 1, 2)
    shaft(s, 0, 1, 2)
    # Display Link on the south side, reading the monitor, writing to the Nixie tubes on its far side.
    s.put(2, 1, 3, "create:display_link", facing="south", powered=False,
          nbt={"id": "create:display_link", "TargetLine": Int(0),
               "TargetOffset": {"X": Int(0), "Y": Int(0), "Z": Int(1)}})
    for x, index in ((3, 0), (2, 1), (1, 2)):
        s.put(x, 1, 4, "create:nixie_tube", double_face="floor", facing="west",
              nbt={"id": "create:nixie_tube", "CustomText": '{"text":"      "}',
                   "CustomTextIndex": Int(index), "RawCustomText": "      "})
    # Comparator on the north side (reading the monitor behind it) into a lamp.
    s.put(2, 1, 1, "minecraft:comparator", facing="north", mode="compare", powered=False)
    s.put(2, 1, 0, "minecraft:redstone_lamp", lit=False)
    return s


def heater():
    s = Structure("friction_heater", 5, 3, 5)
    motor(s, 4, 1, 2, "west")
    shaft(s, 3, 1, 2)
    s.put(2, 1, 2, ours("friction_heater"), axis="x")
    shaft(s, 1, 1, 2)
    speedometer(s, 0, 1, 2)
    s.put(2, 2, 2, "create:basin")
    return s


def bearings():
    s = Structure("steel_bearing", 5, 4, 5)
    for x, bearing in ((1, "create:mechanical_bearing"), (3, ours("steel_mechanical_bearing"))):
        motor(s, x, 1, 2, "up")
        s.put(x, 2, 2, bearing, facing="up")
        for z in (1, 2, 3):
            s.put(x, 3, z, "minecraft:oak_planks")
    return s


def drills():
    s = Structure("steel_drill", 5, 2, 5)
    for z, drill in ((1, "create:mechanical_drill"), (3, ours("steel_drill"))):
        motor(s, 4, 1, z, "west")
        s.put(3, 1, z, drill, facing="west")
        s.put(2, 1, z, "minecraft:stone")
    return s


def piston_rig(name, actor):
    """Shared by the Harvester and Plough scenes: a piston driving a head with the actor in front of it.

    The head and actor sit on row z = 1 and the poles on row z = 0; the scene slides them onto the piston's row
    (z = 3), as Create's own piston scenes do, so the poles can appear one by one as the head moves out.
    """
    s = Structure(name, 7, 3, 7)
    motor(s, 6, 1, 5, "north")
    shaft(s, 6, 1, 4, "z")
    s.put(6, 1, 3, "create:mechanical_piston", facing="west", axis_along_first=False, state="moving")
    s.put(5, 1, 1, "create:mechanical_piston_head", facing="west", type="sticky")
    s.put(4, 1, 1, ours(actor), facing="west")
    for x in (5, 4, 3):
        s.put(x, 1, 0, "create:piston_extension_pole", facing="west")
    return s


def harvester():
    s = piston_rig("steel_harvester", "steel_harvester")
    for x in range(3):
        for z in (2, 3, 4):
            s.put(x, 0, z, "minecraft:farmland", moisture=7)
            s.put(x, 1, z, "minecraft:wheat", age=7)
    return s


def plough():
    s = piston_rig("steel_plough", "steel_plough")
    plants = ["short_grass", "poppy", "short_grass", "dandelion", "short_grass", "short_grass", "poppy", "short_grass",
              "dandelion"]
    for i, (x, z) in enumerate((x, z) for x in range(3) for z in (2, 3, 4)):
        s.put(x, 0, z, "minecraft:grass_block", snowy=False)
        s.put(x, 1, z, "minecraft:" + plants[i])
    return s


def casing():
    s = Structure("steel_casing", 5, 3, 5)
    for x in range(5):
        shaft(s, x, 1, 0)
    # The cogwheel layout of Create's own casing scene: two small cogs between two large ones, shafts on top.
    s.put(4, 1, 3, "create:large_cogwheel", axis="y")
    s.put(3, 1, 2, "create:cogwheel", axis="y")
    s.put(2, 1, 2, "create:cogwheel", axis="y")
    s.put(1, 1, 3, "create:large_cogwheel", axis="y")
    s.put(1, 1, 4, "create:andesite_casing")
    shaft(s, 3, 2, 2, "y")
    shaft(s, 2, 2, 2, "y")
    return s


def wireless():
    """Two rows 6 blocks apart: a transmitter line (z = 1) and a receiver line (z = 7), 8 blocks of nothing between."""
    s = Structure("kinetic_wireless", 9, 3, 9)
    motor(s, 0, 1, 1, "east")
    s.put(1, 1, 1, ours("kinetic_transmitter"), axis="x", linked=False)
    stressometer(s, 2, 1, 1)
    speedometer(s, 3, 1, 1)
    shaft(s, 4, 1, 1)
    shaft(s, 5, 1, 1)
    speedometer(s, 5, 1, 7)
    s.put(6, 1, 7, ours("kinetic_receiver"), axis="x", linked=False)
    shaft(s, 7, 1, 7)
    shaft(s, 8, 1, 7)
    return s


def steel_piston():
    """The piston rig of the Harvester scene with a plain head: planks ride the head, poles appear on row z = 0."""
    s = Structure("steel_piston", 7, 3, 7)
    motor(s, 6, 1, 5, "north")
    shaft(s, 6, 1, 4, "z")
    s.put(6, 1, 3, "create:mechanical_piston", facing="west", axis_along_first=False, state="moving")
    s.put(5, 1, 1, "create:mechanical_piston_head", facing="west", type="normal")
    s.put(4, 1, 1, "minecraft:oak_planks")
    for x in (5, 4, 3):
        s.put(x, 1, 0, "create:piston_extension_pole", facing="west")
    return s


def steel_pulley():
    """Two rope pulleys side by side (Create's at x = 1, steel at x = 5), each over a plank on the ground."""
    s = Structure("steel_rope_pulley", 7, 5, 7)
    for x, pulley in ((1, "create:rope_pulley"), (5, ours("steel_rope_pulley"))):
        for y in (1, 2, 3):
            s.put(x, y, 4, "minecraft:stone_bricks")
        motor(s, x, 4, 4, "north")
        shaft(s, x, 4, 3, "z")
        s.put(x, 4, 2, pulley, axis="z")
        s.put(x, 1, 2, "minecraft:oak_planks")
    return s


def steel_gantry():
    """Two gantry lines (Create's carriage at z = 1, steel at z = 4) on 5-block shafts, each driven by a motor."""
    s = Structure("steel_gantry", 6, 4, 6)
    for z, carriage in ((1, "create:gantry_carriage"), (4, ours("steel_gantry_carriage"))):
        motor(s, 5, 1, z, "west")
        s.put(0, 1, z, "create:gantry_shaft", powered=False, part="end", facing="west")
        for x in (1, 2, 3):
            s.put(x, 1, z, "create:gantry_shaft", powered=False, part="middle", facing="west")
        s.put(4, 1, z, "create:gantry_shaft", powered=False, part="start", facing="west")
        s.put(4, 2, z, carriage, facing="up", axis_along_first=False)
        s.put(4, 3, z, "minecraft:oak_planks")
    return s


def goggles():
    """A small network for the goggles to look at: motor, a gauge, the line of shafts becomes machines."""
    s = Structure("kinetic_goggles", 5, 2, 5)
    motor(s, 4, 1, 2, "west")
    stressometer(s, 3, 1, 2)
    speedometer(s, 2, 1, 2)
    shaft(s, 1, 1, 2)
    shaft(s, 0, 1, 2)
    return s


def saws():
    s = Structure("steel_saw", 5, 3, 5)
    for z, saw in ((1, "create:mechanical_saw"), (3, ours("steel_saw"))):
        motor(s, 4, 1, z, "west")
        s.put(3, 1, z, saw, facing="west", axis_along_first=True)
        s.put(2, 1, z, "minecraft:oak_log", axis="y")
    return s


# ---- Industry structures -------------------------------------------------------------------------------------------

def pipe(s, x, y, z, *sides):
    """A Create fluid pipe connected on the named sides."""
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, "create:fluid_pipe", **props)


def tank(s, x, y, z):
    s.put(x, y, z, "create:fluid_tank", top=True, bottom=True, shape="window")


def burner(s, x, y, z, facing="south", ultra=False):
    """A Blaze Burner (ours when ultra, which is always Superheated) in its lit state."""
    if ultra:
        s.put(x, y, z, ours("extreme_blaze_burner"), facing=facing, blaze="seething", ultra=True)
    else:
        s.put(x, y, z, "create:blaze_burner", facing=facing, blaze="kindled")


def steel_crucible():
    """Heat Exchanger under a Crucible, a tank feeding the exchanger, pipes to a basin under a press."""
    s = Structure("steel_crucible", 7, 4, 5)
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    s.put(2, 1, 2, ours("heat_exchanger"), blaze="none")
    s.put(2, 2, 2, ours("steel_crucible"))
    pipe(s, 3, 2, 2, "west", "down")
    pipe(s, 3, 1, 2, "up", "east")
    s.put(4, 1, 2, "create:basin")
    s.put(4, 3, 2, "create:mechanical_press", facing="north")
    s.put(5, 3, 2, "create:shaft", axis="x")
    s.put(6, 1, 2, "create:andesite_casing")
    s.put(6, 2, 2, "create:andesite_casing")
    motor(s, 6, 3, 2, "west")
    return s


def distillation_column():
    """Burner, base, eight segments (levels 1-8); Creosote in from the south, Tar out east at level 1, Gear Oil out west
    at level 3, and level 8 piped north down into a Flare Stack."""
    s = Structure("distillation_column", 5, 11, 5)
    burner(s, 2, 1, 2)
    s.put(2, 2, 2, ours("distillation_column"))
    for y in range(3, 11):
        s.put(2, y, 2, ours("distillation_segment"), shape="bottom" if y == 3 else "top" if y == 10 else "middle")
    tank(s, 2, 1, 4)
    pipe(s, 2, 1, 3, "up", "south")
    pipe(s, 2, 2, 3, "down", "north")
    # Level 1 (east, y = 3), level 3 (west, y = 5), level 8 (north, y = 10, into the Flare Stack).
    pipe(s, 3, 3, 2, "west", "east")
    pipe(s, 4, 3, 2, "west", "down")
    pipe(s, 4, 2, 2, "up", "down")
    tank(s, 4, 1, 2)
    pipe(s, 1, 5, 2, "east", "west")
    pipe(s, 0, 5, 2, "east", "down")
    for y in (4, 3, 2):
        pipe(s, 0, y, 2, "up", "down")
    tank(s, 0, 1, 2)
    pipe(s, 2, 10, 1, "south", "north")
    pipe(s, 2, 10, 0, "south", "down")
    for y in range(9, 1, -1):
        pipe(s, 2, y, 0, "up", "down")
    s.put(2, 1, 0, ours("flare_stack"), lit=False)
    return s


def hardened_steel():
    """An Encased Fan blowing west through an Ultra burner (x = 7..6), and a Cryo Chiller at the far end."""
    s = Structure("hardened_steel", 9, 3, 5)
    s.put(7, 1, 2, "create:encased_fan", facing="west")
    motor(s, 8, 1, 2, "west")
    burner(s, 6, 1, 2, "west", ultra=True)
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, ours("cryo_chiller"))
    return s


def salvager():
    s = Structure("salvager_extractor", 7, 3, 5)
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, ours("enchantment_extractor"))
    motor(s, 5, 0, 2, "up")
    s.put(5, 1, 2, ours("salvager"))
    return s


def pressure_forge():
    """Forge on an Ultra burner with its motor on top; a Mechanism Fabricator with a tank beside it."""
    s = Structure("pressure_forge", 8, 5, 5)
    burner(s, 2, 1, 2, "south", ultra=True)
    s.put(2, 2, 2, ours("pressure_forge"))
    s.put(2, 3, 2, "create:shaft", axis="y")
    motor(s, 2, 4, 2, "down")
    motor(s, 5, 0, 2, "up")
    s.put(5, 1, 2, ours("mechanism_fabricator"))
    pipe(s, 6, 1, 2, "west", "east")
    tank(s, 7, 1, 2)
    return s


def measuring_instrument():
    """The shared stage of the kinetic instrument scenes (measuring/ponder): a shaft line and a lamp beside it."""
    s = Structure("measuring/instrument", 5, 2, 5)
    motor(s, 4, 1, 2, "west")
    shaft(s, 3, 1, 2)
    s.put(2, 1, 2, ours("tachometer"), axis="x", lit=False)
    shaft(s, 1, 1, 2)
    shaft(s, 0, 1, 2)
    s.put(2, 1, 1, "minecraft:redstone_lamp", lit=False)
    return s


def measuring_panel():
    """The stage of the wall panel scenes: a casing wall; the scenes place the panels on its front."""
    s = Structure("measuring/panel", 5, 3, 5)
    for x in range(5):
        for y in (1, 2):
            s.put(x, y, 3, "create:andesite_casing")
    return s


STRUCTURES = [measuring_instrument, measuring_panel, engine, treadwheel, sails, gearbox, governor, breaker, accumulator, spring, lubricator, monitor, heater,
              bearings, drills, harvester, plough, casing, wireless, steel_piston, steel_pulley, steel_gantry,
              goggles, saws, steel_crucible, distillation_column, hardened_steel, salvager, pressure_forge]


def module_structures():
    """The STRUCTURES lists of every module in tools/ponder/, in file-name order."""
    tools = str(Path(__file__).resolve().parent)
    if tools not in sys.path:
        sys.path.insert(0, tools)
    found = []
    for path in sorted((Path(tools) / "ponder").glob("*.py")):
        if path.name.startswith("_"):
            continue
        found += importlib.import_module("ponder." + path.stem).STRUCTURES
    return found


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    wanted = set()
    for make in STRUCTURES + module_structures():
        s = make()
        assert s.name + ".nbt" not in wanted, "two structures named " + s.name
        wanted.add(s.name + ".nbt")
        data = gzip.compress(s.encode(), compresslevel=9, mtime=0)
        target = OUT / (s.name + ".nbt")  # a name may carry a folder ("fabrication/gear_hobber")
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(data)
    for stale in OUT.rglob("*.nbt"):
        if stale.relative_to(OUT).as_posix() not in wanted:
            stale.unlink()
    print(f"wrote {len(wanted)} structures to {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
