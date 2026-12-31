#!/usr/bin/env python3
"""Writes the tools, sprayers, throwables and worn gear of gear_table.py (format there): lines of gear/GearKit."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
import item_hooks  # noqa: E402
from gear_table import GEAR  # noqa: E402
from travel_art import clone, sheet  # noqa: E402
from tables_common import Owned, action_code, action_words, check_actions, check_fluid, check_keys, fluid_id, g, names, one, said, title, write_text  # noqa: E402

JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/gear/GeneratedGear.java"
TEX = "item/gear/"
SLOTS = ("head", "chest", "legs", "feet")

# Travel gear (travel/TravelKit): kind: (values it takes, sibling it looks like, worn where, when, what)
TRAVEL = {
    "glide": (4, "canvas_glider", "Worn on the chest, in the air", "glides, up to {2} blocks a tick. It lasts {0} seconds of flight."),
    "flight": (7, "jetpack", "Worn on the chest, holding jump", "flies up. It holds {0} mB of fuel, filled by a Spout or a tank."),
    "skates": (4, "roller_skates", "Worn on the feet", "runs faster, most on smooth roads. They have {0} durability."),
    "climb": (3, "magnet_boots", "Worn on the feet, against a wall", "climbs it; sneak to stay put. They have {0} durability."),
}


def travel_check(e, kind, args):
    check_keys(e, {"id", "kind", "colour", "craft", "info"}, {"name"})
    if len(args) != TRAVEL[kind][0]:
        sys.exit('%s: "%s" takes %d values, see gear_table.py' % (e["id"], kind, TRAVEL[kind][0]))


def travel_code(uid, kind, args):
    if kind == "glide":
        call = 'glider("%s", %d, %s, %s, "%s")' % (uid, args[0], args[1], args[2], fluid_id(args[3]))
    elif kind == "flight":
        call = 'jetpack("%s", %d, %s, %s, %s, %s, %s, %d)' % (uid, *args[:5], str(bool(args[5])).lower(), args[6])
    elif kind == "skates":
        call = 'skates("%s", %d, %s, %s, %s)' % (uid, *args)
    else:
        call = 'climbingBoots("%s", %d, %s, "%s")' % (uid, args[0], args[1], fluid_id(args[2][1:]) if args[2] else "")
    return "        TravelKit.%s;\n" % call


def travel_entry(e, kind, args, owned):
    """One glider, jetpack, pair of skates or climbing boots; returns its line of Java."""
    travel_check(e, kind, args)
    _, base, when, what = TRAVEL[kind]
    uid, key = e["id"], "item.%s.%s" % (g.MOD, e["id"])
    owned.new(uid, e, key)
    clone(owned, base, uid, e["colour"], False)
    if kind == "glide":
        sheet(owned, "entity", base, uid, e["colour"])
    elif kind == "flight":
        for layer in ("_layer_1", "_layer_2"):
            sheet(owned, "models/armor", base, uid, e["colour"], layer)
    pattern, keys, *count = e["craft"]
    g.shaped("crafting/gear/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
    owned.file(g.RECIPES / ("crafting/gear/%s.json" % uid))
    what = what.format(*args)
    owned.lang({key: e.get("name", title(uid)), **g.tooltip(key, e["info"], (when, what[0].upper() + what[1:])),
                **g.info(uid, "%s %s: %s" % (e["info"], when, what))})
    return travel_code(uid, kind, args)


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "kind", "look", "craft", "info"}, {"changes", "does", "runs", "name", "cooldown", "self", "hostile", "hooks"})
    kind, *arg = e["kind"] if isinstance(e["kind"], tuple) else (e["kind"],)
    if kind not in ("tool", "drink", "cast", "charm", "spray", "throw", "wear", "tank") or len(arg) != (kind not in ("tool", "drink", "cast", "charm")) or kind in ("wear", "tank") and arg[0] not in SLOTS:
        sys.exit('%s: kinds are "tool", ("spray", blocks), ("throw", blocks), ("wear" or "tank", "%s")' % (uid, '" | "'.join(SLOTS)))
    if kind == "tank" and ("does" in e or "changes" in e or e.get("runs", ("",))[0] != "fluid"):
        sys.exit('%s: a tank only has "runs": ("fluid", id, tank, mB a second)' % uid)
    if kind == "tool" and (not e.get("changes") or "does" in e) or kind not in ("tool", "tank") and (not (e.get("does") or kind == "cast" and e.get("hooks")) or "changes" in e):
        sys.exit('%s: a tool has "changes", the other kinds have "does"' % uid)
    if "runs" in e and (kind == "throw" or kind == "drink" and e["runs"][0] != "fluid"):
        sys.exit("%s: a thrown item is used up, and a drink only runs on a fluid (a flask)" % uid)
    if "self" in e and kind != "throw":
        sys.exit("%s: \"self\" is for thrown items" % uid)
    if "hostile" in e and kind != "throw":
        sys.exit("%s: \"hostile\" is for thrown items" % uid)
    does = check_actions(uid, e.get("does", ()))
    runs = e.get("runs")
    if runs and (runs[0], len(runs)) not in (("uses", 2), ("fluid", 4)):
        sys.exit('%s: runs is ("uses", n) or ("fluid", id, tank, mB a use)' % uid)
    if runs and runs[0] == "fluid":
        check_fluid(uid, fluid_id(runs[1]))
    return kind, arg[0] if arg else None, does, runs


def java(rows):
    travel = "import com.more_recipes.even_more_recipes.travel.TravelKit;\n" if any("TravelKit." in r for r in rows) else ""
    return """package com.more_recipes.even_more_recipes.gear;

%simport net.minecraft.world.entity.EquipmentSlot;

/** Generated by tools/tables/gen_gear.py: never edit by hand, add an entry to tools/tables/gear_table.py instead. */
public final class GeneratedGear {

    private GeneratedGear() {}

    /** Registers everything; called once by {@link GearKit#init}. */
    static void init() {
%s    }
}
""" % (travel, "".join(rows))


def spec(e, kind, arg, does, runs):
    start = {"tool": "tool()", "drink": "drink()", "cast": "cast()", "charm": "charm()", "spray": "spray(%s)" % arg, "throw": "thrown(%s)" % arg,
             "wear": "worn(EquipmentSlot.%s)" % str(arg).upper(), "tank": "tank(EquipmentSlot.%s)" % str(arg).upper()}[kind]
    code = "GearSpec." + start
    if runs:
        code += ".uses(%d)" % runs[1] if runs[0] == "uses" else '.fluid("%s", %d, %d)' % (fluid_id(runs[1]), runs[2], runs[3])
    if "cooldown" in e:
        code += ".cooldown(%d)" % e["cooldown"]
    if e.get("self"):
        code += ".self()"
    if e.get("hostile"):
        code += ".hostile()"
    code += action_code(does)
    for old, new in e.get("changes", ()):
        code += '\n                .changes("%s", "%s")' % (fluid_id(old), fluid_id(new))
    return '        GearKit.gear("%s", %s);\n' % (e["id"], code)


def words(e, kind, arg, does, runs, known):
    """(when, what it does, what it runs on)."""
    what = action_words(does, known)
    if kind == "tool":
        when, what = "Clicked on a block", "turns " + ", ".join("%s into %s" % (said(a, known), said(b, known)) for a, b in e["changes"])
    elif kind == "drink":
        when = "Drunk"
    elif kind == "cast":
        when = "Right-clicked"
    elif kind == "charm":
        when, what = "Held in a hand when you die", "saves you with 2 hearts, breaks, and " + what
    elif kind == "spray":
        when, what = "Right-clicked", "sprays %s blocks far: %s" % (arg, what)
    elif kind == "throw":
        when, what = "Thrown", "%s, within %s blocks" % (what, arg)
    elif kind == "tank":
        when, what = "Worn (%s)" % arg, "fills the gear in your hands that runs on %s, %d mB a second" % (said(runs[1], known), runs[3])
        return when, what[0].upper() + what[1:] + ".", "It holds %d mB; fill it with a Spout or by clicking a tank." % runs[2]
    else:
        when, what = "Worn (%s)" % arg, "once a second " + what
    each = "a second" if kind == "wear" else "a use"
    what = what or "fires its line"  # a cast whose work is all in its "use" hook
    power = "" if not runs else "It lasts %d %s." % (runs[1], "seconds" if kind == "wear" else "uses") if runs[0] == "uses" else \
        "It uses %d mB of %s %s and holds %d mB; fill it with a Spout or by clicking a tank." % (runs[3], said(runs[1], known), each, runs[2])
    return when, what[0].upper() + what[1:] + ".", power


def main():
    owned, rows, known = Owned(HERE / "generated_gear.json", __file__, g.TOOLS / "art.py", HERE / "travel_art.py"), [], names()
    for e in GEAR:
        kind, *args = e["kind"] if isinstance(e["kind"], tuple) else (e["kind"],)
        if kind in TRAVEL:
            rows.append(travel_entry(e, kind, args, owned))
            continue
        parts = check(e)
        uid, key = e["id"], "item.%s.%s" % (g.MOD, e["id"])
        owned.new(uid, e, key)
        rows.append(spec(e, *parts))
        g.save_texture(TEX + uid, g.item_shape(*e["look"]))
        g.flat_item(uid, "%s:%s%s" % (g.MOD, TEX, uid))
        pattern, keys, *count = e["craft"]
        g.shaped("crafting/gear/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
        owned.file(g.ASSETS / ("textures/%s%s.png" % (TEX, uid)), g.ASSETS / ("models/item/%s.json" % uid),
                   g.RECIPES / ("crafting/gear/%s.json" % uid))
        when, what, power = words(e, *parts, known)
        owned.lang({key: e.get("name", title(uid)), **g.tooltip(key, e["info"], (when, what), *([("Power", power)] if power else [])),
                    **g.info(uid, " ".join(filter(None, (e["info"], when + ": " + what[0].lower() + what[1:], power))))})
    write_text(JAVA, java(rows))
    print("%d gear items, %d removed" % (len(GEAR), owned.finish()))
    item_hooks.main()


if __name__ == "__main__":
    main()
