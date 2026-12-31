#!/usr/bin/env python3
"""Generates the Fluid Expansion F0 assets. Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/fluids/gen_fluid_textures.py [path/to/minecraft_client.jar]

Owns (all under src/main/resources/assets/createevenmorerecipes/):
  textures/block/fluid/{oily,gas,cryo}_{still,flow}.png (+ .png.mcmeta): grayscale animated fluid textures (the game
      tints them per fluid), derived frame by frame from slurry_still / slurry_flow so they animate the same way
  textures/item/fluid_expansion/<id>_bucket.png: one per NON-GAS fluid (45), vanilla bucket with the liquid pixels
      (those that differ between bucket.png and water_bucket.png) tinted and shaded by the water bucket's luminance
  models/item/<id>_bucket.json: the 45 bucket item models (item/generated)
  blockstates/<id>.json and models/block/fluid_expansion/<id>.json: the 8 placeable fluids' blocks (particle only)

No random: noise comes from hashes, so a rerun leaves git status clean.
"""

import hashlib
import json
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageFilter

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
MOD = "createevenmorerecipes"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"

# id:Kind:tint:placeable
TABLE = """
crude_oil:OILY:1A1410:P sour_crude:OILY:2A2412 shale_oil:OILY:3A2A18 bio_crude:OILY:3B3015 bitumen:OILY:0C0A08:P
base_oil:OILY:C8A040 diesel:OILY:D6C25A gasoline:OILY:F0D878 petroleum_gas:GAS:D9D2C0 lpg:OILY:E8E4F0
ethylene:GAS:E0F0E8 propylene:GAS:F0E8D8 benzene:WATERY:F4F0C8 drilling_mud:OILY:6B5038 spent_mud:OILY:4A3A2C seawater:WATERY:2E6FA8
brine:WATERY:A8C8D8:P purified_brine:WATERY:D0E4EE chilled_brine:CRYO:98D8F0 spent_coolant:WATERY:3A9AA8
lye:WATERY:E8E0F0:P chlorine:GAS:C8E870 crude_hydrogen:GAS:D8E0F0 dry_hydrogen:GAS:F4F8FF oxygen:GAS:B8D8FF
compressed_air:GAS:E8F0F8 liquid_air:CRYO:B0E0F8 liquid_nitrogen:CRYO:D8F4FF:P nitrogen:GAS:E0E8F0
liquid_oxygen:CRYO:7FB0FF argon:GAS:D0B8F0 carbon_dioxide:GAS:D8D8D8 sulfuric_acid:WATERY:F0E060:P
nitric_acid:WATERY:F0C878 hydrochloric_acid:WATERY:E8F0C0 acetic_acid:WATERY:F4ECD8 ammonia:GAS:E0ECF4
hydrogen_sulfide:GAS:D8D088 sulfur_dioxide:GAS:E8E0B0 methanol:WATERY:EEF0F4 formaldehyde:WATERY:F0F4E8
phenol:WATERY:F4D8D8 pyroligneous_acid:WATERY:8A4A22 wood_gas:GAS:A89878 coal_tar:OILY:1E1A14 coal_gas:GAS:B0A898
pine_resin:OILY:C88A28 turpentine:WATERY:F8F0D0 varnish:OILY:B86A20 latex:WATERY:F4F2E8 tree_sap:WATERY:E8DCA8
maple_syrup:OILY:A0521C cider:WATERY:E0A040 mead:WATERY:E8B848 vinegar:WATERY:E8D8B0 cream:WATERY:FFF8E8
fish_oil:OILY:C8B048 molten_glass:MOLTEN:F8A860:P molten_salt:MOLTEN:FFC890 molten_sulfur:MOLTEN:E89020
molten_slag:MOLTEN:8A5030 liquid_concrete:WATERY:9A9A94:P titanium_tetrachloride:WATERY:E8E4C8 
heavy_crude:OILY:15100C:P desalted_crude:OILY:241A12 natural_gas:GAS:E8ECD0 sour_gas:GAS:D8D4A0
lng:CRYO:C8E0F0 helium:GAS:F8E0F0 reformate:OILY:F4E0A0 toluene:WATERY:F2ECC0 alkylate:OILY:F8F0D0
premium_gasoline:OILY:FFE488 jet_fuel:OILY:E8D8A8 biodiesel:OILY:C8D860 lube_cut:OILY:B8902C
asphalt_binder:OILY:14100C rich_amine:WATERY:7AA8C0 lean_amine:WATERY:A8D0E0 fire_foam:WATERY:F4F4F4
octane_booster:WATERY:D8C8F0 cetane_improver:WATERY:E8F0D0 road_paint:WATERY:F8F8F0 oil_slick:OILY:0C0A08:P
live_crude:OILY:2A1E14 sour_live_crude:OILY:34301A produced_water:WATERY:8A8470 injection_water:WATERY:9AC4D8
deasphalted_oil:OILY:4A3418 blown_bitumen:OILY:0E0A08
motor_oil:OILY:9A6A18 bunker_fuel:OILY:241A10
methane:GAS:DCEFF2 ethane:GAS:E4E0F4 propane:GAS:F4DCD0 butane:GAS:F0E4B8 dry_natural_gas:GAS:F2F4E0 acetylene:GAS:FFF2B0
"""
FLUIDS = []
for tok in TABLE.split():
    p = tok.split(":")
    FLUIDS.append((p[0], p[1], tuple(int(p[2][i:i + 2], 16) for i in (0, 2, 4)), len(p) > 3))
assert len(FLUIDS) == 98

# Fluid Expansion II fluids (tools/fluids2/fe2_fluids.py is their single table)
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "fluids2"))
from fe2_fluids import FLUIDS as FE2_FLUIDS  # noqa: E402

for _f in FE2_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

# Fluid Expansion III fluids (tools/fluids3/fe3_fluids.py)
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "fluids3"))
from fe3_fluids import FLUIDS as FE3_FLUIDS  # noqa: E402

for _f in FE3_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

# Fluid Expansion IV fluids (tools/fluids4/fe4_fluids.py)
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "fluids4"))
from fe4_fluids import FLUIDS as FE4_FLUIDS  # noqa: E402

for _f in FE4_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

# Culinary chat 4 drink fluids (tools/culinary/culinary_drinks_table.py)
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "culinary"))
from culinary_drinks_table import FLUIDS as CULINARY_FLUIDS  # noqa: E402

for _f in CULINARY_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

# Gulab Syrup (tools/culinary/culinary_mithai_table.py)
from culinary_mithai_table import MITHAI_FLUIDS  # noqa: E402

for _f in MITHAI_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

# Tempered chocolate (tools/culinary/culinary_chocolate_table.py)
from culinary_chocolate_table import CHOCOLATE_FLUIDS  # noqa: E402

for _f in CHOCOLATE_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

# Bakery frosting fluids (tools/culinary/culinary_bakery_table.py)
from culinary_bakery_table import FLUIDS as BAKERY_FLUIDS  # noqa: E402

for _f in BAKERY_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

# Culinary II press fluids (tools/culinary2/culinary2_table.py)
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "culinary2"))
from culinary2_table import ALL_FLUIDS2 as CULINARY2_FLUIDS  # noqa: E402

for _f in CULINARY2_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

# Frontier + Workshop expansion fluids (tools/frontier2/f2_fluids.py)
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "frontier2"))
from f2_fluids import FLUIDS as F2_FLUIDS  # noqa: E402

for _f in F2_FLUIDS:
    FLUIDS.append((_f[0], _f[1], tuple(int(_f[2][i:i + 2], 16) for i in (0, 2, 4)), "P" in _f[3].split(",")))

STILL_OF = {"WATERY": "slurry", "MOLTEN": "molten", "OILY": "oily", "CRYO": "cryo"}

FLUID_DIR = ASSETS / "textures/block/fluid"
BUCKET_DIR = ASSETS / "textures/item/fluid_expansion"


def h(*parts):
    return hashlib.sha256("|".join(str(p) for p in parts).encode()).digest()


def write_png(path, img):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, optimize=False)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def clamp(v):
    return max(0, min(255, int(round(v))))


# --------------------------------------------------------------------------------------------------------------------
# Fluid textures
# --------------------------------------------------------------------------------------------------------------------

def frames(img, w):
    return [img.crop((0, y, w, y + w)) for y in range(0, img.height, w)]


def lum_of(px):
    return (px[0] * 299 + px[1] * 587 + px[2] * 114) / 1000


def make_kind(kind, src_frames, w):
    out = []
    for fi, fr in enumerate(src_frames):
        if kind == "gas":
            fr = fr.filter(ImageFilter.GaussianBlur(1.2 if w == 16 else 2))
        res = Image.new("RGBA", fr.size)
        for y in range(fr.height):
            for x in range(fr.width):
                px = fr.getpixel((x, y))
                lum = lum_of(px)
                if kind == "oily":
                    # darker mid-tones with a glossy highlight on the brightest swirls
                    v = 40 + (lum / 255) ** 1.6 * 170
                    if lum > 215:
                        v = 235
                    res.putpixel((x, y), (clamp(v),) * 3 + (255,))
                elif kind == "gas":
                    v = 190 + lum * 0.25
                    a = 0.35 + 0.25 * (lum / 255)
                    res.putpixel((x, y), (clamp(v),) * 3 + (clamp(a * 255),))
                else:
                    v = 175 + lum * 0.3
                    bx = h("cryo", w, x, (y + fi) % fr.height)[0]
                    v2 = 255 if bx < 6 else v
                    res.putpixel((x, y), (clamp(v2),) * 3 + (clamp(0.8 * 255),))
        out.append(res)
    return out


def gen_fluid_textures():
    for part, w, ft in (("still", 16, {"oily": 6, "gas": 3, "cryo": 3}), ("flow", 32, {"oily": 4, "gas": 2, "cryo": 2})):
        src = Image.open(FLUID_DIR / f"slurry_{part}.png").convert("RGBA")
        sf = frames(src, w)
        for kind in ("oily", "gas", "cryo"):
            fr = make_kind(kind, sf, w)
            sheet = Image.new("RGBA", (w, w * len(fr)))
            for i, f in enumerate(fr):
                sheet.paste(f, (0, i * w))
            write_png(FLUID_DIR / f"{kind}_{part}.png", sheet)
            write_json(FLUID_DIR / f"{kind}_{part}.png.mcmeta", {"animation": {"frametime": ft[kind]}})


# --------------------------------------------------------------------------------------------------------------------
# Buckets, models, blocks
# --------------------------------------------------------------------------------------------------------------------

def load_bucket_sources(jar_path):
    with zipfile.ZipFile(jar_path) as z:
        import io
        b = Image.open(io.BytesIO(z.read("assets/minecraft/textures/item/bucket.png"))).convert("RGBA")
        w = Image.open(io.BytesIO(z.read("assets/minecraft/textures/item/water_bucket.png"))).convert("RGBA")
    return b, w


def make_bucket(bucket, water, kind, tint):
    out = bucket.copy()
    lums = [lum_of(water.getpixel((x, y))) for y in range(16) for x in range(16)
            if water.getpixel((x, y)) != bucket.getpixel((x, y)) and water.getpixel((x, y))[3]]
    lo, hi = (min(lums), max(lums)) if lums else (0, 255)
    for y in range(16):
        for x in range(16):
            wp, bp = water.getpixel((x, y)), bucket.getpixel((x, y))
            if wp == bp or not wp[3]:
                continue
            t = (lum_of(wp) - lo) / (hi - lo) if hi > lo else 0.5
            f = 0.7 + 0.5 * t
            c = [clamp(v * f) for v in tint]
            if kind == "MOLTEN":
                c = [clamp(c[0] * 1.15 + 15), clamp(c[1] * 1.0 + 6), clamp(c[2] * 0.8)]
                if t > 0.6:
                    c = [clamp(c[0] + 25), clamp(c[1] + 25), clamp(c[2] + 10)]
            elif kind == "CRYO":
                c = [clamp(v + (255 - v) * 0.25 * t) for v in c]
                if t > 0.75:
                    c = [clamp(v + (255 - v) * 0.6) for v in c]
            out.putpixel((x, y), (*c, 255))
    return out


def gen_buckets(jar_path):
    bucket, water = load_bucket_sources(jar_path)
    for fid, kind, tint, placeable in FLUIDS:
        if kind == "GAS":
            continue
        write_png(BUCKET_DIR / f"{fid}_bucket.png", make_bucket(bucket, water, kind, tint))
        write_json(ASSETS / f"models/item/{fid}_bucket.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/fluid_expansion/{fid}_bucket"}})
        if placeable:
            write_json(ASSETS / f"blockstates/{fid}.json",
                       {"variants": {"": {"model": f"{MOD}:block/fluid_expansion/{fid}"}}})
            write_json(ASSETS / f"models/block/fluid_expansion/{fid}.json",
                       {"textures": {"particle": f"{MOD}:block/fluid/{STILL_OF[kind]}_still"}})


def main():
    jar = Path(sys.argv[1]) if len(sys.argv) > 1 else CLIENT_JAR
    gen_fluid_textures()
    gen_buckets(jar)
    print(f"fluid textures, {sum(1 for f in FLUIDS if f[1] != 'GAS')} buckets, {sum(1 for f in FLUIDS if f[3])} fluid blocks written")


if __name__ == "__main__":
    main()
