#!/usr/bin/env python3
"""Transportation and Storage update: textures, models, blockstates, item models, loot tables and recipes of the tiered
chutes, funnels (and belt funnels) and tunnels (Bronze, Cast Iron, Steel, Titanium, Blazesteel, Cryosteel). The Steel Chute itself is
written by tools/millworks/gen_conveyance.py; the other tiers are written here.

    python3 tools/transport/gen_transport.py

Deterministic: a rerun leaves `git status` clean. Needs Pillow and Create's jar in the Gradle cache.
The shared tag files and the lang file are not written here (they are hand-listed).
"""

import json
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, BRONZE, CREATE_JARS, MOD, open_zip, MODELS, ROOT, create_texture, recolour,  # noqa: E402
                             save_texture, write_model)

DATA = ROOT / "src/main/resources/data" / MOD

CAST = [(0.0, (30, 31, 34)), (0.33, (59, 61, 66)), (0.66, (85, 88, 94)), (1.0, (122, 126, 134))]
STEEL = [(0.0, (32, 34, 38)), (0.25, (53, 57, 63)), (0.5, (69, 74, 82)), (0.75, (131, 141, 156)), (1.0, (154, 166, 184))]
TITANIUM = [(0.0, (58, 61, 77)), (0.35, (105, 111, 136)), (0.65, (158, 166, 194)), (1.0, (205, 212, 234))]
BLAZE = [(0.0, (36, 22, 26)), (0.25, (73, 39, 34)), (0.5, (107, 50, 36)), (0.75, (244, 143, 50)), (1.0, (255, 208, 112))]

CRYO = [(0.0, (22, 38, 52)), (0.25, (46, 84, 116)), (0.5, (86, 150, 186)), (0.75, (168, 222, 244)), (1.0, (236, 250, 255))]

STAINLESS = [(0.0, (78, 84, 90)), (0.35, (130, 138, 146)), (0.65, (180, 188, 196)), (1.0, (232, 238, 242))]

LOCKED = [(0.0, (28, 20, 24)), (0.35, (66, 40, 44)), (0.7, (110, 62, 62)), (1.0, (168, 98, 88))]

TIERS = {"bronze": BRONZE, "cast_iron": CAST, "steel": STEEL, "titanium": TITANIUM, "blazesteel": BLAZE, "cryosteel": CRYO,
         "stainless_steel": STAINLESS}


def tex(name):
    return "%s:block/transport/%s" % (MOD, name)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def jar_json(member):
    return json.loads(open_zip(CREATE_JARS[-1]).read(member))


def jar_names(prefix):
    return sorted(n for n in open_zip(CREATE_JARS[-1]).namelist() if n.startswith(prefix) and n.endswith(".json"))


def create_item_texture(name):
    return create_texture("item/" + name)


# ---- textures -------------------------------------------------------------------------------------------------------

# Create texture -> our name (per tier: <tier>_<name>)
CHUTE_TEX = {"chute": "chute", "chute_large": "chute_large", "chute_hole": "chute_hole"}
FUNNEL_TEX = {"funnel/brass_funnel": "funnel", "funnel/brass_funnel_frame": "funnel_frame", "funnel/brass_funnel_pull": "funnel_pull",
              "funnel/brass_funnel_push": "funnel_push", "funnel/brass_funnel_neutral": "funnel_neutral"}
TUNNEL_TEX = {"tunnel/brass_tunnel": "tunnel", "tunnel/brass_tunnel_top": "tunnel_top",
              "tunnel/brass_tunnel_top_window": "tunnel_top_window",
              "tunnel/brass_tunnel_top_connected": "tunnel_top_connected"}


FILTERED_TEX = {"chute": "chute", "chute_large": "chute_large", "chute_smart": "chute_smart", "chute_smart_top": "chute_smart_top",
                "chute_smart_powered": "chute_smart_powered", "funnel/funnel_open": "funnel_open",
                "funnel/funnel_closed": "funnel_closed"}


def make_textures():
    for tier, ramp in TIERS.items():
        save_texture("item/transport/%s_belt_connector" % tier, recolour(create_item_texture("belt_connector"), ramp))
    for tier, ramp in TIERS.items():
        for table in (CHUTE_TEX, FUNNEL_TEX, TUNNEL_TEX):
            for src, dst in table.items():
                if table is CHUTE_TEX and tier == "steel":
                    continue  # Millworks' own Steel Chute
                save_texture("block/transport/%s_%s" % (tier, dst), recolour(create_texture("block/" + src), ramp))
        for src, dst in FILTERED_TEX.items():
            save_texture("block/transport/%s_filtered_%s" % (tier, dst), recolour(create_texture("block/" + src), ramp))


# ---- models and blockstates -----------------------------------------------------------------------------------------

def funnel_textures(tier, textures):
    mapping = {"create:block/funnel/brass_funnel": tex(tier + "_funnel"),
               "create:block/funnel/brass_funnel_frame": tex(tier + "_funnel_frame"),
               "create:block/funnel/brass_funnel_pull": tex(tier + "_funnel_pull"),
               "create:block/funnel/brass_funnel_push": tex(tier + "_funnel_push"),
               "create:block/funnel/brass_funnel_neutral": tex(tier + "_funnel_neutral"),
               "create:block/brass_block": tex(tier + "_funnel")}
    return {k: mapping.get(v, v) for k, v in textures.items()}


def make_chutes():
    models = ["block", "block_intersection", "block_windowed", "block_diagonal", "block_diagonal_intersection",
              "block_diagonal_encased"]
    for tier in TIERS:
        if tier == "steel":
            continue
        cmap = {"create:block/chute": tex(tier + "_chute"), "create:block/chute_large": tex(tier + "_chute_large"),
                "create:block/chute_hole": tex(tier + "_chute_hole"),
                "create:block/industrial_iron_block": tex(tier + "_chute_large"),
                "create:block/industrial_iron_block_top": tex(tier + "_chute_large")}
        for name in models:
            parent = jar_json("assets/create/models/block/chute/%s.json" % name)
            write_model("block/transport/%s_chute/%s" % (tier, name), {
                "parent": "create:block/chute/" + name, "textures": {k: cmap[v] for k, v in parent["textures"].items()}})
        state = json.dumps(jar_json("assets/create/blockstates/chute.json")).replace(
            "create:block/chute/", "%s:block/transport/%s_chute/" % (MOD, tier))
        write_json(ASSETS / ("blockstates/%s_chute.json" % tier), json.loads(state))
        write_json(MODELS / ("item/%s_chute.json" % tier), {"parent": "%s:block/transport/%s_chute/block" % (MOD, tier)})


def make_filtered_chutes():
    for tier in TIERS:
        remap = {"create:block/" + src: tex("%s_filtered_%s" % (tier, dst)) for src, dst in FILTERED_TEX.items()}
        block = jar_json("assets/create/models/block/smart_chute/block.json")
        write_model("block/transport/%s_filtered_chute/block" % tier, {
            "parent": block["parent"], "textures": {k: remap.get(v, v) for k, v in block["textures"].items()},
            "elements": block["elements"]})
        powered = jar_json("assets/create/models/block/smart_chute/block_powered.json")
        write_model("block/transport/%s_filtered_chute/block_powered" % tier, {
            "parent": "%s:block/transport/%s_filtered_chute/block" % (MOD, tier),
            "textures": {k: remap.get(v, v) for k, v in powered["textures"].items()}})
        write_json(ASSETS / ("blockstates/%s_filtered_chute.json" % tier), {"variants": {
            "powered=false": {"model": "%s:block/transport/%s_filtered_chute/block" % (MOD, tier)},
            "powered=true": {"model": "%s:block/transport/%s_filtered_chute/block_powered" % (MOD, tier)}}})
        write_model("item/%s_filtered_chute" % tier, {"parent": "%s:block/transport/%s_filtered_chute/block" % (MOD, tier)})


def make_funnels():
    for tier in TIERS:
        for kind, base in (("funnel", "brass_funnel"), ("belt_funnel", "brass_belt_funnel")):
            state = json.dumps(jar_json("assets/create/blockstates/%s.json" % base))
            state = state.replace("create:block/" + base, "%s:block/transport/%s_%s" % (MOD, tier, kind))
            write_json(ASSETS / ("blockstates/%s_%s.json" % (tier, kind)), json.loads(state))
            for member in jar_names("assets/create/models/block/%s_" % base):
                name = member.rsplit("/", 1)[1][:-5]
                model = jar_json(member)
                model["textures"] = funnel_textures(tier, model["textures"])
                write_model("block/transport/%s_%s" % (tier, kind) + name[len(base):], model)
        item = jar_json("assets/create/models/item/brass_funnel.json")
        item["textures"] = funnel_textures(tier, item["textures"])
        write_model("item/%s_funnel" % tier, item)
        # the belt funnel has no item of its own (it drops the funnel), but every block needs an item model
        write_model("item/%s_belt_funnel" % tier, {"parent": "%s:item/%s_funnel" % (MOD, tier)})


def make_tunnels():
    for tier in TIERS:
        for member in jar_names("assets/create/models/block/tunnel/brass_tunnel/"):
            shape = member.rsplit("/", 1)[1][:-5]
            model = jar_json(member)
            m = {"create:block/funnel/brass_funnel_neutral": tex(tier + "_funnel_neutral"),
                 "create:block/funnel/brass_funnel_frame": tex(tier + "_funnel_frame"),
                 "create:block/brass_block": tex(tier + "_funnel"),
                 "create:block/tunnel/brass_tunnel": tex(tier + "_tunnel"),
                 "create:block/tunnel/brass_tunnel_top": tex(tier + "_tunnel_top"),
                 "create:block/tunnel/brass_tunnel_top_window": tex(tier + "_tunnel_top_window")}
            model["textures"] = {k: m.get(v, v) for k, v in model["textures"].items()}
            write_model("block/transport/%s_tunnel/%s" % (tier, shape), model)
        state = json.dumps(jar_json("assets/create/blockstates/brass_tunnel.json")).replace(
            "create:block/tunnel/brass_tunnel/", "%s:block/transport/%s_tunnel/" % (MOD, tier))
        write_json(ASSETS / ("blockstates/%s_tunnel.json" % tier), json.loads(state))
        item = jar_json("assets/create/models/item/brass_tunnel.json")
        m = {"create:block/funnel/brass_funnel_neutral": tex(tier + "_funnel_neutral"),
             "create:block/funnel/brass_funnel_frame": tex(tier + "_funnel_frame"),
             "create:block/brass_block": tex(tier + "_funnel"),
             "create:block/tunnel/brass_tunnel": tex(tier + "_tunnel"),
             "create:block/tunnel/brass_tunnel_top": tex(tier + "_tunnel_top")}
        item["textures"] = {k: m.get(v, v) for k, v in item["textures"].items()}
        write_model("item/%s_tunnel" % tier, item)


# ---- vaults, depots and the vault blocks -----------------------------------------------------------------------------

VAULT_PARTS = ["top", "front", "side", "bottom"]
VAULT_SIZES = ["small", "medium", "large"]
VAULT_KINDS = dict(TIERS, locked=LOCKED)  # the Locked Vault has its own look


def make_vaults():
    for kind, ramp in VAULT_KINDS.items():
        block = kind + "_vault"
        for part in VAULT_PARTS:
            for size in VAULT_SIZES:
                save_texture("block/transport/%s_%s_%s" % (block, part, size),
                             recolour(create_texture("block/vault/vault_%s_%s" % (part, size)), ramp))
        model = jar_json("assets/create/models/block/item_vault.json")
        names = {"0": "bottom", "1": "front", "2": "side", "3": "top", "particle": "top"}
        model["textures"] = {k: tex("%s_%s_small" % (block, names[k])) for k in model["textures"]}
        write_model("block/transport/" + block, model)
        write_model("item/" + block, {"parent": "%s:block/transport/%s" % (MOD, block)})
        variants = {}
        for axis, rot in (("x", 90), ("z", 0)):
            for large in ("false", "true"):
                for powered in (("false", "true") if kind == "locked" else (None,)):
                    key = "axis=%s,large=%s" % (axis, large) + ("" if powered is None else ",powered=%s" % powered)
                    v = {"model": "%s:block/transport/%s" % (MOD, block)}
                    if rot:
                        v["y"] = rot
                    variants[key] = v
        write_json(ASSETS / ("blockstates/%s.json" % block), {"variants": variants})


def make_depots():
    for tier, ramp in TIERS.items():
        for name in ("depot_side", "depot_top", "andesite_casing"):
            save_texture("block/transport/%s_%s" % (tier, name), recolour(create_texture("block/" + name), ramp))
        model = jar_json("assets/create/models/block/depot/block.json")
        m = {"create:block/depot_side": tex(tier + "_depot_side"), "create:block/depot_top": tex(tier + "_depot_top"),
             "create:block/andesite_casing": tex(tier + "_andesite_casing")}
        model["textures"] = {k: m.get(v, v) for k, v in model["textures"].items()}
        write_model("block/transport/%s_depot" % tier, model)
        write_model("item/%s_depot" % tier, {"parent": "%s:block/transport/%s_depot" % (MOD, tier)})
        write_json(ASSETS / ("blockstates/%s_depot.json" % tier),
                   {"variants": {"waterlogged=false": {"model": "%s:block/transport/%s_depot" % (MOD, tier)},
                                 "waterlogged=true": {"model": "%s:block/transport/%s_depot" % (MOD, tier)}}})


def plate_model(front, body, depth):
    """A flat plate against the north face; the blockstate turns it to the block's facing. The holes of a see-through front show a
    dark backing half a pixel behind it."""
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": {"front": front, "body": body, "particle": body},
            "elements": [{"from": [0, 0, 0], "to": [16, 16, depth],
                          "faces": {"north": {"uv": [0, 0, 16, 16], "texture": "#front"},
                                    "south": {"uv": [0, 0, 16, 16], "texture": "#body"},
                                    "east": {"uv": [0, 0, 16, depth], "texture": "#body", "rotation": 0},
                                    "west": {"uv": [0, 0, 16, depth], "texture": "#body", "rotation": 0},
                                    "up": {"uv": [0, 0, 16, depth], "texture": "#body"},
                                    "down": {"uv": [0, 0, 16, depth], "texture": "#body"}}},
                         {"from": [0, 0, 0.5], "to": [16, 16, 0.5],
                          "faces": {"north": {"uv": [0, 0, 16, 16], "texture": "#body"}}}]}


FACING_ROT = {"north": {}, "south": {"y": 180}, "east": {"y": 90}, "west": {"y": 270}, "down": {"x": 90}, "up": {"x": 270}}


def make_vault_blocks():
    for name, front, body, depth in (("vault_interface", "steel_vault_front_small", "steel_vault_side_small", 6),
                                     ("vault_sorter", "steel_funnel_push", "steel_vault_side_small", 10)):
        write_model("block/transport/" + name, plate_model(tex(front), tex(body), depth))
        write_model("item/" + name, {"parent": "%s:block/transport/%s" % (MOD, name)})
        variants = {}
        for facing, rot in FACING_ROT.items():
            for powered in ((None,) if name == "vault_interface" else ("false", "true")):
                key = "facing=" + facing + ("" if powered is None else ",powered=" + powered)
                variants[key] = dict({"model": "%s:block/transport/%s" % (MOD, name)}, **rot)
        write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": variants})


CAVITY = 4  # how deep an open face's recess goes, in 1/16 blocks


def cavity(side):
    """The five flat walls of a recess behind an open face (the 12x12 hole of the frame texture), seen from inside."""
    d = CAVITY
    def wall(lo, hi, face):
        return {"from": lo, "to": hi, "faces": {face: {"uv": [0, 0, 12, 12], "texture": "#inner"}}}
    if side == "north":
        return [wall([2, 2, d], [14, 14, d], "north"), wall([2, 2, 0], [2, 14, d], "east"), wall([14, 2, 0], [14, 14, d], "west"),
                wall([2, 2, 0], [14, 2, d], "up"), wall([2, 14, 0], [14, 14, d], "down")]
    if side == "south":
        return [wall([2, 2, 16 - d], [14, 14, 16 - d], "south"), wall([2, 2, 16 - d], [2, 14, 16], "east"),
                wall([14, 2, 16 - d], [14, 14, 16], "west"), wall([2, 2, 16 - d], [14, 2, 16], "up"),
                wall([2, 14, 16 - d], [14, 14, 16], "down")]
    if side == "east":
        return [wall([16 - d, 2, 2], [16 - d, 14, 14], "east"), wall([16 - d, 2, 2], [16, 14, 2], "south"),
                wall([16 - d, 2, 14], [16, 14, 14], "north"), wall([16 - d, 2, 2], [16, 2, 14], "up"),
                wall([16 - d, 14, 2], [16, 14, 14], "down")]
    if side == "west":
        return [wall([d, 2, 2], [d, 14, 14], "west"), wall([0, 2, 2], [d, 14, 2], "south"),
                wall([0, 2, 14], [d, 14, 14], "north"), wall([0, 2, 2], [d, 2, 14], "up"), wall([0, 14, 2], [d, 14, 14], "down")]
    if side == "down":
        return [wall([2, d, 2], [14, d, 14], "down"), wall([2, 0, 2], [2, d, 14], "east"), wall([14, 0, 2], [14, d, 14], "west"),
                wall([2, 0, 2], [14, d, 2], "south"), wall([2, 0, 14], [14, d, 14], "north")]
    raise ValueError(side)


def router_model(open_sides, faces, frame, inner):
    """A full cube whose open faces use the funnel-frame texture (a cut-out hole) with a recess behind it. `faces` maps
    each closed side to its texture name. In the model's own frame the output is NORTH; the blockstate turns it."""
    textures = {"frame": tex(frame), "inner": tex(inner), "particle": tex(inner)}
    cube = {}
    for side in ("north", "east", "south", "west", "up", "down"):
        if side in open_sides:
            cube[side] = {"uv": [0, 0, 16, 16], "texture": "#frame"}
        else:
            textures["t_" + side] = tex(faces[side])
            cube[side] = {"uv": [0, 0, 16, 16], "texture": "#t_" + side}
    elements = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": cube}]
    for side in open_sides:
        elements += cavity(side)
    return {"parent": "minecraft:block/block", "textures": textures, "elements": elements}


def _closed(body, **over):
    d = {s: body for s in ("north", "east", "south", "west", "up", "down")}
    d.update(over)
    return d


# id: (open sides, closed-face textures, frame texture, recess texture, directional)
ROUTERS = {
    "chute_splitter": (("north", "east", "south", "west", "down"), _closed("bronze_tunnel_top"),
                       "bronze_funnel_frame", "bronze_vault_side_small", False),
    "belt_splitter": (("north", "east", "west"), _closed("steel_tunnel_top", south="steel_andesite_casing"),
                      "steel_funnel_frame", "steel_vault_side_small", True),
    "belt_merger": (("north",), _closed("steel_tunnel_top", south="steel_andesite_casing", east="steel_andesite_casing",
                                        west="steel_andesite_casing"),
                    "steel_funnel_frame", "steel_vault_side_small", True),
    "item_buffer_tunnel": (("north",), _closed("steel_vault_side_small", up="steel_vault_top_small",
                                               down="steel_vault_bottom_small"),
                           "steel_funnel_frame", "steel_vault_front_small", True),
    "overflow_funnel": (("north",), _closed("steel_tunnel_top", south="steel_depot_top"),
                        "steel_funnel_frame", "steel_vault_side_small", True),
}

# One flap strip segment (a copy of Create's belt tunnel flap) lifted so it hangs in the 12x12 hole of a router face:
# Create's hangs from y=10 down; ours from y=14 (the hole's top edge).
ROUTER_FLAP_SHIFT = 4


def make_router_flap():
    flap = jar_json("assets/create/models/block/belt_tunnel/flap.json")
    for el in flap["elements"]:
        el["from"][1] += ROUTER_FLAP_SHIFT
        el["to"][1] += ROUTER_FLAP_SHIFT
        el["rotation"]["origin"][1] += ROUTER_FLAP_SHIFT
    write_model("block/transport/router_flap", flap)


def make_routers():
    make_router_flap()
    for name, (open_sides, faces, frame, inner, directional) in ROUTERS.items():
        write_model("block/transport/" + name, router_model(open_sides, faces, frame, inner))
        write_model("item/" + name, {"parent": "%s:block/transport/%s" % (MOD, name)})
        variants = {}
        for facing, rot in FACING_ROT.items():
            variants["facing=" + facing] = dict({"model": "%s:block/transport/%s" % (MOD, name)}, **(rot if directional else {}))
        write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": variants})
    name = "stack_counter_sensor"
    write_model("block/transport/" + name, plate_model(tex("steel_funnel_pull"), tex("steel_vault_side_small"), 4))
    write_model("item/" + name, {"parent": "%s:block/transport/%s" % (MOD, name)})
    variants = {}
    for facing, rot in FACING_ROT.items():
        for power in range(16):
            variants["facing=%s,power=%d" % (facing, power)] = dict({"model": "%s:block/transport/%s" % (MOD, name)}, **rot)
    write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": variants})


# ---- loot tables and recipes ----------------------------------------------------------------------------------------

def loot(block, drop):
    write_json(DATA / ("loot_table/blocks/%s.json" % block), {
        "type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, drop)}],
                                              "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def shaped(pattern, key, result, count):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": result}}


def make_belt_connectors():
    for tier in TIERS:
        write_model("item/%s_belt_connector" % tier, {"parent": "minecraft:item/generated",
                                                      "textures": {"layer0": "%s:item/transport/%s_belt_connector" % (MOD, tier)}})


def make_loot_and_recipes():
    d = DATA / "recipe/crafting/transport"
    for tier in TIERS:
        plate = {"tag": "%s:gated/plates/%s" % (MOD, tier)}
        if tier != "steel":
            loot(tier + "_chute", tier + "_chute")
            write_json(d / (tier + "_chute.json"), shaped(["P", "P"], {"P": plate}, "%s:%s_chute" % (MOD, tier), 4))
        loot(tier + "_filtered_chute", tier + "_filtered_chute")
        write_json(d / (tier + "_filtered_chute.json"), shaped(["PSP"], {"P": plate, "S": {"item": "create:smart_chute"}},
                                                               "%s:%s_filtered_chute" % (MOD, tier), 2))
        loot(tier + "_funnel", tier + "_funnel")
        loot(tier + "_belt_funnel", tier + "_funnel")
        loot(tier + "_tunnel", tier + "_tunnel")
        write_json(d / (tier + "_belt_connector.json"), shaped(["P", "C", "P"], {"P": plate, "C": {"item": "create:belt_connector"}},
                                                               "%s:%s_belt_connector" % (MOD, tier), 1))
        write_json(d / (tier + "_funnel.json"), shaped(["PFP"], {"P": plate, "F": {"item": "create:brass_funnel"}},
                                                       "%s:%s_funnel" % (MOD, tier), 2))
        write_json(d / (tier + "_tunnel.json"), shaped(["PTP"], {"P": plate, "T": {"item": "create:brass_tunnel"}},
                                                       "%s:%s_tunnel" % (MOD, tier), 2))
        loot(tier + "_vault", tier + "_vault")
        write_json(d / (tier + "_vault.json"), shaped(["PVP"], {"P": plate, "V": {"item": "create:item_vault"}},
                                                      "%s:%s_vault" % (MOD, tier), 2))
        loot(tier + "_depot", tier + "_depot")
        write_json(d / (tier + "_depot.json"), shaped(["PDP"], {"P": plate, "D": {"item": "create:depot"}},
                                                      "%s:%s_depot" % (MOD, tier), 2))
    steel_plate = {"tag": "%s:gated/plates/steel" % MOD}
    hopper = {"item": "minecraft:hopper"}
    for name, pattern, key in (
            ("chute_splitter", ["P", "C", "H"], {"P": steel_plate, "C": {"item": MOD + ":steel_chute"}, "H": hopper}),
            ("belt_splitter", ["PBP", " H "], {"P": steel_plate, "B": {"item": MOD + ":steel_belt_connector"}, "H": hopper}),
            ("belt_merger", ["HBH", " P "], {"P": steel_plate, "B": {"item": MOD + ":steel_belt_connector"}, "H": hopper}),
            ("item_buffer_tunnel", ["PTP", " B "], {"P": steel_plate, "T": {"item": MOD + ":steel_tunnel"}, "B": {"item": "minecraft:barrel"}}),
            ("overflow_funnel", ["PFP", " C "], {"P": steel_plate, "F": {"item": MOD + ":steel_funnel"},
                                                  "C": {"item": "minecraft:comparator"}}),
            ("stack_counter_sensor", ["PCP"], {"P": steel_plate, "C": {"item": "minecraft:comparator"}})):
        loot(name, name)
        write_json(d / (name + ".json"), shaped(pattern, key, "%s:%s" % (MOD, name), 1))
    loot("locked_vault", "locked_vault")
    write_json(d / "locked_vault.json", shaped(["T", "V"], {"T": {"item": "minecraft:tripwire_hook"},
                                                           "V": {"item": "%s:steel_vault" % MOD}}, "%s:locked_vault" % MOD, 1))
    loot("vault_interface", "vault_interface")
    write_json(d / "vault_interface.json", shaped(["P", "H", "P"], {"P": steel_plate, "H": {"item": "create:item_hatch"}},
                                                  "%s:vault_interface" % MOD, 1))
    loot("vault_sorter", "vault_sorter")
    write_json(d / "vault_sorter.json", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [
        {"item": "%s:steel_funnel" % MOD}, {"item": "%s:vault_interface" % MOD}],
        "result": {"count": 1, "id": "%s:vault_sorter" % MOD}})


if __name__ == "__main__":
    make_textures()
    make_chutes()
    make_filtered_chutes()
    make_routers()
    make_funnels()
    make_tunnels()
    make_belt_connectors()
    make_vaults()
    make_depots()
    make_vault_blocks()
    make_loot_and_recipes()
    print("Transport assets written.")
