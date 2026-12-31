#!/usr/bin/env python3
"""Small Items (components), chat 1: icons, item models and the machine assets (Pillow + stdlib).

Run from the repo root:  python3 tools/components/gen_components_assets.py   (a rerun changes nothing)
Writes (all generated, never hand-edit):
  textures/item/<part>.png + models/item/<part>.json                       one icon per part (`comp_table.PARTS`), drawn by hand-made pixel code
  models/block/components/<machine>/{block,rotor,item}.json, models/item/<machine>.json, blockstates/<machine>.json,
  loot_table/blocks/<machine>.json                                         the Bits & Bobs machine shape (a Workshop machine), no new block PNGs
Icons are never checked by eye in a run: keep the drawings simple and the palette in `RAMPS`.
"""
import math
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "smallparts"))
import comp_table as T  # noqa: E402
import gen_smallparts_assets as A  # noqa: E402
import gen_smallparts_extras as X  # noqa: E402

ROOT = HERE.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = T.MOD
OUT = X.OUTLINE

# five-step ramps, dark -> light
STEEL = [(0x34, 0x34, 0x3A), (0x6C, 0x6C, 0x74), (0xA6, 0xA6, 0xAE), (0xD3, 0xD3, 0xD9), (0xF2, 0xF2, 0xF5)]
COPPER = [(0x4A, 0x20, 0x10), (0x8A, 0x46, 0x22), (0xC2, 0x6E, 0x3A), (0xE2, 0x94, 0x58), (0xF6, 0xB8, 0x84)]
GOLD = [(0x5A, 0x3E, 0x10), (0x99, 0x72, 0x20), (0xD2, 0xA8, 0x3A), (0xEE, 0xCC, 0x5C), (0xFF, 0xE9, 0x93)]
TAN = [(0x6A, 0x50, 0x30), (0xA6, 0x82, 0x52), (0xD2, 0xB0, 0x78), (0xE6, 0xCC, 0x98), (0xF6, 0xE6, 0xBC)]
BLUE = [(0x0E, 0x20, 0x4A), (0x1C, 0x3E, 0x8A), (0x2E, 0x62, 0xC8), (0x5A, 0x8E, 0xE6), (0x96, 0xB8, 0xF4)]
RED = [(0x4A, 0x08, 0x0C), (0x8A, 0x14, 0x1C), (0xCC, 0x24, 0x2C), (0xF0, 0x58, 0x58), (0xFF, 0x9C, 0x9C)]
GREEN = [(0x0A, 0x30, 0x1A), (0x14, 0x5A, 0x2C), (0x20, 0x8A, 0x42), (0x3A, 0xB0, 0x5C), (0x7A, 0xD8, 0x8C)]
BLACK = [(0x0C, 0x0C, 0x10), (0x1C, 0x1C, 0x24), (0x30, 0x30, 0x3A), (0x4C, 0x4C, 0x58), (0x72, 0x72, 0x80)]
GLASS = [(0x4A, 0x78, 0x88), (0x86, 0xB8, 0xC8), (0xB4, 0xDC, 0xE8), (0xDC, 0xF2, 0xF8), (0xFF, 0xFF, 0xFF)]
WHITE = [(0x90, 0x8C, 0x84), (0xC4, 0xC0, 0xB8), (0xE8, 0xE4, 0xDC), (0xF6, 0xF2, 0xEA), (0xFF, 0xFF, 0xFF)]


def rect(im, x1, y1, x2, y2, rgb):
    for y in range(y1, y2 + 1):
        for x in range(x1, x2 + 1):
            X.put(im, x, y, rgb)


def box(im, x1, y1, x2, y2, ramp, shade=True):
    """An outlined, shaded rectangle: light on top and left, dark on the bottom."""
    rect(im, x1, y1, x2, y2, OUT)
    for y in range(y1 + 1, y2):
        for x in range(x1 + 1, x2):
            X.put(im, x, y, ramp[3] if (y == y1 + 1 and shade) else ramp[1] if (y == y2 - 1 and shade) else ramp[2])


def disc(im, cx, cy, r_out, r_in, ramp):
    """A (hollow when r_in > 0) outlined disc; light from the upper left."""
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if r_in < d <= r_out:
                edge = d > r_out - 1.0 or d <= r_in + 0.9
                lit = (x - cx) + (y - cy) < -1.5
                X.put(im, x, y, OUT if edge else ramp[3] if lit else ramp[1] if (x - cx) + (y - cy) > 2.5 else ramp[2])


def leads(im, pts):
    for x1, y1, x2, y2 in pts:
        for y in range(y1, y2 + 1):
            for x in range(x1, x2 + 1):
                X.put(im, x, y, STEEL[3])


# ---------------------------------------------------------------- icons
def resistor():
    im = X.new()
    leads(im, [(0, 8, 15, 8)])
    X.put(im, 0, 8, STEEL[2])
    X.put(im, 15, 8, STEEL[2])
    box(im, 3, 5, 12, 11, TAN)
    for x, c in ((5, RED[2]), (7, BLACK[2]), (9, GOLD[3])):          # the colour code
        rect(im, x, 6, x, 10, c)
    rect(im, 11, 6, 11, 10, GOLD[3])
    return im


def capacitor():
    im = X.new()
    leads(im, [(5, 12, 5, 15), (10, 12, 10, 15)])
    box(im, 3, 2, 12, 11, BLUE)
    rect(im, 4, 3, 11, 3, BLUE[4])                                    # the lit top rim
    rect(im, 10, 4, 11, 10, STEEL[3])                                 # the polarity stripe
    for y in (5, 7, 9):
        X.put(im, 10, y, BLACK[1])
        X.put(im, 11, y, BLACK[1])
    rect(im, 4, 6, 7, 7, BLUE[3])
    return im


def inductor_coil():
    im = X.new()
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if 2.6 < d <= 6.9:
                edge = d > 5.9 or d <= 3.6
                turn = int(((math.atan2(y - cy, x - cx) + math.pi) / (2 * math.pi)) * 14) % 2   # alternating winding turns
                if edge and (d > 6.2 or d <= 3.2):
                    X.put(im, x, y, OUT)
                else:
                    X.put(im, x, y, COPPER[3] if turn else COPPER[1] if (x + y) > 15 else COPPER[2])
    leads(im, [(0, 13, 3, 13), (12, 13, 15, 13)])
    return im


def ferrite_magnet():
    im = X.new()
    mask = {(x, y) for x in range(2, 14) for y in range(2, 14) if not (5 <= x <= 10 and y <= 9)}   # a horseshoe
    for x, y in mask:
        edge = any((x + dx, y + dy) not in mask for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        X.put(im, x, y, OUT if edge else BLACK[3] if (x < 8 and y < 11) else BLACK[2] if y < 12 else BLACK[1])
    for y in (3, 4, 5):                                               # the two coloured pole tips
        rect(im, 3, y, 4, y, RED[2] if y > 3 else RED[3])
        rect(im, 11, y, 12, y, STEEL[3] if y > 3 else STEEL[4])
    return im


def fuse():
    im = X.new()
    leads(im, [(0, 8, 2, 8), (13, 8, 15, 8)])
    box(im, 3, 5, 12, 11, GLASS, shade=True)
    rect(im, 5, 8, 10, 8, COPPER[3])                                  # the fuse wire
    X.put(im, 7, 7, COPPER[2])
    X.put(im, 8, 9, COPPER[2])
    for x1, x2 in ((3, 5), (10, 12)):                                 # the metal end caps
        rect(im, x1, 5, x2, 11, OUT)
        rect(im, x1 + (1 if x1 == 3 else 0), 6, x2 - (0 if x1 == 3 else 1), 10, GOLD[2])
        rect(im, x1 + (1 if x1 == 3 else 0), 6, x2 - (0 if x1 == 3 else 1), 6, GOLD[4])
    return im


def bare_pcb():
    im = X.new()
    box(im, 1, 2, 14, 13, GREEN, shade=False)
    for x, y in ((3, 4), (12, 4), (3, 11), (12, 11)):                 # mounting holes
        X.put(im, x, y, OUT)
    for y in (6, 9):                                                  # copper tracks
        rect(im, 4, y, 11, y, COPPER[3])
    rect(im, 7, 4, 7, 11, COPPER[3])
    rect(im, 4, 6, 4, 9, COPPER[3])
    rect(im, 11, 6, 11, 9, COPPER[3])
    for x, y in ((4, 6), (11, 6), (4, 9), (11, 9), (7, 4), (7, 11)):  # gold pads
        X.put(im, x, y, GOLD[3])
    return im


def diode():
    im = X.new()
    leads(im, [(0, 8, 3, 8), (12, 8, 15, 8)])
    box(im, 4, 6, 11, 10, BLACK)
    rect(im, 9, 7, 10, 9, STEEL[3])                                   # the cathode band
    rect(im, 5, 7, 7, 7, BLACK[4])
    return im


def transistor():
    im = X.new()
    leads(im, [(5, 9, 5, 15), (8, 9, 8, 15), (11, 9, 11, 15)])
    for y in range(2, 9):                                             # the black TO-92 dome, flat at the bottom
        half = int(round(5.5 * math.sqrt(max(0.0, 1 - ((8 - y) / 6.4) ** 2)))) if y < 8 else 5
        for x in range(8 - half - 1, 8 + half + 1):
            X.put(im, x, y, OUT if (x in (8 - half - 1, 8 + half) or y == 2 or y == 8) else BLACK[2] if x < 8 else BLACK[1])
    rect(im, 6, 4, 7, 4, BLACK[4])
    rect(im, 5, 6, 10, 6, BLACK[3])
    return im


def led():
    im = X.new()
    leads(im, [(6, 11, 6, 15), (10, 11, 10, 14)])
    for y in range(1, 10):                                            # the red dome
        half = int(round(4.5 * math.sqrt(max(0.0, 1 - ((9 - y) / 8.5) ** 2))))
        for x in range(8 - half - 1, 8 + half + 1):
            X.put(im, x, y, OUT if (x in (8 - half - 1, 8 + half) or y == 1) else RED[3] if (x < 8 and y < 6) else RED[2])
    rect(im, 5, 10, 11, 10, OUT)                                      # the flange
    rect(im, 5, 9, 11, 9, RED[1])
    X.put(im, 6, 3, RED[4])
    X.put(im, 6, 4, RED[4])
    return im


def piezo_element():
    im = X.new()
    disc(im, 7.5, 7.5, 7.0, 0, GOLD)
    disc(im, 7.5, 7.5, 3.8, 0, WHITE)
    leads(im, [(14, 14, 15, 14), (14, 13, 14, 13)])
    X.put(im, 14, 14, COPPER[3])
    X.put(im, 15, 14, COPPER[3])
    return im


def relay():
    im = X.new()
    leads(im, [(4, 13, 4, 15), (7, 13, 7, 15), (10, 13, 10, 15), (13, 13, 13, 15)])
    box(im, 2, 3, 14, 12, BLUE)
    rect(im, 4, 5, 8, 10, BLACK[1])                                   # the coil window
    for y in (6, 8):
        rect(im, 5, y, 7, y, COPPER[3])
    rect(im, 10, 5, 12, 7, WHITE[3])                                  # the label
    rect(im, 10, 9, 12, 9, STEEL[2])
    return im


def circuit_board():
    im = X.new()
    box(im, 0, 1, 15, 14, GREEN, shade=False)
    for y in (5, 11):                                                 # tracks
        rect(im, 2, y, 13, y, COPPER[3])
    rect(im, 8, 3, 8, 12, COPPER[2])
    rect(im, 3, 3, 6, 4, BLACK[1])                                    # a chip
    rect(im, 3, 3, 6, 3, BLACK[3])
    rect(im, 10, 2, 13, 4, BLACK[1])
    for x in (10, 12):
        X.put(im, x, 5, STEEL[3])
    rect(im, 2, 7, 5, 8, BLUE[2])                                     # a capacitor
    rect(im, 2, 7, 5, 7, BLUE[4])
    rect(im, 10, 7, 13, 8, TAN[2])                                    # a resistor
    X.put(im, 11, 7, RED[2])
    X.put(im, 12, 8, GOLD[3])
    rect(im, 3, 12, 6, 13, BLACK[1])
    for x, y in ((2, 10), (13, 10), (7, 9)):
        X.put(im, x, y, GOLD[3])
    return im


# ---------------------------------------------------------------- chat 2 icons: mechanical, drive, fluid and heat parts
BRASS = [(0x5A, 0x44, 0x12), (0x9A, 0x7A, 0x24), (0xD0, 0xA8, 0x40), (0xEC, 0xCC, 0x62), (0xFF, 0xEC, 0x9C)]
ALUM = STEEL
RUBBER = [(0x10, 0x10, 0x12), (0x24, 0x24, 0x2A), (0x3A, 0x3A, 0x44), (0x58, 0x58, 0x64), (0x7C, 0x7C, 0x8A)]


def ring(im, cx, cy, r_out, r_in, ramp):
    disc(im, cx, cy, r_out, r_in, ramp)


def teeth(im, cx, cy, r, n, ramp):
    for i in range(n):
        a = 2 * math.pi * i / n
        x, y = int(round(cx + math.cos(a) * r)), int(round(cy + math.sin(a) * r))
        X.put(im, x, y, ramp[3])


def escapement():
    im = X.new()
    disc(im, 7.5, 9.5, 5.2, 2.0, STEEL)
    teeth(im, 7.5, 9.5, 6.4, 10, STEEL)
    # the anchor on top: a brass arc with two pallets
    rect(im, 3, 1, 12, 2, OUT)
    rect(im, 4, 2, 11, 2, BRASS[3])
    rect(im, 3, 3, 4, 5, OUT)
    rect(im, 11, 3, 12, 5, OUT)
    rect(im, 3, 3, 3, 4, BRASS[2])
    rect(im, 12, 3, 12, 4, BRASS[1])
    X.put(im, 7, 9, BRASS[3])
    X.put(im, 8, 9, BRASS[2])
    return im


def cam():
    im = X.new()
    # an eccentric lobed disc on a rod
    for y in range(16):
        for x in range(16):
            dx, dy = x - 6.0, y - 8.0
            d = math.hypot(dx, dy)
            reach = 3.6 + 3.2 * max(0.0, math.cos(math.atan2(dy, dx)))
            if d <= reach and d > 1.2:
                edge = d > reach - 1.0
                X.put(im, x, y, OUT if edge else STEEL[3] if dx + dy < -1 else STEEL[1] if dx + dy > 3 else STEEL[2])
    rect(im, 5, 7, 6, 8, OUT)
    X.put(im, 6, 7, BRASS[3])
    rect(im, 13, 7, 15, 8, STEEL[3])
    return im


def ratchet():
    im = X.new()
    disc(im, 7.5, 8.5, 5.0, 1.8, STEEL)
    for i, (x, y) in enumerate(((7, 2), (11, 4), (13, 8), (11, 12), (7, 14), (3, 12), (1, 8), (3, 4))):
        X.put(im, x, y, STEEL[3])
        X.put(im, x + (1 if x < 8 else -1) * 0, y + (1 if y < 8 else 0), OUT)
    rect(im, 11, 1, 14, 2, OUT)                                       # the pawl
    rect(im, 11, 1, 13, 1, BRASS[3])
    X.put(im, 14, 2, BRASS[1])
    X.put(im, 10, 3, OUT)
    return im


def governor_weight():
    im = X.new()
    rect(im, 7, 0, 8, 6, STEEL[3])                                    # the arm
    X.put(im, 7, 0, OUT)
    X.put(im, 8, 0, OUT)
    disc(im, 7.5, 10.0, 5.0, 0, BRASS)                                # the bob
    rect(im, 5, 8, 6, 9, BRASS[4])
    X.put(im, 7, 7, OUT)
    X.put(im, 8, 7, OUT)
    X.put(im, 7, 6, STEEL[2])
    X.put(im, 8, 6, STEEL[1])
    return im


def clutch_plate():
    im = X.new()
    disc(im, 7.5, 7.5, 7.0, 2.4, RUBBER)
    disc(im, 7.5, 7.5, 5.2, 3.6, BRASS)
    for i in range(8):                                                # radial friction slots
        a = 2 * math.pi * i / 8
        X.put(im, int(round(7.5 + math.cos(a) * 6)), int(round(7.5 + math.sin(a) * 6)), OUT)
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        X.put(im, x, y, STEEL[2])
    return im


def planetary_gear_set():
    im = X.new()
    disc(im, 7.5, 7.5, 7.0, 5.4, STEEL)                               # the ring gear
    teeth(im, 7.5, 7.5, 5.0, 14, STEEL)
    disc(im, 7.5, 7.5, 2.0, 0, BRASS)                                 # the sun
    for x, y in ((7, 3), (11, 9), (3, 9)):                            # three planets
        disc(im, x + 0.5, y + 0.5, 1.6, 0, COPPER)
    return im


def servo_motor():
    im = X.new()
    box(im, 1, 4, 11, 12, BLUE)                                       # the can
    rect(im, 3, 5, 9, 5, BLUE[4])
    box(im, 11, 6, 13, 10, STEEL)                                     # the end bell
    rect(im, 14, 8, 15, 8, STEEL[4])                                  # the output shaft
    rect(im, 14, 7, 15, 7, OUT)
    rect(im, 14, 9, 15, 9, OUT)
    rect(im, 3, 1, 8, 3, GREEN[2])                                    # the controller board on top
    rect(im, 3, 1, 8, 1, OUT)
    rect(im, 4, 2, 5, 2, GOLD[3])
    X.put(im, 7, 2, RED[3])
    rect(im, 3, 7, 8, 8, BLUE[3])
    return im


def stepper_motor():
    im = X.new()
    box(im, 3, 3, 12, 12, BLACK)                                      # a square frame with a round bore
    disc(im, 7.5, 7.5, 3.2, 0, STEEL)
    disc(im, 7.5, 7.5, 1.2, 0, BRASS)
    for x, y in ((4, 4), (11, 4), (4, 11), (11, 11)):
        X.put(im, x, y, STEEL[3])
    rect(im, 13, 7, 15, 8, STEEL[3])
    rect(im, 0, 6, 2, 6, COPPER[3])                                   # winding leads
    rect(im, 0, 9, 2, 9, RED[3])
    return im


def check_valve():
    im = X.new()
    box(im, 1, 5, 14, 11, BRASS)                                      # the body
    rect(im, 0, 6, 0, 10, STEEL[2])
    rect(im, 15, 6, 15, 10, STEEL[2])
    rect(im, 6, 6, 6, 10, OUT)                                        # the seat
    for y in range(6, 11):                                            # the flap and its spring
        X.put(im, 8 + (y - 6) // 2, y, STEEL[3])
    for x in (10, 12):
        X.put(im, x, 7, STEEL[2])
        X.put(im, x + 1, 9, STEEL[2])
    X.put(im, 3, 8, GREEN[3])
    X.put(im, 4, 8, GREEN[3])
    return im


def diaphragm():
    im = X.new()
    disc(im, 7.5, 7.5, 7.0, 0, RUBBER)
    disc(im, 7.5, 7.5, 5.0, 0, BLACK)
    disc(im, 7.5, 7.5, 3.0, 0, RUBBER)
    rect(im, 6, 6, 9, 9, STEEL[2])
    rect(im, 6, 6, 7, 6, STEEL[4])
    return im


def nozzle_tip():
    im = X.new()
    rows = {3: (1, 7), 4: (1, 9), 5: (1, 11), 6: (1, 12), 7: (1, 13), 8: (1, 13), 9: (1, 12), 10: (1, 11), 11: (1, 9), 12: (1, 7)}
    for y, (x1, x2) in rows.items():
        for x in range(x1, x2 + 1):
            edge = x in (x1, x2) or y in (3, 12)
            X.put(im, x, y, OUT if edge else BRASS[4] if y <= 5 else BRASS[1] if y >= 10 else BRASS[2])
    rect(im, 13, 7, 14, 8, BLACK[0])                                  # the bore
    for x, y in ((15, 7), (15, 8), (15, 6), (15, 9)):
        X.put(im, x, y, GLASS[2])
    return im


def impeller():
    im = X.new()
    cx = cy = 7.5
    for blade in range(6):                                            # curved vanes
        for r in range(2, 7):
            a = 2 * math.pi * blade / 6 + r * 0.18
            X.put(im, int(round(cx + math.cos(a) * r)), int(round(cy + math.sin(a) * r)), BRASS[3] if blade % 2 else BRASS[2])
            X.put(im, int(round(cx + math.cos(a + 0.35) * r)), int(round(cy + math.sin(a + 0.35) * r)), BRASS[1])
    disc(im, cx, cy, 7.0, 6.0, STEEL)
    disc(im, cx, cy, 2.2, 0, STEEL)
    X.put(im, 7, 7, OUT)
    X.put(im, 8, 8, OUT)
    return im


def filter_element():
    im = X.new()
    box(im, 3, 2, 12, 13, WHITE, shade=False)                         # a pleated cartridge
    for x in range(4, 12, 2):
        rect(im, x, 3, x, 12, WHITE[0])
    rect(im, 2, 1, 13, 2, STEEL[2])                                   # end caps
    rect(im, 2, 13, 13, 14, STEEL[1])
    rect(im, 2, 1, 13, 1, OUT)
    rect(im, 2, 14, 13, 14, OUT)
    return im


def heating_element():
    im = X.new()
    box(im, 1, 6, 14, 9, TAN)                                         # the ceramic former
    for x in range(2, 14, 2):                                         # nichrome turns
        rect(im, x, 5, x, 10, RED[3] if x % 4 == 0 else RED[2])
    rect(im, 0, 7, 0, 8, STEEL[3])
    rect(im, 15, 7, 15, 8, STEEL[3])
    rect(im, 4, 3, 5, 3, RED[4])                                      # a glow
    rect(im, 10, 12, 11, 12, RED[4])
    return im


def pressure_sensor():
    im = X.new()
    box(im, 2, 5, 13, 13, BRASS)
    disc(im, 7.5, 6.5, 3.6, 0, RUBBER)                                # the diaphragm on top
    rect(im, 6, 6, 9, 7, STEEL[3])
    rect(im, 5, 0, 5, 3, STEEL[3])                                    # signal leads
    rect(im, 10, 0, 10, 3, COPPER[3])
    X.put(im, 7, 11, OUT)
    X.put(im, 8, 11, OUT)
    return im



ICONS = {"resistor": resistor, "capacitor": capacitor, "inductor_coil": inductor_coil, "ferrite_magnet": ferrite_magnet,
         "fuse": fuse, "bare_pcb": bare_pcb, "diode": diode, "transistor": transistor, "led": led,
         "piezo_element": piezo_element, "relay": relay, "circuit_board": circuit_board,
         "escapement": escapement, "cam": cam, "ratchet": ratchet, "governor_weight": governor_weight,
         "clutch_plate": clutch_plate, "planetary_gear_set": planetary_gear_set, "servo_motor": servo_motor,
         "stepper_motor": stepper_motor, "check_valve": check_valve, "diaphragm": diaphragm, "nozzle_tip": nozzle_tip,
         "impeller": impeller, "filter_element": filter_element, "heating_element": heating_element,
         "pressure_sensor": pressure_sensor}


# ---------------------------------------------------------------- chat 3 icons: optical, sensor, graded parts
CYAN = [(0x0C, 0x3A, 0x48), (0x16, 0x6A, 0x80), (0x2A, 0xA4, 0xC0), (0x62, 0xD2, 0xE8), (0xB4, 0xF2, 0xFF)]
BEAM = [(0x6A, 0x08, 0x10), (0xB0, 0x14, 0x20), (0xFF, 0x30, 0x30), (0xFF, 0x7A, 0x7A), (0xFF, 0xD8, 0xD8)]


def mirror():
    im = X.new()
    box(im, 2, 1, 13, 14, STEEL)                                      # the frame
    for y in range(3, 13):                                            # the bright glass, a streak of light across it
        for x in range(4, 12):
            X.put(im, x, y, GLASS[4] if abs((x - 4) - (12 - y)) <= 0 else GLASS[3] if abs((x - 4) - (12 - y)) <= 2 else GLASS[2])
    rect(im, 4, 12, 11, 12, GLASS[1])
    return im


def photodiode():
    im = X.new()
    leads(im, [(5, 11, 5, 15), (10, 11, 10, 15)])
    box(im, 3, 5, 12, 11, BLACK)
    disc(im, 7.5, 6.5, 3.4, 0, GLASS)                                 # the lens window
    rect(im, 6, 5, 8, 5, GLASS[4])
    for x, y in ((0, 0), (1, 1), (2, 2)):                             # light arriving
        X.put(im, x, y, BEAM[3] if (x + y) % 2 == 0 else BEAM[2])
    X.put(im, 3, 3, BEAM[4])
    return im


def laser_diode():
    im = X.new()
    leads(im, [(5, 11, 5, 15), (9, 11, 9, 15)])
    box(im, 1, 5, 9, 11, STEEL)                                       # the can
    rect(im, 9, 7, 9, 9, GLASS[3])                                    # the exit window
    rect(im, 10, 8, 15, 8, BEAM[2])                                   # the beam
    rect(im, 10, 7, 15, 7, BEAM[1])
    rect(im, 10, 9, 15, 9, BEAM[1])
    X.put(im, 15, 8, BEAM[4])
    rect(im, 3, 6, 7, 6, STEEL[4])
    return im


def beam_splitter():
    im = X.new()
    box(im, 4, 4, 11, 11, GLASS)                                      # the glass cube
    for i in range(7):                                                # the half-silvered diagonal
        X.put(im, 4 + i, 11 - i, STEEL[4] if i % 2 == 0 else STEEL[3])
    rect(im, 0, 7, 3, 8, BEAM[2])                                     # beam in, and out two ways
    rect(im, 12, 7, 15, 8, BEAM[2])
    rect(im, 7, 12, 8, 15, BEAM[2])
    X.put(im, 0, 7, BEAM[4])
    return im


def fibre_optic_strand():
    im = X.new()
    for x in range(0, 16):                                            # a curved bundle of glass hairs
        y = int(round(8 + 4 * math.sin(x / 15 * math.pi * 1.4)))
        X.put(im, x, y - 1, OUT)
        X.put(im, x, y, GLASS[3])
        X.put(im, x, y + 1, GLASS[1])
        X.put(im, x, y + 2, OUT)
    rect(im, 0, 5, 1, 12, OUT)                                        # sleeve ends
    rect(im, 14, 5, 15, 12, OUT)
    rect(im, 0, 6, 1, 11, BLACK[3])
    rect(im, 14, 6, 15, 11, BLACK[3])
    X.put(im, 15, 8, BEAM[4])
    X.put(im, 15, 9, BEAM[2])
    return im


def hall_sensor():
    im = X.new()
    leads(im, [(4, 11, 4, 15), (7, 11, 7, 15), (10, 11, 10, 15)])
    box(im, 2, 3, 12, 11, BLACK)
    rect(im, 4, 5, 6, 9, RED[2])                                      # a little magnet pole pair
    rect(im, 7, 5, 9, 9, BLUE[2])
    rect(im, 4, 5, 9, 5, WHITE[3])
    rect(im, 13, 5, 14, 5, STEEL[3])                                  # field lines
    rect(im, 14, 6, 14, 8, STEEL[3])
    rect(im, 13, 9, 14, 9, STEEL[3])
    return im


def radio_antenna():
    im = X.new()
    rect(im, 7, 3, 8, 14, OUT)                                        # the mast
    rect(im, 7, 4, 7, 13, STEEL[3])
    rect(im, 8, 4, 8, 13, STEEL[1])
    for y, half in ((4, 6), (7, 4), (10, 2)):                         # the dipole elements
        rect(im, 7 - half, y, 8 + half, y, OUT)
        rect(im, 8 - half, y, 7 + half, y, STEEL[3])
    rect(im, 5, 14, 10, 15, OUT)
    rect(im, 6, 14, 9, 14, BRASS[2])
    for x, y in ((2, 1), (13, 1), (1, 3), (14, 3)):                   # signal waves
        X.put(im, x, y, CYAN[3])
    return im


def accelerometer():
    im = X.new()
    leads(im, [(3, 12, 3, 15), (7, 12, 7, 15), (11, 12, 11, 15)])
    box(im, 1, 3, 14, 12, GREEN)
    disc(im, 7.5, 7.5, 3.2, 0, BRASS)                                 # the proof mass
    rect(im, 6, 6, 7, 6, BRASS[4])
    for x1, y1, x2, y2 in ((3, 7, 3, 8), (12, 7, 12, 8), (7, 4, 8, 4), (7, 11, 8, 11)):   # the sprung arms
        rect(im, x1, y1, x2, y2, COPPER[3])
    return im


def thermopile():
    im = X.new()
    box(im, 2, 6, 13, 12, STEEL)                                      # a metal can with a window
    rect(im, 4, 7, 11, 8, GLASS[3])
    rect(im, 4, 7, 11, 7, GLASS[4])
    rect(im, 4, 10, 11, 10, COPPER[3])                                # the junction strips under it
    rect(im, 5, 11, 10, 11, BRASS[3])
    leads(im, [(5, 13, 5, 15), (10, 13, 10, 15)])
    for x in (4, 7, 10):                                              # heat arriving
        rect(im, x, 1, x, 3, RED[3] if x == 7 else ORANGE[3])
        X.put(im, x, 4, RED[4])
    return im


def crystal_resonator():
    im = X.new()
    leads(im, [(5, 11, 5, 15), (10, 11, 10, 15)])
    box(im, 3, 3, 12, 11, STEEL)                                      # a metal can
    rect(im, 5, 4, 10, 4, STEEL[4])
    for i in range(5):                                                # the quartz blade inside, as a diamond
        w = i if i < 3 else 4 - i
        rect(im, 7 - w, 5 + i, 8 + w, 5 + i, GLASS[3] if i < 3 else GLASS[2])
    X.put(im, 7, 6, GLASS[4])
    X.put(im, 1, 6, CYAN[3])
    X.put(im, 14, 6, CYAN[3])
    X.put(im, 0, 8, CYAN[2])
    X.put(im, 15, 8, CYAN[2])
    return im


def gyroscope():
    im = X.new()
    ring(im, 7.5, 7.5, 7.2, 5.8, BRASS)                               # the outer gimbal
    ring(im, 7.5, 7.5, 5.0, 3.8, STEEL)                               # the inner gimbal
    disc(im, 7.5, 7.5, 2.6, 0, BLUE)                                  # the spinning rotor
    rect(im, 7, 7, 8, 8, BLUE[4])
    rect(im, 7, 0, 8, 1, STEEL[3])                                    # the pivots
    rect(im, 7, 14, 8, 15, STEEL[3])
    rect(im, 0, 7, 1, 8, STEEL[3])
    rect(im, 14, 7, 15, 8, STEEL[3])
    return im


def graded(base, grade):
    """A graded part: the base part's picture with a badge in the corner (industrial = gold tabs, precision = a cyan stripe pair)."""
    def draw():
        im = base()
        ramp = GOLD if grade == "industrial" else CYAN
        rect(im, 11, 0, 15, 4, OUT)
        rect(im, 12, 1, 14, 3, ramp[3] if grade == "industrial" else ramp[2])
        X.put(im, 12, 1, ramp[4])
        if grade == "precision":
            rect(im, 13, 2, 14, 2, ramp[4])
            X.put(im, 13, 3, ramp[4])
        else:
            rect(im, 12, 2, 14, 2, ramp[1])
        return im
    return draw


ORANGE = [(0x6A, 0x30, 0x08), (0xB0, 0x58, 0x14), (0xEE, 0x84, 0x22), (0xFF, 0xA8, 0x44), (0xFF, 0xD0, 0x8C)]

ICONS.update({
    "mirror": mirror, "photodiode": photodiode, "laser_diode": laser_diode, "beam_splitter": beam_splitter,
    "fibre_optic_strand": fibre_optic_strand, "hall_sensor": hall_sensor, "radio_antenna": radio_antenna,
    "accelerometer": accelerometer, "thermopile": thermopile, "crystal_resonator": crystal_resonator, "gyroscope": gyroscope,
    "industrial_resistor": graded(resistor, "industrial"), "industrial_capacitor": graded(capacitor, "industrial"),
    "industrial_inductor": graded(inductor_coil, "industrial"), "industrial_servo": graded(servo_motor, "industrial"),
    "precision_resistor": graded(resistor, "precision"), "precision_capacitor": graded(capacitor, "precision"),
    "precision_inductor": graded(inductor_coil, "precision"), "precision_servo": graded(servo_motor, "precision"),
})


# ---------------------------------------------------------------- machines
def machine_textures(machine):
    return {"casing": machine["casing"], "plate": machine["plate"], "axis": "create:block/axis",
            "axis_top": "create:block/axis_top", "particle": machine["casing"]}


def machines():
    for machine in T.MACHINES:
        mid = machine["id"]
        base = ASSETS / "models/block/components" / mid
        tex = machine_textures(machine)
        A.write_json(base / "block.json", {"parent": "minecraft:block/block", "textures": tex, "elements": A.body_elements()})
        A.write_json(base / "rotor.json", {"parent": "minecraft:block/block", "textures": tex,
                                           "elements": A.rotor_elements(machine["rotor"])})
        A.write_json(base / "item.json", {"parent": "minecraft:block/block", "textures": tex,
                                          "elements": A.body_elements() + A.rotor_elements(machine["rotor"]),
                                          "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.6, 0.6, 0.6]},
                                                      "fixed": {"scale": [0.5, 0.5, 0.5]}}})
        A.write_json(ASSETS / "models/item" / (mid + ".json"), {"parent": "%s:block/components/%s/item" % (MOD, mid)})
        A.write_json(ASSETS / "blockstates" / (mid + ".json"),
                     {"variants": {"": {"model": "%s:block/components/%s/block" % (MOD, mid)}}})
        A.write_json(DATA / "loot_table/blocks" / (mid + ".json"), X.self_drop(mid))


def main():
    for part in T.PARTS:
        X.write_bytes(X.ITEM_TEX / (part["id"] + ".png"), X.png(ICONS[part["id"]]()))
        X.item_model(part["id"])
    machines()
    print("gen_components_assets: %d icons, %d machines" % (len(T.PARTS), len(T.MACHINES)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
