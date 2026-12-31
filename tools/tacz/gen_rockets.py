#!/usr/bin/env python3
"""Generate the TaCZ Rockets update: parts (Stage 1), then launchers, rockets and attachments (later stages).

Run: python3 tools/tacz/gen_rockets.py   (a rerun must leave git status clean)

Stage 1 writes the rocket parts' textures, models, lang, recipes and the gated tag edits:
  rocket_motor, warhead_casing, rocket_mechanism (sequenced assembly from a Thermal Mechanism), guidance_module,
  bomblet_dispenser.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_tacz_arsenal as A  # noqa: E402
from gen_tacz_arsenal import ASSETS, DATA, PALETTES, write_json  # noqa: E402

# The TaCZ default pack lives in the main checkout's run/ (git-ignored); a worktree falls back to it.
if not A.TACZ_PACK.exists():
    A.TACZ_PACK = Path(__file__).resolve().parents[3] / "createevenmorerecipes-template-1.21.1" / "run" / "tacz" / "tacz_default_gun"

MOD = "createevenmorerecipes"
LANG_PATH = ASSETS / "lang" / "en_us.json"

# id, display name, tooltip
PARTS = [
    ("rocket_motor", "Rocket Motor",
     "A steel tube packed with Smokeless Powder and a bronze nozzle. The heart of every rocket."),
    ("warhead_casing", "Warhead Casing",
     "A pressed steel shell that holds a rocket's explosive charge."),
    ("rocket_mechanism", "Rocket Mechanism",
     "Gates rockets and rocket launchers. Built on a Thermal Mechanism."),
    ("guidance_module", "Guidance Module",
     "A Rocket Mechanism with a lens and red-alloy wiring. Steers a rocket toward where its shooter aims."),
    ("bomblet_dispenser", "Bomblet Dispenser",
     "A spring-loaded hopper that sheds bomblets from a rocket in flight."),
]


def draw_part(dst: Path, pid: str) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    sm, sd, sh = PALETTES["steel"]
    bm, bd, bh = PALETTES["bronze"]
    rm, rd, rh = PALETTES["red_alloy"]
    gm, gd, gh = PALETTES["gold"]
    fm, fd, fh = PALETTES["blazesteel"]
    if pid == "rocket_motor":
        d.rectangle([3, 5, 11, 10], fill=sm, outline=sd)       # body tube
        d.line([4, 6, 10, 6], fill=sh)
        d.rectangle([11, 6, 13, 9], fill=bm, outline=bd)       # nozzle
        d.point((14, 7), fill=fh)
        d.point((14, 8), fill=fm)
        d.rectangle([5, 7, 9, 8], fill=fd)                      # propellant band
    elif pid == "warhead_casing":
        d.rectangle([3, 6, 10, 10], fill=sm, outline=sd)       # shell
        d.polygon([(10, 6), (14, 8), (10, 10)], fill=sh, outline=sd)  # ogive
        d.line([4, 7, 9, 7], fill=sh)
        d.rectangle([6, 5, 7, 11], fill=rm)                     # warning band
    elif pid == "rocket_mechanism":
        d.rectangle([2, 4, 13, 11], fill=sd, outline=(30, 32, 38))
        d.rectangle([4, 6, 7, 9], fill=bm, outline=bd)          # gear block
        d.point((5, 7), fill=bh)
        d.rectangle([9, 5, 12, 10], fill=sm, outline=sd)
        d.rectangle([10, 6, 11, 9], fill=fm, outline=fd)        # thermal core
        d.point((10, 6), fill=fh)
        d.line([5, 11, 11, 11], fill=gm)
    elif pid == "guidance_module":
        d.rectangle([2, 4, 13, 11], fill=sd, outline=(30, 32, 38))
        d.ellipse([4, 5, 9, 10], fill=(86, 160, 214), outline=sh)  # lens
        d.point((6, 6), fill=(190, 230, 255))
        d.line([10, 5, 12, 5], fill=rm)
        d.line([10, 7, 12, 7], fill=rh)
        d.line([10, 9, 12, 9], fill=rd)
        d.point((12, 11), fill=gh)
    else:  # bomblet_dispenser
        d.rectangle([3, 3, 12, 9], fill=sm, outline=sd)         # hopper
        d.line([4, 4, 11, 4], fill=sh)
        d.polygon([(4, 9), (11, 9), (9, 13), (6, 13)], fill=sd, outline=(30, 32, 38))
        for x, y in [(5, 6), (8, 6), (10, 7)]:
            d.rectangle([x, y, x + 1, y + 1], fill=fm)           # bomblets
        d.line([6, 13, 9, 13], fill=bm)
    img.save(dst)


def bomblet(lang: dict) -> None:
    """The cluster bomblet's visual item (an entity's thrown-item model; not in the creative tab)."""
    dst = ASSETS / "textures" / "item" / "cluster_bomblet.png"
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rm, rd, rh = PALETTES["red_alloy"]
    sm, sd, sh = PALETTES["steel"]
    d.ellipse([5, 5, 10, 10], fill=sm, outline=sd)
    d.point((6, 6), fill=sh)
    d.rectangle([7, 3, 8, 4], fill=rm)
    d.point((7, 2), fill=rh)
    img.save(dst)
    write_json(ASSETS / "models" / "item" / "cluster_bomblet.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"{MOD}:item/cluster_bomblet"},
    })
    lang[f"item.{MOD}.cluster_bomblet"] = "Cluster Bomblet"
    lang[f"entity.{MOD}.cluster_bomblet"] = "Cluster Bomblet"


def gated(tag: str) -> dict:
    return {"tag": f"{MOD}:gated/{tag}"}


def item(i: str) -> dict:
    return {"item": i}


def deploy(inc: str, ingredient: dict) -> dict:
    return {
        "type": "create:deploying",
        "ingredients": [item(f"{MOD}:{inc}"), ingredient],
        "results": [{"id": f"{MOD}:{inc}"}],
    }


def parts(lang: dict) -> None:
    for pid, name, tip in PARTS:
        draw_part(ASSETS / "textures" / "item" / f"{pid}.png", pid)
        write_json(ASSETS / "models" / "item" / f"{pid}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{pid}"},
        })
        lang[f"item.{MOD}.{pid}"] = name
        lang[f"item.{MOD}.{pid}.tooltip.summary"] = tip
    # the transitional item reuses the Rocket Mechanism texture
    write_json(ASSETS / "models" / "item" / "incomplete_rocket_mechanism.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"{MOD}:item/rocket_mechanism"},
    })
    lang[f"item.{MOD}.incomplete_rocket_mechanism"] = "Incomplete Rocket Mechanism"

    crafting = DATA / "recipe" / "crafting" / "rockets"
    write_json(crafting / "rocket_motor.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["PSP", "PSP", " B "],
        "key": {
            "P": gated("plates/steel"),
            "S": item(f"{MOD}:smokeless_powder"),
            "B": gated("bushings/bronze"),
        },
        "result": {"id": f"{MOD}:rocket_motor", "count": 1},
    })
    write_json(crafting / "warhead_casing.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["PBP", "P P", " P "],
        "key": {
            "P": gated("plates/steel"),
            "B": gated("bolts/steel"),
        },
        "result": {"id": f"{MOD}:warhead_casing", "count": 2},
    })
    write_json(crafting / "guidance_module.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["WAW", "WMW", " P "],
        "key": {
            "W": gated("wires/red_alloy"),
            "A": item("minecraft:amethyst_shard"),
            "M": item(f"{MOD}:rocket_mechanism"),
            "P": gated("plates/steel"),
        },
        "result": {"id": f"{MOD}:guidance_module", "count": 1},
    })
    write_json(crafting / "bomblet_dispenser.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["SCS", " H ", " P "],
        "key": {
            "S": gated("springs/spring_steel"),
            "C": item(f"{MOD}:warhead_casing"),
            "H": item("minecraft:hopper"),
            "P": gated("plates/steel"),
        },
        "result": {"id": f"{MOD}:bomblet_dispenser", "count": 1},
    })

    inc = "incomplete_rocket_mechanism"
    write_json(DATA / "recipe" / "sequenced_assembly" / "rockets" / "rocket_mechanism.json", {
        "type": "create:sequenced_assembly",
        "ingredient": item(f"{MOD}:thermal_mechanism"),
        "loops": 1,
        "results": [{"id": f"{MOD}:rocket_mechanism"}],
        "sequence": [
            deploy(inc, item(f"{MOD}:rocket_motor")),
            deploy(inc, item(f"{MOD}:clockwork_trigger_assembly")),
            deploy(inc, gated("bolts/steel")),
            {
                "type": "create:pressing",
                "ingredients": [item(f"{MOD}:{inc}")],
                "results": [{"id": f"{MOD}:{inc}"}],
            },
        ],
        "transitional_item": {"id": f"{MOD}:{inc}"},
    })


def g(form: str, metal: str) -> dict:
    return gated(f"{form}/{metal}")


MECH = item(f"{MOD}:rocket_mechanism")
MOTOR = item(f"{MOD}:rocket_motor")
CASING = item(f"{MOD}:warhead_casing")
POWDER = item(f"{MOD}:smokeless_powder")

# Stage 2: launchers and rockets. One launcher per rocket type (TaCZ keeps explosion, speed and gravity in the gun
# data, not the ammo). Only the Siege Mortar and the Demolition Launcher destroy blocks.
# explosion: damage, radius, delay (fuse ticks); destroy defaults to False.
LAUNCHERS = [
    dict(id="bronze_tube_launcher", name="Bronze Tube Launcher", base="rpg7", palette="bronze",
         desc="Tier 1 reloadable rocket tube. Cheap unguided rockets that hurt entities but spare blocks.",
         ammo="bronze_rocket", ammo_name="Bronze Rocket", ammo_desc="Light high-explosive rocket. Entity damage only.",
         rounds=1, rpm=150, damage=12, speed=55, gravity=0.03, friction=0.005, life=4,
         expl=(40, 2.5, 30), reload=1.0,
         materials=[(MECH, 1), (item(f"{MOD}:stamped_bronze_receiver"), 1), (g("plates", "bronze"), 4), (g("bushings", "bronze"), 2)],
         ammo_materials=[(MECH, 1), (CASING, 2), (MOTOR, 2), (POWDER, 4)], ammo_count=4),
    dict(id="cast_iron_bazooka", name="Cast-Iron Bazooka", base="rpg7", palette="cast_iron",
         desc="Heavy cast-iron bazooka. Bigger blast than the bronze tube, still no block damage.",
         ammo="cast_iron_rocket", ammo_name="Cast-Iron Rocket", ammo_desc="Heavy high-explosive rocket. Entity damage only.",
         rounds=1, rpm=140, damage=18, speed=70, gravity=0.02, friction=0.005, life=4,
         expl=(85, 3.5, 30), reload=1.1,
         materials=[(MECH, 1), (item(f"{MOD}:machined_steel_receiver"), 1), (g("plates", "cast_iron"), 5), (g("gears", "cast_iron"), 2)],
         ammo_materials=[(MECH, 1), (CASING, 2), (MOTOR, 2), (g("nuggets", "cast_iron"), 8), (POWDER, 4)], ammo_count=3),
    dict(id="steel_multi_launcher", name="Steel Multi-Launcher", base="m320", palette="steel",
         desc="Four-round drum launcher firing small, fast micro rockets.",
         ammo="micro_rocket", ammo_name="Micro Rocket", ammo_desc="Small rocket for the Steel Multi-Launcher drum. Entity damage only.",
         rounds=4, rpm=300, damage=6, speed=75, gravity=0.02, friction=0.005, life=3,
         expl=(26, 2.0, 20), reload=1.3,
         materials=[(MECH, 1), (item(f"{MOD}:machined_steel_receiver"), 1), (g("plates", "steel"), 4), (g("springs", "spring_steel"), 2)],
         ammo_materials=[(MECH, 1), (CASING, 1), (MOTOR, 1), (POWDER, 2)], ammo_count=8),
    dict(id="tool_steel_guided_launcher", name="Tool Steel Guided Launcher", base="rpg7", palette="tool_steel",
         desc="Fires guided rockets that steer toward where you aim while they fly.",
         ammo="guided_rocket", ammo_name="Guided Rocket", ammo_desc="Steers toward the shooter's aim point in flight. Entity damage only.",
         rounds=1, rpm=100, damage=14, speed=50, gravity=0.0, friction=0.0, life=8,
         expl=(75, 3.0, 30), reload=1.2, guided=True,
         materials=[(MECH, 1), (item(f"{MOD}:rifled_tool_steel_barrel"), 1), (item(f"{MOD}:guidance_module"), 1), (g("plates", "tool_steel"), 3)],
         ammo_materials=[(item(f"{MOD}:guidance_module"), 1), (CASING, 2), (MOTOR, 2), (POWDER, 4)], ammo_count=2),
    dict(id="blazesteel_thermal_launcher", name="Blazesteel Thermal Launcher", base="rpg7", palette="blazesteel",
         desc="Fires thermite rockets that set targets alight. Entity damage only.",
         ammo="thermite_rocket", ammo_name="Thermite Rocket", ammo_desc="Incendiary rocket: ignites what it hits. Entity damage only.",
         rounds=1, rpm=130, damage=10, speed=65, gravity=0.02, friction=0.005, life=4, ignite=True,
         expl=(55, 4.0, 30), reload=1.0,
         materials=[(MECH, 1), (item(f"{MOD}:thermal_core_assembly"), 1), (g("plates", "blazesteel"), 4), (g("plates", "steel"), 2)],
         ammo_materials=[(MECH, 1), (CASING, 2), (MOTOR, 2), (item("minecraft:blaze_powder"), 4), (POWDER, 2)], ammo_count=3),
    dict(id="titanium_carbide_anti_armor_launcher", name="Titanium Carbide Anti-Armor Launcher", base="rpg7", palette="titanium_carbide",
         desc="Long-range tandem rocket launcher: huge direct damage that ignores armor, small blast.",
         ammo="ap_rocket", ammo_name="Armor-Piercing Rocket", ammo_desc="Hypervelocity rocket with a carbide tip: heavy direct damage, ignores armor. Entity damage only.",
         rounds=1, rpm=90, damage=55, speed=110, gravity=0.004, friction=0.002, life=5, armor_ignore=0.6, pierce=1,
         expl=(30, 2.0, 30), reload=1.3,
         materials=[(MECH, 1), (item(f"{MOD}:hardened_heavy_receiver"), 1), (item(f"{MOD}:rifled_tool_steel_barrel"), 1), (g("plates", "titanium_carbide"), 4)],
         ammo_materials=[(MECH, 1), (CASING, 2), (MOTOR, 2), (g("rods", "tool_steel"), 2), (g("bushings", "titanium_carbide"), 2)], ammo_count=3),
    dict(id="red_alloy_cluster_launcher", name="Red Alloy Cluster Launcher", base="rpg7", palette="red_alloy",
         desc="Fires cluster rockets that burst into bomblets over the target.",
         ammo="cluster_rocket", ammo_name="Cluster Rocket", ammo_desc="Bursts into bomblets on impact. Entity damage only.",
         rounds=1, rpm=110, damage=8, speed=55, gravity=0.025, friction=0.005, life=4, cluster=True,
         expl=(30, 3.0, 30), reload=1.1,
         materials=[(MECH, 1), (item(f"{MOD}:bomblet_dispenser"), 1), (g("plates", "red_alloy"), 3), (g("plates", "steel"), 2)],
         ammo_materials=[(item(f"{MOD}:bomblet_dispenser"), 1), (CASING, 2), (MOTOR, 2), (POWDER, 4)], ammo_count=2),
    dict(id="siege_mortar", name="Siege Mortar", base="m320", palette="hardened_steel",
         desc="Slow, heavy lobbed shells with a block-cratering blast. One of only two launchers that destroy blocks.",
         ammo="mortar_shell", ammo_name="Mortar Shell", ammo_desc="Heavy shell with a wide, block-destroying blast.",
         rounds=1, rpm=60, damage=20, speed=38, gravity=0.09, friction=0.01, life=10,
         expl=(140, 5.0, 30), destroy=True, reload=2.0, weight=9.0,
         materials=[(MECH, 1), (item(f"{MOD}:hardened_heavy_receiver"), 1), (g("plates", "hardened_steel"), 6), (g("gears", "hardened_steel"), 2)],
         ammo_materials=[(MECH, 1), (CASING, 3), (MOTOR, 1), (item("minecraft:tnt"), 1), (POWDER, 4)], ammo_count=2),
    dict(id="demolition_launcher", name="Demolition Launcher", base="rpg7", palette="hardened_steel",
         desc="Fires demolition rockets that blast craters in terrain. One of only two launchers that destroy blocks.",
         ammo="demolition_rocket", ammo_name="Demolition Rocket", ammo_desc="Breaching rocket with a block-destroying blast.",
         rounds=1, rpm=100, damage=16, speed=60, gravity=0.02, friction=0.005, life=4,
         expl=(100, 4.5, 30), destroy=True, reload=1.2,
         materials=[(MECH, 1), (item(f"{MOD}:hardened_heavy_receiver"), 1), (g("plates", "hardened_steel"), 4), (g("rods", "tool_steel"), 2)],
         ammo_materials=[(MECH, 1), (CASING, 2), (MOTOR, 2), (item("minecraft:tnt"), 2), (POWDER, 2)], ammo_count=2),
    # Deep Freeze chat 4 (the freeze burst is Java: RocketBehavior.burst -> deepfreeze/FreezeBurst, radius 6)
    dict(id="cryo_launcher", name="Cryo Launcher", base="rpg7", palette="cryosteel",
         desc="Built around a Superconducting Magnet. Fires cryo rockets that freeze everything in the blast. Entity damage only.",
         ammo="cryo_rocket", ammo_name="Cryo Rocket", ammo_desc="Bursts into a 6 block freeze: slows, freezes and puts out fires. Entity damage only.",
         rounds=1, rpm=90, damage=10, speed=60, gravity=0.02, friction=0.005, life=4,
         expl=(30, 3.5, 30), reload=1.2,
         materials=[(MECH, 1), (item(f"{MOD}:ice_mechanism"), 1), (item(f"{MOD}:superconducting_magnet"), 1),
                    (g("plates", "cryosteel"), 4), (item(f"{MOD}:cryo_insulation_panel"), 2)],
         ammo_materials=[(MECH, 1), (item(f"{MOD}:chilled_mechanism"), 1), (CASING, 2), (MOTOR, 2),
                         (item(f"{MOD}:rime_crystal"), 2), (item("minecraft:blue_ice"), 1)], ammo_count=2),
]
AMMO_TINT = {  # palette name per launcher is reused for the rocket body tint
}


def launchers(lang: dict) -> None:
    base_cache: dict[str, dict] = {}
    for sort_idx, l in enumerate(LAUNCHERS, start=1):
        gid, base, aid = l["id"], l["base"], l["ammo"]
        pal = PALETTES[l["palette"]][0]
        ammo_ref = f"{MOD}:{aid}"
        # --- ammo ---
        write_json(DATA / "index" / "ammo" / f"{aid}.json", {
            "name": f"{MOD}.ammo.{aid}.name",
            "display": f"{MOD}:{aid}_display",
            "stack_size": 6,
            "sort": 100 + sort_idx,
        })
        lang[f"{MOD}.ammo.{aid}.name"] = l["ammo_name"]
        lang[f"{MOD}.ammo.{aid}.desc"] = l["ammo_desc"]
        adisp = A.load_tacz_json("assets/tacz/display/ammo/rpg_rocket_display.json")
        for key, sub, strength in (("ammo_entity", "ammo_entity", 0.6), ("slot", "ammo/slot", 0.5)):
            src = A.TACZ_PACK / "assets" / "tacz" / "textures" / sub / "rpg_rocket.png"
            if src.exists():
                A.tint_image(src, ASSETS / "textures" / sub / f"{aid}.png", pal, strength)
        adisp["texture"] = f"{MOD}:ammo_entity/{aid}"
        adisp["slot"] = f"{MOD}:ammo/slot/{aid}"
        adisp["entity"]["texture"] = f"{MOD}:ammo_entity/{aid}"
        if l.get("ignite"):
            adisp["particle"] = {"name": "flame", "delta": [0, 0, 0], "speed": 0.01, "life_time": 20, "count": 4}
        write_json(ASSETS / "display" / "ammo" / f"{aid}_display.json", adisp)
        write_json(DATA / "recipe" / "gunsmith" / f"{aid}.json", {
            "type": "tacz:gun_smith_table_crafting",
            "materials": [{"item": ing, "count": cnt} for ing, cnt in l["ammo_materials"]],
            "result": {"type": "ammo", "group": "rpg", "id": ammo_ref, "count": l["ammo_count"]},
        })
        # --- launcher ---
        write_json(DATA / "index" / "guns" / f"{gid}.json", {
            "name": f"{MOD}.gun.{gid}.name",
            "display": f"{MOD}:{gid}_display",
            "data": f"{MOD}:{gid}_data",
            "tooltip": f"{MOD}.gun.{gid}.desc",
            "type": "rpg",
            "item_type": "modern_kinetic",
            "sort": 100 + sort_idx,
        })
        lang[f"{MOD}.gun.{gid}.name"] = l["name"]
        lang[f"{MOD}.gun.{gid}.desc"] = l["desc"]
        gdata = A.load_tacz_json(f"data/tacz/data/guns/{base}_data.json")
        gdata["ammo"] = ammo_ref
        gdata["rpm"] = l["rpm"]
        gdata["ammo_amount"] = l["rounds"]
        b = gdata["bullet"]
        b["life"] = l["life"]
        b["damage"] = l["damage"]
        b["speed"] = l["speed"]
        b["gravity"] = l["gravity"]
        b["friction"] = l["friction"]
        b["ignite"] = l.get("ignite", False)
        b["pierce"] = l.get("pierce", 0)
        b["extra_damage"]["armor_ignore"] = l.get("armor_ignore", 0.0)
        dmg, radius, delay = l["expl"]
        b["explosion"] = {"explode": True, "damage": dmg, "radius": radius, "knockback": True,
                          "destroy_block": bool(l.get("destroy", False)), "delay": delay}
        sc = l["reload"]
        for grp in gdata["reload"].values():
            if isinstance(grp, dict):
                for k in grp:
                    grp[k] = round(grp[k] * sc, 2)
        gdata["allow_attachment_types"] = ["scope", "muzzle", "grip"]
        if "weight" in l:
            gdata["weight"] = l["weight"]
        write_json(DATA / "data" / "guns" / f"{gid}_data.json", gdata)
        gdisp = A.load_tacz_json(f"assets/tacz/display/guns/{base}_display.json")
        for sub, key, strength in (("uv", "texture", 0.55), ("hud", "hud", 0.45), ("slot", "slot", 0.45)):
            src = A.TACZ_PACK / "assets" / "tacz" / "textures" / "gun" / sub / f"{base}.png"
            if src.exists():
                A.tint_image(src, ASSETS / "textures" / "gun" / sub / f"{gid}.png", pal, strength)
                gdisp[key] = f"{MOD}:gun/{sub}/{gid}"
        write_json(ASSETS / "display" / "guns" / f"{gid}_display.json", gdisp)
        write_json(DATA / "recipe" / "gunsmith" / f"{gid}.json", {
            "type": "tacz:gun_smith_table_crafting",
            "materials": [{"item": ing, "count": cnt} for ing, cnt in l["materials"]],
            "result": {"type": "gun", "group": "rpg", "id": f"{MOD}:{gid}"},
        })


# Stage 4: launcher attachments. The base rpg7/m320 data allows none, so every launcher gets `allow_attachment_types`
# plus an allow_attachments tag file listing the tags below (namespace-local tag files).
ATTACHMENTS = [
    dict(id="rocket_ranging_sight", name="Rocket Ranging Sight", type="scope", base="oem_sight_2", palette="red_alloy",
         tag="rocket_sights", desc="Ranging reticle for rocket launchers: steadier lead on lobbed and guided rockets.",
         materials=[(g("plates", "steel"), 1), (g("wires", "red_alloy"), 2), (item("minecraft:glass_pane"), 1)]),
    dict(id="rocket_blast_shield", name="Rocket Blast Shield", type="muzzle", base="muzzle_brake_pioneer", palette="steel",
         tag="rocket_muzzles", desc="Vents backblast to the sides, soaking up launcher recoil.",
         materials=[(g("plates", "steel"), 2), (g("bushings", "bronze"), 2)]),
    dict(id="backblast_compensator", name="Backblast Compensator", type="muzzle", base="muzzle_compensator_trident", palette="tool_steel",
         tag="rocket_muzzles", desc="Tool steel compensator that tames launcher kick at the cost of a heavier tube.",
         materials=[(g("plates", "tool_steel"), 2), (g("rods", "tool_steel"), 1), (g("bolts", "steel"), 2)]),
    dict(id="launcher_bipod", name="Launcher Bipod", type="grip", base="grip_vertical_ranger", palette="cast_iron",
         tag="rocket_grips", desc="Folding cast-iron bipod: steadies heavy launchers when braced.",
         materials=[(g("plates", "cast_iron"), 2), (g("springs", "spring_steel"), 1), (g("bolts", "steel"), 2)]),
]
ALLOW_TAGS = ["rocket_sights", "rocket_muzzles", "rocket_grips"]


def attachments(lang: dict) -> None:
    by_tag: dict[str, list[str]] = {}
    for sort_idx, att in enumerate(ATTACHMENTS, start=1):
        aid, base = att["id"], att["base"]
        pal = PALETTES[att["palette"]][0]
        write_json(DATA / "index" / "attachments" / f"{aid}.json", {
            "name": f"{MOD}.attachment.{aid}.name",
            "display": f"{MOD}:{aid}_display",
            "data": f"{MOD}:{aid}_data",
            "tooltip": f"{MOD}.attachment.{aid}.desc",
            "type": att["type"],
            "sort": 100 + sort_idx,
        })
        lang[f"{MOD}.attachment.{aid}.name"] = att["name"]
        lang[f"{MOD}.attachment.{aid}.desc"] = att["desc"]
        write_json(DATA / "data" / "attachments" / f"{aid}_data.json",
                   A.load_tacz_json(f"data/tacz/data/attachments/{base}_data.json"))
        adisp = A.load_tacz_json(f"assets/tacz/display/attachments/{base}_display.json")
        for key, sub, strength in (("texture", "uv", 0.55), ("slot", "slot", 0.45)):
            rel = adisp.get(key, "")
            if rel.startswith("tacz:"):
                src = A.TACZ_PACK / "assets" / "tacz" / "textures" / (rel.split(":", 1)[1] + ".png")
                if src.exists():
                    A.tint_image(src, ASSETS / "textures" / "attachment" / sub / f"{aid}.png", pal, strength)
                    adisp[key] = f"{MOD}:attachment/{sub}/{aid}"
        write_json(ASSETS / "display" / "attachments" / f"{aid}_display.json", adisp)
        write_json(DATA / "recipe" / "gunsmith" / f"{aid}.json", {
            "type": "tacz:gun_smith_table_crafting",
            "materials": [{"item": ing, "count": cnt} for ing, cnt in att["materials"]],
            "result": {"type": "attachment", "group": att["type"], "id": f"{MOD}:{aid}"},
        })
        by_tag.setdefault(att["tag"], []).append(f"{MOD}:{aid}")
    for tag, ids in by_tag.items():
        write_json(DATA / "tacz_tags" / "attachments" / f"{tag}.json", ids)
    for l in LAUNCHERS:
        write_json(DATA / "tacz_tags" / "attachments" / "allow_attachments" / f"{l['id']}.json",
                   [f"#{MOD}:{t}" for t in ALLOW_TAGS])


ADVANCEMENTS = [
    # id, parent, icon, frame, items, title, description
    ("root", None, "rocket_mechanism", "task", ["rocket_mechanism"], "Rocketry",
     "Assemble a Rocket Mechanism from a Thermal Mechanism, a Rocket Motor and a Clockwork Trigger Assembly."),
    ("smart_munitions", "root", "guidance_module", "goal", ["guidance_module", "bomblet_dispenser"], "Smart Munitions",
     "Hold a Guidance Module and a Bomblet Dispenser."),
]


def advancements(lang: dict) -> None:
    adv = DATA / "advancement" / "tacz_rockets"
    for aid, parent, icon, frame, items, title, desc in ADVANCEMENTS:
        obj: dict = {}
        if parent:
            obj["parent"] = f"{MOD}:tacz_rockets/{parent}"
        display = {
            "icon": {"id": f"{MOD}:{icon}"},
            "title": {"translate": f"advancements.{MOD}.tacz_rockets.{aid}.title"},
            "description": {"translate": f"advancements.{MOD}.tacz_rockets.{aid}.description"},
            "frame": frame, "show_toast": True, "announce_to_chat": True,
        }
        if not parent:
            display["background"] = "minecraft:textures/block/smooth_stone.png"
        obj["display"] = display
        if len(items) == 1:
            obj["criteria"] = {f"has_{aid}": {"trigger": "minecraft:inventory_changed",
                                               "conditions": {"items": [{"items": [f"{MOD}:{items[0]}"]}]}}}
        else:
            obj["criteria"] = {f"has_{i}": {"trigger": "minecraft:inventory_changed",
                                            "conditions": {"items": [{"items": [f"{MOD}:{i}"]}]}} for i in items}
        write_json(adv / f"{aid}.json", obj)
        lang[f"advancements.{MOD}.tacz_rockets.{aid}.title"] = title
        lang[f"advancements.{MOD}.tacz_rockets.{aid}.description"] = desc


INFO = {
    "mechanism": "The Rocket Mechanism gates every rocket and launcher. Build it by sequenced assembly from a Thermal Mechanism: deploy a Rocket Motor, a Clockwork Trigger Assembly and a Steel Bolt, then press. Gunsmith recipes for rockets and launchers contain one (or a Guidance Module / Bomblet Dispenser, which contain one).",
    "guided": "Guided Rockets (Tool Steel Guided Launcher) steer toward whatever you aim at while they fly: the first entity or block along your crosshair, out to 128 blocks. They fly straight for the first 8 ticks and turn gently, so aim before you fire and keep aiming. If you die or log out they fly straight.",
    "cluster": "Cluster Rockets (Red Alloy Cluster Launcher) burst into 8 bomblets where they explode. Each bomblet detonates on impact or after 1 to 2 seconds. The bomblets hurt entities, not blocks.",
    "blocks": "Only the Siege Mortar and the Demolition Launcher destroy blocks. Every other launcher's rockets hurt entities only.",
}


def info(lang: dict) -> None:
    for k, v in INFO.items():
        lang[f"{MOD}.info.tacz_rockets.{k}"] = v


def main() -> None:
    lang: dict[str, str] = json.loads(LANG_PATH.read_text())
    parts(lang)
    bomblet(lang)
    launchers(lang)
    attachments(lang)
    advancements(lang)
    info(lang)
    LANG_PATH.write_text(json.dumps(lang, indent=2) + "\n")


if __name__ == "__main__":
    main()
