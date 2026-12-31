#!/usr/bin/env python3
"""Writes the area devices of area_devices_table.py (format there): lines of areakit/AreaKit."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from area_devices_table import DEVICES  # noqa: E402
from tables_common import (METALS, TURN, Owned, action_code, action_words, check_actions, check_fluid, check_keys, fluid_id, g,  # noqa: E402
                           listed, names, one, ponder, said, title, write_text)
import art  # noqa: E402

JAVA = g.JAVA / "areakit/GeneratedAreaDevices.java"
TEX = "block/area_devices/"
WORLD = ("snow", "freeze", "thaw", "convert")  # change blocks, at a few random places a use
WHEN = {"always": None, "signal": "while it has a redstone signal", "no_signal": "until a redstone signal stops it",
        "pulse": "once at each new redstone signal", "near": "as soon as a target is in reach"}
# Facing north: the nozzle; the back stays whole for the shaft
BODY = [((0, 0, 4), (16, 16, 16), "#side"), ((2, 2, 1), (14, 14, 4), "#front"), ((5, 5, 0), (11, 11, 1), "#drum")]


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "area", "does", "look", "info"},
               {"craft", "ruin", "when", "spares", "every", "stress", "fluid", "sets_fire", "particle", "compressed", "name", "mechanism", "map", "ponder", "spots", "only", "only_says"})
    if (e["area"][0], len(e["area"])) not in (("beam", 3), ("around", 2)) or e["area"][1] < 1:
        sys.exit('%s: area is ("beam", reach, width) or ("around", radius)' % uid)
    if e["area"][1] * (2 if e.get("compressed") else 1) > 32:
        sys.exit("%s: more than 32 blocks of reach is too much work a use" % uid)
    if e.get("when", "always") not in WHEN or e.get("spares") not in (None, "players", "mobs"):
        sys.exit("%s: when is %s; spares is players or mobs" % (uid, " ".join(WHEN)))
    if e["look"][0] not in METALS:
        sys.exit("%s: metals are %s" % (uid, " ".join(METALS)))
    if "fluid" in e:
        check_fluid(uid, fluid_id(e["fluid"][0]))
        if e["fluid"][2] > e["fluid"][1]:
            sys.exit("%s: a use takes more than the tank holds" % uid)
    if not 1 <= e.get("spots", 8) <= 64:
        sys.exit("%s: spots is 1 to 64" % uid)
    for d in e["does"]:
        if isinstance(d, tuple) and d[0] == "convert" and not (d[1].lstrip("#").count(":") == 1 and d[2].count(":") == 1 and 0 < d[3] <= 1):
            sys.exit('%s: ("convert", "ns:block" or "#ns:tag", "ns:block", chance)' % uid)
    if ("craft" in e) == bool(e.get("ruin")) or e.get("ruin") and e.get("compressed"):
        sys.exit('%s: a craft, or "ruin" (only ruins hold it: no recipe, no drop, no Compressed)' % uid)
    if not e["does"]:
        sys.exit("%s: it does nothing" % uid)
    return check_actions(uid, [d for d in e["does"] if d != "clear"])


def spec(e, does):
    kind, *numbers = e["area"]
    out = "AreaDeviceSpec.%s(%s)" % (kind, ", ".join(map(str, numbers))) + action_code([d for d in does if d[0] != "omen"])
    out += "".join(".omen(%d)" % d[1] for d in does if d[0] == "omen")
    if "clear" in e["does"]:
        out += ".clearsClouds()"
    if e.get("when", "always") != "always":
        out += ".when(AreaDeviceSpec.Trigger.%s)" % e["when"].upper()
    if "only" in e:
        out += '.only("%s")' % e["only"].lstrip("#")
    if "spares" in e:
        out += ".spares(AreaDeviceSpec.Spares.%s)" % e["spares"].upper()
    if "every" in e:
        out += ".every(%d)" % e["every"]
    if "stress" in e:
        out += ".stress(%s)" % e["stress"]
    if "fluid" in e:
        out += '.fluid("%s", %d, %d)' % (fluid_id(e["fluid"][0]), *e["fluid"][1:])
    world = any(d[0] in WORLD for d in does)
    if e.get("sets_fire") or world or any(d[0] == "douse" for d in does):
        out += ".onBlocks()"
    if world or "spots" in e:
        out += ".spots(%d)" % e.get("spots", 8)
    if "particle" in e:
        out += '.particle("%s")' % e["particle"]
    return out


def words(e, does, factor, known):
    acts = listed(([action_words(does, known)] if does else []) + (["clears lingering clouds"] if "clear" in e["does"] else []))
    where = "%d blocks out from its front" % (e["area"][1] * factor) if e["area"][0] == "beam" else "within %d blocks" % (e["area"][1] * factor)
    said_ = "%s, %s." % (acts[0].upper() + acts[1:], where)
    if "only" in e:
        who = "the Court, casters and vexes" if e["only"].endswith(":hexbane") else e.get("only_says", e["only"])
        said_ += " It only touches %s." % who
    if "spares" in e:
        said_ += " It leaves %s alone." % e["spares"]
    when = WHEN[e.get("when", "always")]
    if when:
        said_ += " It works %s." % when
    if "stress" in e:
        said_ += " It needs a shaft at its back; faster turning, faster work."
    if "fluid" in e:
        said_ += " Each use takes %d mB of %s; pipe it in." % (e["fluid"][2] * factor, said(e["fluid"][0], known))
    return said_


def assets(owned, e, name, compressed, ruin=False):
    metal, accent = METALS[e["look"][0]], e["look"][1]
    face = art.casing(metal, accent, compressed)
    for y in range(5, 11):
        for x in range(5, 11):
            edge = x in (5, 10) or y in (5, 10)
            face.putpixel((x, y), (accent if edge else (24, 24, 28)) + (255,))
    for part, img in {"side": art.casing(metal, accent, compressed), "drum": face, "front": art.ribbed(metal, accent, compressed)}.items():
        g.save_texture("%s%s_%s" % (TEX, name, part), img)
        owned.file(g.ASSETS / ("textures/%s%s_%s.png" % (TEX, name, part)))
    ref = {p: "%s:%s%s_%s" % (g.MOD, TEX, name, p) for p in ("side", "drum", "front")}
    g.write_model("block/%s/block" % name, {"parent": "minecraft:block/block", "textures": {**ref, "particle": ref["side"]},
                                            "elements": [g.box(*b) for b in BODY]})
    g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {
        "facing=%s" % side: {"model": "%s:block/%s/block" % (g.MOD, name), **turn} for side, turn in TURN.items()}})
    g.block_item(name)
    if ruin:
        g.write_json(g.DATA / ("loot_table/blocks/%s.json" % name), {"type": "minecraft:block", "pools": []})
    else:
        g.loot(name)
    owned.file(g.ASSETS / ("models/block/%s/block.json" % name), g.ASSETS / ("blockstates/%s.json" % name),
               g.ASSETS / ("models/item/%s.json" % name), g.DATA / ("loot_table/blocks/%s.json" % name))
    owned.tag("minecraft:block/mineable/pickaxe", name)


def java(rows):
    uses = [("GearAction.", "import com.more_recipes.even_more_recipes.gear.GearAction;\n\n")]
    code = "".join(rows)
    imports = "".join(line for mark, line in uses if mark in code) + ("import net.minecraft.world.level.material.MapColor;\n" if rows else "")
    return """package com.more_recipes.even_more_recipes.areakit;
%s
/** Generated by tools/tables/gen_area_devices.py: never edit by hand, add an entry to tools/tables/area_devices_table.py instead. */
public final class GeneratedAreaDevices {

    private GeneratedAreaDevices() {}

    /** Registers everything; called once by {@link AreaKit#init}. */
    static void init() {
%s    }
}
""" % ("\n" + imports if imports else "", code)


def main():
    owned, known, rows = Owned(HERE / "generated_area_devices.json", __file__, g.TOOLS / "art.py"), names(), []
    for e in DEVICES:
        does = check(e)
        uid, metal, label = e["id"], e["look"][0], e.get("name", title(e["id"]))
        owned.new(uid, e, "block.%s.%s" % (g.MOD, uid))
        rows.append('        AreaKit.device("%s", %s, %s, MapColor.%s);\n' % (uid, spec(e, does), str(bool(e.get("compressed"))).lower(), e.get("map", "METAL")))
        if "craft" in e:
            pattern, keys = e["craft"]
            g.shaped("crafting/area_devices/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid)
            owned.file(g.RECIPES / ("crafting/area_devices/%s.json" % uid))
        if e.get("compressed"):
            g.shaped("crafting/area_devices/compressed_" + uid, ["GMG", "SBS", "GSG"], {
                "G": g.metal_gear(metal), "M": one(e.get("mechanism", g.metal_mechanism(metal))), "S": metal + "_sheet_block",
                "B": uid}, "compressed_" + uid)
            owned.file(g.RECIPES / ("crafting/area_devices/compressed_%s.json" % uid))
        for name, factor in [(uid, 1)] + [("compressed_" + uid, 2)] * bool(e.get("compressed")):
            assets(owned, e, name, factor > 1, bool(e.get("ruin")))
            key, what = "block.%s.%s" % (g.MOD, name), words(e, does, factor, known)
            owned.lang({key: ("Compressed " if factor > 1 else "") + label, **g.tooltip(key, e["info"], ("When working", what)),
                        **g.info(name, "%s %s %s" % (e["info"], what, "It cannot be taken: breaking it destroys it." if e.get("ruin") else
                        "Its front turns to you when you place it; sneak to turn it away."))})
    write_text(JAVA, java(rows))
    print("%d area devices, %d removed" % (len(DEVICES), owned.finish()))

    ponder()  # their Ponder scenes (ponder_tables.py)

if __name__ == "__main__":
    main()
