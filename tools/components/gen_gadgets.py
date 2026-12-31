#!/usr/bin/env python3
"""Small Items (components), chat 4: the consumers of the parts (Pillow + stdlib).

Run from the repo root:  python3 tools/components/gen_gadgets.py   (a rerun changes nothing)
Writes (all generated, never hand-edit):
  recipe/crafting/components_gadgets/<id>.json            the 5 handheld readers, One-Way Valve, Fibre Light Pipe, 4 Servo / Governor Kits
  textures/item/<id>.png + models/item/<id>.json          icons (drawn with the helpers of gen_components_assets)
  textures/block/components/*.png, models/block/components/*.json, blockstates/{one_way_valve,fibre_light_pipe}.json,
  loot_table/blocks/{one_way_valve,fibre_light_pipe}.json
  lang keys (through tools/lang_add.py)
Hand-written: `tags/item/machine_upgrades.json` (the four kits, `tag_add.py`), `mineable/pickaxe` (the two blocks).
Rules checked here: every recipe holds a component part (a consumer, never a producer: nothing returns a part or a metal), a
titanium input uses the `gated/` tag. Numbers quoted in lang (kit factors, valve flow) come from the constants below; they must
equal `MachineUpgrades.java` and `OneWayValveBlockEntity.java` (hand-copied numbers: change them together).
"""
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "smallparts"))
import comp_table as T  # noqa: E402
import gen_components_assets as C  # noqa: E402
import gen_smallparts_extras as X  # noqa: E402

ROOT = HERE.parent.parent
ASSETS = C.ASSETS
DATA = C.DATA
MOD = T.MOD
RECIPES = DATA / "recipe/crafting/components_gadgets"

# ---- numbers (copied by hand from MachineUpgrades.java / OneWayValveBlockEntity.java)
SERVO = {"servo_kit": (50, 1.15), "precision_servo_kit": (25, 1.10)}          # minimum RPM % of the machine's, stress factor
GOVERNOR = {"governor_kit": (64, 0.65), "precision_governor_kit": (128, 0.50)}  # RPM cap, stress factor
VALVE_BUFFER, VALVE_FLOW = 500, 800                                             # mB, mB per second
RANGE = 64


# ---------------------------------------------------------------- recipes
def i(item):
    return {"item": item}


def m(item):
    return i("%s:%s" % (MOD, item))


BRASS = {"tag": "c:plates/brass"}
TITANIUM = {"tag": MOD + ":gated/plates/titanium"}
CASING = i("create:brass_casing")

RECIPE_TABLE = {
    "multimeter": ([m("circuit_board"), m("led"), m("resistor"), m("resistor"), m("diode"), BRASS], 1),
    "infrared_thermometer": ([m("circuit_board"), m("thermopile"), m("led"), m("optic_lens"), BRASS], 1),
    "pressure_probe": ([m("circuit_board"), m("pressure_sensor"), m("nozzle_tip"), m("led"), BRASS], 1),
    "laser_rangefinder": ([m("circuit_board"), m("laser_diode"), m("photodiode"), m("optic_lens"), m("accelerometer"), BRASS], 1),
    "gyro_compass": ([m("circuit_board"), m("gyroscope"), m("hall_sensor"), m("radio_antenna"), i("minecraft:compass"), BRASS], 1),
    "one_way_valve": ([m("check_valve"), m("diaphragm"), m("rubber"), BRASS], 1),
    "fibre_light_pipe": ([m("fibre_optic_strand"), m("fibre_optic_strand"), m("led")], 3),
    "servo_kit": ([m("servo_motor"), m("industrial_servo"), m("circuit_board"), CASING, BRASS], 1),
    "precision_servo_kit": ([m("servo_kit"), m("precision_servo"), m("logic_chip"), TITANIUM], 1),
    "governor_kit": ([m("governor_weight"), m("governor_weight"), m("escapement"), m("ratchet"), CASING, BRASS], 1),
    "precision_governor_kit": ([m("governor_kit"), m("hall_sensor"), m("hall_sensor"), m("crystal_resonator"), m("stepper_motor")], 1),
}


def recipes():
    out = {}
    for rid, (ingredients, count) in RECIPE_TABLE.items():
        out[rid] = {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
                    "result": {"id": "%s:%s" % (MOD, rid), "count": count}}
    return out


def check(files):
    errors = []
    part_ids = {"%s:%s" % (MOD, p) for p in T.PART_IDS}
    for rid, data in files.items():
        text = str(data["ingredients"])
        if not any(p in text for p in part_ids):
            errors.append("%s holds no component part" % rid)
        for ing in data["ingredients"]:
            tag = ing.get("tag", "")
            if tag.startswith("c:") and any(k in tag for k in ("steel", "bronze", "cast_iron", "blazesteel", "titanium")):
                errors.append("%s uses an ungated metal tag %s" % (rid, tag))
    if set(RECIPE_TABLE) != set(T.GADGET_IDS + T.KIT_IDS):
        errors.append("RECIPE_TABLE and comp_table.GADGET_IDS / KIT_IDS differ")
    return errors


# ---------------------------------------------------------------- icons
ORANGE = C.ORANGE


def multimeter():
    im = X.new()
    C.box(im, 3, 1, 12, 14, ORANGE)
    C.rect(im, 4, 3, 11, 7, C.BLACK[1])                               # the screen
    C.rect(im, 5, 4, 10, 6, C.GREEN[3])
    X.put(im, 6, 5, C.GREEN[4])
    X.put(im, 9, 5, C.GREEN[1])
    C.disc(im, 7.5, 10.5, 2.4, 0, C.BLACK)                            # the dial
    X.put(im, 8, 9, C.RED[3])
    C.rect(im, 4, 13, 5, 15, C.RED[2])                                # probe sockets
    C.rect(im, 10, 13, 11, 15, C.BLACK[2])
    return im


def infrared_thermometer():
    im = X.new()
    C.box(im, 1, 3, 11, 8, C.STEEL)                                   # the barrel
    C.rect(im, 12, 4, 14, 7, C.OUT)
    C.rect(im, 12, 5, 13, 6, C.RED[3])                                # the sensor lens
    C.box(im, 3, 8, 6, 14, C.BLACK)                                   # the grip
    C.rect(im, 8, 4, 9, 6, C.GREEN[3])                                # the readout
    X.put(im, 15, 5, C.RED[4])
    X.put(im, 15, 6, C.RED[2])
    return im


def pressure_probe():
    im = X.new()
    C.disc(im, 7.5, 6.5, 6.2, 0, C.BRASS)                              # the case
    C.disc(im, 7.5, 6.5, 4.6, 0, C.WHITE)                              # the dial face
    for x, y in ((4, 6), (5, 3), (7, 2), (10, 3), (11, 6)):
        X.put(im, x, y, C.BLACK[2])
    for y in range(4, 7):
        X.put(im, 8 + (6 - y) // 2, y, C.RED[2])                       # the needle
    C.rect(im, 6, 12, 9, 13, C.STEEL[2])                               # the probe tip
    C.rect(im, 7, 14, 8, 15, C.STEEL[3])
    return im


def laser_rangefinder():
    im = X.new()
    C.box(im, 1, 4, 10, 11, C.BLACK)
    C.rect(im, 2, 5, 9, 5, C.BLACK[4])
    C.box(im, 10, 5, 12, 10, C.STEEL)                                 # the lens barrel
    C.rect(im, 13, 7, 15, 8, C.BEAM[2])                                # the beam
    X.put(im, 15, 7, C.BEAM[4])
    C.rect(im, 3, 7, 5, 9, C.GREEN[3])
    C.rect(im, 7, 12, 8, 14, C.STEEL[2])
    return im


def gyro_compass():
    im = X.new()
    C.disc(im, 7.5, 7.5, 7.2, 0, C.BRASS)
    C.disc(im, 7.5, 7.5, 5.6, 0, C.BLACK)
    for y in range(3, 8):                                              # the north arrow (red) and south arrow (white)
        X.put(im, 7, y, C.RED[3])
        X.put(im, 8, y, C.RED[2])
    for y in range(8, 12):
        X.put(im, 7, y, C.WHITE[3])
        X.put(im, 8, y, C.WHITE[2])
    C.rect(im, 7, 7, 8, 8, C.GOLD[3])
    C.rect(im, 7, 0, 8, 1, C.STEEL[3])
    return im


def servo_kit():
    im = X.new()
    C.box(im, 1, 3, 14, 13, C.BLUE)
    C.rect(im, 2, 4, 13, 4, C.BLUE[4])
    C.disc(im, 7.5, 8.5, 3.6, 1.2, C.STEEL)                            # a gear
    C.teeth(im, 7.5, 8.5, 4.6, 8, C.STEEL)
    C.rect(im, 11, 10, 13, 12, C.GREEN[2])
    return im


def governor_kit():
    im = X.new()
    C.box(im, 1, 11, 14, 14, C.STEEL)                                  # the base
    C.rect(im, 7, 4, 8, 11, C.STEEL[3])                                # the spindle
    for x in (3, 11):                                                  # two flyweights on arms
        C.rect(im, min(x, 7), 6, max(x, 8), 6, C.STEEL[2])
        C.disc(im, x + 0.5, 7.5, 2.0, 0, C.BRASS)
    C.rect(im, 6, 2, 9, 3, C.GOLD[3])
    return im


ICONS = {
    "multimeter": multimeter, "infrared_thermometer": infrared_thermometer, "pressure_probe": pressure_probe,
    "laser_rangefinder": laser_rangefinder, "gyro_compass": gyro_compass,
    "servo_kit": servo_kit, "precision_servo_kit": C.graded(servo_kit, "precision"),
    "governor_kit": governor_kit, "precision_governor_kit": C.graded(governor_kit, "precision"),
}


def valve_icon():
    im = X.new()
    C.box(im, 5, 1, 10, 14, C.COPPER)
    C.rect(im, 3, 2, 12, 3, C.OUT)
    C.rect(im, 4, 2, 11, 2, C.COPPER[3])
    C.rect(im, 3, 12, 12, 13, C.OUT)
    C.rect(im, 4, 12, 11, 12, C.COPPER[3])
    for k in range(3):                                                 # the arrow, pointing up
        C.rect(im, 7 - k, 5 + k, 8 + k, 5 + k, C.BLACK[1])
    C.rect(im, 7, 8, 8, 10, C.BLACK[1])
    return im


def pipe_icon():
    im = X.new()
    for x, y, c in ((2, 12, C.CYAN[2]), (3, 11, C.CYAN[2]), (4, 10, C.CYAN[3]), (5, 9, C.CYAN[3]), (6, 8, C.CYAN[4]),
                    (7, 7, C.CYAN[4]), (8, 6, C.CYAN[4]), (9, 5, C.CYAN[3]), (10, 4, C.CYAN[3]), (11, 3, C.CYAN[2])):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1)):
            X.put(im, x + dx, y + dy, C.CYAN[1] if (dx, dy) != (0, 0) else c)
        X.put(im, x, y, c)
    X.put(im, 12, 2, C.WHITE[4])
    X.put(im, 1, 13, C.WHITE[4])
    return im


def block_texture(name, ramp, arrow=False, glow=False):
    im = X.new()
    for y in range(16):
        for x in range(16):
            X.put(im, x, y, ramp[2] if (x + y) % 5 else ramp[1])
    C.rect(im, 0, 0, 15, 0, ramp[3])
    C.rect(im, 0, 15, 15, 15, ramp[0])
    if arrow:
        for k in range(6):
            C.rect(im, 8 - k, 3 + k, 7 + k, 3 + k, C.BLACK[1])
        C.rect(im, 7, 9, 8, 14, C.BLACK[1])
    if glow:
        C.rect(im, 5, 5, 10, 10, ramp[4])
    return im


def pipe_texture(lit):
    ramp = C.CYAN if lit else C.GLASS
    im = X.new()
    for y in range(16):
        for x in range(16):
            X.put(im, x, y, ramp[3 if lit else 2] if (x + y) % 4 else ramp[4 if lit else 3])
    C.rect(im, 6, 0, 9, 15, ramp[4] if lit else C.BLACK[3])
    return im


def blocks():
    tex = ASSETS / "textures/block/components"
    X.write_bytes(tex / "one_way_valve_side.png", X.png(block_texture("side", C.COPPER)))
    X.write_bytes(tex / "one_way_valve_top.png", X.png(block_texture("top", C.COPPER, arrow=True)))
    X.write_bytes(tex / "fibre_light_pipe_off.png", X.png(pipe_texture(False)))
    X.write_bytes(tex / "fibre_light_pipe_on.png", X.png(pipe_texture(True)))
    models = ASSETS / "models/block/components"

    def cube(a, b, faces):
        return {"from": a, "to": b, "faces": {side: {"uv": [0, 0, 16, 16], "texture": "#" + t} for side, t in faces.items()}}

    sides = {s: "side" for s in ("north", "south", "east", "west", "down")}
    valve = [cube([5, 5, 1], [11, 11, 15], dict(sides, up="top")),
             cube([4, 4, 0], [12, 12, 2], dict(sides, up="side")),
             cube([4, 4, 14], [12, 12, 16], dict(sides, up="side"))]
    X.write_json(models / "one_way_valve.json", {"textures": {"side": MOD + ":block/components/one_way_valve_side",
                                                              "top": MOD + ":block/components/one_way_valve_top",
                                                              "particle": MOD + ":block/components/one_way_valve_side"},
                                                 "elements": valve})
    X.write_json(ASSETS / "blockstates/one_way_valve.json", {"variants": {
        "facing=north": {"model": MOD + ":block/components/one_way_valve"},
        "facing=east": {"model": MOD + ":block/components/one_way_valve", "y": 90},
        "facing=south": {"model": MOD + ":block/components/one_way_valve", "y": 180},
        "facing=west": {"model": MOD + ":block/components/one_way_valve", "y": 270},
        "facing=up": {"model": MOD + ":block/components/one_way_valve", "x": 270},
        "facing=down": {"model": MOD + ":block/components/one_way_valve", "x": 90}}})
    for state in ("off", "on"):
        t = {"all": MOD + ":block/components/fibre_light_pipe_" + state, "particle": MOD + ":block/components/fibre_light_pipe_" + state}
        every = {s: "all" for s in ("north", "south", "east", "west", "up", "down")}
        X.write_json(models / ("fibre_light_pipe_core_" + state + ".json"), {"textures": t, "elements": [cube([6, 6, 6], [10, 10, 10], every)]})
        X.write_json(models / ("fibre_light_pipe_arm_" + state + ".json"), {"textures": t, "elements": [cube([6, 6, 0], [10, 10, 6], every)]})
    multipart = []
    lit = "|".join(str(n) for n in range(1, 16))
    for state, level in (("off", "0"), ("on", lit)):
        multipart.append({"when": {"level": level}, "apply": {"model": MOD + ":block/components/fibre_light_pipe_core_" + state}})
    arms = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    for side, rot in arms.items():
        for state, level in (("off", "0"), ("on", lit)):
            multipart.append({"when": {side: "true", "level": level},
                              "apply": dict({"model": MOD + ":block/components/fibre_light_pipe_arm_" + state}, **rot)})
    X.write_json(ASSETS / "blockstates/fibre_light_pipe.json", {"multipart": multipart})
    for block in ("one_way_valve", "fibre_light_pipe"):
        X.write_json(DATA / "loot_table/blocks" / (block + ".json"), X.self_drop(block))


def assets():
    for item_id, draw in ICONS.items():
        X.write_bytes(X.ITEM_TEX / (item_id + ".png"), X.png(draw()))
        X.item_model(item_id)
    X.write_bytes(X.ITEM_TEX / "one_way_valve.png", X.png(valve_icon()))
    X.write_bytes(X.ITEM_TEX / "fibre_light_pipe.png", X.png(pipe_icon()))
    X.item_model("one_way_valve")
    X.item_model("fibre_light_pipe")
    blocks()


# ---------------------------------------------------------------- lang
def lang():
    k = lambda s: "%s.%s" % (MOD, s)  # noqa: E731
    kv = []

    def item(iid, name, summary, cond, beh, block=False):
        base = ("block." if block else "item.") + MOD + "." + iid
        kv.extend([(base, name), (base + ".tooltip.summary", summary), (base + ".tooltip.condition1", cond),
                   (base + ".tooltip.behaviour1", beh)])

    item("multimeter", "Multimeter", "Reads a block without goggles: _speed, stress, network load, fluids, heat and signal_.",
         "When right-clicked on a block", "Prints what the block is doing in chat: the rotation it has and the stress it adds, how loaded its network is, everything its goggles say, the fluid or pipe pressure, the Blaze Burner heat and the redstone signal reaching it.")
    item("infrared_thermometer", "Infrared Thermometer", "Reads a _temperature in degrees C_ from a distance of one click.",
         "When right-clicked on a block", "Foundry furnaces give their real temperature and the one they are heading for; a Blaze Burner (or the one under the block) gives its heat as degrees, a Cold Plate its cold level, a tank the temperature of its fluid.")
    item("pressure_probe", "Pressure Probe", "The handheld cousin of the Pressure Gauge: reads a _tank or a pipe_.",
         "When right-clicked on a tank, a fluid machine or a pipe", "A tank shows its fluid and fill (a boiler its heat and engines); a Create pipe shows the pressure a pump puts on it, out of %d." % 1024)
    item("laser_rangefinder", "Laser Rangefinder", "Measures the _distance_ to a block, and between two marked blocks.",
         "When right-clicked on a block, or in the air", "Gives the distance from your eyes (up to %d blocks in the air). _Sneak-click_ a block to mark it: later reads also give the distance from the mark and the offsets east, up and south. Sneak-click the air to clear the mark. A block on a Sable sub-level reads as its world position." % RANGE)
    item("gyro_compass", "Gyro Compass", "A _heading, pitch and height_ readout; on a Sable ship, the ship's heading and tilt.",
         "When right-clicked in the air or on a block", "In the air: your heading as a compass bearing, your pitch and the height above the sea. On a block of a Sable sub-level: the sub-level's heading, tilt from level and speed. Without Sable it is a plain compass.")
    item("one_way_valve", "One-Way Valve", "A check valve: fluid goes in at the _back_ and out of the _front_, never the other way.",
         "When placed between a tank or pipe and its target", "The arrow on top shows the way. It holds %d mB and pushes up to %d mB per second out of the front; the back only accepts fluid, the front only gives it, so nothing can flow back into the source." % (VALVE_BUFFER, VALVE_FLOW), block=True)
    item("fibre_light_pipe", "Fibre Light Pipe", "A thin pipe of glowing fibre that carries a _redstone signal's light_ down its length.",
         "When powered by redstone, or next to a lit pipe", "Its light level is the strongest signal reaching it, or the level of the next pipe minus one, so a lit pipe lights up to 15 blocks away from a source. It gives no signal of its own. It only updates on neighbour changes.", block=True)
    for kid, (pct, stress) in SERVO.items():
        item(kid, "Precision Servo Kit" if kid.startswith("precision") else "Servo Kit",
             "A servo that lets a machine _work at lower speeds_.", "When right-clicked on a Workshop machine",
             "The machine's minimum RPM drops to %d%%%% of its own; stress x%.2f. Occupies the kit slot of its kind (one Servo Kit)." % (pct, stress))
    for kid, (cap, stress) in GOVERNOR.items():
        item(kid, "Precision Governor Kit" if kid.startswith("precision") else "Governor Kit",
             "A governor that _caps the speed_ a machine works at and saves stress.", "When right-clicked on a Workshop machine",
             "The machine makes progress at no more than %d RPM however fast the shaft turns; stress x%.2f. Occupies the kit slot of its kind (one Governor Kit)." % (cap, stress))
    kv += [(k("upgrade.goggles.servo"), "minimum speed %s%%, stress %s"), (k("upgrade.goggles.governor"), "speed capped at %s RPM, stress %s"),
           (k("info.hardware.upgrade.servo"), "A Servo Kit is fitted by right-clicking a Workshop machine. The Servo Kit lowers the machine's minimum RPM to %d%%%% of its own (the Precision Servo Kit to %d%%%%) for stress x%.2f (x%.2f), so a machine still works on a slow shaft. It takes the slot of its kind (one Servo Kit per machine); remove it with sneak and an empty hand." % (50, 25, 1.15, 1.10)),
           (k("info.hardware.upgrade.governor"), "A Governor Kit is fitted by right-clicking a Workshop machine. Progress is made at no more than %d RPM however fast the shaft turns (the Precision Governor Kit %d RPM) and the stress is x%.2f (x%.2f): useful on a fast shared shaft, since a capped machine stops costing stress for speed it cannot use. Remove it with sneak and an empty hand." % (64, 128, 0.65, 0.50)),
           (k("one_way_valve.holding"), "Holding:"), (k("one_way_valve.flows"), "Flows %s")]
    kv += [(k("multimeter.header"), "Multimeter: %s"), (k("multimeter.speed"), "Speed: %s RPM"),
           (k("multimeter.impact"), "Uses %s su"), (k("multimeter.capacity"), "Provides %s su"),
           (k("multimeter.load"), "Network load: %s%% (%s blocks)"), (k("multimeter.load_none"), "Network with no source (%s blocks)"),
           (k("multimeter.overstressed"), "Overstressed!"), (k("multimeter.fluid"), "%s: %s / %s mB (%s%%)"),
           (k("multimeter.pipe"), "%s in the pipe, pressure %s of %s"), (k("multimeter.heat"), "Burner heat: %s"),
           (k("multimeter.signal"), "Redstone signal: %s"),
           (k("thermometer.header"), "Thermometer: %s"), (k("thermometer.furnace"), "Temperature: %s \u00b0C (%s)"),
           (k("thermometer.target"), "Heading for: %s \u00b0C"), (k("thermometer.burner"), "Burner: %s \u00b0C (%s)"),
           (k("thermometer.burner_below"), "Burner below: %s \u00b0C (%s)"), (k("thermometer.cold"), "Cold: %s \u00b0C (%s)"),
           (k("thermometer.fluid"), "%s: %s \u00b0C"), (k("thermometer.ambient"), "Ambient: %s \u00b0C"),
           (k("pressure_probe.header"), "Pressure Probe: %s"), (k("pressure_probe.none"), "Nothing to read: aim at a tank, a fluid machine or a pipe"),
           (k("pressure_probe.pipe"), "Pipe pressure: %s of %s (%s%%)"), (k("pressure_probe.flowing"), "Flowing: %s"),
           (k("pressure_probe.fluid"), "Fluid: %s"), (k("pressure_probe.fill"), "Fill: %s / %s mB (%s%%)"),
           (k("pressure_probe.boiler"), "Boiler heat %s, %s engines"),
           (k("rangefinder.eye"), "Distance: %s blocks"), (k("rangefinder.mark"), "From the mark: %s blocks (east %s, up %s, south %s)"),
           (k("rangefinder.marked"), "Marked %s %s %s"), (k("rangefinder.cleared"), "Mark cleared"),
           (k("rangefinder.nothing"), "Nothing in range (%s blocks)"),
           (k("gyro_compass.heading"), "Heading: %s\u00b0 %s"), (k("gyro_compass.pitch"), "Pitch: %s\u00b0, %s blocks above the sea"),
           (k("gyro_compass.ship_heading"), "Sub-level heading: %s\u00b0 %s"), (k("gyro_compass.tilt"), "Tilt from level: %s\u00b0"),
           (k("gyro_compass.speed"), "Speed: %s m/s"), (k("gyro_compass.not_moving"), "This block is not on a Sable sub-level: world heading shown")]
    for name in ("smouldering", "fading", "kindled", "seething", "ultra"):
        kv.append((k("gadget.heat." + name), name.capitalize()))
    for name in ("chilled", "frozen", "cryogenic", "absolute"):
        kv.append((k("gadget.cold." + name), name.capitalize()))
    for name in ("north", "northeast", "east", "southeast", "south", "southwest", "west", "northwest"):
        kv.append((k("gadget.point." + name), name.capitalize()))
    info = {
        "multimeter": "The Multimeter reads any block you right-click, machines included, without goggles: speed, the stress it adds or provides, how loaded its network is, the goggle readout (progress, fluids, heat, fitted upgrades), the fluid or pipe pressure, the Blaze Burner heat and the redstone signal. It is made from a Circuit Board, an LED, two Resistors, a Diode and a brass plate. It prints chat lines, once per half second.",
        "infrared_thermometer": "The Infrared Thermometer gives a temperature in degrees C: a Foundry furnace's real temperature and its target, a Blaze Burner's heat as degrees (Smouldering 400, Fading 600, Kindled 800, Seething 1400, Ultra 1700), a Cold Plate's cold level (Chilled 0, Frozen -40, Cryogenic -150, Absolute -250) and the fluid in a tank. It needs a Thermopile.",
        "pressure_probe": "The Pressure Probe reads a tank's fluid and fill (a boiler tank also its heat and engines) or a Create pipe's pressure out of 1024, the same reading as the Pressure Gauge block. It needs a Pressure Sensor and a Nozzle Tip.",
        "laser_rangefinder": "The Laser Rangefinder gives the distance to a block (up to %d blocks in the air). Sneak-click a block to mark it: later reads add the distance from the mark and the offsets east, up and south; sneak-click the air to clear it. Distances go through Sable, so a block on a sub-level reads as its world position. It needs a Laser Diode, a Photodiode, an Accelerometer and an Optic Lens." % RANGE,
        "gyro_compass": "The Gyro Compass gives your heading, pitch and the height above the sea when used in the air. On a block of a Sable sub-level it gives that sub-level's heading, its tilt from level and its speed; without Sable it is a plain compass. It needs a Gyroscope, a Hall Sensor, a Radio Antenna and a Compass.",
        "one_way_valve": "The One-Way Valve is a check valve: fluid enters at the back and leaves at the front (the arrow shows the way), never the other way. It holds %d mB and pushes up to %d mB per second. It needs a Check Valve and a Diaphragm." % (VALVE_BUFFER, VALVE_FLOW),
        "fibre_light_pipe": "The Fibre Light Pipe glows with the strongest redstone signal reaching it, or one less than a neighbouring pipe, so a signal's light can be led up to 15 blocks through a thin pipe. It gives no signal of its own. It needs Fibre Optic Strands and an LED; three come from one craft.",
    }
    for iid, text in info.items():
        kv.append((k("info.components.gadget." + iid), text))
    cmd = [sys.executable, str(ROOT / "tools/lang_add.py")] + ["%s=%s" % pair for pair in kv]
    out = subprocess.run(cmd, capture_output=True, text=True)
    print(out.stdout.strip().splitlines()[-1] if out.stdout.strip() else out.stderr.strip())
    return out.returncode


def main():
    files = recipes()
    errors = check(files)
    if errors:
        print("gen_gadgets: FAILED\n  " + "\n  ".join(errors))
        return 1
    for rid, data in files.items():
        X.write_json(RECIPES / (rid + ".json"), data)
    for path in RECIPES.glob("*.json"):
        if path.stem not in files:
            path.unlink()
    assets()
    rc = lang()
    print("gen_gadgets: %d recipes, %d icons, 2 blocks" % (len(files), len(ICONS) + 2))
    return rc


if __name__ == "__main__":
    sys.exit(main())
