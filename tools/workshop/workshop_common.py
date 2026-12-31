"""Shared helpers for the Workshop update's asset generators (one script per machine in tools/workshop/).

Import from a generator next to this file:

    import sys; from pathlib import Path; sys.path.insert(0, str(Path(__file__).resolve().parent))
    from workshop_common import *

Models: `box(...)` builds a model element, `write_model(path, model)` writes models/block/<path>.json. Textures:
`create_texture("block/andesite_casing")` loads a texture from Create's jar (vanilla ones from the client jar with
`minecraft_texture`), `recolour(img, RAMP)` maps its luminance onto a colour ramp, `save_texture(path, img)` writes
textures/<path>.png. Ramps shared by the whole update are defined here so every machine uses the same palette.
Needs Pillow for textures (models need only the standard library).
"""

import sys
import functools
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
MODELS = ASSETS / "models"
TEXTURES = ASSETS / "textures"
MOD = "createevenmorerecipes"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
CREATE_JARS = sorted(p for p in (Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create").glob(
    "create-1.21.1/*/*/create-1.21.1-*.jar") if not p.name.endswith("-sources.jar"))

# ---- Palettes (position 0..1, (r, g, b)) ----------------------------------------------------------------------------

# Compressed machines' frames: Create's casings in the dark copper of the other compressed machines.
DARK_COPPER = [(0.0, (30, 15, 10)), (0.5, (86, 46, 28)), (1.0, (140, 88, 60))]
# Bronze, from the Bronze Sheet Block (the Bronze-graded Compressed machines' accent).
BRONZE = [(0.0, (70, 38, 12)), (0.35, (117, 65, 18)), (0.65, (164, 89, 22)), (1.0, (222, 170, 112))]


# ---- Models ---------------------------------------------------------------------------------------------------------

def box(frm, to, tex, faces=("north", "east", "south", "west", "up", "down"), uv=None, name=None):
    """A cuboid whose faces use `tex` (a "#key" or a dict face -> key), with block-aligned UVs unless `uv` gives one
    UV for every face or a dict face -> UV."""
    x1, y1, z1 = frm
    x2, y2, z2 = to
    auto = {
        "north": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
        "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1],
        "up": [x1, z1, x2, z2], "down": [x1, 16 - z2, x2, 16 - z1],
    }
    out = {"from": list(frm), "to": list(to), "faces": {}}
    if name:
        out = {"name": name, **out}
    for f in faces:
        t = tex[f] if isinstance(tex, dict) else tex
        if isinstance(uv, dict):
            face_uv = uv.get(f, auto[f])
        else:
            face_uv = uv or auto[f]
        out["faces"][f] = {"uv": [round(v, 4) for v in face_uv], "texture": t}
    return out


def write_model(path, model):
    """Writes models/<path>.json (e.g. path "block/seed_oil_press/block")."""
    out = MODELS / (path + ".json")
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(model, indent=2) + "\n")


def child_model(parent, textures):
    """A model that only swaps textures of `parent` (a full model id)."""
    return {"parent": parent, "textures": textures}


# ---- Textures -------------------------------------------------------------------------------------------------------

@functools.lru_cache(maxsize=None)
def open_zip(jar):
    """One shared read-only ZipFile per jar (opening Create's jar parses ~50 ms of central directory each time)."""
    return zipfile.ZipFile(jar)


def _jar_image(jar, member):
    from PIL import Image
    with open_zip(jar).open(member) as f:
        img = Image.open(f)
        img.load()
        return img.convert("RGBA")


def create_texture(path):
    """A texture from Create's jar, e.g. create_texture("block/andesite_casing")."""
    if not CREATE_JARS:
        raise SystemExit("Create's jar is not in the Gradle cache; run ./gradlew compileJava first")
    return _jar_image(CREATE_JARS[-1], "assets/create/textures/%s.png" % path)


def minecraft_texture(path):
    """A vanilla texture, e.g. minecraft_texture("block/stripped_spruce_log")."""
    return _jar_image(CLIENT_JAR, "assets/minecraft/textures/%s.png" % path)


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def recolour(img, ramp):
    """Maps each opaque pixel's luminance (stretched over the image's own range) onto the ramp; alpha is kept."""
    from PIL import Image
    img = img.convert("RGBA")
    lums = [luminance(p) for p in img.getdata() if p[3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size)
    src, px = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            px[x, y] = (0, 0, 0, 0) if p[3] == 0 else ramp_colour(ramp, (luminance(p) - lo) / span) + (p[3],)
    return out


def save_png(path, img, **options):
    """Saves `img` unless the file already holds the same pixels: Pillow versions encode differently, which would show as a change."""
    from PIL import Image
    path = Path(path)
    if path.exists():
        with Image.open(path) as old:
            if old.size == img.size and old.convert("RGBA").tobytes() == img.convert("RGBA").tobytes():
                return
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, **options)


def food_art_owns(path):
    """Whether textures/<path>.png is written by tools/culinary/gen_food_art.py (icons of the food art table and the block
    faces of foodblocks.py), so no other generator may write it."""
    culinary = str(Path(__file__).resolve().parent.parent / "culinary")
    if culinary not in sys.path:
        sys.path.append(culinary)
    from food_art_table import ART
    if path.startswith("item/culinary/"):
        return path[len("item/culinary/"):] in ART
    if path.startswith("item/"):
        return path in ART
    import foodblocks
    return path in foodblocks.paths()


def food_art_file(file):
    """food_art_owns for a PNG's file path, for generators that call img.save themselves."""
    return food_art_owns(Path(file).resolve().relative_to(TEXTURES.resolve()).with_suffix("").as_posix())


def icon_table_owns(path):
    """Whether textures/<path>.png is drawn by tools/tables/gen_icons.py (icons_table.py), which then is its one writer."""
    tables = str(Path(__file__).resolve().parent.parent / "tables")
    if tables not in sys.path:
        sys.path.append(tables)
    from icons_table import ICONS
    return path in ICONS


def save_texture(path, img):
    """Writes textures/<path>.png (e.g. "block/compressed_seed_oil_press/casing"). A food texture that the food art kit
    draws is left alone: tools/culinary/gen_food_art.py is its one writer."""
    if food_art_owns(path) or icon_table_owns(path):
        return
    save_png(TEXTURES / (path + ".png"), img)
