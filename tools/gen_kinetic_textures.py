#!/usr/bin/env python3
"""Generates the Kinetic tier's textures by recolouring Create's (and vanilla's) into steel.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_kinetic_textures.py [path/to/minecraft_client.jar]

Create's jar and the Minecraft client jar are found in the Gradle cache (the client jar can be passed as the first
argument). Each texture is a Texture(...) entry in TEXTURES: a source ("create:assets/create/..." for Create's jar,
otherwise a Minecraft client jar path), the ramps and the output path under assets/createevenmorerecipes/textures/.
Later stages extend the tier by adding entries to TEXTURES; the output PNGs are committed.

Recolouring maps each opaque pixel's luminance (stretched to the source's own min/max) onto a ramp, so the source's
shading and pixel pattern (including a connected-texture sheet's tiles) survive. Sources with two materials, such as
Create's casings (grey frame, wooden panel), pass two ramps: `warm` for the saturated (wooden or brass) pixels and
`neutral` for the grey ones; each group is stretched on its own. With one ramp every pixel uses it.

STEEL is derived from this mod's own item/steel_sheet.png: its distinct colours sorted by luminance and spread evenly
along the ramp, so the Kinetic tier matches Steel. GUNMETAL is the dark end of it, for panels and bolts.
"""

import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
CREATE_JARS = [p for p in sorted((Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create").glob(
    "create-1.21.1/*/*/create-1.21.1-*.jar")) if not p.name.endswith("-sources.jar")]


# --------------------------------------------------------------------------------------------------------------------
# Ramps: (position 0..1, (r, g, b)) stops, interpolated linearly
# --------------------------------------------------------------------------------------------------------------------

def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def ramp_from_image(path):
    """A ramp from an image's distinct opaque colours, darkest first, evenly spaced."""
    img = Image.open(path).convert("RGBA")
    colours = sorted({p[:3] for p in img.getdata() if p[3] > 0}, key=luminance)
    return [(i / (len(colours) - 1), c) for i, c in enumerate(colours)]


def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def ramp_slice(ramp, lo, hi, stops=6):
    """The part of a ramp between two positions, stretched back over 0..1."""
    return [(i / (stops - 1), ramp_colour(ramp, lo + (hi - lo) * i / (stops - 1))) for i in range(stops)]


# Cool blue-grey steel (about (32,34,38) to (154,166,184)), straight from the Steel Sheet.
STEEL = ramp_from_image(ASSETS / "item/steel_sheet.png")
# The dark half of it: the casing's inset panel, a mechanism's bolt.
GUNMETAL = ramp_slice(STEEL, 0.0, 0.55)
# Dark ember red, for the Compressed Combustion Engine (the Blazesteel look: a dark crimson body).
EMBER = [(0.0, (22, 9, 9)), (0.35, (58, 20, 18)), (0.7, (104, 34, 28)), (1.0, (168, 66, 50))]


# Indicator lamps for the transmission blocks (stretched over the source's red indicator pixels).
GREEN = [(0.0, (8, 40, 12)), (0.5, (30, 150, 50)), (1.0, (120, 255, 130))]
RED = [(0.0, (60, 5, 5)), (0.5, (170, 20, 20)), (1.0, (255, 90, 70))]
AMBER = [(0.0, (60, 30, 0)), (0.5, (190, 110, 10)), (1.0, (255, 200, 60))]
BLUE = [(0.0, (8, 20, 60)), (0.5, (30, 90, 190)), (1.0, (120, 190, 255))]
MAGENTA = [(0.0, (50, 8, 55)), (0.5, (170, 40, 180)), (1.0, (255, 130, 255))]


class Texture:
    """One output: `source` (jar path), the output path under textures/, and the ramps.

    warm: ramp for saturated pixels (wood, brass); neutral: ramp for grey ones. Leave neutral out to use one ramp.
    warm=None (with a neutral ramp) keeps the saturated pixels as they are, e.g. a furnace's flames.
    indicator: a ramp for the source's red indicator-lamp pixels (Create's Gearshift and Clutch), which are left out
    of the other ramps' ranges and recoloured on their own.
    """

    def __init__(self, out, source, warm, neutral=None, indicator=None):
        self.out = out
        self.source = source
        self.warm = warm
        self.neutral = neutral
        self.indicator = indicator


def is_warm(p):
    """Wooden and brass pixels run red over blue; Create's greys don't."""
    return p[0] - p[2] >= 10


def is_indicator(p):
    """Create's Gearshift/Clutch lamp pixels: almost pure red (the wooden panel's green channel is much higher)."""
    return p[1] < 0x10 and p[0] >= 0x28


def recolour(img, warm, neutral=None, indicator=None):
    img = img.convert("RGBA")
    src = img.load()
    groups = {True: [], False: []}
    lamp = []
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] > 0:
                if indicator and is_indicator(p):
                    lamp.append(luminance(p))
                else:
                    groups[is_warm(p) if neutral else True].append(luminance(p))
    ranges = {k: (min(v), max(v)) for k, v in groups.items() if v}
    lamp_range = (min(lamp), max(lamp)) if lamp else (0.0, 1.0)
    out = Image.new("RGBA", img.size)
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                px[x, y] = (0, 0, 0, 0)
                continue
            if indicator and is_indicator(p):
                t = (luminance(p) - lamp_range[0]) / ((lamp_range[1] - lamp_range[0]) or 1.0)
                px[x, y] = ramp_colour(indicator, t) + (p[3],)
                continue
            key = is_warm(p) if neutral else True
            if (warm if key else neutral) is None:
                px[x, y] = p
                continue
            lo, hi = ranges[key]
            t = (luminance(p) - lo) / ((hi - lo) or 1.0)
            ramp = warm if key else neutral
            px[x, y] = ramp_colour(ramp, t) + (p[3],)
    return out


# --------------------------------------------------------------------------------------------------------------------
# Textures. "create:" sources come from Create's jar, the rest from the Minecraft client jar.
# --------------------------------------------------------------------------------------------------------------------

TEXTURES = [
    # Kinetic Mechanism: Create's Precision Mechanism in steel, the axle bolt in gunmetal.
    Texture("item/kinetic_mechanism.png", "create:assets/create/textures/item/precision_mechanism.png", STEEL, GUNMETAL),
    Texture("item/incomplete_kinetic_mechanism.png", "create:assets/create/textures/item/incomplete_precision_mechanism.png",
            STEEL, GUNMETAL),
    # Steel Casing and its 8x8 connected-texture sheet: a steel frame around a gunmetal panel.
    Texture("block/steel_casing.png", "create:assets/create/textures/block/andesite_casing.png", GUNMETAL, STEEL),
    Texture("block/steel_casing_connected.png", "create:assets/create/textures/block/andesite_casing_connected.png",
            GUNMETAL, STEEL),
    # Encased cogwheel sides (the small one's sheet is two stacked tiles; the large one uses it as a plain texture).
    Texture("block/steel_encased_cogwheel_side.png",
            "create:assets/create/textures/block/andesite_encased_cogwheel_side.png", GUNMETAL, STEEL),
    Texture("block/steel_encased_cogwheel_side_connected.png",
            "create:assets/create/textures/block/andesite_encased_cogwheel_side_connected.png", GUNMETAL, STEEL),
    # The shaft hole seen at the open ends of an encased shaft or cogwheel, and the casing's end grain.
    Texture("block/steel_casing_opening.png", "create:assets/create/textures/block/gearbox.png", GUNMETAL, STEEL),
    Texture("block/steel_casing_end.png", "assets/minecraft/textures/block/stripped_spruce_log_top.png", GUNMETAL),
    # Steel Sail: Create's canvas in steel over a gunmetal frame.
    Texture("block/steel_sail_canvas.png", "create:assets/create/textures/block/sail/canvas_white.png", STEEL),
    Texture("block/steel_sail_frame.png", "create:assets/create/textures/block/sail/frame.png", GUNMETAL),
]

# Combustion Engines: a furnace and a blast furnace in steel (Compressed: dark ember). The lit front keeps the flames.
for prefix, body in (("combustion_engine", STEEL), ("compressed_combustion_engine", EMBER)):
    TEXTURES += [
        Texture("block/%s_front.png" % prefix, "assets/minecraft/textures/block/furnace_front.png", body),
        Texture("block/%s_front_lit.png" % prefix, "assets/minecraft/textures/block/furnace_front_on.png", None, body),
        Texture("block/%s_side.png" % prefix, "assets/minecraft/textures/block/blast_furnace_side.png", body),
        Texture("block/%s_top.png" % prefix, "assets/minecraft/textures/block/blast_furnace_top.png", body),
    ]

# Transmission blocks (Ratio Gearbox, Kinetic Governor, Overload Breaker): Create's Gearshift / Clutch side textures
# with a gunmetal panel in a steel frame and a lamp. The resting lamp is the dark half of its ramp, the active one is
# bright, so the state reads at a glance. (The Gearshift has two lamp columns, the Clutch a bar across the middle.)
GEARSHIFT_OFF = "create:assets/create/textures/block/gearshift_off.png"
GEARSHIFT_ON = "create:assets/create/textures/block/gearshift_on.png"
CLUTCH_ON = "create:assets/create/textures/block/clutch_on.png"
TEXTURES += [
    Texture("block/ratio_gearbox_side.png", GEARSHIFT_OFF, GUNMETAL, STEEL, ramp_slice(BLUE, 0.0, 0.7)),
    Texture("block/ratio_gearbox_side_reversed.png", GEARSHIFT_ON, GUNMETAL, STEEL, MAGENTA),
    Texture("block/kinetic_governor_side.png", GEARSHIFT_OFF, GUNMETAL, STEEL, ramp_slice(GREEN, 0.0, 0.7)),
    Texture("block/kinetic_governor_side_throttled.png", GEARSHIFT_ON, GUNMETAL, STEEL, AMBER),
    Texture("block/overload_breaker_side.png", CLUTCH_ON, GUNMETAL, STEEL, GREEN),
    Texture("block/overload_breaker_side_tripped.png", CLUTCH_ON, GUNMETAL, STEEL, RED),
]

# --- steel actors ---
# Steel Drill, Saw, Harvester and Plough: casings and gearboxes like the Steel Casing, the moving parts in plain steel.
# (The animated Saw blade needs its .mcmeta copied by hand: the script only writes the PNG.)
CB = "create:assets/create/textures/block/"
MC = "assets/minecraft/textures/block/"
TEXTURES += [
    Texture("block/steel_casing_short.png", CB + "andesite_casing_short.png", GUNMETAL, STEEL),
    Texture("block/steel_casing_very_short.png", CB + "andesite_casing_very_short.png", GUNMETAL, STEEL),
    Texture("block/steel_gearbox_top.png", CB + "gearbox_top.png", GUNMETAL, STEEL),
    Texture("block/steel_encased_chain_drive.png", CB + "encased_chain_drive.png", GUNMETAL, STEEL),
    Texture("block/steel_drill_top.png", CB + "mechanical_drill_top.png", GUNMETAL, STEEL),
    Texture("block/steel_anvil.png", MC + "anvil.png", STEEL),
    Texture("block/steel_polished.png", MC + "polished_andesite.png", STEEL),
    Texture("block/steel_saw_top.png", CB + "mechanical_saw_top.png", GUNMETAL, STEEL),
    Texture("block/steel_saw_top_no_slot.png", CB + "mechanical_saw_top_no_slot.png", GUNMETAL, STEEL),
    Texture("block/steel_stonecutter_saw.png", MC + "stonecutter_saw.png", STEEL),
    Texture("block/steel_static_saw.png", CB + "static_saw.png", STEEL),
    Texture("block/steel_harvester.png", CB + "harvester.png", STEEL),
]


# Stress storage (Flywheel Accumulator, Compressed Flywheel Accumulator, Clockwork Spring): the flywheel's rim is
# Create's brass flywheel in steel (Compressed: ember); the Compressed frame is Create's casing in ember.
EMBER_DARK = ramp_slice(EMBER, 0.0, 0.6)
TEXTURES += [
    Texture("block/flywheel_accumulator_rim.png", "create:assets/create/textures/block/flywheel.png", STEEL, GUNMETAL),
    Texture("block/compressed_flywheel_accumulator_rim.png", "create:assets/create/textures/block/flywheel.png", EMBER,
            EMBER_DARK),
    Texture("block/compressed_flywheel_accumulator_casing.png", "create:assets/create/textures/block/andesite_casing.png",
            EMBER_DARK, EMBER),
]


# --------------------------------------------------------------------------------------------------------------------
# Drawn textures: the accumulators' lamp strips and flywheel faces, the spring's coil, the Lubricator's oil window and
# the Kinetic Monitor's screen. Each is drawn on a 16x16 canvas with the same ramps, so they sit with the recolours.
# --------------------------------------------------------------------------------------------------------------------

def rgba(ramp, t):
    return ramp_colour(ramp, t) + (255,)


def lamp_strip(body, lamp_on, level):
    """A frame post's outward face: four lamp segments up the strip at UV (0..3, 2..14), the lowest `level` lit."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rgba(body, 0.45 + 0.12 * ((x * 7 + y * 3) % 4 == 0) - 0.1 * (x % 4 == 3))
    for seg in range(1, 5):
        top = 14 - 3 * seg
        for x in range(3):
            px[x, top] = rgba(body, 0.08)
            for dy in (1, 2):
                if seg <= level:
                    px[x, top + dy] = rgba(lamp_on, 0.95 if x == 1 else 0.7 - 0.15 * (dy == 2))
                else:
                    px[x, top + dy] = rgba(body, 0.18 if x == 1 else 0.12)
    return img


def disc_face(rim_ramp, web_ramp):
    """A flywheel's flat face: a bright rim, a groove, four spokes over a web, and a dark hub round the shaft."""
    import math
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x + .5 - 8, y + .5 - 8
            d = math.hypot(dx, dy)
            ang = math.degrees(math.atan2(dy, dx)) % 90
            # The face shows UV 3.5..12.5, so the rim starts just inside its edge.
            if d > 3.7:
                c = rgba(rim_ramp, 0.9 if (x + y) % 3 else 0.72)
            elif d > 3.0:
                c = rgba(web_ramp, 0.08)
            elif d > 1.3:
                c = rgba(rim_ramp, 0.6) if ang < 20 or ang > 70 else rgba(web_ramp, 0.35)
            else:
                c = rgba(web_ramp, 0.15)
            px[x, y] = c
    return img


def coil_side(ramp):
    """The spring drum's side: a tightly wound band, light coils with dark gaps on a slant."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            k = (y + x // 4) % 3
            px[x, y] = rgba(ramp, (0.9, 0.55, 0.12)[k] - 0.08 * (x % 4 == 0))
    return img


def spiral_face(ramp):
    """The spring drum's end: a flat spiral wound round the arbor."""
    import math
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x + .5 - 8, y + .5 - 8
            r = math.hypot(dx, dy)
            a = (math.atan2(dy, dx) / (2 * math.pi)) % 1.0
            if r < 1.6:
                px[x, y] = rgba(ramp, 0.25)
            elif r > 7:
                px[x, y] = rgba(ramp, 0.5)
            else:
                band = (r - 1.6 - a * 1.6) % 1.6
                px[x, y] = rgba(ramp, 0.88 if band < 0.75 else 0.15)
    return img


def casing_with_window(casing, glass, oiled):
    """The Lubricator's side: the steel casing with a sight glass; oiled, it shows amber oil with a glint."""
    img = casing.copy()
    px = img.load()
    for y in range(3, 13):
        for x in range(5, 11):
            if x in (5, 10) or y in (3, 12):
                px[x, y] = rgba(GUNMETAL, 0.05)
            elif oiled:
                t = 0.35 + 0.5 * (12 - y) / 9
                px[x, y] = rgba(OIL, t)
            else:
                px[x, y] = rgba(glass, 0.12 + 0.12 * ((x + y) % 5 == 0))
    if oiled:
        for x, y in ((7, 5), (7, 6), (8, 5), (6, 9)):
            px[x, y] = (255, 236, 170, 255)
    return img


def monitor_screen(casing):
    """The Kinetic Monitor's side: a dark screen in the casing with a usage graph under a red capacity line."""
    img = casing.copy()
    px = img.load()
    graph = [9, 8, 8, 7, 8, 6, 5, 6, 7, 6]
    for y in range(3, 13):
        for x in range(3, 13):
            if x in (3, 12) or y in (3, 12):
                px[x, y] = rgba(GUNMETAL, 0.05)
                continue
            px[x, y] = (10, 16, 18, 255)
            gx = graph[x - 3] if 0 <= x - 3 < len(graph) else 8
            if y == 4:
                px[x, y] = (190, 40, 30, 255) if x % 2 else (10, 16, 18, 255)
            elif y == gx:
                px[x, y] = (110, 255, 140, 255)
            elif y > gx:
                px[x, y] = (24, 70, 40, 255)
    return img


OIL = [(0.0, (60, 34, 6)), (0.5, (184, 134, 43)), (1.0, (246, 205, 110))]
LAMP_GREEN = [(0.0, (10, 50, 16)), (0.5, (40, 170, 70)), (1.0, (150, 255, 160))]


def write_drawn(create):
    casing = recolour(Image.open(io.BytesIO(create.read("assets/create/textures/block/andesite_casing.png"))),
                      GUNMETAL, STEEL)
    drawn = {}
    for level in range(5):
        drawn["block/flywheel_accumulator_lamp_%d.png" % level] = lamp_strip(GUNMETAL, LAMP_GREEN, level)
        drawn["block/compressed_flywheel_accumulator_lamp_%d.png" % level] = lamp_strip(EMBER_DARK, AMBER, level)
    drawn["block/flywheel_accumulator_disc.png"] = disc_face(STEEL, GUNMETAL)
    drawn["block/compressed_flywheel_accumulator_disc.png"] = disc_face(EMBER, EMBER_DARK)
    drawn["block/clockwork_spring_coil.png"] = coil_side(STEEL)
    drawn["block/clockwork_spring_end.png"] = spiral_face(STEEL)
    drawn["block/lubricator_side.png"] = casing_with_window(casing, GUNMETAL, False)
    drawn["block/lubricator_side_oiled.png"] = casing_with_window(casing, GUNMETAL, True)
    drawn["block/kinetic_monitor_side.png"] = monitor_screen(casing)
    for out, img in drawn.items():
        dest = ASSETS / out
        dest.parent.mkdir(parents=True, exist_ok=True)
        img.save(dest)
        print("wrote", dest.relative_to(ROOT))


# --- heater + bearing ---
# Friction Heater: a blast furnace's vented sides in steel, and a glowstone-patterned heating coil on top (dark while
# cold, an orange-to-yellow glow while kindled; the lit model also gives the face block light).
COIL_HOT = [(0.0, (70, 14, 6)), (0.4, (200, 60, 12)), (0.75, (255, 140, 30)), (1.0, (255, 224, 110))]
TEXTURES += [
    Texture("block/friction_heater_side.png", "assets/minecraft/textures/block/blast_furnace_side.png", STEEL),
    Texture("block/friction_heater_coil.png", "assets/minecraft/textures/block/glowstone.png", GUNMETAL),
    Texture("block/friction_heater_coil_lit.png", "assets/minecraft/textures/block/glowstone.png", COIL_HOT),
]
# Steel Mechanical Bearing: Create's wooden-and-stone bearing in gunmetal and steel (top plate, side).
TEXTURES += [
    Texture("block/steel_mechanical_bearing_side.png", "create:assets/create/textures/block/mechanical_bearing_side.png",
            GUNMETAL, STEEL),
    Texture("block/steel_bearing_top.png", "create:assets/create/textures/block/bearing_top.png", GUNMETAL, STEEL),
]

# --- movers ---
# Steel Mechanical Piston, Steel Rope Pulley and Steel Gantry Carriage: Create's wooden-and-andesite parts in gunmetal
# (the wood) and steel (the stone). Their casing sides reuse steel_casing / steel_casing_opening; the piston head,
# poles, rope, magnet and gantry shafts stay Create's.
TEXTURES += [
    Texture("block/steel_mechanical_piston_casing.png", "create:assets/create/textures/block/andesite_casing_piston.png",
            GUNMETAL, STEEL),
    Texture("block/steel_mechanical_piston_bottom.png", "create:assets/create/textures/block/piston_bottom.png",
            GUNMETAL, STEEL),
    Texture("block/steel_mechanical_piston_inner.png", "create:assets/create/textures/block/piston_inner.png",
            GUNMETAL, STEEL),
    Texture("block/steel_rope_pulley.png", "create:assets/create/textures/block/rope_pulley.png", GUNMETAL, STEEL),
    Texture("block/steel_gantry_pinion.png", "create:assets/create/textures/block/pinion.png", GUNMETAL, STEEL),
    Texture("block/steel_gantry_pinion_bottom.png", "create:assets/create/textures/block/pinion_bottom.png", GUNMETAL,
            STEEL),
    Texture("block/steel_gantry_carriage_side.png", "create:assets/create/textures/block/windmill_bearing_side.png",
            GUNMETAL, STEEL),
    Texture("block/steel_gantry_cogwheel.png", "create:assets/create/textures/block/cogwheel.png", GUNMETAL, STEEL),
]


# --- goggles ---
# Kinetic Goggles: Create's goggles in steel with amber lenses (item), and the worn 3D model's leather strap in gunmetal.
TEXTURES += [
    Texture("item/kinetic_goggles.png", "create:assets/create/textures/item/goggles.png", STEEL, AMBER),
    Texture("item/kinetic_goggles_model.png", "create:assets/create/textures/item/goggles_model.png", GUNMETAL),
]


# --- wireless ---
# Kinetic Transmitter and Receiver: the antenna is Create's Redstone Link antenna in gunmetal and steel, the transmitter
# arm / receiver dish is Create's Transmitter in steel, and the deck lamp is a redstone lamp (gunmetal, green when linked).
TEXTURES += [
    Texture("block/kinetic_antenna.png", "create:assets/create/textures/block/redstone_antenna.png", GUNMETAL, STEEL),
    Texture("block/kinetic_dish.png", "create:assets/create/textures/item/transmitter.png", STEEL, GUNMETAL),
    Texture("block/kinetic_link_lamp.png", "assets/minecraft/textures/block/redstone_lamp.png", GUNMETAL),
    Texture("block/kinetic_link_lamp_on.png", "assets/minecraft/textures/block/redstone_lamp_on.png", LAMP_GREEN),
]


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    if not jar.exists():
        sys.exit("Minecraft client jar not found: %s (pass its path as the first argument)" % jar)
    if not CREATE_JARS:
        sys.exit("Create's jar not found in the Gradle cache (run ./gradlew build once)")
    with zipfile.ZipFile(jar) as mc, zipfile.ZipFile(CREATE_JARS[-1]) as create:
        for t in TEXTURES:
            if t.source.startswith("create:"):
                img = Image.open(io.BytesIO(create.read(t.source[len("create:"):])))
            else:
                img = Image.open(io.BytesIO(mc.read(t.source)))
            dest = ASSETS / t.out
            dest.parent.mkdir(parents=True, exist_ok=True)
            recolour(img, t.warm, t.neutral, t.indicator).save(dest)
            print("wrote", dest.relative_to(ROOT))
        write_drawn(create)


if __name__ == "__main__":
    main()
