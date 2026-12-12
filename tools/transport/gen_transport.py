#!/usr/bin/env python3
"""Transportation and Storage update: textures, models, blockstates, item models, loot tables and recipes of the tiered
chutes, funnels (and belt funnels) and tunnels (Bronze, Cast Iron, Steel, Titanium, Blazesteel). The Steel Chute itself is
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
from workshop_common import (ASSETS, BRONZE, CREATE_JARS, MOD, MODELS, ROOT, create_texture, recolour,  # noqa: E402
                             save_texture, write_model)

DATA = ROOT / "src/main/resources/data" / MOD

CAST = [(0.0, (30, 31, 34)), (0.33, (59, 61, 66)), (0.66, (85, 88, 94)), (1.0, (122, 126, 134))]
STEEL = [(0.0, (32, 34, 38)), (0.25, (53, 57, 63)), (0.5, (69, 74, 82)), (0.75, (131, 141, 156)), (1.0, (154, 166, 184))]
TITANIUM = [(0.0, (58, 61, 77)), (0.35, (105, 111, 136)), (0.65, (158, 166, 194)), (1.0, (205, 212, 234))]
BLAZE = [(0.0, (36, 22, 26)), (0.25, (73, 39, 34)), (0.5, (107, 50, 36)), (0.75, (244, 143, 50)), (1.0, (255, 208, 112))]

LOCKED = [(0.0, (28, 20, 24)), (0.35, (66, 40, 44)), (0.7, (110, 62, 62)), (1.0, (168, 98, 88))]

TIERS = {"bronze": BRONZE, "cast_iron": CAST, "steel": STEEL, "titanium": TITANIUM, "blazesteel": BLAZE}


def tex(name):
    return "%s:block/transport/%s" % (MOD, name)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def jar_json(member):
    with zipfile.ZipFile(CREATE_JARS[-1]) as z:
        return json.loads(z.read(member))


def jar_names(prefix):
    with zipfile.ZipFile(CREATE_JARS[-1]) as z:
        return sorted(n for n in z.namelist() if n.startswith(prefix) and n.endswith(".json"))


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
    """A flat plate against the north face; the blockstate turns it to the block's facing."""
    return {"parent": "minecraft:block/block", "textures": {"front": front, "body": body, "particle": body},
            "elements": [{"from": [0, 0, 0], "to": [16, 16, depth],
                          "faces": {"north": {"uv": [0, 0, 16, 16], "texture": "#front"},
                                    "south": {"uv": [0, 0, 16, 16], "texture": "#body"},
                                    "east": {"uv": [0, 0, 16, depth], "texture": "#body", "rotation": 0},
                                    "west": {"uv": [0, 0, 16, depth], "texture": "#body", "rotation": 0},
                                    "up": {"uv": [0, 0, 16, depth], "texture": "#body"},
                                    "down": {"uv": [0, 0, 16, depth], "texture": "#body"}}}]}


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


ROUTERS = {  # id: (front, body, depth)
    "chute_splitter": ("bronze_chute_large", "bronze_chute_large", 16, False),
    "belt_splitter": ("steel_funnel_push", "steel_tunnel_top", 16, True),
    "belt_merger": ("steel_funnel_push", "steel_tunnel", 16, True),
    "item_buffer_tunnel": ("steel_tunnel_top_window", "steel_tunnel", 16, True),
    "overflow_funnel": ("steel_funnel_push", "steel_funnel_frame", 16, True),
}


def make_routers():
    for name, (front, body, depth, directional) in ROUTERS.items():
        write_model("block/transport/" + name, plate_model(tex(front), tex(body), depth))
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
