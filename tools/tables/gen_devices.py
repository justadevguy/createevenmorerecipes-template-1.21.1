#!/usr/bin/env python3
"""Writes the one-off and fluid devices of devices_table.py (format there): assets, data, text and devicekit/GeneratedDevices.java.

    python3 tools/tables/gen_devices.py             (needs Pillow)

A deleted entry removes everything it wrote (generated_devices.json). Entries with "tiers" get their Compressed and Supercompressed
versions from gen_twins.py, which this runs.
"""

import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from devices_table import DEVICES  # noqa: E402
from tables_common import (METALS, TURN, Owned, check_fluid, check_keys, fluid_id, g, names, one, ponder, said, title,  # noqa: E402
                           write_text)
import art  # noqa: E402

JAVA = g.JAVA / "devicekit/GeneratedDevices.java"
TEX = "block/devices/"
NEEDED = {"id", "info", "craft"}
OPTIONAL = {"does", "code", "stress", "parts", "renderer", "shape", "look", "textures", "states", "turn", "cutout", "name", "tip",
            "advancement", "lang", "tags", "map", "metal", "tiers", "ponder"}
DOES = {"in", "out", "lift", "ticks", "stress", "minRpm", "heat", "cold", "redstone"}
FACES = ("north", "south", "east", "west", "up", "down")


def check(e):
    uid = e.get("id")
    check_keys(e, NEEDED, OPTIONAL)
    does = e.get("does")
    if does is not None:
        if "code" in e or "stress" in e or "parts" in e:
            sys.exit('%s: a "does" device has no "code", "parts" or "stress" outside "does"' % uid)
        if set(does) - DOES or ("lift" in does) == ("in" in does) or ("in" in does) != ("out" in does):
            sys.exit('%s: "does" has "in" and "out", or "lift"; keys: %s' % (uid, " ".join(sorted(DOES))))
        if "in" in does:
            if not 1 <= len(does["in"]) <= 2 or len({fluid_id(f) for f, _ in does["in"]}) != len(does["in"]):
                sys.exit("%s: one or two different input fluids" % uid)
            if max(mb for _, mb in does["in"] + [does["out"]]) > 4000 or does["out"][0].startswith("#"):
                sys.exit("%s: at most 4000 mB a batch, and the result is one fluid" % uid)
            for f, _ in does["in"]:
                check_fluid(uid, fluid_id(f))
        else:
            depth, mb = does["lift"][:2]
            if not 1 <= depth <= 64 or not 1 <= mb <= 4000:
                sys.exit("%s: lift is (depth 1-64, mB 1-4000[, fluid])" % uid)
            if len(does["lift"]) == 3:
                check_fluid(uid, fluid_id(does["lift"][2]))
        if does.get("heat") not in (None, "heated", "superheated") or does.get("cold") not in (None, "chilled", "frozen", "cryogenic", "absolute"):
            sys.exit("%s: heat is heated or superheated; cold chilled frozen cryogenic absolute" % uid)
    if e.get("states") and (does or "code" in e):
        sys.exit('%s: "states" is for your own block, which has that property' % uid)
    if e.get("tiers") and (e.get("metal") not in g.METALS or not (does or "code" in e)):
        sys.exit('%s: "tiers" needs "metal" (%s) and "does" or "code"' % (uid, " ".join(g.METALS)))
    shape = e.get("shape")
    if isinstance(shape, str):
        if shape not in g.MACHINE_SHAPES or e.get("look", (None,))[0] not in METALS:
            sys.exit('%s: shapes are %s; a stock shape needs "look": (metal, accent)' % (uid, " ".join(g.MACHINE_SHAPES)))
    elif not shape or "textures" not in e:
        sys.exit('%s: "shape" is a stock shape name, or boxes with "textures"' % uid)
    if e.get("turn", "facing") not in ("facing", "all", "none"):
        sys.exit('%s: turn is "facing", "all" or "none"' % uid)
    if (does or "code" in e) and e.get("turn", "facing") != "facing":
        sys.exit("%s: a registered device is turned by its horizontal facing" % uid)


def drawn(owned, uid, key, spec):
    """A texture of an entry as a reference; a drawn one is written first."""
    if isinstance(spec, str):
        return spec if ":" in spec else "%s:block/%s" % (g.MOD, spec)
    kind, *rest = spec
    if kind in ("casing", "ribbed"):
        image = getattr(art, kind)(METALS[rest[0]], rest[1], False)
    elif kind in ("plate", "noise"):
        image = art.plate(rest[0]) if kind == "plate" else art.noise(rest[0], sum(map(ord, uid + key)))
    else:
        sys.exit('%s: a drawn texture is ("casing"|"ribbed", metal, accent) or ("plate"|"noise", colour)' % uid)
    path = "%s%s_%s" % (TEX, uid, key)
    g.save_texture(path, image)
    owned.file(g.ASSETS / ("textures/%s.png" % path))
    return "%s:%s" % (g.MOD, path)


def assets(owned, e):
    uid, shape = e["id"], e["shape"]
    if isinstance(shape, str):
        metal, accent = e["look"]
        textures = {"side": ("casing", metal, accent), "drum": ("ribbed", metal, accent), **e.get("textures", {})}
        boxes = [(a, b, t.lstrip("#")) for a, b, t in g.MACHINE_SHAPES[shape]]
    else:
        textures, boxes = e["textures"], shape
    refs = {k: drawn(owned, uid, k, v) for k, v in textures.items()}
    elements = [g.box(a, b, {f: "#" + t for f in FACES}) for a, b, t in boxes]
    extra = {"render_type": "minecraft:cutout"} if e.get("cutout") else {}
    states = {"block": refs}
    for state, swap in e.get("states", {}).items():
        states[state] = {**refs, **{k: drawn(owned, uid, "%s_%s" % (state, k), v) for k, v in swap.items()}}
    for model, tex in states.items():
        g.write_model("block/%s/%s" % (uid, model), {"parent": "minecraft:block/block", "textures": {**tex, "particle": next(iter(tex.values()))},
                                                    "elements": elements, **extra})
        owned.file(g.ASSETS / ("models/block/%s/%s.json" % (uid, model)))
    turn = e.get("turn", "facing")
    sides = ["north", "south", "east", "west"] + (["up", "down"] if turn == "all" else [])
    variants = {}
    for flags in [()] + [(s,) for s in e.get("states", {})]:
        model = "%s:block/%s/%s" % (g.MOD, uid, flags[0] if flags else "block")
        state = ",".join("%s=%s" % (s, str(s in flags).lower()) for s in e.get("states", {}))
        if turn == "none":
            variants[state] = {"model": model}
        else:
            for side in sides:
                variants[",".join(filter(None, ["facing=" + side, state]))] = {"model": model, **TURN[side]}
    if len(e.get("states", {})) > 1:
        sys.exit("%s: one extra state" % uid)
    g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"variants": variants})
    g.block_item(uid)
    g.loot(uid)
    owned.file(g.ASSETS / ("blockstates/%s.json" % uid), g.ASSETS / ("models/item/%s.json" % uid),
               g.DATA / ("loot_table/blocks/%s.json" % uid))
    owned.tag("minecraft:block/mineable/pickaxe", uid)
    for path in e.get("tags", []):
        owned.tag(path, uid)


def spec(e):
    does = e["does"]
    out = "FluidDeviceSpec.every(%d)" % does.get("ticks", 20)
    for f, mb in does.get("in", []):
        out += '.takes("%s", %d)' % (fluid_id(f), mb)
    if "out" in does:
        out += '.gives("%s", %d)' % (fluid_id(does["out"][0]), does["out"][1])
    else:
        depth, mb = does["lift"][:2]
        only = '"%s"' % fluid_id(does["lift"][2]) if len(does["lift"]) == 3 else "null"
        out += ".lifts(%d, %d, %s)" % (depth, mb, only)
    out += ".stress(%s).minRpm(%s)" % (does.get("stress", 8), does.get("minRpm", 16))
    if "heat" in does:
        out += ".heated(HeatCondition.%s)" % does["heat"].upper()
    if "cold" in does:
        out += ".cooled(ColdLevel.%s)" % does["cold"].upper()
    return out + (".pausedByRedstone()" if does.get("redstone") else "")


def numbers(e, known):
    """What a `does` device does, in words, for the tooltip and the JEI page."""
    does = e["does"]
    every = does.get("ticks", 20) / 20
    if "lift" in does:
        depth, mb = does["lift"][:2]
        what = "Lifts %d mB of %s from up to %d blocks below" % (mb, said(does["lift"][2], known) if len(does["lift"]) == 3 else "fluid", depth)
    else:
        what = "Turns %s into %d mB of %s" % (" and ".join("%d mB of %s" % (mb, said(f, known)) for f, mb in does["in"]),
                                              does["out"][1], said(does["out"][0], known))
    text = "%s every %g s at 64 RPM (%g SU/RPM, at least %g RPM)." % (what, every, does.get("stress", 8), does.get("minRpm", 16))
    if "heat" in does:
        text += " Needs a %s burner below." % ("Superheated" if does["heat"] == "superheated" else "lit")
    if "cold" in does:
        text += " Needs %s cold from a Cold Plate." % does["cold"].title()
    if does.get("redstone"):
        text += " A redstone signal pauses it."
    return text


def java_line(e):
    uid, colour, tiers = e["id"], e.get("map", "METAL"), str(bool(e.get("tiers"))).lower()
    if "does" in e:
        return ('    public static final BlockKit<KineticDeviceBlock<FluidDeviceBlockEntity>, FluidDeviceBlockEntity> %s =\n'
                '        DeviceKit.fluid("%s", %s,\n            MapColor.%s, %s);' % (uid.upper(), uid, spec(e), colour, tiers))
    package, _, name = e["code"].rpartition(".")
    cls = "com.more_recipes.even_more_recipes.%s.%sBlockEntity" % (package, name)
    if "stress" in e:
        return ('    public static final BlockKit<KineticDeviceBlock<%s>,\n        %s> %s =\n'
                '        DeviceKit.kinetic("%s", %s.class, %s::new, MapColor.%s, %s, %s, %s);'
                % (cls, cls, uid.upper(), uid, cls, cls, colour, e["stress"], tiers, str(e.get("renderer", True)).lower()))
    return ('    public static final BlockKit<DeviceBlock<%s>,\n        %s> %s =\n'
            '        DeviceKit.still("%s", %s.class, %s::new, MapColor.%s, %s);' % (cls, cls, uid.upper(), uid, cls, cls, colour, tiers))


def java(entries):
    rows = [java_line(e) for e in entries if "does" in e or "code" in e]
    used = "".join(rows)
    imports = [("com.more_recipes.even_more_recipes.fluids.cold.ColdLevel", "ColdLevel."),
               ("com.more_recipes.even_more_recipes.util.BlockKit", "BlockKit<"),
               ("com.more_recipes.even_more_recipes.util.device.DeviceBlock", " DeviceBlock<"),
               ("com.more_recipes.even_more_recipes.util.device.KineticDeviceBlock", "KineticDeviceBlock<"),
               ("com.simibubi.create.content.processing.recipe.HeatCondition", "HeatCondition."),
               ("net.minecraft.world.level.material.MapColor", "MapColor.")]
    lines = "".join("import %s;\n" % path for path, mark in imports if mark in used)
    return """package com.more_recipes.even_more_recipes.devicekit;
%s
/** Generated by tools/tables/gen_devices.py: never edit by hand, add an entry to tools/tables/devices_table.py instead. */
public final class GeneratedDevices {

%s    private GeneratedDevices() {}

    /** Loading the class registers everything above. */
    public static void init() {}
}
""" % ("\n" + lines if lines else "", "".join(r + "\n\n" for r in rows))


def main():
    owned, known = Owned(HERE / "generated_devices.json", __file__, g.TOOLS / "art.py"), names()
    for e in DEVICES:
        check(e)
        uid = e["id"]
        label, key = e.get("name", title(uid)), "block.%s.%s" % (g.MOD, uid)
        owned.new(uid, e, key)
        assets(owned, e)
        pattern, keys, *count = e["craft"]
        g.shaped("crafting/devices/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
        owned.file(g.RECIPES / ("crafting/devices/%s.json" % uid))
        lines = numbers(e, {**known, key: label}) if "does" in e else ""
        entries = {key: label, **g.info(uid, " ".join(filter(None, [e["info"], lines])))}
        tip = e.get("tip") or (e["info"], *([("With a shaft turning", lines)] if lines else []))
        entries.update(g.tooltip(key, *tip))
        for part, text in ({"kit_in": "Input", "kit_second": "Second Input", "kit_out": "Output"} if "does" in e else e.get("parts", {})).items():
            entries["%s.device.part.%s" % (g.MOD, part)] = text
        entries.update(e.get("lang", {}))
        if "advancement" in e:
            path, parent, head, text, *frame = e["advancement"]
            entries.update(g.advancement(path, uid, parent, head, text, frame=frame[0] if frame else "task"))
            owned.file(g.DATA / ("advancement/%s.json" % path))
        owned.lang(entries)
    write_text(JAVA, java(DEVICES))
    tiered = any(e.get("tiers") for e in DEVICES) or any(k.startswith("compressed_") for k in owned.old)
    changed = owned.changed()
    print("%d devices, %d removed" % (len(DEVICES), owned.finish()))
    if changed and (tiered or any(e.get("tiers") for e in DEVICES) or owned.old):
        subprocess.run([sys.executable, str(HERE / "gen_twins.py")], check=True)
    if changed:
        ponder()  # their Ponder scenes (ponder_tables.py)


if __name__ == "__main__":
    main()
