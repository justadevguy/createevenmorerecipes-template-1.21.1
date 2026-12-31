#!/usr/bin/env python3
"""Writes the trolley parts of trolleys_table.py (format there): blocks and items of trolley/kit."""

import json
import sys
from pathlib import Path

from PIL import ImageDraw

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from tables_common import METALS, Owned, check_keys, g, one, title, write_text  # noqa: E402
from tables_common import ponder  # noqa: E402
from trolleys_table import TROLLEYS  # noqa: E402
import art  # noqa: E402  (tools/art.py; tables_common puts tools/ on the path)

JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/trolley/kit/GeneratedTrolleys.java"
METALS = {**METALS, "brass": (206, 166, 82)}
SIDES = ("north", "east", "south", "west", "up", "down")
PARTS = "%s:block/trolley/" % g.MOD
KEYS = {"station": {"interval", "stacks"}, "sorter": {"rule"}, "control": {"rule", "does"}, "trolley": {"slots", "tier", "speed"}}
TIERS = ("frontier", "bronze", "steel", "titanium", "blazesteel", "cryosteel")
RULES = {"any": "every trolley", "powered": "every trolley while it has a redstone signal", "empty": "empty trolleys",
         "full": "full trolleys", "fluid": "tankers", "packages": "trolleys with packages", "painted": "painted trolleys",
         "priority": "trolleys with a Priority Tag", "addressed": "addressed trolleys"}
DOES = {"pulse": "Gives a _redstone pulse_ for", "hold": "_Holds_, until a redstone signal,", "brake": "_Slows down_",
        "boost": "_Speeds up_", "scan": "_Records in the tracking history_ the packages of"}


def rule_words(rule):
    if rule.startswith("!"):
        return "all but " + rule_words(rule[1:])
    if rule in RULES:
        return RULES[rule]
    if rule.startswith("trolley:"):
        return title(rule[8:]) + "s"
    if ":" not in rule:
        sys.exit("%r is not a rule (see trolleys_table.py)" % rule)
    name = title(rule.lstrip("#"))
    return "trolleys carrying any of the %s" % name if rule.startswith("#") else "trolleys carrying %s" % name


def texture(owned, uid, part, image):
    g.save_texture("block/trolley_kit/%s_%s" % (uid, part), image)
    owned.file(g.ASSETS / ("textures/block/trolley_kit/%s_%s.png" % (uid, part)))
    return "%s:block/trolley_kit/%s_%s" % (g.MOD, uid, part)


def model(owned, path, parent, textures):
    g.write_model(path, {"parent": parent, "textures": textures})
    owned.file(g.ASSETS / ("models/%s.json" % path))
    return "%s:%s" % (g.MOD, path)


def arms():
    return [{"when": {side: "true"}, "apply": {"model": PARTS + "rail_arm_" + side}} for side in SIDES]


def arrow(image, up):
    draw = ImageDraw.Draw(image)
    rows = range(4, 9) if up else range(11, 6, -1)
    for n, y in enumerate(rows):
        draw.line([(7 - n // 2 * 1, y), (8 + n // 2 * 1, y)], fill=(245, 240, 225, 255))
    draw.line([(7, 6), (8, 11)], fill=(245, 240, 225, 255))
    return image


def block_assets(owned, e):
    uid, metal, accent = e["id"], METALS[e["look"][0]], e["look"][1]
    hub = texture(owned, uid, "hub", art.casing(metal, accent, False))
    base = "block/trolley_kit/%s/" % uid
    if e["kind"] == "station":
        flange = {mode: texture(owned, uid, mode, arrow(art.ribbed(metal, accent, False), mode == "load")) for mode in ("load", "unload")}
        parts = [{"when": {"facing": side, "mode": mode},
                  "apply": {"model": model(owned, base + "%s_%s" % (mode, side), PARTS + "steel_%s_%s" % (mode, side),
                                           {"hub": hub, "flange_mode": flange[mode]})}} for mode in flange for side in SIDES]
        item = model(owned, base + "item", PARTS + "steel_item", {"hub": hub, "flange_mode": flange["load"]})
    elif e["kind"] == "sorter":
        core = model(owned, base + "core", PARTS + "overflow_core", {"hub": hub})
        source = json.loads((g.ASSETS / "blockstates/overflow_switch.json").read_text())["multipart"]
        parts = [{**p, "apply": {"model": core}} if p["apply"]["model"].endswith("overflow_core") else p for p in source]
        item = model(owned, base + "item", PARTS + "overflow_item", {"hub": hub})
    else:
        lit = texture(owned, uid, "lit", art.casing(metal, art.shade(accent, 1.5), False))
        parts = [{"when": {"lit": value}, "apply": {"model": model(owned, base + name, PARTS + "control_cargo_" + name, {"hub": tex})}}
                 for value, name, tex in (("false", "off", hub), ("true", "on", lit))] + arms()
        item = model(owned, base + "item", PARTS + "control_cargo_item", {"hub": hub})
    g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"multipart": parts})
    g.write_json(g.ASSETS / ("models/item/%s.json" % uid), {"parent": item})
    g.loot(uid)
    owned.file(g.ASSETS / ("blockstates/%s.json" % uid), g.ASSETS / ("models/item/%s.json" % uid), g.DATA / ("loot_table/blocks/%s.json" % uid))
    owned.tag("minecraft:block/mineable/pickaxe", uid)


def item_assets(owned, e):
    uid, metal, accent = e["id"], METALS[e["look"][0]], e["look"][1]
    body = texture(owned, uid, "body", art.ribbed(metal, accent, False))
    plate = texture(owned, uid, "plate", art.casing(metal, accent, False))
    model(owned, "item/" + uid, g.MOD + ":item/trolley", {"body": body, "plate": plate, "particle": body})


def words(e):
    """(tooltip line, its value, JEI sentence)"""
    kind = e["kind"]
    if kind == "station":
        text = "Loads or unloads _%d stacks_ every %g seconds." % (e["stacks"], e["interval"] / 20)
        return "On an Overhead Rail", text, text.replace("_", "") + " A wrench switches between loading and unloading."
    if kind == "sorter":
        who = rule_words(e["rule"])
        text = "Sends _%s_ out of its marked side; others pass." % who
        return "On an Overhead Rail", text, text.replace("_", "") + " Mark the side with a wrench."
    if kind == "control":
        text = "%s %s." % (DOES[e["does"]], rule_words(e["rule"]))
        return "In an Overhead Rail", text, text.replace("_", "")
    only = "" if "only" not in e else " Carries only %s." % title(e["only"].lstrip("#"))
    text = "_%d slots_, %d%% speed, from %s rails on.%s" % (e["slots"], round(e["speed"] * 100), title(e["tier"]), only)
    return "In a Loading Station", text, text.replace("_", "")


def java():
    rows = []
    for e in TROLLEYS:
        colour = "MapColor." + e.get("map", "METAL")
        if e["kind"] == "station":
            rows.append('TrolleyKit.station("%s", %d, %d, %s);' % (e["id"], e["interval"], e["stacks"], colour))
        elif e["kind"] == "sorter":
            rows.append('TrolleyKit.sorter("%s", "%s", %s);' % (e["id"], e["rule"], colour))
        elif e["kind"] == "control":
            rows.append('TrolleyKit.control("%s", "%s", RuleControlBlock.Does.%s, %s);' % (e["id"], e["rule"], e["does"].upper(), colour))
        else:
            rows.append('TrolleyKit.trolley("%s", %d, RailTier.%s, %sf, "%s");' % (e["id"], e["slots"], e["tier"].upper(),
                                                                                    float(e["speed"]), e.get("only", "").lstrip() ))
    imports = []
    if any("MapColor." in r for r in rows):
        imports.append("net.minecraft.world.level.material.MapColor")
    if any("RailTier." in r for r in rows):
        imports.append("com.more_recipes.even_more_recipes.trolley.RailTier")
    head = "".join("import %s;\n" % i for i in imports)
    return """package com.more_recipes.even_more_recipes.trolley.kit;

%s/** Generated by tools/tables/gen_trolleys.py: never edit by hand, add an entry to tools/tables/trolleys_table.py instead. */
public final class GeneratedTrolleys {

    private GeneratedTrolleys() {}

    /** Registers everything; called once by {@link TrolleyKit#init}. */
    static void init() {
%s    }
}
""" % (head + "\n" if head else "", "".join("        %s\n" % r for r in rows))


def main():
    owned = Owned(HERE / "generated_trolleys.json", __file__, g.TOOLS / "art.py")
    for e in TROLLEYS:
        if e.get("kind") not in KEYS:
            sys.exit("%s: kinds are %s" % (e.get("id"), " ".join(KEYS)))
        check_keys(e, {"id", "kind", "look", "craft", "info"} | KEYS[e["kind"]], {"name", "map", "ponder"} | ({"only"} if e["kind"] == "trolley" else set()))
        uid, name = e["id"], e.get("name", title(e["id"]))
        item = e["kind"] == "trolley"
        key = "%s.%s.%s" % ("item" if item else "block", g.MOD, uid)
        if e["look"][0] not in METALS:
            sys.exit("%s: metals are %s" % (uid, " ".join(METALS)))
        if item and e["tier"] not in TIERS:
            sys.exit("%s: rail tiers are %s" % (uid, " ".join(TIERS)))
        if e["kind"] == "control" and e["does"] not in DOES:
            sys.exit("%s: a control part does %s" % (uid, " ".join(DOES)))
        owned.new(uid, e, key)
        (item_assets if item else block_assets)(owned, e)
        pattern, keys, *count = e["craft"]
        g.shaped("crafting/trolley_kit/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
        owned.file(g.RECIPES / ("crafting/trolley_kit/%s.json" % uid))
        when, short, long = words(e)
        owned.lang({key: name, **g.tooltip(key, e["info"], (when, short)), **g.info(uid, "%s %s" % (e["info"], long))})
    write_text(JAVA, java())
    gone = owned.finish()
    print("%d trolley parts, %d removed" % (len(TROLLEYS), gone))
    ponder()


if __name__ == "__main__":
    main()
