#!/usr/bin/env python3
"""Generates all recipes and tags for the Titanium update, and updates the Blazesteel gate.

Usage (from the repo root, stdlib only):
    python3 tools/titanium/gen_titanium_recipes.py
"""

import json
from pathlib import Path
import sys

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data"
CEMR = DATA / "createevenmorerecipes"
REC = CEMR / "recipe"
MOD = "createevenmorerecipes"


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def append_tag(path, entries):
    data = json.loads(path.read_text(encoding="utf-8"))
    vals = list(data["values"])
    for e in entries:
        if e not in vals:
            vals.append(e)
    data["values"] = vals
    write_json(path, data)


def m(name):
    return f"{MOD}:{name}"


def item(iid):
    return {"item": iid}


def tag(tid):
    return {"tag": tid}


def fl(fid, amount):
    return {"type": "neoforge:single", "fluid": fid, "amount": amount}


def shaped(pattern, key, result_id, count=1, category="misc"):
    return {
        "type": "minecraft:crafting_shaped",
        "category": category,
        "pattern": pattern,
        "key": key,
        "result": {"count": count, "id": result_id} if count != 1 else {"id": result_id},
    }


def shapeless(ingredients, result_id, count=1, category="misc"):
    return {
        "type": "minecraft:crafting_shapeless",
        "category": category,
        "ingredients": ingredients,
        "result": {"count": count, "id": result_id} if count != 1 else {"id": result_id},
    }


def processing(rtype, ingredients, results, time=None, heat=None):
    d = {"type": rtype}
    if heat:
        d["heat_requirement"] = heat
    d["ingredients"] = ingredients
    d["results"] = results
    if time is not None:
        d["processing_time"] = time
    return d


def stonecutting(ing, result_id, count=1):
    return {
        "type": "minecraft:stonecutting",
        "ingredient": ing,
        "result": {"count": count, "id": result_id},
    }


def update_blazesteel_gate():
    # 1. Ignition Core: Steel Sheet -> Titanium Sheet
    ic_path = REC / "sequenced_assembly/ignition_core.json"
    ic = json.loads(ic_path.read_text(encoding="utf-8"))
    ic["ingredient"] = tag(m("gated/plates/titanium"))
    for res in ic["results"]:
        if res.get("id") == m("steel_sheet"):
            res["id"] = m("titanium_sheet")
    write_json(ic_path, ic)

    # 2. Base Blazesteel fluid tier blocks: Steel -> Titanium
    for part in ("fluid_tank", "steam_engine", "fluid_pipe", "mechanical_pump", "smart_fluid_pipe", "fluid_valve"):
        p = REC / f"crafting/blazesteel_{part}.json"
        text = p.read_text(encoding="utf-8").replace(m(f"steel_{part}"), m(f"titanium_{part}"))
        p.write_text(text, encoding="utf-8")

    # 3. Compressed Blazesteel from Compressed Steel -> from Compressed Titanium
    for part in ("fluid_tank", "steam_engine", "fluid_pipe", "mechanical_pump", "smart_fluid_pipe", "fluid_valve"):
        old = REC / f"crafting/compressed_blazesteel_{part}_from_compressed_steel.json"
        new = REC / f"crafting/compressed_blazesteel_{part}_from_compressed_titanium.json"
        if old.exists():
            text = old.read_text(encoding="utf-8").replace(m(f"compressed_steel_{part}"), m(f"compressed_titanium_{part}"))
            new.write_text(text, encoding="utf-8")
            old.unlink()

    # 4. Smart Mechanical Pump Blazesteel upgrades
    sb = REC / "crafting/smart_pump/upgrade/smart_blazesteel_mechanical_pump.json"
    sb.write_text(sb.read_text(encoding="utf-8").replace(m("steel_smart_mechanical_pump"), m("titanium_smart_mechanical_pump")), encoding="utf-8")

    old_scb = REC / "crafting/smart_pump/upgrade/smart_compressed_blazesteel_mechanical_pump_from_compressed_steel.json"
    new_scb = REC / "crafting/smart_pump/upgrade/smart_compressed_blazesteel_mechanical_pump_from_compressed_titanium.json"
    if old_scb.exists():
        text = old_scb.read_text(encoding="utf-8").replace(
            m("compressed_steel_smart_mechanical_pump"), m("compressed_titanium_smart_mechanical_pump"))
        new_scb.write_text(text, encoding="utf-8")
        old_scb.unlink()


def write_kroll_and_metal_recipes():
    # Kroll + Argon process
    for slag_name, slag_id in (("slag", m("slag")), ("basic_slag", m("basic_slag"))):
        write_json(
            REC / f"reacting/titanium/titanium_tetrachloride_from_{slag_name}.json",
            processing(
                m("reacting"),
                # The Reactor takes at most 2 item ingredients: 1 slag + 1 coke (same TiCl4 per slag as before).
                [item(slag_id), item(m("coke")), fl(m("chlorine"), 500)],
                [{"id": m("titanium_tetrachloride"), "amount": 250}, {"id": m("carbon_dioxide"), "amount": 125}],
                time=200,
                heat="superheated",
            ),
        )

    write_json(
        REC / "reacting/titanium/titanium_sponge.json",
        processing(
            m("reacting"),
            [fl(m("titanium_tetrachloride"), 500), fl(m("dry_hydrogen"), 500), fl(m("lye"), 250)],
            [{"id": m("titanium_sponge")}, {"id": m("hydrochloric_acid"), "amount": 150}],
            time=200,
            heat="heated",
        ),
    )

    write_json(
        REC / "autoclaving/titanium/titanium_ingot.json",
        processing(
            m("autoclaving"),
            [item(m("titanium_sponge")), fl(m("argon"), 250)],
            [{"id": m("titanium_ingot")}],
            time=200,
            heat="superheated",
        ),
    )

    # Molten Titanium remelt & casting
    write_json(
        REC / "mixing/titanium/titanium_remelt.json",
        processing(
            "create:mixing",
            [tag(m("gated/ingots/titanium"))],
            [{"id": m("molten_titanium"), "amount": 90}],
            heat="superheated",
        ),
    )
    for shape, mold, amt, out in (
        ("ingot", m("ingot_mold"), 90, m("titanium_ingot")),
        ("nugget", m("nugget_mold"), 10, m("titanium_nugget")),
        ("sheet", m("sheet_mold"), 90, m("titanium_sheet")),
        ("block", m("block_mold"), 810, m("titanium_sheet_block")),
    ):
        write_json(
            REC / f"compacting/titanium/titanium_cast_{shape}.json",
            processing(
                "create:compacting",
                [item(mold), fl(m("molten_titanium"), amt)],
                [{"id": out}, {"id": mold}],
            ),
        )

    # Sheet pressing & compacting & crafting conversions
    write_json(
        REC / "pressing/titanium_sheet.json",
        processing("create:pressing", [tag(m("gated/ingots/titanium"))], [{"id": m("titanium_sheet")}]),
    )
    write_json(
        REC / "compacting/titanium_sheet_block.json",
        processing("create:compacting", [tag(m("gated/plates/titanium"))] * 9, [{"id": m("titanium_sheet_block")}]),
    )
    write_json(
        REC / "crafting/titanium_sheet_block.json",
        shaped(["###", "###", "###"], {"#": tag(m("gated/plates/titanium"))}, m("titanium_sheet_block"), category="building"),
    )
    write_json(
        REC / "crafting/titanium_sheet_from_block.json",
        shapeless([tag(m("gated/storage_blocks/titanium"))], m("titanium_sheet"), count=9, category="building"),
    )
    write_json(
        REC / "crafting/titanium_ingot_from_nuggets.json",
        shaped(["###", "###", "###"], {"#": tag(m("gated/nuggets/titanium"))}, m("titanium_ingot")),
    )
    write_json(
        REC / "crafting/titanium_nuggets_from_ingot.json",
        shapeless([tag(m("gated/ingots/titanium"))], m("titanium_nugget"), count=9),
    )


def write_fluid_tier_and_canister_recipes():
    tplate = tag(m("gated/plates/titanium"))
    tbolt = tag(m("gated/bolts/titanium"))
    tblock = item(m("titanium_sheet_block"))
    mech = item(m("thermal_mechanism"))

    # Canister (192 B)
    write_json(
        REC / "crafting/titanium_canister.json",
        shaped(["MS ", "STS", " B "], {"S": tplate, "T": item("create:fluid_tank"), "B": tblock, "M": mech}, m("titanium_canister")),
    )

    # Base Titanium fluid tier (from Steel)
    for part in ("fluid_tank", "steam_engine", "mechanical_pump", "fluid_valve"):
        write_json(
            REC / f"crafting/titanium_{part}.json",
            shapeless([item(m(f"steel_{part}")), tplate, mech, tbolt, tbolt], m(f"titanium_{part}")),
        )
        write_json(
            REC / f"crafting/bulk_titanium_{part}.json",
            shapeless([mech] + [item(m(f"steel_{part}"))] * 4 + [tbolt, tplate, tplate, tplate], m(f"titanium_{part}"), count=4),
        )
    write_json(
        REC / "crafting/titanium_fluid_pipe.json",
        shaped(["PPP", "PSP", "PPP"], {"P": item(m("steel_fluid_pipe")), "S": tplate}, m("titanium_fluid_pipe"), count=8),
    )
    write_json(
        REC / "crafting/titanium_smart_fluid_pipe.json",
        shapeless([item(m("steel_smart_fluid_pipe")), tplate, mech], m("titanium_smart_fluid_pipe")),
    )

    # Compressed Titanium fluid tier
    write_json(
        REC / "crafting/compressed_titanium_fluid_tank.json",
        shaped(["MS ", "BBB", "RS "], {"S": tblock, "B": tag("c:barrels/wooden"), "M": mech, "R": tbolt}, m("compressed_titanium_fluid_tank")),
    )
    for part in ("steam_engine", "mechanical_pump", "smart_fluid_pipe", "fluid_valve"):
        write_json(
            REC / f"crafting/compressed_titanium_{part}.json",
            shapeless([item(m(f"titanium_{part}")), tblock], m(f"compressed_titanium_{part}")),
        )
    write_json(
        REC / "crafting/compressed_titanium_fluid_pipe.json",
        shaped(["PPP", "PSP", "PPP"], {"P": item(m("titanium_fluid_pipe")), "S": tblock}, m("compressed_titanium_fluid_pipe"), count=8),
    )

    # Compressed Titanium from Compressed Steel
    for part in ("fluid_tank", "steam_engine", "mechanical_pump", "fluid_valve"):
        write_json(
            REC / f"crafting/compressed_titanium_{part}_from_compressed_steel.json",
            shapeless([item(m(f"compressed_steel_{part}")), tblock, tbolt, tbolt], m(f"compressed_titanium_{part}")),
        )
    write_json(
        REC / "crafting/compressed_titanium_smart_fluid_pipe_from_compressed_steel.json",
        shapeless([item(m("compressed_steel_smart_fluid_pipe")), tblock, mech], m("compressed_titanium_smart_fluid_pipe")),
    )
    write_json(
        REC / "crafting/compressed_titanium_fluid_pipe_from_compressed_steel.json",
        shaped(["PPP", "PSP", "PPP"], {"P": item(m("compressed_steel_fluid_pipe")), "S": tblock}, m("compressed_titanium_fluid_pipe"), count=8),
    )

    # Smart Mechanical Pumps
    write_json(
        REC / "crafting/smart_pump/titanium_smart_mechanical_pump.json",
        shapeless([item(m("titanium_mechanical_pump")), item(m("titanium_smart_fluid_pipe"))], m("titanium_smart_mechanical_pump")),
    )
    write_json(
        REC / "crafting/smart_pump/compressed_titanium_smart_mechanical_pump.json",
        shapeless([item(m("compressed_titanium_mechanical_pump")), item(m("compressed_titanium_smart_fluid_pipe"))], m("compressed_titanium_smart_mechanical_pump")),
    )
    write_json(
        REC / "crafting/smart_pump/upgrade/smart_titanium_mechanical_pump.json",
        shapeless([item(m("steel_smart_mechanical_pump")), tplate, mech, tbolt, tbolt], m("titanium_smart_mechanical_pump")),
    )
    write_json(
        REC / "crafting/smart_pump/upgrade/smart_compressed_titanium_mechanical_pump.json",
        shapeless([item(m("titanium_smart_mechanical_pump")), tblock], m("compressed_titanium_smart_mechanical_pump")),
    )
    write_json(
        REC / "crafting/smart_pump/upgrade/smart_compressed_titanium_mechanical_pump_from_compressed_steel.json",
        shapeless([item(m("compressed_steel_smart_mechanical_pump")), tblock, mech, tbolt, tbolt], m("compressed_titanium_smart_mechanical_pump")),
    )


def write_hardware_and_decor_recipes():
    ting = tag(m("gated/ingots/titanium"))
    tplate = tag(m("gated/plates/titanium"))
    trod = tag(m("gated/rods/titanium"))
    tgear = tag(m("gated/gears/titanium"))
    tbolt = tag(m("gated/bolts/titanium"))
    tspring = tag(m("gated/springs/titanium"))

    # Trip Hammer parts
    write_json(REC / "hammering/parts/titanium_rod.json",
               processing(m("hammering"), [ting], [{"id": m("titanium_rod"), "count": 2}], time=3))
    write_json(REC / "hammering/parts/titanium_gear.json",
               processing(m("hammering"), [tplate, tplate], [{"id": m("titanium_gear")}], time=4))
    write_json(REC / "hammering/parts_hardware/titanium_bolts.json",
               processing(m("hammering"), [ting], [{"id": m("titanium_bolts"), "count": 6}], time=3))
    write_json(REC / "hammering/parts_hardware/titanium_spring.json",
               processing(m("hammering"), [ting], [{"id": m("titanium_spring"), "count": 2}], time=4))

    # Machine Upgrades
    write_json(
        REC / "crafting/hardware/titanium_bearing_kit.json",
        shaped(
            ["B B", " K ", "BPB"],
            {"B": item(m("steel_ball_bearing")), "K": item(m("steel_bearing_kit")), "P": tplate},
            m("titanium_bearing_kit"),
        ),
    )
    write_json(
        REC / "crafting/hardware/titanium_gearset.json",
        shaped(
            ["G G", " S ", "G G"],
            {"G": tgear, "S": item(m("hardened_gearset"))},
            m("titanium_gearset"),
        ),
    )

    # Storage blocks
    for storage, part, cat_ing in (
        ("titanium_bolt_keg", tbolt, m("titanium_bolts")),
        ("titanium_rod_bundle", trod, m("titanium_rod")),
        ("titanium_gear_crate", tgear, m("titanium_gear")),
        ("titanium_spring_crate", tspring, m("titanium_spring")),
    ):
        write_json(REC / f"crafting/hardware/storage/{storage}.json",
                   shaped(["###", "###", "###"], {"#": part}, m(storage), category="building"))
        write_json(REC / f"crafting/hardware/storage/{storage}_unpack.json",
                   shapeless([item(m(storage))], cat_ing, count=9, category="building"))

    # Casing
    write_json(
        REC / "item_application/titanium_casing.json",
        {
            "type": "create:item_application",
            "ingredients": [item("create:andesite_casing"), tplate],
            "results": [{"id": m("titanium_casing")}],
        },
    )

    # Decor
    write_json(REC / "crafting/titanium_decor/titanium_plating.json",
               shaped(["PB", "BP"], {"P": tplate, "B": item(m("titanium_bolts"))}, m("titanium_plating"), count=4, category="building"))
    tp = item(m("titanium_plating"))
    write_json(REC / "crafting/titanium_decor/titanium_plating_slab.json",
               shaped(["###"], {"#": tp}, m("titanium_plating_slab"), count=6, category="building"))
    write_json(REC / "crafting/titanium_decor/titanium_plating_stairs.json",
               shaped(["#  ", "## ", "###"], {"#": tp}, m("titanium_plating_stairs"), count=4, category="building"))
    write_json(REC / "crafting/titanium_decor/titanium_plating_wall.json",
               shaped(["###", "###"], {"#": tp}, m("titanium_plating_wall"), count=6, category="building"))
    write_json(REC / "crafting/titanium_decor/titanium_bars.json",
               shaped(["###", "###"], {"#": ting}, m("titanium_bars"), count=16, category="building"))
    write_json(REC / "crafting/titanium_decor/titanium_door.json",
               shaped(["##", "##", "##"], {"#": tplate}, m("titanium_door"), count=3, category="building"))
    write_json(REC / "crafting/titanium_decor/titanium_catwalk.json",
               shaped(["###"], {"#": tplate}, m("titanium_catwalk"), count=6, category="building"))
    write_json(REC / "crafting/titanium_decor/titanium_catwalk_stairs.json",
               shaped(["#  ", "## ", "###"], {"#": item(m("titanium_catwalk"))}, m("titanium_catwalk_stairs"), count=4, category="building"))
    write_json(REC / "crafting/titanium_decor/titanium_grating.json",
               shaped(["SB", "BS"], {"S": tplate, "B": item("minecraft:iron_bars")}, m("titanium_grating"), count=4, category="building"))
    write_json(REC / "crafting/titanium_decor/titanium_lamp.json",
               shaped(["RPR", "PGP", "RPR"], {"R": trod, "P": tplate, "G": item("minecraft:glowstone")}, m("titanium_lamp"), count=4, category="building"))

    # Stonecutting
    write_json(REC / "stonecutting/titanium_decor/titanium_plating_slab.json", stonecutting(tp, m("titanium_plating_slab"), 2))
    write_json(REC / "stonecutting/titanium_decor/titanium_plating_stairs.json", stonecutting(tp, m("titanium_plating_stairs"), 1))
    write_json(REC / "stonecutting/titanium_decor/titanium_plating_wall.json", stonecutting(tp, m("titanium_plating_wall"), 1))
    write_json(REC / "stonecutting/titanium_decor/titanium_catwalk_from_sheet.json", stonecutting(tplate, m("titanium_catwalk"), 2))
    write_json(REC / "stonecutting/titanium_decor/titanium_catwalk_stairs_from_catwalk.json", stonecutting(item(m("titanium_catwalk")), m("titanium_catwalk_stairs"), 1))
    write_json(REC / "stonecutting/titanium_decor/titanium_grating_from_sheet.json", stonecutting(tplate, m("titanium_grating"), 2))


def write_tags():
    # Per-form c: and gated/ tags
    forms = {
        "ingots": m("titanium_ingot"),
        "plates": m("titanium_sheet"),
        "nuggets": m("titanium_nugget"),
        "rods": m("titanium_rod"),
        "gears": m("titanium_gear"),
        "bolts": m("titanium_bolts"),
        "springs": m("titanium_spring"),
        "storage_blocks": m("titanium_sheet_block"),
    }
    for form, item_id in forms.items():
        write_json(DATA / f"c/tags/item/{form}/titanium.json", {"values": [item_id]})
        write_json(CEMR / f"tags/item/gated/{form}/titanium.json", {"values": [item_id]})
        parent = DATA / f"c/tags/item/{form}.json"
        if parent.exists():
            append_tag(parent, [f"#c:{form}/titanium"])

    # Shared mod item tags
    append_tag(CEMR / "tags/item/hardware_parts.json", [
        m("titanium_rod"), m("titanium_gear"), m("titanium_bolts"), m("titanium_spring"), m("titanium_offcuts"),
    ])
    append_tag(CEMR / "tags/item/fasteners.json", [m("titanium_bolts")])
    append_tag(CEMR / "tags/item/machine_upgrades.json", [m("titanium_bearing_kit"), m("titanium_gearset")])
    append_tag(CEMR / "tags/item/smart_mechanical_pumps.json", [
        m("titanium_smart_mechanical_pump"), m("compressed_titanium_smart_mechanical_pump"),
    ])
    append_tag(CEMR / "tags/item/fluid_expansion_buckets.json", [m("titanium_tetrachloride_bucket")])

    # Create casing tag
    append_tag(DATA / "create/tags/block/casing.json", [m("titanium_casing")])
    append_tag(DATA / "create/tags/item/casing.json", [m("titanium_casing")])

    # Fluid hazard tags
    ticl4 = [m("titanium_tetrachloride"), m("flowing_titanium_tetrachloride")]
    append_tag(CEMR / "tags/fluid/corrosive.json", ticl4)
    append_tag(CEMR / "tags/fluid/corrosive_strong.json", ticl4)
    append_tag(CEMR / "tags/fluid/toxic.json", ticl4)

    # Block mineable & structural tags
    pickaxe_blocks = [
        m("titanium_sheet_block"),
        m("titanium_casing"), m("titanium_encased_shaft"), m("titanium_encased_cogwheel"), m("titanium_encased_large_cogwheel"),
        m("titanium_rod_bundle"),
        m("titanium_plating"), m("titanium_plating_slab"), m("titanium_plating_stairs"), m("titanium_plating_wall"),
        m("titanium_grating"), m("titanium_catwalk"), m("titanium_catwalk_stairs"),
        m("titanium_bars"), m("titanium_door"), m("titanium_lamp"),
    ]
    for prefix in ("titanium_", "compressed_titanium_"):
        for part in ("fluid_tank", "steam_engine", "fluid_pipe", "encased_fluid_pipe", "glass_fluid_pipe",
                     "mechanical_pump", "smart_fluid_pipe", "fluid_valve", "smart_mechanical_pump"):
            pickaxe_blocks.append(m(prefix + part))
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", pickaxe_blocks)
    append_tag(DATA / "minecraft/tags/block/needs_iron_tool.json", pickaxe_blocks)
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [
        m("titanium_bolt_keg"), m("titanium_gear_crate"), m("titanium_spring_crate"),
    ])
    append_tag(DATA / "minecraft/tags/block/doors.json", [m("titanium_door")])
    append_tag(DATA / "minecraft/tags/block/walls.json", [m("titanium_plating_wall")])
    append_tag(DATA / "minecraft/tags/block/slabs.json", [m("titanium_plating_slab")])
    append_tag(DATA / "minecraft/tags/block/stairs.json", [m("titanium_plating_stairs"), m("titanium_catwalk_stairs")])


def main():
    update_blazesteel_gate()
    write_kroll_and_metal_recipes()
    write_fluid_tier_and_canister_recipes()
    write_hardware_and_decor_recipes()
    write_tags()
    print("Generated Titanium recipes, updated Blazesteel gate, and updated tags.")


if __name__ == "__main__":
    main()
