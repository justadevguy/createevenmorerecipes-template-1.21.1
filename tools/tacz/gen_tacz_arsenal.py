#!/usr/bin/env python3
"""Generate TaCZ Arsenal assets, TaCZ gun pack entries, recipes, tags, advancements, and lang."""
from __future__ import annotations

import array
import json
import re
import sys
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "createevenmorerecipes"
DATA = RES / "data" / "createevenmorerecipes"
TACZ_PACK = ROOT / "run" / "tacz" / "tacz_default_gun"
if not TACZ_PACK.exists():  # a git worktree (.worktrees/<name>) uses the main checkout's git-ignored run/ directory
    TACZ_PACK = ROOT.parent.parent / "run" / "tacz" / "tacz_default_gun"

PALETTES = {
    "dreadite": ((132, 72, 196), (84, 40, 132), (232, 190, 255)),
    "verdigris": ((86, 166, 138), (46, 104, 92), (214, 140, 96)),
    "bronze": ((196, 132, 66), (138, 86, 36), (235, 178, 108)),
    "wrought_iron": ((124, 120, 118), (78, 74, 72), (172, 168, 164)),
    "steel": ((142, 150, 160), (88, 94, 104), (194, 202, 212)),
    "tool_steel": ((98, 110, 128), (58, 66, 80), (150, 166, 186)),
    "spring_steel": ((120, 138, 158), (72, 86, 102), (176, 196, 216)),
    "hardened_steel": ((74, 82, 92), (42, 48, 56), (126, 138, 150)),
    "cast_iron": ((68, 66, 70), (40, 38, 42), (108, 106, 112)),
    "red_alloy": ((184, 52, 52), (118, 28, 28), (236, 98, 86)),
    "blazesteel": ((214, 104, 34), (132, 46, 16), (255, 184, 72)),
    "titanium_carbide": ((164, 174, 196), (102, 110, 130), (218, 228, 248)),
    "pewter": ((166, 172, 168), (110, 116, 112), (212, 218, 214)),
    "gold": ((236, 196, 62), (174, 128, 24), (255, 236, 128)),
    "wood": ((132, 90, 52), (86, 56, 30), (168, 118, 74)),
    "slime": ((118, 194, 82), (72, 134, 48), (166, 234, 126)),
    "cryosteel": ((96, 168, 214), (44, 96, 150), (190, 232, 250)),  # Deep Freeze chat 4: the Cryo Launcher
}


def write_json(path: Path, obj: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def strip_json_comments(text: str) -> str:
    text = re.sub(r"//[^\n]*", "", text)
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    text = re.sub(r",(\s*[}\]])", r"\1", text)
    return text


def load_tacz_json(rel: str) -> dict:
    p = TACZ_PACK / rel
    return json.loads(strip_json_comments(p.read_text()))


def tint_image(src: Path, dst: Path, tint_rgb: tuple[int, int, int], strength: float = 0.55) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.open(src).convert("RGBA")
    tr, tg, tb = tint_rgb
    # Textures repeat a handful of colours: the same arithmetic per unique RGBA colour (identical output), then one remap
    # over the pixels read as little-endian uint32 (r | g << 8 | b << 16 | a << 24), which is far cheaper than tuples.
    remap = {}
    for _, (r, g, b, a) in img.getcolors(img.width * img.height):
        if a == 0:
            continue
        lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
        nr = int(r * (1 - strength) + (tr * lum * 1.35) * strength)
        ng = int(g * (1 - strength) + (tg * lum * 1.35) * strength)
        nb = int(b * (1 - strength) + (tb * lum * 1.35) * strength)
        remap[r | g << 8 | b << 16 | a << 24] = (max(0, min(255, nr)) | max(0, min(255, ng)) << 8
                                                  | max(0, min(255, nb)) << 16 | a << 24)
    words = array.array("I", img.tobytes())
    if sys.byteorder == "big":
        words.byteswap()
    get = remap.get
    out = array.array("I", [get(w, w) for w in words])
    if sys.byteorder == "big":
        out.byteswap()
    img = Image.frombytes("RGBA", img.size, out.tobytes())
    img.save(dst)


def draw_knife_icon(dst: Path, blade_mat: str, hilt_mat: str, accent_mat: str) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    bm, bd, bh = PALETTES[blade_mat]
    hm, hd, hh = PALETTES[hilt_mat]
    am, ad, ah = PALETTES[accent_mat]
    # Diagonal blade from (5,10) to (13,2)
    for i in range(8):
        x, y = 6 + i, 9 - i
        d.point((x, y), fill=bm)
        if x + 1 < 15:
            d.point((x + 1, y), fill=bh)
        if y + 1 < 15:
            d.point((x, y + 1), fill=bd)
    d.point((14, 1), fill=bh)
    d.point((13, 1), fill=bh)
    # Crossguard
    for dx, dy in [(-1, -1), (0, 0), (1, 1), (2, 2)]:
        d.point((5 + dx, 10 + dy), fill=am)
    # Handle
    for i in range(1, 4):
        d.point((5 - i, 10 + i), fill=hm)
        d.point((5 - i + 1, 10 + i), fill=hd)
    d.point((2, 13), fill=ah)
    img.save(dst)


def draw_grenade_icon(dst: Path, body_mat: str, band_mat: str) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    bm, bd, bh = PALETTES[body_mat]
    am, ad, ah = PALETTES[band_mat]
    # Body oval
    d.rectangle([5, 5, 10, 12], fill=bm, outline=bd)
    d.line([6, 6, 6, 11], fill=bh)
    # Band
    d.line([5, 8, 10, 8], fill=am)
    d.line([5, 9, 10, 9], fill=ah)
    # Fuse & Spoon
    d.rectangle([6, 3, 9, 4], fill=PALETTES["steel"][0])
    d.line([9, 3, 11, 5], fill=PALETTES["steel"][2])
    d.line([11, 5, 11, 9], fill=PALETTES["steel"][1])
    # Pull ring
    d.rectangle([4, 2, 5, 4], outline=PALETTES["gold"][0])
    img.save(dst)


def draw_part_icon(dst: Path, kind: str, mat: str, accent: str) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    m, dk, hi = PALETTES[mat]
    am, ad, ah = PALETTES[accent]
    if "receiver" in kind:
        d.rectangle([2, 5, 13, 10], fill=m, outline=dk)
        d.line([3, 6, 12, 6], fill=hi)
        d.rectangle([4, 7, 8, 8], fill=dk)
        d.rectangle([10, 7, 11, 9], fill=am)
        d.rectangle([4, 10, 6, 12], fill=dk)
    elif "barrel" in kind:
        d.rectangle([2, 6, 13, 9], fill=m, outline=dk)
        d.line([3, 7, 12, 7], fill=hi)
        d.rectangle([13, 7, 14, 8], fill=am)
    elif "trigger" in kind:
        d.rectangle([4, 4, 11, 7], fill=m, outline=dk)
        d.rectangle([6, 7, 9, 11], outline=am)
        d.point((8, 9), fill=ah)
    else:  # thermal_core
        d.rectangle([4, 4, 11, 11], fill=m, outline=dk)
        d.rectangle([6, 6, 9, 9], fill=ah, outline=am)
    img.save(dst)


GUN_PARTS = [
    ("stamped_bronze_receiver", "Stamped Bronze Receiver", "bronze", "wrought_iron",
     "A press-formed bronze receiver housing for early kinetic firearms."),
    ("machined_steel_receiver", "Machined Steel Receiver", "steel", "bronze",
     "A precision-milled steel receiver fitted with bronze bushings."),
    ("hardened_heavy_receiver", "Hardened Heavy Receiver", "hardened_steel", "titanium_carbide",
     "A reinforced hardened-steel receiver built for high-pressure calibers."),
    ("rifled_tool_steel_barrel", "Rifled Tool-Steel Barrel", "tool_steel", "steel",
     "A precision-bored tool-steel barrel for high-velocity accuracy."),
    ("clockwork_trigger_assembly", "Clockwork Trigger Assembly", "spring_steel", "bronze",
     "A spring-loaded sear and trigger mechanism."),
    ("thermal_core_assembly", "Thermal Core Assembly", "blazesteel", "red_alloy",
     "An energized blazesteel heating core for thermal weaponry."),
]

KNIVES = [
    ("bronze_trench_knife", "Bronze Trench Knife", "bronze", "wood", "wrought_iron",
     "Fast early-tier trench blade; delivers extra knockback on hit.",
     ["BB ", "WRW", " C "], {"B": {"tag": "createevenmorerecipes:gated/plates/bronze"},
                              "W": {"tag": "createevenmorerecipes:gated/bolts/wrought_iron"},
                              "R": {"tag": "createevenmorerecipes:gated/rods/bronze"},
                              "C": {"item": "minecraft:copper_ingot"}}),
    ("steel_combat_knife", "Steel Combat Knife", "steel", "bronze", "gold",
     "25%% chance on hit to strike a critical blow.",
     ["SS ", "BGB", " S "], {"S": {"tag": "createevenmorerecipes:gated/plates/steel"},
                              "B": {"tag": "createevenmorerecipes:gated/bushings/bronze"},
                              "G": {"item": "minecraft:gold_ingot"}}),
    ("tool_steel_stiletto", "Tool-Steel Stiletto", "tool_steel", "steel", "steel",
     "Deals bonus armor-piercing damage against armored targets.",
     ["TT ", "SRS", " R "], {"T": {"tag": "createevenmorerecipes:gated/plates/tool_steel"},
                              "S": {"tag": "createevenmorerecipes:gated/bolts/steel"},
                              "R": {"tag": "createevenmorerecipes:gated/rods/tool_steel"}}),
    ("red_alloy_shock_knife", "Red-Alloy Shock Knife", "red_alloy", "bronze", "gold",
     "Discharges a shock on hit, slowing and weakening targets.",
     ["RR ", "WBW", " S "], {"R": {"tag": "createevenmorerecipes:gated/plates/red_alloy"},
                              "W": {"tag": "createevenmorerecipes:gated/wires/red_alloy"},
                              "B": {"tag": "createevenmorerecipes:gated/bushings/silicon_bronze"},
                              "S": {"tag": "createevenmorerecipes:gated/rods/steel"}}),
    ("blazesteel_thermal_blade", "Blazesteel Thermal Blade", "blazesteel", "gold", "blazesteel",
     "Ignites targets and deals bonus fire damage to burning foes.",
     ["BB ", "NGN", " R "], {"B": {"tag": "createevenmorerecipes:gated/plates/blazesteel"},
                              "N": {"tag": "createevenmorerecipes:gated/wires/nichrome"},
                              "G": {"item": "minecraft:gold_ingot"},
                              "R": {"tag": "createevenmorerecipes:gated/rods/blazesteel"}}),
    ("titanium_carbide_kukri", "Titanium-Carbide Kukri", "titanium_carbide", "hardened_steel", "titanium_carbide",
     "Heavy tactical kukri that cleaves nearby enemies on hit.",
     ["TT ", "BNB", " R "], {"T": {"tag": "createevenmorerecipes:gated/plates/titanium_carbide"},
                              "B": {"tag": "createevenmorerecipes:gated/bolts/titanium"},
                              "N": {"item": "minecraft:netherite_scrap"},
                              "R": {"tag": "createevenmorerecipes:gated/rods/tool_steel"}}),
]

GRENADES = [
    ("steel_frag_grenade", "Steel Frag Grenade", "steel", "red_alloy",
     "Bouncing fragmentation grenade that sprays shrapnel without breaking blocks.",
     [" B ", "SPS", " N "], {"B": {"tag": "createevenmorerecipes:gated/bolts/wrought_iron"},
                              "S": {"tag": "createevenmorerecipes:gated/plates/steel"},
                              "P": {"item": "createevenmorerecipes:smokeless_powder"},
                              "N": {"tag": "createevenmorerecipes:gated/nuggets/cast_iron"}}),
    ("blazesteel_thermite_grenade", "Blazesteel Thermite Grenade", "blazesteel", "gold",
     "Ignites a superheated zone that burns targets in its radius.",
     [" F ", "BPB", " F "], {"B": {"tag": "createevenmorerecipes:gated/plates/blazesteel"},
                              "P": {"item": "createevenmorerecipes:smokeless_powder"},
                              "F": {"item": "minecraft:blaze_powder"}}),
    ("pewter_flashbang_grenade", "Pewter Flashbang Grenade", "pewter", "gold",
     "Blinds, slows, and weakens nearby mobs with no block damage.",
     [" G ", "PQP", " G "], {"P": {"tag": "createevenmorerecipes:gated/plates/pewter"},
                              "Q": {"item": "minecraft:gunpowder"},
                              "G": {"item": "minecraft:glowstone_dust"}}),
    ("red_alloy_emp_grenade", "Red-Alloy EMP Grenade", "red_alloy", "steel",
     "Emits an electromagnetic pulse that stuns and heavily damages armored foes.",
     [" W ", "RCR", " W "], {"R": {"tag": "createevenmorerecipes:gated/plates/red_alloy"},
                              "W": {"tag": "createevenmorerecipes:gated/wires/red_alloy"},
                              "C": {"item": "minecraft:copper_ingot"}}),
    ("sticky_steel_grenade", "Sticky Steel Grenade", "steel", "slime",
     "Adheres to blocks or entities on impact before detonating.",
     [" L ", "SPS", " L "], {"S": {"tag": "createevenmorerecipes:gated/plates/steel"},
                              "P": {"item": "createevenmorerecipes:smokeless_powder"},
                              "L": {"item": "minecraft:slime_ball"}}),
    ("hardened_demolition_charge", "Hardened Demolition Charge", "hardened_steel", "blazesteel",
     "Heavy siege charge that shatters blocks and fortifications.",
     [" G ", "HTH", " P "], {"H": {"tag": "createevenmorerecipes:gated/plates/hardened_steel"},
                              "G": {"tag": "createevenmorerecipes:gated/springs/spring_steel"},
                              "T": {"item": "minecraft:tnt"},
                              "P": {"item": "createevenmorerecipes:smokeless_powder"}}),
]

GUNS = [
    {
        "id": "bronze_trench_revolver",
        "name": "Bronze Trench Revolver",
        "desc": "Tier 1 Bronze-framed kinetic sidearm chambered in .357 Magnum.",
        "type": "pistol",
        "base": "deagle",
        "palette": "bronze",
        "ammo": "tacz:357mag",
        "damage": 14.0,
        "rpm": 260,
        "ammo_amount": 6,
        "ignite": False,
        "pierce": 1,
        "materials": [
            ({"item": "createevenmorerecipes:stamped_bronze_receiver"}, 1),
            ({"item": "createevenmorerecipes:clockwork_trigger_assembly"}, 1),
            ({"tag": "createevenmorerecipes:gated/plates/bronze"}, 3),
            ({"tag": "createevenmorerecipes:gated/bushings/bronze"}, 2),
        ],
    },
    {
        "id": "wrought_iron_coach_gun",
        "name": "Wrought-Iron Coach Gun",
        "desc": "Tier 1 double-barrel 12g scattergun with clockwork lockwork.",
        "type": "shotgun",
        "base": "db_short",
        "palette": "wrought_iron",
        "ammo": "tacz:12g",
        "damage": 4.2,
        "rpm": 220,
        "ammo_amount": 2,
        "ignite": False,
        "pierce": 1,
        "materials": [
            ({"item": "createevenmorerecipes:stamped_bronze_receiver"}, 1),
            ({"item": "createevenmorerecipes:clockwork_trigger_assembly"}, 1),
            ({"tag": "createevenmorerecipes:gated/plates/wrought_iron"}, 4),
            ({"tag": "createevenmorerecipes:gated/rods/wrought_iron"}, 2),
        ],
    },
    {
        "id": "steel_industrial_smg",
        "name": "Steel Industrial SMG",
        "desc": "Tier 2 high-rate 9mm submachine gun built with spring-steel internals.",
        "type": "smg",
        "base": "hk_mp5a5",
        "palette": "steel",
        "ammo": "tacz:9mm",
        "damage": 6.5,
        "rpm": 820,
        "ammo_amount": 32,
        "ignite": False,
        "pierce": 1,
        "materials": [
            ({"item": "createevenmorerecipes:machined_steel_receiver"}, 1),
            ({"item": "createevenmorerecipes:clockwork_trigger_assembly"}, 1),
            ({"tag": "createevenmorerecipes:gated/plates/steel"}, 4),
            ({"tag": "createevenmorerecipes:gated/springs/spring_steel"}, 2),
        ],
    },
    {
        "id": "tool_steel_marksman_rifle",
        "name": "Tool-Steel Marksman Rifle",
        "desc": "Tier 2 precision .308 rifle with a rifled tool-steel barrel.",
        "type": "dmr",
        "base": "hk_g3",
        "palette": "tool_steel",
        "ammo": "tacz:308",
        "damage": 16.5,
        "rpm": 320,
        "ammo_amount": 20,
        "ignite": False,
        "pierce": 2,
        "materials": [
            ({"item": "createevenmorerecipes:machined_steel_receiver"}, 1),
            ({"item": "createevenmorerecipes:rifled_tool_steel_barrel"}, 1),
            ({"tag": "createevenmorerecipes:gated/plates/tool_steel"}, 3),
            ({"item": "minecraft:gold_ingot"}, 1),
        ],
    },
    {
        "id": "spring_steel_riot_shotgun",
        "name": "Spring-Steel Riot Shotgun",
        "desc": "Tier 2 semi-automatic 12g combat shotgun with reinforced recoil springs.",
        "type": "shotgun",
        "base": "m1014",
        "palette": "spring_steel",
        "ammo": "tacz:12g",
        "damage": 4.8,
        "rpm": 260,
        "ammo_amount": 8,
        "ignite": False,
        "pierce": 1,
        "materials": [
            ({"item": "createevenmorerecipes:machined_steel_receiver"}, 1),
            ({"item": "createevenmorerecipes:rifled_tool_steel_barrel"}, 1),
            ({"tag": "createevenmorerecipes:gated/springs/spring_steel"}, 3),
            ({"tag": "createevenmorerecipes:gated/plates/cast_iron"}, 2),
        ],
    },
    {
        "id": "blazesteel_thermal_lmg",
        "name": "Blazesteel Thermal LMG",
        "desc": "Tier 3 suppressive 5.56x45 machine gun that superheats rounds on fire.",
        "type": "mg",
        "base": "fn_evolys",
        "palette": "blazesteel",
        "ammo": "tacz:556x45",
        "damage": 9.5,
        "rpm": 760,
        "ammo_amount": 100,
        "ignite": True,
        "pierce": 2,
        "materials": [
            ({"item": "createevenmorerecipes:hardened_heavy_receiver"}, 1),
            ({"item": "createevenmorerecipes:thermal_core_assembly"}, 1),
            ({"tag": "createevenmorerecipes:gated/plates/blazesteel"}, 5),
            ({"tag": "createevenmorerecipes:gated/bolts/titanium"}, 4),
        ],
    },
    {
        "id": "titanium_carbide_amr",
        "name": "Titanium-Carbide Anti-Materiel Rifle",
        "desc": "Tier 3 heavy .50 BMG anti-materiel rifle with extreme penetration.",
        "type": "sniper",
        "base": "m107",
        "palette": "titanium_carbide",
        "ammo": "tacz:50bmg",
        "damage": 42.0,
        "rpm": 110,
        "ammo_amount": 10,
        "ignite": False,
        "pierce": 4,
        "materials": [
            ({"item": "createevenmorerecipes:hardened_heavy_receiver"}, 1),
            ({"item": "createevenmorerecipes:rifled_tool_steel_barrel"}, 1),
            ({"tag": "createevenmorerecipes:gated/plates/titanium_carbide"}, 6),
            ({"tag": "createevenmorerecipes:gated/bushings/titanium_carbide"}, 2),
        ],
    },
    {
        "id": "cast_iron_40mm_launcher",
        "name": "Cast-Iron 40mm Launcher",
        "desc": "Tier 2 heavy-walled 40mm grenade launcher forged from cast iron.",
        "type": "rpg",
        "base": "m320",
        "palette": "cast_iron",
        "ammo": "tacz:40mm",
        "damage": 26.0,
        "rpm": 65,
        "ammo_amount": 1,
        "ignite": False,
        "pierce": 1,
        "materials": [
            ({"item": "createevenmorerecipes:machined_steel_receiver"}, 1),
            ({"item": "createevenmorerecipes:clockwork_trigger_assembly"}, 1),
            ({"tag": "createevenmorerecipes:gated/plates/cast_iron"}, 5),
            ({"tag": "createevenmorerecipes:gated/flanges/cast_iron"}, 2),
        ],
    },
]

ATTACHMENTS = [
    {
        "id": "bronze_bayonet",
        "name": "Bronze Bayonet",
        "desc": "Early-tier bayonet that boosts gun melee reach and damage.",
        "type": "muzzle",
        "base": "bayonet_m9",
        "palette": "bronze",
        "tags": ["bayonet_ar", "bayonet_ak", "bayonet_other"],
        "materials": [
            ({"tag": "createevenmorerecipes:gated/plates/bronze"}, 2),
            ({"tag": "createevenmorerecipes:gated/bolts/wrought_iron"}, 2),
        ],
    },
    {
        "id": "steel_combat_bayonet",
        "name": "Steel Combat Bayonet",
        "desc": "Heavy steel bayonet with superior melee damage.",
        "type": "muzzle",
        "base": "bayonet_m9",
        "palette": "steel",
        "tags": ["bayonet_ar", "bayonet_ak", "bayonet_other"],
        "materials": [
            ({"tag": "createevenmorerecipes:gated/plates/steel"}, 2),
            ({"tag": "createevenmorerecipes:gated/bushings/bronze"}, 2),
            ({"item": "minecraft:gold_ingot"}, 1),
        ],
    },
    {
        "id": "tool_steel_suppressor",
        "name": "Tool-Steel Suppressor",
        "desc": "Baffled tool-steel suppressor that muffles gunfire and improves range.",
        "type": "muzzle",
        "base": "muzzle_silencer_phantom_s1",
        "palette": "tool_steel",
        "tags": ["muzzle_silencer", "pistol_silencer"],
        "materials": [
            ({"tag": "createevenmorerecipes:gated/rods/tool_steel"}, 1),
            ({"tag": "createevenmorerecipes:gated/plates/steel"}, 2),
            ({"tag": "createevenmorerecipes:gated/bushings/silicon_bronze"}, 2),
        ],
    },
    {
        "id": "spring_steel_extended_mag",
        "name": "Spring-Steel Extended Magazine",
        "desc": "High-tension spring-steel magazine increasing capacity.",
        "type": "extended_mag",
        "base": "extended_mag_2",
        "palette": "spring_steel",
        "tags": ["extended_mag", "light_extended_mag"],
        "materials": [
            ({"tag": "createevenmorerecipes:gated/plates/steel"}, 2),
            ({"tag": "createevenmorerecipes:gated/springs/spring_steel"}, 2),
        ],
    },
    {
        "id": "red_alloy_reflex_sight",
        "name": "Red-Alloy Reflex Sight",
        "desc": "Illuminated red-alloy optic for fast target acquisition.",
        "type": "scope",
        "base": "oem_sight_1",
        "palette": "red_alloy",
        "tags": ["scope_sight", "pistol_sight"],
        "materials": [
            ({"tag": "createevenmorerecipes:gated/plates/steel"}, 1),
            ({"tag": "createevenmorerecipes:gated/wires/red_alloy"}, 2),
            ({"item": "minecraft:glass_pane"}, 1),
        ],
    },
]


def main() -> None:
    if not TACZ_PACK.exists():
        print(f"Skipping TaCZ arsenal generation: {TACZ_PACK} not found.")
        return
    lang: dict[str, str] = json.loads((ASSETS / "lang" / "en_us.json").read_text())

    # 1. Tags: gated/bushings/bronze + minecraft:swords
    write_json(DATA / "tags" / "item" / "gated" / "bushings" / "bronze.json", {
        "replace": False,
        "values": ["createevenmorerecipes:bronze_bushing"],
    })
    swords_path = RES / "data" / "minecraft" / "tags" / "item" / "swords.json"
    swords = json.loads(swords_path.read_text()) if swords_path.exists() else {"replace": False, "values": []}
    for k in KNIVES:
        sid = f"createevenmorerecipes:{k[0]}"
        if sid not in swords["values"]:
            swords["values"].append(sid)
    write_json(swords_path, swords)

    # 2. Gun parts (textures, models, lang, crafting recipes)
    for pid, pname, mat, accent, desc in GUN_PARTS:
        draw_part_icon(ASSETS / "textures" / "item" / f"{pid}.png", pid, mat, accent)
        write_json(ASSETS / "models" / "item" / f"{pid}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"createevenmorerecipes:item/{pid}"},
        })
        lang[f"item.createevenmorerecipes.{pid}"] = pname
        lang[f"item.createevenmorerecipes.{pid}.tooltip.summary"] = desc

    write_json(DATA / "recipe" / "crafting" / "stamped_bronze_receiver.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["BBB", "W W"],
        "key": {
            "B": {"tag": "createevenmorerecipes:gated/plates/bronze"},
            "W": {"tag": "createevenmorerecipes:gated/bolts/wrought_iron"},
        },
        "result": {"id": "createevenmorerecipes:stamped_bronze_receiver", "count": 1},
    })
    write_json(DATA / "recipe" / "crafting" / "machined_steel_receiver.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["SSS", "B B", "TTT"],
        "key": {
            "S": {"tag": "createevenmorerecipes:gated/plates/steel"},
            "B": {"tag": "createevenmorerecipes:gated/bushings/bronze"},
            "T": {"tag": "createevenmorerecipes:gated/bolts/steel"},
        },
        "result": {"id": "createevenmorerecipes:machined_steel_receiver", "count": 1},
    })
    write_json(DATA / "recipe" / "crafting" / "hardened_heavy_receiver.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["HHH", "TBT", "RRR"],
        "key": {
            "H": {"tag": "createevenmorerecipes:gated/plates/hardened_steel"},
            "T": {"tag": "createevenmorerecipes:gated/bolts/titanium"},
            "B": {"tag": "createevenmorerecipes:gated/bushings/titanium_carbide"},
            "R": {"tag": "createevenmorerecipes:gated/rods/tool_steel"},
        },
        "result": {"id": "createevenmorerecipes:hardened_heavy_receiver", "count": 1},
    })
    write_json(DATA / "recipe" / "crafting" / "rifled_tool_steel_barrel.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["RTR", " S "],
        "key": {
            "R": {"tag": "createevenmorerecipes:gated/rods/tool_steel"},
            "T": {"tag": "createevenmorerecipes:gated/bushings/tool_steel"},
            "S": {"tag": "createevenmorerecipes:gated/plates/steel"},
        },
        "result": {"id": "createevenmorerecipes:rifled_tool_steel_barrel", "count": 1},
    })
    write_json(DATA / "recipe" / "crafting" / "clockwork_trigger_assembly.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" G ", "BWB"],
        "key": {
            "G": {"tag": "createevenmorerecipes:gated/springs/spring_steel"},
            "B": {"tag": "createevenmorerecipes:gated/bushings/bronze"},
            "W": {"tag": "createevenmorerecipes:gated/bolts/wrought_iron"},
        },
        "result": {"id": "createevenmorerecipes:clockwork_trigger_assembly", "count": 1},
    })
    write_json(DATA / "recipe" / "crafting" / "thermal_core_assembly.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["WNW", "BGB", "WNW"],
        "key": {
            "B": {"tag": "createevenmorerecipes:gated/plates/blazesteel"},
            "W": {"tag": "createevenmorerecipes:gated/wires/red_alloy"},
            "N": {"tag": "createevenmorerecipes:gated/wires/nichrome"},
            "G": {"item": "minecraft:blaze_rod"},
        },
        "result": {"id": "createevenmorerecipes:thermal_core_assembly", "count": 1},
    })

    # 3. Knives (textures, models, lang, crafting + gunsmith recipes)
    for kid, kname, blade, hilt, accent, desc, pattern, key in KNIVES:
        draw_knife_icon(ASSETS / "textures" / "item" / f"{kid}.png", blade, hilt, accent)
        write_json(ASSETS / "models" / "item" / f"{kid}.json", {
            "parent": "minecraft:item/handheld",
            "textures": {"layer0": f"createevenmorerecipes:item/{kid}"},
        })
        lang[f"item.createevenmorerecipes.{kid}"] = kname
        lang[f"tooltip.createevenmorerecipes.{kid}"] = desc
        lang[f"item.createevenmorerecipes.{kid}.tooltip.summary"] = desc
        write_json(DATA / "recipe" / "crafting" / f"{kid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": key,
            "result": {"id": f"createevenmorerecipes:{kid}", "count": 1},
        })

    # 4. Grenades (textures, models, lang, crafting + gunsmith recipes)
    for gid, gname, body, band, desc, pattern, key in GRENADES:
        draw_grenade_icon(ASSETS / "textures" / "item" / f"{gid}.png", body, band)
        write_json(ASSETS / "models" / "item" / f"{gid}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"createevenmorerecipes:item/{gid}"},
        })
        lang[f"item.createevenmorerecipes.{gid}"] = gname
        lang[f"tooltip.createevenmorerecipes.{gid}"] = desc
        lang[f"item.createevenmorerecipes.{gid}.tooltip.summary"] = desc
        write_json(DATA / "recipe" / "crafting" / f"{gid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": key,
            "result": {"id": f"createevenmorerecipes:{gid}", "count": 2},
        })

    # 5. TaCZ Guns
    for sort_idx, g in enumerate(GUNS, start=1):
        gid = g["id"]
        base = g["base"]
        pal = PALETTES[g["palette"]][0]
        write_json(DATA / "index" / "guns" / f"{gid}.json", {
            "name": f"createevenmorerecipes.gun.{gid}.name",
            "display": f"createevenmorerecipes:{gid}_display",
            "data": f"createevenmorerecipes:{gid}_data",
            "tooltip": f"createevenmorerecipes.gun.{gid}.desc",
            "type": g["type"],
            "item_type": "modern_kinetic",
            "sort": sort_idx,
        })
        lang[f"createevenmorerecipes.gun.{gid}.name"] = g["name"]
        lang[f"createevenmorerecipes.gun.{gid}.desc"] = g["desc"]

        gdata = load_tacz_json(f"data/tacz/data/guns/{base}_data.json")
        gdata["ammo"] = g["ammo"]
        gdata["rpm"] = g["rpm"]
        gdata["ammo_amount"] = g["ammo_amount"]
        if "bullet" in gdata:
            gdata["bullet"]["damage"] = g["damage"]
            gdata["bullet"]["ignite"] = g["ignite"]
            gdata["bullet"]["pierce"] = g["pierce"]
        write_json(DATA / "data" / "guns" / f"{gid}_data.json", gdata)

        gdisp = load_tacz_json(f"assets/tacz/display/guns/{base}_display.json")
        uv_src = TACZ_PACK / "assets" / "tacz" / "textures" / "gun" / "uv" / f"{base}.png"
        if uv_src.exists():
            tint_image(uv_src, ASSETS / "textures" / "gun" / "uv" / f"{gid}.png", pal, 0.55)
            gdisp["texture"] = f"createevenmorerecipes:gun/uv/{gid}"
        hud_src = TACZ_PACK / "assets" / "tacz" / "textures" / "gun" / "hud" / f"{base}.png"
        if hud_src.exists():
            tint_image(hud_src, ASSETS / "textures" / "gun" / "hud" / f"{gid}.png", pal, 0.45)
            gdisp["hud"] = f"createevenmorerecipes:gun/hud/{gid}"
        slot_src = TACZ_PACK / "assets" / "tacz" / "textures" / "gun" / "slot" / f"{base}.png"
        if slot_src.exists():
            tint_image(slot_src, ASSETS / "textures" / "gun" / "slot" / f"{gid}.png", pal, 0.45)
            gdisp["slot"] = f"createevenmorerecipes:gun/slot/{gid}"
        write_json(ASSETS / "display" / "guns" / f"{gid}_display.json", gdisp)

        write_json(DATA / "recipe" / "gunsmith" / f"{gid}.json", {
            "type": "tacz:gun_smith_table_crafting",
            "materials": [{"item": ing, "count": cnt} for ing, cnt in g["materials"]],
            "result": {"type": "gun", "group": g["type"], "id": f"createevenmorerecipes:{gid}"},
        })

    # 6. TaCZ Attachments
    tag_additions: dict[str, list[str]] = {}
    for sort_idx, att in enumerate(ATTACHMENTS, start=1):
        aid = att["id"]
        base = att["base"]
        pal = PALETTES[att["palette"]][0]
        write_json(DATA / "index" / "attachments" / f"{aid}.json", {
            "name": f"createevenmorerecipes.attachment.{aid}.name",
            "display": f"createevenmorerecipes:{aid}_display",
            "data": f"createevenmorerecipes:{aid}_data",
            "tooltip": f"createevenmorerecipes.attachment.{aid}.desc",
            "type": att["type"],
            "sort": sort_idx,
        })
        lang[f"createevenmorerecipes.attachment.{aid}.name"] = att["name"]
        lang[f"createevenmorerecipes.attachment.{aid}.desc"] = att["desc"]

        adata = load_tacz_json(f"data/tacz/data/attachments/{base}_data.json")
        write_json(DATA / "data" / "attachments" / f"{aid}_data.json", adata)

        adisp = load_tacz_json(f"assets/tacz/display/attachments/{base}_display.json")
        uv_rel = adisp.get("texture", "")
        if uv_rel.startswith("tacz:"):
            uv_src = TACZ_PACK / "assets" / "tacz" / "textures" / (uv_rel.split(":", 1)[1] + ".png")
            if uv_src.exists():
                tint_image(uv_src, ASSETS / "textures" / "attachment" / "uv" / f"{aid}.png", pal, 0.55)
                adisp["texture"] = f"createevenmorerecipes:attachment/uv/{aid}"
        slot_rel = adisp.get("slot", "")
        if slot_rel.startswith("tacz:"):
            slot_src = TACZ_PACK / "assets" / "tacz" / "textures" / (slot_rel.split(":", 1)[1] + ".png")
            if slot_src.exists():
                tint_image(slot_src, ASSETS / "textures" / "attachment" / "slot" / f"{aid}.png", pal, 0.45)
                adisp["slot"] = f"createevenmorerecipes:attachment/slot/{aid}"
        write_json(ASSETS / "display" / "attachments" / f"{aid}_display.json", adisp)

        write_json(DATA / "recipe" / "gunsmith" / f"{aid}.json", {
            "type": "tacz:gun_smith_table_crafting",
            "materials": [{"item": ing, "count": cnt} for ing, cnt in att["materials"]],
            "result": {"type": "attachment", "group": att["type"], "id": f"createevenmorerecipes:{aid}"},
        })
        for t in att["tags"]:
            tag_additions.setdefault(t, []).append(f"createevenmorerecipes:{aid}")

    for tname, new_ids in tag_additions.items():
        base_tag = json.loads(strip_json_comments(
            (TACZ_PACK / "data" / "tacz" / "tacz_tags" / "attachments" / f"{tname}.json").read_text()
        ))
        out_tag = RES / "data" / "tacz" / "tacz_tags" / "attachments" / f"{tname}.json"
        kept = json.loads(out_tag.read_text()) if out_tag.exists() else []  # other generators' (Armory) entries stay
        merged = list(dict.fromkeys(list(base_tag) + kept + new_ids))
        write_json(out_tag, merged)

    # 7. Special Ammo Gunsmith Recipes
    write_json(DATA / "recipe" / "gunsmith" / "40mm.json", {
        "type": "tacz:gun_smith_table_crafting",
        "materials": [
            {"item": {"tag": "createevenmorerecipes:gated/plates/steel"}, "count": 2},
            {"item": {"tag": "createevenmorerecipes:gated/nuggets/cast_iron"}, "count": 6},
            {"item": {"item": "createevenmorerecipes:smokeless_powder"}, "count": 4},
        ],
        "result": {"type": "ammo", "group": "rpg", "id": "tacz:40mm", "count": 6},
    })
    write_json(DATA / "recipe" / "gunsmith" / "blazesteel_556x45.json", {
        "type": "tacz:gun_smith_table_crafting",
        "materials": [
            {"item": {"item": "createevenmorerecipes:rifle_cartridge_pack"}, "count": 4},
            {"item": {"tag": "createevenmorerecipes:gated/plates/blazesteel"}, "count": 1},
            {"item": {"item": "createevenmorerecipes:smokeless_powder"}, "count": 2},
        ],
        "result": {"type": "ammo", "group": "rifle", "id": "tacz:556x45", "count": 48},
    })
    write_json(DATA / "recipe" / "gunsmith" / "tool_steel_308.json", {
        "type": "tacz:gun_smith_table_crafting",
        "materials": [
            {"item": {"item": "createevenmorerecipes:rifle_cartridge_pack"}, "count": 4},
            {"item": {"tag": "createevenmorerecipes:gated/rods/tool_steel"}, "count": 1},
            {"item": {"item": "createevenmorerecipes:smokeless_powder"}, "count": 2},
        ],
        "result": {"type": "ammo", "group": "sniper", "id": "tacz:308", "count": 40},
    })

    # 8. Advancements
    adv_root = {
        "display": {
            "icon": {"id": "createevenmorerecipes:steel_combat_knife"},
            "title": {"translate": "advancements.createevenmorerecipes.tacz_arsenal.root.title"},
            "description": {"translate": "advancements.createevenmorerecipes.tacz_arsenal.root.description"},
            "frame": "task",
            "show_toast": True,
            "announce_to_chat": True,
            "background": "minecraft:textures/block/smooth_stone.png",
        },
        "criteria": {
            "has_knife": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": ["createevenmorerecipes:bronze_trench_knife", "createevenmorerecipes:steel_combat_knife"]}]},
            }
        },
    }
    write_json(DATA / "advancement" / "tacz_arsenal" / "root.json", adv_root)
    lang["advancements.createevenmorerecipes.tacz_arsenal.root.title"] = "Industrial Arsenal"
    lang["advancements.createevenmorerecipes.tacz_arsenal.root.description"] = "Craft a Bronze Trench Knife or Steel Combat Knife."

    lang["createevenmorerecipes.info.tacz_arsenal.gun_parts"] = "Shared firearm assemblies crafted from Bronze, Steel, Tool Steel, Spring Steel, Hardened Steel, and Blazesteel. Used by the Mechanical Gunsmith and Gun Smith Table to build custom firearms."
    lang["createevenmorerecipes.info.tacz_arsenal.knives"] = "Fast-swinging tactical melee knives with tier perks: Bronze Trench (knockback), Steel Combat (25%% crit), Tool-Steel Stiletto (armor-piercing), Red-Alloy Shock (slowness/weakness), Blazesteel Thermal (ignites + burn bonus), and Titanium-Carbide Kukri (cleave)."
    lang["createevenmorerecipes.info.tacz_arsenal.grenades"] = "Throwable tactical grenades with fuse timers: Steel Frag (shrapnel, no block damage), Blazesteel Thermite (fire pool), Pewter Flashbang (blind/slow), Red-Alloy EMP (shock + armor bonus), Sticky Steel (sticks to blocks/entities), and Hardened Demolition Charge (breaks blocks)."

    for adv_id, icon, title, desc, items in [
        ("thermite_and_frag", "createevenmorerecipes:steel_frag_grenade", "Demolition Specialist",
         "Craft both a Steel Frag Grenade and a Blazesteel Thermite Grenade.",
         ["createevenmorerecipes:steel_frag_grenade", "createevenmorerecipes:blazesteel_thermite_grenade"]),
        ("thermal_blade", "createevenmorerecipes:blazesteel_thermal_blade", "Superheated Edge",
         "Forge a Blazesteel Thermal Blade.",
         ["createevenmorerecipes:blazesteel_thermal_blade"]),
    ]:
        write_json(DATA / "advancement" / "tacz_arsenal" / f"{adv_id}.json", {
            "parent": "createevenmorerecipes:tacz_arsenal/root",
            "display": {
                "icon": {"id": icon},
                "title": {"translate": f"advancements.createevenmorerecipes.tacz_arsenal.{adv_id}.title"},
                "description": {"translate": f"advancements.createevenmorerecipes.tacz_arsenal.{adv_id}.description"},
                "frame": "goal",
                "show_toast": True,
                "announce_to_chat": True,
            },
            "criteria": {
                f"has_{adv_id}": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": items}]},
                }
            },
        })
        lang[f"advancements.createevenmorerecipes.tacz_arsenal.{adv_id}.title"] = title
        lang[f"advancements.createevenmorerecipes.tacz_arsenal.{adv_id}.description"] = desc

    # Save en_us.json
    (ASSETS / "lang" / "en_us.json").write_text(json.dumps(lang, indent=2) + "\n")
    print("Generated TaCZ Arsenal assets, data, recipes, advancements, and lang.")


if __name__ == "__main__":
    main()
