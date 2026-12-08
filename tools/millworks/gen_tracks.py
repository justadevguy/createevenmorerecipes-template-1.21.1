"""M6a Tracks: textures, block models, blockstates, item models and loot tables of the Cast Iron, Bronze and Steel
train tracks. Everything is copied from Create's `create:track` assets (read from Create's jar) and retextured; a
rerun leaves `git status` clean.

In Create's track textures the grey stone-like parts are the RAILS and the brown strips are the SLEEPERS (ties), with
brown nails in the rails: warm pixels get the sleeper ramp, the others the rail ramp.
"""
import json
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import *  # noqa: E402,F401,F403
from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

# id -> (material path, rail ramp, sleeper ramp or a texture to sample, particle texture)
GRAPHITE_RAILS = [(0.0, (30, 31, 34)), (0.45, (59, 61, 66)), (1.0, (138, 143, 152))]
GRAPHITE_SLEEPERS = [(0.0, (24, 24, 27)), (0.5, (45, 46, 51)), (1.0, (85, 88, 95))]
STEEL_RAILS = [(0.0, (32, 34, 38)), (0.4, (69, 74, 82)), (1.0, (154, 166, 184))]
CONCRETE_SLEEPERS = [(0.0, (46, 49, 53)), (0.5, (62, 66, 70)), (1.0, (96, 101, 108))]
BRONZE_RAILS = [(0.0, (93, 51, 15)), (0.4, (164, 89, 22)), (1.0, (214, 148, 90))]


def planks_ramp():
    img = Image.open(TEXTURES / "block/treated_planks.png").convert("RGBA")
    lums = sorted(set(tuple(p[:3]) for p in img.getdata() if p[3] > 0), key=luminance)
    n = len(lums)
    return [(0.0, lums[1]), (0.5, lums[n // 2 + 1]), (1.0, lums[-1])]


TRACKS = {
    "cast_iron": ("cast_iron_track", GRAPHITE_RAILS, GRAPHITE_SLEEPERS, "block/cast_iron_sheet_block"),
    "bronze": ("bronze_track", BRONZE_RAILS, planks_ramp(), "block/treated_planks"),
    "steel": ("steel_track", STEEL_RAILS, CONCRETE_SLEEPERS, "block/steel_sheet_block"),
}

MODEL_NAMES = ["ascending", "cross_d1_xo", "cross_d1_zo", "cross_d2_xo", "cross_d2_zo", "cross_diag", "cross_ortho",
               "diag", "diag_2", "teleport", "x_ortho", "z_ortho", "tie", "segment_left", "segment_right"]


def create_member(member):
    with zipfile.ZipFile(CREATE_JARS[-1]) as z:
        return z.read(member)


def retexture(img, rails, sleepers):
    img = img.convert("RGBA")
    px = img.load()
    warm = lambda p: p[0] - p[2] > 10
    groups = {True: [], False: []}
    for y in range(img.height):
        for x in range(img.width):
            if px[x, y][3] > 0:
                groups[warm(px[x, y])].append(luminance(px[x, y]))
    out = Image.new("RGBA", img.size)
    po = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = px[x, y]
            if p[3] == 0:
                continue
            w = warm(p)
            lo, hi = min(groups[w]), max(groups[w])
            t = (luminance(p) - lo) / ((hi - lo) or 1.0)
            po[x, y] = ramp_colour(sleepers if w else rails, t) + (p[3],)
    return out


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def main():
    for name, (block_id, rails, sleepers, particle) in TRACKS.items():
        tex = lambda s: "%s:block/millworks/%s%s" % (MOD, block_id, s)
        # textures
        for suffix, src in (("", "block/standard_track"), ("_mip", "block/standard_track_mip"),
                            ("_crossing", "block/standard_track_crossing")):
            img = Image.open(__import__("io").BytesIO(create_member("assets/create/textures/%s.png" % src)))
            save_texture("block/millworks/%s%s" % (block_id, suffix), retexture(img, rails, sleepers))
        item = Image.open(__import__("io").BytesIO(create_member("assets/create/textures/item/track.png")))
        save_texture("item/millworks/%s" % block_id, retexture(item, rails, sleepers))

        mapping = {"create:block/standard_track_mip": tex("_mip"), "create:block/standard_track_crossing": tex("_crossing"),
                   "create:block/standard_track": tex("")}
        particle_ref = "%s:%s" % (MOD, particle)
        # block models
        for m in MODEL_NAMES:
            src = json.loads(create_member("assets/create/models/block/track/%s.json" % m))
            if src.get("parent") == "create:block/track/obj_track":
                del src["parent"]
                src["textures"] = {"0": mapping["create:block/standard_track"], "1": mapping["create:block/standard_track_mip"],
                                   "2": mapping["create:block/standard_track_crossing"], "particle": particle_ref}
            else:
                textures = {}
                for k, v in src.get("textures", {}).items():
                    if k == "particle":
                        textures[k] = particle_ref
                    else:
                        textures[k] = mapping.get(v, v)  # portal_track stays Create's
                src["textures"] = textures
            src.setdefault("render_type", "minecraft:cutout_mipped")
            # keep key order readable: render_type last is fine
            write_json(MODELS / ("block/track/%s/%s.json" % (name, m)), src)
        # blockstate: Create's variants pointing at our models
        bs = json.loads(create_member("assets/create/blockstates/track.json"))
        for v in bs["variants"].values():
            v["model"] = v["model"].replace("create:block/track/", "%s:block/track/%s/" % (MOD, name))
        write_json(ASSETS / ("blockstates/%s.json" % block_id), bs)
        # item model + loot table
        write_json(MODELS / ("item/%s.json" % block_id),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/millworks/%s" % (MOD, block_id)}})
        write_json(DATA / ("loot_table/blocks/%s.json" % block_id), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
                       "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}]}]})


main()
