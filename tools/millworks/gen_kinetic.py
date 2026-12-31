"""Millworks M10 Kinetic assets: Industrial Fan, Bronze Shaft Bushing, Scissor Lift.

Writes textures (block/millworks/), models, blockstates, item models and loot tables. Deterministic: a rerun leaves
`git status` clean. Recipes, lang and tags are hand-written. Needs Pillow and the Create jar in the Gradle cache.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, MOD, ROOT, box, create_texture, recolour, save_texture,  # noqa: E402
                             write_model)

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

STEEL = [(0.0, (32, 34, 38)), (0.3, (53, 57, 63)), (0.6, (69, 74, 82)), (0.85, (131, 141, 156)), (1.0, (154, 166, 184))]
BRONZE = [(0.0, (93, 51, 15)), (0.3, (117, 65, 18)), (0.6, (164, 89, 22)), (0.85, (214, 148, 90)), (1.0, (213, 176, 143))]
TEX = "%s:block/millworks/" % MOD


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def tex(name, create_path, ramp):
    save_texture("block/millworks/" + name, recolour(create_texture(create_path), ramp))


def grease_tint(img):
    """The bushing collar with a coat of amber grease."""
    from PIL import Image
    out = Image.new("RGBA", img.size)
    src, px = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = src[x, y]
            px[x, y] = (round(r * .55 + 200 * .45), round(g * .55 + 150 * .45), round(b * .55 + 25 * .45), a)
    return out


def loot(block):
    write_json(DATA / ("loot_table/blocks/%s.json" % block), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block)})


def textures():
    # Industrial Fan: Create's Encased Fan textures in steel.
    tex("industrial_fan_side", "block/fan_side", STEEL)
    tex("industrial_fan_casing", "block/fan_casing", STEEL)
    tex("industrial_fan_frame", "block/funnel/andesite_funnel_frame", STEEL)
    tex("industrial_fan_back", "block/gearbox", STEEL)
    tex("industrial_fan_blades", "block/fan_blades", STEEL)
    # Bronze Shaft Bushing.
    collar = recolour(create_texture("block/andesite_casing"), BRONZE)
    save_texture("block/millworks/bronze_shaft_bushing_collar", collar)
    save_texture("block/millworks/bronze_shaft_bushing_collar_greased", grease_tint(collar))
    # Scissor Lift.
    tex("scissor_lift_side", "block/gearbox", STEEL)
    tex("scissor_lift_top", "block/gearbox_top", STEEL)
    tex("scissor_lift_bottom", "block/piston_bottom", STEEL)
    tex("scissor_lift_plate", "block/andesite_casing", STEEL)
    tex("scissor_lift_arm", "block/fan_casing", STEEL)


# ---- Industrial Fan -------------------------------------------------------------------------------------------------

def fan_models():
    base = "block/millworks/industrial_fan/"
    textures_block = {
        "3": TEX + "industrial_fan_frame", "back": TEX + "industrial_fan_back", "fan_casing": TEX + "industrial_fan_casing",
        "particle": TEX + "industrial_fan_side", "fan_side": TEX + "industrial_fan_side"}
    # Create's encased_fan/block.json with our textures.
    full = {"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
        f: {"uv": [0, 0, 16, 16], "texture": "#fan_side" if f in ("north", "east", "south", "west") else "#3"}
        for f in ("north", "east", "south", "west", "up", "down")}}
    inner = {"from": [1.95, 16, 1.95], "to": [14.05, 0, 14.05], "faces": {
        f: {"uv": [2, 0, 14, 16], "rotation": 180, "texture": "#fan_side"} for f in ("north", "east", "south", "west")}}
    back = {"from": [1.95, 0.95, 1.95], "to": [14.05, 8.05, 14.05], "faces": {
        f: {"uv": [2, 2, 14, 14], "texture": "#back"} for f in ("up", "down")}}
    lattice = {"from": [2, 14.95, 2], "to": [14, 15.1, 14], "faces": {
        f: {"uv": [2, 2, 14, 14], "texture": "#fan_casing"} for f in ("up", "down")}}
    write_model(base + "block", {"parent": "block/block", "render_type": "minecraft:cutout", "textures": textures_block,
                                 "elements": [full, inner, back, lattice]})
    # The spinning partial: axle and blades (cutout).
    write_model(base + "propeller", {
        "render_type": "minecraft:cutout",
        "textures": {"axis_top": "create:block/axis_top", "fan_blades": TEX + "industrial_fan_blades",
                     "axis": "create:block/axis"},
        "elements": [
            {"name": "Shaft", "from": [6, 6, 1.2], "to": [10, 10, 8], "faces": {
                "north": {"uv": [6, 6, 10, 10], "texture": "#axis_top"},
                "east": {"uv": [6, 0, 10, 6.8], "rotation": 90, "texture": "#axis"},
                "south": {"uv": [6, 6, 10, 10], "texture": "#axis_top"},
                "west": {"uv": [6, 0, 10, 6.8], "rotation": 90, "texture": "#axis"},
                "up": {"uv": [6, 0, 10, 6.8], "texture": "#axis"},
                "down": {"uv": [6, 0, 10, 6.8], "texture": "#axis"}}},
            {"name": "Fan", "from": [1, 1, 4], "to": [15, 15, 12], "neoforge_data": {"calculate_normals": True},
             "rotation": {"angle": 22.5, "axis": "z", "origin": [8, 8, 8]},
             "faces": {"north": {"uv": [1, 1, 15, 15], "texture": "#fan_blades"}}}]})
    # Item model: casing, lattice, back, axle and blades (Create's item model).
    item_tex = {"2": TEX + "industrial_fan_back", "fan_casing": TEX + "industrial_fan_casing",
                "particle": TEX + "industrial_fan_side", "fan_side": TEX + "industrial_fan_side",
                "axis_top": "create:block/axis_top", "fan_blades": TEX + "industrial_fan_blades", "axis": "create:block/axis"}
    elements = [
        {"name": "Bottom", "from": [0, 0, 0], "to": [16, 2, 16], "faces": {
            "north": {"uv": [0, 14, 16, 16], "texture": "#fan_casing"},
            "east": {"uv": [14, 0, 16, 16], "rotation": 90, "texture": "#fan_side"},
            "south": {"uv": [0, 14, 16, 16], "texture": "#fan_casing"},
            "west": {"uv": [14, 0, 16, 16], "rotation": 90, "texture": "#fan_side"},
            "up": {"uv": [0, 0, 16, 16], "texture": "#fan_side"},
            "down": {"uv": [0, 0, 16, 16], "rotation": 180, "texture": "#fan_side"}}},
        {"name": "Top", "from": [0, 14, 0], "to": [16, 16, 16], "faces": {
            "north": {"uv": [0, 0, 16, 2], "texture": "#fan_casing"},
            "east": {"uv": [0, 0, 2, 16], "rotation": 90, "texture": "#fan_side"},
            "south": {"uv": [0, 0, 16, 2], "texture": "#fan_casing"},
            "west": {"uv": [14, 0, 16, 16], "rotation": 270, "texture": "#fan_side"},
            "up": {"uv": [0, 0, 16, 16], "texture": "#fan_side"},
            "down": {"uv": [0, 0, 16, 16], "rotation": 180, "texture": "#fan_side"}}},
        {"name": "Side", "from": [0, 2, 0], "to": [2, 14, 16], "faces": {
            "north": {"uv": [14, 2, 16, 14], "texture": "#fan_casing"},
            "east": {"uv": [2, 0, 14, 16], "rotation": 90, "texture": "#fan_side"},
            "south": {"uv": [0, 2, 2, 14], "texture": "#fan_casing"},
            "west": {"uv": [14, 0, 2, 16], "rotation": 270, "texture": "#fan_side"}}},
        {"name": "Side", "from": [14, 2, 0], "to": [16, 14, 16], "faces": {
            "north": {"uv": [0, 2, 2, 14], "texture": "#fan_casing"},
            "east": {"uv": [2, 0, 14, 16], "rotation": 90, "texture": "#fan_side"},
            "south": {"uv": [14, 2, 16, 14], "texture": "#fan_casing"},
            "west": {"uv": [14, 0, 2, 16], "rotation": 270, "texture": "#fan_side"}}},
        {"name": "Lattice", "from": [2, 2, 1], "to": [14, 14, 1], "faces": {
            "north": {"uv": [2, 2, 14, 14], "texture": "#fan_casing"},
            "south": {"uv": [2, 2, 14, 14], "texture": "#fan_casing"}}},
        {"name": "Back", "from": [2, 2, 9], "to": [14, 14, 15], "faces": {
            "north": {"uv": [2, 2, 14, 14], "texture": "#2"}, "south": {"uv": [2, 2, 14, 14], "texture": "#2"}}},
        {"name": "Shaft", "from": [6, 6, 1.2], "to": [10, 10, 16], "faces": {
            "north": {"uv": [6, 6, 10, 10], "texture": "#axis_top"},
            "east": {"uv": [6, 0, 10, 16], "rotation": 90, "texture": "#axis"},
            "south": {"uv": [6, 6, 10, 10], "texture": "#axis_top"},
            "west": {"uv": [6, 0, 10, 16], "rotation": 270, "texture": "#axis"},
            "up": {"uv": [6, 0, 10, 16], "texture": "#axis"},
            "down": {"uv": [6, 0, 10, 16], "texture": "#axis"}}},
        {"name": "Fan", "from": [1, 1, 4], "to": [15, 15, 12], "neoforge_data": {"calculate_normals": True},
         "rotation": {"angle": 22.5, "axis": "z", "origin": [8, 8, 8]},
         "faces": {"north": {"uv": [1, 1, 15, 15], "texture": "#fan_blades"},
                   "south": {"uv": [1, 1, 15, 15], "texture": "#fan_blades"}}}]
    write_model(base + "item", {"parent": "block/block", "render_type": "minecraft:cutout", "textures": item_tex,
                                "elements": elements})
    write_model("item/industrial_fan", {"parent": "%s:%sitem" % (MOD, base)})
    model = "%s:%sblock" % (MOD, base)
    rot = {"down": {"x": 180}, "east": {"x": 90, "y": 90}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
           "up": {}, "west": {"x": 90, "y": 270}}
    write_json(ASSETS / "blockstates/industrial_fan.json", {"variants": {
        "facing=%s" % f: dict({"model": model}, **r) for f, r in sorted(rot.items())}})
    loot("industrial_fan")


# ---- Bronze Shaft Bushing -------------------------------------------------------------------------------------------

def collar_elements():
    """A bronze collar around the shaft (model along Y): a sleeve between two flanges."""
    def part(frm, to):
        return box(frm, to, "#collar")
    return [part([4.5, 5, 4.5], [11.5, 11, 11.5]), part([3.5, 4, 3.5], [12.5, 5, 12.5]), part([3.5, 11, 3.5], [12.5, 12, 12.5])]


def bushing_models():
    for name, collar in (("plain", "bronze_shaft_bushing_collar"), ("greased", "bronze_shaft_bushing_collar_greased")):
        write_model("block/millworks/bronze_shaft_bushing/" + name, {
            "parent": "block/block", "textures": {"collar": TEX + collar, "particle": TEX + collar},
            "elements": collar_elements()})
    shaft = {"name": "Shaft", "from": [6, 0, 6], "to": [10, 16, 10], "faces": {
        **{f: {"uv": [6, 0, 10, 16], "texture": "#axis"} for f in ("north", "east", "south", "west")},
        "up": {"uv": [6, 6, 10, 10], "texture": "#axis_top"}, "down": {"uv": [6, 6, 10, 10], "texture": "#axis_top"}}}
    write_model("block/millworks/bronze_shaft_bushing/item", {
        "parent": "block/block",
        "textures": {"collar": TEX + "bronze_shaft_bushing_collar", "particle": TEX + "bronze_shaft_bushing_collar",
                     "axis": "create:block/axis", "axis_top": "create:block/axis_top"},
        "elements": [shaft] + collar_elements()})
    write_model("item/bronze_shaft_bushing", {"parent": "%s:block/millworks/bronze_shaft_bushing/item" % MOD})
    rot = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90}}
    variants = {}
    for greased in ("false", "true"):
        model = "%s:block/millworks/bronze_shaft_bushing/%s" % (MOD, "greased" if greased == "true" else "plain")
        for axis, r in rot.items():
            variants["axis=%s,greased=%s" % (axis, greased)] = dict({"model": model}, **r)
    write_json(ASSETS / "blockstates/bronze_shaft_bushing.json", {"variants": variants})
    loot("bronze_shaft_bushing")


# ---- Scissor Lift ---------------------------------------------------------------------------------------------------

def lift_housing():
    """The base (14 pixels tall), shaft along Z: the shaft runs through open ends between a top and a bottom slab."""
    faces = {"north": "#side", "south": "#side", "east": "#side", "west": "#side", "up": "#top", "down": "#bottom"}
    return [
        box([0, 0, 0], [16, 6, 16], faces, name="Bottom"),
        box([0, 10, 0], [16, 14, 16], faces, name="Top"),
        box([0, 6, 0], [2, 10, 16], faces, name="Wall"),
        box([14, 6, 0], [16, 10, 16], faces, name="Wall"),
    ]


def lift_models():
    base = "block/millworks/scissor_lift/"
    lift_tex = {"side": TEX + "scissor_lift_side", "top": TEX + "scissor_lift_top", "bottom": TEX + "scissor_lift_bottom",
                "particle": TEX + "scissor_lift_side"}
    write_model(base + "block", {"parent": "block/block", "textures": lift_tex, "elements": lift_housing()})
    # The platform plate (a partial, drawn on top of the base by the renderer) and one arm bar (a partial).
    plate_faces = {"north": "#plate", "south": "#plate", "east": "#plate", "west": "#plate", "up": "#plate", "down": "#plate"}
    write_model(base + "plate", {"textures": {"plate": TEX + "scissor_lift_plate", "particle": TEX + "scissor_lift_plate"},
                                 "elements": [box([0, 14, 0], [16, 16, 16], plate_faces, name="Plate")]})
    bar_faces = {f: "#arm" for f in ("north", "south", "east", "west", "up", "down")}
    write_model(base + "bar", {"textures": {"arm": TEX + "scissor_lift_arm", "particle": TEX + "scissor_lift_arm"},
                               "elements": [box([1, 7, 7], [15, 9, 9], bar_faces, name="Bar")]})
    # Item model: the base, the plate and the shaft.
    shaft = {"name": "Shaft", "from": [6, 6, 0], "to": [10, 10, 16], "faces": {
        **{f: {"uv": [6, 0, 10, 16], "texture": "#axis"} for f in ("east", "west", "up", "down")},
        "north": {"uv": [6, 6, 10, 10], "texture": "#axis_top"}, "south": {"uv": [6, 6, 10, 10], "texture": "#axis_top"}}}
    plate = box([0, 14, 0], [16, 16, 16], plate_faces, name="Plate")
    write_model(base + "item", {"parent": "block/block", "textures": dict(lift_tex, plate=TEX + "scissor_lift_plate",
                                                                          axis="create:block/axis", axis_top="create:block/axis_top"),
                                "elements": lift_housing() + [shaft, plate]})
    write_model("item/scissor_lift", {"parent": "%s:%sitem" % (MOD, base)})
    model = "%s:%sblock" % (MOD, base)
    write_json(ASSETS / "blockstates/scissor_lift.json", {"variants": {
        "axis=z": {"model": model}, "axis=x": {"model": model, "y": 90}}})
    loot("scissor_lift")


if __name__ == "__main__":
    textures()
    fan_models()
    bushing_models()
    lift_models()
